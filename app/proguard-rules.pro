# WorldPulse R8 / ProGuard Optimization Rules

# Keep line numbers for crash stack traces
-keepattributes SourceFile,LineNumberTable
-renamesourcefileattribute SourceFile

# Room entities & DAOs
-keep class * extends androidx.room.RoomDatabase { *; }
-keep @androidx.room.Entity class *
-keepclassmembers class * {
    @androidx.room.PrimaryKey *;
    @androidx.room.ColumnInfo *;
}

# ML Kit unbundled OCR & Translate
-keep class com.google.mlkit.** { *; }
-keep class com.google.android.gms.vision.** { *; }
-dontwarn com.google.mlkit.**
-dontwarn com.google.android.gms.**

# CameraX reflection callbacks
-keep class androidx.camera.** { *; }
-dontwarn androidx.camera.**

# Jetpack Glance widgets & Month-End receiver
-keep class androidx.glance.** { *; }
-keep class com.example.widget.** { *; }
-keep class com.example.export.MonthEndReportReceiver { *; }
-keep class com.example.update.AppUpdateReceiver { *; }

# ZXing QR matrix encoder (shrink unused barcode formats)
-keep class com.google.zxing.qrcode.** { *; }
-keep class com.google.zxing.common.BitMatrix { *; }
-keep class com.google.zxing.EncodeHintType { *; }
-keep class com.google.zxing.BarcodeFormat { *; }
-dontwarn com.google.zxing.**

# Remove verbose Android logging in release builds for smaller DEX & privacy
-assumenosideeffects class android.util.Log {
    public static int v(...);
    public static int d(...);
}
