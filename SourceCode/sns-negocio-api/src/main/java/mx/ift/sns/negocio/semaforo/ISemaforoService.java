package mx.ift.sns.negocio.semaforo;

import java.math.BigDecimal;
import java.util.List;

import mx.ift.sns.modelo.semaforo.CalculoDiasSemaforo;
import mx.ift.sns.modelo.semaforo.CalculoSolicitudSemaforo;
import mx.ift.sns.modelo.semaforo.ConfiguraSemaforo;
import mx.ift.sns.modelo.solicitud.TipoSolicitud;

/** Servicio de Semaforos. */
public interface ISemaforoService {

    /**
     * Devuelve una lista de Tipo de Solicitudes existentes.
     * @return lista tipoSolicitudes
     * @throws Exception
     */
    List<TipoSolicitud> getTipoSolicitudes() throws Exception;

    /**
     * Devuelve una lista de semaforos por el Tipo de Solicitud.
     * @param solicitud
     * @return lista semaforos
     * @throws Exception
     */
    List<ConfiguraSemaforo> getSemaforosBySolicitud(TipoSolicitud solicitud) throws Exception;

    /**
     * Actualiza el Semaforo.
     * @param configSemaforo
     */
    void actualizarConfigSemaforo(ConfiguraSemaforo configSemaforo);

    /**
     * Devuelve una lista de semaforos a configurar.
     * @return lista semeforos
     * @throws Exception
     */
    List<ConfiguraSemaforo> getSemaforos() throws Exception;

    /**
     * Realiza la configuracion por default al persistir el registro del catalogo de semaforos.
     * @param calculoDiasConfig
     */
    void procesaConfigDafault(CalculoDiasSemaforo calculoDiasConfig);

    /**
     * Realiza la configuracion por default al modificar el registro del catalogo de semaforos.
     * @param calculoDiasConfig
     */
    void procesaConfigEdicionDafault(CalculoDiasSemaforo calculoDiasConfig);

    /**
     * Realiza la configuracion del semaforo con datos manuales ingresados desde el formulario.
     * @param calculoDiasConfig
     */
    void procesaConfigEdicionPorcentManual(CalculoDiasSemaforo calculoDiasConfig);

    /**
     * Guarda un nuevo Semaforo.
     * @param calculoDiasSemaforo
     * @return CalculoDiasSemaforo
     */
    CalculoDiasSemaforo save(CalculoDiasSemaforo calculoDiasSemaforo);

    /**
     * Devuelve una tupla de Calculo Dias por Id.
     * @return lista semeforos
     * @throws Exception
     */

    /**
     * Devuelve un calculo de semaforo por Id.
     * @param calculoId
     * @return CalculoDiasSemaforo
     */
    CalculoDiasSemaforo getCalculoDias(BigDecimal calculoId);

    /**
     * Devuelve un calculo de semaforo por catalogoSemaforoId.
     * @param catSemaforoId
     * @return CalculoDiasSemaforo
     */
    CalculoDiasSemaforo getCalculoDiasSemaforo(BigDecimal catSemaforoId);

    /**
     * Valida si existe un semaforo configurado previo.
     * @param codigoTramite
     */
    boolean existeSemaforoPrevio(Integer codigoTramite);

    /**
     * Guarda un nuevo CalculoSemaforoSemaforo.
     * @param calculoSolicitudSemaforo
     * @return CalculoSolicitudSemaforo
     */
    CalculoSolicitudSemaforo saveSolicitudSemaforo(CalculoSolicitudSemaforo calculoSolicitudSemaforo);

    /**
     * Actualiza la configuracion de porcentajes desde el formulario.
     * @param calculoDiasSemaforo
     * @param porcentGreenColor
     * @param porcentYellColor
     * @param porcentRedColor
     */
    void actualizarConfigPorcentSemaforo(CalculoDiasSemaforo calculoDiasSemaforo, Integer porcentGreenColor,
            Integer porcentYellColor, Integer porcentRedColor);

    /**
     * Obtiene el semáforo configurado por tipo de solicitud.
     * @param TipoSolicitud tipoSolicitud
     */
	CalculoDiasSemaforo findAllSemaforosBySolicitud(TipoSolicitud tipoSolicitud);

    /**
     * Guarda el registro CalculoSemaforoInicial de la solicitud
     */
    CalculoSolicitudSemaforo createCalculoSemaforo(TipoSolicitud tipoSolicitud);

}
