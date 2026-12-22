package io.github.jay180426.energylogger.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import io.github.jay180426.energylogger.dto.DeviceResponse;
import io.github.jay180426.energylogger.exception.DuplicateDeviceNameException;
import io.github.jay180426.energylogger.service.DeviceService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(DeviceController.class)
class DeviceControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private DeviceService deviceService;

    @Test
    void createReturns201WithTheCreatedDevice() throws Exception {
        when(deviceService.create(any())).thenReturn(new DeviceResponse(1L, "rack-01", "server"));

        mockMvc.perform(post("/devices")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name": "rack-01", "type": "server"}
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("rack-01"))
                .andExpect(jsonPath("$.type").value("server"));
    }

    @Test
    void createReturns400WithEachFieldProblemAndNeverCallsTheService() throws Exception {
        mockMvc.perform(post("/devices")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name": "", "type": ""}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.title").value("Validation failed"))
                .andExpect(jsonPath("$.errors.name").value("name is required"))
                .andExpect(jsonPath("$.errors.type").value("type is required"));

        verify(deviceService, never()).create(any());
    }

    @Test
    void createReturns409WhenNameAlreadyExists() throws Exception {
        when(deviceService.create(any())).thenThrow(new DuplicateDeviceNameException("rack-01"));

        mockMvc.perform(post("/devices")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name": "rack-01", "type": "server"}
                                """))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.title").value("Duplicate device name"));
    }
}
