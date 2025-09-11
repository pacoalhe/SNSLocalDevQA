package mx.ift.sns.negocio;

import java.math.BigDecimal;
import java.util.List;

import mx.ift.sns.modelo.bitacora.Bitacora;
import mx.ift.sns.modelo.bitacora.CatalogoModulo;
import mx.ift.sns.modelo.bitacora.CatalogoSubmodulo;
import mx.ift.sns.modelo.filtros.FiltroBusquedaBitacoraLog;
import mx.ift.sns.modelo.solicitud.Solicitud;
import mx.ift.sns.modelo.usu.Usuario;

/**
 * Interfaz del Servicio de Bitacora.
 */
public interface IBitacoraService {

    /**
     * Devuelve los registros indicados de la bitacora.
     * @param filtro de busqueda
     * @return lista
     */
    List<Bitacora> findBitacora(FiltroBusquedaBitacoraLog filtro);

    /**
     * Devuelve el numero de registros de la bitacora.
     * @param filtro de busqueda
     * @return numero
     */
    int findBitacoraCount(FiltroBusquedaBitacoraLog filtro);

    /**
     * Almacena un msg en bitacora.
     * @param msg mensaje
     */
    void add(String msg);

    /**
     * Graba el registro indicado de la bitacora.
     * @param usuario usuario
     * @param msg mensaje
     */
    void add(Usuario usuario, String msg);
    
    /**
     * Graba el registro indicado de la bitacora.
     * @param usuario usuario
     * @param msg mensaje
     */
    void add(Usuario usuario, String msg, Integer idModulo, BigDecimal idPst, Integer idSubmodulo);


    /**
     * Graba el registro indicado de la bitacora.
     * @param
     * @param msg mensaje
     */
    void add( String msg, Integer idModulo, BigDecimal idPst, Integer idSubmodulo);


    /**
     * Graba el registro indicado de la bitacora. No esta implementado.
     * @param sol solicitud
     * @param msg mensaje
     */
    void add(Solicitud sol, String msg);
    
    /**
     * Realiza la exportación de la bitácora a Excel.
     * 
     * @return lista
     */
    byte[] getExportBitacora(FiltroBusquedaBitacoraLog filtro) throws Exception;
    
    /**
     * Trae el listado de modulos.
     * 
     * @return lista
     */
    List<CatalogoModulo> findModulos();
    
    
    /**
     * Trae el listado de submodulos por idModulo.
     * @param idModulo
     * @return lista
     */   
    List<CatalogoSubmodulo> findSubmodulos(Integer idModulo);
    

    /**
     * Trae el modulo por id.
     * @param idModulo
     * @return CatalogoModulo
     */
    CatalogoModulo findModuloById(Integer idModulo);
    
    /**
     * Trae el submodulo por id.
     * @param idSubmodulo
     * @return CatalogoSubmodulo
     */
    CatalogoSubmodulo findSubmoduloById(Integer idSubmodulo);
    
    /**
     * Trae el submodulo por idTipoSolicitud.
     * @param idTipoSolicitud
     * @return CatalogoSubmodulo
     */
    CatalogoSubmodulo findSubmoduloTramiteByTipoSolicitud(Integer idTipoSolicitud);
    
    /**
     * Graba el registro indicado de la bitacora.
     * @param
     * @param msg mensaje
     */
    void add( String msg, Integer idModulo, BigDecimal idPst, Integer idSubmodulo,String datosComplementarios);
}
