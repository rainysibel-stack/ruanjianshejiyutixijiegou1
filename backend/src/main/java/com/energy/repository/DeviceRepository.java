package com.energy.repository;

import com.energy.entity.Device;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface DeviceRepository extends JpaRepository<Device, Long> {
    Optional<Device> findBySn(String sn);
    boolean existsBySn(String sn);
    boolean existsByBuildingIdAndRoomNumberAndStatus(Long buildingId, String roomNumber, String status);
    boolean existsByBuildingId(Long buildingId);
}
