package mx.ift.sns.dao.semaforo.implementation;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

import javax.persistence.NoResultException;
import javax.persistence.TypedQuery;

import mx.ift.sns.modelo.semaforo.ConfiguraSemaforo;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import mx.ift.sns.dao.BaseDAO;
import mx.ift.sns.dao.semaforo.ICalculoSemaforoDao;
import mx.ift.sns.modelo.calendario.CatalogoCalendar;
import mx.ift.sns.modelo.semaforo.CalculoDiasSemaforo;
import mx.ift.sns.modelo.semaforo.CalculoSolicitudSemaforo;
import mx.ift.sns.modelo.solicitud.Solicitud;
import mx.ift.sns.modelo.solicitud.TipoSolicitud;

public class CalculoSemaforoDaoImpl extends BaseDAO<CalculoDiasSemaforo> implements ICalculoSemaforoDao {

    /** Logger. */
    private static final Logger log = LoggerFactory.getLogger(CalculoSemaforoDaoImpl.class);

    @Override
    public List<CalculoDiasSemaforo> findAllSemaforosBySolicitud(TipoSolicitud solicitud) {
        String query = "SELECT cal FROM CalculoDiasSemaforo cal WHERE cal.configuraSemaforo.tipoSolicitud.cdg = :solicitud";
        TypedQuery<CalculoDiasSemaforo> tQuery = getEntityManager().createQuery(query, CalculoDiasSemaforo.class);
        tQuery.setParameter("solicitud", solicitud.getCdg());

        List<CalculoDiasSemaforo> semaforos = tQuery.getResultList();

        if (log.isDebugEnabled()) {
            log.debug("Semaforos encontrados en la busqueda: " + semaforos.size());
        }
        return semaforos;
    }

    @Override
    public void procesaConfiguracionInicio(
            CalculoDiasSemaforo caluloDias, Integer totalDiasConfig, Integer porcent) {
        CalculoDiasSemaforo calculoEdit = new CalculoDiasSemaforo();
        calculoEdit = getEntityManager().find(
                CalculoDiasSemaforo.class, caluloDias.getCalculoId());

        // Porcentaje para configuracion de colores por default.
        Integer porcentajeColorVerde = 35;
        Integer porcentajeColorAmarillo = 36;
        Integer porcentajeColorRojo = 71;

        calculoEdit.setTotalDiasConfigurados(totalDiasConfig);
        calculoEdit.setPorcentajeAlta(porcent);
        calculoEdit.setPorcentajeColorVerde(porcentajeColorVerde);
        calculoEdit.setPorcentajeColorAmarillo(porcentajeColorAmarillo);
        calculoEdit.setPorcentajeColorRojo(porcentajeColorRojo);
        getEntityManager().merge(calculoEdit);
    }

    @Override
    public void procesaConfiguracionEdicionCalculoDias(CalculoDiasSemaforo calculoDiasSemaforo,
            Integer totalDiasConfig) {

        CalculoDiasSemaforo calculoEdit = new CalculoDiasSemaforo();
        calculoEdit = getEntityManager().find(
                CalculoDiasSemaforo.class, calculoDiasSemaforo.getCalculoId());

        calculoEdit.setTotalDiasConfigurados(totalDiasConfig);
        getEntityManager().merge(calculoEdit);
    }

    @Override
    public void procesaConfiguracionEdicionPorcentaje(CalculoDiasSemaforo calculoDiasSemaforo,
            Integer porcentGreen, Integer porcentYell, Integer porcentRed) {

        CalculoDiasSemaforo calculoEdit = new CalculoDiasSemaforo();
        calculoEdit = getEntityManager().find(
                CalculoDiasSemaforo.class, calculoDiasSemaforo.getCalculoId());

        calculoEdit.setPorcentajeColorVerde(porcentGreen);
        calculoEdit.setPorcentajeColorAmarillo(porcentYell);
        calculoEdit.setPorcentajeColorRojo(porcentRed);

        getEntityManager().merge(calculoEdit);
    }

