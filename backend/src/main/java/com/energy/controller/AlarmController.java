package com.energy.controller;

import com.energy.common.Result;
import com.energy.entity.Alarm;
import com.energy.service.AlarmService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/alarms")
@CrossOrigin
public class AlarmController {

    @Autowired
    private AlarmService alarmService;

    @GetMapping
    public Result<List<Alarm>> getAllAlarms() {
        return Result.success(alarmService.getAllAlarms());
    }

    @GetMapping("/device/{sn}")
    public Result<List<Alarm>> getAlarmsByDevice(@PathVariable String sn) {
        return Result.success(alarmService.getAlarmsByDeviceSn(sn));
    }
}
