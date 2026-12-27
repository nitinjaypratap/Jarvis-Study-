# Keep Room entities and DAOs if minification is enabled in the future.
-keep class * extends androidx.room.RoomDatabase { *; }
-keep @androidx.room.Entity class * { *; }
