# Release-збірка: R8 стискає і обфускує код. Тут лише те, що використовується через рефлексію.

# DTO для Gson (поля читаються рефлексією). Класи додатково позначені @Keep.
-keep class com.example.lab7.data.remote.dto.** { *; }

# Retrofit: інтерфейс API і generic-сигнатури suspend-функцій.
-keepattributes Signature, InnerClasses, EnclosingMethod, RuntimeVisibleAnnotations, RuntimeVisibleParameterAnnotations
-keep,allowobfuscation,allowshrinking interface retrofit2.Call
-keep,allowobfuscation,allowshrinking class retrofit2.Response
-keep,allowobfuscation,allowshrinking class kotlin.coroutines.Continuation
-keep interface com.example.lab7.data.remote.api.** { *; }

# TensorFlow Lite викликає Java-класи з native-коду.
-keep class org.tensorflow.lite.** { *; }
-dontwarn org.tensorflow.lite.gpu.**

# Логи Android прибираються з release повністю (навіть якщо десь лишився прямий виклик).
-assumenosideeffects class android.util.Log {
    public static int v(...);
    public static int d(...);
    public static int i(...);
    public static int w(...);
    public static int e(...);
}

# TFLite Support посилається на анотації AutoValue, яких немає в runtime.
-dontwarn com.google.auto.value.AutoValue
-dontwarn com.google.auto.value.AutoValue$Builder
