import sys

file_path = "src/main/java/com/souss/ambulanceopti/service/MissionService.java"

with open(file_path, "r", encoding="utf-8") as f:
    content = f.read()

# remove the last }
content = content.strip()
if content.endswith("}"):
    content = content[:-1]

missing_methods = """
    public String createEmergencyMission(com.souss.ambulanceopti.controller.EmergencyRequest request) throws SQLException {
        if (request.getLatitude() == null || request.getLongitude() == null) {
            throw new IllegalArgumentException("Coordonnees GPS (latitude, longitude) requises.");
        }

        Mission mission = new Mission();
        mission.setStatus(MissionStatus.PENDING);
        if (request.getPatientId() != null) {
            mission.setPatientId(request.getPatientId());
        }
        mission.setPickupLatitude(request.getLatitude());
        mission.setPickupLongitude(request.getLongitude());
        mission.setPriorityLevel(1);
        mission.setMissionCode("URG-" + System.currentTimeMillis());
        mission.setNotes("Mission d'urgence creee via SOS patient");

        Mission saved = missionRepository.insert(mission);
        return saved.getId().toString();
    }

    public Mission getCurrentActiveMission() throws SQLException {
        return missionRepository.findActiveMission();
    }
}
"""

new_content = content + missing_methods

with open(file_path, "w", encoding="utf-8") as f:
    f.write(new_content)

print("Restoration complete")
