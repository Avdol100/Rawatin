# Room dan WorkManager sudah membawa aturan sendiri.
# Kelas yang dibaca lewat refleksi oleh Credential Manager.
-keep class androidx.credentials.playservices.** { *; }
-keep class com.google.android.libraries.identity.googleid.** { *; }
-dontwarn com.google.errorprone.annotations.**