    @Override
    public void procesaConfiguracionEdicionSolicitudSemaforo(BigDecimal calculoDiasId) {

        final String statement = "UPDATE CalculoSolicitudSemaforo cal "
                + "SET cal.fechaConfiguradaTemp = NULL, cal.fechaFinalConfigurada = NULL, cal.diasConfiguradosTemp = NULL, "
                + "cal.porcentajeTemp = NULL, cal.bandColor = 'N' "
                + "WHERE cal.calculoDiasSemaforo.calculoId = :calculoId";

        // log.info("Calculo Dias ID: " + calculoDiasId);

        try {
            TypedQuery<CalculoSolicitudSemaforo> query = getEntityManager().createQuery(statement,
                    CalculoSolicitudSemaforo.class);

            query.setParameter("calculoId", calculoDiasId);
            // int updated = query.executeUpdate();
            query.executeUpdate();

        } catch (Exception e) {
            log.error("ERROR: " + e.getMessage());
            if (log.isDebugEnabled()) {
                log.debug("No se pudo actualizar el calculo solicitud.");
            }

        }

    }

    @Override
    public List<CalculoSolicitudSemaforo> listaConfiguracionActivaEdicion(CalculoDiasSemaforo calculoDiasSemaforo) {
        String query = "SELECT cal FROM CalculoSolicitudSemaforo cal "
                + "WHERE cal.solicitud IS NOT NULL "
                + "AND cal.calculoDiasSemaforo IS NOT NULL "
                + "AND cal.bandColor IN ('V', 'A', 'R') "
                + "AND cal.calculoDiasSemaforo.calculoId = :calculoDiasId "
                + "ORDER BY cal.calculoSolicitudId ASC";

        TypedQuery<CalculoSolicitudSemaforo> tQuery = getEntityManager().createQuery(query,
                CalculoSolicitudSemaforo.class);
        tQuery.setParameter("calculoDiasId", calculoDiasSemaforo.getCalculoId());

        List<CalculoSolicitudSemaforo> solicitudsemaforosConfig = tQuery.getResultList();

        if (log.isDebugEnabled()) {
            log.debug("Semaforos encontrados para procesar: " + solicitudsemaforosConfig.size());
        }

        return solicitudsemaforosConfig;
    }

    // no impl
    @Override
    public void procesaConfiguracionEdicion(
            CalculoDiasSemaforo caluloDiasSemaforo, Date fechaTemp, Date fechaConfig, Integer diasConfig,
            Integer porcentajeTemp, String color) {
    }

    @Override
    public CalculoDiasSemaforo getCalculoDiasConfig(BigDecimal calculoId) {
        CalculoDiasSemaforo calculoFind = getEntityManager().find(CalculoDiasSemaforo.class, calculoId);

        if (log.isDebugEnabled()) {
            // log.debug("Calculo dias. Id: {}", calculoId);
        }
        return calculoFind;
    }

    @Override
    public CalculoDiasSemaforo getCalculoDiasSemaforo(BigDecimal catalogoSemaforoId) {
        String query = "SELECT cal FROM CalculoDiasSemaforo cal "
                + "WHERE cal.configuraSemaforo.semaforoId = :catId";
        TypedQuery<CalculoDiasSemaforo> tQuery = getEntityManager().createQuery(query, CalculoDiasSemaforo.class);
        tQuery.setParameter("catId", catalogoSemaforoId);

        CalculoDiasSemaforo semaforo = null;
        try {
            semaforo = tQuery.getSingleResult();
            return semaforo;
        } catch (NoResultException ex) {
            return null;
        }
    }

    @Override
    public List<CalculoDiasSemaforo> listaConfigDias(String semaforoHabilitado) {
        String query = "SELECT cal FROM CalculoDiasSemaforo cal "
                + "INNER JOIN cal.configuraSemaforo sem "
                + "WHERE sem.habilitado = :isHabilitado";
        TypedQuery<CalculoDiasSemaforo> tQuery = getEntityManager().createQuery(query, CalculoDiasSemaforo.class);
        tQuery.setParameter("isHabilitado", semaforoHabilitado);

        List<CalculoDiasSemaforo> semaforosConfig = tQuery.getResultList();

        if (log.isDebugEnabled()) {
            log.debug("Semaforos encontrados para procesar: " + semaforosConfig.size());
        }

        return semaforosConfig;
    }

