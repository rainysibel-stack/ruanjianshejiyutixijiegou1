package com.energy.pattern.factory;

import com.energy.entity.Alarm;
import com.energy.entity.Device;

// Pattern: Factory Pattern (Simple Factory)
// Intent: Define an interface for creating Alarm objects, centralizing object creation logic.
// This pattern encapsulates alarm creation and allows easy extension for new alarm types.
public class AlarmFactory {

    // Pattern: Factory Pattern - Factory Method
    // Creates different types of alarms based on the alarm type parameter
    public static Alarm createAlarm(String alarmType, Device device, Double value, String detail) {
        Alarm alarm = new Alarm();
        alarm.setDevice(device);
        alarm.setAlarmType(alarmType);
        alarm.setAlarmValue(value);
        alarm.setDetail(detail);
        return alarm;
    }

    // Pattern: Factory Pattern - Specialized factory methods for each alarm type
    public static Alarm createPowerOverloadAlarm(Device device, Double power, Double ratedPower) {
        String detail = String.format("功率超限告警: 当前功率 %.2fW 超过额定功率 %.2fW", power, ratedPower);
        return createAlarm("POWER_OVERLOAD", device, power, detail);
    }

    public static Alarm createVoltageUnstableAlarm(Device device, Double voltage) {
        String detail = String.format("电压不稳告警: 当前电压 %.2fV 偏离标准电压220V超过±10%%", voltage);
        return createAlarm("VOLTAGE_UNSTABLE", device, voltage, detail);
    }
}
