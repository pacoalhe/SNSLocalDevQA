package mx.ift.sns.dao.bitacora;

import java.util.List;

import mx.ift.sns.modelo.bitacora.CatalogoSubmodulo;

/**
 * Interfaz del DAO de Submodulo.
 */
public interface ISubmoduloDAO {

	/**
     * Devuelve el submodulo por identificador del módulo y tipo de solicitud.
     * @param idModulo
     * @param idTipoSolicitud
     * @return CatalogoSubmodulo
     */
	CatalogoSubmodulo findSubmoduloTramiteByModuloSolicitud(Integer idModulo, Integer idTipoSolicitud);
	
	/**
     * Devuelve el submodulo por identificador del módulo y tipo de solicitud.
     * @param idModulo
     * @param idTipoSolicitud
     * @return CatalogoSubmodulo
     */
	CatalogoSubmodulo findSubmoduloTramiteByModuloSubmodulo(Integer idModulo, Integer idSubmodulo);
	
	/**
     * Devuelve el listado de submodulos por identificador del módulo.
     * @param idModulo
     * 
     * @return lista
     */
	List<CatalogoSubmodulo> findSubmodulosByModulo(Integer idModulo);
	
	/**
     * Devuelve el submodulo por identificador del submódulo.
     * @param idSubmodulo
     * 
     * @return CatalogoSubmodulo
     */
	CatalogoSubmodulo findSubmoduloById(Integer idSubmodulo);
	
	/**
     * Devuelve el submodulo por identificador del trámite.
     * @param idSubmodulo
     * 
     * @return CatalogoSubmodulo
     */
	CatalogoSubmodulo findSubmoduloTramiteByTipoSolicitud(Integer idTipoSolicitud);
}
