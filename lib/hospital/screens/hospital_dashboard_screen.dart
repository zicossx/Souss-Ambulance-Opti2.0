import 'dart:async';
import 'package:flutter/material.dart';
import 'package:flutter_map/flutter_map.dart';
import 'package:latlong2/latlong.dart';
import '../../core/services/api_service.dart';

class HospitalDashboardScreen extends StatefulWidget {
  const HospitalDashboardScreen({Key? key}) : super(key: key);

  @override
  _HospitalDashboardScreenState createState() => _HospitalDashboardScreenState();
}

class _HospitalDashboardScreenState extends State<HospitalDashboardScreen> {
  List<dynamic> ambulances = [];
  List<dynamic> activeMissions = [];
  bool isLoading = true;
  Timer? _timer;

  @override
  void initState() {
    super.initState();
    _fetchData();
    _timer = Timer.periodic(const Duration(seconds: 3), (timer) {
      _refreshDataSilent();
    });
  }

  @override
  void dispose() {
    _timer?.cancel();
    super.dispose();
  }

  Future<void> _fetchData() async {
    setState(() => isLoading = true);
    try {
      final results = await Future.wait([
        ApiService.getAllAmbulances(),
        ApiService.getAllActiveMissions(),
      ]);
      setState(() {
        ambulances = results[0];
        activeMissions = results[1];
        isLoading = false;
      });
    } catch (e) {
      print('Error fetching dashboard data: $e');
      setState(() => isLoading = false);
      if (mounted) {
        ScaffoldMessenger.of(context).showSnackBar(
          const SnackBar(content: Text('Erreur de chargement des données. Veuillez réessayer.')),
        );
      }
    }
  }

  Future<void> _refreshDataSilent() async {
    try {
      final results = await Future.wait([
        ApiService.getAllAmbulances(),
        ApiService.getAllActiveMissions(),
      ]);
      if (mounted) {
        setState(() {
          ambulances = results[0];
          activeMissions = results[1];
        });
      }
    } catch (e) {
      print('Error refreshing data: $e');
    }
  }

  @override
  Widget build(BuildContext context) {
    return Scaffold(
      body: Row(
        children: [
          // Left Panel
          Container(
            width: 300,
            color: Colors.grey[100],
            child: Column(
              children: [
                Container(
                  padding: const EdgeInsets.all(16),
                  color: Colors.blue[800],
                  width: double.infinity,
                  child: const Text(
                    'Tour de Contrôle\nSouss-Massa',
                    style: TextStyle(
                      color: Colors.white,
                      fontSize: 18,
                      fontWeight: FontWeight.bold,
                    ),
                    textAlign: TextAlign.center,
                  ),
                ),
                Padding(
                  padding: const EdgeInsets.all(16.0),
                  child: ElevatedButton.icon(
                    icon: const Icon(Icons.refresh),
                    label: const Text('Actualiser la Tour'),
                    onPressed: isLoading ? null : _fetchData,
                    style: ElevatedButton.styleFrom(
                      minimumSize: const Size(double.infinity, 50),
                    ),
                  ),
                ),
                if (isLoading)
                  const Padding(
                    padding: EdgeInsets.all(16.0),
                    child: Center(child: CircularProgressIndicator()),
                  )
                else ...[
                  // Ambulances Section
                  _buildSectionHeader('État de la flotte'),
                  Expanded(
                    child: ListView.builder(
                      itemCount: ambulances.length,
                      itemBuilder: (context, index) {
                        final amb = ambulances[index];
                        final status = amb['status'];
                        final lat = amb['currentLatitude'] ?? amb['latitude'] ?? 'N/A';
                        final lng = amb['currentLongitude'] ?? amb['longitude'] ?? 'N/A';
                        return ListTile(
                          leading: CircleAvatar(
                            backgroundColor: _getAmbulanceStatusColor(status),
                            radius: 10,
                          ),
                          title: Text(
                            amb['plateNumber'] ?? 'Ambulance',
                            style: const TextStyle(fontWeight: FontWeight.bold, color: Colors.black87),
                          ),
                          subtitle: Text(
                            '${status ?? 'Inconnu'}\nLat: $lat | Lng: $lng',
                            style: const TextStyle(color: Colors.black87),
                          ),
                        );
                      },
                    ),
                  ),
                  const Divider(height: 1),
                  // Active Incidents Section
                  _buildSectionHeader('Urgences Actives'),
                  Expanded(
                    child: ListView.builder(
                      itemCount: activeMissions.length,
                      itemBuilder: (context, index) {
                        final mission = activeMissions[index];
                        // Mettre en évidence le patient s'il est dispo, sinon le code.
                        final title = (mission['patientName'] != null && mission['patientName'].toString().isNotEmpty)
                            ? mission['patientName']
                            : (mission['missionCode'] ?? 'Urgence');
                        
                        return ListTile(
                          leading: const Icon(Icons.warning_amber_rounded, color: Colors.red, size: 28),
                          title: Text(
                            title,
                            style: const TextStyle(fontWeight: FontWeight.bold, color: Colors.black87),
                          ),
                          subtitle: Text(
                            'Status: ${mission['status']}',
                            style: const TextStyle(color: Colors.black87),
                          ),
                        );
                      },
                    ),
                  ),
                ]
              ],
            ),
          ),
          // Right Panel - Map
          Expanded(
            child: FlutterMap(
              options: MapOptions(
                initialCenter: const LatLng(30.3342, -9.3976), // Ait Melloul
                initialZoom: 13.0,
              ),
              children: [
                TileLayer(
                  urlTemplate: 'https://tile.openstreetmap.org/{z}/{x}/{y}.png',
                  userAgentPackageName: 'com.souss.ambulanceopti',
                ),
                MarkerLayer(
                  markers: [
                    Marker(
                      point: const LatLng(30.3342, -9.3976),
                      width: 50,
                      height: 50,
                      child: const Icon(
                        Icons.local_hospital,
                        color: Colors.blue,
                        size: 50,
                      ),
                    ),
                    ..._buildAmbulanceMarkers(),
                    ..._buildMissionMarkers(),
                  ],
                ),
              ],
            ),
          ),
        ],
      ),
    );
  }

