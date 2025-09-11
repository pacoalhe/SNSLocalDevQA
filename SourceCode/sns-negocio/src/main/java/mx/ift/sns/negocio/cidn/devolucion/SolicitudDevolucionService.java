package mx.ift.sns.negocio.cidn.devolucion;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;

import javax.ejb.EJB;
import javax.ejb.Remote;
import javax.ejb.Stateless;
import javax.ejb.TransactionAttribute;
import javax.ejb.TransactionAttributeType;
import javax.inject.Inject;

import mx.ift.sns.dao.cidn.ICatalogoCodigoPst;
import mx.ift.sns.dao.cidn.ICatalogoTipoCodigo;
import mx.ift.sns.dao.cidn.ICodIdentificacionConvenio;
import mx.ift.sns.dao.cidn.devolucion.IDevolucionSolicitudDao;
import mx.ift.sns.dao.cidn.devolucion.ISolicitudDevolucionDao;
import mx.ift.sns.dao.cidn.devolucion.implementation.SolicitudDevolucionLibDaoImpl;
import mx.ift.sns.dao.oficios.IOficioDao;
import mx.ift.sns.dao.pst.IContactoDao;
import mx.ift.sns.dao.pst.IProveedorDao;
import mx.ift.sns.dao.pst.ITipoProveedorDao;
import mx.ift.sns.dao.pst.ITipoRedDao;
import mx.ift.sns.dao.solicitud.IClasificacionArchivisticaDao;
import mx.ift.sns.dao.solicitud.IEstadoSolicitudDao;
import mx.ift.sns.dao.solicitud.ISolicitudDao;
import mx.ift.sns.modelo.cidn.CatalogoCodigosPst;
import mx.ift.sns.modelo.cidn.CodAsignacionAsignada;
import mx.ift.sns.modelo.cidn.devolucion.DevolucionSolicitud;
import mx.ift.sns.modelo.cidn.devolucion.SolicitudDevolucionCodId;
import mx.ift.sns.modelo.filtros.FiltroBusquedaSolicitudes;
import mx.ift.sns.modelo.filtros.FiltrosBusquedaSolicitudesCodigoIdaIdo;
import mx.ift.sns.modelo.nng.LiberacionSolicitadaNng;
import mx.ift.sns.modelo.nng.SolicitudLiberacionNng;
import mx.ift.sns.modelo.oficios.Oficio;
import mx.ift.sns.modelo.oficios.TipoDestinatario;
import mx.ift.sns.modelo.pst.Contacto;
import mx.ift.sns.modelo.pst.Proveedor;
import mx.ift.sns.modelo.pst.TipoProveedor;
import mx.ift.sns.modelo.pst.TipoRed;
import mx.ift.sns.modelo.solicitud.ClasificacionArchivistica;
import mx.ift.sns.modelo.solicitud.EstadoLiberacionSolicitada;
import mx.ift.sns.modelo.solicitud.EstadoSolicitud;
import mx.ift.sns.modelo.solicitud.Solicitud;
import mx.ift.sns.negocio.ConfiguracionFacade;
import mx.ift.sns.negocio.IBitacoraService;
import mx.ift.sns.negocio.PeticionCancelacion;
import mx.ift.sns.negocio.nng.SolicitudesNngService;
import mx.ift.sns.negocio.oficios.IOficiosService;
import mx.ift.sns.utils.date.FechasUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Stateless(name = "SolicitudDevolucionService", mappedName = "SolicitudDevolucionService")
@Remote(ISolicitudDevolucionService.class)
public class SolicitudDevolucionService extends ConfiguracionFacade implements ISolicitudDevolucionService {

    /** DAO de Solicitude de Devolucion Codigos ID Pst. */
    @Inject
    private ISolicitudDevolucionDao solicitudDevolucionDao;

    /** DAO de Devolucion Solicitud Codigos ID Pst. */
    @Inject
    private IDevolucionSolicitudDao devolucionSolicitudDao;

    /** DAO de proveedores. */
    @Inject
    private IProveedorDao proveedorDao;

    /** DAO de tipo proveedor. */
    @Inject
    private ITipoProveedorDao tipoProveedorDao;

    /** DAO de contactos. */
    @Inject
    private IContactoDao contactoDao;

    /** DAO de clasificacion archivistica. */
    @Inject
    private IClasificacionArchivisticaDao clasificacionArchivisticaDao;