    // NO IMPLEMTADO
    @Override
    public List<CalculoDiasSemaforo> listaConfigPorcTemp() {
        String query = "SELECT cal FROM CalculoDiasSemaforo cal "
                + "INNER JOIN cal.configuraSemaforo sem "
                + "WHERE cal.diasConfiguradosTemporal IS NOT NULL";
        TypedQuery<CalculoDiasSemaforo> tQuery = getEntityManager().createQuery(query, CalculoDiasSemaforo.class);

        List<CalculoDiasSemaforo> semaforosConfig = tQuery.getResultList();

        if (log.isDebugEnabled()) {
            log.debug("Semaforos encontrados para procesar: " + semaforosConfig.size());
        }

        return semaforosConfig;
    }

    @Override
    public List<CalculoSolicitudSemaforo> listaConfigColor(BigDecimal calculoId) {
        String query = "SELECT cal FROM CalculoSolicitudSemaforo cal "
                + "INNER JOIN cal.calculoDiasSemaforo cd "
                + "WHERE cal.porcentajeTemp IS NOT NULL "
                // + "AND cal.bandColor = 'N' "
                + "AND cd.configuraSemaforo.habilitado = 'Y' "
                + "AND cal.calculoDiasSemaforo.calculoId = :calculoDiasId "
                + "ORDER BY cal.calculoSolicitudId ASC";

        TypedQuery<CalculoSolicitudSemaforo> tQuery = getEntityManager().createQuery(query,
                CalculoSolicitudSemaforo.class);
        tQuery.setParameter("calculoDiasId", calculoId);

        List<CalculoSolicitudSemaforo> solicitudsemaforosConfig = tQuery.getResultList();

        if (log.isDebugEnabled()) {
            log.debug("Semaforos encontrados para procesar: " + solicitudsemaforosConfig.size());
        }

        return solicitudsemaforosConfig;
    }

    @Override
    public void actualizaConfigDiasTemp(CalculoSolicitudSemaforo caluloSolictudSem, Integer calculoDiasTemp) {
        CalculoSolicitudSemaforo calculoEdit = new CalculoSolicitudSemaforo();
        calculoEdit = getEntityManager().find(
                CalculoSolicitudSemaforo.class, caluloSolictudSem.getCalculoSolicitudId());

        calculoEdit.setDiasConfiguradosTemp(calculoDiasTemp);
        getEntityManager().merge(calculoEdit);
        getEntityManager().flush(); // Added
        getEntityManager().refresh(calculoEdit); // Added

    }

    @Override
    public void actualizaConfigPorcTemp(CalculoSolicitudSemaforo calculoSolicitudSemaforo,
            Integer calculoPorcentajeTemp) {

        CalculoSolicitudSemaforo calculoEdit = new CalculoSolicitudSemaforo();
        calculoEdit = getEntityManager().find(
                CalculoSolicitudSemaforo.class, calculoSolicitudSemaforo.getCalculoSolicitudId());

        calculoEdit.setPorcentajeTemp(calculoPorcentajeTemp);
        getEntityManager().merge(calculoEdit);
        getEntityManager().flush(); // Added
        getEntityManager().refresh(calculoEdit); // Added

    }

    // @Override
    // public boolean isSemaforoPrevio(Integer codigoTramite) {
    // String squery = "SELECT COUNT(sol) FROM Solicitud sol "
    // + "INNER JOIN sol.calculoSolicitudSemaforo ss "
    // + "WHERE sol.tipoSolicitud.cdg=ss.calculoDiasSemaforo.configuraSemaforo.tipoSolicitud.cdg "
    // + "AND sol.tipoSolicitud.cdg = :codigo";
    //
    // TypedQuery<Long> query = getEntityManager().createQuery(squery, Long.class);
    // query.setParameter("codigo", codigoTramite);
    //
    // Long resultado = query.getSingleResult();
    //
    // return (resultado != null && resultado > 0);
    // }

