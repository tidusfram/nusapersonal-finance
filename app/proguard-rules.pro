# ProGuard rules for NusaPersonalFinance / NusaweSolution
-dontwarn java.lang.invoke.**

# Keep Room entities and Backup serialization DTOs for Gson
-keep class com.nusapersonal.finance.data.entity.** { *; }
-keep class com.nusapersonal.finance.domain.BackupPayload { *; }
-keep class com.nusapersonal.finance.domain.RawBackupDto { *; }

# Keep Gson annotations and generic signatures
-keepattributes Signature
-keepattributes *Annotation*
-keep class com.google.gson.reflect.TypeToken { *; }
-keep class * extends com.google.gson.reflect.TypeToken