    /** DAO de Estados Solicitud. */
    @Inject
    private IEstadoSolicitudDao estadoSolicitudDao;

    /** Dao tipo red. */
    @Inject
    private ITipoRedDao tipoRedDao;

    /** Dao para catalogo tipo codigos */
    @Inject
    private ICatalogoTipoCodigo catTipoCodigo;

    /** Dao para catalogos códigos pst */
    @Inject
    private ICatalogoCodigoPst catCodigosPst;

    /** Dao de Codigos Convenio. */
    @Inject
    private ICodIdentificacionConvenio codigoIdentificacionConvenio;

    /** DAO para Generación de Oficios. */
    @Inject
    private IOficioDao oficioDAO;

    /** DAO de Solicitudes. */
    @Inject
    private ISolicitudDao solicitudDao;

    /** Servicio de Generación de Oficios. */
    @EJB
    private IOficiosService oficiosService;

    @EJB
    private IBitacoraService bitacoraService;

    private static final Logger LOGGER = LoggerFactory.getLogger(SolicitudesNngService.class);


    @Override
    public SolicitudDevolucionCodId saveOrUpdateSolicitudDevolucionCodigo(SolicitudDevolucionCodId solicitud)
            throws Exception {
        return solicitudDevolucionDao.saveOrUpdateCodigoDev(solicitud);
    }

    @Override
    @TransactionAttribute(TransactionAttributeType.NEVER)
    public Integer findAllDevolucionesCodigoCount(FiltrosBusquedaSolicitudesCodigoIdaIdo filter) throws Exception {
        return solicitudDevolucionDao.getAllDevolucionesCodigoCount(filter);
    }

    @Override
    public List<SolicitudDevolucionCodId> findAllDevolucionesCodigo(FiltrosBusquedaSolicitudesCodigoIdaIdo filter) throws Exception {
        return solicitudDevolucionDao.getDevolucionesCodigo(filter);
    }

    @Override
    public List<Proveedor> findAllProveedores() {
        return proveedorDao.findAllProveedoresActivos();
    }

    @Override
    public List<ClasificacionArchivistica> findAllClasificacionesArchivo() throws Exception {
        return clasificacionArchivisticaDao.findAllClasificacionesArchivisticas();
    }

    @Override
    public List<TipoRed> findAllRedesDesponibles() {
        return tipoRedDao.findAllTiposRedAux();
    }

    @Override
    public List<EstadoSolicitud> findAllEstatusSolictud() {
        return estadoSolicitudDao.findAllEstadosTramiteSolicitud();
    }

    @Override
    public List<TipoProveedor> findAllTipoProveedores() {
        return tipoProveedorDao.findAllTiposProveedor();
    }

    @Override
    public List<Contacto> getRepresentantesLegales(String pTipoContacto, BigDecimal pIdProveedor) {
        return contactoDao.getRepresentantesLegales(pTipoContacto, pIdProveedor);
    }

    @Override
    public Proveedor getProveedorByFET(String fet) {
        return proveedorDao.getProveedorByFET(fet);
    }

    @Override
    public Proveedor findProveedorByNombre(String nombre) throws Exception {
        return proveedorDao.findProveedorByNombre(nombre);
    }

    @Override
    public SolicitudDevolucionCodId getSolicitudDevolucionById(BigDecimal consecutivo) {
        return solicitudDevolucionDao.findDevolucionesById(consecutivo);
    }

    @Override
    public SolicitudDevolucionCodId getSolicitudDevolucionEagerLoad(SolicitudDevolucionCodId solicitud) {
        return solicitudDevolucionDao.getSolicitudDevolucionLiberacionEagerLoad(solicitud);
    }

    // no imp
    @Override
    public SolicitudDevolucionCodId applyDevolucionCodigosAsignados(SolicitudDevolucionCodId solicitud) {
        return solicitudDevolucionDao.aplicaDevolucionCodigosAsignados(solicitud);
    }

    @Override
    public List<DevolucionSolicitud> findAllDevolucionesLiberacion(BigDecimal id) {
        return solicitudDevolucionDao.findAllDevolucionesLiberacion(id);
    }

    // NO IMPL
    @Override
    public PeticionCancelacion cancelarDevolucion(DevolucionSolicitud devolucionSolicitada, boolean isCancel) {
        // TODO Auto-generated method stub
        return null;
    }

