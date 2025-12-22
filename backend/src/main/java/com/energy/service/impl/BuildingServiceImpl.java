package com.energy.service.impl;

import com.energy.dto.BuildingDTO;
import com.energy.entity.Building;
import com.energy.repository.BuildingRepository;
import com.energy.service.BuildingService;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class BuildingServiceImpl implements BuildingService {

    @Autowired
    private BuildingRepository buildingRepository;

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
}