    @Override
    public boolean isSemaforoPrevio(Integer codigoTramite) {
        // String squery = "SELECT COUNT(sol) FROM Solicitud sol "
        // + "INNER JOIN sol.calculoSolicitudSemaforo ss "
        // + "WHERE sol.tipoSolicitud.cdg=ss.calculoDiasSemaforo.configuraSemaforo.tipoSolicitud.cdg "
        // + "AND sol.tipoSolicitud.cdg = :codigo";
        String squery = "SELECT COUNT(cat) FROM ConfiguraSemaforo cat "
                + "INNER JOIN cat.tipoSolicitud ts "
                + "WHERE ts.cdg = :codigo";

        TypedQuery<Long> query = getEntityManager().createQuery(squery, Long.class);
        query.setParameter("codigo", codigoTramite);

        Long resultado = query.getSingleResult();

        return (resultado != null && resultado > 0);
    }

    @Override
    public void actualizaConfigColorTemp(CalculoSolicitudSemaforo caluloSolicitudSemaforo, String colorTemp) {
        CalculoSolicitudSemaforo calculoEdit = new CalculoSolicitudSemaforo();
        calculoEdit = getEntityManager().find(
                CalculoSolicitudSemaforo.class, caluloSolicitudSemaforo.getCalculoSolicitudId());

        calculoEdit.setBandColor(colorTemp);
        getEntityManager().merge(calculoEdit);
        getEntityManager().flush(); // Added
        getEntityManager().refresh(calculoEdit); // Added

    }

    @Override
    public List<Solicitud> findAllSolicitudesSemaforoByStatusAndTramiteType(String tipoTramite, String statusSolicitud) {
        String query = "SELECT sol FROM Solicitud sol "
                + "WHERE sol.tipoSolicitud.codigoTramite = :tipoTramite "
                + "AND sol.estadoSolicitud.codigo = :codigo "
                + "ORDER BY sol.fechaSolicitud DESC";
        TypedQuery<Solicitud> tQuery = getEntityManager().createQuery(query, Solicitud.class);
        tQuery.setParameter("tipoTramite", tipoTramite);
        tQuery.setParameter("codigo", statusSolicitud);

        List<Solicitud> solicitudes = tQuery.getResultList();

        if (log.isDebugEnabled()) {
            log.debug("Solicitudes encontradas para configurar: " + solicitudes.size());
        }

        return solicitudes;
    }

    @Override
    public void updateCalculoSolicitudToSolicitud(Solicitud solicitud,
            CalculoSolicitudSemaforo calculoSolicitudSemaforo) {

        // Solicitud solicitudUpdt = new Solicitud();
        Solicitud solicitudUpdt = getEntityManager().find(
                Solicitud.class, solicitud.getId());
        // log.debug("ID Calculo: " + calculoDiasSemaforo.getCalculoId());
        solicitudUpdt.setCalculoSolicitudSemaforo(calculoSolicitudSemaforo);
        getEntityManager().merge(solicitudUpdt);
        getEntityManager().flush(); // added
        getEntityManager().refresh(solicitudUpdt); // added
    }

    @Override
    public boolean haySemaforosConfigurados() {
        String squery = "SELECT COUNT(cal) FROM CalculoDiasSemaforo cal INNER JOIN cal.configuraSemaforo conf "
                + "WHERE conf.habilitado = 'Y'";
        TypedQuery<Long> query = getEntityManager().createQuery(squery, Long.class);
        Long result = query.getSingleResult();

        return (result != null & result > 0);
    }

