# Kotlinx Serialization
-keepattributes *Annotation*, InnerClasses
-dontnote kotlinx.serialization.AnnotationsKt
-keepclassmembers class kotlinx.serialization.json.** { *** Companion; }
-keepclasseswithmembers class com.climanow.data.remote.dto.** { *; }

# Ktor
-dontwarn org.slf4j.**
-dontwarn io.ktor.**
