-- Food Fiesta: MySQL 9.6 schema
-- SRID 4326 (WGS84). Flyway owns the schema.

CREATE TABLE customer_info (
    u_id INT NOT NULL AUTO_INCREMENT,
    uname VARCHAR(255),
    uemail VARCHAR(255),
    upassword VARCHAR(255),
    unumber BIGINT,
    PRIMARY KEY (u_id)
);

CREATE TABLE admin (
    admin_id INT NOT NULL AUTO_INCREMENT,
    admin_name VARCHAR(255) NOT NULL,
    admin_email VARCHAR(255) NOT NULL,
    admin_password VARCHAR(255),
    admin_number VARCHAR(255),
    PRIMARY KEY (admin_id)
);

CREATE TABLE restaurant (
    id BIGINT NOT NULL AUTO_INCREMENT,
    name VARCHAR(150) NOT NULL,
    address VARCHAR(255),
    avg_prep_minutes INT NOT NULL DEFAULT 20,
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    location POINT NOT NULL SRID 4326,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
        ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    SPATIAL INDEX idx_restaurant_location (location)
);

CREATE TABLE driver (
    id BIGINT NOT NULL AUTO_INCREMENT,
    name VARCHAR(150) NOT NULL,
    phone VARCHAR(20),
    status VARCHAR(20) NOT NULL DEFAULT 'OFFLINE',
    last_location POINT SRID 4326,
    last_location_at TIMESTAMP NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
        ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    CONSTRAINT chk_driver_status
        CHECK (status IN ('OFFLINE','AVAILABLE','ASSIGNED','DELIVERING'))
);

CREATE INDEX idx_driver_available ON driver (status);

CREATE TABLE product_table (
    pid INT NOT NULL AUTO_INCREMENT,
    pname VARCHAR(255),
    pprice DOUBLE,
    pdescription VARCHAR(255),
    restaurant_id BIGINT,
    PRIMARY KEY (pid),
    INDEX idx_product_restaurant (restaurant_id),
    CONSTRAINT fk_product_restaurant
        FOREIGN KEY (restaurant_id) REFERENCES restaurant (id)
);

CREATE TABLE order_info (
    o_id INT NOT NULL AUTO_INCREMENT,
    o_name VARCHAR(255),
    o_price DOUBLE,
    o_quantity INT,
    order_date DATETIME,
    total_ammout DOUBLE,
    user_u_id INT,
    restaurant_id BIGINT,
    driver_id BIGINT,
    status VARCHAR(20) NOT NULL DEFAULT 'PLACED',
    delivery_location POINT SRID 4326,
    estimated_eta_at TIMESTAMP NULL,
    PRIMARY KEY (o_id),
    INDEX idx_order_user (user_u_id),
    INDEX idx_order_restaurant (restaurant_id),
    INDEX idx_order_driver (driver_id),
    INDEX idx_order_status (status),
    CONSTRAINT chk_order_status CHECK (
        status IN (
            'PLACED','CONFIRMED','PREPARING',
            'OUT_FOR_DELIVERY','DELIVERED','CANCELLED'
        )
    ),
    CONSTRAINT fk_order_user
        FOREIGN KEY (user_u_id) REFERENCES customer_info (u_id),
    CONSTRAINT fk_order_restaurant
        FOREIGN KEY (restaurant_id) REFERENCES restaurant (id),
    CONSTRAINT fk_order_driver
        FOREIGN KEY (driver_id) REFERENCES driver (id)
);
