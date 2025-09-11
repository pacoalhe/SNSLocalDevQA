package mx.ift.sns.negocio.nng;

import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.util.*;

import javax.ejb.EJB;
import javax.ejb.Remote;
import javax.ejb.Stateless;
import javax.ejb.TransactionAttribute;
import javax.ejb.TransactionAttributeType;
import javax.inject.Inject;

import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import mx.ift.sns.dao.nng.ICambioConcesionarioRedBloSolicitadoDAO;
import mx.ift.sns.dao.nng.ICambioConcesionarioRedEspSolicitadoDAO;
import mx.ift.sns.dao.nng.IIntegracionCIRRedistribuidaRedEspDAO;
import mx.ift.sns.dao.nng.IIntegracionSolicitadaNngDao;
import mx.ift.sns.dao.nng.INumeracionAsignadaNngBloqueDao;
import mx.ift.sns.dao.nng.INumeracionAsignadaNngDao;
import mx.ift.sns.dao.nng.INumeracionSolicitadaNngBloqueDao;
import mx.ift.sns.dao.nng.INumeracionSolicitadaNngDao;
import mx.ift.sns.dao.nng.ISolicitudAsignacionBloqueNngDao;
import mx.ift.sns.dao.nng.ISolicitudAsignacionNngDao;
import mx.ift.sns.dao.nng.ISolicitudCesionEspecificosNngDao;
import mx.ift.sns.dao.nng.ISolicitudCesionNngDao;
import mx.ift.sns.dao.nng.ISolicitudClaveServicioNngDao;
import mx.ift.sns.dao.nng.ISolicitudLiberacionCancelacionNngDao;
import mx.ift.sns.dao.nng.ISolicitudLiberacionNngDao;
import mx.ift.sns.dao.nng.ISolicitudLineasActivasNngDao;
import mx.ift.sns.dao.nng.ISolicitudProvistaNngDao;
import mx.ift.sns.dao.nng.ISolicitudRedistribucionNngDao;
import mx.ift.sns.dao.nng.ISolicitudReportesUtilNngDao;
import mx.ift.sns.dao.nng.ISolicitudRuEspecificosNngDao;
import mx.ift.sns.dao.nng.ISolicitudRuProvistaNngDao;
import mx.ift.sns.dao.nng.ITipoAsignacionDao;
import mx.ift.sns.dao.solicitud.IEstadoSolicitudDao;
import mx.ift.sns.dao.solicitud.ISolicitudDao;
import mx.ift.sns.dao.solicitud.ISolicitudIntegracionCIRDao;
import mx.ift.sns.dao.solicitud.ITipoSolicitudDao;
import mx.ift.sns.modelo.central.Estatus;
import mx.ift.sns.modelo.filtros.FiltroBusquedaHistoricoRangos;
import mx.ift.sns.modelo.filtros.FiltroBusquedaSolicitudes;
import mx.ift.sns.modelo.filtros.FiltroBusquedaSolicitudesClavesServicio;
import mx.ift.sns.modelo.filtros.FiltroReportesUtilizacion;
import mx.ift.sns.modelo.nng.CesionSolicitadaEspecificosNng;
import mx.ift.sns.modelo.nng.CesionSolicitadaNng;
import mx.ift.sns.modelo.nng.EstatusIntegracionNngCIR;
import mx.ift.sns.modelo.nng.HistoricoRangoSerieNng;
import mx.ift.sns.modelo.nng.IntegracionCIRRedistribuidosRedEspNg;
import mx.ift.sns.modelo.nng.IntegracionCIRSolicitadosNng;
import mx.ift.sns.modelo.nng.IntegracionCIRSolicitadosRedBloNng;
import mx.ift.sns.modelo.nng.IntegracionCIRSolicitadosRedEspNng;
import mx.ift.sns.modelo.nng.LiberacionSolicitadaCancelacionNng;
import mx.ift.sns.modelo.nng.LiberacionSolicitadaNng;
import mx.ift.sns.modelo.nng.NumeracionAsignadaNng;
import mx.ift.sns.modelo.nng.NumeracionAsignadaNngBloque;
import mx.ift.sns.modelo.nng.NumeracionSolicitadaNng;
import mx.ift.sns.modelo.nng.RangoSerieNng;
import mx.ift.sns.modelo.nng.RedistribucionSolicitadaNng;
import mx.ift.sns.modelo.nng.SolicitudAsignacionBloqueNng;
import mx.ift.sns.modelo.nng.SolicitudAsignacionNng;
import mx.ift.sns.modelo.nng.SolicitudCesionEspecificosNng;
import mx.ift.sns.modelo.nng.SolicitudCesionNng;
import mx.ift.sns.modelo.nng.SolicitudClaveServicioNng;
import mx.ift.sns.modelo.nng.SolicitudIntegracionCIRRedBloNng;
import mx.ift.sns.modelo.nng.SolicitudIntegracionCIRRedEspNng;
import mx.ift.sns.modelo.nng.SolicitudLiberacionCancelacionNng;
import mx.ift.sns.modelo.nng.SolicitudLiberacionNng;
import mx.ift.sns.modelo.nng.SolicitudLineasActivasNng;
import mx.ift.sns.modelo.nng.SolicitudProvistaNng;
import mx.ift.sns.modelo.nng.SolicitudRedistribucionNng;
import mx.ift.sns.modelo.nng.SolicitudReportesUtilNng;
import mx.ift.sns.modelo.nng.SolicitudRuEspecificosNng;
import mx.ift.sns.modelo.nng.SolicitudRuProvistaNng;
import mx.ift.sns.modelo.nng.TipoAsignacion;
import mx.ift.sns.modelo.pst.Proveedor;
import mx.ift.sns.modelo.series.EstadoRango;
import mx.ift.sns.modelo.solicitud.EstadoCesionSolicitada;
import mx.ift.sns.modelo.solicitud.EstadoLiberacionSolicitada;
import mx.ift.sns.modelo.solicitud.EstadoRedistribucionSolicitada;
import mx.ift.sns.modelo.solicitud.EstadoSolicitud;
import mx.ift.sns.modelo.solicitud.Solicitud;
import mx.ift.sns.modelo.solicitud.SolicitudIntegracionCIR;
import mx.ift.sns.modelo.solicitud.TipoSolicitud;
import mx.ift.sns.modelo.usu.Usuario;
import mx.ift.sns.negocio.IBitacoraService;
import mx.ift.sns.negocio.PeticionCancelacion;
import mx.ift.sns.negocio.psts.IProveedoresService;
import mx.ift.sns.negocio.usu.IUsuariosService;
import mx.ift.sns.utils.date.FechasUtils;

/**
 * Implementacion de los matodos del Servicio de Solicitudes de Numeracion No Geografica.
 */
@Stateless(name = "SolicitudesNngService", mappedName = "SolicitudesNngService")
@Remote(ISolicitudesNngService.class)
public class SolicitudesNngService implements ISolicitudesNngService {

    /** Logger de la clase . */
    private static final Logger LOGGER = LoggerFactory.getLogger(SolicitudesNngService.class);

    /** Servicio de Series NNG. */
    @EJB
    private ISeriesNngService seriesNngService;

    /** Servicio de Proveedores NNG. */
    @EJB
    private IProveedoresService proveedoresService;

    /** Servicio de Bitacora. */
    @EJB
    private IBitacoraService bitacoraService;

    /** DAO de Solicitudes de Cesion NNG. */
    @Inject
    private ISolicitudCesionNngDao solicitudCesionNngDao;

    /** DAO de Solicitudes de Cesion Especificos NNG. */
    @Inject
    private ISolicitudCesionEspecificosNngDao solicitudCesionEspecificosNngDao;

    /** DAO de Solicitudes de Asignacion NNG. */
    @Inject
    private ISolicitudAsignacionNngDao solicitudAsignacionNngDao;
    
    /** DAO de Solicitudes de Asignacion NNG por bloque. */
    @Inject
    private ISolicitudAsignacionBloqueNngDao solicitudAsignacionBloqueNngDao;

    /** DAO de Solicitudes de Clave Servicio NNG. */
    @Inject
    private ISolicitudClaveServicioNngDao solicitudClaveServicioNngDao;

    /** DAO de Solicitudes de Asignacion NNG. */
    @Inject
    private ISolicitudLineasActivasNngDao solicitudLinActNngDao;

    /** DAO de Numeracion Solicitada NNG. */
    @Inject
    private INumeracionSolicitadaNngDao numeracionSolicitadaNngDao;
    
    /** DAO de Numeracion Solicitada NNG. */
    @Inject
    private INumeracionSolicitadaNngBloqueDao numeracionSolicitadaNngBloqueDao;

    /** DAO de Numeracion Asignada NNG. */
    @Inject
    private INumeracionAsignadaNngDao numeracionAsignadaNngDao;
    
    /** DAO de Numeracion Asignada NNG Bloque. */
    @Inject
    private INumeracionAsignadaNngBloqueDao numeracionAsignadaNngBloqueDao;

    /** DAO de EstadoSolicitud. */
    @Inject
    private IEstadoSolicitudDao estadoSolicitudDao;

    /** DAO de TipoAsignacion. */
    @Inject
    private ITipoAsignacionDao tipoAsignacionDao;

    /** DAO de Solicitudes de Liberacion NNG. */
    @Inject
    private ISolicitudLiberacionNngDao solicitudLiberacionNngDao;

    /** DAO de Solicitudes de Liberacion Cancelacion NNG. */
    @Inject
    private ISolicitudLiberacionCancelacionNngDao solicitudLiberacionCancelacionNngDao;

    /** DAO de Solicitudes de Redistribucion NNG. */
    @Inject
    private ISolicitudRedistribucionNngDao solicitudRedistNngDao;
    
    /** DAO de Solicitudes de Reportes de utilidad NNG. */
    @Inject
    private ISolicitudReportesUtilNngDao solicitudReportesUtilNngDao;
    
    /** DAO de Solicitudes de Reportes de utilidad NNG. */
    @Inject
    private ISolicitudRuProvistaNngDao solicitudReportesRuProvistaNngDao;
    
    /** DAO de Solicitudes de Reporte de Utilizacion de NNG Especificos */
    @Inject
    private ISolicitudRuEspecificosNngDao solicitudReportesRuEspecificosNngDao;
    
    /** DAO de Solicitudes de Reporte de Utilizacion NNG Provista. */
    @Inject
    private ISolicitudProvistaNngDao solicitudReportesProvistaNngDao;

    /** DAO de Solicitud NNG. */
    @Inject
    private ISolicitudDao solicitudDao;

    /** DAO de Tipo Solicitud NNG. */
    @Inject
    private ITipoSolicitudDao tipoSolicitudDao;
    
    /** DAO de Solicitudes d integración CIR**/
    @Inject
    private ISolicitudIntegracionCIRDao solicitudIntegracionCIRDao;
    
    @Inject
    private IIntegracionSolicitadaNngDao integracionSolicitadaDao;

    /** Dao de solicitudes de cambio de concesionario de red especificas. */
    @Inject
    private ICambioConcesionarioRedEspSolicitadoDAO cambioConcesionarioRedEspSolicitadoDAO;

    /** Dao de solicitudes de cambio de concesionario de red especificas. */
    @Inject
    private ICambioConcesionarioRedBloSolicitadoDAO cambioConcesionarioRedBloSolicitadoDAO;
    
    /** Dao clave servicio. */
    private IIntegracionCIRRedistribuidaRedEspDAO integracionCIRRedistRedEspDAO;
    
    /** Servicio de usuarios. */
    @EJB(mappedName = "UsuariosService")
    private IUsuariosService usuariosService;

    /********************************************************************************************/

    @Override
    @TransactionAttribute(TransactionAttributeType.REQUIRED)
    public SolicitudCesionNng saveSolicitudCesion(SolicitudCesionNng pSolicitudCesion) {
        return solicitudCesionNngDao.saveOrUpdate(pSolicitudCesion);
    }

    @Override
    @TransactionAttribute(TransactionAttributeType.REQUIRED)
    public SolicitudCesionEspecificosNng saveSolicitudCesionEspecificos(SolicitudCesionEspecificosNng pSolicitudCesion) {
        return solicitudCesionEspecificosNngDao.saveOrUpdate(pSolicitudCesion);
    }
    
    @Override
    @TransactionAttribute(TransactionAttributeType.REQUIRED)
    public SolicitudRuProvistaNng saveSolicitudRuProvistaNng(SolicitudRuProvistaNng pSolicitud) {
        return solicitudReportesRuProvistaNngDao.saveOrUpdate(pSolicitud);
    }
    
    @Override
    @TransactionAttribute(TransactionAttributeType.REQUIRED)
    public SolicitudRuEspecificosNng saveSolicitudEspecificosNng(SolicitudRuEspecificosNng pSolicitud) {
        return solicitudReportesRuEspecificosNngDao.saveOrUpdate(pSolicitud);
    }
    
    @Override
    @TransactionAttribute(TransactionAttributeType.REQUIRED)
    public SolicitudProvistaNng saveSolicitudProvistaNng(SolicitudProvistaNng pSolicitud) {
        return solicitudReportesProvistaNngDao.saveOrUpdate(pSolicitud);
    }

    @Override
    public SolicitudCesionNng getSolicitudCesionById(BigDecimal pConsecutivo) {
        return solicitudCesionNngDao.getSolicitudCesionById(pConsecutivo);
    }
    
    @Override
    public SolicitudProvistaNng getSolicitudProvistaNngById(BigDecimal pConsecutivo) {
        return solicitudReportesProvistaNngDao.getSolicitudProvistaNngById(pConsecutivo);
    }
    
    @Override
    public SolicitudRuEspecificosNng getSolicitudEspecificosNngById(BigDecimal pConsecutivo) {
        return solicitudReportesRuEspecificosNngDao.getSolicitudRuEspecificosNngById(pConsecutivo);
    }


    @Override
    public SolicitudCesionEspecificosNng getSolicitudCesionEspecificosById(BigDecimal pConsecutivo) {
        return solicitudCesionEspecificosNngDao.getSolicitudCesionEspecificosById(pConsecutivo);
    }

    @Override
    public SolicitudCesionNng getSolicitudCesionEagerLoad(SolicitudCesionNng pSolicitud) {
        return solicitudCesionNngDao.getSolicitudCesionEagerLoad(pSolicitud);
    }
    
    @Override
    public SolicitudCesionEspecificosNng getSolicitudCesionEagerLoad(SolicitudCesionEspecificosNng pSolicitud) {
        return solicitudCesionEspecificosNngDao.getSolicitudCesionEagerLoad(pSolicitud);
    }

    @Override
    public List<SolicitudCesionNng> findAllSolicitudesCesion() {
        return solicitudCesionNngDao.findAllSolicitudesCesion();
    }

    @Override
    public List<SolicitudCesionNng> findAllSolicitudesCesion(FiltroBusquedaSolicitudes pFiltrosSolicitud) {
        return solicitudCesionNngDao.findAllSolicitudesCesion(pFiltrosSolicitud);
    }

    @Override
    public int findAllSolicitudesCesionCount(FiltroBusquedaSolicitudes pFiltrosSolicitud) {
        return solicitudCesionNngDao.findAllSolicitudesCesionCount(pFiltrosSolicitud);
    }
    
    @Override
    public List<SolicitudCesionEspecificosNng> findAllSolicitudesCesionEspecificas(FiltroBusquedaSolicitudes pFiltrosSolicitud) {
        return solicitudCesionEspecificosNngDao.findAllSolicitudesCesion(pFiltrosSolicitud);
    }
    
    @Override
    public int findAllSolicitudesCesionEspecificasCount(FiltroBusquedaSolicitudes pFiltrosSolicitud) {
        return solicitudCesionEspecificosNngDao.findAllSolicitudesCesionCount(pFiltrosSolicitud);
    }

    @Override
    public List<EstadoSolicitud> findAllEstadosSolicitud() {
        return estadoSolicitudDao.findAllEstadosTramiteSolicitud();
    }
    
    @Override
    public List<EstadoSolicitud> findAllEstadosRU() {
        return estadoSolicitudDao.findAllEstadosTramiteRU();
    }

    @Override
    public TipoAsignacion getTipoAsignacionById(String cdg) {
        return tipoAsignacionDao.getTipoAsignacionById(cdg);
    }

    @Override
    public List<TipoAsignacion> findAllTipoAsignacion() {
        return tipoAsignacionDao.findAllTipoAsignacion();
    }

    @Override
    @TransactionAttribute(TransactionAttributeType.NEVER)
    public List<SolicitudAsignacionNng> findAllSolicitudesAsignacion(FiltroBusquedaSolicitudes filtros)
            throws Exception {
        return solicitudAsignacionNngDao.findAllSolicitudesAsignacion(filtros);
    }
    
    @Override
    @TransactionAttribute(TransactionAttributeType.NEVER)
    public List<SolicitudAsignacionBloqueNng> findAllSolicitudesAsignacionBloque(FiltroBusquedaSolicitudes filtros)
            throws Exception {
        return solicitudAsignacionNngDao.findAllSolicitudesAsignacionBloque(filtros);
    }

    @Override
    @TransactionAttribute(TransactionAttributeType.NEVER)
    public List<SolicitudClaveServicioNng> findAllSolicitudesClaveServicio(FiltroBusquedaSolicitudesClavesServicio filtros)
            throws Exception {
        return solicitudClaveServicioNngDao.findAllSolicitudesClaveServicio(filtros);
    }

    @Override
    @TransactionAttribute(TransactionAttributeType.NEVER)
    public Integer findAllSolicitudesAsignacionCount(FiltroBusquedaSolicitudes filtros) throws Exception {
        return solicitudAsignacionNngDao.findAllSolicitudesAsignacionCount(filtros);

    }
    
    @Override
    @TransactionAttribute(TransactionAttributeType.NEVER)
    public Integer findAllSolicitudesAsignacionBloqueCount(FiltroBusquedaSolicitudes filtros) throws Exception {
        return solicitudAsignacionNngDao.findAllSolicitudesAsignacionBloqueCount(filtros);

    }

    @Override
    @TransactionAttribute(TransactionAttributeType.NEVER)
    public Integer findAllSolicitudesClaveServicioCount(FiltroBusquedaSolicitudesClavesServicio filtros) throws Exception {
        return solicitudClaveServicioNngDao.findAllSolicitudesClaveServicioCount(filtros);

    }

    @Override
    public List<String> findAllClientesBySolicitud(Solicitud sol) {
        return numeracionSolicitadaNngDao.findAllClientesBySolicitud(sol);
    }
    
    @Override
    public List<String> findAllClientesBySolicitudBloque(Solicitud sol) {
        return numeracionSolicitadaNngBloqueDao.findAllClientesBySolicitud(sol);
    }

    @Override
    @TransactionAttribute(TransactionAttributeType.REQUIRED)
    public SolicitudAsignacionNng saveSolicitudAsignacion(SolicitudAsignacionNng solicitud) throws Exception{
        if (solicitud.getTipoSolicitud() == null) {

            solicitud.setTipoSolicitud(tipoSolicitudDao.getTipoSolicitudById(TipoSolicitud.ASIGNACION_NNG));
        }
        return solicitudAsignacionNngDao.saveOrUpdate(solicitud);
    }
    
    @Override
    @TransactionAttribute(TransactionAttributeType.REQUIRED)
    public SolicitudAsignacionBloqueNng saveSolicitudAsignacionBloque(SolicitudAsignacionBloqueNng solicitud) throws Exception{
        if (solicitud.getTipoSolicitud() == null) {

            solicitud.setTipoSolicitud(tipoSolicitudDao.getTipoSolicitudById(TipoSolicitud.ASIGNACION_NUMERACION_BLOQUE));
        }
        return solicitudAsignacionBloqueNngDao.saveOrUpdate(solicitud);
    }

    @Override
    @TransactionAttribute(TransactionAttributeType.REQUIRED)
    public SolicitudClaveServicioNng saveSolicitudClaveServicio(SolicitudClaveServicioNng solicitud) {

        return solicitudClaveServicioNngDao.saveOrUpdate(solicitud);
    }

    @Override
    public SolicitudAsignacionNng getSolicitudAsignacionEagerLoad(SolicitudAsignacionNng pSolicitud) {

        return solicitudAsignacionNngDao.getSolicitudAsignacionEagerLoad(pSolicitud);
    }
    
    @Override
    public SolicitudAsignacionBloqueNng getSolicitudAsignacionBloqueEagerLoad(SolicitudAsignacionBloqueNng pSolicitud) {

        return solicitudAsignacionNngDao.getSolicitudAsignacionBloqueEagerLoad(pSolicitud);
    }

    @Override
    public SolicitudAsignacionBloqueNng getSolicitudAsignacionByConsecutivo(BigDecimal consecutivo) {

        return solicitudAsignacionNngDao.getSolicitudAsignacionByConsecutivo(consecutivo);
    }
    
