package mx.ift.sns.negocio.cidn;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import javax.ejb.EJB;
import javax.ejb.Remote;
import javax.ejb.Stateless;
import javax.inject.Inject;

import mx.ift.sns.dao.cauto.IProveedorAutoDao;
import mx.ift.sns.dao.cauto.ISolicitudAutoDao;
import mx.ift.sns.dao.cidn.IAsignacionCodigo;
import mx.ift.sns.dao.cidn.IAsignacionCodigoIdn;
import mx.ift.sns.dao.cidn.ICatalogoCodigoLibre;
import mx.ift.sns.dao.cidn.ICatalogoCodigoPst;
import mx.ift.sns.dao.cidn.ICatalogoTipoCodigo;
import mx.ift.sns.dao.cidn.ICodigoAsignacionAsignIdn;
import mx.ift.sns.dao.cidn.ICodigoAsignacionSolIdn;
import mx.ift.sns.dao.cpsi.ICesionSolicitadaCpsiDao;
import mx.ift.sns.dao.ng.IEstatusDao;
import mx.ift.sns.dao.ot.IEstadoDao;
import mx.ift.sns.dao.pst.IContactoDao;
import mx.ift.sns.dao.pst.IProveedorConvenioDao;
import mx.ift.sns.dao.pst.IProveedorDao;
import mx.ift.sns.dao.pst.ITipoProveedorDao;
import mx.ift.sns.dao.pst.ITipoRedDao;
import mx.ift.sns.dao.solicitud.IClasificacionArchivisticaDao;
import mx.ift.sns.dao.solicitud.IEstadoSolicitudDao;
import mx.ift.sns.modelo.cauto.ProveedorEntity;
import mx.ift.sns.modelo.cauto.SolicitudAutoEntity;
import mx.ift.sns.modelo.central.Estatus;
import mx.ift.sns.modelo.cidn.AsignacionesCodigoIdn;
import mx.ift.sns.modelo.cidn.CatalogoCodigosLibres;
import mx.ift.sns.modelo.cidn.CatalogoCodigosPst;
import mx.ift.sns.modelo.cidn.CatalogoTipoCodigo;
import mx.ift.sns.modelo.cidn.CodAsignacionAsignada;
import mx.ift.sns.modelo.cidn.CodAsignacionSolicitada;
import mx.ift.sns.modelo.cidn.SolicitudAsignacionCodIdn;
import mx.ift.sns.modelo.cpsi.CesionSolicitadaCpsi;
import mx.ift.sns.modelo.filtros.FiltrosBusquedaSolicitudesCodigoIdaIdo;
import mx.ift.sns.modelo.oficios.TipoDestinatario;
import mx.ift.sns.modelo.ot.Estado;
import mx.ift.sns.modelo.pst.Contacto;
import mx.ift.sns.modelo.pst.DomicilioProveedor;
import mx.ift.sns.modelo.pst.Proveedor;
import mx.ift.sns.modelo.pst.ProveedorConvenio;
import mx.ift.sns.modelo.pst.TipoProveedor;
import mx.ift.sns.modelo.pst.TipoRed;
import mx.ift.sns.modelo.solicitud.ClasificacionArchivistica;
import mx.ift.sns.modelo.solicitud.EstadoSolicitud;
import mx.ift.sns.modelo.solicitud.Solicitud;
import mx.ift.sns.negocio.ConfiguracionFacade;
import mx.ift.sns.negocio.oficios.IOficiosService;

@Stateless(name = "AsignacionCodigosPstService", mappedName = "AsignacionCodigosPstService")
@Remote(IAsignacionCodIdnService.class)
public class AsignacionCodigosPstService extends ConfiguracionFacade implements IAsignacionCodIdnService {

    /** DAO de para catalogo de codigos psts. */
    @Inject
    private ICatalogoCodigoPst catalogoCodigoPSTDao;

    /** DAO de para obtener la solicitud. */
    @Inject
    private ISolicitudAutoDao solSolicitudDao;

    /** DAO de para asignaciones de codigo PST. -> SolicitudAsignacionCodIdn */
    @Inject
    private IAsignacionCodigo asignacionCodigoDao;

    /** DAO de para asignaciones de codigo PST. -> AsignacionesCodigoIdn */
    @Inject
    private IAsignacionCodigoIdn asignacionCodigoIdnDao;

    /** DAO de para asignaciones de codigo PST. -> AsignacionesCodigoIdn */
    @Inject
    private ICodigoAsignacionSolIdn codigoAsignacionIdnDao;

    /** DAO de para asignaciones de codigo PST. -> AsignacionesCodigoIdn */
    @Inject
    private ICodigoAsignacionAsignIdn codAsignacionAsignDao;

