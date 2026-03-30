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
}
