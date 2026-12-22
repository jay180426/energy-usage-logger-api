package io.github.jay180426.energylogger.service;

import io.github.jay180426.energylogger.dto.CreateDeviceRequest;
import io.github.jay180426.energylogger.dto.DeviceResponse;
import io.github.jay180426.energylogger.exception.DuplicateDeviceNameException;
import io.github.jay180426.energylogger.model.Device;
import io.github.jay180426.energylogger.repository.DeviceRepository;
import java.util.List;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class DeviceService {

    private final DeviceRepository deviceRepository;

    public DeviceService(DeviceRepository deviceRepository) {
        this.deviceRepository = deviceRepository;
    }

    @Transactional
    public DeviceResponse create(CreateDeviceRequest request) {
        String name = request.name().trim();
        String type = request.type().trim();

        if (deviceRepository.existsByName(name)) {
            throw new DuplicateDeviceNameException(name);
        }

        try {
            Device saved = deviceRepository.saveAndFlush(new Device(name, type));
            return DeviceResponse.from(saved);
        } catch (DataIntegrityViolationException e) {
            // Two requests with the same name at the same moment can both pass the check above.
            // The UNIQUE constraint in the database catches the second one.
            throw new DuplicateDeviceNameException(name);
        }
    }

    @Transactional(readOnly = true)
    public List<DeviceResponse> findAll() {
        return deviceRepository.findAll(Sort.by("id")).stream()
                .map(DeviceResponse::from)
                .toList();
    }
}
