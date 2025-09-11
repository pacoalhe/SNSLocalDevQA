package mx.ift.sns.web.backend.reportes;

/**
 * Interfaz con las constantes para los reportes con los valores de los identificadores.
 * @author Silvia Esther Miranda Bravo
 */
public interface IReportesSNSConstantes {

	/** Identificadores de los tipos de reporte. */
	public static final int TIPO_REPORTE_NN = 1;
	public static final int TIPO_REPORTE_CPSI = 5;

	/** Identificadores de los reportes NN. */
	public static final int NN_PLAN_NACIONAL_NUMERACION_PST = 1;
	public static final int NN_NNG_PLAN_NACIONAL_NUMERACION_CONSOLIDADO = 2;

	/** Identificadores de los reportes CPSI. */
	public static final int CPSI_REPORTE_ASIGNADOS_PST = 1;
	public static final int CPSI_REPORTE_ASIGNADOS_IFT = 2;
	public static final int CPSI_REPORTE_CPSI_EN_RESERVA = 3;
	public static final int CPSI_REPORTE_CPSI_LIBERADOS = 4;
	public static final int CPSI_REPORTE_CPSI_DEVUELTOS_PST = 5;
	public static final int CPSI_REPORTE_PENDIENTES_DEVOLUCION= 6;
	public static final int CPSI_REPORTE_PENDIENTES_CESION= 7;
}
