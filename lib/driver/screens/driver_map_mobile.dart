import 'package:flutter/material.dart';
import 'package:flutter_map/flutter_map.dart';
import 'package:latlong2/latlong.dart';
import 'dart:math';
import '../../core/services/api_service.dart';

class DriverMapMobile extends StatefulWidget {
  const DriverMapMobile({super.key});

  @override
  State<DriverMapMobile> createState() => _DriverMapMobileState();
}

class _DriverMapMobileState extends State<DriverMapMobile> {
  List<Marker> ambulanceMarkers = [];
  bool isLoading = true;
  final Random _random = Random();

  @override
  void initState() {
    super.initState();
    _loadAmbulances();
  }

  Future<void> _loadAmbulances() async {
    try {
      final fetchedAmbulances = await ApiService.getAllAmbulances();
      final List<Marker> markers = [];

      for (var amb in fetchedAmbulances) {
        final int hospitalId = amb['currentHospitalId'] ?? 1;
        final String status = amb['status']?.toString() ?? 'UNKNOWN';
        
        double lat = 30.4075;
        double lng = -9.5828;

        if (hospitalId == 1) {
          lat += (_random.nextDouble() - 0.5) * 0.001;
          lng += (_random.nextDouble() - 0.5) * 0.001;
        } else {
          lat = 30.4278 + (_random.nextDouble() - 0.5) * 0.002;
          lng = -9.5981 + (_random.nextDouble() - 0.5) * 0.002;
        }

        Color markerColor;
        if (status == 'AVAILABLE') {
          markerColor = Colors.green;
        } else if (status == 'ON_MISSION') {
          markerColor = Colors.orange;
        } else {
          markerColor = Colors.grey;
        }

        markers.add(
          Marker(
            point: LatLng(lat, lng),
            width: 50.0,
            height: 50.0,
            child: GestureDetector(
              onTap: () => _showAmbulanceDetails(context, amb),
              child: Icon(
                Icons.airport_shuttle,
                color: markerColor,
                size: 40.0,
              ),
            ),
          ),
        );
      }

      setState(() {
        ambulanceMarkers = markers;
        isLoading = false;
      });
    } catch (e) {
      print('Erreur loadAmbulances: $e');
      setState(() => isLoading = false);
    }
  }

  void _showAmbulanceDetails(BuildContext context, dynamic ambulance) {
    final bool isOnMission = ambulance['status'] == 'ON_MISSION';

    showModalBottomSheet(
      context: context,
      shape: const RoundedRectangleBorder(
        borderRadius: BorderRadius.vertical(top: Radius.circular(20)),
      ),
      builder: (context) {
        return Padding(
          padding: const EdgeInsets.all(24.0),
          child: Column(
            mainAxisSize: MainAxisSize.min,
            crossAxisAlignment: CrossAxisAlignment.start,
            children: [
              Text(
                ambulance['model']?.toString() ?? 'Modèle Inconnu',
                style: const TextStyle(fontSize: 22, fontWeight: FontWeight.bold),
              ),
              const SizedBox(height: 8),
              Text(
                'Immatriculation: ${ambulance['registrationNumber']?.toString() ?? 'N/A'}',
                style: const TextStyle(fontSize: 16),
              ),
              const SizedBox(height: 16),
              Chip(
                label: Text(
                  ambulance['status']?.toString() ?? 'Inconnu',
                  style: const TextStyle(color: Colors.white, fontWeight: FontWeight.bold),
                ),
                backgroundColor: Colors.blueAccent,
              ),
              const SizedBox(height: 24),
              SizedBox(
                width: double.infinity,
                child: ElevatedButton(
                  onPressed: isOnMission ? null : () async {
                    try {
                      await ApiService.autoDispatchMission('c0f19a44-e7ea-4a30-843e-0d3aa5e74c01');
                      if (!context.mounted) return;
                      
                      Navigator.pop(context);
                      ScaffoldMessenger.of(context).showSnackBar(
                        const SnackBar(content: Text('Mission assignée avec succès !')),
                      );
                      
                      _loadAmbulances();
                    } catch (e) {
                      if (!context.mounted) return;
                      ScaffoldMessenger.of(context).showSnackBar(
                        const SnackBar(
                          content: Text('Erreur lors de l\'assignation'),
                          backgroundColor: Colors.red,
                        ),
                      );
                    }
                  },
                  style: ElevatedButton.styleFrom(
                    padding: const EdgeInsets.symmetric(vertical: 16),
                  ),
                  child: const Text('Assigner une mission', style: TextStyle(fontSize: 16)),
                ),
              ),
            ],
          ),
        );
      },
    );
  }

  @override
  Widget build(BuildContext context) {
    return Scaffold(
      appBar: AppBar(title: const Text('Carte des Ambulances')),
      body: isLoading 
          ? const Center(child: CircularProgressIndicator())
          : FlutterMap(
              options: const MapOptions(
                initialCenter: LatLng(30.4278, -9.5981), // Agadir
                initialZoom: 12.0,
              ),
              children: [
                TileLayer(
                  urlTemplate: 'https://tile.openstreetmap.org/{z}/{x}/{y}.png',
                  userAgentPackageName: 'com.souss.ambulanceopti',
                ),
                MarkerLayer(
                  markers: ambulanceMarkers,
                ),
              ],
            ),
    );
  }
}
