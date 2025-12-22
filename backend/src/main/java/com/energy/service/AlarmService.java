package com.energy.service;

import com.energy.entity.Alarm;
import java.util.List;

public interface AlarmService {
    Alarm createAlarm(Alarm alarm);
    List<Alarm> getAlarmsByDeviceSn(String sn);
    List<Alarm> getAllAlarms();
}
