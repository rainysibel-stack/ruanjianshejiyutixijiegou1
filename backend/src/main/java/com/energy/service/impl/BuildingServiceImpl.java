package com.energy.service.impl;

import com.energy.dto.BuildingDTO;
import com.energy.entity.Building;
import com.energy.repository.BuildingRepository;
import com.energy.repository.DeviceRepository;
import com.energy.service.BuildingService;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class BuildingServiceImpl implements BuildingService {

    @Autowired
    private BuildingRepository buildingRepository;

    @Autowired
    private DeviceRepository deviceRepository;

    @Override
    public Building createBuilding(BuildingDTO buildingDTO) {
        Building building = new Building();
        BeanUtils.copyProperties(buildingDTO, building);
        return buildingRepository.save(building);
    }

    @Override
    public List<Building> getAllBuildings() {
        return buildingRepository.findAll();
    }

    @Override
    public Building getBuildingById(Long id) {
        return buildingRepository.findById(id).orElse(null);
    }

    @Override
    @Transactional
    public Building updateBuilding(Long id, BuildingDTO buildingDTO) {
        Building building = buildingRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("建筑不存在"));
        
        if (buildingDTO.getName() != null) {
            building.setName(buildingDTO.getName());
        }
        if (buildingDTO.getLocationCode() != null) {
            building.setLocationCode(buildingDTO.getLocationCode());
        }
        if (buildingDTO.getFloors() != null) {
            building.setFloors(buildingDTO.getFloors());
        }
        if (buildingDTO.getBuildingType() != null) {
            building.setBuildingType(buildingDTO.getBuildingType());
        }
        
        return buildingRepository.save(building);
    }

    @Override
    @Transactional
    public void deleteBuilding(Long id) {
        Building building = buildingRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("建筑不存在"));
        
        // Check if building has devices
        if (deviceRepository.existsByBuildingId(id)) {
            throw new RuntimeException("该建筑下还有设备，无法删除");
        }
        
        buildingRepository.delete(building);
    }
}
