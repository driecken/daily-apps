# Daily Scripture release hardening
-keepattributes *Annotation*, InnerClasses, Signature, Exception
-keep class com.rieckenlabs.dailyscripture.data.** { *; }
-keep class com.android.vending.billing.** { *; }
-keep class com.android.billingclient.** { *; }
-dontwarn com.android.billingclient.**

# Kotlin serialization
-keepclassmembers class kotlinx.serialization.json.** { *; }
-keep,includedescriptorclasses class com.rieckenlabs.dailyscripture.**$$serializer { *; }
-keepclassmembers class com.rieckenlabs.dailyscripture.** {
    *** Companion;
}
-keepclasseswithmembers class com.rieckenlabs.dailyscripture.** {
    kotlinx.serialization.KSerializer serializer(...);
}

# Glance / WorkManager
-keep class androidx.glance.** { *; }
-keep class androidx.work.** { *; }
-keep class * extends androidx.work.Worker
-keep class * extends androidx.work.CoroutineWorker
-keep class * extends androidx.glance.appwidget.GlanceAppWidgetReceiver

# Compose
-dontwarn androidx.compose.**