    /** DAO de clasificacion archivistica. */
    @Inject
    private IClasificacionArchivisticaDao clasificacionArchivisticaDao;

    /** DAO de proveedores. */
    @Inject
    private IProveedorDao proveedorDao;

    /** DAO de proveedores CAuto Auxiliar. */
    @Inject
    private IProveedorAutoDao proveedorAutoDao;

    /** DAO de contactos. */
    @Inject
    private IContactoDao contactoDao;

    /** DAO de Tipo de Proveedor. */
    @Inject
    private ITipoProveedorDao tipoPstDao;

    /** Dao de Estados. */
    @Inject
    private IEstadoDao estadoDao;

    /** Dao tipo red. */
    @Inject
    private ITipoRedDao tipoRedDao;

    /** Dao estatus. */
    @Inject
    private IEstatusDao estatusDao;

    /** Dao para catalogo tipo codigos */
    @Inject
    private ICatalogoTipoCodigo catTipoCodigo;

    /** Dao para catalogo de codigos libres */
    @Inject
    private ICatalogoCodigoLibre catCodLibres;

    /** Dao para catalogos códigos pst */
    @Inject
    private ICatalogoCodigoPst catCodigosPst;

    /** Dao para ProveedorConvenio */
    @Inject
    private IProveedorConvenioDao provConvenioDao;

    /** DAO de Estados Solicitud. */
    @Inject
    private IEstadoSolicitudDao estadoSolicitudDao;

    /** Servicio de Generación de Oficios. */
    @EJB
    private IOficiosService oficiosService;
    
    /** DAO de para asignaciones de codigo PST. -> AsignacionesCodigoIdn */
    @Inject
    private ICesionSolicitadaCpsiDao cesionSolicitadaCpsiDao;



    @Override
    public List<CatalogoCodigosPst> findAllCatalogoCodigosPst() throws Exception {
        return catalogoCodigoPSTDao.findAll();
    }

    @Override
    public CatalogoCodigosPst saveOrUpdateCatalogoCodigosPst(CatalogoCodigosPst entidad) throws Exception {
        return catalogoCodigoPSTDao.saveOrUpdateCatCodigoPst(entidad);
    }

    @Override
    public SolicitudAutoEntity findByFolioVE(BigDecimal idFolio) throws Exception {
        return solSolicitudDao.findByFolioVE(idFolio);
    }

    @Override
    public List<SolicitudAsignacionCodIdn> findAllSolicitudesAsignacionCodigos(
    		FiltrosBusquedaSolicitudesCodigoIdaIdo pFiltrosSolicitud)
            throws Exception {
        return asignacionCodigoDao
                .findAllSolicitudesAsignacionCodigos(pFiltrosSolicitud);
    }

    @Override
    public int findAllSolicitudesAsignacionCodigosCount(FiltrosBusquedaSolicitudesCodigoIdaIdo filtros) throws Exception {
        return asignacionCodigoDao.findAllSolicitudesAsignacionCodigosCount(filtros);
    }

    @Override
    public SolicitudAsignacionCodIdn saveOrUpdateSolicitudAsignacionCodigo(SolicitudAsignacionCodIdn entidad)
            throws Exception {
        return asignacionCodigoDao.saveOrUpdateCodigoAsignacion(entidad);
    }
    
    @Override
    public SolicitudAsignacionCodIdn saveSolicitudAsignacionCodigoRPC(SolicitudAsignacionCodIdn entidad)
            throws Exception {
    	
    	Proveedor entity = entidad.getProveedorSolicitante();
    	
    	/* Se realiza primero el guardado del nuevo PST proveniente del RPC y de sus datos adicionales */
    	entity.setId(null);
    	
    	Contacto contacto = entity.getContactos().get(0);
    	contacto.setId(null);
    	entity.setContactos(null);
    	
    	DomicilioProveedor domicilio =  entity.getDomiciliosProveedor().get(0);
    	domicilio.setId(null);
    	entity.setDomiciliosProveedor(null);
    	
    	CatalogoCodigosPst catCodigoPst = entity.getCodigosPst().get(0);
    	catCodigoPst.setId(null);
    	entity.setCodigosPst(null);
    	
        Proveedor nuevoPst = proveedorDao.saveOrUpdateProveedorSolicitante(entity);
        
        List<Contacto> contactos = new ArrayList<Contacto>();
        contacto.setProveedor(nuevoPst);
        contactos.add(contacto);
        nuevoPst.setContactos(contactos);
        
        List<DomicilioProveedor> domicilios = new ArrayList<DomicilioProveedor>();
        domicilio.setProveedor(nuevoPst);
        domicilios.add(domicilio);
        nuevoPst.setDomiciliosProveedor(domicilios);
     
        List<CatalogoCodigosPst> codigosPst = new ArrayList<CatalogoCodigosPst>();
        catCodigoPst.setPst(nuevoPst);
        codigosPst.add(catCodigoPst);
        nuevoPst.setCodigosPst(codigosPst);
        
        /* Se actualiza la información del proveedor para guardar la solicitud */
        
        nuevoPst = proveedorDao.saveOrUpdateProveedorSolicitante(nuevoPst);
        entidad.setProveedorSolicitante(nuevoPst);
        entidad.setRepresentanteLegal(nuevoPst.getContactos().get(0));
        return entidad;
    }