    @Override
    public SolicitudAsignacionNng getSolicitudAsignacionEspByConsecutivo(BigDecimal consecutivo) {

        return solicitudAsignacionNngDao.getSolicitudAsignacionEspByConsecutivo(consecutivo);
    }
    
    @Override
    public SolicitudClaveServicioNng getSolicitudClaveServicioEagerLoad(SolicitudClaveServicioNng pSolicitud) {

        return solicitudClaveServicioNngDao.getSolicitudClaveServicioEagerLoad(pSolicitud);
    }

    @Override
    @TransactionAttribute(TransactionAttributeType.REQUIRED)
    public PeticionCancelacion cancelSolicitudCesion(SolicitudCesionNng pSolicitud) throws Exception {

        // Cargamos las cesiones de la solicitud y comprobamos que se puedan cancelar.
        SolicitudCesionNng solicitud = this.getSolicitudCesionEagerLoad(pSolicitud);
        List<String> avisosCancelacion = new ArrayList<String>(solicitud.getCesionesSolicitadas().size());
        boolean isCancelacionPosible = true;
        for (CesionSolicitadaNng cesSol : solicitud.getCesionesSolicitadas()) {
            PeticionCancelacion checkCancelacionCes = this.checkCancelCesion(cesSol);
            if (!checkCancelacionCes.isCancelacionPosible()) {
                avisosCancelacion.add(checkCancelacionCes.getMensajeError());
            }
            isCancelacionPosible = isCancelacionPosible && checkCancelacionCes.isCancelacionPosible();
        }

        PeticionCancelacion checkCancelacion = new PeticionCancelacion();
        if (isCancelacionPosible) {
            for (CesionSolicitadaNng cesSol : solicitud.getCesionesSolicitadas()) {
                this.cancelCesion(cesSol, false);
            }

            // Cambiamos el status de la Solicitud
            EstadoSolicitud statusSolCancelada = new EstadoSolicitud();
            statusSolCancelada.setCodigo(EstadoSolicitud.SOLICITUD_CANCELADA);
            solicitud.setEstadoSolicitud(statusSolCancelada);
            saveSolicitudCesion(solicitud);

            // Cancelacion efectudada
            checkCancelacion.setCancelacionPosible(true);
        } else {
            StringBuffer sbAvisos = new StringBuffer();
            sbAvisos.append("No ha sido posible cancelar la solicitud:<br>");
            for (String aviso : avisosCancelacion) {
                sbAvisos.append(aviso).append("<br>");
            }
            checkCancelacion.setCancelacionPosible(false);
            checkCancelacion.setMensajeError(sbAvisos.toString());
        }

        return checkCancelacion;
    }
    
    @Override
    @TransactionAttribute(TransactionAttributeType.REQUIRED)
    public PeticionCancelacion cancelSolicitudCesionEspecifica(SolicitudCesionEspecificosNng pSolicitud) throws Exception {

        // Cargamos las cesiones de la solicitud y comprobamos que se puedan cancelar.
        SolicitudCesionEspecificosNng solicitud = this.getSolicitudCesionEagerLoad(pSolicitud);
        List<String> avisosCancelacion = new ArrayList<String>(solicitud.getCesionesSolicitadasEspecificos().size());
        boolean isCancelacionPosible = true;
        for (CesionSolicitadaEspecificosNng cesSol : solicitud.getCesionesSolicitadasEspecificos()) {
            PeticionCancelacion checkCancelacionCes = this.checkCancelCesion(cesSol);
            if (!checkCancelacionCes.isCancelacionPosible()) {
                avisosCancelacion.add(checkCancelacionCes.getMensajeError());
            }
            isCancelacionPosible = isCancelacionPosible && checkCancelacionCes.isCancelacionPosible();
        }

        PeticionCancelacion checkCancelacion = new PeticionCancelacion();
        if (isCancelacionPosible) {
            for (CesionSolicitadaEspecificosNng cesSol : solicitud.getCesionesSolicitadasEspecificos()) {
                this.cancelCesion(cesSol, false);
            }

            // Cambiamos el status de la Solicitud
            EstadoSolicitud statusSolCancelada = new EstadoSolicitud();
            statusSolCancelada.setCodigo(EstadoSolicitud.SOLICITUD_CANCELADA);
            solicitud.setEstadoSolicitud(statusSolCancelada);
            this.saveSolicitudCesionEspecificos(solicitud);

            // Cancelacion efectudada
            checkCancelacion.setCancelacionPosible(true);
        } else {
            StringBuffer sbAvisos = new StringBuffer();
            sbAvisos.append("No ha sido posible cancelar la solicitud:<br>");
            for (String aviso : avisosCancelacion) {
                sbAvisos.append(aviso).append("<br>");
            }
            checkCancelacion.setCancelacionPosible(false);
            checkCancelacion.setMensajeError(sbAvisos.toString());
        }

        return checkCancelacion;
    }

    @Override
    public PeticionCancelacion cancelCesion(CesionSolicitadaNng pCesSol, boolean pUseCheck) throws Exception {
        PeticionCancelacion checkCancelacion = null;
        if (pUseCheck) {
            checkCancelacion = this.checkCancelCesion(pCesSol);
        } else {
            checkCancelacion = new PeticionCancelacion();
            checkCancelacion.setCancelacionPosible(true);
        }

        if (checkCancelacion.isCancelacionPosible()) {
            RangoSerieNng rango = null;
            if (pCesSol.getFraccionamientoRango().equals("S")) {
                rango = seriesNngService.getRangoSerieByFraccion(
                        pCesSol.getIdClaveServicio(), pCesSol.getSna(),
                        pCesSol.getNumInicio(), pCesSol.getNumFinal(),
                        pCesSol.getProveedorCedente());
            } else {
                rango = seriesNngService.getRangoSerie(
                        pCesSol.getIdClaveServicio(), pCesSol.getSna(),
                        pCesSol.getNumInicio(), pCesSol.getProveedorCedente());
            }

            // Comprobamos que el rango siga existiendo para poder reestablecerlo. Si no
            // existe permitimos la cancelacion igualmente para poder eliminar la cesion solicitada.
            if (rango != null) {
                if (!rango.getEstatus().getCodigo().equals(EstadoRango.ASIGNADO)) {
                    // Estado Asignado para Rangos
                    EstadoRango statusAsignado = new EstadoRango();
                    statusAsignado.setCodigo(EstadoRango.ASIGNADO);

                    Solicitud solicitudAnterior = new Solicitud();
                    solicitudAnterior.setId(pCesSol.getConsecutivoAsignacion());
                    rango.setSolicitud(solicitudAnterior);
                    rango.setEstatus(statusAsignado);
                    seriesNngService.saveRangoSerie(rango);
                }

                bitacoraService.add("Rango reestablecido: " + rango.toString());
            }

            // Estado Cancelada para la cesion. Se actualiza al guardar la solicitud.
            EstadoCesionSolicitada statusCancelada = new EstadoCesionSolicitada();
            statusCancelada.setCodigo(EstadoCesionSolicitada.CANCELADO);
            pCesSol.setEstatus(statusCancelada);
        }

        return checkCancelacion;
    }
    
    @Override
    public PeticionCancelacion cancelCesion(CesionSolicitadaEspecificosNng pCesSol, boolean pUseCheck) throws Exception {
        PeticionCancelacion checkCancelacion = null;
        if (pUseCheck) {
            checkCancelacion = this.checkCancelCesion(pCesSol);
        } else {
            checkCancelacion = new PeticionCancelacion();
            checkCancelacion.setCancelacionPosible(true);
        }

        if (checkCancelacion.isCancelacionPosible()) {
            RangoSerieNng rango = null;
            if (pCesSol.getFraccionamientoRango().equals("S")) {
                rango = seriesNngService.getRangoSerieByFraccion(
                        pCesSol.getIdClaveServicio(), pCesSol.getSna(),
                        pCesSol.getNumInicio(), pCesSol.getNumFinal(),
                        pCesSol.getProveedorCedente());
            } else {
                rango = seriesNngService.getRangoSerie(
                        pCesSol.getIdClaveServicio(), pCesSol.getSna(),
                        pCesSol.getNumInicio(), pCesSol.getProveedorCedente());
            }

            // Comprobamos que el rango siga existiendo para poder reestablecerlo. Si no
            // existe permitimos la cancelacion igualmente para poder eliminar la cesion solicitada.
            if (rango != null) {
                if (!rango.getEstatus().getCodigo().equals(EstadoRango.ASIGNADO)) {
                    // Estado Asignado para Rangos
                    EstadoRango statusAsignado = new EstadoRango();
                    statusAsignado.setCodigo(EstadoRango.ASIGNADO);

                    Solicitud solicitudAnterior = new Solicitud();
                    solicitudAnterior.setId(pCesSol.getConsecutivoAsignacion());
                    rango.setSolicitud(solicitudAnterior);
                    rango.setEstatus(statusAsignado);
                    seriesNngService.saveRangoSerie(rango);
                }

                bitacoraService.add("Rango reestablecido: " + rango.toString());
            }

            // Estado Cancelada para la cesion. Se actualiza al guardar la solicitud.
            EstadoCesionSolicitada statusCancelada = new EstadoCesionSolicitada();
            statusCancelada.setCodigo(EstadoCesionSolicitada.CANCELADO);
            pCesSol.setEstatus(statusCancelada);
        }

        return checkCancelacion;
    }

    /**
     * Comprueba si es posible la cancelacion de una cesion..
     * @param pCesSol Informacion de la cesion.
     * @return Objeto PeticionCancelacion con la informacion del proceso.
     * @throws Exception En caso de error.
     */
    private PeticionCancelacion checkCancelCesion(CesionSolicitadaNng pCesSol) throws Exception {
        PeticionCancelacion checkCancelacion = new PeticionCancelacion();
        checkCancelacion.setCancelacionPosible(true);

        if (pCesSol.getEstatus().getCodigo().equals(EstadoCesionSolicitada.PENDIENTE)) {
            // Comprobamos que exista el Consecutivo de la Solicitud que creo el rango para poder reasignarselo.
            // Es necesario comprobarlo ya que puede haber rangos mal migrados que no dispongan de ese dato y
            // fallaria la cancelacion
            if (pCesSol.getConsecutivoAsignacion() == null) {
                StringBuffer sbError = new StringBuffer();
                sbError.append("La siguiente numeracion pendiente de cesion no dispone ");
                sbError.append("de informacion del tramite de asignacion que la genero: ").append(pCesSol);
                checkCancelacion.setMensajeError(sbError.toString());
                checkCancelacion.setCancelacionPosible(false);
            }
        } else {
            StringBuffer sbAviso = new StringBuffer();
            sbAviso.append("No es posible cancelar la cesion del rango con ");
            sbAviso.append("Serie: ").append(pCesSol.getSna()).append(" y ");
            sbAviso.append("N.Inicio: ").append(pCesSol.getNumInicio()).append(". ");
            sbAviso.append("La fecha de implementacion ya se ha cumplido: ");
            sbAviso.append(FechasUtils.fechaToString(pCesSol.getFechaCesion()));
            checkCancelacion.setCancelacionPosible(false);
            checkCancelacion.setMensajeError(sbAviso.toString());
        }
        return checkCancelacion;
    }
    
    /**
     * Comprueba si es posible la cancelacion de una cesion..
     * @param pCesSol Informacion de la cesion.
     * @return Objeto PeticionCancelacion con la informacion del proceso.
     * @throws Exception En caso de error.
     */
    private PeticionCancelacion checkCancelCesion(CesionSolicitadaEspecificosNng pCesSol) throws Exception {
        PeticionCancelacion checkCancelacion = new PeticionCancelacion();
        checkCancelacion.setCancelacionPosible(true);

        if (pCesSol.getEstatus().getCodigo().equals(EstadoCesionSolicitada.PENDIENTE)) {
            // Comprobamos que exista el Consecutivo de la Solicitud que creo el rango para poder reasignarselo.
            // Es necesario comprobarlo ya que puede haber rangos mal migrados que no dispongan de ese dato y
            // fallaria la cancelacion
            if (pCesSol.getConsecutivoAsignacion() == null) {
                StringBuffer sbError = new StringBuffer();
                sbError.append("La siguiente numeracion pendiente de cesion no dispone ");
                sbError.append("de informacion del tramite de asignacion que la genero: ").append(pCesSol);
                checkCancelacion.setMensajeError(sbError.toString());
                checkCancelacion.setCancelacionPosible(false);
            }
        } else {
            StringBuffer sbAviso = new StringBuffer();
            sbAviso.append("No es posible cancelar la cesion del rango con ");
            sbAviso.append("Serie: ").append(pCesSol.getSna()).append(" y ");
            sbAviso.append("N.Inicio: ").append(pCesSol.getNumInicio()).append(". ");
            sbAviso.append("La fecha de implementacion ya se ha cumplido: ");
            sbAviso.append(FechasUtils.fechaToString(pCesSol.getFechaCesion()));
            checkCancelacion.setCancelacionPosible(false);
            checkCancelacion.setMensajeError(sbAviso.toString());
        }
        return checkCancelacion;
    }

    @Override
    @TransactionAttribute(TransactionAttributeType.REQUIRES_NEW)
    public SolicitudCesionNng applyCesionesSolicitadasYActualizaEstatusSolicitud(SolicitudCesionNng pSolicitud) throws Exception {

    	//Aplicamos las redistribuciones
    	pSolicitud = this.applyCesionesSolicitadas(pSolicitud);

    	if (pSolicitud.getEstadoSolicitud().getCodigo().equals(EstadoSolicitud.SOLICITUD_EN_TRAMITE)) {

    		// Estatus terminada
            EstadoSolicitud es = new EstadoSolicitud();
            es.setCodigo(EstadoSolicitud.SOLICITUD_TERMINADA);
            pSolicitud.setEstadoSolicitud(es);

            // Fecha de asignacion/redistribucion
            pSolicitud.setFechaAsignacion(new Date());
 
            pSolicitud = this.saveSolicitudCesion(pSolicitud);
        }

        return pSolicitud;
    }
    
    @Override
    @TransactionAttribute(TransactionAttributeType.REQUIRES_NEW)
    public SolicitudCesionNng applyCesionesSolicitadas(SolicitudCesionNng pSolicitud) throws Exception {

        // Parseamos las fechas para eliminar las horas y minutos
        Date fHoy = FechasUtils.getFechaHoy();

        // Estado para las cesiones que se ejecuten.
        EstadoCesionSolicitada ecs = new EstadoCesionSolicitada();
        ecs.setCodigo(EstadoCesionSolicitada.CEDIDO);

        // Estado programada para las cesiones.
        EstadoCesionSolicitada ecspro = new EstadoCesionSolicitada();
        ecspro.setCodigo(EstadoCesionSolicitada.PROGRAMADO);

        // Agrupamos las cesiones por rango
        HashMap<String, List<CesionSolicitadaNng>> rangosByCesion = new HashMap<String, List<CesionSolicitadaNng>>(1);

        for (CesionSolicitadaNng cesSol : pSolicitud.getCesionesSolicitadas()) {
            // Ignoramos las cesiones que ya se hayan ejecutado.
            if (cesSol.getEstatus().getCodigo().equals(EstadoCesionSolicitada.PENDIENTE)) {
                // Recuperamos la Informacion del Rango al que se ha solicitado ceder
                RangoSerieNng rangoOriginal = seriesNngService.getRangoSerieByFraccion(
                        cesSol.getIdClaveServicio(),
                        cesSol.getSna(),
                        cesSol.getNumInicio(),
                        cesSol.getNumFinal(),
                        cesSol.getProveedorCedente());

                String key = rangoOriginal.getIdentificadorRango();
                if (!rangosByCesion.containsKey(key)) {
                    rangosByCesion.put(key, new ArrayList<CesionSolicitadaNng>());
                }
                rangosByCesion.get(key).add(cesSol);
            }
        }

        // Si solo existe una cesion sobre un rango y los limites del rango coinciden, es que se
        // quiere ceder el rango completo. Si no, se quieren realizar fracciones sobre rangos.
        Usuario usuario = usuariosService.getCurrentUser();
        
        for (String rangoKey : rangosByCesion.keySet()) {
            if (rangosByCesion.get(rangoKey).size() == 1) {
                CesionSolicitadaNng cesSol = rangosByCesion.get(rangoKey).get(0);

                // Eliminamos minutos y segudos de la fecha de cesion.
                Date fImplementacion = FechasUtils.parseFecha(cesSol.getFechaCesion());
                int respFechas = fHoy.compareTo(fImplementacion);

                // Cesion del Rango Completo
                if (cesSol.getFraccionamientoRango().equals("N")) {
                    
                	seriesNngService.cederRangoCompleto(cesSol, usuario);

                	if (respFechas < 0) { // PROGRAMADO
                		cesSol.setEstatus(ecspro);
                	} else { // IMPLEMENTADO
                		cesSol.setEstatus(ecs);
                	}

                } else {
                    // Cesion de las fracciones en estado 'Afectado' del rango.
                    seriesNngService.cederFraccionesRango(rangosByCesion.get(rangoKey), usuario);
                	
                    if (respFechas < 0) { // PROGRAMADO
                    	cesSol.setEstatus(ecspro);
                	} else { // IMPLEMENTADO
                		cesSol.setEstatus(ecs);
                	}
                }
            } else {
                // Si existen varias cesiones para un mismo rango significa que queremos fraccionar el rango

                // Las cesiones vienen agrupadas por el rango, por lo que todas tienen los
                // mismos valores a excepcion del numero inicial y numero final.
                // Para obtener fecha de implementacion nos vale cualquiera de la lista.
                CesionSolicitadaNng infoCesSol = rangosByCesion.get(rangoKey).get(0);

                // Eliminamos minutos y segudos de la fecha de cesion.
                Date fImplementacion = FechasUtils.parseFecha(infoCesSol.getFechaCesion());
                int respFechas = fHoy.compareTo(fImplementacion);

                // Cesion de las fracciones en estado 'Afectado' del rango.
                seriesNngService.cederFraccionesRango(rangosByCesion.get(rangoKey), usuario);

                for (CesionSolicitadaNng cesSol : rangosByCesion.get(rangoKey)) {
                	if (respFechas < 0) { // PROGRAMADO
                		cesSol.setEstatus(ecspro);
                	} else { // IMPLEMENTADO
                		cesSol.setEstatus(ecs);	
                	}
                }
            }
        }

        // Guardamos los cambios. Los objetos CesionSolicitadaNg y Cesion se guardan en Cascada.
        return this.saveSolicitudCesion(pSolicitud);

    }
    
    @Override
    @TransactionAttribute(TransactionAttributeType.REQUIRES_NEW)
    public SolicitudCesionEspecificosNng applyCesionesEspecificasSolicitadasYActualizaEstatusSolicitud(SolicitudCesionEspecificosNng pSolicitud) throws Exception {

    	pSolicitud = this.applyCesionesEspecificasSolicitadas(pSolicitud);

        if (pSolicitud.getEstadoSolicitud().getCodigo().equals(EstadoSolicitud.SOLICITUD_EN_TRAMITE)) {

            // Para solicitudes con todas las cesiones realizadas que estan en Tramite se ha de
            // actualizar el estado. Se da aste caso cuando se eliminan todas las cesiones pendientes
            // y solo quedan las cesiones cedidas o canceladas..
            EstadoSolicitud es = new EstadoSolicitud();
            es.setCodigo(EstadoSolicitud.SOLICITUD_TERMINADA);
            pSolicitud.setEstadoSolicitud(es);
            pSolicitud.setFechaAsignacion(new Date());
            pSolicitud = this.saveSolicitudCesionEspecificos(pSolicitud);
        }

        return pSolicitud;
    }
    