    @Override
    public List<String> findAllTiposCodigosValores() throws Exception {
        return catTipoCodigo.findAllValores();
    }

    @Override
    public List<DevolucionSolicitud> getDevolucionesLiberacionSolicitadas(BigDecimal solicitudId) {
        return solicitudDevolucionDao.findAllDevolucionesLiberacionSolicitadas(solicitudId);
    }

    @Override
    public SolicitudDevolucionCodId cancelarSolicitudDevolucion(SolicitudDevolucionCodId solicitud) {
        return solicitudDevolucionDao.cancelaSolcitudDevolucion(solicitud);
    }

    @Override
    public boolean existeCodigoIdentificacion(BigDecimal codigoSelect, BigDecimal pst) {
        return catCodigosPst.existeCodigoId(codigoSelect, pst);
    }

    @Override
    public boolean codigoIdentificacionActivo(BigDecimal codigoSelect, String status, BigDecimal pst) {
        return catCodigosPst.isCodigoActivo(codigoSelect, status, pst);
    }

    // test no impl
    @Override
    public List<CatalogoCodigosPst> getCodigosIdentificacionByCode(BigDecimal codigoId) {
        return catCodigosPst.findCodigosPstByCodigo(codigoId);
    }

    @Override
    public CatalogoCodigosPst getCodigoIdentificacionById(BigDecimal codigoIdReq) {
        return catCodigosPst.findCodigoPstByCodigo(codigoIdReq);
    }

    @Override
    public CatalogoCodigosPst getCodigoIdentificacionById(BigDecimal codigoIdReq, BigDecimal codigoReq) {
        return catCodigosPst.findCodigoPstByCodigo(codigoIdReq, codigoReq);
    }

    @Override
    public List<CatalogoCodigosPst> findCodigosIdByPst(BigDecimal pstId, String estatus) {
        return catCodigosPst.findCodigosByPst(pstId, estatus);
    }

    @Override
    public List<SolicitudDevolucionCodId> getCodigosIdentificacionByCodeAndPst(
            BigDecimal codigoSelect, String estadoCodigoId, BigDecimal proveedorSolicitante) {
        return solicitudDevolucionDao.findCodigosIdentificacionByCodeStatusAndPst(
                codigoSelect, estadoCodigoId, proveedorSolicitante);
    }

    @Override
    public List<DevolucionSolicitud> getCodigosIdentificacionByCodeAndPstDos(
            BigDecimal codigoSelect, String estadoCodigoId, BigDecimal pstId) {
        return devolucionSolicitudDao.findCodigosIdentificacionByCodeStatusAndPst(
                codigoSelect, estadoCodigoId, pstId);
    }

    @Override
    public List<DevolucionSolicitud> findCodigosIdentificacionByCodePstAndSolicitud(
            BigDecimal solicitud, BigDecimal codigoId, BigDecimal pstSolicitante) {
        return devolucionSolicitudDao.findCodigosIdentificacionByCodePstAndSolicitud(solicitud, codigoId,
                pstSolicitante);
    }

    // sobreescritura de metodo
    @Override
    public List<DevolucionSolicitud> findCodigosIdentificacionByCodePstAndSolicitud(
            BigDecimal solicitud, BigDecimal codigoId, BigDecimal pstSolicitante, String estadoHabilitadao) {
        return devolucionSolicitudDao.findCodigosIdentificacionByCodePstAndSolicitud(solicitud, codigoId,
                pstSolicitante, estadoHabilitadao);
    }

    @Override
    public boolean guardarLiberacionFaltante(DevolucionSolicitud devolucion) {
        return devolucionSolicitudDao.saveOrUpdate(devolucion) != null;
    }

    @Override
    public CodAsignacionAsignada findCodigoAsignado(BigDecimal pstReq, String estatusReq) {
        return codigoIdentificacionConvenio.findCodigoByPst(pstReq, estatusReq);
    }

    @Override
    public CatalogoCodigosPst findCodigoIdByPst(BigDecimal pst, BigDecimal codigo) {
        return catCodigosPst.getCodigoByPst(pst, codigo);
    }
    
    @Override
    public List<CatalogoCodigosPst> findFetsByIdPst(Long idPst) {
        return proveedorDao.getFETByIdPst(idPst);
    }

    @Override
    public void habilitarLiberacion(DevolucionSolicitud devolucion, String string) {
        devolucionSolicitudDao.cambiaHabilitadoLiberacion(devolucion, string);
    }

