package com.example.data.model

import android.graphics.Bitmap

enum class CameraMode(val label: String) {
    CAMARA_LENTA("Cámara lenta"),
    VIDEO("Video"),
    FOTO("Foto"),
    RETRATO_AI("Retrato"),
    RAFAGA("Ráfaga"),
    NOCHE_AI("Noche IA"),
    MEJORAR_IA("Mejorar IA"),
    PRO("Pro")
}

enum class CameraQuality(val label: String, val resolution: String, val isHighDef: Boolean) {
    ULTRA_MAX_SENSOR("Sensor Ultra-Res 50MP", "8192x6144", true),
    FHD_1080P("HD 1080p", "1920x1080", true),
    UHD_4K("4K UHD", "3840x2160", true),
    SD_720P("HD 720p", "1280x720", true)
}

enum class FpsRate(val label: String, val fpsValue: Int) {
    FPS_30("30 FPS", 30),
    FPS_60("60 FPS", 60),
    FPS_120("120 FPS", 120)
}

enum class AspectRatioMode(val label: String, val ratioWidth: Int, val ratioHeight: Int) {
    RATIO_9_16("9:16", 9, 16),
    RATIO_1_1("1:1", 1, 1),
    RATIO_4_3("4:3", 4, 3),
    RATIO_16_9("16:9", 16, 9),
    RATIO_21_9("21:9", 21, 9)
}

enum class AiEnhancementType(
    val title: String,
    val description: String,
    val iconName: String
) {
    SUPER_RESOLUCION(
        "Super-Resolución 4K",
        "Reconstrucción inteligente de micro-texturas y píxeles faltantes",
        "Speed"
    ),
    REDUCCION_RUIDO(
        "Eliminar Ruido & Grano",
        "Filtrado neuronal bilateral de ruido térmico e ISO",
        "AutoFixHigh"
    ),
    RESTAURACION_FACIAL(
        "Restauración Facial",
        "Realce natural de rasgos, ojos luminosos y micro-detalle de piel",
        "Face"
    ),
    ILUMINACION_HDR(
        "Iluminación HDR Dinámica",
        "Recuperación de sombras y compensación áurea de altas luces",
        "WbSunny"
    ),
    ANTI_BORROSO(
        "Corrección de Borrosidad",
        "Enfoque predictivo y corrección de trepidación",
        "CenterFocusStrong"
    ),
    COLOR_VIBRANTE(
        "Realce de Color KDF",
        "Mapeo de tonos oro, plata y contraste cinematográfico profundo",
        "Palette"
    )
}

enum class SceneTag(val label: String, val iconName: String) {
    RETRATO("Retrato Semántico", "Face"),
    PAISAJE("Paisaje Abierto", "Landscape"),
    CIELO_AUREO("Cielo Áureo", "WbSunny"),
    COMIDA("Gastronomía", "Restaurant"),
    ARQUITECTURA("Estructura Sagrada", "AccountBalance"),
    NOCHE("Baja Luminosidad", "NightsStay"),
    MACRO("Detalle Macro", "FilterVintage"),
    TEXTO("Documento Óptico", "Description"),
    DESCONOCIDO("IA Analizando Entorno...", "AutoAwesome")
}

