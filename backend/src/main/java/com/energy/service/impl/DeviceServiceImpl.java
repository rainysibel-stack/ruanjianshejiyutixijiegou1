package com.energy.service.impl;

import com.energy.dto.DeviceDTO;
import com.energy.entity.Building;
import com.energy.entity.Device;
import com.energy.repository.AlarmRepository;
import com.energy.repository.BuildingRepository;
import com.energy.repository.DeviceRepository;
import com.energy.repository.EnergyDataRepository;
import com.energy.service.DeviceService;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class DeviceServiceImpl implements DeviceService {

    @Autowired
    private DeviceRepository deviceRepository;

    @Autowired
    private BuildingRepository buildingRepository;

    @Autowired
    private EnergyDataRepository energyDataRepository;

    @Autowired
    private AlarmRepository alarmRepository;

    @Override
    @Transactional
    public Device createDevice(DeviceDTO deviceDTO) {
        // Validation: Unique SN
        if (deviceRepository.existsBySn(deviceDTO.getSn())) {
            throw new RuntimeException("Device SN already exists: " + deviceDTO.getSn());
        }

        // Validation: One active device per room
        if ("ONLINE".equals(deviceDTO.getStatus()) && 
            deviceRepository.existsByBuildingIdAndRoomNumberAndStatus(
                deviceDTO.getBuildingId(), deviceDTO.getRoomNumber(), "ONLINE")) {
            throw new RuntimeException("Room " + deviceDTO.getRoomNumber() + " already has an active device");
        }

        Building building = buildingRepository.findById(deviceDTO.getBuildingId())
                .orElseThrow(() -> new RuntimeException("Building not found"));

        Device device = new Device();
        BeanUtils.copyProperties(deviceDTO, device);
        device.setBuilding(building);
        
        return deviceRepository.save(device);
    }

    @Override
    public List<Device> getAllDevices() {
        return deviceRepository.findAll();
    }

    @Override
    public Device getDeviceById(Long id) {
        return deviceRepository.findById(id).orElse(null);
    }

    @Override
    @Transactional
    public Device updateDevice(Long id, DeviceDTO deviceDTO) {
        Device device = deviceRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("设备不存在"));

        // If SN is being changed, check uniqueness
        if (deviceDTO.getSn() != null && !deviceDTO.getSn().equals(device.getSn())) {
            if (deviceRepository.existsBySn(deviceDTO.getSn())) {
                throw new RuntimeException("设备序列号已存在: " + deviceDTO.getSn());
            }
            device.setSn(deviceDTO.getSn());
        }

        if (deviceDTO.getName() != null) {
            device.setName(deviceDTO.getName());
        }
        if (deviceDTO.getStatus() != null) {
            device.setStatus(deviceDTO.getStatus());
        }
        if (deviceDTO.getRatedPower() != null) {
            device.setRatedPower(deviceDTO.getRatedPower());
        }
        if (deviceDTO.getRoomNumber() != null) {
            device.setRoomNumber(deviceDTO.getRoomNumber());
        }
        if (deviceDTO.getBuildingId() != null) {
            Building building = buildingRepository.findById(deviceDTO.getBuildingId())
                    .orElseThrow(() -> new RuntimeException("建筑不存在"));
            device.setBuilding(building);
        }

        return deviceRepository.save(device);
    }

    @Override
    @Transactional
    public void deleteDevice(Long id) {
        Device device = deviceRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("设备不存在"));
        
        // Delete related energy data first
        energyDataRepository.deleteByDeviceId(id);
        
        // Delete related alarms
        alarmRepository.deleteByDeviceId(id);
        
        // Now delete the device
        deviceRepository.delete(device);
    }

    @Override
    @Transactional
    public List<Device> initDevices() {
        // 1. Ensure Buildings Exist
        Building qiuYuan = createOrGetBuilding("楸苑宿舍三号楼", "B_QIU", 6, "DORMITORY");
        Building liXing = createOrGetBuilding("力行楼", "B_LIXING", 5, "TEACHING");
        Building softSchool = createOrGetBuilding("软件学院楼", "B_SOFT", 10, "TEACHING");
        Building library = createOrGetBuilding("图书馆", "B_LIB", 4, "PUBLIC");

        // 2. Ensure Devices Exist
        createOrGetDevice("宿舍智能电表-01", "METER_QIU_301", 1000.0, qiuYuan, "301");
        createOrGetDevice("宿舍智能电表-02", "METER_QIU_302", 1000.0, qiuYuan, "302");
        createOrGetDevice("宿舍智能电表-03", "METER_QIU_303", 1000.0, qiuYuan, "303");

        createOrGetDevice("教室智能电表-01", "METER_LIXING_101", 3500.0, liXing, "101");
        createOrGetDevice("教室智能电表-02", "METER_LIXING_102", 3500.0, liXing, "102");
        createOrGetDevice("阶梯教室主控表", "METER_LIXING_205", 7000.0, liXing, "205");

        createOrGetDevice("实验室专用电表", "METER_SOFT_LAB1", 12000.0, softSchool, "306");
        createOrGetDevice("办公室电表", "METER_SOFT_OFFICE", 4000.0, softSchool, "402");

        createOrGetDevice("公共区域电表", "METER_LIB_HALL", 6000.0, library, "一楼大厅");
        createOrGetDevice("阅览室电表", "METER_LIB_READ", 3000.0, library, "三楼阅览室");

        return getAllDevices();
    }

    private Building createOrGetBuilding(String name, String locationCode, Integer floors, String type) {
        // Simplified check by name or location code could be added to Repository
        // Here we just check if any building exists with that name (not efficient but fine for init)
        return buildingRepository.findAll().stream()
                .filter(b -> b.getName().equals(name))
                .findFirst()
                .orElseGet(() -> {
                    Building b = new Building();
                    b.setName(name);
                    b.setLocationCode(locationCode);
                    b.setFloors(floors);
                    b.setBuildingType(type);
                    return buildingRepository.save(b);
                });
    }

    private void createOrGetDevice(String name, String sn, Double ratedPower, Building building, String room) {
        if (!deviceRepository.existsBySn(sn)) {
            Device d = new Device();
            d.setName(name);
            d.setSn(sn);
            d.setStatus("ONLINE");
            d.setRatedPower(ratedPower);
            d.setBuilding(building);
            d.setRoomNumber(room);
            deviceRepository.save(d);
        }
    }
}