    @Override
    public void actualizaEstadoLiberacion(DevolucionSolicitud devolucionSolicitud, String liberado) {
        devolucionSolicitudDao.cambiaEstadoLiberacion(devolucionSolicitud, liberado);
    }

    @Override
    public List<DevolucionSolicitud> getDevolucionesPendientes(Date today) {
        return devolucionSolicitudDao.findDevolucionesPendientesLiberar(today);
    }

    @Override
    public boolean getPstCesionarioWithNumAsignadaNg(BigDecimal pstId) {
        return devolucionSolicitudDao.findPstCesionarioWithNumAsignNg(pstId);
    }

    @Override
    public boolean getPstAsignatarioWithNumAsignadaNg(BigDecimal pstId) {
        return devolucionSolicitudDao.findPstAsignatarioWithNumAsignNg(pstId);
    }

    @Override
    public boolean getPstArrendartarioWithNumAsignadaNg(BigDecimal pstId) {
        return devolucionSolicitudDao.findPstArrendatarioWithNumAsignNg(pstId);
    }

    @Override
    public boolean getPstArrendatarioWithNumAsignadaNng(BigDecimal pstId) {
        return devolucionSolicitudDao.findPstArrendatarioWithNumAsignNng(pstId);
    }

    @Override
    public boolean getPstCesionarioWithNumAsignadaNng(BigDecimal pstId) {
        return devolucionSolicitudDao.findPstConcesionarioWithNumAsignNng(pstId);
    }

    @Override
    public boolean getPstWithNumAsignadaMNC(BigDecimal pstId) {
        return devolucionSolicitudDao.findPstWithNumAsignMNC(pstId);
    }

    @Override
    public Oficio getDataOficioAsignacionActual(BigDecimal pstId) {
        return oficioDAO.findOficioDataByAsignacionCodId(pstId);
    }

    @Override
    public DevolucionSolicitud getLiberacionRealizada(BigDecimal pst) {
        return devolucionSolicitudDao.findLiberacionRealizadaByPstId(pst);
    }

    @Override
    public Solicitud cambiaEstadoSolicitud(Solicitud solicitudReq, String estado) {
        return solicitudDao.updateEstadoSolicitud(solicitudReq, estado);
    }

    // metodo especial init proxy from server.
    @Override
    public SolicitudDevolucionCodId getSolicitudDevolucion(BigDecimal solicitudId) {
        solicitudDevolucionDao = new SolicitudDevolucionLibDaoImpl();
        return solicitudDevolucionDao.findSolicitudDevolucionById(solicitudId);
    }

    @Override
    public boolean codigoIdentificacionLiberado(BigDecimal codigoSelect, BigDecimal pstId) {
        return devolucionSolicitudDao.existeCodigoLiberado(codigoSelect, pstId);
    }

    @Override
    public void actualizaFechaLiberacion(DevolucionSolicitud devolucion, Date fechaLiberacion) {
        devolucionSolicitudDao.cambiaFechaLiberacion(devolucion, fechaLiberacion);
    }

    @Override
    public List<TipoDestinatario> findAllTiposDestinatarioParaFiltros() throws Exception {
        return oficiosService.findAllTiposDestinatarioParaFiltros();
    }
    @Override
    public boolean checkIfPstHasNumeraciones(BigDecimal idPst){
        return devolucionSolicitudDao.checkIfPstHasNumeraciones(idPst);
    }

    @Override
    public boolean checkIfPstHasCPSN(BigDecimal idPst) {
        return devolucionSolicitudDao.checkIfPstHasCPSN(idPst);
    }

    @Override
    public boolean checkIfPstHasCPSI(BigDecimal idPst) {
        return devolucionSolicitudDao.checkIfPstHasCPSI(idPst);
    }

    @Override
    public boolean checkIfPstHasMNC(BigDecimal idPst) {
        return devolucionSolicitudDao.checkIfPstHasMNC(idPst);
    }
    @Override
    public boolean deleteDevolucionSolicitud(DevolucionSolicitud devolucionSolicitud){
        return  devolucionSolicitudDao.deleteDevolucionSolicitud(devolucionSolicitud);
    }
    @Override
    public boolean liberarCodigo(BigDecimal idCodigo) {
        return devolucionSolicitudDao.liberarCodigo(idCodigo);
    }

