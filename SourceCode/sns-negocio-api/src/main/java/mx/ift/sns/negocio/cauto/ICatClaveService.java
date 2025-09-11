package mx.ift.sns.negocio.cauto;

import java.util.List;

import mx.ift.sns.modelo.cauto.CatClaveServicio;
import mx.ift.sns.modelo.nng.SolicitudClaveServicioNng;

public interface ICatClaveService {
    /**
     * Consulta de todos las solicitudes en sol_solicitud
     * @return listado de CatClaveServicio
     */
    List<CatClaveServicio> findAll() throws Exception;

    /**
     * Consulta de info para la sol_solicitud mediante identificador de archivo
     * @return object solicitud
     */
    CatClaveServicio findById(int idArchivo) throws Exception;

    /**
     * Metodo que permite realizar el guardado de una solicitud
     * @param objeto entidad
     * @return object CatClaveServicio
     */
    CatClaveServicio saveOrUpdateCatClaveServicio(CatClaveServicio entidad) throws Exception;

    /**
     * Obtiene las CatClaveServicio por la solicitud de asignacion.
     * @param solicitud CatClaveServicio
     * @return CatClaveServicio
     */
    List<CatClaveServicio> findAllCatClaveServicioBySolicitud(SolicitudClaveServicioNng solicitud);

   List<CatClaveServicio> buscarCatClavePorIdSolicitudNativo(Long idSolicitud);
    
}