    @Override
    @TransactionAttribute(TransactionAttributeType.REQUIRES_NEW)
    public SolicitudCesionEspecificosNng applyCesionesEspecificasSolicitadas(SolicitudCesionEspecificosNng pSolicitud) throws Exception {

        // Parseamos las fechas para eliminar las horas y minutos
        Date fHoy = FechasUtils.getFechaHoy();

        // Estado para las cesiones que se ejecuten.
        EstadoCesionSolicitada ecs = new EstadoCesionSolicitada();
        ecs.setCodigo(EstadoCesionSolicitada.CEDIDO);

        // Estado programada para las cesiones.
        EstadoCesionSolicitada ecspro = new EstadoCesionSolicitada();
        ecspro.setCodigo(EstadoCesionSolicitada.PROGRAMADO);

        // Agrupamos las cesiones por rango
        HashMap<String, List<CesionSolicitadaEspecificosNng>> rangosByCesion = new HashMap<String, List<CesionSolicitadaEspecificosNng>>(1);

        for (CesionSolicitadaEspecificosNng cesSol : pSolicitud.getCesionesSolicitadasEspecificos()) {
            // Ignoramos las cesiones que ya se hayan ejecutado.
            if (cesSol.getEstatus().getCodigo().equals(EstadoCesionSolicitada.PENDIENTE)) {
                // Recuperamos la Informacion del Rango al que se ha solicitado ceder
                RangoSerieNng rangoOriginal = seriesNngService.getRangoSerieByFraccion(
                        cesSol.getIdClaveServicio(),
                        cesSol.getSna(),
                        cesSol.getNumInicio(),
                        cesSol.getNumFinal(),
                        cesSol.getProveedorCedente());

                String key = rangoOriginal.getIdentificadorRango();
                if (!rangosByCesion.containsKey(key)) {
                    rangosByCesion.put(key, new ArrayList<CesionSolicitadaEspecificosNng>());
                }
                rangosByCesion.get(key).add(cesSol);
            }
        }

        // Si solo existe una cesion sobre un rango y los limites del rango coinciden, es que se
        // quiere ceder el rango completo. Si no, se quieren realizar fracciones sobre rangos.
        Usuario usuario = usuariosService.getCurrentUser();
        for (String rangoKey : rangosByCesion.keySet()) {
            if (rangosByCesion.get(rangoKey).size() == 1) {
                CesionSolicitadaEspecificosNng cesSol = rangosByCesion.get(rangoKey).get(0);

                // Eliminamos minutos y segudos de la fecha de cesion.
                Date fImplementacion = FechasUtils.parseFecha(cesSol.getFechaCesion());
                int respFechas = fHoy.compareTo(fImplementacion);

                // Cesion del Rango Completo
                if (cesSol.getFraccionamientoRango().equals("N")) {
                    
                	seriesNngService.cederRangoCompletoEspecifico(cesSol, usuario);
                	if (respFechas < 0) { // PROGRAMADO
                		cesSol.setEstatus(ecspro);
                	} else { // IMPLEMENTADO
                		cesSol.setEstatus(ecs);
                	}

                } else {
                    // Cesion de las fracciones en estado 'Afectado' del rango.
                    seriesNngService.cederFraccionesRangoEspecificas(rangosByCesion.get(rangoKey), usuario);
                	if (respFechas < 0) { // PROGRAMADO
                		cesSol.setEstatus(ecspro);
                	} else { // IMPLEMENTADO
                		cesSol.setEstatus(ecs);
                	}
                }
            } else {
                // Si existen varias cesiones para un mismo rango significa que queremos fraccionar el rango

                // Las cesiones vienen agrupadas por el rango, por lo que todas tienen los
                // mismos valores a excepcion del numero inicial y numero final.
                // Para obtener fecha de implementacion nos vale cualquiera de la lista.
                CesionSolicitadaEspecificosNng infoCesSol = rangosByCesion.get(rangoKey).get(0);

                // Eliminamos minutos y segudos de la fecha de cesion.
                Date fImplementacion = FechasUtils.parseFecha(infoCesSol.getFechaCesion());
                int respFechas = fHoy.compareTo(fImplementacion);

                // Cesion de las fracciones en estado 'Afectado' del rango.
                seriesNngService.cederFraccionesRangoEspecificas(rangosByCesion.get(rangoKey), usuario);
                for (CesionSolicitadaEspecificosNng cesSol : rangosByCesion.get(rangoKey)) {
                	if (respFechas < 0) { // PROGRAMADO
                		cesSol.setEstatus(ecspro);
                	} else { // IMPLEMENTADO
                		cesSol.setEstatus(ecs);
                	}
                }
            }
        }

        // Guardamos los cambios. Los objetos CesionSolicitadaNg y Cesion se guardan en Cascada.
        return this.saveSolicitudCesionEspecificos(pSolicitud);
    }

    @Override
    @TransactionAttribute(TransactionAttributeType.REQUIRES_NEW)
    public void applyCesionesPendientes() throws Exception {

        // Solicitudes en Tramite
        EstadoSolicitud estatusSol = new EstadoSolicitud();
        estatusSol.setCodigo(EstadoSolicitud.SOLICITUD_EN_TRAMITE);

        // Cesiones Solicitadas Pendientes
        EstadoCesionSolicitada statusCesSol = new EstadoCesionSolicitada();
        statusCesSol.setCodigo(EstadoCesionSolicitada.PENDIENTE);

        // Filtros de busqueda
        FiltroBusquedaSolicitudes filtroSolicitudes = new FiltroBusquedaSolicitudes();
        filtroSolicitudes.setEstado(estatusSol);
        filtroSolicitudes.setEstatusCesSol(statusCesSol);

        List<SolicitudCesionNng> solicitudes = this.findAllSolicitudesCesion(filtroSolicitudes);
        for (SolicitudCesionNng solicitud : solicitudes) {
            if (solicitud.getCesionesSolicitadas() != null && !solicitud.getCesionesSolicitadas().isEmpty()) {
                try {
                    bitacoraService.add(solicitud,
                            "Comprobando Cesiones NNG pendientes de Solicitud " + solicitud.getId());
                    this.applyCesionesSolicitadas(solicitud);
                } catch (Exception e) {
                    LOGGER.error("Error ejecutando Cesiones NNG pendientes.", e);
                }
            }
        }
    }

    @Override
    public List<String> getNotificacionesCesionesPendientes() {

        // Solicitudes en Tramite
        EstadoSolicitud estatusSol = new EstadoSolicitud();
        estatusSol.setCodigo(EstadoSolicitud.SOLICITUD_EN_TRAMITE);

        // Cesiones Solicitadas Pendientes
        EstadoCesionSolicitada statusCesSol = new EstadoCesionSolicitada();
        statusCesSol.setCodigo(EstadoCesionSolicitada.PENDIENTE);

        // Filtros de busqueda
        FiltroBusquedaSolicitudes filtroSolicitudes = new FiltroBusquedaSolicitudes();
        filtroSolicitudes.setEstado(estatusSol);
        filtroSolicitudes.setEstatusCesSol(statusCesSol);
        filtroSolicitudes.setFechaImplementacionHasta(FechasUtils.calculaFecha(FechasUtils.getFechaHoy(), 2, 0, 0));

        try {
            // Parseamos las fechas para eliminar las horas y minutos
            Date fHoy = FechasUtils.getFechaHoy();

            // Agrupamos las Solicitudes por fecha
            HashMap<String, Integer> tramitesByFecha = new HashMap<String, Integer>(1);
            ArrayList<String> tramitesFallidos = new ArrayList<String>();
            StringBuffer key;

            List<SolicitudCesionNng> solicitudes = this.findAllSolicitudesCesion(filtroSolicitudes);
            for (SolicitudCesionNng solicitud : solicitudes) {
                for (CesionSolicitadaNng cesSol : solicitud.getCesionesSolicitadas()) {
                    if (!cesSol.getEstatus().getCodigo().equals(EstadoCesionSolicitada.CEDIDO)) {
                        // Si se ha sobrepasado la fecha de cesion es que hay algun problema para en la liberacion.
                        if (fHoy.after(cesSol.getFechaCesion())) {
                            if (!tramitesFallidos.contains(cesSol.getSolicitudCesion().getId().toString())) {
                                tramitesFallidos.add(cesSol.getSolicitudCesion().getId().toString());
                            }
                        } else {
                            // Las notificaciones se generan a partir de 2 dias antes de la fecha de implementacion
                            if (fHoy.compareTo(FechasUtils.getFechaNotificacion(cesSol.getFechaCesion())) >= 0) {
                                key = new StringBuffer();
                                key.append(FechasUtils.fechaToString(cesSol.getFechaCesion()));
                                key.append("-").append(solicitud.getId());
                                if (!tramitesByFecha.containsKey(key.toString())) {
                                    tramitesByFecha.put(key.toString(), new Integer(0));
                                }
                                int oneMore = (tramitesByFecha.get(key.toString())).intValue() + 1;
                                tramitesByFecha.put(key.toString(), new Integer(oneMore));
                            }
                        }
                    }
                }
            }

            // Generamos las notificaciones
            List<String> notificaciones = new ArrayList<String>();
            StringBuffer notificacion = null;
            for (String item : tramitesByFecha.keySet()) {
                // Info de Tramite y Fecha
                String[] keyInfo = item.split("-");
                Integer count = tramitesByFecha.get(item);

                // Notificacion
                notificacion = new StringBuffer();
                notificacion.append("<br/>");
                notificacion.append("La Solicitud ").append(keyInfo[1]).append(" tiene ");
                if (count > 1) {
                    notificacion.append(count).append(" cesiones programadas ");
                } else {
                    notificacion.append(count).append(" cesion programada ");
                }

                notificacion.append(" con fecha ").append(keyInfo[0]);
                notificaciones.add(notificacion.toString());
            }

            for (String item : tramitesFallidos) {
                notificacion = new StringBuffer();
                notificacion.append("<br/>");
                notificacion.append("La Solicitud ").append(item);
                notificacion.append(" no ha podido ser ejecutada. Revise el tramite.");
                notificaciones.add(notificacion.toString());
            }

            return notificaciones;

        } catch (Exception e) {
            LOGGER.error("Error inesperado: " + e.getMessage());
            return new ArrayList<String>();
        }
    }

    @Override
    public List<String> getNotificacionesLiberacionesPendientes() {

        // Solicitudes en Tramite
        EstadoSolicitud estatusSol = new EstadoSolicitud();
        estatusSol.setCodigo(EstadoSolicitud.SOLICITUD_EN_TRAMITE);

        // Liberaciones Solicitadas Reservadas (Pendientes)
        EstadoLiberacionSolicitada statusPendiente = new EstadoLiberacionSolicitada();
        statusPendiente.setCodigo(EstadoLiberacionSolicitada.PENDIENTE);

        // Liberaciones Solicitadas Reservadas (En Periodo de Reserva)
        EstadoLiberacionSolicitada statusReserva = new EstadoLiberacionSolicitada();
        statusReserva.setCodigo(EstadoLiberacionSolicitada.PERIODO_RESERVA);

        // Filtros de busqueda
        FiltroBusquedaSolicitudes filtroSolicitudes = new FiltroBusquedaSolicitudes();
        filtroSolicitudes.setEstado(estatusSol);
        filtroSolicitudes.setFechaLiberacionHasta(FechasUtils.calculaFecha(FechasUtils.getFechaHoy(), 2, 0, 0));

        try {
            // Parseamos las fechas para eliminar las horas y minutos
            Date fHoy = FechasUtils.getFechaHoy();

            // Agrupamos las Solicitudes por fecha
            HashMap<String, Integer> tramitesByFecha = new HashMap<String, Integer>(1);
            ArrayList<String> tramitesFallidos = new ArrayList<String>();
            StringBuffer key;

            // Buscamos Solicitudes con LiberacionesSolicitadas en estado Pendiente y en Periodo de Reserva
            List<SolicitudLiberacionNng> solicitudes = new ArrayList<SolicitudLiberacionNng>();
            filtroSolicitudes.setEstatusLibSol(statusReserva);
            solicitudes.addAll(this.findAllSolicitudesLiberacion(filtroSolicitudes));
            filtroSolicitudes.setEstatusLibSol(statusPendiente);
            solicitudes.addAll(this.findAllSolicitudesLiberacion(filtroSolicitudes));

            for (SolicitudLiberacionNng solicitud : solicitudes) {
                for (LiberacionSolicitadaNng libSol : solicitud.getLiberacionesSolicitadas()) {

                    // Liberaciones pendientes de implementar.
                    if (libSol.getEstatus().getCodigo().equals(EstadoLiberacionSolicitada.PENDIENTE)) {
                        // Si se ha sobrepasado la fecha de implementacion es que ha habido algun problema.
                        if (fHoy.after(libSol.getFechaLiberacion())) {
                            if (!tramitesFallidos.contains(libSol.getSolicitudLiberacion().getId().toString())) {
                                tramitesFallidos.add(libSol.getSolicitudLiberacion().getId().toString());
                            }
                        } else {
                            // Las notificaciones se generan a partir de 2 dias antes de la fecha de implementacion
                            if (fHoy.compareTo(FechasUtils.getFechaNotificacion(libSol.getFechaLiberacion())) >= 0) {
                                key = new StringBuffer();
                                key.append(FechasUtils.fechaToString(libSol.getFechaLiberacion()));
                                key.append("-").append(solicitud.getId());
                                if (!tramitesByFecha.containsKey(key.toString())) {
                                    tramitesByFecha.put(key.toString(), new Integer(0));
                                }
                                int oneMore = (tramitesByFecha.get(key.toString())).intValue() + 1;
                                tramitesByFecha.put(key.toString(), new Integer(oneMore));
                            }
                        }
                    }

                    // Liberaciones en periodo de reserva.
                    if (libSol.getEstatus().getCodigo().equals(EstadoLiberacionSolicitada.PERIODO_RESERVA)) {
                        // Si se ha sobrepasado la fecha del periodo de fin de reserva es que hay algun problema
                        // para liberar
                        if (fHoy.after(libSol.getFechaFinReserva())) {
                            if (!tramitesFallidos.contains(libSol.getSolicitudLiberacion().getId().toString())) {
                                tramitesFallidos.add(libSol.getSolicitudLiberacion().getId().toString());
                            }
                        }
                    }
                }
            }

            // Generamos las notificaciones
            List<String> notificaciones = new ArrayList<String>();
            StringBuffer notificacion = null;
            for (String item : tramitesByFecha.keySet()) {
                // Info de Tramite y Fecha
                String[] keyInfo = item.split("-");
                Integer count = tramitesByFecha.get(item);

                // Notificacion
                notificacion = new StringBuffer();
                notificacion.append("<br/>");
                notificacion.append("La Solicitud ").append(keyInfo[1]).append(" tiene ");
                if (count > 1) {
                    notificacion.append(count).append(" liberaciones programadas ");
                } else {
                    notificacion.append(count).append(" liberacion programada ");
                }

                notificacion.append(" con fecha ").append(keyInfo[0]);
                notificaciones.add(notificacion.toString());
            }

            for (String item : tramitesFallidos) {
                notificacion = new StringBuffer();
                notificacion.append("<br/>");
                notificacion.append("La Solicitud ").append(item);
                notificacion.append(" no ha podido ser ejecutada. Revise el tramite.");
                notificaciones.add(notificacion.toString());
            }

            return notificaciones;

        } catch (Exception e) {
            LOGGER.error("Error inesperado: " + e.getMessage());
            return new ArrayList<String>();
        }
    }

    @Override
    public List<Solicitud> findAllSolicitudes(FiltroBusquedaSolicitudes pFiltrosSolicitud)
            throws Exception {
        return solicitudDao.findAllSolicitudesNng(pFiltrosSolicitud);
    }

    @Override
    public int findAllSolicitudesCount(FiltroBusquedaSolicitudes pFiltrosSolicitud) throws Exception {
        return solicitudDao.findAllSolicitudesNngCount(pFiltrosSolicitud);
    }

    @Override
    public List<TipoSolicitud> findAllTiposSolicitud() {
        return tipoSolicitudDao.findAllTiposSolicitudNNG();
    }

    @Override
    public List<SolicitudLiberacionNng> findAllSolicitudesLiberacion(FiltroBusquedaSolicitudes pFiltrosSolicitud) {
        return solicitudLiberacionNngDao.findAllSolicitudesLiberacion(pFiltrosSolicitud);
    }

    @Override
    public int findAllSolicitudesLiberacionCount(FiltroBusquedaSolicitudes pFiltrosSolicitud) {
        return solicitudLiberacionNngDao.findAllSolicitudesLiberacionCount(pFiltrosSolicitud);
    }
    
    @Override
    public List<SolicitudLiberacionCancelacionNng> findAllSolicitudesLiberacionEspecificas(FiltroBusquedaSolicitudes pFiltrosSolicitud) {
        return solicitudLiberacionCancelacionNngDao.findAllSolicitudesLiberacion(pFiltrosSolicitud);
    }

    @Override
    public int findAllSolicitudesLiberacionEspecificasCount(FiltroBusquedaSolicitudes pFiltrosSolicitud) {
        return solicitudLiberacionCancelacionNngDao.findAllSolicitudesLiberacionCount(pFiltrosSolicitud);
    }

    @Override
    @TransactionAttribute(TransactionAttributeType.REQUIRED)
    public SolicitudLiberacionNng saveSolicitudLiberacion(SolicitudLiberacionNng pSolicitud) {
        return solicitudLiberacionNngDao.saveOrUpdate(pSolicitud);
    }

    @Override
    @TransactionAttribute(TransactionAttributeType.REQUIRED)
    public SolicitudLiberacionCancelacionNng saveSolicitudLiberacionCancelacion(
            SolicitudLiberacionCancelacionNng pSolicitud) {
        return solicitudLiberacionCancelacionNngDao.saveOrUpdate(pSolicitud);
    }

    @Override
    public SolicitudLiberacionNng getSolicitudLiberacionById(BigDecimal pConsecutivo) {
        return solicitudLiberacionNngDao.getSolicitudLiberacionById(pConsecutivo);
    }

    @Override
    public SolicitudLiberacionNng getSolicitudLiberacionEagerLoad(SolicitudLiberacionNng pSolicitud) {
        return solicitudLiberacionNngDao.getSolicitudLiberacionEagerLoad(pSolicitud);
    }
    
    @Override
    public SolicitudLiberacionCancelacionNng getSolicitudLiberacionCanelacionEagerLoad(SolicitudLiberacionCancelacionNng pSolicitud) {
        return solicitudLiberacionCancelacionNngDao.getSolicitudLiberacionEagerLoad(pSolicitud);
    }

    @Override
    public SolicitudLiberacionCancelacionNng getSolicitudLiberacionCancelacionById(BigDecimal pConsecutivo) {
        return solicitudLiberacionCancelacionNngDao.getSolicitudLiberacionCancelacionById(pConsecutivo);
    }

    @Override
    @TransactionAttribute(TransactionAttributeType.REQUIRED)
    public PeticionCancelacion cancelSolicitudLiberacion(SolicitudLiberacionNng pSolicitud) throws Exception {

        // Cargamos las liberaciones de la solicitud y comprobamos que se puedan cancelar.
        SolicitudLiberacionNng solicitud = this.getSolicitudLiberacionEagerLoad(pSolicitud);
        List<String> avisosCancelacion = new ArrayList<String>(solicitud.getLiberacionesSolicitadas().size());
        boolean isCancelacionPosible = true;
        for (LiberacionSolicitadaNng libSol : solicitud.getLiberacionesSolicitadas()) {
            PeticionCancelacion checkCancelacionLib = this.checkCancelLiberacion(libSol);
            if (!checkCancelacionLib.isCancelacionPosible()) {
                avisosCancelacion.add(checkCancelacionLib.getMensajeError());
            }
            isCancelacionPosible = isCancelacionPosible && checkCancelacionLib.isCancelacionPosible();
        }

        PeticionCancelacion checkCancelacion = new PeticionCancelacion();
        if (isCancelacionPosible) {
            for (LiberacionSolicitadaNng libSol : solicitud.getLiberacionesSolicitadas()) {
                this.cancelLiberacion(libSol, false);
            }

            // Cambiamos el status de la Solicitud
            EstadoSolicitud statusSolCancelada = new EstadoSolicitud();
            statusSolCancelada.setCodigo(EstadoSolicitud.SOLICITUD_CANCELADA);
            solicitud.setEstadoSolicitud(statusSolCancelada);
            saveSolicitudLiberacion(solicitud);

            // Cancelacion efectudada
            checkCancelacion.setCancelacionPosible(true);
        } else {
            StringBuffer sbAvisos = new StringBuffer();
            sbAvisos.append("No ha sido posible cancelar la solicitud:<br>");
            for (String aviso : avisosCancelacion) {
                sbAvisos.append(aviso).append("<br>");
            }
            checkCancelacion.setCancelacionPosible(false);
            checkCancelacion.setMensajeError(sbAvisos.toString());
        }

        return checkCancelacion;
    }
    