    @TransactionAttribute(TransactionAttributeType.REQUIRES_NEW)
    public void applyDevolucionesProgramadas() throws Exception {
        // Solicitudes finalizadas
        EstadoSolicitud estatusSol = new EstadoSolicitud();
        estatusSol.setCodigo(EstadoSolicitud.SOLICITUD_TERMINADA);
        // Filtros de búsqueda
        FiltrosBusquedaSolicitudesCodigoIdaIdo filtroSolicitudes = new FiltrosBusquedaSolicitudesCodigoIdaIdo();
        filtroSolicitudes.setEstado(estatusSol);
        filtroSolicitudes.setFechaLiberacionDesde(new Date());
        Calendar calT = Calendar.getInstance();
        calT.setTime(new Date());
        calT.add(Calendar.DATE,1);
        filtroSolicitudes.setFechaLiberacionHasta(calT.getTime());
        EstadoLiberacionSolicitada estadoLiberacionSolicitada= new EstadoLiberacionSolicitada();
        estadoLiberacionSolicitada.setCodigo(EstadoLiberacionSolicitada.PROGRAMADA);
        filtroSolicitudes.setEstadoLiberacionSolicitada(estadoLiberacionSolicitada);

        List<SolicitudDevolucionCodId> solicitudes = this.findAllDevolucionesCodigo(filtroSolicitudes);

        for (SolicitudDevolucionCodId solicitud : solicitudes) {
            if (!solicitud.getDevolucionesSolicitadas().isEmpty()) {
                //si alguno de los codigos ya está inactivo, quiere decir que ya s aplicó.

                    try {
                        bitacoraService.add(solicitud,
                                "Comprobando devoluciones de codigo pendientes de Solicitud " + solicitud.getId());
                        this.applyDevolucionesSolicitadasYActualizaEstatusSolicitud(solicitud);
                    } catch (Exception e) {
                        LOGGER.error("Error ejecutando Liberaciones NNG pendientes.", e);
                    }

            }
        }

    }
    @Override
    public SolicitudDevolucionCodId applyDevolucionesSolicitadasYActualizaEstatusSolicitud(SolicitudDevolucionCodId devolucionCodId) throws Exception {
        EstadoLiberacionSolicitada estado = new EstadoLiberacionSolicitada();
        for (DevolucionSolicitud dev : devolucionCodId.getDevolucionesSolicitadas()) {
            String estatusDev = guardaLiberacionRestante(dev);
            estado.setCodigo(estatusDev);
            dev.setEstatus(estado);
            this.guardarLiberacionFaltante(dev);
        }

        Solicitud sol = this.cambiaEstadoSolicitud(devolucionCodId,
                EstadoSolicitud.SOLICITUD_TERMINADA);

        return (SolicitudDevolucionCodId) sol;
    }
    private String guardaLiberacionRestante( DevolucionSolicitud devolucion) throws Exception {
        Date fHoy = new Date();
        boolean fImplementacionCumplida = (fHoy
                .compareTo(FechasUtils.getFechaImplementacionReal(devolucion.getFechaImplementacion())) >= 0);

        boolean fFinReservaCumplida = devolucion.getFechaFinReserva() == null ? true
                : (fHoy.compareTo(FechasUtils.getFechaImplementacionReal(devolucion.getFechaFinReserva())) >= 0);
        devolucion.setManifestacion(DevolucionSolicitud.MANIFIESTO);
        if(fImplementacionCumplida){
            this.liberarCodigo(devolucion.getCodigosPst().getId());
            //sin tiempo de reserva
            if(devolucion.getFechaReserva() == null) {
                return EstadoLiberacionSolicitada.LIBERADO;
            }
            //con tiempo de reserva
            if(!fFinReservaCumplida){

                return EstadoLiberacionSolicitada.LIBERADO;
            }
            //ya se cumplio la reserva
            else{

                return EstadoLiberacionSolicitada.LIBERADO;
            }
        }
        //si no es inmediata, es programada (fecha de liberación no es la de hoy)
        else{
            // sin reserva
            if(devolucion.getFechaFinReserva() == null){
                //
                return EstadoLiberacionSolicitada.PROGRAMADA;
            }
            this.liberarCodigo(devolucion.getCodigosPst().getId());

            if(!fFinReservaCumplida){
                return EstadoLiberacionSolicitada.PROGRAMADA;
            }
            //ya se cumplio la reserva
            else{
                return EstadoLiberacionSolicitada.LIBERADO;
            }
        }


    }


}
