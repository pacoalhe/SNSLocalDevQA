package mx.ift.sns.negocio.semaforo;

import java.math.BigDecimal;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import mx.ift.sns.dao.semaforo.ICalculoSemaforoDao;
import mx.ift.sns.dao.semaforo.implementation.CalculoSemaforoDaoImpl;
import mx.ift.sns.modelo.semaforo.CalculoDiasSemaforo;
import mx.ift.sns.modelo.semaforo.CalculoSolicitudSemaforo;

/** Clase que realiza los calculos y valores por defecto al dar de alta un registro o al editar la configuracion. */
public class ConfigSemaforoDefault {

    /** Logger. */
    private static final Logger log = LoggerFactory.getLogger(ConfigSemaforoDefault.class);

    public static final Integer PORCEN = new Integer(100);
    public static final Integer VARIACION = new Integer(1);

    /** DAO de Calculo config dias. */
    private ICalculoSemaforoDao caluloSemaforoDao;

    private CalculoDiasSemaforo calculoDiasSemaforo;

    private Integer porcentajeInicial;
    private Integer porcentajeTemp;
    private Integer totalDiasConfig;

    private Integer diasPrevencion;
    private Integer diasDesahogo;
    private Integer diasProrroga;
    private Integer diasRespuesta;
    private Integer diasEntrega;

    public ConfigSemaforoDefault(CalculoDiasSemaforo calculoDias) {
        this.calculoDiasSemaforo = calculoDias;
        this.porcentajeInicial = calculoDias.getPorcentajeAlta();
        this.totalDiasConfig = calculoDias.getTotalDiasConfigurados();
        this.diasPrevencion = calculoDias.getConfiguraSemaforo().getDiasLimitePrevencion();
        this.diasDesahogo = calculoDias.getConfiguraSemaforo().getDiasLimiteDesahogo();
        this.diasProrroga = calculoDias.getConfiguraSemaforo().getDiasLimiteProrroga();
        this.diasRespuesta = calculoDias.getConfiguraSemaforo().getDiasLimiteRespuesta();
        this.diasEntrega = calculoDias.getConfiguraSemaforo().getDiasLimiteEntrega();
        this.caluloSemaforoDao = new CalculoSemaforoDaoImpl();
    }

    public void totalDiasConfigInicial() {
        if (totalDiasConfig == null && porcentajeInicial == null) {

            // Dias de config solo para reportes de utilizacion.
            validaReportesUtilizacion();

            // Para el resto de dias de config.
            validaNoReportesUtilizacion();

            obtenerPorcentageInicial();

            // valueColorDefault();

            // caluloSemaforoDao.procesaConfiguracionInicio(calculoDias, totalDiasConfig, porcentajeInicial, color);
            caluloSemaforoDao.procesaConfiguracionInicio(calculoDiasSemaforo, totalDiasConfig, porcentajeInicial);

            // Valida que nunca se haya relizado un calculo previo para comenzar el calculo inicial.
        } else if (totalDiasConfig == 0 && porcentajeTemp == 0) {
            log.debug("El plazo de configuracion ya vencio!");
        } else {
            log.debug("Ya existe una configuracion previa!");
        }
    }

    public void totalDiasConfigEdicion() {
        if (totalDiasConfig != null) {

            // Dias de config solo para reportes de utilizacion.
            validaReportesUtilizacion();

            // Para el resto de dias de config.
            validaNoReportesUtilizacion();

            List<CalculoSolicitudSemaforo> listaCalculoSolicitudes = caluloSemaforoDao.listaConfiguracionActivaEdicion(
                    calculoDiasSemaforo);
            for (CalculoSolicitudSemaforo calculoSolicitudSemaforo : listaCalculoSolicitudes) {

                if (calculoSolicitudSemaforo != null) {

                    caluloSemaforoDao.procesaConfiguracionEdicionCalculoDias(calculoDiasSemaforo, totalDiasConfig);

                    BigDecimal calculoId = calculoDiasSemaforo.getCalculoId();
                    caluloSemaforoDao.procesaConfiguracionEdicionSolicitudSemaforo(
                            calculoId);
                }
            }
        }
    }

    // No impl
    public void configuraPorcentaje() {
        if (!(calculoDiasSemaforo == null)) {

            List<CalculoSolicitudSemaforo> listaCalculoSolicitudes = caluloSemaforoDao.listaConfiguracionActivaEdicion(
                    calculoDiasSemaforo);
            for (CalculoSolicitudSemaforo calculoSolicitudSemaforo : listaCalculoSolicitudes) {

                if (calculoSolicitudSemaforo != null) {

                    // caluloSemaforoDao.procesaConfiguracionEdicionPorcentaje(
                    // calculoDiasSemaforo, porcentajeCV, porcentajeCA, porcentajeCR);

                    BigDecimal calculoId = calculoDiasSemaforo.getCalculoId();
                    caluloSemaforoDao.procesaConfiguracionEdicionSolicitudSemaforo(
                            calculoId);
                }
            }
        }
    }

    private void validaNoReportesUtilizacion() {
        if (diasRespuesta != null) {
            // Prevención, desahogo, prorroga, diasRespuesta
            if (diasProrroga != null && diasDesahogo != null) {
                totalDiasConfig = diasProrroga + diasDesahogo + diasRespuesta;
                log.debug("Total Dias Configurados: " + totalDiasConfig);
                // Prevención, prorroga, diasRespuesta
            } else if (diasProrroga != null) {
                totalDiasConfig = diasProrroga + diasRespuesta;
                log.debug("Total Dias Configurados: " + totalDiasConfig);
                // Desahogo, diasRespuesta
            } else if (diasDesahogo != null) {
                totalDiasConfig = diasDesahogo + diasRespuesta;
                log.debug("Total Dias Configurados: " + totalDiasConfig);
                // Prevención, diasRespuesta
            } else {
                totalDiasConfig = diasRespuesta;
                log.debug("Total Dias Configurados: " + totalDiasConfig);
            }
        }
    }

    private void validaReportesUtilizacion() {
        if (diasEntrega != null) {
            // Prevención, desahogo, prorroga, entrega
            if (diasProrroga != null && diasDesahogo != null) {
                totalDiasConfig = diasProrroga + diasDesahogo + diasEntrega;
                log.debug("Total Dias Configurados: " + totalDiasConfig);
                // Prevención, prorroga, entrega
            } else if (diasProrroga != null) {
                totalDiasConfig = diasProrroga + diasEntrega;
                log.debug("Total Dias Configurados: " + totalDiasConfig);
                // Desahogo, entrega
            } else if (diasDesahogo != null) {
                totalDiasConfig = diasDesahogo + diasEntrega;
                log.debug("Total Dias Configurados: " + totalDiasConfig);
                // Prevención, entrega
            } else {
                totalDiasConfig = diasEntrega;
                log.debug("Total Dias Configurados: " + totalDiasConfig);
            }
        }
    }

    private void obtenerPorcentageInicial() {
        porcentajeInicial = PORCEN;
        log.debug("Porcentaje Default: " + porcentajeInicial);
    }

}