    @Override
    @TransactionAttribute(TransactionAttributeType.REQUIRED)
    public PeticionCancelacion cancelSolicitudLiberacionCancelacion(SolicitudLiberacionCancelacionNng pSolicitud) throws Exception {

        // Cargamos las liberaciones de la solicitud y comprobamos que se puedan cancelar.
        SolicitudLiberacionCancelacionNng solicitud = this.getSolicitudLiberacionCanelacionEagerLoad(pSolicitud);
        List<String> avisosCancelacion = new ArrayList<String>(solicitud.getLiberacionesSolicitadasCancelacion().size());
        boolean isCancelacionPosible = true;
        for (LiberacionSolicitadaCancelacionNng libSol : solicitud.getLiberacionesSolicitadasCancelacion()) {
            PeticionCancelacion checkCancelacionLib = this.checkCancelLiberacionCancelada(libSol);
            if (!checkCancelacionLib.isCancelacionPosible()) {
                avisosCancelacion.add(checkCancelacionLib.getMensajeError());
            }
            isCancelacionPosible = isCancelacionPosible && checkCancelacionLib.isCancelacionPosible();
        }

        PeticionCancelacion checkCancelacion = new PeticionCancelacion();
        if (isCancelacionPosible) {
            for (LiberacionSolicitadaCancelacionNng libSol : solicitud.getLiberacionesSolicitadasCancelacion()) {
                this.cancelLiberacionCancelacion(libSol, false);
            }

            // Cambiamos el status de la Solicitud
            EstadoSolicitud statusSolCancelada = new EstadoSolicitud();
            statusSolCancelada.setCodigo(EstadoSolicitud.SOLICITUD_CANCELADA);
            solicitud.setEstadoSolicitud(statusSolCancelada);
            saveSolicitudLiberacionCancelacion(solicitud);

            // Cancelacion efectudada
            checkCancelacion.setCancelacionPosible(true);
        } else {
            StringBuffer sbAvisos = new StringBuffer();
            sbAvisos.append("No ha sido posible cancelar la solicitud:<br>");
            for (String aviso : avisosCancelacion) {
                sbAvisos.append(aviso).append("<br>");
            }
            checkCancelacion.setCancelacionPosible(false);
            checkCancelacion.setMensajeError(sbAvisos.toString());
        }

        return checkCancelacion;
    }

    @Override
    public PeticionCancelacion cancelLiberacion(LiberacionSolicitadaNng pLibSol, boolean pUseCheck) throws Exception {
        PeticionCancelacion checkCancelacion = null;
        if (pUseCheck) {
            checkCancelacion = this.checkCancelLiberacion(pLibSol);
        } else {
            checkCancelacion = new PeticionCancelacion();
            checkCancelacion.setCancelacionPosible(true);
        }

        if (checkCancelacion.isCancelacionPosible()) {
            RangoSerieNng rango = null;
            if (pLibSol.getFraccionamientoRango().equals("S")) {
                rango = seriesNngService.getRangoSerieByFraccion(
                        pLibSol.getIdClaveServicio(), pLibSol.getSna(),
                        pLibSol.getNumInicio(), pLibSol.getNumFinal(),
                        pLibSol.getProveedorCesionario());
            } else {
                rango = seriesNngService.getRangoSerie(
                        pLibSol.getIdClaveServicio(), pLibSol.getSna(),
                        pLibSol.getNumInicio(), pLibSol.getProveedorCesionario());
            }

            // Comprobamos que el rango siga existiendo para poder reestablecerlo. Si no
            // existe permitimos la cancelacion igualmente para poder eliminar la liberacion solicitada.
            if (rango != null) {
                if (!rango.getEstatus().getCodigo().equals(EstadoRango.ASIGNADO)) {
                    // Estado Asignado para Rangos
                    EstadoRango statusAsignado = new EstadoRango();
                    statusAsignado.setCodigo(EstadoRango.ASIGNADO);

                    Solicitud solicitudAnterior = new Solicitud();
                    solicitudAnterior.setId(pLibSol.getConsecutivoAsignacion());
                    rango.setSolicitud(solicitudAnterior);
                    rango.setEstatus(statusAsignado);
                    rango.setFechaFinReserva(null);
                    seriesNngService.saveRangoSerie(rango);
                }

                bitacoraService.add("Rango reestablecido: " + rango.toString());
            }

            // Estado Cancelada para la liberacion. Se actualiza al guardar la solicitud.
            EstadoLiberacionSolicitada statusLibSolCancelada = new EstadoLiberacionSolicitada();
            statusLibSolCancelada.setCodigo(EstadoLiberacionSolicitada.CANCELADO);
            pLibSol.setEstatus(statusLibSolCancelada);
        }

        return checkCancelacion;
    }
    
    @Override
    public PeticionCancelacion cancelLiberacionCancelacion(LiberacionSolicitadaCancelacionNng pLibSol, boolean pUseCheck) throws Exception {
        PeticionCancelacion checkCancelacion = null;
        if (pUseCheck) {
            checkCancelacion = this.checkCancelLiberacionCancelada(pLibSol);
        } else {
            checkCancelacion = new PeticionCancelacion();
            checkCancelacion.setCancelacionPosible(true);
        }

        if (checkCancelacion.isCancelacionPosible()) {
            RangoSerieNng rango = null;
            if (pLibSol.getFraccionamientoRango().equals("S")) {
                rango = seriesNngService.getRangoSerieByFraccion(
                        pLibSol.getIdClaveServicio(), pLibSol.getSna(),
                        pLibSol.getNumInicio(), pLibSol.getNumFinal(),
                        pLibSol.getProveedorCesionario());
            } else {
                rango = seriesNngService.getRangoSerie(
                        pLibSol.getIdClaveServicio(), pLibSol.getSna(),
                        pLibSol.getNumInicio(), pLibSol.getProveedorCesionario());
            }

            // Comprobamos que el rango siga existiendo para poder reestablecerlo. Si no
            // existe permitimos la cancelacion igualmente para poder eliminar la liberacion solicitada.
            if (rango != null) {
                if (!rango.getEstatus().getCodigo().equals(EstadoRango.ASIGNADO)) {
                    // Estado Asignado para Rangos
                    EstadoRango statusAsignado = new EstadoRango();
                    statusAsignado.setCodigo(EstadoRango.ASIGNADO);

                    Solicitud solicitudAnterior = new Solicitud();
                    solicitudAnterior.setId(pLibSol.getConsecutivoAsignacion());
                    rango.setSolicitud(solicitudAnterior);
                    rango.setEstatus(statusAsignado);
                    rango.setFechaFinReserva(null);
                    seriesNngService.saveRangoSerie(rango);
                }

                bitacoraService.add("Rango reestablecido: " + rango.toString());
            }

            // Estado Cancelada para la liberacion. Se actualiza al guardar la solicitud.
            EstadoLiberacionSolicitada statusLibSolCancelada = new EstadoLiberacionSolicitada();
            statusLibSolCancelada.setCodigo(EstadoLiberacionSolicitada.CANCELADO);
            pLibSol.setEstatus(statusLibSolCancelada);
        }

        return checkCancelacion;
    }

    /**
     * Comprueba si es posible la cancelacion de una liberacion.
     * @param pLibSol Informacion de la liberacion.
     * @return Objeto PeticionCancelacion con la informacion del proceso.
     * @throws Exception En caso de error.
     */
    private PeticionCancelacion checkCancelLiberacion(LiberacionSolicitadaNng pLibSol) throws Exception {
        PeticionCancelacion checkCancelacion = new PeticionCancelacion();
        checkCancelacion.setCancelacionPosible(true);

        if (pLibSol.getEstatus().getCodigo().equals(EstadoLiberacionSolicitada.PENDIENTE)
                || pLibSol.getEstatus().getCodigo().equals(EstadoLiberacionSolicitada.PERIODO_RESERVA)) {
            // Comprobamos que exista el Consecutivo de la Solicitud que creo el rango para poder reasignarselo.
            // Es necesario comprobarlo ya que puede haber rangos mal migrados que no dispongan de ese dato y
            // fallaria la cancelacion
            if (pLibSol.getConsecutivoAsignacion() == null) {
                StringBuffer sbError = new StringBuffer();
                sbError.append("La siguiente numeracion pendiente de liberacion no dispone ");
                sbError.append("de informacion del tramite de asignacion que la genero: ").append(pLibSol);
                checkCancelacion.setMensajeError(sbError.toString());
                checkCancelacion.setCancelacionPosible(false);
            }
        } else {
            StringBuffer sbAviso = new StringBuffer();
            sbAviso.append("No es posible cancelar la liberacion del rango con ");
            sbAviso.append("Clave Serv.: ").append(pLibSol.getIdClaveServicio()).append(", ");
            sbAviso.append("Serie: ").append(pLibSol.getSna()).append(", ");
            sbAviso.append("N.Inicio: ").append(pLibSol.getNumInicio()).append(". ");
            sbAviso.append("La fecha de implementacion (");
            sbAviso.append(FechasUtils.fechaToString(pLibSol.getFechaLiberacion()));
            sbAviso.append(") y periodo de reserva (");
            sbAviso.append(FechasUtils.fechaToString(pLibSol.getFechaFinReserva()));
            sbAviso.append(") ya se han cumplido.");
            checkCancelacion.setCancelacionPosible(false);
            checkCancelacion.setMensajeError(sbAviso.toString());
        }
        return checkCancelacion;
    }
    
    /**
     * Comprueba si es posible la cancelacion de una liberacion.
     * @param pLibSol Informacion de la liberacion.
     * @return Objeto PeticionCancelacion con la informacion del proceso.
     * @throws Exception En caso de error.
     */
    private PeticionCancelacion checkCancelLiberacionCancelada(LiberacionSolicitadaCancelacionNng pLibSol) throws Exception {
        PeticionCancelacion checkCancelacion = new PeticionCancelacion();
        checkCancelacion.setCancelacionPosible(true);

        if (pLibSol.getEstatus().getCodigo().equals(EstadoLiberacionSolicitada.PENDIENTE)
                || pLibSol.getEstatus().getCodigo().equals(EstadoLiberacionSolicitada.PERIODO_RESERVA)) {
            // Comprobamos que exista el Consecutivo de la Solicitud que creo el rango para poder reasignarselo.
            // Es necesario comprobarlo ya que puede haber rangos mal migrados que no dispongan de ese dato y
            // fallaria la cancelacion
            if (pLibSol.getConsecutivoAsignacion() == null) {
                StringBuffer sbError = new StringBuffer();
                sbError.append("La siguiente numeracion pendiente de liberacion no dispone ");
                sbError.append("de informacion del tramite de asignacion que la genero: ").append(pLibSol);
                checkCancelacion.setMensajeError(sbError.toString());
                checkCancelacion.setCancelacionPosible(false);
            }
        } else {
            StringBuffer sbAviso = new StringBuffer();
            sbAviso.append("No es posible cancelar la liberacion del rango con ");
            sbAviso.append("Clave Serv.: ").append(pLibSol.getIdClaveServicio()).append(", ");
            sbAviso.append("Serie: ").append(pLibSol.getSna()).append(", ");
            sbAviso.append("N.Inicio: ").append(pLibSol.getNumInicio()).append(". ");
            sbAviso.append("La fecha de implementacion (");
            sbAviso.append(FechasUtils.fechaToString(pLibSol.getFechaLiberacion()));
            sbAviso.append(") y periodo de reserva (");
            sbAviso.append(FechasUtils.fechaToString(pLibSol.getFechaFinReserva()));
            sbAviso.append(") ya se han cumplido.");
            checkCancelacion.setCancelacionPosible(false);
            checkCancelacion.setMensajeError(sbAviso.toString());
        }
        return checkCancelacion;
    }

    @Override
    @TransactionAttribute(TransactionAttributeType.REQUIRES_NEW)
    public SolicitudLiberacionNng applyLiberacionesSolicitadasYActualizaEstatusSolicitud(SolicitudLiberacionNng pSolicitud) throws Exception {

        // Parseamos las fechas para eliminar las horas y minutos
        Date fHoy = FechasUtils.getFechaHoy();
        EstadoLiberacionSolicitada estatusResultado = new EstadoLiberacionSolicitada();
        // Agrupamos las liberaciones por rango
        HashMap<String, List<LiberacionSolicitadaNng>> rangosByLiberacion = new HashMap<String, List<LiberacionSolicitadaNng>>(
                1);

        boolean todoLiberado = true;

        for (LiberacionSolicitadaNng libSol : pSolicitud.getLiberacionesSolicitadas()) {

            // Recuperamos la Informacion del Rango al que se ha solicitado Liberar
            RangoSerieNng rangoOriginal = seriesNngService.getRangoSerieByFraccion(
                    libSol.getIdClaveServicio(),
                    libSol.getSna(),
                    libSol.getNumInicio(),
                    libSol.getNumFinal(),
                    libSol.getProveedorCesionario());
            if(rangoOriginal==null){
                continue;
            }

            String key = rangoOriginal.getIdentificadorRango();
            if (!rangosByLiberacion.containsKey(key)) {
                rangosByLiberacion.put(key, new ArrayList<LiberacionSolicitadaNng>());
            }
            rangosByLiberacion.get(key).add(libSol);

        }

        // Si solo existe una liberacion sobre una rango y los limites del rango coinciden, es que se
        // quiere ceder el rango completo. Si no, se quieren realizar fracciones sobre rangos.
        for (String rangoKey : rangosByLiberacion.keySet()) {
            if (rangosByLiberacion.get(rangoKey).size() == 1) {
                LiberacionSolicitadaNng libSol = rangosByLiberacion.get(rangoKey).get(0);
                Date fImplementacion = FechasUtils.parseFecha(libSol.getFechaLiberacion());

                String resultado;
                if (libSol.getFraccionamientoRango().equals("N")) {
                    // Liberacion de rango completo
                    resultado = seriesNngService.liberarRangoCompleto(libSol, fHoy.equals(fImplementacion));
                } else {
                    // Liberacion de las fracciones en estado 'Afectado' del rango.
                    resultado = seriesNngService.liberarFraccionesRango(
                            rangosByLiberacion.get(rangoKey), fHoy.equals(fImplementacion));
                }

                estatusResultado.setCodigo(resultado);
                libSol.setEstatus(estatusResultado);

            } else {
                // Si existen varias liberaciones significa que queremos fraccionar el rango

                // Las liberaciones vienen agrupadas por el rango, por lo que todas tienen los
                // mismos valores a excepcion del numero inicial y numero final.
                // Para obtener fecha de implementacion nos vale cualquiera de la lista.
                LiberacionSolicitadaNng infoLibSol = rangosByLiberacion.get(rangoKey).get(0);
                Date fImplementacion = FechasUtils.parseFecha(infoLibSol.getFechaLiberacion());

                // Liberacion de las fracciones en estado 'Afectado' del rango.
                String resultado = seriesNngService.liberarFraccionesRango(
                        rangosByLiberacion.get(rangoKey), fHoy.equals(fImplementacion));
                estatusResultado.setCodigo(resultado);
                infoLibSol.setEstatus(estatusResultado);

            }
        }

        if (pSolicitud.getEstadoSolicitud().getCodigo().equals(EstadoSolicitud.SOLICITUD_EN_TRAMITE)) {

            EstadoSolicitud es = new EstadoSolicitud();
            es.setCodigo(EstadoSolicitud.SOLICITUD_TERMINADA);
            pSolicitud.setEstadoSolicitud(es);
            pSolicitud.setFechaAsignacion(new Date());
            return this.saveSolicitudLiberacion(pSolicitud);
        } else {
            // Si no han habido cambios no hace falta actualizar la solicitud.
            return pSolicitud;
        }

    }
    
    @Override
    @TransactionAttribute(TransactionAttributeType.REQUIRES_NEW)
    public SolicitudLiberacionCancelacionNng applyLiberacionesCancelacionesSolicitadasYActualizaEstatusSolicitud(SolicitudLiberacionCancelacionNng pSolicitud) throws Exception {

        // Parseamos las fechas para eliminar las horas y minutos
        Date fHoy = FechasUtils.getFechaHoy();

        EstadoLiberacionSolicitada estatusLiberado = new EstadoLiberacionSolicitada();
        estatusLiberado.setCodigo(EstadoLiberacionSolicitada.LIBERADO);

        EstadoLiberacionSolicitada estatusReserva = new EstadoLiberacionSolicitada();
        estatusReserva.setCodigo(EstadoLiberacionSolicitada.PERIODO_RESERVA);

        // Agrupamos las liberaciones por rango
        HashMap<String, List<LiberacionSolicitadaCancelacionNng>> rangosByLiberacion = new HashMap<String, List<LiberacionSolicitadaCancelacionNng>>(
                1);

        boolean todoLiberado = true;

        for (LiberacionSolicitadaCancelacionNng libSol : pSolicitud.getLiberacionesSolicitadasCancelacion()) {
            // Ignoramos las liberaciones que ya se hayan ejecutado.
            if (libSol.getEstatus().getCodigo().equals(EstadoLiberacionSolicitada.PENDIENTE)
                    || libSol.getEstatus().getCodigo().equals(EstadoLiberacionSolicitada.PERIODO_RESERVA)) {
                // Recuperamos la Informacion del Rango al que se ha solicitado Liberar
                RangoSerieNng rangoOriginal = seriesNngService.getRangoSerieByFraccion(
                        libSol.getIdClaveServicio(),
                        libSol.getSna(),
                        libSol.getNumInicio(),
                        libSol.getNumFinal(),
                        libSol.getProveedorCesionario());

                String key = rangoOriginal.getIdentificadorRango();
                if (!rangosByLiberacion.containsKey(key)) {
                    rangosByLiberacion.put(key, new ArrayList<LiberacionSolicitadaCancelacionNng>());
                }
                rangosByLiberacion.get(key).add(libSol);
            }
        }

        // Si solo existe una liberacion sobre una rango y los limites del rango coinciden, es que se
        // quiere ceder el rango completo. Si no, se quieren realizar fracciones sobre rangos.
        for (String rangoKey : rangosByLiberacion.keySet()) {
            if (rangosByLiberacion.get(rangoKey).size() == 1) {
                LiberacionSolicitadaCancelacionNng libSol = rangosByLiberacion.get(rangoKey).get(0);
                Date fImplementacion = FechasUtils.parseFecha(libSol.getFechaLiberacion());

                String resultado;
                if (libSol.getFraccionamientoRango().equals("N")) {
                    // Liberacion de rango completo
                    resultado = seriesNngService.liberarCancelarRangoCompleto(libSol, fHoy.equals(fImplementacion));
                } else {
                    // Liberacion de las fracciones en estado 'Afectado' del rango.
                    resultado = seriesNngService.liberarCancelarFraccionesRango(
                            rangosByLiberacion.get(rangoKey), fHoy.equals(fImplementacion));
                }

                todoLiberado = todoLiberado && resultado.equals(EstadoLiberacionSolicitada.LIBERADO);

                // Marcamos el nuevo estado de la liberacion
                if (resultado.equals(EstadoLiberacionSolicitada.LIBERADO)) {
                    libSol.setEstatus(estatusLiberado);
                } else if (resultado.equals(EstadoLiberacionSolicitada.PERIODO_RESERVA)) {
                    libSol.setEstatus(estatusReserva);
                }

            } else {
                // Si existen varias liberaciones significa que queremos fraccionar el rango

                // Las liberaciones vienen agrupadas por el rango, por lo que todas tienen los
                // mismos valores a excepcion del numero inicial y numero final.
                // Para obtener fecha de implementacion nos vale cualquiera de la lista.
                LiberacionSolicitadaCancelacionNng infoLibSol = rangosByLiberacion.get(rangoKey).get(0);
                Date fImplementacion = FechasUtils.parseFecha(infoLibSol.getFechaLiberacion());

                // Liberacion de las fracciones en estado 'Afectado' del rango.
                String resultado = seriesNngService.liberarCancelarFraccionesRango(
                        rangosByLiberacion.get(rangoKey), fHoy.equals(fImplementacion));

                todoLiberado = todoLiberado && resultado.equals(EstadoLiberacionSolicitada.LIBERADO);

                // Marcamos el nuevo estado de las liberacies
                if (resultado.equals(EstadoLiberacionSolicitada.LIBERADO)) {
                    for (LiberacionSolicitadaCancelacionNng liberacion : rangosByLiberacion.get(rangoKey)) {
                        liberacion.setEstatus(estatusLiberado);
                    }
                } else if (resultado.equals(EstadoLiberacionSolicitada.PERIODO_RESERVA)) {
                    for (LiberacionSolicitadaCancelacionNng liberacion : rangosByLiberacion.get(rangoKey)) {
                        liberacion.setEstatus(estatusReserva);
                    }
                }
            }
        }

        // Comprobamos si se han efectuado todas las liberaciones
        if (!rangosByLiberacion.isEmpty()) {

            EstadoSolicitud es = new EstadoSolicitud();
            if (todoLiberado) {
                // Marcamos la solcitud como Terminada.
                es.setCodigo(EstadoSolicitud.SOLICITUD_TERMINADA);
                pSolicitud.setFechaAsignacion(new Date());
            } else {
                // Marcamos la solcitud como En Tramite (por si antes estaba terminada)
                es.setCodigo(EstadoSolicitud.SOLICITUD_EN_TRAMITE);
                pSolicitud.setFechaAsignacion(null);
            }
            pSolicitud.setEstadoSolicitud(es);

            // Guardamos los cambios
            return this.saveSolicitudLiberacionCancelacion(pSolicitud);

        } else {
            if (pSolicitud.getEstadoSolicitud().getCodigo().equals(EstadoSolicitud.SOLICITUD_EN_TRAMITE)) {

                // Para solicitudes con todas las liberaciones realizadas que estan en Tramite se ha de
                // actualizar el estado. Se da aste caso cuando se eliminan todas las liberaciones pendientes
                // y solo quedan las liberaciones liberadas o canceladas

                EstadoSolicitud es = new EstadoSolicitud();
                es.setCodigo(EstadoSolicitud.SOLICITUD_TERMINADA);
                pSolicitud.setEstadoSolicitud(es);
                pSolicitud.setFechaAsignacion(new Date());
                return this.saveSolicitudLiberacionCancelacion(pSolicitud);
            } else {
                // Si no han habido cambios no hace falta actualizar la solicitud.
                return pSolicitud;
            }
        }
    }
    
