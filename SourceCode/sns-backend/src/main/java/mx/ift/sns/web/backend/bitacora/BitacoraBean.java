package mx.ift.sns.web.backend.bitacora;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.io.Serializable;
import java.util.Date;
import java.util.List;

import javax.annotation.PostConstruct;
import javax.ejb.EJB;
import javax.faces.bean.ManagedBean;
import javax.faces.bean.ViewScoped;

import mx.ift.sns.modelo.bitacora.CatalogoModulo;
import mx.ift.sns.modelo.bitacora.CatalogoSubmodulo;
import mx.ift.sns.modelo.filtros.FiltroBusquedaBitacoraLog;
import mx.ift.sns.modelo.pst.Proveedor;
import mx.ift.sns.modelo.usu.Usuario;
import mx.ift.sns.negocio.IBitacoraService;
import mx.ift.sns.negocio.psts.IProveedoresService;
import mx.ift.sns.negocio.usu.IUsuariosService;
import mx.ift.sns.utils.date.FechasUtils;
import mx.ift.sns.web.backend.ApplicationException;
import mx.ift.sns.web.backend.common.Errores;
import mx.ift.sns.web.backend.common.MensajesBean;

import org.primefaces.model.DefaultStreamedContent;
import org.primefaces.model.StreamedContent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Bean de Bitacora.
 */
@ManagedBean(name = "bitacoraBean")
@ViewScoped
public class BitacoraBean implements Serializable {

    /** UID Serialización. */
    private static final long serialVersionUID = 1L;

    /** Logger de la clase . */
    private static final Logger LOGGER = LoggerFactory.getLogger(BitacoraBean.class);

    /** Id mensajes error. */
    private static final String MSG_BIT = "MSG_ConsultarBitacoraLog";

    /** Servicio de Bitacora. */
    @EJB(mappedName = "BitacoraService")
    private IBitacoraService bitacoraService;

    /** Servicio de usuarios. */
    @EJB(mappedName = "UsuariosService")
    private IUsuariosService usuariosService;
    
    /** Servicio de proveedores. */
    @EJB(mappedName = "ProveedoresService")
    private IProveedoresService proveedoresService;

    /** Modelo de la tabla resumen. */
    private BitacoraLazyModel model;

    /** Fecha inicio busqueda. */
    private Date fechaInicio;

    /** Fecha fin busqueda. */
    private Date fechaFin;
    
    /** Modulo de busqueda. */
    private CatalogoModulo moduloSeleccionado;
    
    /** Submodulo de busqueda. */
    private CatalogoSubmodulo submoduloSeleccionado;
    
    /** Proveedor de busqueda. */
    private Proveedor proveedorSeleccionado;

    /** Usuario seleccionado. */
    private Usuario usuarioSeleccionado;

    /** Lista de usuarios. */
    private List<Usuario> listaUsuarios;

    /** Lista de modulos. */
    private List<CatalogoModulo> listaModulos;
    
    /** Lista de submodulos. */
    private List<CatalogoSubmodulo> listaSubmodulos;
    
    /** Lista de proveedores. */
    private List<Proveedor> listaProveedores;

    /** Filtro de busqueda. */
    private FiltroBusquedaBitacoraLog filtro;
    
    /** Activa el botón exportar si no hay resultados en la búsqueda. */
    private boolean emptySearch = true;

    /**
     * Inicializacion del bean.
     */
    @PostConstruct
    public void init() {
        LOGGER.debug("");

        try {
            filtro = new FiltroBusquedaBitacoraLog();
            model = new BitacoraLazyModel();
            model.setService(bitacoraService);
            model.setFiltro(filtro);
            
            emptySearch = model.getRowCount() == 0;

            listaUsuarios = usuariosService.findAllUsuarios();
            listaModulos = bitacoraService.findModulos();
            listaProveedores = proveedoresService.findAllProveedores();

            fechaFin = null;
            fechaInicio = null;
            usuarioSeleccionado = null;
            moduloSeleccionado = null;
            submoduloSeleccionado = null;
            proveedorSeleccionado = null;

        } catch (Exception e) {
            throw new ApplicationException();
        }
    }

    /**
     * Actualiza la busqueda.
     */
    public void buscar() {
        LOGGER.debug("");

        LOGGER.debug("{} {} {}", fechaInicio, fechaFin, usuarioSeleccionado);
        if (fechaInicio != null) {
            filtro.setFechaInicio(fechaInicio);
        }

        if (fechaFin != null) {
            filtro.setFechaFin(FechasUtils.dateToCalendarLastMomentOfDay(fechaFin).getTime());
        }

        if (usuarioSeleccionado != null) {
            filtro.setUsuario(usuarioSeleccionado);
        }

        if ((fechaInicio != null) && (fechaFin != null) && fechaInicio.after(fechaFin)) {
            MensajesBean.addErrorMsg(MSG_BIT, Errores.ERROR_0006);
        }
        
        if (moduloSeleccionado != null) {
            filtro.setModulo(moduloSeleccionado);
        }
        
        if (submoduloSeleccionado != null) {
            filtro.setSubmodulo(submoduloSeleccionado);
        }
        
        if (proveedorSeleccionado != null) {
            filtro.setProveedor(proveedorSeleccionado);
        }
        
        emptySearch = model.getRowCount() == 0;
    }

