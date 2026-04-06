import 'package:flutter/material.dart';
import '../../core/widgets/auth_scaffold.dart';
import '../../core/widgets/auth_text_field.dart';
import '../../driver/screens/driver_dashboard_screen.dart';
import '../../l10n/generated/app_localizations.dart';
import '../../core/services/api_service.dart';

class DriverAuthScreen extends StatefulWidget {
  const DriverAuthScreen({super.key});

  @override
  State<DriverAuthScreen> createState() => _DriverAuthScreenState();
}

class _DriverAuthScreenState extends State<DriverAuthScreen> {
  bool isLogin = true;
  bool _isLoading = false;

  final _loginLicenseController = TextEditingController();
  final _loginPasswordController = TextEditingController();

  final _regNameController = TextEditingController();
  final _regLicenseController = TextEditingController();
  final _regPhoneController = TextEditingController();
  final _regPasswordController = TextEditingController();

  @override
  Widget build(BuildContext context) {
    return AuthScaffold(
      title: isLogin ? 'Driver Login' : 'Driver Registration',
      subtitle: 'Ambulance driver portal access',
      form: Column(
        children: [
          // Toggle
          Container(
            padding: const EdgeInsets.all(4),
            decoration: BoxDecoration(
              color: const Color(0xFFD1FAE5),
              borderRadius: BorderRadius.circular(16),
            ),
            child: Row(
              children: [
                Expanded(
                  child: GestureDetector(
                    onTap: () => setState(() => isLogin = true),
                    child: Container(
                      padding: const EdgeInsets.symmetric(vertical: 12),
                      decoration: BoxDecoration(
                        color: isLogin
                            ? const Color(0xFF059669)
                            : Colors.transparent,
                        borderRadius: BorderRadius.circular(12),
                      ),
                      child: Text(
                        'Sign In',
                        textAlign: TextAlign.center,
                        style: TextStyle(
                          color:
                              isLogin ? Colors.white : const Color(0xFF059669),
                          fontWeight: FontWeight.w600,
                        ),
                      ),
                    ),
                  ),
                ),
                Expanded(
                  child: GestureDetector(
                    onTap: () => setState(() => isLogin = false),
                    child: Container(
                      padding: const EdgeInsets.symmetric(vertical: 12),
                      decoration: BoxDecoration(
                        color: !isLogin
                            ? const Color(0xFF059669)
                            : Colors.transparent,
                        borderRadius: BorderRadius.circular(12),
                      ),
                      child: Text(
                        'Register',
                        textAlign: TextAlign.center,
                        style: TextStyle(
                          color:
                              !isLogin ? Colors.white : const Color(0xFF059669),
                          fontWeight: FontWeight.w600,
                        ),
                      ),
                    ),
                  ),
                ),
              ],
            ),
          ),

          const SizedBox(height: 32),

          // Form
          AnimatedSwitcher(
            duration: const Duration(milliseconds: 300),
            child: isLogin ? _buildLoginForm() : _buildRegisterForm(),
          ),
        ],
      ),
    );
  }

  Widget _buildLoginForm() {
    return Column(
      key: const ValueKey('login'),
      children: [
        AuthTextField(
          label: 'Driver ID / License',
          hint: 'Enter your driver ID',
          prefixIcon: Icons.badge_outlined,
          controller: _loginLicenseController,
        ),
        const SizedBox(height: 20),
        AuthTextField(
          label: 'Password',
          hint: 'Enter your password',
          prefixIcon: Icons.lock_outline,
          isPassword: true,
          controller: _loginPasswordController,
        ),
        const SizedBox(height: 12),
        Row(
          children: [
            Checkbox(value: false, onChanged: (v) {}),
            const Text('Remember me'),
            const Spacer(),
            TextButton(
              onPressed: () {},
              child: const Text(
                'Forgot?',
                style: TextStyle(color: Color(0xFF059669)),
              ),
            ),
          ],
        ),
        const SizedBox(height: 24),
        ElevatedButton(
          onPressed: _isLoading ? null : () async {
            setState(() => _isLoading = true);
            try {
              final user = await ApiService.loginDriver(
                  _loginLicenseController.text.trim(),
                  _loginPasswordController.text);
              if (mounted) {
                Navigator.pushReplacement(
                  context,
                  MaterialPageRoute(builder: (_) => DriverDashboardScreen(
                    firstName: user['firstName'] as String?,
                    lastName: user['lastName'] as String?,
                  )),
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
            backgroundColor: const Color(0xFF059669),
            foregroundColor: Colors.white,
          ),
          child: _isLoading 
              ? const SizedBox(width: 20, height: 20, child: CircularProgressIndicator(color: Colors.white))
              : const Text('Access Portal'),
        ),
      ],
    );
  }

  Widget _buildRegisterForm() {
    return Column(
      key: const ValueKey('register'),
      children: [
        AuthTextField(
          label: 'Full Name',
          hint: 'Enter your full name',
          prefixIcon: Icons.person_outline,
          controller: _regNameController,
        ),
        const SizedBox(height: 20),
        AuthTextField(
          label: 'Driver License Number',
          hint: 'Enter license number',
          prefixIcon: Icons.credit_card_outlined,
          controller: _regLicenseController,
        ),
        const SizedBox(height: 20),
        AuthTextField(
          label: 'Phone',
          hint: 'Enter phone number',
          prefixIcon: Icons.phone_outlined,
          keyboardType: TextInputType.phone,
          controller: _regPhoneController,
        ),
        const SizedBox(height: 20),
        AuthTextField(
          label: 'Password',
          hint: 'Create password',
          prefixIcon: Icons.lock_outline,
          isPassword: true,
          controller: _regPasswordController,
        ),
        const SizedBox(height: 24),
        // Find the login button and change onPressed:
        ElevatedButton(
          onPressed: _isLoading ? null : () async {
            setState(() => _isLoading = true);
            try {
              List<String> nameParts = _regNameController.text.trim().split(' ');
              String firstName = nameParts.isNotEmpty ? nameParts[0] : '';
              String lastName = nameParts.length > 1 ? nameParts.sublist(1).join(' ') : '-';

              final user = await ApiService.registerDriver({
                'firstName': firstName,
                'lastName': lastName,
                'licenseNumber': _regLicenseController.text.trim(),
                'phone': _regPhoneController.text.trim(),
                'password': _regPasswordController.text,
              });
              if (mounted) {
                Navigator.pushReplacement(
                  context,
                  MaterialPageRoute(builder: (_) => DriverDashboardScreen(
                    firstName: user['firstName'] as String? ?? firstName,
                    lastName: user['lastName'] as String? ?? lastName,
                  )),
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
            backgroundColor: const Color(0xFF059669),
            foregroundColor: Colors.white,
          ),
          child: _isLoading 
              ? const SizedBox(width: 20, height: 20, child: CircularProgressIndicator(color: Colors.white))
              : Text(AppLocalizations.of(context)!.signUp),
        ),
      ],
    );
  }
}
