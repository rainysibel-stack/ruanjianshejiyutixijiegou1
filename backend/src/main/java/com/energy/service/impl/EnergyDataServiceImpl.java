package com.energy.service.impl;

import com.energy.dto.ChartDataDTO;
import com.energy.entity.EnergyData;
import com.energy.repository.EnergyDataRepository;
import com.energy.service.EnergyDataService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class EnergyDataServiceImpl implements EnergyDataService {

    @Autowired
    private EnergyDataRepository energyDataRepository;

    @Override
    public EnergyData save(EnergyData energyData) {
        return energyDataRepository.save(energyData);
    }

    @Override
    public List<EnergyData> getLatestData(Long deviceId) {
        return energyDataRepository.findTop10ByDeviceIdOrderByTimestampDesc(deviceId);
    }

    @Override
    public List<ChartDataDTO> getEnergyUsageByBuilding() {
        return energyDataRepository.findEnergyUsageByBuilding();
    }
}
