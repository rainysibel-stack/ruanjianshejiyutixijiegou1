package com.energy.controller;

import com.energy.common.Result;
import com.energy.dto.BuildingDTO;
import com.energy.entity.Building;
import com.energy.service.BuildingService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/buildings")
@CrossOrigin
public class BuildingController {

    @Autowired
    private BuildingService buildingService;

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public Result<Building> createBuilding(@RequestBody BuildingDTO buildingDTO) {
        return Result.success(buildingService.createBuilding(buildingDTO));
    }

    @GetMapping
    public Result<List<Building>> getAllBuildings() {
        return Result.success(buildingService.getAllBuildings());
    }

    @GetMapping("/{id}")
    public Result<Building> getBuildingById(@PathVariable Long id) {
        Building building = buildingService.getBuildingById(id);
        if (building == null) {
            return Result.error(404, "建筑不存在");
        }
        return Result.success(building);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<Building> updateBuilding(@PathVariable Long id, @RequestBody BuildingDTO buildingDTO) {
        try {
            return Result.success(buildingService.updateBuilding(id, buildingDTO));
        } catch (Exception e) {
            return Result.error(400, e.getMessage());
        }
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<String> deleteBuilding(@PathVariable Long id) {
        try {
            buildingService.deleteBuilding(id);
            return Result.success("删除成功");
        } catch (Exception e) {
            return Result.error(400, e.getMessage());
        }
    }
}
