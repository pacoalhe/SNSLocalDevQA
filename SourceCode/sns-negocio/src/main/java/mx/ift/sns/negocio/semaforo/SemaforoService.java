package mx.ift.sns.negocio.semaforo;

import java.math.BigDecimal;
import java.util.List;

import javax.ejb.Remote;
import javax.ejb.Stateless;
import javax.inject.Inject;

import mx.ift.sns.dao.semaforo.ICalculoSemaforoDao;
import mx.ift.sns.dao.semaforo.ICalculoSolicitudSemaforoDao;
import mx.ift.sns.dao.semaforo.ISemaforoDao;
import mx.ift.sns.dao.solicitud.ISolicitudDao;
import mx.ift.sns.dao.solicitud.ITipoSolicitudDao;
import mx.ift.sns.modelo.constants.SemaforoConstant;
import mx.ift.sns.modelo.semaforo.CalculoDiasSemaforo;
import mx.ift.sns.modelo.semaforo.CalculoSolicitudSemaforo;
import mx.ift.sns.modelo.semaforo.ConfiguraSemaforo;
import mx.ift.sns.modelo.solicitud.Solicitud;
import mx.ift.sns.modelo.solicitud.TipoSolicitud;

@Stateless(name = "SemaforoService", mappedName = "SemaforoService")
@Remote(ISemaforoService.class)
public class SemaforoService implements ISemaforoService {

    /** DAO del Semaforo. */
    @Inject
    private ISemaforoDao semaforoDao;

    /** DAO de Config Calculo Semaforo. */
    @Inject
    private ICalculoSemaforoDao calculaSemaforoDao;

    /** DAO de TipoSolicitud. */
    @Inject
    private ITipoSolicitudDao tipoSolicitudDao;

    private ConfigSemaforoDefault configDefault;

    /** DAO de calculo solicitud semaforo. */
    @Inject
    private ICalculoSolicitudSemaforoDao calculoSolicitudSemaforoDao;

    @Override
    public List<ConfiguraSemaforo> getSemaforos() throws Exception {
        List<ConfiguraSemaforo> semaforosList = semaforoDao.findAllSemaforos();
        return semaforosList;
    }

    @Override
    public List<ConfiguraSemaforo> getSemaforosBySolicitud(TipoSolicitud solicitud) throws Exception {
        return semaforoDao.findAllSemaforosBySolicitud(solicitud);
    }

    @Override
    public List<TipoSolicitud> getTipoSolicitudes() throws Exception {
        return tipoSolicitudDao.findAllTipoSolicitudes();
    }

    @Override
    public void actualizarConfigSemaforo(ConfiguraSemaforo configSemaforo) {
        // this.guardaSemaforo(configSemaforo);
        semaforoDao.saveOrUpdate(configSemaforo);
    }

    @Override
    public void procesaConfigDafault(CalculoDiasSemaforo calculoDiasConfig) {
        configDefault = new ConfigSemaforoDefault(calculoDiasConfig);
        configDefault.totalDiasConfigInicial();
    }

    @Override
    public void procesaConfigEdicionDafault(CalculoDiasSemaforo calculoDiasConfig) {
        configDefault = new ConfigSemaforoDefault(calculoDiasConfig);
        configDefault.totalDiasConfigEdicion();
    }

    @Override
    public void procesaConfigEdicionPorcentManual(CalculoDiasSemaforo calculoDiasConfig) {

        configDefault = new ConfigSemaforoDefault(calculoDiasConfig);
        configDefault.configuraPorcentaje();
    }

    @Override
    public void actualizarConfigPorcentSemaforo(CalculoDiasSemaforo calculoDiasSemaforo, Integer porcentGreenColor,
            Integer porcentYellColor, Integer porcentRedColor) {
        calculaSemaforoDao.procesaConfiguracionEdicionPorcentaje(
                calculoDiasSemaforo, porcentGreenColor, porcentYellColor, porcentRedColor);
    }

    @Override
    public CalculoDiasSemaforo save(CalculoDiasSemaforo calculoDiasSemaforo) {
        return calculaSemaforoDao.saveOrUpdate(calculoDiasSemaforo);
    }

    @Override
    public CalculoDiasSemaforo getCalculoDias(BigDecimal calculoId) {
        return calculaSemaforoDao.getCalculoDiasConfig(calculoId);
    }

    @Override
    public CalculoDiasSemaforo getCalculoDiasSemaforo(BigDecimal catSemaforoId) {
        return calculaSemaforoDao.getCalculoDiasSemaforo(catSemaforoId);
    }

    @Override
    public boolean existeSemaforoPrevio(Integer codigoTramite) {
        return calculaSemaforoDao.isSemaforoPrevio(codigoTramite);
    }

    @Override
    public CalculoSolicitudSemaforo saveSolicitudSemaforo(CalculoSolicitudSemaforo calculoSolicitudSemaforo) {
        return calculoSolicitudSemaforoDao.saveOrUpdate(calculoSolicitudSemaforo);
    }
    
    @Override
    public CalculoDiasSemaforo findAllSemaforosBySolicitud(TipoSolicitud tipoSolicitud) {
    	List<CalculoDiasSemaforo> calculoSemaforoList = calculaSemaforoDao.findAllSemaforosBySolicitud(tipoSolicitud);
    	if (calculoSemaforoList != null && calculoSemaforoList.size() == 1)
    		return calculoSemaforoList.get(0);
    	else
    		return null;
    }

    @Override
    public CalculoSolicitudSemaforo createCalculoSemaforo(TipoSolicitud tipoSolicitud) {
        //semaforo default por tramite verde
        ConfiguraSemaforo configuraSemaforo = semaforoDao.findByTipoSolicitud(tipoSolicitud);
        CalculoDiasSemaforo calculoDiasSemaforo = calculaSemaforoDao.getCalculoDiasSemaforoByConfSemaforo(configuraSemaforo);
        CalculoSolicitudSemaforo calculoSol = new CalculoSolicitudSemaforo();
        calculoSol.setBandColor(SemaforoConstant.VERDE);
        calculoSol.setCalculoDiasSemaforo(calculoDiasSemaforo);
        return calculoSolicitudSemaforoDao.saveOrUpdate(calculoSol);
    }

}
