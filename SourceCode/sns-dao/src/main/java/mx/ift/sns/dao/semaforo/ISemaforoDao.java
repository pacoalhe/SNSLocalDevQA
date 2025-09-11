package mx.ift.sns.dao.semaforo;

import java.util.List;

import mx.ift.sns.dao.IBaseDAO;
import mx.ift.sns.modelo.semaforo.ConfiguraSemaforo;
import mx.ift.sns.modelo.solicitud.TipoSolicitud;

/** Semaforo Data. */
public interface ISemaforoDao extends IBaseDAO<ConfiguraSemaforo> {
    /**
     * Devuelve una Lista de Semaforos a Configurar.
     * @return listaSemaforos
     */
    List<ConfiguraSemaforo> findAllSemaforos();

    /**
     * Devuelve una Lista de Semaforos a Configurar de acuerdo al tipo Tramite.
     * @return listaSemaforos
     */
    List<ConfiguraSemaforo> findAllSemaforosBySolicitud(TipoSolicitud solicitud);

    /**
     * Devuelve la configuracion para el tramite correspondiente
     */
    ConfiguraSemaforo findByTipoSolicitud(TipoSolicitud tipoSolicitud);

}