enum class GenerativeStyle(
    val title: String, 
    val description: String, 
    val category: String,
    val isPremium: Boolean = false
) {
    NATURAL("KDF Pureza", "Captura óptica pura sin alteración cromática", "Óptico"),
    KDF_ORO_PLATA("Oro con Plata Imperial", "Oro 24K dominante con reflejos de plata líquida, negro morado y luz blanca", "KDF Luxury"),
    KDF_PLATA_ORO("Plata con Oro Real", "Plata cromada espejo dominante con filigrana de oro 24K, morado y negro", "KDF Luxury"),
    BIMETALICO_REAL_PERLA("Bimetálico Real Perla", "Aleación suprema Oro-Plata y Plata-Oro con velo nacarado blanco perla", "KDF Luxury", isPremium = true),
    LAUNCH_KDF_MORADO("Launch KDF Morado & Oro", "Obsidiana negra, morado imperial profundo, oro pulido y plata espejo", "KDF Luxury"),
    KDF_CORONA_SOLAR("Corona Solar 24K", "Altas luces bañadas en oro fundido con sombras obsidiana profundas", "KDF Luxury"),
    KDF_PLATINO_IMPERIAL("Platino Imperial", "Reflejos de platino frío, contraste cristalino y negros puros", "KDF Luxury"),
    KDF_OBSIDIANA_VIOLETA("Obsidiana Violeta", "Tonos profundos amatista, sombras de terciopelo negro y borde plata", "KDF Luxury"),
    KDF_DIAMANTE_BLANCO("Diamante Especular", "Claridad cristalina, blancos puros radiantes y micro-contraste de joya", "KDF Luxury", isPremium = true),
    KDF_BRONCE_ANTIGUO("Bronce & Oro Viejo", "Pátina metálica cálida de bronce imperial y reflejos de plata", "KDF Luxury"),
    CINE_TEAL_ORANGE("Blockbuster Teal & Orange", "Sombras azul petróleo cinematográficas y pieles cálidas doradas", "Cinematográfico"),
    CINE_ANAMORFICO_AZUL("Anamórfico Sci-Fi", "Tono azul cobalto de lente anamórfica y contraste de película 70mm", "Cinematográfico"),
    CINE_ESMERALDA_MATRIX("Thriller Esmeralda", "Atmósfera verde esmeralda profunda y luces de tungsteno", "Cinematográfico"),
    CINE_ARENA_DUNE("Épico Desierto Áureo", "Tonos ocre, arena dorada cálida y atmósfera solar cinematográfica", "Cinematográfico"),
    CINE_TERCIOPELO_ROJO("Terciopelo Carmesí", "Rojos profundos de teatro clásico y sombras dramáticas", "Cinematográfico", isPremium = true),
    CINE_NOIR("Cine Noir", "Monocromo plateado con alto rango dinámico", "Cinematográfico"),
    FILM_KODACHROME_64("Kodachrome 64", "Rojos vibrantes, amarillos cálidos y contraste documental clásico", "Analógico & Film"),
    FILM_PORTRA_400("Portra 400 Cálido", "Tonos de piel naturales y suaves con luces pastel cremosas", "Analógico & Film"),
    FILM_FUJI_VELVIA("Velvia Naturaleza Viva", "Saturación rica en verdes esmeralda, cielos azules y contraste vivo", "Analógico & Film"),
    FILM_CINESTILL_800T("CineStill 800T Noche", "Balance de tungsteno nocturno con halos rojizos en altas luces", "Analógico & Film"),
    FILM_POLAROID_INSTANT("Instantánea Polaroid", "Sombras lavadas nostálgicas y dominante cálida cremosa", "Analógico & Film"),
    FILM_SEPIA_IMPERIAL("Sepia Oro Antiguo", "Virado químico en sales de oro y plata del siglo XIX", "Analógico & Film"),
    RETRATO_SEDA_PORCELANA("Piel Seda & Porcelana", "Suavizado luminoso de retrato editorial con tono rosado sutil", "Retrato & Moda"),
    RETRATO_ESTUDIO_MILAN("Editorial Milán", "Contraste de pasarela de alta costura con neutros elegantes", "Retrato & Moda"),
    RETRATO_LUZ_VENTANA("Luz de Ventana Rembrandt", "Claroscuro suave de estudio con calidez ámbar natural", "Retrato & Moda"),
    RETRATO_REVISTA_VOGUE("Portada Glamour Oro", "Piel radiante, micro-contraste nítido y brillos champán", "Retrato & Moda", isPremium = true),
    BN_ILFORD_HP5("Ilford Plata Clásico", "Blanco y negro documental con rango tonal amplio y grano fino", "Blanco & Negro"),
    BN_ALTO_CONTRASTE("Silueta Obsidiana B&N", "Blancos puros explosivos y negros absolutos de calle", "Blanco & Negro"),
    BN_SELENIO_FRIO("Virado al Selenio", "Monocromo con matiz frío de plata azulada y profundidad metálica", "Blanco & Negro"),
    BN_PLATINO_PALADIO("Platino & Paladio", "Impresión noble en blanco y negro con medios tonos cálidos", "Blanco & Negro", isPremium = true),
    NOCHE_AURORA_BOREAL("Aurora Boreal", "Luminiscencia nocturna en verde esmeralda y violeta cósmico", "Nocturno & Neón"),
    NOCHE_ULTRAVIOLETA("Ultravioleta Cuántico", "Resplandor púrpura eléctrico y azul profundo para baja luz", "Nocturno & Neón"),
    NOCHE_LASER_CIAN("Láser Cian & Plata", "Acentos cian hielo sobre sombras nocturnas limpias", "Nocturno & Neón"),
    PAISAJE_BOSQUE_MISTICO("Bosque Místico", "Verdes profundos, niebla plateada y follaje rico", "Naturaleza & Paisaje"),
    PAISAJE_AZUL_MEDITERRANEO("Azul Mediterráneo", "Cielos y mares turquesa intensos con luz blanca solar", "Naturaleza & Paisaje"),
    PAISAJE_OTONO_IMPERIAL("Otoño Dorado", "Hojas cobrizas, ámbar intenso y luz dorada de tarde", "Naturaleza & Paisaje"),
    TIKTOK_GLAM("Belleza Glam TikTok", "Piel de porcelana suave, micro-brillo dorado y ojos luminosos", "TikTok Viral"),
    TIKTOK_GOLDEN_HOUR("Hora Dorada (Golden Hour)", "Luz cálida de atardecer dorado, flare solar y tonos miel", "TikTok Viral"),
    TIKTOK_VINTAGE_90S("Cámara Retro 90s", "Tono analógico cálido, grano sutil y nostalgia vintage", "TikTok Viral"),
    TIKTOK_CYBER_NEON("Neón Tokio", "Cian eléctrico, magenta pop y contraste nocturno vibrante", "TikTok Viral"),
    TIKTOK_DREAMY_PASTEL("Fantasía Pastel", "Difusión etérea, tonos melocotón y lavanda suaves", "TikTok Viral"),
    TIKTOK_RETRO_VHS("Glitch VHS", "Efecto cinta analógica con aberración cromática retro", "TikTok Viral"),
    TIKTOK_ANIME("Estilo Anime", "Colores puros radiantes, cielos vivos y contornos nítidos", "TikTok Viral"),
    TIKTOK_DRAMA_SILVER("Plata & Drama B&N", "Monocromo plateado con negros profundos y brillo", "TikTok Viral"),
    TIKTOK_SUN_KISSED("Bronceado Sun-Kissed", "Tono bronce dorado veraniego y piel luminosa", "TikTok Viral"),
    CYBERPUNK("Cyberpunk 2099", "Resplandores cian-magenta y aberración cromática", "Generativo"),
    OLEO_CLASICO("Óleo Real", "Claroscuro renacentista y textura de lienzo", "Generativo"),
    MATRIX_GOLD("Matrix Gold", "Lluvia de datos dorados y fosforescencia sacra", "Sacro"),
    HOLOGRAMA_KDF("Holograma KDF", "Geometría sagrada y refracción óptica", "Sacro"),
    ACUARELA_SACRA("Acuarela Sacra", "Pigmentos etéreos y bordes fluidos", "Generativo")
}

