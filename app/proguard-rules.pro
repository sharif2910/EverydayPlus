# ---- Gson (highest risk: reflects into data classes by field name) ----
# Every JSON-backed data class lives under a features/*/data package.
# If R8 renames or strips a field here, existing user JSON files on disk
# become unreadable after an update. Keep all fields in those classes.
-keepattributes Signature
-keepattributes *Annotation*
-keepattributes EnclosingMethod
-keepattributes InnerClasses
-dontwarn sun.misc.**
-keep class com.google.gson.stream.** { *; }
-keep class com.everydayplus.app.features.**.data.** { <fields>; }
-keep class com.everydayplus.app.features.**.data.** { <init>(...); }
-keep class com.everydayplus.app.features.update.data.GitHubRelease { <fields>; }
-keep class com.everydayplus.app.features.update.data.GitHubAsset { <fields>; }

# ---- ML Kit text recognition (medicine label OCR) ----
-keep class com.google.mlkit.** { *; }
-dontwarn com.google.mlkit.**

# ---- ZXing (QR scan/generate) ----
-keep class com.google.zxing.** { *; }
-keep class com.journeyapps.barcodescanner.** { *; }

# ---- security-crypto / Tink (Vault encryption - must not break) ----
-keep class com.google.crypto.tink.** { *; }
-dontwarn com.google.crypto.tink.**

# ---- Glance (SOS home screen widget) ----
-keep class androidx.glance.** { *; }
-keep class com.everydayplus.app.features.sos.widget.** { *; }

# ---- Play Services Location (SOS live location) ----
-keep class com.google.android.gms.location.** { *; }

# ---- Biometric ----
-keep class androidx.biometric.** { *; }

# ---- Kotlin coroutines ----
-dontwarn kotlinx.coroutines.**
-keepclassmembers class kotlinx.coroutines.** { *; }
