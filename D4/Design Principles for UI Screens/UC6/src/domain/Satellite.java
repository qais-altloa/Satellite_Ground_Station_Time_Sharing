package domain;

import java.util.ArrayList;
import java.util.List;

public class Satellite {
    private String satelliteId;
    private String noradId;
    private String name;
    private Integer missionPriority;
    private List<String> supportedBands = new ArrayList<>();

    public Satellite() { }

    public Satellite(String satelliteId, String name, Integer missionPriority) {
        this.satelliteId = satelliteId;
        this.name = name;
        this.missionPriority = missionPriority;
    }

    public void increasePriority() {
        if (missionPriority == null) {
            missionPriority = 0;
        }
        missionPriority = missionPriority + 1;
    }

    public boolean hasHigherPriorityThan(Satellite other) {
        return this.getMissionPriority() > other.getMissionPriority();
    }

    public String getSatelliteId() { return satelliteId; }
    public void setSatelliteId(String satelliteId) { this.satelliteId = satelliteId; }

    public String getNoradId() { return noradId; }
    public void setNoradId(String noradId) { this.noradId = noradId; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public int getMissionPriority() { return missionPriority == null ? 0 : missionPriority; }
    public void setMissionPriority(Integer missionPriority) { this.missionPriority = missionPriority; }

    public List<String> getSupportedBands() { return supportedBands; }
    public void setSupportedBands(List<String> supportedBands) { this.supportedBands = supportedBands; }

    @Override
    public String toString() {
        return name + " (" + satelliteId + ", priority " + getMissionPriority() + ")";
    }
}
