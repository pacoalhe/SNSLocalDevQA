package mx.ift.sns.negocio.cauto;

public interface UserErrorConstants {
	
    /** Constantes con los tipos de error*/
    public static final int TIPO_ERROR_NEGOCIO = 1;
    public static final int TIPO_ERROR_FORMATO = 2;
    public static final int TIPO_ERROR_BASE = 3;
    public static final int TIPO_ERROR_JAVA = 4;

	/** Constantes con el número de error */
    public static final int ERROR_INESPERADO = 3;
    public static final int ERROR_NO_EXISTE_PROVEEDOR = 51;
    public static final int ERROR_IDO_EFORMATO_INCORRECTO = 58;
    public static final int ERROR_NOMBRE_HOJA_UNO = 100;
    public static final int ERROR_CELDA_NO_NUMERICA = 101;
    public static final int ERROR_FORMATO_FECHA = 103;
    public static final int ERROR_FORMATO_FET = 104;
    public static final int ERROR_CELDA_SIN_DATOS = 204;
	public static final int ERROR_NUMERACION_INEXISTENTE = 207;
    public static final int ERROR_FORMATO_INVALIDO = 211;
	
}