    @Override
    @TransactionAttribute(TransactionAttributeType.REQUIRES_NEW)
    public SolicitudLiberacionNng applyLiberacionesSolicitadas(SolicitudLiberacionNng pSolicitud) throws Exception {

        // Parseamos las fechas para eliminar las horas y minutos
        Date fHoy = FechasUtils.getFechaHoy();
        EstadoLiberacionSolicitada estatusResultado = new EstadoLiberacionSolicitada();
        // Agrupamos las liberaciones por rango
        HashMap<String, List<LiberacionSolicitadaNng>> rangosByLiberacion = new HashMap<String, List<LiberacionSolicitadaNng>>(
                1);

        boolean todoLiberado = true;

        for (LiberacionSolicitadaNng libSol : pSolicitud.getLiberacionesSolicitadas()) {

                // Recuperamos la Informacion del Rango al que se ha solicitado Liberar
                RangoSerieNng rangoOriginal = seriesNngService.getRangoSerieByFraccion(
                        libSol.getIdClaveServicio(),
                        libSol.getSna(),
                        libSol.getNumInicio(),
                        libSol.getNumFinal(),
                        libSol.getProveedorCesionario());
                if(rangoOriginal==null){
                    continue;
                }

                String key = rangoOriginal.getIdentificadorRango();
                if (!rangosByLiberacion.containsKey(key)) {
                    rangosByLiberacion.put(key, new ArrayList<LiberacionSolicitadaNng>());
                }
                rangosByLiberacion.get(key).add(libSol);

        }

        // Si solo existe una liberacion sobre una rango y los limites del rango coinciden, es que se
        // quiere ceder el rango completo. Si no, se quieren realizar fracciones sobre rangos.
        for (String rangoKey : rangosByLiberacion.keySet()) {
            if (rangosByLiberacion.get(rangoKey).size() == 1) {
                LiberacionSolicitadaNng libSol = rangosByLiberacion.get(rangoKey).get(0);
                Date fImplementacion = FechasUtils.parseFecha(libSol.getFechaLiberacion());

                String resultado;
                if (libSol.getFraccionamientoRango().equals("N")) {
                    // Liberacion de rango completo
                    resultado = seriesNngService.liberarRangoCompleto(libSol, fHoy.equals(fImplementacion));
                } else {
                    // Liberacion de las fracciones en estado 'Afectado' del rango.
                    resultado = seriesNngService.liberarFraccionesRango(
                            rangosByLiberacion.get(rangoKey), fHoy.equals(fImplementacion));
                }

                estatusResultado.setCodigo(resultado);
                libSol.setEstatus(estatusResultado);

            } else {
                // Si existen varias liberaciones significa que queremos fraccionar el rango

                // Las liberaciones vienen agrupadas por el rango, por lo que todas tienen los
                // mismos valores a excepcion del numero inicial y numero final.
                // Para obtener fecha de implementacion nos vale cualquiera de la lista.
                LiberacionSolicitadaNng infoLibSol = rangosByLiberacion.get(rangoKey).get(0);
                Date fImplementacion = FechasUtils.parseFecha(infoLibSol.getFechaLiberacion());

                // Liberacion de las fracciones en estado 'Afectado' del rango.
                String resultado = seriesNngService.liberarFraccionesRango(
                        rangosByLiberacion.get(rangoKey), fHoy.equals(fImplementacion));
                estatusResultado.setCodigo(resultado);
                infoLibSol.setEstatus(estatusResultado);

            }
        }

        if (pSolicitud.getEstadoSolicitud().getCodigo().equals(EstadoSolicitud.SOLICITUD_EN_TRAMITE)) {

            EstadoSolicitud es = new EstadoSolicitud();
            es.setCodigo(EstadoSolicitud.SOLICITUD_TERMINADA);
            pSolicitud.setEstadoSolicitud(es);
            pSolicitud.setFechaAsignacion(new Date());
            return this.saveSolicitudLiberacion(pSolicitud);
        } else {
            // Si no han habido cambios no hace falta actualizar la solicitud.
            return pSolicitud;
        }


    }
    
    @Override
    @TransactionAttribute(TransactionAttributeType.REQUIRES_NEW)
    public SolicitudLiberacionCancelacionNng applyLiberacionesCancelacionesSolicitadas(SolicitudLiberacionCancelacionNng pSolicitud) throws Exception {

        // Parseamos las fechas para eliminar las horas y minutos
        Date fHoy = FechasUtils.getFechaHoy();

        EstadoLiberacionSolicitada estatusLiberado = new EstadoLiberacionSolicitada();
        estatusLiberado.setCodigo(EstadoLiberacionSolicitada.LIBERADO);

        EstadoLiberacionSolicitada estatusReserva = new EstadoLiberacionSolicitada();
        estatusReserva.setCodigo(EstadoLiberacionSolicitada.PERIODO_RESERVA);

        // Agrupamos las liberaciones por rango
        HashMap<String, List<LiberacionSolicitadaCancelacionNng>> rangosByLiberacion = new HashMap<String, List<LiberacionSolicitadaCancelacionNng>>(
                1);

        boolean todoLiberado = true;

        for (LiberacionSolicitadaCancelacionNng libSol : pSolicitud.getLiberacionesSolicitadasCancelacion()) {
            // Ignoramos las liberaciones que ya se hayan ejecutado.
            if (libSol.getEstatus().getCodigo().equals(EstadoLiberacionSolicitada.PENDIENTE)
                    || libSol.getEstatus().getCodigo().equals(EstadoLiberacionSolicitada.PERIODO_RESERVA)) {
                // Recuperamos la Informacion del Rango al que se ha solicitado Liberar
                RangoSerieNng rangoOriginal = seriesNngService.getRangoSerieByFraccion(
                        libSol.getIdClaveServicio(),
                        libSol.getSna(),
                        libSol.getNumInicio(),
                        libSol.getNumFinal(),
                        libSol.getProveedorCesionario());

                String key = rangoOriginal.getIdentificadorRango();
                if (!rangosByLiberacion.containsKey(key)) {
                    rangosByLiberacion.put(key, new ArrayList<LiberacionSolicitadaCancelacionNng>());
                }
                rangosByLiberacion.get(key).add(libSol);
            }
        }

        // Si solo existe una liberacion sobre una rango y los limites del rango coinciden, es que se
        // quiere ceder el rango completo. Si no, se quieren realizar fracciones sobre rangos.
        for (String rangoKey : rangosByLiberacion.keySet()) {
            if (rangosByLiberacion.get(rangoKey).size() == 1) {
            	LiberacionSolicitadaCancelacionNng libSol = rangosByLiberacion.get(rangoKey).get(0);
                Date fImplementacion = FechasUtils.parseFecha(libSol.getFechaLiberacion());

                String resultado;
                if (libSol.getFraccionamientoRango().equals("N")) {
                    // Liberacion de rango completo
                    resultado = seriesNngService.liberarCancelarRangoCompleto(libSol, fHoy.equals(fImplementacion));
                } else {
                    // Liberacion de las fracciones en estado 'Afectado' del rango.
                    resultado = seriesNngService.liberarCancelarFraccionesRango(
                            rangosByLiberacion.get(rangoKey), fHoy.equals(fImplementacion));
                }

                todoLiberado = todoLiberado && resultado.equals(EstadoLiberacionSolicitada.LIBERADO);

                // Marcamos el nuevo estado de la liberacion
                if (resultado.equals(EstadoLiberacionSolicitada.LIBERADO)) {
                    libSol.setEstatus(estatusLiberado);
                } else if (resultado.equals(EstadoLiberacionSolicitada.PERIODO_RESERVA)) {
                    libSol.setEstatus(estatusReserva);
                }

            } else {
                // Si existen varias liberaciones significa que queremos fraccionar el rango

                // Las liberaciones vienen agrupadas por el rango, por lo que todas tienen los
                // mismos valores a excepcion del numero inicial y numero final.
                // Para obtener fecha de implementacion nos vale cualquiera de la lista.
                LiberacionSolicitadaCancelacionNng infoLibSol = rangosByLiberacion.get(rangoKey).get(0);
                Date fImplementacion = FechasUtils.parseFecha(infoLibSol.getFechaLiberacion());

                // Liberacion de las fracciones en estado 'Afectado' del rango.
                String resultado = seriesNngService.liberarCancelarFraccionesRango(
                        rangosByLiberacion.get(rangoKey), fHoy.equals(fImplementacion));

                todoLiberado = todoLiberado && resultado.equals(EstadoLiberacionSolicitada.LIBERADO);

                // Marcamos el nuevo estado de las liberacies
                if (resultado.equals(EstadoLiberacionSolicitada.LIBERADO)) {
                    for (LiberacionSolicitadaCancelacionNng liberacion : rangosByLiberacion.get(rangoKey)) {
                        liberacion.setEstatus(estatusLiberado);
                    }
                } else if (resultado.equals(EstadoLiberacionSolicitada.PERIODO_RESERVA)) {
                    for (LiberacionSolicitadaCancelacionNng liberacion : rangosByLiberacion.get(rangoKey)) {
                        liberacion.setEstatus(estatusReserva);
                    }
                }
            }
        }

        return this.saveSolicitudLiberacionCancelacion(pSolicitud);
    }

    @Override
    @TransactionAttribute(TransactionAttributeType.REQUIRES_NEW)
    public void applyLiberacionesPendientes() throws Exception {
// Solicitudes finalizadas
        EstadoSolicitud estatusSol = new EstadoSolicitud();
        estatusSol.setCodigo(EstadoSolicitud.SOLICITUD_TERMINADA);
        // Filtros de búsqueda
        FiltroBusquedaSolicitudes filtroSolicitudes = new FiltroBusquedaSolicitudes();
        filtroSolicitudes.setEstado(estatusSol);

        Calendar cal = Calendar.getInstance();
        cal.setTime(new Date());
        cal.add(Calendar.DATE, -2);
        Date currentDayMinusTwoDays = cal.getTime();
        filtroSolicitudes.setFechaLiberacionDesde(currentDayMinusTwoDays);
        Calendar calT = Calendar.getInstance();
        calT.setTime(new Date());
        calT.add(Calendar.DATE,1);
        filtroSolicitudes.setFechaLiberacionHasta(calT.getTime());


        List<SolicitudLiberacionNng> solicitudesFliberacion = this.findAllSolicitudesLiberacion(filtroSolicitudes);


        //busqueda solicitudes con cua fecha de cuarentena terminada
        filtroSolicitudes.setFechaLiberacionDesde(null);
        filtroSolicitudes.setFechaLiberacionHasta(null);
        filtroSolicitudes.setFechaCuarentenaDesde(currentDayMinusTwoDays);
        filtroSolicitudes.setFechaCuarentenaHasta(calT.getTime());
        List<SolicitudLiberacionNng> solicitudesFCuarentena = this.findAllSolicitudesLiberacion(filtroSolicitudes);


        List<SolicitudLiberacionNng> solicitudes = new ArrayList<>();
        solicitudes.addAll(solicitudesFliberacion);
        solicitudes.addAll(solicitudesFCuarentena);
        for(SolicitudLiberacionNng sol :solicitudes){
            boolean isForProcess=false;
            for(LiberacionSolicitadaNng lib:  sol.getLiberacionesSolicitadas()){
                if(lib.getEstatus().equals(EstadoLiberacionSolicitada.PROGRAMADA)||
                        lib.getEstatus().equals(EstadoLiberacionSolicitada.LIBERADO)) {
                    isForProcess=true;
                    break;
                }
            }
            if(isForProcess)
            {
                solicitudes.add(sol);
            }
        }
        for (SolicitudLiberacionNng solicitud : solicitudes) {
            if (!solicitud.getLiberacionesSolicitadas().isEmpty()) {
                // Capturamos la excepción aquí para que se ejecuten el resto de liberaciones pendientes.
                try {
                    bitacoraService.add(solicitud,
                            "Comprobando Liberaciones NNG pendientes de Solicitud " + solicitud.getId());
                    this.applyLiberacionesSolicitadasYActualizaEstatusSolicitud(solicitud);
                } catch (Exception e) {
                    LOGGER.error("Error ejecutando Liberaciones NNG pendientes.", e);
                }
            }
        }

    }

    @Override
    @TransactionAttribute(TransactionAttributeType.NOT_SUPPORTED)
    public List<SolicitudRedistribucionNng> findAllSolicitudesRedistribucion(
            FiltroBusquedaSolicitudes pFiltrosSolicitud) {
        return solicitudRedistNngDao.findAllSolicitudesRedistribucion(pFiltrosSolicitud);
    }

    @Override
    @TransactionAttribute(TransactionAttributeType.NOT_SUPPORTED)
    public int findAllSolicitudesRedistribucionCount(FiltroBusquedaSolicitudes pFiltrosSolicitud) {
        return solicitudRedistNngDao.findAllSolicitudesRedistribucionCount(pFiltrosSolicitud);
    }

    @Override
    @TransactionAttribute(TransactionAttributeType.REQUIRED)
    public SolicitudRedistribucionNng saveSolicitudRedistribucion(SolicitudRedistribucionNng pSolicitud) {
        return solicitudRedistNngDao.saveOrUpdate(pSolicitud);
    }

    @Override
    public SolicitudRedistribucionNng getSolicitudRedistribucionById(BigDecimal pConsecutivo) {
        return solicitudRedistNngDao.getSolicitudRedistribucionById(pConsecutivo);
    }

    @Override
    public SolicitudRedistribucionNng getSolicitudRedistribucionEagerLoad(SolicitudRedistribucionNng pSolicitud) {
        return solicitudRedistNngDao.getSolicitudRedistribucionEagerLoad(pSolicitud);
    }

    @Override
    public boolean isNumeracionSolicitadaWithRangos(NumeracionSolicitadaNng numeracionSolicitada) {

        return numeracionSolicitadaNngDao.isNumeracionSolicitadaWithRangos(numeracionSolicitada);

    }

    @Override
    @TransactionAttribute(TransactionAttributeType.REQUIRED)
    public SolicitudRedistribucionNng applyRedistribucionesSolicitadas(SolicitudRedistribucionNng pSolicitud)
            throws Exception {

        // Estado Redistribuido
        EstadoRedistribucionSolicitada ers = new EstadoRedistribucionSolicitada();
        ers.setCodigo(EstadoRedistribucionSolicitada.REDISTRIBUIDO);

        // Agrupamos las redistribuciones de fracciones por rango
        HashMap<String, List<RedistribucionSolicitadaNng>> fraccionesByRedist = new HashMap<String, List<RedistribucionSolicitadaNng>>(
                1);

        // Diferenciamos entre fracciones y rangos completos
        for (RedistribucionSolicitadaNng redSol : pSolicitud.getRedistribucionesSolicitadas()) {
            if (redSol.getEstatus().getCodigo().equals(EstadoRedistribucionSolicitada.PENDIENTE)) {
                if (redSol.getFraccionamientoRango().equals("S")) {
                    // Si se trata de una fraccion primero hay que crearla. Para ello agrupamos todas las fracciones por
                    // rango primero.
                    RangoSerieNng rangoOriginal = seriesNngService.getRangoSerieByFraccion(
                            redSol.getIdClaveServicio(),
                            redSol.getSna(),
                            redSol.getNumInicio(),
                            redSol.getNumFinal(),
                            redSol.getProveedorSolicitante());

                    String key = rangoOriginal.getIdentificadorRango();
                    if (!fraccionesByRedist.containsKey(key)) {
                        fraccionesByRedist.put(key, new ArrayList<RedistribucionSolicitadaNng>());
                    }
                    fraccionesByRedist.get(key).add(redSol);
                } else {
                    // Si es un rango completo basta con actualizar los campos. Se comprueba que el rango
                    // exista y tenga el estatus correcto antes de pasar a redistribuir.
                    RangoSerieNng rangoCompleto = seriesNngService.getRangoSerie(
                            redSol.getIdClaveServicio(),
                            redSol.getSna(),
                            redSol.getNumInicio(),
                            redSol.getProveedorSolicitante());

                    // Redistribuimos el Rango
                    seriesNngService.redistribuirRango(rangoCompleto, redSol);
                }
            }
        }

        // Redistribuciones de Fracciones
        if (!fraccionesByRedist.isEmpty()) {
            for (List<RedistribucionSolicitadaNng> listaFracciones : fraccionesByRedist.values()) {
                seriesNngService.redistribuirFraccionesRango(listaFracciones);
            }
        }

        // Si todo ha ido bien actualizamos los estados de las Redistribuciones Solicitadas
        boolean nuevasRedist = false;
        for (RedistribucionSolicitadaNng redSol : pSolicitud.getRedistribucionesSolicitadas()) {
            if (redSol.getEstatus().getCodigo().equals(EstadoRedistribucionSolicitada.PENDIENTE)) {
                redSol.setEstatus(ers);
                nuevasRedist = true;
            }
        }

        // Es posible que se haya cancelado la solicitud directamente cancelando sus redistribuciones individuales.
        boolean solicitudCancelada = pSolicitud.getEstadoSolicitud().getCodigo()
                .equals(EstadoSolicitud.SOLICITUD_CANCELADA);

        if (solicitudCancelada && (!nuevasRedist)) {
            return pSolicitud;
        } else {
            EstadoSolicitud es = new EstadoSolicitud();
            es.setCodigo(EstadoSolicitud.SOLICITUD_TERMINADA);
            pSolicitud.setEstadoSolicitud(es);

            // Guardamos los cambios
            pSolicitud.setFechaAsignacion(new Date());
            return this.saveSolicitudRedistribucion(pSolicitud);
        }
    }