enum class KdfLaunchTheme(
    val title: String,
    val subtitle: String,
    val badge: String,
    val isSilverDominant: Boolean = false,
    val isPremium: Boolean = false
) {
    ORO_CON_PLATA(
        "Oro con Plata Imperial",
        "Oro 24K pulido exterior con interior de plata líquida, negro obsidiana, morado y toques blancos",
        "ORO • PLATA",
        isSilverDominant = false,
        isPremium = false
    ),
    PLATA_CON_ORO(
        "Plata con Oro Real",
        "Plata cromada espejo exterior con núcleo de oro 24K, negro obsidiana, morado y toques blancos",
        "PLATA • ORO",
        isSilverDominant = true,
        isPremium = false
    ),
    LAUNCH_KDF_DUAL(
        "Launch KDF Dual Bimetálico",
        "Alternancia simétrica Oro con Plata y Plata con Oro sobre cristal negro-morado y blanco",
        "LAUNCH KDF",
        isSilverDominant = false,
        isPremium = false
    ),
    BIMETALICO_REAL_PERLA(
        "Bimetálico Real Perla",
        "Edición de colección: Oro 24K, Plata Espejo, Morado Imperial y Destellos Blanco Perla",
        "PREMIUM",
        isSilverDominant = true,
        isPremium = true
    ),
    LAUNCH_KDF_SUPREMO(
        "Launch KDF Corona Áurea",
        "Alta relojería suiza: Doble bisel Oro-Plata y Plata-Oro con aura violeta cuántica",
        "SUPREMO",
        isSilverDominant = false,
        isPremium = true
    )
}