    @Override
    public AsignacionesCodigoIdn saveOrUpdateAsignacionCodigoIdn(AsignacionesCodigoIdn entidad) throws Exception {
        return asignacionCodigoIdnDao.saveOrUpdateAsignacionCodigoIdn(entidad);
    }

    @Override
    public List<CodAsignacionSolicitada> findAllAsignacionesSolicitadas(BigDecimal idSolicitud) throws Exception {
        return codigoAsignacionIdnDao.findByIdSolicitud(idSolicitud);
    }

    @Override
    public List<CodAsignacionAsignada> findAllAsignacionesAsignadas(BigDecimal idSolicitud) throws Exception {
        return codAsignacionAsignDao.findByIdSolicitud(idSolicitud);
    }

    @Override
    public SolicitudAsignacionCodIdn findSolicitudAsignacionCodIdnById(BigDecimal idSolicitud) throws Exception {
        return asignacionCodigoDao.findSolicitudAsignacionCodById(idSolicitud);
    }

    @Override
    public SolicitudAsignacionCodIdn getSolicitudAsignacionCdgEagerLoad(SolicitudAsignacionCodIdn pSolicitud) {
        return asignacionCodigoDao.getSolicitudAsignacionCdgEagerLoad(pSolicitud);
    }

    public List<ClasificacionArchivistica> findAllClasificacionesArchivisticas() throws Exception {
        return clasificacionArchivisticaDao.findAllClasificacionesArchivisticas();
    }

    @Override
    public List<Proveedor> findAllProveedoresActivosAux() throws Exception {
        return proveedorDao.findAllProveedoresActivos();
    }

    @Override
    public List<Proveedor> findAllProveedoresActivos() throws Exception {
        return proveedorDao.findAllProveedoresActivos();
    }

    @Override
    public Proveedor findProveedorById(BigDecimal pIdProveedor) throws Exception {
        return proveedorDao.getProveedorById(pIdProveedor);
    }

    @Override
    public ProveedorEntity findProvById(BigDecimal pIdProveedor) throws Exception {
        return proveedorAutoDao.findProveedorById(pIdProveedor);
    }

    @Override
    public List<Contacto> getRepresentantesLegales(String pTipoContacto, BigDecimal pIdProveedor) {
        return contactoDao.getRepresentantesLegales(pTipoContacto, pIdProveedor);
    }

    @Override
    public List<TipoProveedor> findAllTiposProveedor() throws Exception {
        return tipoPstDao.findAllTiposProveedor();
    }

    @Override
    public List<Estado> findAllEstados() throws Exception {
        return estadoDao.findEstados();
    }

    @Override
    public List<TipoRed> findAllTiposRed() {
        return tipoRedDao.findAllTiposRedAux();
    }

    @Override
    public List<Estatus> findAllEstatus() {
        return estatusDao.findAllEstatus();
    }

    @Override
    public List<CatalogoTipoCodigo> findAllTiposCodigos() throws Exception {
        return catTipoCodigo.findAll();
    }

    @Override
    public List<CatalogoCodigosLibres> findAllCodigosLibres() throws Exception {
        return catCodLibres.findAll();
    }

    @Override
    public List<Integer> findAllTiposCodigosInteger() throws Exception {
        return catTipoCodigo.findAllInteger();
    }

    @Override
    public List<Integer> findAllCodigosLibresInteger() throws Exception {
        return catCodLibres.findAllInteger();
    }

    @Override
    public List<String> findAllTiposCodigosValores() throws Exception {
        return catTipoCodigo.findAllValores();
    }

    @Override
    public List<CatalogoCodigosPst> findCodigosPstByIdProvedor(BigDecimal idProveedor) throws Exception {
        return catCodigosPst.findCodigosPstByIdProveedor(idProveedor);
    }

    @Override
    public ProveedorConvenio saveOrUpdateProveedorConvenio(ProveedorConvenio entity) {
        return provConvenioDao.saveOrUpdateProveedorConvenio(entity);
    }

    @Override
    public List<EstadoSolicitud> findAllEstadosSolicitud() throws Exception {
        return estadoSolicitudDao.findAllEstadosTramiteSolicitud();
    }

