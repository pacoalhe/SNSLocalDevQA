package mx.ift.sns.negocio.semaforo;

import java.text.ParseException;

public interface IJobSemaforoService {

    /**
     * Realiza el proceso de agregar las referencias correspondientes de los calculos del semaforo a las solicitudes
     * requeridas.
     */
    // void procesoAgregaCalculoToSolicitudes();

    /**
     * Realiza el proceso de generar los calculos de inicio a CalculoSolicitudSemaforo.
     */
    void procesoGeneraCalculoInicial();

    /**
     * Realiza el calculo de dias restantes de la configuracion por cada ejecucion.
     */
    void procesaCalculoDiasRest();

    /**
     * Realiza el calculo de total dias configurados, pero de una solicitud determinada.
     * @throws ParseException
     */
    void getDiasTramiteConfig() throws ParseException;

    /**
     * Realiza el calculo de total dias configurados en base a la fechaSolicitud y fechaConfigurada, obteniendo los dias
     * inhabiles, despues se suman estos dias para obtener la fecha final de configuracion. considerados obteniendo el
     * total.
     * @throws ParseException
     */
    void getTotalDiasTramiteConfig() throws ParseException;

    /**
     * Realiza el calculo de porcentaje de acuerdo la configuracion inicial y su variacion.
     * @throws ParseException
     */
    void procesaCalculoPorcTemp() throws ParseException;

    /**
     * Realiza el calculo de porcentaje de acuerdo la configuracion inicial y su variacion.
     */
    void procesaCalculoConfigColor();

    /**
     * Realiza mismo proceso que getTotalDiasTramiteConfig(), pero solo recalcula dias sobrantes agregados a la fecha
     * aproximada.
     * @throws ParseException
     */
    void getTotalDiasSobrantesConfig() throws ParseException;

    /**
     * Indica si es dia habil para ejecucion del Cron inicial. Si es verdadero se ejecuta.
     * @return boolean
     */
    boolean isDiaHabilEjecucionInitCron() throws ParseException;

    /**
     * Indica si es dia habil para ejecucion del Cron. Si es verdadero se ejecuta.
     * @return boolean
     */
    boolean isDiaHabilEjecucionCron() throws ParseException;

}
