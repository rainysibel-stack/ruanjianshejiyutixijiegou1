package com.energy.repository;

import com.energy.entity.Alarm;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AlarmRepository extends JpaRepository<Alarm, Long> {
    List<Alarm> findByDeviceSnOrderByTriggerTimeDesc(String sn);
    
    // Delete all alarms for a device
    @Modifying
    void deleteByDeviceId(Long deviceId);
}
