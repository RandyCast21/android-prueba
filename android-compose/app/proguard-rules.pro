# Reglas ProGuard (por defecto, sin ofuscación agresiva para la demo).
# Retrofit / Gson usan los modelos por reflexión; se conservan sus nombres.
-keep class com.catalogo.compose.data.model.** { *; }
-keep class com.catalogo.compose.data.remote.dto.** { *; }