    @Override
    public CatalogoTipoCodigo findTipoCodigoByTipo(String tipoCodigo) throws Exception {
        return catTipoCodigo.findTipoCodigoByTipo(tipoCodigo);
    }

    @Override
    public SolicitudAsignacionCodIdn cancelSolicitudAsignacionCodIdn(SolicitudAsignacionCodIdn pSolicitud)
            throws Exception {
        return asignacionCodigoDao.cancelSolicitudAsignacionCodIdn(pSolicitud);
    }

    @Override
    public SolicitudAsignacionCodIdn applyAsignacionesAsignadas(SolicitudAsignacionCodIdn pSolicitud) throws Exception {
        return asignacionCodigoDao.applyAsignacionesAsignadas(pSolicitud);
    }

    @Override
    public CodAsignacionAsignada saveOrUpdateCodAsignacionAsignada(CodAsignacionAsignada entidad) throws Exception {
        return codAsignacionAsignDao.saveOrUpdateCodAsignacionAsignada(entidad);
    }

    @Override
    public CatalogoCodigosLibres findCodigoLibreByCodigo(BigDecimal codigoLibre) throws Exception {
        return catCodLibres.findCodigoLibreByCodigo(codigoLibre);
    }

    @Override
    public Boolean eliminarCodigoLibre(BigDecimal idCatalogoCodLibre) {
        return catCodLibres.eliminarCodigoLibre(idCatalogoCodLibre);
    }

    @Override
    public Integer countCodigosLibresDisponibles() throws Exception {
        return catCodLibres.countCodigosLibresDisponibles();
    }

    // @Override
    // public Integer countCodigosPstAsignados() throws Exception {
    // return catCodigosPst.countCodigosPstAsignados();
    // }

    @Override
    public CatalogoCodigosPst findCodigoPstByCodigoAndProv(BigDecimal codigoLibre, BigDecimal idProveedor)
            throws Exception {
        return catCodigosPst.findCodigoPstByCodigoAndProv(codigoLibre, idProveedor);
    }

    @Override
    public Boolean eliminarCodigoPst(BigDecimal idCatalogoCodPst) {
        return catCodigosPst.eliminarCodigoPst(idCatalogoCodPst);
    }

    @Override
    public CatalogoCodigosLibres saveOrUpdateCatalogoCodigosLibres(CatalogoCodigosLibres entidad) throws Exception {
        return catCodLibres.saveOrUpdateCodigoLibre(entidad);
    }

    @Override
    public Boolean existeCodigoLibre(BigDecimal codigoLibre) {
        return catCodLibres.existeCodigoLibre(codigoLibre);
    }

    @Override
    public Proveedor saveOrUpdateProveedorSolicitante(Proveedor entity) throws Exception {
        return proveedorDao.saveOrUpdateProveedorSolicitante(entity);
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
    public CatalogoCodigosPst getCodigoByCodigoTipoCodigo(BigDecimal codigo, BigDecimal tipoCodigo) {
        return catCodigosPst.getCodigoByCodigoTipoCodigo(codigo,tipoCodigo);
    }

    public CatalogoCodigosPst getCodigoByFETAndCodigo(String folioElectronico, BigDecimal codigo) {
    	return catCodigosPst.getCodigoByFETAndCodigo(folioElectronico, codigo);
    }

    @Override
    public List<TipoDestinatario> findAllTiposDestinatarioParaFiltros() throws Exception {
        return oficiosService.findAllTiposDestinatarioParaFiltros();
    }

    @Override
    public CodAsignacionSolicitada findAsignacionSolicitadaBySolicitud(BigDecimal idSolicitud) throws Exception {
        List<CodAsignacionSolicitada> list = this.codigoAsignacionIdnDao.findByIdSolicitud(idSolicitud);
        return (list.isEmpty()) ? null : list.get(0);
    }

    @Override
    public CatalogoCodigosPst findByFet(String fet) {
        return this.catalogoCodigoPSTDao.findCodigoByFET(fet);
    }

    @Override
    public CodAsignacionSolicitada saveOrUpdateAsignacionSolicitada(CodAsignacionSolicitada entity) {
        return this.codigoAsignacionIdnDao.saveOrUpdateCodAsignacionSolicitada(entity);
    }

	@Override
	public CesionSolicitadaCpsi getCesionSolicitadaCpsi(BigDecimal cpsi, Solicitud solicitud) {
		return cesionSolicitadaCpsiDao.getCesionSolicitadaCpsi(cpsi, solicitud);
	}

    @Override
    public CatalogoCodigosPst getCodigoByCodigo(BigDecimal codigo) {
        return catCodigosPst.getCodigoByCodigo(codigo);
    }

	@Override
	public List<CatalogoCodigosPst> getCodigoByFet(String fet) {
		return catCodigosPst.getCodigoByFet(fet);
	}
}
