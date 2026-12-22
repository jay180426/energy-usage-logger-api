package io.github.jay180426.energylogger.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import io.github.jay180426.energylogger.dto.CreateDeviceRequest;
import io.github.jay180426.energylogger.dto.DeviceResponse;
import io.github.jay180426.energylogger.exception.DuplicateDeviceNameException;
import io.github.jay180426.energylogger.model.Device;
import io.github.jay180426.energylogger.repository.DeviceRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class DeviceServiceTest {

    @Mock
    private DeviceRepository deviceRepository;

    @InjectMocks
    private DeviceService deviceService;

    @Test
    void createRejectsDuplicateNameWithoutSaving() {
        when(deviceRepository.existsByName("rack-01")).thenReturn(true);

        assertThatThrownBy(() -> deviceService.create(new CreateDeviceRequest("  rack-01 ", "server")))
                .isInstanceOf(DuplicateDeviceNameException.class)
                .hasMessageContaining("rack-01");

        verify(deviceRepository, never()).saveAndFlush(any());
    }

    @Test
    void createTrimsNameAndTypeBeforeSaving() {
        when(deviceRepository.existsByName("rack-01")).thenReturn(false);
        when(deviceRepository.saveAndFlush(any(Device.class))).thenAnswer(call -> call.getArgument(0));

        DeviceResponse response = deviceService.create(new CreateDeviceRequest("  rack-01 ", " server "));

        assertThat(response.name()).isEqualTo("rack-01");
        assertThat(response.type()).isEqualTo("server");
    }
}
