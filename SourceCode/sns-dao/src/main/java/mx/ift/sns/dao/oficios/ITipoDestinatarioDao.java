package mx.ift.sns.dao.oficios;

import java.util.List;

import mx.ift.sns.modelo.oficios.TipoDestinatario;

/**
 * Interfaz de definición de los métodos para base de datos de Tipos de Destinatario.
 */
public interface ITipoDestinatarioDao {

    /**
     * Recupera el catálogo de tipos de destinatario.
     * @return List
     */
    List<TipoDestinatario> findAllTiposDestinatario();

    /**
     * Recupera la lista de registros del catálogo que en el campo 'ES_FILTRO_BUSQUEDA' tienen 1
     * Esta lista se usa en las pantallas de consulta como filtros
     * 
     * @return List<TipoDestinatario> , registros encontrados
     */
    List<TipoDestinatario> findAllTiposDestinatarioParaFiltros();
    
    /**
     * Recupera un Tipo Destinatario por su código.
     * @param pCdgDestinatario Código de Tipo de Destinatario
     * @return TipoDestinatario
     */
    TipoDestinatario getTipoDestinatarioByCdg(String pCdgDestinatario);

    /**
     * Recupera una lista controlada de tipos de destinatario.
     * @return List
     */
    List<TipoDestinatario> getTiposDestinatario();

}