    @Override
    @TransactionAttribute(TransactionAttributeType.REQUIRED)
    public PeticionCancelacion cancelRedistribucion(RedistribucionSolicitadaNng pRedSol, boolean pUseCheck)
            throws Exception {

        List<RangoSerieNng> rangosEliminar = new ArrayList<RangoSerieNng>();

        // Para cancelaciones de solicitudes completas el check se hace en el matodo cancelSolicitudRedistribucion.
        // En el caso de querer cancelar solamente una RedistribucionSolicitadaNng y no el tramite entonces si es
        // necesario validar.
        PeticionCancelacion checkCancelacion = null;
        if (pUseCheck) {
            // Comprobamos si la cancelacion es posible
            checkCancelacion = this.checkCancelRedistribucion(pRedSol);
        } else {
            checkCancelacion = new PeticionCancelacion();
            checkCancelacion.setCancelacionPosible(true);
        }

        if (checkCancelacion.isCancelacionPosible()) {
            // El rango redistribuido existe o no se hubieran pasado las validaciones
            RangoSerieNng rangoRedist = seriesNngService.getRangoSerie(
                    pRedSol.getIdClaveServicio(),
                    pRedSol.getSna(),
                    pRedSol.getNumInicio(),
                    pRedSol.getProveedorSolicitante());

            // Recomponemos el fraccionamiento del rango si existia.
            boolean rangoFraccionado = pRedSol.getFraccionamientoRango().equals("S");

            if (rangoFraccionado) {
                // Recomponemos el fraccionamiento. En el matodo cancelSolicitudRedistribucion() se comprueba
                // que existan los rangos del fraccionamiento.
                RangoSerieNng rangoOriginal = seriesNngService.getRangoSerieOriginalByFraccion(
                        rangoRedist, pRedSol.getSolicitudRedistribucion().getId(),
                        pRedSol.getProveedorSolicitante());

                // Eliminamos el rango anterior al ser parte de la fraccion
                if (rangoRedist.getNumInicioAsInt() != rangoOriginal.getNumInicioAsInt()) {
                    RangoSerieNng rangoAnterior = seriesNngService.getRangoSerie(
                            rangoOriginal.getClaveServicio().getCodigo(),
                            rangoOriginal.getSerie().getId().getSna(),
                            rangoOriginal.getNumInicio(), rangoOriginal.getAsignatario());

                    rangosEliminar.add(rangoAnterior);
                }

                // Eliminamos el rango posterior al ser parte de la fraccion
                if (rangoRedist.getNumFinalAsInt() != rangoOriginal.getNumFinalAsInt()) {
                    // Inicio del Rango Posterior
                    String numInicialRPost = StringUtils.leftPad(
                            String.valueOf((rangoRedist.getNumFinalAsInt() + 1)), 4, '0');

                    RangoSerieNng rangoPosterior = seriesNngService.getRangoSerie(
                            rangoOriginal.getClaveServicio().getCodigo(),
                            rangoOriginal.getSerie().getId().getSna(),
                            numInicialRPost, rangoOriginal.getAsignatario());

                    rangosEliminar.add(rangoPosterior);
                }

                // Solicitud Anterior
                Solicitud solicitudAnterior = new Solicitud();
                solicitudAnterior.setId(pRedSol.getConsecutivoAsignacion());
                rangoOriginal.setSolicitud(solicitudAnterior);

                seriesNngService.saveRangoSerie(rangoOriginal);
                bitacoraService.add("Rango reestablecido: " + rangoOriginal.toString());

                // Eliminamos el rango redistribuido
                rangosEliminar.add(rangoRedist);

            } else {
                // El rango se redistribuyo sin fraccionamiento. Reestablecemos la informacion
                // original del rango. En el matodo cancelSolicitudRedistribucion() se comprueba
                // que el rango existe.

                // Filtros para recuperar el estado anterior del rango. Buscamos el movimiento anterior
                // al creado por la redistribucion.
                FiltroBusquedaHistoricoRangos filtros = new FiltroBusquedaHistoricoRangos();
                filtros.setUsarPaginacion(true);
                filtros.setNumeroPagina(0);
                filtros.setResultadosPagina(5);
                filtros.setIdClaveServicio(pRedSol.getIdClaveServicio());
                filtros.setSna(pRedSol.getSna());
                filtros.setNumInicio(pRedSol.getNumInicio());
                filtros.setNumFinal(pRedSol.getNumFinal());
                filtros.setIdSolicitudDistinct(pRedSol.getSolicitudRedistribucion().getId());
                filtros.setIdPstAsignatario(pRedSol.getProveedorSolicitante().getId());
                filtros.setFechaHistoricoHasta(pRedSol.getSolicitudRedistribucion().getFechaAsignacion());
                filtros.setOrderType(FiltroBusquedaHistoricoRangos.ORDEN_DESC);

                // En el matodo check se comprueba que existan movimientos para poder cancelar.
                List<HistoricoRangoSerieNng> listaMovs = seriesNngService.findAllHistoricActionsFromRangos(filtros);

                // La lista viene ordenada por ID's DESC. El primer elemento de la lista se corresponde con el
                // ultimo movimiento del rango afectado antes de la redistribucion, por lo que tiene los valores
                // exactos para devolver el rango al estado inmediatamente anterior.
                HistoricoRangoSerieNng hrsnng = listaMovs.get(0);

                if (hrsnng.getIdPstConcesionario() != null) {
                    rangoRedist.setConcesionario(proveedoresService.getProveedorById(hrsnng.getIdPstConcesionario()));
                } else {
                    rangoRedist.setConcesionario(null);
                }

                if (hrsnng.getIdPstArrendatario() != null) {
                    rangoRedist.setArrendatario(proveedoresService.getProveedorById(hrsnng.getIdPstArrendatario()));
                } else {
                    rangoRedist.setArrendatario(null);
                }

                rangoRedist.setCliente(hrsnng.getCliente());
                rangoRedist.setNumInicio(hrsnng.getNumInicio());
                rangoRedist.setNumFinal(hrsnng.getNumFinal());

                // Reestablecemos la solicitud anterior que tuviese el rango
                Solicitud solicitudAnterior = new Solicitud();
                solicitudAnterior.setId(pRedSol.getConsecutivoAsignacion());
                rangoRedist.setSolicitud(solicitudAnterior);

                seriesNngService.saveRangoSerie(rangoRedist);
                bitacoraService.add("Rango reestablecido: " + rangoRedist.toString());

            }
        }

        // Si todo ha ido bien actualizamos el estado de la redistribucion solicitada.
        if (checkCancelacion.isCancelacionPosible()) {

            // Rangos de fracciones que se han reestablecido
            for (RangoSerieNng rango : rangosEliminar) {
                seriesNngService.removeRangoSerie(rango);
                bitacoraService.add("Rango/Fraccion descartada: " + rango.toString());
            }

            // Se hace un Cascade.ALL sobre la solicitud, por lo que los cambios se aplican
            // al guardar la solicitud.
            EstadoRedistribucionSolicitada ers = new EstadoRedistribucionSolicitada();
            ers.setCodigo(EstadoRedistribucionSolicitada.CANCELADO);
            pRedSol.setEstatus(ers);
        }

        return checkCancelacion;
    }

    /**
     * Comprueba si es posible realizar la cancelacion de un tramite de Redistribucion.
     * @param pRedSol Informacion de la RedistribucionSolicitadaNng
     * @return PeticionCancelacion con la informacion del chequeo.
     * @throws Exception en caso de error.
     */
    private PeticionCancelacion checkCancelRedistribucion(RedistribucionSolicitadaNng pRedSol) throws Exception {
        // Para cancelar una RedistribucionSolicitadaNng comprobamos:
        // 1.- Que la numeracion redistribuida siga existiendo
        // 2.- Que la numeracion redistribuida no haya tenido un tramite posterior
        // 3.- Si existe fraccionamiento, que las fracciones sigan existiendo
        // 4.- Si existe fraccionamiento, que las fracciones no hayan tenido un tramite posterior
        // 5.- Si no existe fraccionamiento, que existan movimientos en el historico de rangos.
        // 6.- Que exista el consecutivo de la solicitud anterior del rango.
        PeticionCancelacion checkCancelacion = new PeticionCancelacion();
        checkCancelacion.setCancelacionPosible(true);

        // Recuperamos el rango si sigue existiendo.
        RangoSerieNng rangoRedist = seriesNngService.getRangoSerie(
                pRedSol.getIdClaveServicio(),
                pRedSol.getSna(),
                pRedSol.getNumInicio(),
                pRedSol.getProveedorSolicitante());

        if (rangoRedist != null) {
            if (rangoRedist.getSolicitud().getId().intValue() != pRedSol.getSolicitudRedistribucion().getId()
                    .intValue()) {
                StringBuffer sbMensaje = new StringBuffer();
                sbMensaje.append("El tramite ").append(rangoRedist.getSolicitud().getId());
                sbMensaje.append(" es posterior a la redistribucion y afecta a la misma numeracion.");
                checkCancelacion.setMensajeError(sbMensaje.toString());
                checkCancelacion.setCancelacionPosible(false);
            } else {
                // Comprobamos que exista el Consecutivo de la Solicitud que creo el rango para poder reasignarselo.
                // Es necesario comprobarlo ya que puede haber rangos mal migrados que no dispongan de ese dato y
                // fallaria la cancelacion
                if (rangoRedist.getConsecutivoAsignacion() == null) {
                    StringBuffer sbError = new StringBuffer();
                    sbError.append("La siguiente numeracion redistribuida no dispone ");
                    sbError.append("de informacion del tramite de asignacion que la genero: ").append(rangoRedist);
                    checkCancelacion.setMensajeError(sbError.toString());
                    checkCancelacion.setCancelacionPosible(false);
                } else {
                    // Recomponemos el fraccionamiento del rango si existia.
                    if (pRedSol.getFraccionamientoRango().equals("S")) {
                        RangoSerieNng rangoOriginal = seriesNngService.getRangoSerieOriginalByFraccion(
                                rangoRedist, pRedSol.getSolicitudRedistribucion().getId(),
                                pRedSol.getProveedorSolicitante());

                        if (rangoOriginal != null) {
                            // Existe fraccionamiento sobre el rango cedido
                            if (rangoOriginal.getSolicitud().getId().intValue() != pRedSol.getSolicitudRedistribucion()
                                    .getId().intValue()) {
                                StringBuffer sbMensaje = new StringBuffer();
                                sbMensaje.append("El tramite ").append(rangoOriginal.getSolicitud().getId());
                                sbMensaje.append(" es posterior a la redistribucion y afecta a la misma numeracion.");
                                checkCancelacion.setMensajeError(sbMensaje.toString());
                                checkCancelacion.setCancelacionPosible(false);
                            }
                        } else {
                            // Si el rangoOriginal es nulo significa que no se han encontrado las distintas
                            // fracciones del rango que se redistribuyo. Pueden hacerse liberado despues
                            // del tramite por lo que ya no es posibe cancelar el tramite.
                            StringBuffer sbError = new StringBuffer();
                            sbError.append("Las fracciones derivadas de la redistribucion del rango: ").append(
                                    rangoRedist);
                            sbError.append(" ya no se encuentran en la numeracion del Proveedor Solicitante.");
                            checkCancelacion.setMensajeError(sbError.toString());
                            checkCancelacion.setCancelacionPosible(false);
                        }
                    } else {
                        // Para rehacer una redistribucion de un rango no fraccionado usamos el historico de movimientos
                        // sobre rangos. Para ello, tenemos que comprobar que exista almenos un movimiento previo al
                        // realizado por la redistribucion.

                        // Filtros para recuperar el estado anterior del rango. Buscamos el movimiento anterior
                        // al creado por la redistribucion.
                        FiltroBusquedaHistoricoRangos filtros = new FiltroBusquedaHistoricoRangos();
                        filtros.setIdClaveServicio(pRedSol.getIdClaveServicio());
                        filtros.setSna(pRedSol.getSna());
                        filtros.setNumInicio(pRedSol.getNumInicio());
                        filtros.setNumFinal(pRedSol.getNumFinal());
                        filtros.setIdSolicitudDistinct(pRedSol.getSolicitudRedistribucion().getId());
                        filtros.setIdPstAsignatario(pRedSol.getProveedorSolicitante().getId());
                        // Ha de existir fecha de asignacion ya que el tramite esta terminado.
                        filtros.setFechaHistoricoHasta(pRedSol.getSolicitudRedistribucion().getFechaAsignacion());
                        int movsCount = seriesNngService.findAllHistoricActionsFromRangosCount(filtros);

                        // Para poder cancelar la redistribucion han de existir al menos el movimiento de asignacion del
                        // rango.
                        if (movsCount < 1) {
                            StringBuffer sbError = new StringBuffer();
                            sbError.append("El rango redistribuido con clave de servicio: ").append(
                                    pRedSol.getIdClaveServicio());
                            sbError.append(", ").append("serie: ").append(pRedSol.getSna()).append(", ");
                            sbError.append("inicio: ").append(pRedSol.getNumInicio())
                                    .append(" no tiene informacion de asignacion en el historico de movimientos.");
                            checkCancelacion.setMensajeError(sbError.toString());
                            checkCancelacion.setCancelacionPosible(false);
                        }
                    }
                }
            }
        } else {
            // El rango redistribuido ya no pertence al Solicitante.
            StringBuffer sbError = new StringBuffer();
            sbError.append("El rango redistribuido con clave de servicio: ").append(pRedSol.getIdClaveServicio());
            sbError.append(", ").append("serie: ").append(pRedSol.getSna()).append(", ");
            sbError.append("inicio: ").append(pRedSol.getNumInicio()).append(" ya no pertenece al Solicitante");
            checkCancelacion.setMensajeError(sbError.toString());
            checkCancelacion.setCancelacionPosible(false);
        }

        return checkCancelacion;
    }

    @Override
    @TransactionAttribute(TransactionAttributeType.REQUIRED)
    public PeticionCancelacion cancelSolicitudRedistribucion(SolicitudRedistribucionNng pSolicitud) throws Exception {

        // Cargamos las redistribuciones de la solicitud y comprobamos que se puedan cancelar.
        SolicitudRedistribucionNng solicitud = this.getSolicitudRedistribucionEagerLoad(pSolicitud);
        List<String> avisosCancelacion = new ArrayList<String>(solicitud.getRedistribucionesSolicitadas().size());
        boolean isCancelacionPosible = true;
        for (RedistribucionSolicitadaNng redSol : solicitud.getRedistribucionesSolicitadas()) {
            PeticionCancelacion checkCancelacionCes = this.checkCancelRedistribucion(redSol);
            if (!checkCancelacionCes.isCancelacionPosible()) {
                avisosCancelacion.add(checkCancelacionCes.getMensajeError());
            }
            isCancelacionPosible = isCancelacionPosible && checkCancelacionCes.isCancelacionPosible();
        }

        PeticionCancelacion checkCancelacion = new PeticionCancelacion();
        if (isCancelacionPosible) {
            for (RedistribucionSolicitadaNng redSol : solicitud.getRedistribucionesSolicitadas()) {
                this.cancelRedistribucion(redSol, false);
            }

            // Cambiamos el status de la Solicitud
            EstadoSolicitud statusSolCancelada = new EstadoSolicitud();
            statusSolCancelada.setCodigo(EstadoSolicitud.SOLICITUD_CANCELADA);
            solicitud.setEstadoSolicitud(statusSolCancelada);
            this.saveSolicitudRedistribucion(solicitud);

            // Cancelacion efectudada
            checkCancelacion.setCancelacionPosible(true);
        } else {
            StringBuffer sbAvisos = new StringBuffer();
            for (String aviso : avisosCancelacion) {
                sbAvisos.append(aviso).append("<br>");
            }
            checkCancelacion.setCancelacionPosible(false);
            checkCancelacion.setMensajeError(sbAvisos.toString());
        }

        return checkCancelacion;
    }

    @Override
    public boolean isSolicitudWithRangos(Solicitud solicitud) {
        return solicitudDao.isSolicitudWithRangos(solicitud);
    }

    @Override
    @TransactionAttribute(TransactionAttributeType.REQUIRED)
    public SolicitudLineasActivasNng saveSolicitudLineasActivas(SolicitudLineasActivasNng solicitud) {
        return solicitudLinActNngDao.saveSolicitudLineasActivas(solicitud);
    }

    @Override
    public List<NumeracionAsignadaNng> findAllNumeracionAsignadaBySolicitud(SolicitudAsignacionNng solicitud) {
        return numeracionAsignadaNngDao.findAllNumeracionAsignadaBySolicitud(solicitud);
    }
    
    @Override
    public List<NumeracionAsignadaNngBloque> findAllNumeracionAsignadaBySolicitudBloque(SolicitudAsignacionBloqueNng solicitud) {
        return numeracionAsignadaNngBloqueDao.findAllNumeracionAsignadaBySolicitud(solicitud);
    }
    
    @Override
    public SolicitudReportesUtilNng getSolicitudReportesUtilNngById(BigDecimal pConsecutivo) {
        return solicitudReportesUtilNngDao.getSolicitudReportesNngUtilById(pConsecutivo);
    }
    
    @Override
    public SolicitudRuProvistaNng getSolicitudRuProvistaNngById(BigDecimal pConsecutivo) {
        return solicitudReportesRuProvistaNngDao.getSolicitudRuProvistaNngById(pConsecutivo);
    }
    
    @Override
    @TransactionAttribute(TransactionAttributeType.NOT_SUPPORTED)
    public List<SolicitudProvistaNng> findAllSolicitudesReportesUtilizacion(FiltroReportesUtilizacion pFiltrosSolicitud) {
        return solicitudReportesProvistaNngDao.findAllSolicitudesReportesUtilizacion(pFiltrosSolicitud);
    }

    @Override
    @TransactionAttribute(TransactionAttributeType.NOT_SUPPORTED)
    public  int findAllSolicitudesReportesUtilizacionCount(FiltroReportesUtilizacion pFiltrosSolicitud) {
        return solicitudReportesProvistaNngDao.findAllSolicitudesReportesUtilizacionCount(pFiltrosSolicitud);
    }
    
    @Override
    @TransactionAttribute(TransactionAttributeType.REQUIRED)
    public SolicitudProvistaNng getSolicitudReporteUtilEagerLoad(SolicitudProvistaNng pSolicitud) {
        return solicitudReportesProvistaNngDao.getSolicitudReporteUtilEagerLoad(pSolicitud);
    }
    
    @Override
    @TransactionAttribute(TransactionAttributeType.REQUIRED)
    public SolicitudRuProvistaNng getSolicitudReporteUtilProvistaEagerLoad(SolicitudRuProvistaNng pSolicitud){
        return solicitudReportesRuProvistaNngDao.getSolicitudReporteUtilProvistaEagerLoad(pSolicitud);
    }
    
    @Override
    @TransactionAttribute(TransactionAttributeType.NOT_SUPPORTED)
    public List<SolicitudReportesUtilNng> findAllSolicitudesReportesUtilizacionBloque(FiltroReportesUtilizacion pFiltrosSolicitud) {
        return solicitudReportesUtilNngDao.findAllSolicitudesReportesUtilizacionBloque(pFiltrosSolicitud);
    }

    @Override
    @TransactionAttribute(TransactionAttributeType.NOT_SUPPORTED)
    public  int findAllSolicitudesReportesUtilizacionBloqueCount(FiltroReportesUtilizacion pFiltrosSolicitud) {
        return solicitudReportesUtilNngDao.findAllSolicitudesReportesUtilizacionBloqueCount(pFiltrosSolicitud);
    }
    
    @Override
    @TransactionAttribute(TransactionAttributeType.REQUIRED)
    public  SolicitudReportesUtilNng getSolicitudReporteUtilBloqueEagerLoad(SolicitudReportesUtilNng pSolicitud){
        return solicitudReportesUtilNngDao.getSolicitudReporteUtilBloqueEagerLoad(pSolicitud);
    }
    
    @Override
    @TransactionAttribute(TransactionAttributeType.REQUIRED)
    public  SolicitudReportesUtilNng saveSolicitudRuBloque(SolicitudReportesUtilNng pSolicitud)throws Exception {
        return solicitudReportesUtilNngDao.saveOrUpdate(pSolicitud);
    }
    
    
    @Override
    @TransactionAttribute(TransactionAttributeType.NOT_SUPPORTED)
    public List<SolicitudRuEspecificosNng> findAllSolicitudesReportesUtilizacionEspecificos(FiltroReportesUtilizacion pFiltrosSolicitud) {
        return solicitudReportesRuEspecificosNngDao.findAllSolicitudesReportesUtilizacionEspecificos(pFiltrosSolicitud);
    }

    @Override
    @TransactionAttribute(TransactionAttributeType.NOT_SUPPORTED)
    public  int findAllSolicitudesReportesUtilizacionEspecificosCount(FiltroReportesUtilizacion pFiltrosSolicitud) {
        return solicitudReportesRuEspecificosNngDao.findAllSolicitudesReportesUtilizacionEspecificosCount(pFiltrosSolicitud);
    }
    
    @Override
    @TransactionAttribute(TransactionAttributeType.REQUIRED)
    public  SolicitudRuEspecificosNng getSolicitudReporteUtilEspecificoEagerLoad(SolicitudRuEspecificosNng pSolicitud){
        return solicitudReportesRuEspecificosNngDao.getSolicitudReporteUtilEspecificoEagerLoad(pSolicitud);
    }
    
    @Override
    public boolean existeRangoSerieNng(BigDecimal pClaveServicio, BigDecimal pSna,String pNumInicial, Proveedor pAsignatario) {
        return seriesNngService.existeRangoSerieNng(pClaveServicio, pSna, pNumInicial, pAsignatario);
    }


    @Override
    public RangoSerieNng getRangoSerieNng(BigDecimal pClaveServicio, BigDecimal pSna, String pNumInicial, Proveedor pAsignatario) throws Exception {
        return seriesNngService.getRangoSerieNng(pClaveServicio, pSna, pNumInicial, pAsignatario);
    }

    @Override
    public List<SolicitudIntegracionCIR> findAllSolicitudesIntegraBloque(FiltroBusquedaSolicitudes pFiltrosSolicitud) throws Exception {
        return solicitudIntegracionCIRDao.findAllSolicitudesIntegraBloque(pFiltrosSolicitud);
    }

    @Override
    public Integer findAllSolicitudesIntegraBloqueCount(FiltroBusquedaSolicitudes pFiltrosSolicitud) throws Exception {
        return solicitudIntegracionCIRDao.findAllSolicitudesIntegraBloqueCount(pFiltrosSolicitud);
    }
    
    @Override
    public List<SolicitudIntegracionCIR> findAllSolicitudesIntegraEspecifica(FiltroBusquedaSolicitudes filtros) throws Exception{
    	return solicitudIntegracionCIRDao.findAllSolicitudesIntegraBloque(filtros);
    }

    @Override
    public Integer findAllSolicitudesIntegraEspecíficaCount(FiltroBusquedaSolicitudes filtros) throws Exception{
    	return solicitudIntegracionCIRDao.findAllSolicitudesIntegraBloqueCount(filtros);
    }
    
