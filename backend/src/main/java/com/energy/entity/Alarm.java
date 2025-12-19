package com.energy.entity;

import javax.persistence.*;
import java.util.Date;

@Entity
@Table(name = "alarm")
public class Alarm {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "device_id", nullable = false)
    private Device device;

    // POWER_OVERLOAD, VOLTAGE_UNSTABLE
    @Column(name = "alarm_type")
    private String alarmType;

    @Column(name = "alarm_value")
    private Double alarmValue;

    private String detail;

    @Column(name = "trigger_time")
    @Temporal(TemporalType.TIMESTAMP)
    private Date triggerTime;

    @PrePersist
    protected void onCreate() {
        triggerTime = new Date();
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Device getDevice() { return device; }
    public void setDevice(Device device) { this.device = device; }
    public String getAlarmType() { return alarmType; }
    public void setAlarmType(String alarmType) { this.alarmType = alarmType; }
    public Double getAlarmValue() { return alarmValue; }
    public void setAlarmValue(Double alarmValue) { this.alarmValue = alarmValue; }
    public String getDetail() { return detail; }
    public void setDetail(String detail) { this.detail = detail; }
    public Date getTriggerTime() { return triggerTime; }
    public void setTriggerTime(Date triggerTime) { this.triggerTime = triggerTime; }
}
