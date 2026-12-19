# Keep kotlinx.serialization models
-keepattributes *Annotation*, InnerClasses
-dontnote kotlinx.serialization.AnnotationsKt
-keepclassmembers class kotlinx.serialization.json.** {
    *** Companion;
}
-keep,includedescriptorclasses class com.siqyin.anardictionary.**$$serializer { *; }
-keepclassmembers class com.siqyin.anardictionary.** {
    *** Companion;
}
