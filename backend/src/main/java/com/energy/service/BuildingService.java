package com.energy.service;

import com.energy.dto.BuildingDTO;
import com.energy.entity.Building;
import java.util.List;

public interface BuildingService {
    Building createBuilding(BuildingDTO buildingDTO);
    List<Building> getAllBuildings();
    Building getBuildingById(Long id);
    Building updateBuilding(Long id, BuildingDTO buildingDTO);
    void deleteBuilding(Long id);
}
