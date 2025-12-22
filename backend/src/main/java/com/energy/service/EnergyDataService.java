package com.energy.service;

import com.energy.dto.ChartDataDTO;
import com.energy.entity.EnergyData;
import java.util.List;

public interface EnergyDataService {
    EnergyData save(EnergyData energyData);
    List<EnergyData> getLatestData(Long deviceId);
    List<ChartDataDTO> getEnergyUsageByBuilding();
}
