package mx.ift.sns.dao;

public interface IComplementoPlantillaDao {
    /**
     * Devuelve el valor de un Complemento plantilla por tipo solicitud .
     * @param tipoOficio 
     * @param integer nombre
     * @return valor
     */
	String getTramiteByTipoSolicitud(Integer idtipoSolicitud, String tipoOficio);

    /**
     * Devuelve el valor de un Numeral plantilla por tipo solicitud .
     * @param tipoOficio 
     * @param integer nombre
     * @return valor
     */
	String getNumeralByTipoSolicitud(Integer idtipoSolicitud, String tipoOficio);

    /**
     * Devuelve el valor de un Plan plantilla por tipo solicitud .
     * @param tipoOficio 
     * @param integer nombre
     * @return valor
     */
	String getPlanByTipoSolicitud(Integer idtipoSolicitud, String tipoOficio);
}