    // semaforo disponibles con.
    @Override
    public CalculoDiasSemaforo getSemaforoToSolicitudDisponible(BigDecimal calculoDiasId) {
        String query = "SELECT cal FROM CalculoDiasSemaforo cal "
                + "WHERE cal.configuraSemaforo.habilitado = 'Y' "
                + "AND cal.calculoId = :identifier";
        TypedQuery<CalculoDiasSemaforo> tQuery = getEntityManager().createQuery(query, CalculoDiasSemaforo.class);
        tQuery.setParameter("identifier", calculoDiasId);

        CalculoDiasSemaforo semaforo = null;
        try {
            semaforo = tQuery.getSingleResult();
            return semaforo;
        } catch (NoResultException ex) {
            // log.error("Error al obtener el semaforo", ex.getMessage());
            return null;
        }
    }

    // Lista con estatus validos y calculo null
    // @Override
    // public List<Solicitud> getSolicitudesSemaforoPendientes() {
    // String query = "SELECT sol FROM Solicitud sol "
    // + "WHERE sol.estadoSolicitud.codigo IN ('E', 'I', 'P', 'S', 'R') "
    // + "AND sol.calculoSolicitudSemaforo IS NULL "
    // + "ORDER BY sol.fechaSolicitud DESC";
    // TypedQuery<Solicitud> tQuery = getEntityManager().createQuery(query, Solicitud.class);
    //
    // List<Solicitud> solicitudesPendientes = tQuery.getResultList();
    //
    // if (log.isDebugEnabled()) {
    // log.debug("Solicitudes pendientes a tratar: " + solicitudesPendientes.size());
    // }
    //
    // return solicitudesPendientes;
    // }

    @Override
    public List<Solicitud> getSolicitudesSemaforoByTipoSolicitud(Integer codigoSolicitud) {
        String query = "SELECT sol FROM Solicitud sol "
                + "WHERE sol.estadoSolicitud.codigo IN ('E', 'I', 'P', 'S', 'R') "
                + "AND sol.calculoSolicitudSemaforo IS NULL "
                // + "AND sol.id IS NOT NULL "
                + "AND sol.fechaSolicitud IS NOT NULL "
                + "AND sol.tipoSolicitud.cdg = :codigo "
                + "ORDER BY sol.fechaSolicitud DESC";

        TypedQuery<Solicitud> tQuery = getEntityManager().createQuery(query, Solicitud.class);
        tQuery.setParameter("codigo", codigoSolicitud);

        List<Solicitud> solicitudesPendientes = tQuery.getResultList();

        if (log.isDebugEnabled()) {
            log.debug("Solicitudes pendientes a tratar: " + solicitudesPendientes.size());
        }

        return solicitudesPendientes;
    }

    @Override
    public List<Solicitud> getSolicitudesSemaforoToConfig() {
        String query = "SELECT sol FROM CalculoSolicitudSemaforo cal "
                + "INNER JOIN cal.solicitud sol "
                + "INNER JOIN cal.calculoDiasSemaforo cd "
                + "WHERE sol.tipoSolicitud=cd.configuraSemaforo.tipoSolicitud "
                + "AND cd.configuraSemaforo.habilitado = 'Y' "
                + "AND sol.calculoSolicitudSemaforo IS NOT NULL "
                + "AND cal.fechaConfiguradaTemp IS NULL "
                + "AND sol.id IS NOT NULL "
                + "AND sol.fechaSolicitud IS NOT NULL "
                + "AND cal.bandColor = 'N' "
                + "ORDER BY sol.fechaSolicitud DESC";
        TypedQuery<Solicitud> tQuery = getEntityManager().createQuery(query, Solicitud.class);

        List<Solicitud> solicitudesPendientes = tQuery.getResultList();

        if (log.isDebugEnabled()) {
            log.debug("Solicitudes con semaforo: " + solicitudesPendientes.size());
        }

        return solicitudesPendientes;
    }

