package com.energy.pattern.observer.impl;

import com.energy.entity.Alarm;
import com.energy.entity.EnergyData;
import com.energy.pattern.factory.AlarmFactory;
import com.energy.pattern.observer.EnergyDataObserver;
import com.energy.service.AlarmService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

// Pattern: Observer Pattern (Concrete Observer)
// Intent: Maintain a reference to a ConcreteSubject object and update state to verify/react to subject's state.
// This class observes energy data changes and triggers alarm creation when anomalies are detected.
@Component
public class AlarmMonitor implements EnergyDataObserver {

    @Autowired
    private AlarmService alarmService;

    @Override
    public void update(EnergyData data) {
        checkAndCreateAlarm(data);
    }

    private void checkAndCreateAlarm(EnergyData data) {
        Double ratedPower = data.getDevice().getRatedPower();
        
        // Check 1: Power Overload (Limit is Rated Power)
        if (data.getPower() > ratedPower) {
            // Pattern: Factory Pattern - Use AlarmFactory to create alarm objects
            Alarm alarm = AlarmFactory.createPowerOverloadAlarm(
                data.getDevice(), data.getPower(), ratedPower);
            alarmService.createAlarm(alarm);
            System.out.println("ALARM GENERATED: " + alarm.getDetail());
        }

        // Check 2: Voltage Instability (Standard 220V +/- 10% => 198V - 242V)
        if (data.getVoltage() < 198 || data.getVoltage() > 242) {
            // Pattern: Factory Pattern - Use AlarmFactory to create alarm objects
            Alarm alarm = AlarmFactory.createVoltageUnstableAlarm(
                data.getDevice(), data.getVoltage());
            alarmService.createAlarm(alarm);
            System.out.println("ALARM GENERATED: " + alarm.getDetail());
        }
    }
}
