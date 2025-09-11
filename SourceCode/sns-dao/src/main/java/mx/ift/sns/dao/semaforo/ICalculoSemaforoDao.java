package mx.ift.sns.dao.semaforo;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

import mx.ift.sns.dao.IBaseDAO;
import mx.ift.sns.modelo.calendario.CatalogoCalendar;
import mx.ift.sns.modelo.semaforo.CalculoDiasSemaforo;
import mx.ift.sns.modelo.semaforo.CalculoSolicitudSemaforo;
import mx.ift.sns.modelo.semaforo.ConfiguraSemaforo;
import mx.ift.sns.modelo.solicitud.Solicitud;
import mx.ift.sns.modelo.solicitud.TipoSolicitud;

public interface ICalculoSemaforoDao extends IBaseDAO<CalculoDiasSemaforo> {

    /**
     * Devuelve una Lista de Semaforos por Tipo de Tramite.
     * @return listaSemaforos
     */
    List<CalculoDiasSemaforo> findAllSemaforosBySolicitud(TipoSolicitud solicitud);

    /**
     * Devuelve una tupla de Calculo dias por Id.
     * @param calculoId
     * @return CalculoDiasSemaforo
     */
    CalculoDiasSemaforo getCalculoDiasConfig(BigDecimal calculoId);

    /**
     * Devuelve una tupla de Calculo dias por Id del Catalogo de semaforo.
     * @param catId
     * @return CalculoDiasSemaforo
     */
    CalculoDiasSemaforo getCalculoDiasSemaforo(BigDecimal catId);

    /**
     * Realiza la actualizacion del registro con la configuracion inical al realizar le persistencia.
     * @param caluloDiasConfig
     * @param totalDiasConfig
     * @param porcentaje
     */
    void procesaConfiguracionInicio(CalculoDiasSemaforo caluloDiasConfig, Integer totalDiasConfig, Integer porcent);

    /**
     * Realiza la actualizacion del registro con la configuracion editada desde el formulario.
     * @param calculoDiasSemaforo
     * @param totalDiasConfig
     */
    void procesaConfiguracionEdicionCalculoDias(CalculoDiasSemaforo calculoDiasSemaforo, Integer totalDiasConfig);

    /**
     * Realiza la actualizacion del registro de valores de porcentajes modificados desde el formulario.
     * @param calculoDiasSemaforo
     * @param porcentGreen
     * @param porcentYell
     * @param porcentRed
     */
    void procesaConfiguracionEdicionPorcentaje(CalculoDiasSemaforo calculoDiasSemaforo,
            Integer porcentGreen, Integer porcentYell, Integer porcentRed);

    /**
     * Realiza la actualizacion de los calculos del cron, restableciendolos y recalcular de nuevo.
     * @param caluloDiasSemaforo
     */
    void procesaConfiguracionEdicionSolicitudSemaforo(BigDecimal calculoDiasId);

    /**
     * Devuelve una lista de calculos de solicitud semaforo procesados, pero que se van a modificar con la edicion de
     * variables de entorno desde el formulario.
     * @param calculoSemaforoId
     * @return lista CalculoSolicitudSemaforo
     */
    List<CalculoSolicitudSemaforo> listaConfiguracionActivaEdicion(CalculoDiasSemaforo calculoSemaforoId);

    /**
     * Realiza la actualizacion del registro al actualizar desde el formulario. Y resetea los calculos anteriores del
     * semaforo modificado.
     * @param caluloDiasSemaforo
     * @param fechaTemp
     * @param fechaConfig
     * @param diasConfig
     * @param porcentajeTemp
     * @param color
     */
    void procesaConfiguracionEdicion(CalculoDiasSemaforo caluloDiasSemaforo, Date fechaTemp, Date fechaConfig,
            Integer diasConfig, Integer porcentajeTemp, String color);

    /**
     * Devuelve la lista de semaforos con dias a configurar por el cron.
     * @param semaforoHabilitado
     * @return CalculoDiasSemaforo list
     */
    List<CalculoDiasSemaforo> listaConfigDias(String semaforoHabilitado);

    /**
     * Devuelve la lista de semaforos con porcentaje a configurar por el cron.
     * @return CalculoDiasSemaforo list
     */
    List<CalculoDiasSemaforo> listaConfigPorcTemp();

    /**
     * Realiza la actualizacion de la variacion en base al Total de dias configurados.
     * @param caluloSolictudSemaforo
     * @param calculoDiasTemp
     */
    void actualizaConfigDiasTemp(CalculoSolicitudSemaforo caluloSolictudSemaforo, Integer calculoDiasTemp);

    /**
     * Realiza la actualizacion de la variacion en base al porcentaje total.
     * @param calculoSolicitudSemaforo
     * @param porcentajeTemp
     */
    void actualizaConfigPorcTemp(CalculoSolicitudSemaforo calculoSolicitudSemaforo, Integer calculoPorcentajeTemp);

    /**
     * Valida si existe un semaforo configurado previamente.
     * @param codigoTramite
     * @return boolean
     */
    boolean isSemaforoPrevio(Integer codigoTramite);

    /**
     * Devuelve lista de calculo solicitud semaforos con porcentaje ya procesados con los dias de variacion. Lista para
     * variar el color del semaforo.
     * @param calculoId
     * @return CalculoSolicitudSemaforo list
     */
    List<CalculoSolicitudSemaforo> listaConfigColor(BigDecimal calculoId);

