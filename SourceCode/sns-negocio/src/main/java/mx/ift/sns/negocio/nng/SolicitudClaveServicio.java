package mx.ift.sns.negocio.nng;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import javax.ejb.EJB;
import javax.ejb.Remote;
import javax.ejb.Stateless;
import javax.inject.Inject;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import mx.ift.sns.dao.ng.INirDao;
import mx.ift.sns.dao.nng.ISolicitudClaveServicioNngDao;
import mx.ift.sns.modelo.filtros.FiltroBusquedaClaveServicio;
import mx.ift.sns.modelo.nng.SolicitudClaveServicioNng;
import mx.ift.sns.modelo.pst.Proveedor;
import mx.ift.sns.modelo.solicitud.TipoSolicitud;
import mx.ift.sns.negocio.usu.IUsuariosService;

/**
 * Servicio para las Claves de Servicio.
 * @author X23016PE
 */
@Stateless(name = "SolicitudClaveServicio", mappedName = "SolicitudClaveServicio")
@Remote(ISolicitudClaveServicio.class)
public class SolicitudClaveServicio implements ISolicitudClaveServicio {

    /**
     * Dao estatus.
     */
    @Inject
    private ISolicitudClaveServicioNngDao claveServicioDao;

    /** Logger. */
    private static final Logger LOGGER = LoggerFactory.getLogger(SolicitudClaveServicio.class);

    /** Dao del Nir. */
    @Inject
    private INirDao nirDao;

    /** Servicio de usuarios. */
    @EJB(mappedName = "UsuariosService")
    private IUsuariosService usuariosService;

    @Override
    public List<SolicitudClaveServicioNng> findAllClaveServicio(FiltroBusquedaClaveServicio pfiltros) throws Exception {
        // --return claveServicioDao.findAllClaveServicio(pfiltros);
        List<SolicitudClaveServicioNng> obj = new ArrayList<SolicitudClaveServicioNng>();
        return obj;
    }

    @Override
    public SolicitudClaveServicioNng findClaveServicioCodigo(BigDecimal codigo) throws Exception {
        return claveServicioDao.findClaveServicioCodigo(codigo);
    }

    @Override
    public SolicitudClaveServicioNng getSolicitudClaveServicioById(BigDecimal pConsecutivo) {
        return claveServicioDao.getSolicitudClaveServicioById(pConsecutivo);
    }

    @Override
    public SolicitudClaveServicioNng getSolicitudClaveServicioByClave(BigDecimal clave) {
        return claveServicioDao.getSolicitudClaveServicioByClave(clave);
    }

    @Override
    public int findAllClaveServicioCount(FiltroBusquedaClaveServicio pFiltros) throws Exception {
        // --return claveServicioDao.findAllClaveServicioCount(pFiltros);
        return 0;
    }

    @Override
    public SolicitudClaveServicioNng validaClaveServicio(SolicitudClaveServicioNng claveServicio, boolean modoEdicion) {
        // --claveServicio.setErrorValidacion(null);

        // --if (!modoEdicion) {
        // -- if (claveServicioDao.getClaveServicioByCodigo(claveServicio.getCodigo()) != null) {
        // --claveServicio.setErrorValidacion("catalogo.clave.servicio.error.codigo");
        // -- return claveServicio;
        // -- } else if (nirDao.getNirByCodigo(claveServicio.getCodigo().intValue()) != null) {
        // -- claveServicio.setErrorValidacion("catalogo.clave.servicio.error.nir");
        // -- return claveServicio;
        // -- }
        // --}

        return claveServicio;
    }

    @Override
    public SolicitudClaveServicioNng guardarClaveServicio(SolicitudClaveServicioNng claveServicio, boolean modoEdicion) {
        // ----if (!modoEdicion) {
        // ---- Estatus estatus = new Estatus();
        // ---- estatus.setCdg(Estatus.ACTIVO);
        // ---- claveServicio.setEstatus(estatus);
        // ---- }
        // Se hace la Auditoría del registro
        // ----claveServicio.updateAuditableValues(usuariosService.getCurrentUser());

        // --return claveServicioDao.saveOrUpdate(claveServicio);
        return claveServicio;
    }

    @Override
    public List<SolicitudClaveServicioNng> findAllClaveServicio() throws Exception {
        return claveServicioDao.findAllSolicitudesClaveServicio();
    }

    @Override
    public List<SolicitudClaveServicioNng> findWithQuery(Proveedor prov, TipoSolicitud tipoSol,
            java.sql.Date fechaSolIni,
            java.sql.Date fechaFin, BigDecimal folioVE) {

        // --return claveServicioDao.findWithQuery(prov, tipoSol, fechaSolIni,
        // -- fechaFin, folioVE);
        List<SolicitudClaveServicioNng> obj = new ArrayList<SolicitudClaveServicioNng>();
        return obj;
    }

    @Override
    public List<SolicitudClaveServicioNng> findClaveServicioCodigoList(BigDecimal codigo) {

        // --return claveServicioDao.findClaveServicioCodigoList(codigo);
        List<SolicitudClaveServicioNng> obj = new ArrayList<SolicitudClaveServicioNng>();
        return obj;
    }

    @Override
    public List<SolicitudClaveServicioNng> findAllClaveServicioActivas() {

        // --return claveServicioDao.findAllClaveServicioActivas();
        List<SolicitudClaveServicioNng> obj = new ArrayList<SolicitudClaveServicioNng>();
        return obj;
    }

    @Override
    public SolicitudClaveServicioNng getClaveServicioByCodigo(BigDecimal codigo) {

        // --return claveServicioDao.getClaveServicioByCodigo(codigo);
        SolicitudClaveServicioNng obj = new SolicitudClaveServicioNng();
        return obj;
    }

    @Override
    public List<SolicitudClaveServicioNng> findAllClaveServicioActivasWeb() {
        // ---return claveServicioDao.findAllClaveServicioActivasWeb();
        List<SolicitudClaveServicioNng> obj = new ArrayList<SolicitudClaveServicioNng>();
        return obj;
    }
}
