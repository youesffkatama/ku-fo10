# Retrofit
-keepattributes Signature
-keepattributes *Annotation*
-keep class retrofit2.** { *; }
-keepclasseswithmembers class * {
    @retrofit2.http.* <methods>;
}

# OkHttp
-dontwarn okhttp3.**
-dontwarn okio.**
-keep class okhttp3.** { *; }

# Gson
-keep class com.google.gson.** { *; }
-keepclassmembers class * {
    @com.google.gson.annotations.SerializedName <fields>;
}

# App models
-keep class com.churchkoncho.app.api.models.** { *; }

# Keep BuildConfig
-keep class com.churchkoncho.app.BuildConfig { *; }

# Shimmer
-keep class com.facebook.shimmer.** { *; }

# org.json
-dontwarn org.json.**