    /**
     * Realiza la actualizacion del color de acuerdo al porcentage de variacion.
     * @param CalculoSolicitudSemaforo
     * @param colorTemp
     */
    void actualizaConfigColorTemp(CalculoSolicitudSemaforo calculoSolicitudSemaforo, String colorTemp);

    /**
     * Devuelve un aliste de solicitudes de acuerdo el estatus y tipo de solicitud que se gestiona.
     * @param tipoTramite
     * @param enTramite
     * @return listaSolicitudes
     */
    List<Solicitud> findAllSolicitudesSemaforoByStatusAndTramiteType(String tipoTramite, String enTramite);

    /**
     * Agrega la referencia del Calculo de Solicitud Semaforo a la Solicitud.
     * @param solicitud
     * @param calculoSolicitudSemaforo
     */
    void updateCalculoSolicitudToSolicitud(Solicitud solicitud, CalculoSolicitudSemaforo calculoSolicitudSemaforo);

    /**
     * Verifica si existen semaforos configurados para continuar el proceso.
     * @return boolean
     */
    boolean haySemaforosConfigurados();

    /**
     * Devuelve un calculo de dias del semaforo para configuraciones iniciales.
     * @param calculoDiasId
     * @return CalculoDiasSemaforo
     */
    CalculoDiasSemaforo getSemaforoToSolicitudDisponible(BigDecimal calculoDiasId);

    /**
     * Devuelve la lista de tramites que estan pendientes por configurar o enlazar con calculo de semaforo.
     * @return listaSemaforos
     */
    // List<Solicitud> getSolicitudesSemaforoPendientes();

    /**
     * Devuelve la lista de tramites que se van a agregar al CalculoSolicitudSemaforo.
     * @param codigoSolicitud
     * @return listaSemaforosSemaforo
     */
    List<Solicitud> getSolicitudesSemaforoByTipoSolicitud(Integer codigoSolicitud);

    /**
     * Devuelve la lista de tramites que estan pendientes por configurar su fecha temporal adicionada desde fecha de
     * solicitud.
     * @return listaSemaforos
     */
    List<Solicitud> getSolicitudesSemaforoToConfig();

    /**
     * Devuelve la lista de tramites que estan pendientes por configurar su fecha final.
     * @return listaSolicitudes
     */
    List<Solicitud> getSolicitudesSemaforoToConfigFechaFinal();

    /**
     * Devuelve la lista de tramites que tienen dias restantes por configurar..
     * @return listaSolicitudes
     */
    List<Solicitud> getSolicitudesSemaforoToConfigDiasResultantes();

    /**
     * Devuelve lista de catalogos de dias inhabiles.
     * @return listaDiasInhabiles
     */
    List<CatalogoCalendar> getListCatalogoDiasInhabiles();

    /**
     * Agrega la fecha de configuracion default calculada en desde la fecha de registro de una Solicitud.
     * @param calculoSolicitudSemaforo
     * @param fechaConfiguradaTemp
     */
    void addFechaConfiguracionCalculada(CalculoSolicitudSemaforo calculoSolicitudSemaforo, Date fechaConfiguradaTemp);

    /**
     * Persiste el registro recibido
     * @param calculoSolicitudSemaforo
     * @return CalculoSolicitudSemaforo
     */
    CalculoSolicitudSemaforo addCalculoSolicitudSemaforo(CalculoSolicitudSemaforo calculoSolicitudSemaforo);

    /**
     * Devuelve una tupla de Calculo Solicitud Semaforo por Id.
     * @param calculoSolicitudId
     * @return CalculoSolicitudSemaforo
     */
    CalculoSolicitudSemaforo getCalculoSolicitudSemaforo(BigDecimal calculoSolicitudId);

    /**
     * Verifica si existe un calculoSolicitudSemaforo previo.
     * @return boolean
     */
    boolean existeCalculoPrevio(BigDecimal id);

    /**
     * Devuelve una lista de solicitud semaforo por Id calculo dias para calculo de dias restantes.
     * @param calculoId
     * @return listaCalculoSolicitudesSemaforos
     */
    List<CalculoSolicitudSemaforo> getCalculoSolicitudesSemaforos(BigDecimal calculoId);

    /**
     * Devuelve una lista de solicitud semaforo por Id calculo dias para calculo porcentaje.
     * @param calculoId
     * @return listaCalculoSolicitudesSemaforos
     */
    List<CalculoSolicitudSemaforo> getCalculoPorcentSolicitudesSemaforos(BigDecimal calculoId);

    /**
     * Agrega la fecha de configuracion final, insertando la suma de los fines de semana a partir de fecha config temp.
     * @param calculoSolicitudSemaforo
     * @param fechaConfiguracionFinal
     * @return CalculoSolicitudSemaforo
     */
    CalculoSolicitudSemaforo addFechaConfiguracionFinal(CalculoSolicitudSemaforo calculoSolicitudSemaforo,
            Date fechaConfiguracionFinal);


    /**
     * Devuelve una tupla de Calculo dias por Id del Catalogo de semaforo.
     * @param configuraSemaforo
     * @return CalculoDiasSemaforo
     */
    CalculoDiasSemaforo getCalculoDiasSemaforoByConfSemaforo(ConfiguraSemaforo configuraSemaforo);

}
