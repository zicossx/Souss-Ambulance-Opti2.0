import 'package:flutter/material.dart';
import '../../core/widgets/auth_scaffold.dart';
import '../../core/widgets/auth_text_field.dart';
import 'hospital_dashboard_screen.dart';
import '../../core/services/api_service.dart';

class HospitalAuthScreen extends StatefulWidget {
  const HospitalAuthScreen({super.key});

  @override
  State<HospitalAuthScreen> createState() => _HospitalAuthScreenState();
}

class _HospitalAuthScreenState extends State<HospitalAuthScreen> {
  final _formKey = GlobalKey<FormState>();
  bool isLogin = true;
  bool _isLoading = false;

  final _loginCodeController = TextEditingController();
  final _loginPasswordController = TextEditingController();

  final _regNameController = TextEditingController();
  final _regCodeController = TextEditingController();
  final _regPasswordController = TextEditingController();

  @override
  Widget build(BuildContext context) {
    return AuthScaffold(
      title: 'Hospital Staff',
      subtitle: 'Secure medical dashboard access',
      form: Form(
        key: _formKey,
        child: Column(
          children: [
            // Segmented Control
            Container(
              decoration: BoxDecoration(
                border: Border.all(color: const Color(0xFFBFDBFE)),
                borderRadius: BorderRadius.circular(16),
              ),
              child: ClipRRect(
                borderRadius: BorderRadius.circular(16),
                child: Row(
                  children: [
                    _buildSegment('Sign In', isLogin, () => setState(() => isLogin = true)),
                    _buildSegment('Register', !isLogin, () => setState(() => isLogin = false)),
                  ],
                ),
              ),
            ),
            
            const SizedBox(height: 32),
            
            AnimatedCrossFade(
              firstChild: _buildLoginForm(),
              secondChild: _buildRegisterForm(),
              crossFadeState: isLogin 
                ? CrossFadeState.showFirst 
                : CrossFadeState.showSecond,
              duration: const Duration(milliseconds: 300),
            ),
          ],
        ),
      ),
    );
  }

  Widget _buildSegment(String text, bool isSelected, VoidCallback onTap) {
    return Expanded(
      child: GestureDetector(
        onTap: onTap,
        child: Container(
          padding: const EdgeInsets.symmetric(vertical: 16),
          decoration: BoxDecoration(
            color: isSelected ? const Color(0xFF2563EB) : Colors.transparent,
          ),
          child: Text(
            text,
            textAlign: TextAlign.center,
            style: TextStyle(
              color: isSelected ? Colors.white : const Color(0xFF2563EB),
              fontWeight: FontWeight.w600,
              fontSize: 16,
            ),
          ),
        ),
      ),
    );
  }

  Widget _buildLoginForm() {
    return Column(
      children: [
        AuthTextField(
          label: 'Hospital ID',
          hint: 'Enter hospital ID',
          prefixIcon: Icons.local_hospital_outlined,
          controller: _loginCodeController,
          validator: (value) => value == null || value.isEmpty ? 'Required' : null,
        ),
        const SizedBox(height: 20),
        AuthTextField(
          label: 'Password',
          hint: 'Enter password',
          prefixIcon: Icons.lock_outline,
          isPassword: true,
          controller: _loginPasswordController,
          validator: (value) => value == null || value.isEmpty ? 'Required' : null,
        ),
        const SizedBox(height: 24),
        ElevatedButton(
          onPressed: _isLoading ? null : () async {
            if (_formKey.currentState?.validate() ?? false) {
              setState(() => _isLoading = true);
              try {
                await ApiService.loginHospital(
                    _loginCodeController.text.trim(),
                    _loginPasswordController.text);
                if (mounted) {
                  Navigator.pushReplacement(
                    context,
                    MaterialPageRoute(builder: (context) => const HospitalDashboardScreen()),
                  );
                }
              } catch (e) {
                if (mounted) {
                  ScaffoldMessenger.of(context).showSnackBar(SnackBar(
                      content: Text(e.toString()), backgroundColor: Colors.red));
                }
              } finally {
                if (mounted) setState(() => _isLoading = false);
              }
            }
          },
          style: ElevatedButton.styleFrom(
            backgroundColor: const Color(0xFF2563EB),
            foregroundColor: Colors.white,
          ),
          child: _isLoading
              ? const SizedBox(
                  height: 20,
                  width: 20,
                  child: CircularProgressIndicator(color: Colors.white, strokeWidth: 2),
                )
              : const Text('Access Dashboard'),
        ),
      ],
    );
  }

  Widget _buildRegisterForm() {
    return Column(
      children: [
        AuthTextField(
          label: 'Hospital Name',
          hint: 'Enter hospital name',
          prefixIcon: Icons.local_hospital_outlined,
          controller: _regNameController,
        ),
        const SizedBox(height: 20),
        AuthTextField(
          label: 'Registration Number',
          hint: 'Hospital registration ID',
          prefixIcon: Icons.numbers_outlined,
          controller: _regCodeController,
        ),
        const SizedBox(height: 20),
        AuthTextField(
          label: 'Create Password',
          hint: 'Create secure password',
          prefixIcon: Icons.lock_outline,
          isPassword: true,
          controller: _regPasswordController,
        ),
        const SizedBox(height: 24),
        ElevatedButton(
          onPressed: _isLoading ? null : () async {
            setState(() => _isLoading = true);
            try {
              await ApiService.registerHospital({
                'name': _regNameController.text.trim(),
                'code': _regCodeController.text.trim(),
                'password': _regPasswordController.text,
              });
              if (mounted) {
                Navigator.pushReplacement(
                  context,
                  MaterialPageRoute(builder: (_) => const HospitalDashboardScreen()),
                );
              }
            } catch (e) {
              if (mounted) {
                ScaffoldMessenger.of(context).showSnackBar(SnackBar(
                    content: Text(e.toString()), backgroundColor: Colors.red));
              }
            } finally {
              if (mounted) setState(() => _isLoading = false);
            }
          },
          style: ElevatedButton.styleFrom(
            backgroundColor: const Color(0xFF2563EB),
            foregroundColor: Colors.white,
          ),
          child: _isLoading 
              ? const SizedBox(width: 20, height: 20, child: CircularProgressIndicator(color: Colors.white))
              : const Text('Register Hospital'),
        ),
      ],
    );
  }
}