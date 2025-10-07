# Secure Notes Android App

A secure Android notes application built with modern Android development practices, featuring certificate pinning, encryption, and biometric authentication.

## Features

- 🔐 **Certificate Pinning**: Secure API communication with certificate validation
- 🔒 **Data Encryption**: Local data encryption using Android Security library
- 👆 **Biometric Authentication**: Fingerprint/Face unlock support
- 🏗️ **Clean Architecture**: Separation of concerns with data, domain, and presentation layers
- 🎨 **Jetpack Compose**: Modern UI with Material Design 3
- 📱 **MVI Architecture**: Reactive state management with StateFlow
- 🌐 **Ktor Client**: Modern HTTP client with Kotlin coroutines
- 🗄️ **Room Database**: Local data persistence with offline support
- 🔄 **Dependency Injection**: Hilt for compile-time DI
- 🛡️ **Security Best Practices**: ProGuard obfuscation, network security config

## Architecture

The app follows Clean Architecture principles:

```
├── data/
│   ├── local/          # Room database entities and DAOs
│   ├── remote/         # API services and network configuration
│   └── repository/     # Repository implementations
├── domain/
│   ├── entity/         # Domain models
│   ├── repository/     # Repository interfaces
│   └── usecase/        # Business logic use cases
├── presentation/
│   ├── ui/             # Jetpack Compose screens and components
│   └── viewmodel/      # ViewModels with MVI pattern
├── security/
│   ├── biometric/      # Biometric authentication
│   ├── encryption/     # Data encryption utilities
│   └── certificate/    # Certificate pinning configuration
└── di/                 # Dependency injection modules
```

## Security Features

### Certificate Pinning
- Configured for localhost:4000 (Mockoon server) development
- Network Security Config enforces HTTPS only
- Debug builds trust self-signed certificates for local development
- **See [SSL_SETUP_GUIDE.md](SSL_SETUP_GUIDE.md) for detailed SSL configuration**

### Data Encryption
- EncryptedSharedPreferences for sensitive data storage
- AES-256-GCM encryption for local data
- Secure key management using Android Keystore

### Biometric Authentication
- Support for fingerprint and face authentication
- Graceful fallback when biometrics unavailable
- Secure authentication flow

## Setup Instructions

### Prerequisites
- Android Studio Arctic Fox or later
- Android SDK 24+ (Android 7.0)
- Kotlin 1.9.0+
- Mockoon server running on localhost:4000

### Mockoon Setup
1. Install Mockoon: `npm install -g @mockoon/cli`
2. Create a new environment in Mockoon
3. Add a GET endpoint at `/notes` with the following JSON response:
```json
[
  { "id": 1, "title": "Shopping list", "content": "Buy milk, eggs, and bread" },
  { "id": 2, "title": "Meeting notes", "content": "Discuss project timeline" }
]
```
4. Start Mockoon server: `mockoon-cli start`

### SSL Certificate Setup
The app is configured to work with self-signed certificates in development.

**For detailed SSL setup and troubleshooting, see [SSL_SETUP_GUIDE.md](SSL_SETUP_GUIDE.md)**

Quick start:
1. Ensure your server is running with HTTPS on localhost:4000
2. Clean and rebuild the app: `./gradlew clean assembleDebug`
3. Reinstall on your device/emulator
4. The debug build will automatically trust your self-signed certificate

### Running the App
1. Clone the repository
2. Open in Android Studio
3. Sync Gradle files
4. Run on device or emulator
5. Ensure Mockoon server is running on localhost:4000

## API Endpoints

The app expects the following REST API endpoints:

- `GET /notes` - Retrieve all notes
- `GET /notes/{id}` - Retrieve specific note
- `POST /notes` - Create new note
- `PUT /notes/{id}` - Update existing note
- `DELETE /notes/{id}` - Delete note

## Dependencies

### Core
- **Kotlin**: 2.0.21
- **Android Gradle Plugin**: 8.12.0
- **Compile SDK**: 36
- **Min SDK**: 24

### Architecture & UI
- **Jetpack Compose**: 2024.09.00
- **Navigation Compose**: 2.8.4
- **ViewModel**: 2.8.7
- **Room**: 2.6.1

### Networking
- **Ktor Client**: 3.0.0
- **Kotlinx Serialization**: 1.7.3

### Security
- **Android Security Crypto**: 1.1.0-alpha06
- **Biometric**: 1.2.0-alpha05

### Dependency Injection
- **Hilt**: 2.48
- **Hilt Navigation Compose**: 1.2.0

### Logging
- **Timber**: 5.0.1

## Security Considerations

1. **Certificate Pinning**: Prevents man-in-the-middle attacks
2. **HTTPS Only**: Cleartext traffic disabled
3. **Data Encryption**: Sensitive data encrypted at rest
4. **Biometric Auth**: Secure user authentication
5. **ProGuard**: Code obfuscation and optimization
6. **No Backup**: Disabled app backup to prevent data leakage
7. **Network Security**: Comprehensive network security configuration

## Development Notes

- The app uses certificate pinning for localhost development
- For production, update certificate hashes and domain configurations
- Biometric authentication is optional and gracefully handled
- All network requests are logged in debug builds only
- ProGuard rules are configured for optimal security and performance

## Troubleshooting

### SSL/Certificate Issues
**For comprehensive SSL troubleshooting, see [SSL_SETUP_GUIDE.md](SSL_SETUP_GUIDE.md)**

Quick fixes:
- Clean rebuild: `./gradlew clean assembleDebug`
- Reinstall the app (network config changes require fresh install)
- Verify server is running: `curl -k https://localhost:4000/notes`
- Check logs: `adb logcat | grep -E "ApiClient|NoteApiService|SSL"`

### Mockoon Connection Issues
- Ensure Mockoon is running on localhost:4000 with HTTPS
- Check that the API endpoints match the expected format
- Test from host: `curl -k https://localhost:4000/notes`

### Build Issues
- Clean and rebuild the project: `./gradlew clean build`
- Ensure all dependencies are properly synced
- Check that the correct Android SDK is installed
- Invalidate caches: Android Studio → File → Invalidate Caches / Restart

## License

This project is for educational purposes and demonstrates secure Android development practices.
