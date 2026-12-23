-keepattributes Signature
-keepattributes *Annotation*
-keepattributes InnerClasses
-keepattributes EnclosingMethod

# DataStore Preferences Protobuf reflection (GeneratedMessageLite fields must keep exact names)
-keepclassmembers class * extends androidx.datastore.preferences.protobuf.GeneratedMessageLite {
    <fields>;
}
-keep class androidx.datastore.preferences.PreferencesProto** {
    *;
}

# Navigation Compose Type-Safe @Serializable routes
-keep,includedescriptorclasses class uz.sozlab.vocab.feature.navigation.** { *; }

# Kotlinx Serialization & Domain/Data classes
-keep class kotlinx.serialization.** { *; }
-keep,includedescriptorclasses class uz.sozlab.vocab.core.data.remote.** { *; }
-keep,includedescriptorclasses class uz.sozlab.vocab.core.data.repository.** { *; }
-keep,includedescriptorclasses class uz.sozlab.vocab.core.data.local.** { *; }
-keep,includedescriptorclasses class uz.sozlab.vocab.core.domain.model.** { *; }
-keep class uz.sozlab.vocab.core.notifications.** { *; }
