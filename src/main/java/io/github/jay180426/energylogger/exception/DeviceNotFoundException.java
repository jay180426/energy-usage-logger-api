package io.github.jay180426.energylogger.exception;

public class DeviceNotFoundException extends RuntimeException {

    public DeviceNotFoundException(Long id) {
        super("Device with id " + id + " not found");
    }
}
