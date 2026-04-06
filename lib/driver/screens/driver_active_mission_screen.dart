import 'dart:async';
import 'package:flutter/material.dart';
import 'package:flutter_map/flutter_map.dart';
import 'package:latlong2/latlong.dart';
import '../../core/services/api_service.dart';

class DriverActiveMissionScreen extends StatefulWidget {
  final String missionId;
  final double pickupLatitude;
  final double pickupLongitude;
  final String? patientFirstName;
  final String? patientLastName;
  final String? patientPhone;

  const DriverActiveMissionScreen({
    super.key,
    required this.missionId,
    required this.pickupLatitude,
    required this.pickupLongitude,
    this.patientFirstName,
    this.patientLastName,
    this.patientPhone,
  });

  @override
  State<DriverActiveMissionScreen> createState() => _DriverActiveMissionScreenState();
}

class _DriverActiveMissionScreenState extends State<DriverActiveMissionScreen> {
  bool _isLoading = false;
  Timer? _timer;
  double? _ambulanceLat;
  double? _ambulanceLng;

  @override
  void initState() {
    super.initState();
    _fetchAmbulancePosition();
    _timer = Timer.periodic(const Duration(seconds: 3), (timer) {
      _fetchAmbulancePosition();
    });
  }

  @override
  void dispose() {
    _timer?.cancel();
    super.dispose();
  }

  Future<void> _fetchAmbulancePosition() async {
    try {
      final mission = await ApiService.getActiveMission();
      if (mission != null && mounted) {
        final currentLat = mission['currentLatitude'];
        final currentLng = mission['currentLongitude'];
        
        if (currentLat != null && currentLng != null) {
          setState(() {
            _ambulanceLat = (currentLat is int) ? currentLat.toDouble() : (currentLat as double);
            _ambulanceLng = (currentLng is int) ? currentLng.toDouble() : (currentLng as double);
          });
        }
      } else if (mission == null && mounted) {
        // Mission stopped from somewhere else? Stop timer just in case.
        _timer?.cancel();
      }
    } catch (e) {
      print('Error polling ambulance position: $e');
    }
  }

  Future<void> _completeMission() async {
    setState(() {
      _isLoading = true;
    });

    try {
      await ApiService.completeMission(widget.missionId);
      
      if (mounted) {
        ScaffoldMessenger.of(context).showSnackBar(
          const SnackBar(
            content: Text('Mission clôturée. Vous êtes de nouveau disponible.'),
            backgroundColor: Colors.green,
          ),
        );
        // Rediriger le chauffeur vers l'écran d'accueil (en dépilant jusqu'à la racine)
        Navigator.of(context).popUntil((route) => route.isFirst);
      }
    } catch (e) {
      if (mounted) {
        ScaffoldMessenger.of(context).showSnackBar(
          SnackBar(
            content: Text('Erreur: Impossible de clôturer la mission ($e)'),
            backgroundColor: Colors.red,
          ),
        );
      }
    } finally {
      if (mounted) {
        setState(() {
          _isLoading = false;
        });
      }
    }
  }

  @override
  Widget build(BuildContext context) {
    final patientLocation = LatLng(widget.pickupLatitude, widget.pickupLongitude);
    final patientName = (widget.patientFirstName != null || widget.patientLastName != null)
        ? '${widget.patientFirstName ?? ''} ${widget.patientLastName ?? ''}'.trim()
        : 'Patient Inconnu';
    final patientPhone = widget.patientPhone ?? 'Pas de numéro';

    return Scaffold(
      appBar: AppBar(
        title: const Text(
          'URGENCE EN COURS',
          style: TextStyle(
            color: Colors.white,
            fontWeight: FontWeight.bold,
          ),
        ),
        backgroundColor: Colors.red,
        iconTheme: const IconThemeData(color: Colors.white),
      ),
      body: Column(
        children: [
          // En-tête du patient dynamique
          Container(
            padding: const EdgeInsets.all(16),
            color: Colors.white,
            child: Row(
              children: [
                const CircleAvatar(
                  backgroundColor: Colors.redAccent,
                  child: Icon(Icons.person, color: Colors.white),
                ),
                const SizedBox(width: 16),
                Expanded(
                  child: Column(
                    crossAxisAlignment: CrossAxisAlignment.start,
                    children: [
                      Text(
                        patientName,
                        style: const TextStyle(fontSize: 18, fontWeight: FontWeight.bold),
                      ),
                      const SizedBox(height: 4),
                      Row(
                        children: [
                          const Icon(Icons.phone, size: 16, color: Colors.grey),
                          const SizedBox(width: 4),
                          Text(
                            patientPhone,
                            style: const TextStyle(color: Colors.grey, fontSize: 14),
                          ),
                        ],
                      ),
                    ],
                  ),
                ),
              ],
            ),
          ),
          Expanded(
            child: FlutterMap(
              options: MapOptions(
                initialCenter: patientLocation,
                initialZoom: 15.0,
              ),
              children: [
                TileLayer(
                  urlTemplate: 'https://tile.openstreetmap.org/{z}/{x}/{y}.png',
                ),
                MarkerLayer(
                  markers: [
                    Marker(
                      point: patientLocation,
                      width: 50,
                      height: 50,
                      child: const Icon(
                        Icons.warning,
                        color: Colors.red,
                        size: 50,
                      ),
                    ),
                    if (_ambulanceLat != null && _ambulanceLng != null)
                      Marker(
                        point: LatLng(_ambulanceLat!, _ambulanceLng!),
                        width: 50,
                        height: 50,
                        child: Container(
                          decoration: const BoxDecoration(
                            color: Colors.white,
                            shape: BoxShape.circle,
                            boxShadow: [
                              BoxShadow(color: Colors.black26, blurRadius: 4)
                            ],
                          ),
                          child: const Icon(
                            Icons.airport_shuttle,
                            color: Colors.green,
                            size: 40,
                          ),
                        ),
                      ),
                  ],
                ),
              ],
            ),
          ),
          Container(
            padding: const EdgeInsets.all(24),
            decoration: const BoxDecoration(
              color: Colors.white,
              boxShadow: [
                BoxShadow(
                  color: Colors.black12,
                  blurRadius: 10,
                  offset: Offset(0, -5),
                ),
              ],
            ),
            child: SafeArea(
              child: SizedBox(
                width: double.infinity,
                height: 56,
                child: ElevatedButton(
                  onPressed: _isLoading ? null : _completeMission,
                  style: ElevatedButton.styleFrom(
                    backgroundColor: Colors.green,
                    foregroundColor: Colors.white,
                    shape: RoundedRectangleBorder(
                      borderRadius: BorderRadius.circular(12),
                    ),
                  ),
                  child: _isLoading
                      ? const SizedBox(
                          width: 24,
                          height: 24,
                          child: CircularProgressIndicator(
                            color: Colors.white,
                            strokeWidth: 3,
                          ),
                        )
                      : const Text(
                          'MISSION TERMINÉE',
                          style: TextStyle(
                            fontSize: 18,
                            fontWeight: FontWeight.bold,
                          ),
                        ),
                ),
              ),
            ),
          ),
        ],
      ),
    );
  }
}
