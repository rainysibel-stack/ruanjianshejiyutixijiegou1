package com.energy.dto;

public class DeviceDTO {
    private Long id;
    private String name;
    private String sn;
    private String status;
    private Double ratedPower;
    private Long buildingId;
    private String buildingName;
    private String roomNumber;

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
    public Long getBuildingId() { return buildingId; }
    public void setBuildingId(Long buildingId) { this.buildingId = buildingId; }
    public String getBuildingName() { return buildingName; }
    public void setBuildingName(String buildingName) { this.buildingName = buildingName; }
    public String getRoomNumber() { return roomNumber; }
    public void setRoomNumber(String roomNumber) { this.roomNumber = roomNumber; }
}
