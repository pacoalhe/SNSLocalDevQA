package mx.ift.sns.modelo.constants;

/**
 * Constantes para la configuracion de semaforo.
 */
public final class SemaforoConstant {

    /** Indica que el semeforo esta habilitado. */
    public static final String SEMAFORO_HABILITADO = "Y";

    /** Indica que el semaforo esta habilitado sin color por defecto. */
    public static final String VALOR_COLOR_DEFAULT = "N";

    /** Codigos de tipos de solicitud. */
    public static final Integer REPORTE_UTILIZACION_NUM_NG = 31;

    public static final Integer REPORTE_UTILIZACION_NUM_NG_PRO = 32;

    public static final Integer REPORTE_UTILIZACION_NUM_NNG = 33;

    public static final Integer REPORTE_UTILIZACION_NUM_NNG_PRO = 35;

    public static final Integer REPORTE_UTILIZACION_NUM_NNG_ESP = 34;

    public static final Integer REPORTE_UTILIZACION_CPSI = 37;

    public static final Integer REPORTE_UTILIZACION_CPSN = 36;

    /** Estatus 'En trámite' de la solicitud. */
    public static final String EN_TRAMITE = "E";

    /** Estatus 'Iniciada' de la solicitud. */
    public static final String EN_PROCESO = "I";

    /** Estatus 'Prevenida' de la solicitud. */
    public static final String PREVENIDA = "P";

    /** Estatus 'Subsanada' de la solicitud. */
    public static final String SUBSANADA = "S";

    /** Estatus 'Con Prórroga' de la solicitud. */
    public static final String CON_PRORROGA = "R";

    /** Estatus 'Con Prórroga' de la solicitud. */
    public static final String VERDE = "V";

    /** Año 2023 en curso. */
    public static final Integer ANIO_EN_CURSO = new Integer(2023);

    /** Año 2024. */
    public static final Integer ANIO_24 = new Integer(2024);

}
