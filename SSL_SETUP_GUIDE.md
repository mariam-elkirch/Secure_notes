# SSL Certificate Setup Guide for SecureNotes

## Problem Overview
The app was experiencing an `SSLHandshakeException` with the error:
```
javax.net.ssl.SSLHandshakeException: java.security.cert.CertPathValidatorException: 
Trust anchor for certification path not found.
```

This occurs when Android doesn't trust the SSL certificate used by your development server.

## Solution Implemented

### 1. Switched to OkHttp Engine
**File**: `app/src/main/java/com/example/securenotes/data/remote/ApiClient.kt`

Changed from Ktor's Android engine to OkHttp engine because:
- OkHttp provides direct SSL configuration control
- Allows custom TrustManager implementation
- More reliable for handling self-signed certificates

### 2. Custom SSL Configuration for Debug Builds
**File**: `app/src/main/java/com/example/securenotes/data/remote/ApiClient.kt`

The API client now:
- ✅ **Debug builds**: Uses custom TrustManager that accepts ALL certificates (including self-signed)
- ✅ **Release builds**: Uses standard secure certificate validation
- ✅ Implements custom hostname verifier for debug builds
- ✅ Enhanced logging with LogLevel.ALL in debug mode
- ✅ Proper timeout configuration (15s connect, 30s read/write)

**⚠️ IMPORTANT**: The unsafe SSL configuration is ONLY active in debug builds and will never be used in production!

### 3. Updated Network Security Configuration
**File**: `app/src/main/res/xml/network_security_config.xml`

- Trusts user-installed and system certificates in debug builds
- Allows connections to localhost/10.0.2.2 for development
- Removed incorrect certificate pinning
- Maintains security for production builds

### 4. Added OkHttp Dependency
**Files**: `gradle/libs.versions.toml` and `app/build.gradle.kts`

- Added `ktor-client-okhttp` dependency
- Replaced `ktor-client-android` with OkHttp engine

## Testing the Fix

### Rebuild and Run
1. **Sync Gradle** (to download OkHttp dependency):
   - In Android Studio: File → Sync Project with Gradle Files
   - Or from terminal: `./gradlew build --refresh-dependencies`

2. **Clean and rebuild the project**:
   ```bash
   ./gradlew clean assembleDebug
   ```

3. **Reinstall the app** on your emulator:
   - Uninstall old version first: `adb uninstall com.example.securenotes`
   - Install new version: `adb install app/build/outputs/apk/debug/app-debug.apk`
   - Or just run from Android Studio

4. **Check logcat for the SSL warning**:
   ```bash
   adb logcat | grep -E "ApiClient|NoteApiService|SSL|OkHttp"
   ```

### Expected Behavior
You should now see successful API calls without SSL errors:

```
W/ApiClient: ⚠️ Using UNSAFE SSL configuration for DEBUG build - self-signed certificates will be trusted!
D/ApiClient: Ktor: REQUEST: https://10.0.2.2:4000/notes
D/ApiClient: Ktor: REQUEST METHOD: GET
D/ApiClient: Ktor: RESPONSE: 200 OK
D/NoteApiService: Successfully fetched notes from API
```

The warning message confirms the unsafe SSL config is active (debug build only).

## Current Server Configuration

Your app connects to:
- **URL**: `https://10.0.2.2:4000`
- **Purpose**: Android emulator's way to access host machine's localhost
- **Server**: Mockoon or your custom backend

## For Production Deployment

When deploying to production, you'll need to:

### 1. Use a Valid SSL Certificate
- Get a certificate from a trusted CA (Let's Encrypt, DigiCert, etc.)
- Or use your cloud provider's managed certificates (AWS ACM, Google Cloud, etc.)

### 2. Enable Certificate Pinning (Recommended)
Update the network security config with your production certificate hash:

```xml
<domain-config cleartextTrafficPermitted="false">
    <domain includeSubdomains="true">your-api-domain.com</domain>
    <pin-set expiration="2026-12-31">
        <pin digest="SHA-256">YOUR_CERT_HASH_HERE</pin>
        <pin digest="SHA-256">BACKUP_CERT_HASH_HERE</pin>
    </pin-set>
    <trust-anchors>
        <certificates src="system"/>
    </trust-anchors>
</domain-config>
```

### 3. Get Your Certificate Hash
To get the SHA-256 hash of your production certificate:

```bash
# For a live server
echo | openssl s_client -connect your-api-domain.com:443 2>/dev/null | \
  openssl x509 -pubkey -noout | \
  openssl pkey -pubin -outform der | \
  openssl dgst -sha256 -binary | \
  base64

# For a certificate file
openssl x509 -in certificate.crt -pubkey -noout | \
  openssl pkey -pubin -outform der | \
  openssl dgst -sha256 -binary | \
  base64
```

## Troubleshooting

### If you still get SSL errors:

1. **Verify server is running**:
   ```bash
   curl -k https://localhost:4000/notes
   ```

2. **Check emulator can reach host**:
   ```bash
   adb shell ping 10.0.2.2
   ```

3. **Verify server certificate** (from emulator):
   ```bash
   adb shell
   curl -k https://10.0.2.2:4000/notes
   ```

4. **Check Android version**: 
   - Android 7.0+ (API 24+) enforces stricter SSL policies
   - Ensure you're testing on a supported device

5. **Clear app data**:
   ```bash
   adb shell pm clear com.example.securenotes
   ```

### Common Issues

#### "Connection refused"
- Server not running on localhost:4000
- Firewall blocking connections

#### "Network is unreachable"
- Check emulator network settings
- Try restarting the emulator

#### "Certificate domain mismatch"
- Server certificate must be valid for the domain/IP being accessed
- For 10.0.2.2, the cert should include localhost or 127.0.0.1

## Security Considerations

### Development (Current Setup)
✅ **Safe for development because**:
- Custom SSL configuration ONLY active when `BuildConfig.DEBUG == true`
- Automatically uses secure configuration in release builds
- The unsafe TrustManager is never compiled into release APKs
- ProGuard/R8 will strip debug-only code in production

### How It Works
```kotlin
// In ApiClient.kt
preconfigured = if (BuildConfig.DEBUG) {
    createUnsafeOkHttpClient()  // Trusts all certificates
} else {
    createSecureOkHttpClient()  // Standard validation
}
```

### Production
⚠️ **Important**:
- The `createSecureOkHttpClient()` function uses standard SSL validation
- Release builds automatically use secure certificate checking
- Consider implementing certificate pinning for critical apps:
  ```kotlin
  CertificatePinner.Builder()
      .add("your-api-domain.com", "sha256/HASH...")
      .build()
  ```
- Always use certificates from trusted CAs in production
- Regularly monitor certificate expiration dates

## Additional Resources

- [Android Network Security Configuration](https://developer.android.com/training/articles/security-config)
- [Certificate Pinning Best Practices](https://owasp.org/www-community/controls/Certificate_and_Public_Key_Pinning)
- [Ktor Client SSL Configuration](https://ktor.io/docs/ssl.html)

