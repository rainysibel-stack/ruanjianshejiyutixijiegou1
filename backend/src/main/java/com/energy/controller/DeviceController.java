package com.energy.controller;

import com.energy.common.Result;
import com.energy.dto.DeviceDTO;
import com.energy.entity.Device;
import com.energy.service.DeviceService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/devices")
@CrossOrigin
public class DeviceController {

    @Autowired
    private DeviceService deviceService;

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public Result<Device> createDevice(@RequestBody DeviceDTO deviceDTO) {
        try {
            return Result.success(deviceService.createDevice(deviceDTO));
        } catch (Exception e) {
            return Result.error(400, e.getMessage());
        }
    }

    @GetMapping
    public Result<List<Device>> getAllDevices() {
        return Result.success(deviceService.getAllDevices());
    }

    @GetMapping("/{id}")
    public Result<Device> getDeviceById(@PathVariable Long id) {
        Device device = deviceService.getDeviceById(id);
        if (device == null) {
            return Result.error(404, "设备不存在");
        }
        return Result.success(device);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<Device> updateDevice(@PathVariable Long id, @RequestBody DeviceDTO deviceDTO) {
        try {
            return Result.success(deviceService.updateDevice(id, deviceDTO));
        } catch (Exception e) {
            return Result.error(400, e.getMessage());
        }
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<String> deleteDevice(@PathVariable Long id) {
        try {
            deviceService.deleteDevice(id);
            return Result.success("删除成功");
        } catch (Exception e) {
            return Result.error(400, e.getMessage());
        }
    }

    @PostMapping("/init")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<List<Device>> initDevices() {
        return Result.success(deviceService.initDevices());
    }
}
