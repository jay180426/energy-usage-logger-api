package io.github.jay180426.energylogger.exception;

public class DuplicateDeviceNameException extends RuntimeException {

    public DuplicateDeviceNameException(String name) {
        super("A device named '" + name + "' already exists");
    }
}
