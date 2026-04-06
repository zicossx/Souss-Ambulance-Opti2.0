import sys

file_path = "src/main/java/com/souss/ambulanceopti/service/MissionService.java"

with open(file_path, "r", encoding="utf-8") as f:
    content = f.read()

target = """        Mission mission = new Mission();
        mission.setStatus(MissionStatus.PENDING);
        mission.setPickupLatitude(request.getLatitude());"""

replacement = """        Mission mission = new Mission();
        mission.setStatus(MissionStatus.PENDING);
        if (request.getPatientId() != null) {
            mission.setPatientId(request.getPatientId());
        }
        mission.setPickupLatitude(request.getLatitude());"""

new_content = content.replace(target, replacement)

with open(file_path, "w", encoding="utf-8") as f:
    f.write(new_content)

print("Modification complete")
