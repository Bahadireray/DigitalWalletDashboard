# Retrofit / OkHttp models are simple DTOs. Keep signatures for generic parsing.
-keepattributes Signature
-keepattributes RuntimeVisibleAnnotations

# Gson DTOs used by Retrofit.
-keep class com.example.digitalwalletdashboard.data.remote.dto.** { *; }