    @Override
    @TransactionAttribute(TransactionAttributeType.REQUIRED)
    public SolicitudIntegracionCIR saveSolicitudCambioIdoBloque(SolicitudIntegracionCIR solicitud) throws Exception{ 
        return solicitudIntegracionCIRDao.saveOrUpdate(solicitud);
    }
    
    @Override
    @TransactionAttribute(TransactionAttributeType.REQUIRED)
    public SolicitudIntegracionCIR saveSolicitudCIR(SolicitudIntegracionCIR solicitud) throws Exception{ 
        return solicitudIntegracionCIRDao.saveOrUpdate(solicitud);
    }
    @Override
	public IntegracionCIRSolicitadosNng getIntegracionSolicitadaById(BigDecimal id) throws Exception {
		return integracionSolicitadaDao.getIntegracionSolicitadaById(id);
	}
	

    @Override
    public SolicitudIntegracionCIR getSolicitudCambioIdoBloqueEagerLoad(SolicitudIntegracionCIR pSolicitud) throws Exception{
        return solicitudIntegracionCIRDao.getSolicitudCambioIdoBloqueEagerLoad(pSolicitud);
    }
    
    @Override
    @TransactionAttribute(TransactionAttributeType.REQUIRED)
    public List<IntegracionCIRSolicitadosNng> saveIntegracionesSolicitadas(List<IntegracionCIRSolicitadosNng> listaIntegracionesSolicitadas) throws Exception{ 
    	List<IntegracionCIRSolicitadosNng> integracionesGuardadas = new ArrayList<IntegracionCIRSolicitadosNng>();
    	for (IntegracionCIRSolicitadosNng integracionSolicitada : listaIntegracionesSolicitadas) {
    		integracionesGuardadas.add(integracionSolicitadaDao.saveOrUpdate(integracionSolicitada));
        } 
    	return integracionesGuardadas;
    }
    
    @Override
    @TransactionAttribute(TransactionAttributeType.REQUIRED)
    public IntegracionCIRSolicitadosNng  saveIntegracionSolicitada(IntegracionCIRSolicitadosNng integracion) throws Exception{ 
    		return integracionSolicitadaDao.saveOrUpdate(integracion);
       
    }
    
    @Override
    public List<IntegracionCIRSolicitadosNng> findIntegracionesSolicitadasBySolicitud(BigDecimal idSolicitud ) throws Exception{
        return integracionSolicitadaDao.findAllIntegracionesSolicitadasBySolicitud(idSolicitud);
    }
    
    @Override
    @TransactionAttribute(TransactionAttributeType.REQUIRED)
    public PeticionCancelacion eliminaIntegracionSolicitadaNng(IntegracionCIRSolicitadosNng integracion) throws Exception{
    	PeticionCancelacion checkCancelacion = new PeticionCancelacion();
        checkCancelacion.setCancelacionPosible(true);

            // Estado Cancelada para la integración solicitada. Se actualiza al guardar la solicitud.
            EstatusIntegracionNngCIR estatusIntegracion = new EstatusIntegracionNngCIR();
            estatusIntegracion.setIdEstatusIntegracion(EstatusIntegracionNngCIR.CANCELADO);
            integracion.setEstatusIntegracion(estatusIntegracion);
            integracionSolicitadaDao.saveOrUpdate(integracion);
        return checkCancelacion;
    }

    @Override
    @TransactionAttribute(TransactionAttributeType.REQUIRED)
    public String cancelarSolicitudCambioRedEspNng(BigDecimal idSolicitud) throws Exception {

    	StringBuffer sbMensajeError = new StringBuffer();

    	//1.- Buscamos el registro completo en la BD (junto con sus numeraciones solicitadas)
    	SolicitudIntegracionCIRRedEspNng solicitudCambioRedEspNng = cambioConcesionarioRedEspSolicitadoDAO.getSolicitudCambioConRedEspNngById(idSolicitud);

    	//2.- Revisamos cada una de las numeraciones solicitadas para ver si se pueden cancelar
    	for (IntegracionCIRSolicitadosRedEspNng numeracion: solicitudCambioRedEspNng.getIntegracionCIRSolicitadosRedEspNng()) {
    		
    		if (numeracion.getEstatus().getCodigo().equals(EstadoRedistribucionSolicitada.REDISTRIBUIDO)) {
				sbMensajeError.append("No es posible cancelar la solicitud debido a que la numeración de ");
				sbMensajeError.append("CLAVE: ").append(numeracion.getIdClaveServicio()).append(" ");
				sbMensajeError.append("SNA: ").append(numeracion.getSna()).append(" ");
				sbMensajeError.append("Numeración inicial: ").append(numeracion.getNumInicio()).append(" ");
				sbMensajeError.append("Numeración final: ").append(numeracion.getNumFinal()).append(" ");
				sbMensajeError.append(" ya fue procesada.");
				break;
			}
    	}

    	//3.- Si hubo un error regresamos ya el mensaje
		if (!sbMensajeError.toString().isEmpty()) {
			return sbMensajeError.toString();
		}

		//4.- Actualizamos las numeraciones solicitadas para cancelar
		for (IntegracionCIRSolicitadosRedEspNng numeracion: solicitudCambioRedEspNng.getIntegracionCIRSolicitadosRedEspNng()) {

			//Cambiamos el estado a cancelada
			EstadoRedistribucionSolicitada statusCancelada = new EstadoRedistribucionSolicitada();
			statusCancelada.setCodigo(EstadoRedistribucionSolicitada.CANCELADO);
			numeracion.setEstatus(statusCancelada);
			
			//Registramos en la bitácora ese movimiento
            StringBuilder sbBitacora = new StringBuilder();
            sbBitacora.append("Cancelada cambio Red Nng ");
            bitacoraService.add(solicitudCambioRedEspNng, sbBitacora.toString());
		}

		//5.- Cambiamos el estatus de la solicitud
		EstadoSolicitud estatusCancelada = new EstadoSolicitud();
		estatusCancelada.setCodigo(EstadoSolicitud.SOLICITUD_CANCELADA);
		solicitudCambioRedEspNng.setEstadoSolicitud(estatusCancelada);

		cambioConcesionarioRedEspSolicitadoDAO.saveOrUpdate(solicitudCambioRedEspNng);

    	return "";
    }

    @Override
    public PeticionCancelacion cancelRedistribucion(IntegracionCIRSolicitadosRedEspNng pRedSol, boolean pUseCheck)
            throws Exception {

    	List<RangoSerieNng> rangosEliminar = new ArrayList<RangoSerieNng>();

        // Para cancelaciones de solicitudes completas el check se hace en el método cancelSolicitudRedistribucion.
        // En el caso de querer cancelar solamente una RedistribucionSolicitadaNg y no el trámite entonces sí es
        // necesario validar.
        PeticionCancelacion checkCancelacion = null;
        if (pUseCheck) {
            // Comprobamos si la cancelación es posible
            checkCancelacion = this.checkCancelacionRedistribucion(pRedSol);
        } else {
            checkCancelacion = new PeticionCancelacion();
            checkCancelacion.setCancelacionPosible(true);
        }

        if (checkCancelacion.isCancelacionPosible()) {
            // El rango redistribuido existe o no se hubieran pasado las validaciones
            RangoSerieNng rangoRedist = seriesNngService.getRangoSerieNng(
                    pRedSol.getIdClaveServicio(), pRedSol.getSna(), pRedSol.getNumInicio(), pRedSol.getProveedorSolicitante());


            // El rango se redistribuyó sin fraccionamiento. Reestablecemos la información
            // original del rango. En el método cancelSolicitudRedistribucion() se comprueba
            // que el rango existe.
            if (pRedSol.getNumeracionesRedistribuidas().isEmpty()) {
                // Las numeraciones redistribuidas se agregan directamente a la solicitud, no a la redistribución
                // solicitada. Si no se ha hecho un getSolicitudXXXEagerLoad previamente la lista de numeraciones
                // redistribuidas de las redistribuciones solicitadas estará vacía. Se da el caso, por ejemplo, al
                // generar una redistribución nueva, ir a la pantalla de oficios, volver a atrás y cancelar la
                // redistribución.
                List<IntegracionCIRRedistribuidosRedEspNg> numeracionesRedis = integracionCIRRedistRedEspDAO
                        .getNumeracionRedistribuidaById(rangoRedist.getSolicitud().getId());
                
                pRedSol.getNumeracionesRedistribuidas().addAll(numeracionesRedis);
            }

            // Solamente existe una NumeracionRedistribuida por RedistribucionSolicitadaNg con
            // la información original del Rango antes de la redistribución.
            IntegracionCIRRedistribuidosRedEspNg numRed = pRedSol.getNumeracionesRedistribuidas().get(0);
            rangoRedist.setAsignatario(numRed.getAsignatario());
            rangoRedist.setConcesionario(numRed.getConcesionarioAnterior());
            rangoRedist.setCodigoPstConcesionario(numRed.getCodigoConcesionario());

            // Reestablecemos la solicitud anterior que tuviese el rango
            Solicitud solicitudAnterior = new Solicitud();
            solicitudAnterior.setId(pRedSol.getConsecutivoAsignacion());
            rangoRedist.setSolicitud(solicitudAnterior);

            seriesNngService.saveRangoSerie(rangoRedist);
            bitacoraService.add("Rango reestablecido: " + rangoRedist.toString());
        }

        // Si todo ha ido bien actualizamos el estado de la redistribución solicitada.
        if (checkCancelacion.isCancelacionPosible()) {

            // Rangos de fracciones que se han reestablecido
            for (RangoSerieNng rango : rangosEliminar) {
            	seriesNngService.removeRangoSerie(rango);
                bitacoraService.add("Rango/Fracción descartada: " + rango.toString());
            }

            EstadoRedistribucionSolicitada ers = new EstadoRedistribucionSolicitada();
            ers.setCodigo(EstadoRedistribucionSolicitada.CANCELADO);
            pRedSol.setEstatus(ers);

            // Se hace un Cascade.ALL sobre la solicitud, por lo que los cambios se aplican
            // al guardar la solicitud. No es necesario guardar la Redistribución solicitada.
            // pRedSol = this.saveRedistribucionSolicitada(pRedSol);
        }

        return checkCancelacion;
    }

    /**
     * Comprueba si es posible realizar la cancelación de un trámite de Redistribución.
     * @param pRedSol Información de la RedistribucionSolicitadaNg
     * @return PeticionCancelacion con la información del chequeo.
     * @throws Exception en caso de error.
     */
    private PeticionCancelacion checkCancelacionRedistribucion(IntegracionCIRSolicitadosRedEspNng pRedSol) throws Exception {
        // Para cancelar una RedistribucionSolicitadaNg comprobamos:
        // 1.- Que la numeración redistribuida siga existiendo
        // 2.- Que la numeración redistribuida no haya tenido un trámite posterior
        // 3.- Si existe fraccionamiento, que las fracciones sigan existiendo
        // 4.- Si existe fraccionamiento, que las fracciones no hayan tenido un trámite posterior
        // 5.- Que exista el consecutivo de la solicitud anterior del rango.
        PeticionCancelacion checkCancelacion = new PeticionCancelacion();
        checkCancelacion.setCancelacionPosible(true);

        if (seriesNngService.existeRangoSerieNng(
                pRedSol.getIdClaveServicio(), pRedSol.getSna(), pRedSol.getNumInicio(), pRedSol.getProveedorSolicitante())) {

            // Rango Redistribuido
            RangoSerieNng rangoRedist = seriesNngService.getRangoSerie(
                    pRedSol.getIdClaveServicio(), pRedSol.getSna(), pRedSol.getNumInicio(), pRedSol.getProveedorSolicitante());

            if (rangoRedist.getSolicitud().getId().intValue() != pRedSol.getSolicitudIntegracionRedEspNng().getId()
                    .intValue()) {
                StringBuffer sbMensaje = new StringBuffer();
                sbMensaje.append("El trámite ").append(rangoRedist.getSolicitud().getId());
                sbMensaje.append(" es posterior a la redistribución y afecta a la misma numeración.");
                checkCancelacion.setMensajeError(sbMensaje.toString());
                checkCancelacion.setCancelacionPosible(false);
            } else {
                // Comprobamos que exista el Consecutivo de la Solicitud que creó el rango para poder reasignárselo.
                // Es necesario comprobarlo ya que puede haber rangos mal migrados que no dispongan de ese dato y
                // fallaría la cancelación
                if (pRedSol.getConsecutivoAsignacion() == null) {
                    StringBuffer sbError = new StringBuffer();
                    sbError.append("La siguiente numeración redistribuida no dispone ");
                    sbError.append("de información del trámite de asignación que la generó: ").append(rangoRedist);
                    checkCancelacion.setMensajeError(sbError.toString());
                    checkCancelacion.setCancelacionPosible(false);
                }
            }
        } else {
            // El rango redistribuido ya no pertence al Solicitante.
            StringBuffer sbError = new StringBuffer();
            sbError.append("El rango redistribuido con clave serie: ").append(pRedSol.getIdClaveServicio());
            sbError.append(", ").append("serie: ").append(pRedSol.getSna()).append(", ");
            sbError.append("inicio: ").append(pRedSol.getNumInicio()).append(" ya no pertenece al Solicitante");
            checkCancelacion.setMensajeError(sbError.toString());
            checkCancelacion.setCancelacionPosible(false);
        }

        return checkCancelacion;
    }

    @Override
    @TransactionAttribute(TransactionAttributeType.REQUIRED)
    public SolicitudIntegracionCIRRedEspNng applyRedistribucionesSolicitadasYActualizaEstatusSolicitud(
    		SolicitudIntegracionCIRRedEspNng pSolicitud) throws Exception {

    	//Aplicamos las redistribuciones
    	pSolicitud = this.applyRedistribucionesSolicitadas(pSolicitud);

        //Si está en tramite la solicitud actualizamos el estatus
        if (pSolicitud.getEstadoSolicitud().getCodigo().equals(EstadoSolicitud.SOLICITUD_EN_TRAMITE)) {
            
        	// Estatus terminada
            EstadoSolicitud es = new EstadoSolicitud();
            es.setCodigo(EstadoSolicitud.SOLICITUD_TERMINADA);
            es.setDescripcion(EstadoSolicitud.SOLICITUD_TERMINADA_STR);
            pSolicitud.setEstadoSolicitud(es);

            // Fecha de asignacion/redistribucion
            pSolicitud.setFechaAsignacion(new Date());
            
            pSolicitud = cambioConcesionarioRedEspSolicitadoDAO.saveOrUpdate(pSolicitud);
        }

        return pSolicitud;
    }

    @Override
    @TransactionAttribute(TransactionAttributeType.REQUIRED)
    public SolicitudIntegracionCIRRedEspNng applyRedistribucionesSolicitadas(SolicitudIntegracionCIRRedEspNng pSolicitud) throws Exception {

    	// Estado Redistribuido
    	EstadoRedistribucionSolicitada ers = new EstadoRedistribucionSolicitada();
        ers.setCodigo(EstadoRedistribucionSolicitada.REDISTRIBUIDO);
        ers.setDescripcion(EstadoRedistribucionSolicitada.REDISTRIBUIDO_STR);

        // Estado Programado
        EstadoRedistribucionSolicitada ersP = new EstadoRedistribucionSolicitada();
        ersP.setCodigo(EstadoRedistribucionSolicitada.PROGRAMADO);
        ersP.setDescripcion(EstadoRedistribucionSolicitada.PROGRAMADO_STR);

        for (IntegracionCIRSolicitadosRedEspNng redSol : pSolicitud.getIntegracionCIRSolicitadosRedEspNng()) {

        	//Solo se procesan los tipos de cambio pendientes
            if (!redSol.getEstatus().getCodigo().equals(EstadoRedistribucionSolicitada.PENDIENTE)) {
            	continue;	
            }
            	
        	//1.- Revisamos que registros van a ser programados y cuales redistribuidos
        	SimpleDateFormat sdf = new SimpleDateFormat("dd-MM-yyyy");
        	Date fechaActual = sdf.parse(sdf.format(new Date()));
            Date fechaImp = sdf.parse(sdf.format(redSol.getFechaImplementacion()));
            int respFechas = fechaActual.compareTo(fechaImp);

            if (respFechas < 0) { // PROGRAMADO

            	//2.- Actualizamos el estado de NNG_INTEGRACION_CIR_SOLICITADOS_RED_ESP
                redSol.setEstatus(ersP);
                
                //3.- Actualizamos el estado del RANGO_SERIE a RESERVADO
                String numInicioAux = "";
                boolean existeRangoAux = false;

                numInicioAux = redSol.getNumInicio();
                existeRangoAux = seriesNngService.existeRangoSerieNng(
                        redSol.getIdClaveServicio(), redSol.getSna(), numInicioAux,
                        redSol.getProveedorSolicitante());

                if (!existeRangoAux) {
                    numInicioAux = String.valueOf(redSol.getNumInicioAsInt());
                    existeRangoAux = seriesNngService.existeRangoSerieNng(
                            redSol.getIdClaveServicio(), redSol.getSna(), numInicioAux,
                            redSol.getProveedorSolicitante());
                }
                
                RangoSerieNng rangoCompleto = seriesNngService.getRangoSerie(
                        redSol.getIdClaveServicio(), redSol.getSna(), numInicioAux, redSol.getProveedorSolicitante());
                
                EstadoRango estatusReservado = new EstadoRango();
                estatusReservado.setCodigo(EstadoRango.PROGRAMADO);
                rangoCompleto.setEstatus(estatusReservado);
                
                seriesNngService.saveRangoSerie(rangoCompleto);

            } else if (respFechas >= 0) { // IMPLEMENTADO

            	//2.- Actualizamos el estado
            	redSol.setEstatus(ers);
            	
            	//3.- Generamos los registros de NNG_INTEGRACION_CIR_SOLICITADOS_RED_ESP (Diferenciamos entre fracciones y rangos completos)
            	//NOTA: Al mismo tiempo se esta actualizando el RANGO_SERIE_NNG (Así lo tienen desde la primera versión)

                // Si es un rango completo basta con actualizar los campos. Se comprueba que el rango
                // exista y tenga el estatus correcto antes de pasar a redistribuir.
                String numInicioAux = "";
                boolean existeRangoAux = false;

                numInicioAux = redSol.getNumInicio();
                existeRangoAux = seriesNngService.existeRangoSerieNng(
                        redSol.getIdClaveServicio(), redSol.getSna(), numInicioAux,
                        redSol.getProveedorSolicitante());

                if (!existeRangoAux) {
                    numInicioAux = String.valueOf(redSol.getNumInicioAsInt());
                    existeRangoAux = seriesNngService.existeRangoSerieNng(
                            redSol.getIdClaveServicio(), redSol.getSna(), numInicioAux,
                            redSol.getProveedorSolicitante());
                }

                RangoSerieNng rangoCompleto = seriesNngService.getRangoSerie(
                        redSol.getIdClaveServicio(), redSol.getSna(), numInicioAux, redSol.getProveedorSolicitante());

                pSolicitud.addNumeracionRedistribuida(seriesNngService.redistribuirRangoNng(rangoCompleto, redSol));
            }
        }

        return cambioConcesionarioRedEspSolicitadoDAO.saveOrUpdate(pSolicitud);
    }

    @Override
    @TransactionAttribute(TransactionAttributeType.REQUIRED)
    public String cancelarSolicitudClaveServicio(BigDecimal idSolicitud) throws Exception {

    	//1.- Buscamos el registro completo en la BD (junto con sus numeraciones solicitadas)
    	SolicitudClaveServicioNng solicitud = new SolicitudClaveServicioNng();
    	solicitud.setId(idSolicitud);
    	SolicitudClaveServicioNng solicitudClaveServicio = solicitudClaveServicioNngDao.getSolicitudClaveServicioEagerLoad(solicitud);

		//2.- Actualizamos la clave a inactiva
		//Cambiamos el estado a inactivo
		Estatus estatusClave = new Estatus();
		estatusClave.setCdg(Estatus.INACTIVO);
		solicitudClaveServicio.getClaveSolicitada().setEstatus(estatusClave);
			
		//Registramos en la bitácora ese movimiento
        StringBuilder sbBitacora = new StringBuilder();
        sbBitacora.append("Cancelada cambio Red Nng ");
        bitacoraService.add(solicitudClaveServicio, sbBitacora.toString());

		//3.- Cambiamos el estatus de la solicitud
		EstadoSolicitud estatusCancelada = new EstadoSolicitud();
		estatusCancelada.setCodigo(EstadoSolicitud.SOLICITUD_CANCELADA);
		solicitudClaveServicio.setEstadoSolicitud(estatusCancelada);

		solicitudClaveServicioNngDao.saveOrUpdate(solicitudClaveServicio);

    	return "";
    }