    @Override
    public List<Solicitud> getSolicitudesSemaforoToConfigFechaFinal() {
        String query = "SELECT sol FROM CalculoSolicitudSemaforo cal "
                + "INNER JOIN cal.solicitud sol "
                + "INNER JOIN cal.calculoDiasSemaforo cd "
                + "WHERE sol.tipoSolicitud=cd.configuraSemaforo.tipoSolicitud "
                + "AND cd.configuraSemaforo.habilitado = 'Y' "
                + "AND cal.fechaConfiguradaTemp IS NOT NULL "
                + "AND sol.calculoSolicitudSemaforo IS NOT NULL "
                + "ORDER BY sol.fechaSolicitud DESC";
        TypedQuery<Solicitud> tQuery = getEntityManager().createQuery(query, Solicitud.class);

        List<Solicitud> solicitudesPendientes = tQuery.getResultList();

        if (log.isDebugEnabled()) {
            log.debug("Solicitudes con semaforo: " + solicitudesPendientes.size());
        }

        return solicitudesPendientes;
    }

    @Override
    public List<Solicitud> getSolicitudesSemaforoToConfigDiasResultantes() {
        String query = "SELECT sol FROM CalculoSolicitudSemaforo cal "
                + "INNER JOIN cal.solicitud sol "
                + "INNER JOIN cal.calculoDiasSemaforo cd "
                + "WHERE sol.tipoSolicitud=cd.configuraSemaforo.tipoSolicitud "
                + "AND cd.configuraSemaforo.habilitado = 'Y' "
                + "AND cal.fechaFinalConfigurada IS NOT NULL "
                + "AND cal.fechaConfiguradaTemp < cal.fechaFinalConfigurada "
                + "ORDER BY sol.fechaSolicitud DESC";
        TypedQuery<Solicitud> tQuery = getEntityManager().createQuery(query, Solicitud.class);

        List<Solicitud> solicitudesPendientes = tQuery.getResultList();

        if (log.isDebugEnabled()) {
            log.debug("Solicitudes con dias restantes: " + solicitudesPendientes.size());
        }

        return solicitudesPendientes;
    }

    @Override
    public List<CatalogoCalendar> getListCatalogoDiasInhabiles() {
        String query = "SELECT cal FROM CatalogoCalendar cal "
                + "ORDER BY cal.diaInhabil ASC";
        TypedQuery<CatalogoCalendar> tQuery = getEntityManager().createQuery(query, CatalogoCalendar.class);

        List<CatalogoCalendar> listaCalendario = tQuery.getResultList();

        return listaCalendario;
    }

    @Override
    public void addFechaConfiguracionCalculada(CalculoSolicitudSemaforo calculoSolicitudSemaforo,
            Date fechaConfiguradaTemp) {
        CalculoSolicitudSemaforo calculoEdit = getEntityManager().find(
                CalculoSolicitudSemaforo.class, calculoSolicitudSemaforo.getCalculoSolicitudId());

        calculoEdit.setFechaConfiguradaTemp(fechaConfiguradaTemp);
        getEntityManager().merge(calculoEdit);
        getEntityManager().flush(); // added
        getEntityManager().refresh(calculoEdit); // added
    }

    @Override
    public CalculoSolicitudSemaforo addCalculoSolicitudSemaforo(CalculoSolicitudSemaforo calculoSolicitudSemaforo) {

        if (calculoSolicitudSemaforo != null) {
            getEntityManager().persist(calculoSolicitudSemaforo);
        }

        return calculoSolicitudSemaforo;
    }

    @Override
    public CalculoSolicitudSemaforo getCalculoSolicitudSemaforo(BigDecimal calculoSolicitudId) {
        CalculoSolicitudSemaforo calculoFind = getEntityManager().find(CalculoSolicitudSemaforo.class,
                calculoSolicitudId);
        if (log.isDebugEnabled()) {
            log.debug("Calculo Solicitud. Id: {}", calculoSolicitudId);
        }
        return calculoFind;
    }

    @Override
    public boolean existeCalculoPrevio(BigDecimal idSol) {
        String squery = "SELECT COUNT(cal) FROM CalculoSolicitudSemaforo cal "
                + "WHERE cal.solicitud.id = :solicitudId";
        TypedQuery<Long> query = getEntityManager().createQuery(squery, Long.class);
        query.setParameter("solicitudId", idSol);

        Long result = query.getSingleResult();
        return (result != null && result > 0);
    }

