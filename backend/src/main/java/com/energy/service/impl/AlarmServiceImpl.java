package com.energy.service.impl;

import com.energy.entity.Alarm;
import com.energy.repository.AlarmRepository;
import com.energy.service.AlarmService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AlarmServiceImpl implements AlarmService {

    @Autowired
    private AlarmRepository alarmRepository;

    @Override
    public Alarm createAlarm(Alarm alarm) {
        return alarmRepository.save(alarm);
    }

    @Override
    public List<Alarm> getAlarmsByDeviceSn(String sn) {
        return alarmRepository.findByDeviceSnOrderByTriggerTimeDesc(sn);
    }

    @Override
    public List<Alarm> getAllAlarms() {
        return alarmRepository.findAll();
    }
}
