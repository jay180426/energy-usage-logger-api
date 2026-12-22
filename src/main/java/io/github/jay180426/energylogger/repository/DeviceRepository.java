package io.github.jay180426.energylogger.repository;

import io.github.jay180426.energylogger.model.Device;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DeviceRepository extends JpaRepository<Device, Long> {

    boolean existsByName(String name);
}
