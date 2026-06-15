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

# --- 5. CLOUDINARY (Media Uploads) ---
-keep class com.cloudinary.android.** { *; }
-keep class com.cloudinary.core.** { *; }
-keep class com.cloudinary.http5.** { *; }
-dontwarn com.cloudinary.**

# --- 6. LIVEKIT (Video/Audio Calling) ---
-keepattributes *Annotation*, InnerClasses
-dontnote kotlinx.serialization.AnnotationsKt
-keepclassmembers class kotlinx.serialization.json.** { *** Companion; }
-keepclasseswithmembers class kotlinx.serialization.json.** { kotlinx.serialization.KSerializer serializer(...); }
-keep,includedescriptorclasses class io.livekit.android.**$$serializer { *; }
-keepclasseswithmembers class io.livekit.android.** { kotlinx.serialization.KSerializer serializer(...); }
-keepclasseswithmembernames,includedescriptorclasses class livekit.org.webrtc.** { native <methods>; }
-keepclasseswithmembers,includedescriptorclasses class * { @livekit.**.CalledByNative <methods>; }
-keepclasseswithmembers,includedescriptorclasses class * { @livekit.**.CalledByNativeUnchecked <methods>; }
-keep class android.gov.nist.javax.sdp.parser.*Parser { *; }
-keep class android.gov.nist.javax.sdp.parser.ParserFactory { *; }
-keep class android.gov.nist.javax.sdp.parser.SDPParser { *; }
-keepclassmembers class * extends com.google.protobuf.GeneratedMessageLite { <fields>; }

# --- 7. SCENEVIEW & ARCORE ---
-keep class com.google.ar.sceneform.** { *; }
-keep class com.google.ar.** { *; }
-keep class com.google.vr.** { *; }
-keep class com.google.android.filament.** { *; }