    /**
     * Limpia la busqueda.
     */
    public void limpiar() {
        LOGGER.debug("");

        fechaFin = null;
        fechaInicio = null;
        usuarioSeleccionado = null;
        moduloSeleccionado = null;
        submoduloSeleccionado = null;
        proveedorSeleccionado = null;

        filtro.clear();   
        emptySearch = model.getRowCount() == 0;
    }
    
    public void buscarSubmodulos() {
    	listaSubmodulos = bitacoraService.findSubmodulos(moduloSeleccionado.getIdModulo());
    }
    
    /**
     * Retorna el fichero excel del historico de series.
     * @return fichero municipios
     * @throws Exception error
     */
    public StreamedContent getArchivoBitacora() throws Exception {

        LOGGER.debug("");

        if (fechaFin == null && fechaInicio == null && usuarioSeleccionado == null && 
        		moduloSeleccionado == null && submoduloSeleccionado == null && proveedorSeleccionado == null) {
            MensajesBean.addErrorMsg(MSG_BIT, "Para poder exportar debe seleccionar al menos un filtro.", ""); 
        	return null;
        	
        }else {
        
	        InputStream stream = new ByteArrayInputStream(bitacoraService.getExportBitacora(filtro));
	        String docName = "bitacora.xlsx";
	        stream.close();
	        LOGGER.debug("docname {}", docName);
	        return new DefaultStreamedContent(stream,
	                "application/vnd.ms-excel", docName);
        }

    }

    /**
     * Modelo de la tabla resumen.
     * @return BitacoraLazyModel
     */
    public BitacoraLazyModel getModel() {
        return model;
    }

    /**
     * Modelo de la tabla resumen.
     * @param model BitacoraLazyModel
     */
    public void setModel(BitacoraLazyModel model) {
        this.model = model;
    }

    /**
     * Fecha inicio busqueda.
     * @return Date
     */
    public Date getFechaInicio() {
        return fechaInicio;
    }

    /**
     * Fecha inicio busqueda.
     * @param fechaInicio Date
     */
    public void setFechaInicio(Date fechaInicio) {
        this.fechaInicio = fechaInicio;
    }

    /**
     * Fecha fin busqueda.
     * @return Date
     */
    public Date getFechaFin() {
        return fechaFin;
    }

    /**
     * Fecha fin busqueda.
     * @param fechaFin Date
     */
    public void setFechaFin(Date fechaFin) {
        this.fechaFin = fechaFin;
    }

    /**
     * Usuario seleccionado.
     * @return Usuario
     */
    public Usuario getUsuarioSeleccionado() {
        return usuarioSeleccionado;
    }

    /**
     * Usuario seleccionado.
     * @param usuarioSeleccionado Usuario
     */
    public void setUsuarioSeleccionado(Usuario usuarioSeleccionado) {
        LOGGER.debug(" {}", usuarioSeleccionado);
        this.usuarioSeleccionado = usuarioSeleccionado;
    }
    
    

    public CatalogoModulo getModuloSeleccionado() {
		return moduloSeleccionado;
	}

	public void setModuloSeleccionado(CatalogoModulo moduloSeleccionado) {
		this.moduloSeleccionado = moduloSeleccionado;
	}

	public CatalogoSubmodulo getSubmoduloSeleccionado() {
		return submoduloSeleccionado;
	}

	public void setSubmoduloSeleccionado(CatalogoSubmodulo submoduloSeleccionado) {
		this.submoduloSeleccionado = submoduloSeleccionado;
	}

	public Proveedor getProveedorSeleccionado() {
		return proveedorSeleccionado;
	}

	public void setProveedorSeleccionado(Proveedor proveedorSeleccionado) {
		this.proveedorSeleccionado = proveedorSeleccionado;
	}

	/**
     * Lista de usuarios.
     * @return List<Usuario>
     */
    public List<Usuario> getListaUsuarios() {
        return listaUsuarios;
    }

    /**
     * Lista de usuarios.
     * @param listaUsuarios List<Usuario>
     */
    public void setListaUsuarios(List<Usuario> listaUsuarios) {
        this.listaUsuarios = listaUsuarios;
    }

	public List<CatalogoModulo> getListaModulos() {
		return listaModulos;
	}

	public void setListaModulos(List<CatalogoModulo> listaModulos) {
		this.listaModulos = listaModulos;
	}

	public List<CatalogoSubmodulo> getListaSubmodulos() {
		return listaSubmodulos;
	}

	public void setListaSubmodulos(List<CatalogoSubmodulo> listaSubmodulos) {
		this.listaSubmodulos = listaSubmodulos;
	}

	public List<Proveedor> getListaProveedores() {
		return listaProveedores;
	}

	public void setListaProveedores(List<Proveedor> listaProveedores) {
		this.listaProveedores = listaProveedores;
	}

	public boolean isEmptySearch() {
		return emptySearch;
	}

	public void setEmptySearch(boolean emptySearch) {
		this.emptySearch = emptySearch;
	}
	
}
