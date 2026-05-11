# --- 1. GSON (Vital for your UserData in DataStore) ---
-keepattributes Signature
-keepattributes *Annotation*
-keep class com.example.coach360.utils.app.UserData { *; }
-keep class com.example.coach360.data.** { *; }

# --- 2. ROOM DATABASE ---
-keep class androidx.room.RoomDatabase { *; }
-keep class * extends androidx.room.RoomDatabase
-dontwarn androidx.room.paging.**

# --- 3. COROUTINES & WORKMANAGER ---
-keepnames class kotlinx.coroutines.internal.MainDispatcherFactory {}
-keepnames class kotlinx.coroutines.CoroutineExceptionHandler {}
-keep class androidx.work.Worker { *; }
-keep class * extends androidx.work.Worker { *; }
-keep class com.example.coach360.notifications.** { *; }

# --- 4. COIL (Images) ---
-keep class coil.** { *; }