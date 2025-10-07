# Add project specific ProGuard rules here.
# You can control the set of applied configuration files using the
# proguardFiles setting in build.gradle.
#
# For more details, see
#   http://developer.android.com/guide/developing/tools/proguard.html

# ===========================================
# SECURITY RULES FOR SECURE NOTES APP
# ===========================================

# Keep line number information for debugging stack traces
-keepattributes SourceFile,LineNumberTable

# Hide the original source file name for security
-renamesourcefileattribute SourceFile

# ===========================================
# KOTLIN SERIALIZATION
# ===========================================

# Keep serializable classes
-keep @kotlinx.serialization.Serializable class * {
    *;
}

# Keep serialization annotations
-keepattributes *Annotation*, InnerClasses
-dontnote kotlinx.serialization.AnnotationsKt

# Keep serialization classes
-keepclassmembers class kotlinx.serialization.json.** {
    *** Companion;
}
-keepclasseswithmembers class kotlinx.serialization.json.** {
    kotlinx.serialization.KSerializer serializer(...);
}

# ===========================================
# ROOM DATABASE
# ===========================================

# Keep Room entities
-keep class * extends androidx.room.RoomDatabase
-keep @androidx.room.Entity class *
-keep @androidx.room.Dao class *
-keep class * extends androidx.room.RoomDatabase$Callback

# Keep Room generated classes
-keep class androidx.room.** { *; }
-dontwarn androidx.room.paging.**

# ===========================================
# KTOR CLIENT
# ===========================================

# Keep Ktor client classes
-keep class io.ktor.** { *; }
-dontwarn io.ktor.**
-keep class kotlinx.coroutines.** { *; }
-dontwarn kotlinx.coroutines.**

# ===========================================
# COMPOSE
# ===========================================

# Keep Compose classes
-keep class androidx.compose.** { *; }
-dontwarn androidx.compose.**

# ===========================================
# HILT DEPENDENCY INJECTION
# ===========================================

# Keep Hilt generated classes
-keep class dagger.hilt.** { *; }
-keep class javax.inject.** { *; }
-keep class * extends dagger.hilt.android.lifecycle.HiltViewModel { *; }

# Keep Hilt annotations
-keep @dagger.hilt.android.lifecycle.HiltViewModel class *
-keep @dagger.hilt.android.AndroidEntryPoint class *
-keep @javax.inject.Inject class *
-keep @javax.inject.Singleton class *

# Keep Hilt modules
-keep @dagger.Module class *
-keep @dagger.hilt.InstallIn class *

# Keep Dagger generated classes
-keep class * extends dagger.internal.DaggerBaseComponent
-keep class * extends dagger.internal.DaggerBaseComponent$Builder
-keep class * extends dagger.internal.ComponentSupplier

# ===========================================
# SECURITY & ENCRYPTION
# ===========================================

# Keep encryption classes
-keep class androidx.security.crypto.** { *; }
-keep class com.example.securenotes.security.** { *; }

# Keep biometric classes
-keep class androidx.biometric.** { *; }

# ===========================================
# NETWORK SECURITY
# ===========================================

# Keep certificate pinning classes
-keep class com.example.securenotes.security.certificate.** { *; }

# ===========================================
# VIEWMODEL & LIFECYCLE
# ===========================================

# Keep ViewModels
-keep class * extends androidx.lifecycle.ViewModel {
    <init>(...);
}

# Keep lifecycle classes
-keep class androidx.lifecycle.** { *; }

# ===========================================
# DATA CLASSES
# ===========================================

# Keep data classes with serialization
-keep class com.example.securenotes.domain.entity.** { *; }
-keep class com.example.securenotes.data.local.** { *; }

# ===========================================
# GENERAL ANDROID RULES
# ===========================================

# Keep native methods
-keepclasseswithmembernames class * {
    native <methods>;
}

# Keep enum classes
-keepclassmembers enum * {
    public static **[] values();
    public static ** valueOf(java.lang.String);
}

# Keep Parcelable classes
-keep class * implements android.os.Parcelable {
    public static final android.os.Parcelable$Creator *;
}

# Keep Serializable classes
-keepclassmembers class * implements java.io.Serializable {
    static final long serialVersionUID;
    private static final java.io.ObjectStreamField[] serialPersistentFields;
    private void writeObject(java.io.ObjectOutputStream);
    private void readObject(java.io.ObjectInputStream);
    java.lang.Object writeReplace();
    java.lang.Object readResolve();
}

# ===========================================
# OBFUSCATION RULES
# ===========================================

# Obfuscate class names (except for classes that need to be kept)
-keepnames class com.example.securenotes.domain.entity.**
-keepnames class com.example.securenotes.data.local.**

# Remove logging in release builds
-assumenosideeffects class android.util.Log {
    public static boolean isLoggable(java.lang.String, int);
    public static int v(...);
    public static int i(...);
    public static int w(...);
    public static int d(...);
    public static int e(...);
}

# Remove Timber logging in release builds
-assumenosideeffects class timber.log.Timber {
    public static *** d(...);
    public static *** v(...);
    public static *** i(...);
    public static *** w(...);
    public static *** e(...);
}

# ===========================================
# OPTIMIZATION
# ===========================================

# Enable optimizations
-optimizations !code/simplification/arithmetic,!code/simplification/cast,!field/*,!class/merging/*
-optimizationpasses 5
-allowaccessmodification
-dontpreverify

# Remove unused code
-dontshrink