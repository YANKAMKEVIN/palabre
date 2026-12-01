# Koin résout les ViewModels par leur classe : on garde leurs noms.
-keep class * extends androidx.lifecycle.ViewModel { <init>(...); }
# Ressources Compose Multiplatform (lues par chemin).
-keep class dev.kevin.palabre.resources.** { *; }
-dontwarn org.slf4j.**
# Ktor et OkHttp (salons en ligne) : classes optionnelles absentes d'Android.
-dontwarn java.lang.management.**
-dontwarn org.conscrypt.**
-dontwarn org.bouncycastle.**
-dontwarn org.openjsse.**
-dontwarn okhttp3.internal.platform.**
-dontwarn io.ktor.**
