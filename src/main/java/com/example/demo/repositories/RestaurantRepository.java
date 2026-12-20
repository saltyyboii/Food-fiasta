package com.example.demo.repositories;

import java.util.List;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.query.Param;

import com.example.demo.entities.Restaurant;

public interface RestaurantRepository extends CrudRepository<Restaurant, Long> {

    @Query(value = """
            SELECT r.*
            FROM restaurant r
            WHERE r.is_active = TRUE
              AND ST_Distance_Sphere(
                    r.location,
                    ST_SRID(POINT(:lon, :lat), 4326)
                  ) <= :radiusMeters
            ORDER BY ST_Distance_Sphere(
                    r.location,
                    ST_SRID(POINT(:lon, :lat), 4326)
                  )
            """, nativeQuery = true)
    List<Restaurant> findNearby(
            @Param("lon") double lon,
            @Param("lat") double lat,
            @Param("radiusMeters") double radiusMeters);

    @Query(value = """
            SELECT r.id AS id,
                   r.name AS name,
                   r.address AS address,
                   r.avg_prep_minutes AS avgPrepMinutes,
                   ST_Distance_Sphere(
                       r.location,
                       ST_SRID(POINT(:lon, :lat), 4326)
                   ) AS distanceMeters
            FROM restaurant r
            WHERE r.is_active = TRUE
              AND ST_Distance_Sphere(
                    r.location,
                    ST_SRID(POINT(:lon, :lat), 4326)
                  ) <= :radiusMeters
            ORDER BY distanceMeters
            """, nativeQuery = true)
    List<NearbyRestaurantProjection> findNearbyWithDistance(
            @Param("lon") double lon,
            @Param("lat") double lat,
            @Param("radiusMeters") double radiusMeters);
}
