
package com.example.demo.services;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.NoSuchElementException;

import org.locationtech.jts.geom.GeometryFactory;
import org.locationtech.jts.geom.PrecisionModel;
import org.locationtech.jts.geom.Point;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.demo.dto.DeliveryEstimate;
import com.example.demo.dto.DeliveryLocation;
import com.example.demo.entities.Orders;
import com.example.demo.repositories.OrderRepository;

@Service
public class DeliveryEstimateService {

    private static final GeometryFactory GEO = new GeometryFactory(new PrecisionModel(), 4326);

    private static final double DELIVERY_SPEED_METERS_PER_MINUTE = 400;

    private final OrderRepository orderRepository;
    private final MapRoutingClient mapRoutingClient;

    public DeliveryEstimateService(
            OrderRepository orderRepository,
            MapRoutingClient mapRoutingClient) {

        this.orderRepository = orderRepository;
        this.mapRoutingClient = mapRoutingClient;
    }

    @Transactional
    public void updateDeliveryLocation(int orderId, DeliveryLocation location) {

        Orders order = findOrder(orderId);

        order.setDeliveryLocation(
                GEO.createPoint(
                        new org.locationtech.jts.geom.Coordinate(
                                location.lon(),
                                location.lat())));

        orderRepository.save(order);
    }

    @Transactional
    public DeliveryEstimate estimate(int orderId) {

        Orders order = findOrder(orderId);

        if (order.getDeliveryLocation() == null) {
            throw new IllegalStateException(
                    "Delivery location is required before an ETA can be calculated");
        }

        Double distanceMeters = orderRepository.findDeliveryDistanceMetersById(orderId);

        if (distanceMeters == null) {
            throw new IllegalStateException(
                    "Restaurant location is required before an ETA can be calculated");
        }

        int preparationMinutes = order.getRestaurant().getAvgPrepMinutes();

        int trafficDelayMinutes = mockedTrafficDelayMinutes(orderId);

        int straightLineMinutes = Math.max(
                1,
                (int) Math.ceil(
                        distanceMeters / DELIVERY_SPEED_METERS_PER_MINUTE));

        int travelMinutes = roadTravelMinutes(order, straightLineMinutes);

        // Calculate ETA without OpenAI
        int deliveryMinutes = preparationMinutes + travelMinutes + trafficDelayMinutes;

        String source = "heuristic";

        Instant estimatedArrivalAt = Instant.now().plus(deliveryMinutes, ChronoUnit.MINUTES);

        order.setEstimatedEtaAt(estimatedArrivalAt);

        orderRepository.save(order);

        return new DeliveryEstimate(
                orderId,
                distanceMeters,
                preparationMinutes,
                trafficDelayMinutes,
                deliveryMinutes,
                estimatedArrivalAt,
                source);
    }

    private Orders findOrder(int orderId) {

        return orderRepository.findById(orderId)
                .orElseThrow(
                        () -> new NoSuchElementException(
                                "Order not found: " + orderId));
    }

    /**
     * Prefer real road routing.
     * Falls back to straight-line estimation if routing is unavailable.
     */
    private int roadTravelMinutes(
            Orders order,
            int fallbackMinutes) {

        Point restaurant = order.getRestaurant().getLocation();

        Point destination = order.getDeliveryLocation();

        if (restaurant == null || destination == null) {
            return fallbackMinutes;
        }

        return mapRoutingClient
                .travelMinutes(
                        restaurant.getX(),
                        restaurant.getY(),
                        destination.getX(),
                        destination.getY())
                .orElse(fallbackMinutes);
    }

    private int mockedTrafficDelayMinutes(int orderId) {

        return 5 + Math.floorMod(orderId, 11);
    }
}