    @Override
    public List<CalculoSolicitudSemaforo> getCalculoSolicitudesSemaforos(BigDecimal calculoId) {
        String query = "SELECT cal FROM CalculoSolicitudSemaforo cal "
                + "INNER JOIN cal.calculoDiasSemaforo cd "
                + "WHERE cal.fechaFinalConfigurada IS NOT NULL "
                + "AND cd.configuraSemaforo.habilitado = 'Y' "
                // + "AND cal.diasConfiguradosTemp IS NULL "
                + "AND cal.calculoDiasSemaforo.calculoId = :calculoDiasId "
                + "ORDER BY cal.calculoSolicitudId ASC";

        TypedQuery<CalculoSolicitudSemaforo> tQuery = getEntityManager().createQuery(query,
                CalculoSolicitudSemaforo.class);
        tQuery.setParameter("calculoDiasId", calculoId);

        List<CalculoSolicitudSemaforo> calculosToConfig = tQuery.getResultList();

        if (log.isDebugEnabled()) {
            log.debug("Calculos Solicitudes Semaforos: " + calculosToConfig.size());
        }

        return calculosToConfig;
    }

    @Override
    public List<CalculoSolicitudSemaforo> getCalculoPorcentSolicitudesSemaforos(BigDecimal calculoId) {
        String query = "SELECT cal FROM CalculoSolicitudSemaforo cal "
                + "INNER JOIN cal.calculoDiasSemaforo cd "
                + "WHERE cal.calculoDiasSemaforo.calculoId = :calculoDiasId "
                + "AND cd.configuraSemaforo.habilitado = 'Y' "
                + "AND cal.diasConfiguradosTemp IS NOT NULL "
                // + "AND cal.porcentajeTemp IS NULL "
                + "ORDER BY cal.calculoSolicitudId ASC";

        TypedQuery<CalculoSolicitudSemaforo> tQuery = getEntityManager().createQuery(query,
                CalculoSolicitudSemaforo.class);
        tQuery.setParameter("calculoDiasId", calculoId);

        List<CalculoSolicitudSemaforo> calculosToConfig = tQuery.getResultList();

        if (log.isDebugEnabled()) {
            log.debug("Calculos Solicitudes Semaforos: " + calculosToConfig.size());
        }

        return calculosToConfig;
    }

    @Override
    public CalculoSolicitudSemaforo addFechaConfiguracionFinal(CalculoSolicitudSemaforo calculoSolicitudSemaforo,
            Date fechaConfiguracionFinal) {
        CalculoSolicitudSemaforo calculoEdit = new CalculoSolicitudSemaforo();
        calculoEdit = getEntityManager().find(
                CalculoSolicitudSemaforo.class, calculoSolicitudSemaforo.getCalculoSolicitudId());
        log.debug("ID Calculo Encontrado: " + calculoSolicitudSemaforo.getCalculoSolicitudId());

        calculoEdit.setFechaFinalConfigurada(fechaConfiguracionFinal);
        getEntityManager().merge(calculoEdit);
        getEntityManager().flush(); // added
        getEntityManager().refresh(calculoEdit); // added

        return calculoEdit;
    }

    @Override
    public CalculoDiasSemaforo getCalculoDiasSemaforoByConfSemaforo(ConfiguraSemaforo configuraSemaforo) {
        String query = "SELECT cal FROM CalculoDiasSemaforo cal WHERE cal.configuraSemaforo = :configuraSemaforo";
        TypedQuery<CalculoDiasSemaforo> tQuery = getEntityManager().createQuery(query, CalculoDiasSemaforo.class);
        tQuery.setParameter("configuraSemaforo", configuraSemaforo);

        CalculoDiasSemaforo semaforo = null;
        try {
            semaforo = tQuery.getSingleResult();
            return semaforo;
        } catch (NoResultException ex) {
            log.error(ex.getMessage());
            return null;
        }
    }
}
