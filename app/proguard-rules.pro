# Keep Kotlinx Serialization generated serializers
-keepattributes *Annotation*, InnerClasses
-dontnote kotlinx.serialization.AnnotationsKt
-keepclassmembers class kotlinx.serialization.json.** {
    *** Companion;
}
-keepclasseswithmembers class kotlinx.serialization.json.** {
    kotlinx.serialization.KSerializer serializer(...);
}
-keep,includedescriptorclasses class com.neuroverse.app.models.**$$serializer { *; }
-keepclassmembers class com.neuroverse.app.models.** {
    *** Companion;
}
-keepclasseswithmembers class com.neuroverse.app.models.** {
    kotlinx.serialization.KSerializer serializer(...);
}
