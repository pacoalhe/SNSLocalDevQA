package mx.ift.sns.negocio;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

import javax.annotation.PostConstruct;
import javax.ejb.EJB;
import javax.ejb.Remote;
import javax.ejb.Stateless;
import javax.ejb.TransactionAttribute;
import javax.ejb.TransactionAttributeType;
import javax.faces.context.ExternalContext;
import javax.faces.context.FacesContext;
import javax.inject.Inject;
import javax.servlet.http.HttpSession;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import mx.ift.sns.dao.bitacora.IBitacoraDAO;
import mx.ift.sns.dao.bitacora.IModuloDAO;
import mx.ift.sns.dao.bitacora.ISubmoduloDAO;
import mx.ift.sns.dao.ng.IParametroDao;
import mx.ift.sns.dao.pst.IProveedorDao;
import mx.ift.sns.modelo.bitacora.Bitacora;
import mx.ift.sns.modelo.bitacora.CatalogoModulo;
import mx.ift.sns.modelo.bitacora.CatalogoSubmodulo;
import mx.ift.sns.modelo.filtros.FiltroBusquedaBitacoraLog;
import mx.ift.sns.modelo.pst.Proveedor;
import mx.ift.sns.modelo.solicitud.Solicitud;
import mx.ift.sns.modelo.usu.Usuario;
import mx.ift.sns.negocio.usu.IUsuariosService;
import mx.ift.sns.negocio.usu.UsuariosService;
import mx.ift.sns.negocio.utils.excel.ExportarExcel;
import mx.ift.sns.utils.WeblogicNode;

/**
 * Servicio de Bitacora.
 */
@Stateless(name = "BitacoraService", mappedName = "BitacoraService")
@Remote(IBitacoraService.class)
public class BitacoraService implements IBitacoraService {

    /** Logger de la clase. */
    private static final Logger LOGGER = LoggerFactory.getLogger(BitacoraService.class);

    /** DAO de bitacora. */
    @Inject
    private IBitacoraDAO bitacoraDAO;

    /** Servicio de usuarios. */
    @EJB
    private IUsuariosService usuariosService;
    
    /** DAO de módulo. */
    @Inject
    private IModuloDAO moduloDAO;
    
    /** DAO de submódulo. */
    @Inject
    private ISubmoduloDAO submoduloDAO;
    
    /** DAO de submódulo. */
    @Inject
    private IProveedorDao proveedorDAO;
    
    /** DAO de parametros. */
    @Inject
    private IParametroDao parametroDao;

    /** Usuario SNS por defecto para Bitácora. */
    private Usuario userSns;

    /** Inicialización de la Bitácora. */
    @PostConstruct
    public void init() {
        if (LOGGER.isDebugEnabled()) {
            LOGGER.debug("BITACORA {}: Init", WeblogicNode.getName());
        }

        // Cargamos el usuario SNS por defecto.
        System.out.println("Cargamos el usuario SNS por defecto.");
        userSns = usuariosService.findUsuario(UsuariosService.DEFAULT_USER);

        if (LOGGER.isDebugEnabled()) {
            LOGGER.debug("BITACORA {}: Default User: {}", WeblogicNode.getName(), userSns);
        }
    }

    @Override
    @TransactionAttribute(TransactionAttributeType.REQUIRED)
    public void add(String msg) {

        if (LOGGER.isDebugEnabled()) {
            LOGGER.debug("BITACORA {}: {}", WeblogicNode.getName(), msg);
        }

        Bitacora b = new Bitacora();
        b.setUsuario(userSns);
        b.setFecha(new Date());
        b.setDescripcion(msg);
        bitacoraDAO.save(b);
    }

    @Override
    @TransactionAttribute(TransactionAttributeType.REQUIRED)
    public void add(Solicitud sol, String msg) {

        if (LOGGER.isDebugEnabled()) {
            LOGGER.debug("BITACORA {}: {}", WeblogicNode.getName(), msg);
        }

        Bitacora b = new Bitacora();
        // Usuario usu = usuariosService.findUsuario("sns");
        b.setUsuario(userSns);
        b.setFecha(new Date());
        b.setDescripcion(msg);
        bitacoraDAO.save(b);
    }
    
    @Override
    @TransactionAttribute(TransactionAttributeType.REQUIRED)
    public void add(Usuario usuario, String msg, Integer idModulo, BigDecimal idPst, Integer idSubmodulo) {

    	 CatalogoModulo modulo = moduloDAO.findModulo(idModulo);
    	 CatalogoSubmodulo submodulo = submoduloDAO.findSubmoduloTramiteByModuloSubmodulo(idModulo, idSubmodulo);
    	 
    	 Bitacora b = new Bitacora();
         b.setUsuario(usuario);
         b.setFecha(new Date());
         b.setDescripcion(msg);
         b.setModulo(modulo);
         b.setSubmodulo(submodulo);
         
         if (idPst != null) {
    		 Proveedor proveedor = proveedorDAO.getProveedorById(idPst);
    		 b.setProveedor(proveedor);
    	 }
         
         bitacoraDAO.save(b);
    }


