package com.energy.repository;

import com.energy.dto.ChartDataDTO;
import com.energy.entity.EnergyData;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface EnergyDataRepository extends JpaRepository<EnergyData, Long> {
    
    // Get latest N records for a device (for Line Chart)
    List<EnergyData> findTop10ByDeviceIdOrderByTimestampDesc(Long deviceId);
    
    // Delete all energy data for a device
    @Modifying
    void deleteByDeviceId(Long deviceId);

    // Aggregate total energy by building (for Pie Chart)
    @Query("SELECT new com.energy.dto.ChartDataDTO(b.name, SUM(e.energyKwh)) " +
           "FROM EnergyData e " +
           "JOIN e.device d " +
           "JOIN d.building b " +
           "GROUP BY b.name")
    List<ChartDataDTO> findEnergyUsageByBuilding();
}
