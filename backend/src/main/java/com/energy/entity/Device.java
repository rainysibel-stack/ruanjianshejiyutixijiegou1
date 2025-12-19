package com.energy.entity;

import javax.persistence.*;
import java.util.Date;

@Entity
@Table(name = "device")
public class Device {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false, unique = true)
    private String sn;

    // ONLINE, OFFLINE
    private String status;

    @Column(name = "rated_power")
    private Double ratedPower;

    @ManyToOne
    @JoinColumn(name = "building_id", nullable = false)
    private Building building;

    @Column(name = "room_number")
    private String roomNumber;

    @Column(name = "create_time")
    @Temporal(TemporalType.TIMESTAMP)
    private Date createTime;

    @PrePersist
    protected void onCreate() {
        createTime = new Date();
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getSn() { return sn; }
    public void setSn(String sn) { this.sn = sn; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public Double getRatedPower() { return ratedPower; }
    public void setRatedPower(Double ratedPower) { this.ratedPower = ratedPower; }
    public Building getBuilding() { return building; }
    public void setBuilding(Building building) { this.building = building; }
    public String getRoomNumber() { return roomNumber; }
    public void setRoomNumber(String roomNumber) { this.roomNumber = roomNumber; }
    public Date getCreateTime() { return createTime; }
    public void setCreateTime(Date createTime) { this.createTime = createTime; }
}
