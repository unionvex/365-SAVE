# 365 SAVE — 2027 ProGuard / R8 release rules

# Preserve line numbers for readable crash reports without exposing source file names
-keepattributes SourceFile,LineNumberTable
-renamesourcefileattribute SourceFile

# Room entities and DAOs (safe if R8 minification is enabled for store releases)
-keep class * extends androidx.room.RoomDatabase
-keep @androidx.room.Entity class * { *; }
-keep @androidx.room.Dao interface * { *; }
-keepclassmembers class com.example.data.** { *; }

# Keep domain models accessed via enums / value classes
-keepclassmembers enum com.example.domain.** {
    public static **[] values();
    public static ** valueOf(java.lang.String);
}
