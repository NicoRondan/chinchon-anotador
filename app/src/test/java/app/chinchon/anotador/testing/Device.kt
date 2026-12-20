package app.chinchon.anotador.testing

/**
 * Pantalla simulada con calificadores de Robolectric. [id] es el nombre de la
 * carpeta de capturas.
 */
enum class Device(
    val id: String,
    val widthDp: Int,
    val heightDp: Int,
    val dpi: Int,
    val fontScale: Float = 1f,
    /** `true` = sólo se capturan los estados con un campo en foco (ver [PHONE_IME]). */
    val imeOnly: Boolean = false,
    /** `true` = tema oscuro del sistema (Reverso); `false` = claro (Anverso). */
    val night: Boolean = true,
) {
    /** Principal: 412×915 dp a densidad 2.625 (Pixel 7/8), esquema oscuro (Reverso). */
    PHONE("phone-412x915", 412, 915, 420),

    /** El mismo teléfono con el esquema claro (Anverso). */
    PHONE_LIGHT("phone-light-412x915", 412, 915, 420, night = false),

    /** Teléfono chico: 320×640 dp a densidad 2. */
    SMALL("small-320x640", 320, 640, 320),

    /** 360×800 dp con letra del sistema al 130 %. */
    FONT_130("font130-360x800", 360, 800, 480, fontScale = 1.3f),

    /** 360×800 dp con letra del sistema al 200 % (el máximo de Android). */
    FONT_200("font200-360x800", 360, 800, 480, fontScale = 2.0f),

    /** Tablet vertical: 800×1280 dp a densidad 1.5. */
    TABLET("tablet-800x1280", 800, 1280, 240),

    /**
     * Aproximación del teléfono principal CON EL TECLADO ABIERTO: Robolectric no dibuja el teclado,
     * así que se achica la ventana a lo que deja libre (915 − ~320 dp), que es lo que le queda a la
     * app con `adjustResize`. Sólo para los estados donde se usa el teclado DEL SISTEMA (los nombres del setup;
     * la carga de puntos usa el teclado propio de la app).
     */
    PHONE_IME("phone-ime-412x595", 412, 595, 420, imeOnly = true),
    ;

    val qualifiers: String get() = "w${widthDp}dp-h${heightDp}dp-port-${if (night) "night" else "notnight"}-${dpi}dpi"

    override fun toString(): String = id
}