  Widget _buildSectionHeader(String title) {
    return Container(
      padding: const EdgeInsets.symmetric(vertical: 12, horizontal: 16),
      color: Colors.blueGrey[50],
      width: double.infinity,
      child: Text(
        title,
        style: const TextStyle(fontWeight: FontWeight.bold, fontSize: 16, color: Colors.blueGrey),
      ),
    );
  }

  Color _getAmbulanceStatusColor(String? status) {
    switch (status) {
      case 'AVAILABLE':
      case 'available':
        return Colors.green;
      case 'ON_MISSION':
      case 'on_mission':
        return Colors.orange;
      case 'MAINTENANCE':
      case 'maintenance':
        return Colors.red;
      default:
        return Colors.grey;
    }
  }

  List<Marker> _buildAmbulanceMarkers() {
    final List<Marker> markers = [];
    for (var amb in ambulances) {
      final rawLat = amb['currentLatitude'] ?? amb['latitude'];
      final rawLng = amb['currentLongitude'] ?? amb['longitude'];
      
      if (rawLat == null || rawLng == null) continue;
      
      final double? lat = double.tryParse(rawLat.toString());
      final double? lng = double.tryParse(rawLng.toString());
      
      if (lat == null || lng == null) continue;
      markers.add(
        Marker(
          point: LatLng(lat, lng),
          width: 50,
          height: 50,
          child: Container(
            decoration: const BoxDecoration(
              color: Colors.white,
              shape: BoxShape.circle,
              boxShadow: [
                BoxShadow(
                  color: Colors.black26,
                  blurRadius: 4,
                )
              ]
            ),
            child: const Icon(
              Icons.airport_shuttle,
              color: Colors.green,
              size: 40,
            ),
          ),
        )
      );
    }
    return markers;
  }

  List<Marker> _buildMissionMarkers() {
    return activeMissions.where((m) => m['pickupLatitude'] != null && m['pickupLongitude'] != null).map((m) {
      final double lat = (m['pickupLatitude'] is int) ? (m['pickupLatitude'] as int).toDouble() : (m['pickupLatitude'] as double);
      final double lng = (m['pickupLongitude'] is int) ? (m['pickupLongitude'] as int).toDouble() : (m['pickupLongitude'] as double);
      return Marker(
        point: LatLng(lat, lng),
        width: 50,
        height: 50,
        child: const Icon(
          Icons.warning_amber_rounded,
          color: Colors.red,
          size: 50,
        ),
      );
    }).toList();
  }
}
