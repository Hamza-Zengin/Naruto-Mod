package com.sekwah.narutomod.capabilities.data;

import com.sekwah.narutomod.capabilities.MissionLogic;
import com.sekwah.narutomod.capabilities.NinjaData;
import com.sekwah.narutomod.capabilities.NinjaMission;

/**
 * Manages active mission state, validation, and lifecycle delegation for {@link NinjaData}.
 */
public class NinjaMissionData {

    public void reset(NinjaData data) {
        data.activeMissionId = "";
        data.missionProgress = 0;
        data.completedMissionsCount = 0;
        data.missionStatus = "NONE";
    }

    public String getActiveMissionId(NinjaData data) {
        return data.activeMissionId != null ? data.activeMissionId : "";
    }

    public void setActiveMissionId(NinjaData data, String missionId) {
        data.activeMissionId = missionId != null ? missionId : "";
    }

    public void setMissionProgress(NinjaData data, int progress) {
        MissionLogic.setMissionProgress(data, progress);
    }

    public void setCompletedMissionsCount(NinjaData data, int count) {
        data.completedMissionsCount = Math.max(0, count);
    }

    public String getMissionStatus(NinjaData data) {
        return data.missionStatus != null ? data.missionStatus : NinjaMission.MissionStatus.NONE.name();
    }

    public void setMissionStatus(NinjaData data, String status) {
        data.missionStatus = status != null ? status : NinjaMission.MissionStatus.NONE.name();
    }

    public boolean acceptMission(NinjaData data, NinjaMission mission) {
        return MissionLogic.acceptMission(data, mission);
    }

    public boolean incrementMissionProgress(NinjaData data, int amount) {
        return MissionLogic.incrementMissionProgress(data, amount);
    }

    public void abandonMission(NinjaData data) {
        MissionLogic.abandonMission(data);
    }

    public boolean claimMissionReward(NinjaData data) {
        return MissionLogic.claimMissionReward(data);
    }
}
