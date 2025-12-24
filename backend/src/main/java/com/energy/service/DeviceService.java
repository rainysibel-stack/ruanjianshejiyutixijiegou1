package com.energy.service;

import com.energy.dto.DeviceDTO;
import com.energy.entity.Device;
import java.util.List;

public interface DeviceService {
    Device createDevice(DeviceDTO deviceDTO);
    List<Device> getAllDevices();
    Device getDeviceById(Long id);
    List<Device> initDevices(); // For initializing requirement data
    Device updateDevice(Long id, DeviceDTO deviceDTO);
    void deleteDevice(Long id);
}