    @Override
    @TransactionAttribute(TransactionAttributeType.REQUIRED)
    public void add(String msg, Integer idModulo, BigDecimal idPst, Integer idSubmodulo) {
        ExternalContext ec = FacesContext.getCurrentInstance().getExternalContext();
        HttpSession session = (HttpSession) ec.getSession(false);
        String uid = (String) session.getAttribute("uid");
        Usuario usuario = usuariosService.findUsuario(uid);

        if (LOGGER.isDebugEnabled()) {
            LOGGER.debug("BITACORA {}: {} {}", WeblogicNode.getName(), usuario.getUserid(), msg);
        }

        CatalogoModulo modulo = moduloDAO.findModulo(idModulo);
        CatalogoSubmodulo submodulo = submoduloDAO.findSubmoduloTramiteByModuloSubmodulo(idModulo, idSubmodulo);

        Bitacora b = new Bitacora();
        b.setUsuario(usuario);
        b.setFecha(new Date());
        b.setDescripcion(msg);
        b.setModulo(modulo);
        b.setSubmodulo(submodulo);

        if (idPst != null) {
            Proveedor proveedor = proveedorDAO.getProveedorById(idPst);
            b.setProveedor(proveedor);
        }

        bitacoraDAO.save(b);
    }

    @Override
    @TransactionAttribute(TransactionAttributeType.REQUIRED)
    public void add(String msg, Integer idModulo, BigDecimal idPst, Integer idSubmodulo,String datosComplementarios) {
        ExternalContext ec = FacesContext.getCurrentInstance().getExternalContext();
        HttpSession session = (HttpSession) ec.getSession(false);
        String uid = (String) session.getAttribute("uid");
        Usuario usuario = usuariosService.findUsuario(uid);

        if (LOGGER.isDebugEnabled()) {
            LOGGER.debug("BITACORA {}: {} {}", WeblogicNode.getName(), usuario.getUserid(), msg);
        }

        CatalogoModulo modulo = moduloDAO.findModulo(idModulo);
        CatalogoSubmodulo submodulo = submoduloDAO.findSubmoduloTramiteByModuloSubmodulo(idModulo, idSubmodulo);

        Bitacora b = new Bitacora();
        b.setUsuario(usuario);
        b.setFecha(new Date());
        b.setDescripcion(msg);
        b.setModulo(modulo);
        b.setSubmodulo(submodulo);
        b.setDatosComplementarios(datosComplementarios);
        if (idPst != null) {
            Proveedor proveedor = proveedorDAO.getProveedorById(idPst);
            b.setProveedor(proveedor);
        }

        bitacoraDAO.save(b);
    }

    @Override
    @TransactionAttribute(TransactionAttributeType.REQUIRED)
    public void add(Usuario usuario, String msg) {

        if (LOGGER.isDebugEnabled()) {
            LOGGER.debug("BITACORA {}: {} {}", WeblogicNode.getName(), usuario.getUserid(), msg);
        }

        Bitacora b = new Bitacora();
        b.setUsuario(usuario);
        b.setFecha(new Date());
        b.setDescripcion(msg);
        bitacoraDAO.save(b);
    }
    
    @Override
    public byte[] getExportBitacora(FiltroBusquedaBitacoraLog filtro) throws Exception {

        int total = bitacoraDAO.findBitacoraCount(filtro);
        filtro.setPageSize(total);
        List<Bitacora> listaBitacora = bitacoraDAO.findBitacora(filtro);

        ExportBitacora exhs = new ExportBitacora(listaBitacora);
        ExportarExcel export = new ExportarExcel(parametroDao);
        if (export.getTamMaxExportacion() >= listaBitacora.size()) {
            return export.generarReporteExcel("Bitacora", exhs);
        } else {
            return export.generarReporteExcelBitacora("Bitacora", exhs, listaBitacora);
        }
    }

    @Override
    @TransactionAttribute(TransactionAttributeType.SUPPORTS)
    public List<Bitacora> findBitacora(FiltroBusquedaBitacoraLog filtro) {
        return bitacoraDAO.findBitacora(filtro);
    }

    @Override
    @TransactionAttribute(TransactionAttributeType.SUPPORTS)
    public int findBitacoraCount(FiltroBusquedaBitacoraLog filtro) {
        return bitacoraDAO.findBitacoraCount(filtro);
    }
    
    @Override
    @TransactionAttribute(TransactionAttributeType.SUPPORTS)
    public List<CatalogoModulo> findModulos() {
        return moduloDAO.findAllModulos();
    }
    
    @Override
    @TransactionAttribute(TransactionAttributeType.SUPPORTS)
    public List<CatalogoSubmodulo> findSubmodulos(Integer idModulo) {
        return submoduloDAO.findSubmodulosByModulo(idModulo);
    }
    
    @Override
    @TransactionAttribute(TransactionAttributeType.SUPPORTS)
    public CatalogoModulo findModuloById(Integer idModulo) {
        return moduloDAO.findModulo(idModulo);
    }
    
    @Override
    @TransactionAttribute(TransactionAttributeType.SUPPORTS)
    public CatalogoSubmodulo findSubmoduloById(Integer idSubmodulo){
        return submoduloDAO.findSubmoduloById(idSubmodulo);
    }
    
    @Override
    @TransactionAttribute(TransactionAttributeType.SUPPORTS)
    public CatalogoSubmodulo findSubmoduloTramiteByTipoSolicitud(Integer idTipoSolicitud){
        return submoduloDAO.findSubmoduloTramiteByTipoSolicitud(idTipoSolicitud);
    }
}