enum class ArDepthEffect(val title: String, val description: String) {
    NINGUNO("Sin Efecto AR", "Sin capas de profundidad"),
    LLUVIA_DIGITAL("Lluvia Digital Trasera", "Partículas cibernéticas detrás del sujeto"),
    POLVO_AUREO("Partículas Áureas", "Destellos de oro flotantes en el espacio"),
    AURA_SAGRADA("Aura Dorada KDF", "Halo sagrado áureo alrededor de la silueta"),
    REJILLA_CIBERNETICA("Rejilla de Profundidad", "Malla tridimensional en plano de suelo")
}

enum class AiIntelligenceLevel(val title: String, val description: String) {
    BASICA("IA Básica", "Solo detección de escena y balance de blancos"),
    EQUILIBRADA("Equilibrada", "Segmentación semántica y HDR adaptativo"),
    TOTAL_IA("Total de IA (NPE)", "Procesamiento generativo completo y superresolución")
}

enum class NpuPowerMode(val title: String, val description: String) {
    ECO("Ahorro de Batería", "Uso ligero del NPU (15W equiv.)"),
    EQUILIBRADO("Equilibrado", "Rendimiento óptimo térmico"),
    TURBO_ULTRA("Turbo Ultra", "Máxima frecuencia NPU para latencia ultrabaja")
}

data class FocusTarget(
    val xRatio: Float = 0.5f,
    val yRatio: Float = 0.45f,
    val widthRatio: Float = 0.28f,
    val heightRatio: Float = 0.32f,
    val label: String = "Sujeto Principal",
    val confidence: Float = 0.94f,
    val isLocked: Boolean = true
)

data class TelemetryState(
    val iso: Int = 125,
    val shutterSpeed: String = "1/250s",
    val evBias: Float = 0.0f,
    val colorTempK: Int = 5400,
    val aperture: String = "f/1.8",
    val focalLength: String = "26mm (1.0x)",
    val gyroPitchDeg: Float = 0.0f,
    val gyroRollDeg: Float = 0.0f,
    val isLevel: Boolean = true,
    val npuTempC: Float = 36.5f,
    val sensorFps: Int = 60,
    val is4kActive: Boolean = true,
    val isHdrActive: Boolean = true,
    val sharpnessScore: Int = 98,
    val compositionTip: String = "Composición áurea balanceada • Sujeto en punto focal",
    val dynamicRangeDb: Float = 94.2f
)

enum class HistogramMode(val label: String) {
    OFF("Desactivado"),
    LUMA("Luminancia"),
    RGB("RGB")
}

enum class ZebraClippingMode(val label: String, val threshold: Float) {
    OFF("Desactivado", 1.0f),
    ZEBRA_90("90% Advertencia", 0.90f),
    ZEBRA_100("100% Recorte Blanco", 1.0f)
}

enum class FocusPeakingColor(val label: String) {
    OFF("Desactivado"),
    AMBER_GOLD("Oro Áureo"),
    CYAN_SILVER("Cian Plateado")
}

enum class ProLensOption(val zoomLabel: String, val title: String, val zoomFactor: Float) {
    ULTRA_WIDE("0.5x", "13mm Ultra-Gran Angular", 0.5f),
    WIDE_MAIN("1.0x", "24mm Gran Angular Principal", 1.0f),
    TELE_2X("2.0x", "48mm Teleobjetivo Óptico", 2.0f),
    PERISCOPE_5X("5.0x", "120mm Periscopio Pro", 5.0f)
}

enum class CaptureFormatMode(val label: String, val badge: String, val description: String) {
    ULTRA_HDR("Ultra HDR 10-bit", "HDR", "HDR Dinámico 10-bit con mapeo tonal amplio"),
    RAW_DNG("RAW + DNG", "RAW", "Sensor puro sin procesar 14-bit DNG + JPEG"),
    PRO_JPEG("Pro JPEG 100%", "JPG", "Compresión lossless de alta tasa de bits")
}


