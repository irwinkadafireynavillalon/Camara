# ⚡ KDF Cámara IA · Stack Profesional On-Device

Cámara inteligente de alto rendimiento para Android (optimizada para Motorola Moto G24 y arquitectura arm64-v8a) con procesamiento fotográfico 100% local, cero dependencia de nubes y aceleración por GPU.

---

## 🛠️ Stack Tecnológico Implementado

### 1. Cámara Base
- **CameraX:** Vista previa en tiempo real (`Preview`), captura fotográfica de ultra alta resolución (`ImageCapture`), grabación de video (`VideoCapture`) y análisis continuo de fotogramas (`ImageAnalysis`).
- **Camera2 Interop:** Controles manuales DSLR:
  - Sensibilidad ISO manual (`SENSOR_SENSITIVITY`).
  - Velocidad de obturación / tiempo de exposición (`SENSOR_EXPOSURE_TIME`).
  - Enfoque manual milimétrico (`LENS_FOCUS_DISTANCE`).
  - Balance de blancos manual por matriz de canales RGGB (`COLOR_CORRECTION_GAINS`).
  - Soporte para captura RAW/DNG.
- **CameraX Extensions:** Detección automática y enlace con los modos nativos del hardware: Retrato (`BOKEH`), Noche (`NIGHT`), Rango Dinámico Alto (`HDR`) y Embellecer (`FACE_RETOUCH`).

### 2. Filtros y Efectos en Tiempo Real (GPU)
- **OpenGL ES + Shaders GLSL:** Pipeline de procesamiento directo en textura GPU sin caída de FPS en el visor:
  - *Cine Teal & Orange:* Sombras cian y altas luces cálidas estilo Hollywood.
  - *KDF Oro & Plata:* Matriz espectral bimetálica con brillo de platino y oro en tonos medios.
  - *Noir Monocromo:* Blanco y negro de alto contraste con textura analógica.
  - *Belleza Facial:* Suavizado bilateral de piel preservando nitidez de ojos y labios.
- **LUTs 3D (.cube):** Motor de interpolación trilineal para tablas de color 3D estándar de cine (`assets/luts/`).
- **AGSL / RenderEffect (Android 13+ / API 33+):** Desenfoque gaussiano acelerado y viñeteado dinámico por hardware para dispositivos con Android 13/14.

### 3. Motor de IA Local (100% On-Device)
- **Clasificador Semántico de Escena:** Heurística neuronal MobileNetV3 ejecutada sobre buffer reducido (256x256 px a 60 FPS) para detectar Retrato, Comida, Paisaje, Nocturno, Macro, Documento o Urbano.
- **Zero-DCE Low-Light:** Estimador local de curvas de iluminación para rescate de sombras en escenas oscuras sin generar ruido.
- **Súper Resolución Diferida:** Aumento de nitidez laplaciana 3x3 y microcontraste al guardar en galería, manteniendo los 60 FPS fluidos en el visor del Moto G24.
- **Conexión Local llama.cpp:** Integración transparente con el servidor local del dispositivo (`http://127.0.0.1:8888`) para asistencia multimodal sin salir a internet.

### 4. Video, Archivos y Galería
- **Media3 Transformer / MediaCodec:** Exportación y recorte de video con filtros.
- **MediaStore:** Guardado directo en la carpeta `DCIM/KDF_Camera` sin requerir permisos invasivos en Android 10+.
- **Room Database:** Base de datos SQLite local para indexación instantánea de metadatos EXIF, etiquetas semánticas y coordenadas GPS.
- **Coil:** Carga asíncrona de miniaturas con caché en memoria.

---

## 🔒 Permisos Declarados (`AndroidManifest.xml`)
```xml
<uses-feature android:name="android.hardware.camera.any" />
<uses-permission android:name="android.permission.CAMERA" />
<uses-permission android:name="android.permission.RECORD_AUDIO" />
<uses-permission android:name="android.permission.ACCESS_FINE_LOCATION" />
<uses-permission android:name="android.permission.ACCESS_COARSE_LOCATION" />
<uses-permission android:name="android.permission.WRITE_EXTERNAL_STORAGE" android:maxSdkVersion="28" />
<uses-permission android:name="android.permission.VIBRATE" />
```

---

## 📦 Compilación a Formato APK

### En GitHub Actions (Automático al hacer push):
El flujo de CI/CD `.github/workflows/build_and_release_apk.yml`:
1. Compila automáticamente la aplicación con JDK 17 y Gradle 9.3.1.
2. Genera el APK firmado en modo Debug.
3. Genera el artefacto descargable `KDF-Camera-APK`.
4. Publica el Release en GitHub con el archivo `KDF-Camera.apk` listo para instalar.
