# Pertahankan atribut generik, anotasi, dan line number untuk stack trace
-keepattributes Signature, InnerClasses, EnclosingMethod, *Annotation*

# Kotlinx Serialization (Backup Snapshot, Drive REST DTO, Navigation Routes)
-keepattributes RuntimeVisibleAnnotations, RuntimeVisibleParameterAnnotations
-keepclassmembers class kotlinx.serialization.json.** { *; }
-keep,includedescriptorclasses class com.hifzhuna.app.**$$serializer { *; }
-keepclassmembers class com.hifzhuna.app.** {
    *** Companion;
}
-keepclasseswithmembers class com.hifzhuna.app.** {
    kotlinx.serialization.KSerializer serializer(...);
}
-if @kotlinx.serialization.Serializable class **
-keepclassmembers class <1> {
    static <1>$Companion Companion;
}

# Room Database Entities, Relations, & DAOs
-keep class * extends androidx.room.RoomDatabase
-keep class com.hifzhuna.app.data.local.db.entity.** { *; }
-keep class com.hifzhuna.app.data.local.db.relation.** { *; }

# Hilt & WorkManager HiltWorker
-keep class dagger.hilt.** { *; }
-keep class com.hifzhuna.app.service.worker.** { *; }

# Media3 ExoPlayer & OkHttp
-dontwarn okhttp3.**
-dontwarn okio.**
-dontwarn androidx.media3.**

# Google Auth, Credential Manager & Drive API
-keep class com.google.api.client.** { *; }
-keep class com.google.api.services.drive.** { *; }
-dontwarn com.google.api.client.**
-dontwarn com.google.api.services.drive.**
-dontwarn org.apache.commons.logging.**
-dontwarn org.codehaus.mojo.animal_sniffer.IgnoreJRERequirement