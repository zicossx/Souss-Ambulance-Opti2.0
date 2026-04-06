import 'dart:convert';
import 'package:flutter/foundation.dart';
import 'package:http/http.dart' as http;

class ApiService {
  static String get baseUrl {
    if (kIsWeb) {
      return 'http://localhost:8080/api';
    }
    if (defaultTargetPlatform == TargetPlatform.android) {
      return 'http://10.0.2.2:8080/api';
    }
    return 'http://localhost:8080/api';
  }

  static Future<List<dynamic>> getAllAmbulances() async {
    final url = Uri.parse('$baseUrl/ambulances/all');
    try {
      final response = await http.get(url, headers: {'Content-Type': 'application/json'});
      if (response.statusCode == 200) {
        return json.decode(response.body);
      } else {
        throw Exception('Failed to load all ambulances: ${response.statusCode}');
      }
    } catch (e) {
      print('Error getting all ambulances: $e');
      rethrow;
    }
  }

  static Future<List<dynamic>> getAvailableAmbulances() async {
    final url = Uri.parse('$baseUrl/ambulances/available');
    
    try {
      final response = await http.get(
        url, 
        headers: {'Content-Type': 'application/json'},
      );
      
      if (response.statusCode == 200) {
        return json.decode(response.body);
      } else {
        throw Exception('Failed to load ambulances: ${response.statusCode}');
      }
    } catch (e) {
      print('Error getting available ambulances: $e');
      rethrow;
    }
  }

  static Future<void> autoDispatchMission(String missionId) async {
    final url = Uri.parse('$baseUrl/missions/autodispatch');
    
    try {
      final response = await http.post(
        url,
        headers: {'Content-Type': 'application/json'},
        body: json.encode({'missionId': missionId}),
      );
      
      if (response.statusCode != 200 && response.statusCode != 201) {
        throw Exception('Failed to auto-dispatch mission: ${response.statusCode}');
      }
    } catch (e) {
      print('Error auto-dispatching mission: $e');
      rethrow;
    }
  }
  static Future<String> createEmergencyMission(double lat, double lng, String patientId) async {
    final url = Uri.parse('$baseUrl/missions/emergency');

    try {
      final response = await http.post(
        url,
        headers: {'Content-Type': 'application/json'},
        body: json.encode({'latitude': lat, 'longitude': lng, 'patientId': patientId}),
      );

      if (response.statusCode == 201 || response.statusCode == 200) {
        final data = json.decode(response.body);
        return data['missionId'] as String;
      } else {
        throw Exception('Failed to create emergency mission: ${response.statusCode}');
      }
    } catch (e) {
      print('Error creating emergency mission: $e');
      rethrow;
    }
  }

  static Future<void> completeMission(String missionId) async {
    final url = Uri.parse('$baseUrl/missions/$missionId/complete');

    try {
      final response = await http.post(
        url,
        headers: {'Content-Type': 'application/json'},
      );

      if (response.statusCode != 200 && response.statusCode != 204) {
        throw Exception('Failed to complete mission: ${response.statusCode}');
      }
    } catch (e) {
      print('Error completing mission: $e');
      rethrow;
    }
  }

  static Future<Map<String, dynamic>?> getActiveMission() async {
    final url = Uri.parse('$baseUrl/missions/active');

    try {
      final response = await http.get(
        url,
        headers: {'Content-Type': 'application/json'},
      );

      if (response.statusCode == 200) {
        return json.decode(response.body);
      } else if (response.statusCode == 404) {
        return null;
      } else {
        throw Exception('Failed to load active mission: ${response.statusCode}');
      }
    } catch (e) {
      print('Error getting active mission: $e');
      rethrow;
    }
  }

  static Future<List<dynamic>> getAllActiveMissions() async {
    final url = Uri.parse('$baseUrl/missions/active/all');

    try {
      final response = await http.get(
        url,
        headers: {'Content-Type': 'application/json'},
      );

      if (response.statusCode == 200) {
        return json.decode(response.body);
      } else {
        throw Exception('Failed to load active missions: ${response.statusCode}');
      }
    } catch (e) {
      print('Error getting all active missions: $e');
      rethrow;
    }
  }

  // --- Auth Endpoints ---

  static Future<Map<String, dynamic>> registerPatient(Map<String, dynamic> data) async {
    final url = Uri.parse('$baseUrl/auth/patient/register');
    final res = await http.post(url, headers: {'Content-Type': 'application/json'}, body: json.encode(data));
    if (res.statusCode == 201 || res.statusCode == 200) {
      return json.decode(res.body);
    } else {
      throw Exception('Erreur d\'inscription : ${res.body}');
    }
  }

  static Future<void> updatePatientProfile(String id, int? age, String? bloodType) async {
    final url = Uri.parse('$baseUrl/patients/$id/profile');
    final res = await http.put(
      url, 
      headers: {'Content-Type': 'application/json'}, 
      body: json.encode({
        if (age != null) 'age': age,
        if (bloodType != null) 'bloodType': bloodType,
      })
    );
    if (res.statusCode != 200) {
      throw Exception('Failed to update profile: ${res.body}');
    }
  }

  static Future<Map<String, dynamic>> loginPatient(String phone, String password) async {
    final url = Uri.parse('$baseUrl/auth/patient/login');
    final res = await http.post(url, headers: {'Content-Type': 'application/json'}, body: json.encode({
      'phone': phone,
      'password': password
    }));
    if (res.statusCode == 200) {
      return json.decode(res.body);
    } else {
      throw Exception('Identifiants incorrects');
    }
  }

  static Future<Map<String, dynamic>> registerDriver(Map<String, dynamic> data) async {
    final url = Uri.parse('$baseUrl/auth/driver/register');
    final res = await http.post(url, headers: {'Content-Type': 'application/json'}, body: json.encode(data));
    if (res.statusCode == 201 || res.statusCode == 200) {
      return json.decode(res.body);
    } else {
      throw Exception('Erreur d\'inscription : ${res.body}');
    }
  }

  static Future<Map<String, dynamic>> loginDriver(String licenseNumber, String password) async {
    final url = Uri.parse('$baseUrl/auth/driver/login');
    final res = await http.post(url, headers: {'Content-Type': 'application/json'}, body: json.encode({
      'licenseNumber': licenseNumber,
      'password': password
    }));
    if (res.statusCode == 200) {
      return json.decode(res.body);
    } else {
      throw Exception('Identifiants incorrects');
    }
  }

  static Future<String> registerHospital(Map<String, dynamic> data) async {
    final url = Uri.parse('$baseUrl/auth/hospital/register');
    final res = await http.post(url, headers: {'Content-Type': 'application/json'}, body: json.encode(data));
    if (res.statusCode == 201 || res.statusCode == 200) {
      final jsonRes = json.decode(res.body);
      return jsonRes['id'].toString();
    } else {
      throw Exception('Erreur d\'inscription : ${res.body}');
    }
  }

  static Future<String> loginHospital(String code, String password) async {
    final url = Uri.parse('$baseUrl/auth/hospital/login');
    final res = await http.post(url, headers: {'Content-Type': 'application/json'}, body: json.encode({
      'code': code,
      'password': password
    }));
    if (res.statusCode == 200) {
      final jsonRes = json.decode(res.body);
      return jsonRes['id'].toString();
    } else {
      throw Exception('Identifiants incorrects');
    }
  }
}
