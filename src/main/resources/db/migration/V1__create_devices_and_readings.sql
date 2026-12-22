-- V1: initial schema for Energy Usage Logger
-- Flyway runs this file exactly once. Never edit it after it has run; add V2 instead.

CREATE TABLE devices (
    id   BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    type VARCHAR(50)  NOT NULL,
    CONSTRAINT uq_devices_name UNIQUE (name)
);

CREATE TABLE readings (
    id          BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    device_id   BIGINT        NOT NULL,
    kwh         NUMERIC(12,3) NOT NULL,
    recorded_at TIMESTAMPTZ   NOT NULL,
    CONSTRAINT fk_readings_device FOREIGN KEY (device_id) REFERENCES devices (id),
    CONSTRAINT ck_readings_kwh_positive CHECK (kwh > 0)
);

-- "Not in the future" for recorded_at is enforced in Java validation, not here.

CREATE INDEX idx_readings_device_recorded_at ON readings (device_id, recorded_at);