    @Override
    @TransactionAttribute(TransactionAttributeType.REQUIRED)
    public PeticionCancelacion cancelRedistribucion(IntegracionCIRSolicitadosRedBloNng pRedSol, boolean pUseCheck)
            throws Exception {

        List<RangoSerieNng> rangosEliminar = new ArrayList<RangoSerieNng>();

        // Para cancelaciones de solicitudes completas el check se hace en el matodo cancelSolicitudRedistribucion.
        // En el caso de querer cancelar solamente una RedistribucionSolicitadaNng y no el tramite entonces si es
        // necesario validar.
        PeticionCancelacion checkCancelacion = null;
        if (pUseCheck) {
            // Comprobamos si la cancelacion es posible
            checkCancelacion = this.checkCancelRedistribucion(pRedSol);
        } else {
            checkCancelacion = new PeticionCancelacion();
            checkCancelacion.setCancelacionPosible(true);
        }

        if (checkCancelacion.isCancelacionPosible()) {
            // El rango redistribuido existe o no se hubieran pasado las validaciones
            RangoSerieNng rangoRedist = seriesNngService.getRangoSerie(
                    pRedSol.getIdClaveServicio(),
                    pRedSol.getSna(),
                    pRedSol.getNumInicio(),
                    pRedSol.getProveedorSolicitante());

            // Recomponemos el fraccionamiento del rango si existia.
            boolean rangoFraccionado = pRedSol.getFraccionamientoRango().equals("S");

            if (rangoFraccionado) {
                // Recomponemos el fraccionamiento. En el matodo cancelSolicitudRedistribucion() se comprueba
                // que existan los rangos del fraccionamiento.
                RangoSerieNng rangoOriginal = seriesNngService.getRangoSerieOriginalByFraccion(
                        rangoRedist, pRedSol.getSolicitudIntegracionRedBloNng().getId(),
                        pRedSol.getProveedorSolicitante());

                // Eliminamos el rango anterior al ser parte de la fraccion
                if (rangoRedist.getNumInicioAsInt() != rangoOriginal.getNumInicioAsInt()) {
                    RangoSerieNng rangoAnterior = seriesNngService.getRangoSerie(
                            rangoOriginal.getClaveServicio().getCodigo(),
                            rangoOriginal.getSerie().getId().getSna(),
                            rangoOriginal.getNumInicio(), rangoOriginal.getAsignatario());

                    rangosEliminar.add(rangoAnterior);
                }

                // Eliminamos el rango posterior al ser parte de la fraccion
                if (rangoRedist.getNumFinalAsInt() != rangoOriginal.getNumFinalAsInt()) {
                    // Inicio del Rango Posterior
                    String numInicialRPost = StringUtils.leftPad(
                            String.valueOf((rangoRedist.getNumFinalAsInt() + 1)), 4, '0');

                    RangoSerieNng rangoPosterior = seriesNngService.getRangoSerie(
                            rangoOriginal.getClaveServicio().getCodigo(),
                            rangoOriginal.getSerie().getId().getSna(),
                            numInicialRPost, rangoOriginal.getAsignatario());

                    rangosEliminar.add(rangoPosterior);
                }

                // Solicitud Anterior
                Solicitud solicitudAnterior = new Solicitud();
                solicitudAnterior.setId(pRedSol.getConsecutivoAsignacion());
                rangoOriginal.setSolicitud(solicitudAnterior);

                seriesNngService.saveRangoSerie(rangoOriginal);
                bitacoraService.add("Rango reestablecido: " + rangoOriginal.toString());

                // Eliminamos el rango redistribuido
                rangosEliminar.add(rangoRedist);

            } else {
                // El rango se redistribuyo sin fraccionamiento. Reestablecemos la informacion
                // original del rango. En el matodo cancelSolicitudRedistribucion() se comprueba
                // que el rango existe.

                // Filtros para recuperar el estado anterior del rango. Buscamos el movimiento anterior
                // al creado por la redistribucion.
                FiltroBusquedaHistoricoRangos filtros = new FiltroBusquedaHistoricoRangos();
                filtros.setUsarPaginacion(true);
                filtros.setNumeroPagina(0);
                filtros.setResultadosPagina(5);
                filtros.setIdClaveServicio(pRedSol.getIdClaveServicio());
                filtros.setSna(pRedSol.getSna());
                filtros.setNumInicio(pRedSol.getNumInicio());
                filtros.setNumFinal(pRedSol.getNumFinal());
                filtros.setIdSolicitudDistinct(pRedSol.getSolicitudIntegracionRedBloNng().getId());
                filtros.setIdPstAsignatario(pRedSol.getProveedorSolicitante().getId());
                filtros.setFechaHistoricoHasta(pRedSol.getSolicitudIntegracionRedBloNng().getFechaAsignacion());
                filtros.setOrderType(FiltroBusquedaHistoricoRangos.ORDEN_DESC);

                // En el matodo check se comprueba que existan movimientos para poder cancelar.
                List<HistoricoRangoSerieNng> listaMovs = seriesNngService.findAllHistoricActionsFromRangos(filtros);

                // La lista viene ordenada por ID's DESC. El primer elemento de la lista se corresponde con el
                // ultimo movimiento del rango afectado antes de la redistribucion, por lo que tiene los valores
                // exactos para devolver el rango al estado inmediatamente anterior.
                HistoricoRangoSerieNng hrsnng = listaMovs.get(0);

                if (hrsnng.getIdPstConcesionario() != null) {
                    rangoRedist.setConcesionario(proveedoresService.getProveedorById(hrsnng.getIdPstConcesionario()));
                } else {
                    rangoRedist.setConcesionario(null);
                }

                if (hrsnng.getIdPstArrendatario() != null) {
                    rangoRedist.setArrendatario(proveedoresService.getProveedorById(hrsnng.getIdPstArrendatario()));
                } else {
                    rangoRedist.setArrendatario(null);
                }

                rangoRedist.setCliente(hrsnng.getCliente());
                rangoRedist.setNumInicio(hrsnng.getNumInicio());
                rangoRedist.setNumFinal(hrsnng.getNumFinal());

                // Reestablecemos la solicitud anterior que tuviese el rango
                Solicitud solicitudAnterior = new Solicitud();
                solicitudAnterior.setId(pRedSol.getConsecutivoAsignacion());
                rangoRedist.setSolicitud(solicitudAnterior);

                seriesNngService.saveRangoSerie(rangoRedist);
                bitacoraService.add("Rango reestablecido: " + rangoRedist.toString());

            }
        }

        // Si todo ha ido bien actualizamos el estado de la redistribucion solicitada.
        if (checkCancelacion.isCancelacionPosible()) {

            // Rangos de fracciones que se han reestablecido
            for (RangoSerieNng rango : rangosEliminar) {
                seriesNngService.removeRangoSerie(rango);
                bitacoraService.add("Rango/Fraccion descartada: " + rango.toString());
            }

            // Se hace un Cascade.ALL sobre la solicitud, por lo que los cambios se aplican
            // al guardar la solicitud.
            EstadoRedistribucionSolicitada ers = new EstadoRedistribucionSolicitada();
            ers.setCodigo(EstadoRedistribucionSolicitada.CANCELADO);
            pRedSol.setEstatus(ers);
        }

        return checkCancelacion;
    }

    
    /**
     * Comprueba si es posible realizar la cancelacion de un tramite de Redistribucion.
     * @param pRedSol Informacion de la RedistribucionSolicitadaNng
     * @return PeticionCancelacion con la informacion del chequeo.
     * @throws Exception en caso de error.
     */
    private PeticionCancelacion checkCancelRedistribucion(IntegracionCIRSolicitadosRedBloNng pRedSol) throws Exception {
        // Para cancelar una RedistribucionSolicitadaNng comprobamos:
        // 1.- Que la numeracion redistribuida siga existiendo
        // 2.- Que la numeracion redistribuida no haya tenido un tramite posterior
        // 3.- Si existe fraccionamiento, que las fracciones sigan existiendo
        // 4.- Si existe fraccionamiento, que las fracciones no hayan tenido un tramite posterior
        // 5.- Si no existe fraccionamiento, que existan movimientos en el historico de rangos.
        // 6.- Que exista el consecutivo de la solicitud anterior del rango.
        PeticionCancelacion checkCancelacion = new PeticionCancelacion();
        checkCancelacion.setCancelacionPosible(true);

        // Recuperamos el rango si sigue existiendo.
        RangoSerieNng rangoRedist = seriesNngService.getRangoSerie(
                pRedSol.getIdClaveServicio(),
                pRedSol.getSna(),
                pRedSol.getNumInicio(),
                pRedSol.getProveedorSolicitante());

        if (rangoRedist != null) {
            if (rangoRedist.getSolicitud().getId().intValue() != pRedSol.getSolicitudIntegracionRedBloNng().getId()
                    .intValue()) {
                StringBuffer sbMensaje = new StringBuffer();
                sbMensaje.append("El tramite ").append(rangoRedist.getSolicitud().getId());
                sbMensaje.append(" es posterior a la redistribucion y afecta a la misma numeracion.");
                checkCancelacion.setMensajeError(sbMensaje.toString());
                checkCancelacion.setCancelacionPosible(false);
            } else {
                // Comprobamos que exista el Consecutivo de la Solicitud que creo el rango para poder reasignarselo.
                // Es necesario comprobarlo ya que puede haber rangos mal migrados que no dispongan de ese dato y
                // fallaria la cancelacion
                if (rangoRedist.getConsecutivoAsignacion() == null) {
                    StringBuffer sbError = new StringBuffer();
                    sbError.append("La siguiente numeracion redistribuida no dispone ");
                    sbError.append("de informacion del tramite de asignacion que la genero: ").append(rangoRedist);
                    checkCancelacion.setMensajeError(sbError.toString());
                    checkCancelacion.setCancelacionPosible(false);
                } else {
                    // Recomponemos el fraccionamiento del rango si existia.
                    if (pRedSol.getFraccionamientoRango().equals("S")) {
                        RangoSerieNng rangoOriginal = seriesNngService.getRangoSerieOriginalByFraccion(
                                rangoRedist, pRedSol.getSolicitudIntegracionRedBloNng().getId(),
                                pRedSol.getProveedorSolicitante());

                        if (rangoOriginal != null) {
                            // Existe fraccionamiento sobre el rango cedido
                            if (rangoOriginal.getSolicitud().getId().intValue() != pRedSol.getSolicitudIntegracionRedBloNng()
                                    .getId().intValue()) {
                                StringBuffer sbMensaje = new StringBuffer();
                                sbMensaje.append("El tramite ").append(rangoOriginal.getSolicitud().getId());
                                sbMensaje.append(" es posterior a la redistribucion y afecta a la misma numeracion.");
                                checkCancelacion.setMensajeError(sbMensaje.toString());
                                checkCancelacion.setCancelacionPosible(false);
                            }
                        } else {
                            // Si el rangoOriginal es nulo significa que no se han encontrado las distintas
                            // fracciones del rango que se redistribuyo. Pueden hacerse liberado despues
                            // del tramite por lo que ya no es posibe cancelar el tramite.
                            StringBuffer sbError = new StringBuffer();
                            sbError.append("Las fracciones derivadas de la redistribucion del rango: ").append(
                                    rangoRedist);
                            sbError.append(" ya no se encuentran en la numeracion del Proveedor Solicitante.");
                            checkCancelacion.setMensajeError(sbError.toString());
                            checkCancelacion.setCancelacionPosible(false);
                        }
                    } else {
                        // Para rehacer una redistribucion de un rango no fraccionado usamos el historico de movimientos
                        // sobre rangos. Para ello, tenemos que comprobar que exista almenos un movimiento previo al
                        // realizado por la redistribucion.

                        // Filtros para recuperar el estado anterior del rango. Buscamos el movimiento anterior
                        // al creado por la redistribucion.
                        FiltroBusquedaHistoricoRangos filtros = new FiltroBusquedaHistoricoRangos();
                        filtros.setIdClaveServicio(pRedSol.getIdClaveServicio());
                        filtros.setSna(pRedSol.getSna());
                        filtros.setNumInicio(pRedSol.getNumInicio());
                        filtros.setNumFinal(pRedSol.getNumFinal());
                        filtros.setIdSolicitudDistinct(pRedSol.getSolicitudIntegracionRedBloNng().getId());
                        filtros.setIdPstAsignatario(pRedSol.getProveedorSolicitante().getId());
                        // Ha de existir fecha de asignacion ya que el tramite esta terminado.
                        filtros.setFechaHistoricoHasta(pRedSol.getSolicitudIntegracionRedBloNng().getFechaAsignacion());
                        int movsCount = seriesNngService.findAllHistoricActionsFromRangosCount(filtros);

                        // Para poder cancelar la redistribucion han de existir al menos el movimiento de asignacion del
                        // rango.
                        if (movsCount < 1) {
                            StringBuffer sbError = new StringBuffer();
                            sbError.append("El rango redistribuido con clave de servicio: ").append(
                                    pRedSol.getIdClaveServicio());
                            sbError.append(", ").append("serie: ").append(pRedSol.getSna()).append(", ");
                            sbError.append("inicio: ").append(pRedSol.getNumInicio())
                                    .append(" no tiene informacion de asignacion en el historico de movimientos.");
                            checkCancelacion.setMensajeError(sbError.toString());
                            checkCancelacion.setCancelacionPosible(false);
                        }
                    }
                }
            }
        } else {
            // El rango redistribuido ya no pertence al Solicitante.
            StringBuffer sbError = new StringBuffer();
            sbError.append("El rango redistribuido con clave de servicio: ").append(pRedSol.getIdClaveServicio());
            sbError.append(", ").append("serie: ").append(pRedSol.getSna()).append(", ");
            sbError.append("inicio: ").append(pRedSol.getNumInicio()).append(" ya no pertenece al Solicitante");
            checkCancelacion.setMensajeError(sbError.toString());
            checkCancelacion.setCancelacionPosible(false);
        }

        return checkCancelacion;
    }

    @Override
    @TransactionAttribute(TransactionAttributeType.REQUIRED)
    public SolicitudIntegracionCIRRedBloNng applyRedistribucionesSolicitadasYActualizaEstatusSolicitud(
    		SolicitudIntegracionCIRRedBloNng pSolicitud) throws Exception {

    	//Aplicamos las redistribuciones
    	pSolicitud = this.applyRedistribucionesSolicitadas(pSolicitud);

        //Si está en tramite la solicitud actualizamos el estatus
        if (pSolicitud.getEstadoSolicitud().getCodigo().equals(EstadoSolicitud.SOLICITUD_EN_TRAMITE)) {
            
        	// Estatus terminada
            EstadoSolicitud es = new EstadoSolicitud();
            es.setCodigo(EstadoSolicitud.SOLICITUD_TERMINADA);
            es.setDescripcion(EstadoSolicitud.SOLICITUD_TERMINADA_STR);
            pSolicitud.setEstadoSolicitud(es);

            // Fecha de asignacion/redistribucion
            pSolicitud.setFechaAsignacion(new Date());
            
            pSolicitud = cambioConcesionarioRedBloSolicitadoDAO.saveOrUpdate(pSolicitud);
        }

        return pSolicitud;
    }

    @Override
    @TransactionAttribute(TransactionAttributeType.REQUIRED)
    public SolicitudIntegracionCIRRedBloNng applyRedistribucionesSolicitadas(SolicitudIntegracionCIRRedBloNng pSolicitud) throws Exception {

    	// Estado Redistribuido
    	EstadoRedistribucionSolicitada ers = new EstadoRedistribucionSolicitada();
        ers.setCodigo(EstadoRedistribucionSolicitada.REDISTRIBUIDO);
        ers.setDescripcion(EstadoRedistribucionSolicitada.REDISTRIBUIDO_STR);

        // Estado Programado
        EstadoRedistribucionSolicitada ersP = new EstadoRedistribucionSolicitada();
        ersP.setCodigo(EstadoRedistribucionSolicitada.PROGRAMADO);
        ersP.setDescripcion(EstadoRedistribucionSolicitada.PROGRAMADO_STR);

        for (IntegracionCIRSolicitadosRedBloNng redSol : pSolicitud.getIntegracionCIRSolicitadosRedBloNng()) {

        	//Solo se procesan los tipos de cambio pendientes
            if (!redSol.getEstatus().getCodigo().equals(EstadoRedistribucionSolicitada.PENDIENTE)) {
            	continue;	
            }
            	
        	//1.- Revisamos que registros van a ser programados y cuales redistribuidos
        	SimpleDateFormat sdf = new SimpleDateFormat("dd-MM-yyyy");
        	Date fechaActual = sdf.parse(sdf.format(new Date()));
            Date fechaImp = sdf.parse(sdf.format(redSol.getFechaImplementacion()));
            int respFechas = fechaActual.compareTo(fechaImp);

            if (respFechas < 0) { // PROGRAMADO

            	//2.- Actualizamos el estado de NNG_INTEGRACION_CIR_SOLICITADOS_RED_ESP
                redSol.setEstatus(ersP);
                
                //3.- Actualizamos el estado del RANGO_SERIE a RESERVADO
                String numInicioAux = "";
                boolean existeRangoAux = false;

                numInicioAux = redSol.getNumInicio();
                existeRangoAux = seriesNngService.existeRangoSerieNng(
                        redSol.getIdClaveServicio(), redSol.getSna(), numInicioAux,
                        redSol.getProveedorSolicitante());

                if (!existeRangoAux) {
                    numInicioAux = String.valueOf(redSol.getNumInicioAsInt());
                    existeRangoAux = seriesNngService.existeRangoSerieNng(
                            redSol.getIdClaveServicio(), redSol.getSna(), numInicioAux,
                            redSol.getProveedorSolicitante());
                }
                
                RangoSerieNng rangoCompleto = seriesNngService.getRangoSerie(
                        redSol.getIdClaveServicio(), redSol.getSna(), numInicioAux, redSol.getProveedorSolicitante());
                
                EstadoRango estatusReservado = new EstadoRango();
                estatusReservado.setCodigo(EstadoRango.PROGRAMADO);
                rangoCompleto.setEstatus(estatusReservado);
                
                seriesNngService.saveRangoSerie(rangoCompleto);

            } else if (respFechas >= 0) { // IMPLEMENTADO

            	//2.- Actualizamos el estado
            	redSol.setEstatus(ers);
            	
            	//3.- Generamos los registros de NNG_INTEGRACION_CIR_SOLICITADOS_RED_BLO (Diferenciamos entre fracciones y rangos completos)
            	//NOTA: Al mismo tiempo se esta actualizando el RANGO_SERIE_NNG (Así lo tienen desde la primera versión)
            	if (redSol.getFraccionamientoRango().equals("S")) {

            		// Si se trata de una fracción hay que crearla.
                    pSolicitud.addNumeracionRedistribuida(seriesNngService.fraccionarRangoFromRedistribuciones(redSol));

            	} else {

            		// Si es un rango completo basta con actualizar los campos. Se comprueba que el rango
                    // exista y tenga el estatus correcto antes de pasar a redistribuir.
                    String numInicioAux = "";
                    boolean existeRangoAux = false;

                    numInicioAux = redSol.getNumInicio();
                    existeRangoAux = seriesNngService.existeRangoSerieNng(
                            redSol.getIdClaveServicio(), redSol.getSna(), numInicioAux,
                            redSol.getProveedorSolicitante());

                    if (!existeRangoAux) {
                        numInicioAux = String.valueOf(redSol.getNumInicioAsInt());
                        existeRangoAux = seriesNngService.existeRangoSerieNng(
                                redSol.getIdClaveServicio(), redSol.getSna(), numInicioAux,
                                redSol.getProveedorSolicitante());
                    }

                    RangoSerieNng rangoCompleto = seriesNngService.getRangoSerie(
                            redSol.getIdClaveServicio(), redSol.getSna(), numInicioAux, redSol.getProveedorSolicitante());

                    pSolicitud.addNumeracionRedistribuida(seriesNngService.redistribuirRangoNng(rangoCompleto, redSol));
            	}
            }
        }

        SolicitudIntegracionCIRRedBloNng solicitud = cambioConcesionarioRedBloSolicitadoDAO.saveOrUpdate(pSolicitud);
        return solicitud;
    }
 
    @Override
    @TransactionAttribute(TransactionAttributeType.REQUIRED)
    public SolicitudIntegracionCIRRedEspNng saveSolicitudIntegracionCIRRedEspNng(SolicitudIntegracionCIRRedEspNng pSolicitud) throws Exception {
    	return cambioConcesionarioRedEspSolicitadoDAO.saveOrUpdate(pSolicitud);
    }

    @Override
    @TransactionAttribute(TransactionAttributeType.REQUIRED)
    public SolicitudIntegracionCIRRedBloNng saveSolicitudIntegracionCIRRedBloNng(SolicitudIntegracionCIRRedBloNng pSolicitud) throws Exception {
    	return cambioConcesionarioRedBloSolicitadoDAO.saveOrUpdate(pSolicitud);
    }
}
