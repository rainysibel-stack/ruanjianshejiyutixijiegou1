package com.energy.controller;

import com.energy.common.Result;
import com.energy.dto.ChartDataDTO;
import com.energy.entity.EnergyData;
import com.energy.service.EnergyDataService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/energy-data")
@CrossOrigin
public class EnergyDataController {

    @Autowired
    private EnergyDataService energyDataService;

    @GetMapping("/latest/{deviceId}")
    public Result<List<EnergyData>> getLatestData(@PathVariable Long deviceId) {
        return Result.success(energyDataService.getLatestData(deviceId));
    }

    @GetMapping("/stats/building-usage")
    public Result<List<ChartDataDTO>> getBuildingUsageStats() {
        return Result.success(energyDataService.getEnergyUsageByBuilding());
    }
}
