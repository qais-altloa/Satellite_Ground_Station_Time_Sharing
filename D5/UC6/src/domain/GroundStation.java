package domain;

public class GroundStation {
    private String stationId;
    private String name;
    private Double latitude;
    private Double longitude;
    private StationStatus status;
    private Boolean lastKnownLinkUp;
    private Integer capacity;

    public GroundStation() { }

    public GroundStation(String stationId, String name, StationStatus status, Boolean lastKnownLinkUp) {
        this.stationId = stationId;
        this.name = name;
        this.status = status;
        this.lastKnownLinkUp = lastKnownLinkUp;
    }

    public boolean isAvailable() {
        return status == StationStatus.AVAILABLE && Boolean.TRUE.equals(lastKnownLinkUp);
    }

    public String getStationId() { return stationId; }
    public void setStationId(String stationId) { this.stationId = stationId; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public Double getLatitude() { return latitude; }
    public void setLatitude(Double latitude) { this.latitude = latitude; }

    public Double getLongitude() { return longitude; }
    public void setLongitude(Double longitude) { this.longitude = longitude; }

    public StationStatus getStatus() { return status; }
    public void setStatus(StationStatus status) { this.status = status; }

    public Boolean getLastKnownLinkUp() { return lastKnownLinkUp; }
    public void setLastKnownLinkUp(Boolean lastKnownLinkUp) { this.lastKnownLinkUp = lastKnownLinkUp; }

    public Integer getCapacity() { return capacity; }
    public void setCapacity(Integer capacity) { this.capacity = capacity; }

    @Override
    public String toString() {
        return name + " (" + stationId + ")";
    }
}
