CREATE TABLE IF NOT EXISTS vehicle_emissions (
    vehicle_name VARCHAR(255) PRIMARY KEY,
    co2_emission DOUBLE NOT NULL,
    user_login VARCHAR(255) NOT NULL
);
