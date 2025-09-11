package mx.ift.sns.modelo.filtros;

import java.io.Serializable;
import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;

import mx.ift.sns.modelo.pst.Proveedor;
import mx.ift.sns.modelo.solicitud.EstadoSolicitud;

/**
 * Clase auxiliar para búsqueda de solicitudes genérica. Contiene los filtros que negocio enviará a los DAOS para que
 * construya las querys. Cada variable asignada se considerará un filtro a satisfacer.
 */
public class FiltroBusquedaSolicitudesRedistNng implements Serializable {

	/** Serial UID. */
	private static final long serialVersionUID = 990072470564175545L;

    /** Se utiliza para distinguir que el campo se encuentra en la tabla de SOL_SOLICITUD */
    private static final String SOL_SOLICITUD = "sl";

    /** Se utiliza para distinguir que el campo se encuentra en la tabla de SOLICITUD_INTEGRACION_CIR_RED_ESP_NNG */
    private static final String SOLICITUD_INTEGRACION_CIR_RED_ESP_NNG = "sic";

    /** Se utiliza para distinguir que el campo se encuentra en la tabla de NNG_INTEGRACION_CIR_SOLICITADOS_RED_ESP */
    private static final String NNG_INTEGRACION_CIR_SOLICITADOS_RED_ESP = "mcs";
	
    /** Se utiliza para distinguir que el campo se encuentra en la tabla de SOLICITUD_INTEGRACION_CIR_RED_BLO_NNG */
    private static final String SOLICITUD_INTEGRACION_CIR_RED_BLO_NNG = "sic";

    /** Se utiliza para distinguir que el campo se encuentra en la tabla de NNG_INTEGRACION_CIR_SOLICITADOS_RED_BLO */
    private static final String NNG_INTEGRACION_CIR_SOLICITADOS_RED_BLO = "mcs";

    /** Constante para identificar el origen de tabla SOL_OFICIO */
    private static final String NG_OFICIOS = "so";
    
	/** Consecutivo, entero de 9 dígitos (String) en la tabla. */
    private String consecutivo;
    
    /** Proveedor de servicios PST. */
    private Proveedor proveedor;
    
    /** Rango inicio Fecha Redistribución. */
    private Date fechaRedistribucionDesde;

    /** Rango final Fecha Autorización. */
    private Date fechaRedistribucionHasta;

    /** Estado de solicitud. */
    private EstadoSolicitud estado;

    /** Número de oficio del PST Solicitante. */
    private String oficioPstSolicitante;

    /** Identificador de la serie. */
    private BigDecimal sna;

    /** Identificador clave de servicio. */
    private BigDecimal claveServicio;

    /** Folio de la ventanilla electronica, viene siendo el id_tramite_control en la BD */
    private BigDecimal folioVE;
    
    /** Identificador del estado de solicitud. */
    private String idEstadoSolicitud;

    /** Identificador del PST solicitante */
    private Integer idPSTSolicitante;

    /** Rango inicio fchSolicitud. */
    private Date fechaSolicitudDesde;

    /** Rango final fchSolicitud. */
    private Date fechaSolicitudHasta;

    /** Rango inicio fecha Asignación. */
    private Date fechaAsignacionDesde;

    /** Rango final fecha Asignación. */
    private Date fechaAsignacionHasta;

    /** Fecha de Oficio. */
    private Date fechaOficio;

    /** Identificador del tipo de oficio */
    private Integer idTipoDestinatario;

    
    /** Formateador de fechas. */
    private SimpleDateFormat formateador = new SimpleDateFormat("dd/MM/yyyy");

    /** Indica si se ha de utilizar paginación en la búsqueda. */
    private boolean usarPaginacion = false;

    /** Usando paginación, indica en el número de bloque. */
    private int numeroPagina = 0;

    /** Usando paginación, indica el número de resultados por bloque. */
    private int resultadosPagina = 10;

    /** Cliente de la numeración. */
    private String cliente;
    
    
    /** Limpia los filtros. */
    public void clear() {
        consecutivo = null;
        proveedor = null;
        usarPaginacion = false;
        numeroPagina = 0;
        resultadosPagina = 0;
        claveServicio = null;
        estado = null;
        sna = null;
        fechaRedistribucionDesde = null;
        fechaRedistribucionHasta = null;
        oficioPstSolicitante = null;
        folioVE = null;
        cliente = null;
        idEstadoSolicitud = null;
        idPSTSolicitante = null;
        fechaSolicitudDesde = null;
        fechaSolicitudHasta = null;
        fechaAsignacionDesde = null;
        fechaAsignacionHasta = null;
        fechaOficio = null;
        idTipoDestinatario = null;
    }

    /**
     * Genera una lista con los filtros que se han definido.
     * @return Lista de objetos FiltroBusqueda con la información solicitada
     */
    public ArrayList<FiltroBusqueda> getListaFiltrosSolicitudCambioConRedEspNng() {
  
    	ArrayList<FiltroBusqueda> filtros = new ArrayList<FiltroBusqueda>();

    	if (idEstadoSolicitud != null) {
	   		FiltroBusqueda filtro = new FiltroBusqueda();
            filtro.setCampo("ID_ESTADO_SOLICITUD", SOL_SOLICITUD);
            filtro.setValor(idEstadoSolicitud, String.class);
            filtros.add(filtro);
	   	}
    	
    	if (consecutivo != null) {
            FiltroBusqueda filtro = new FiltroBusqueda();
            filtro.setCampo("ID_SOL_SOLICITUD", SOLICITUD_INTEGRACION_CIR_RED_ESP_NNG);
            filtro.setValor(consecutivo, Integer.class);
            filtros.add(filtro);
        }
    	
    	if (folioVE != null) {
            FiltroBusqueda filtro = new FiltroBusqueda();
            filtro.setCampo("ID_TRAMITE_CONTROL", SOL_SOLICITUD);
            filtro.setValor(folioVE.intValue(), Integer.class);
            filtros.add(filtro);
        }

    	if (idPSTSolicitante != null) {
            FiltroBusqueda filtro = new FiltroBusqueda();
            filtro.setCampo("ID_PST_SOLICITANTE", SOL_SOLICITUD);
            filtro.setValor(idPSTSolicitante, Integer.class);
            filtros.add(filtro);
        }

    	if (fechaSolicitudDesde != null) {
            FiltroBusqueda filtro = new FiltroBusqueda();
            filtro.setCampo("FECHA_SOLICITUD", SOL_SOLICITUD);
            filtro.setValor(formateador.format(fechaSolicitudDesde), Date.class);
            filtro.setFechaDesde(true);
            filtros.add(filtro);
       }

	   	if (fechaSolicitudHasta != null) {
	           FiltroBusqueda filtro = new FiltroBusqueda();
	           filtro.setCampo("FECHA_SOLICITUD", SOL_SOLICITUD);
	           filtro.setValor(formateador.format(fechaSolicitudHasta), Date.class);
	           filtro.setFechaHasta(true);
	           filtros.add(filtro);
	   	}

	   	if (fechaAsignacionDesde != null) {
            FiltroBusqueda filtro = new FiltroBusqueda();
            filtro.setCampo("FECHA_ASIGNACION", SOL_SOLICITUD);
            filtro.setValor(formateador.format(fechaAsignacionDesde), Date.class);
            filtro.setFechaDesde(true);
            filtros.add(filtro);
    	}
    	
    	if (fechaAsignacionHasta != null) {
            FiltroBusqueda filtro = new FiltroBusqueda();
            filtro.setCampo("FECHA_ASIGNACION", SOL_SOLICITUD);
            filtro.setValor(formateador.format(fechaAsignacionHasta), Date.class);
            filtro.setFechaHasta(true);
            filtros.add(filtro);
    	}

    	return filtros;
    }
    
    /**
     * Genera una lista con los filtros que se han definido.
     * @return Lista de objetos FiltroBusqueda con la información solicitada
     */
    public ArrayList<FiltroBusqueda> getListaSubFiltrosSolicitudCambioConRedEspNng() {

    	ArrayList<FiltroBusqueda> filtros = new ArrayList<FiltroBusqueda>();
    	
    	if (sna != null) {
            FiltroBusqueda filtro = new FiltroBusqueda();
            filtro.setCampo("SNA", NNG_INTEGRACION_CIR_SOLICITADOS_RED_ESP);
            filtro.setValor(sna.intValue(), Integer.class);
            filtros.add(filtro);
        }

    	if (claveServicio != null) {
            FiltroBusqueda filtro = new FiltroBusqueda();
            filtro.setCampo("ID_CLAVE_SERVICIO", NNG_INTEGRACION_CIR_SOLICITADOS_RED_ESP);
            filtro.setValor(claveServicio.intValue(), Integer.class);
            filtros.add(filtro);
        }

    	return filtros;
    }

    /**
     * Genera una lista con los filtros que se han definido para solicitudes 
     * de Cambio de RED de NNGESP en especifico para la tabla de SOL_OFICIO
     * 
     * @return Lista de objetos FiltroBusqueda con la información solicitada
     */
    public ArrayList<FiltroBusqueda> getListaSubFiltrosOficiosCambioCambioConRedEspNng() {

    	ArrayList<FiltroBusqueda> filtros = new ArrayList<FiltroBusqueda>();

    	if (fechaOficio != null) {
            FiltroBusqueda filtro = new FiltroBusqueda();
            filtro.setCampo("FECHA_OFICIO", NG_OFICIOS);
            filtro.setValor(formateador.format(fechaOficio), Date.class);
            filtros.add(filtro);
        }
    	
    	if (idTipoDestinatario != null) {
            FiltroBusqueda filtro = new FiltroBusqueda();
            filtro.setCampo("ID_TIPO_DESTINATARIO", NG_OFICIOS);
            filtro.setValor(idTipoDestinatario, Integer.class);
            filtros.add(filtro);
        }
    	
    	return filtros;
    }

    /**
     * Genera una lista con los filtros que se han definido.
     * @return Lista de objetos FiltroBusqueda con la información solicitada
     */
    public ArrayList<FiltroBusqueda> getListaFiltrosSolicitudCambioConRedBloNng() {
  
    	ArrayList<FiltroBusqueda> filtros = new ArrayList<FiltroBusqueda>();

    	if (idEstadoSolicitud != null) {
	   		FiltroBusqueda filtro = new FiltroBusqueda();
            filtro.setCampo("ID_ESTADO_SOLICITUD", SOL_SOLICITUD);
            filtro.setValor(idEstadoSolicitud, String.class);
            filtros.add(filtro);
	   	}
    	
    	if (consecutivo != null) {
            FiltroBusqueda filtro = new FiltroBusqueda();
            filtro.setCampo("ID_SOL_SOLICITUD", SOLICITUD_INTEGRACION_CIR_RED_BLO_NNG);
            filtro.setValor(consecutivo, Integer.class);
            filtros.add(filtro);
        }
    	
    	if (folioVE != null) {
            FiltroBusqueda filtro = new FiltroBusqueda();
            filtro.setCampo("ID_TRAMITE_CONTROL", SOL_SOLICITUD);
            filtro.setValor(folioVE.intValue(), Integer.class);
            filtros.add(filtro);
        }

    	if (idPSTSolicitante != null) {
            FiltroBusqueda filtro = new FiltroBusqueda();
            filtro.setCampo("ID_PST_SOLICITANTE", SOL_SOLICITUD);
            filtro.setValor(idPSTSolicitante, Integer.class);
            filtros.add(filtro);
        }

    	if (fechaSolicitudDesde != null) {
            FiltroBusqueda filtro = new FiltroBusqueda();
            filtro.setCampo("FECHA_SOLICITUD", SOL_SOLICITUD);
            filtro.setValor(formateador.format(fechaSolicitudDesde), Date.class);
            filtro.setFechaDesde(true);
            filtros.add(filtro);
       }

	   	if (fechaSolicitudHasta != null) {
	           FiltroBusqueda filtro = new FiltroBusqueda();
	           filtro.setCampo("FECHA_SOLICITUD", SOL_SOLICITUD);
	           filtro.setValor(formateador.format(fechaSolicitudHasta), Date.class);
	           filtro.setFechaHasta(true);
	           filtros.add(filtro);
	   	}

	   	if (fechaAsignacionDesde != null) {
            FiltroBusqueda filtro = new FiltroBusqueda();
            filtro.setCampo("FECHA_ASIGNACION", SOL_SOLICITUD);
            filtro.setValor(formateador.format(fechaAsignacionDesde), Date.class);
            filtro.setFechaDesde(true);
            filtros.add(filtro);
    	}
    	
    	if (fechaAsignacionHasta != null) {
            FiltroBusqueda filtro = new FiltroBusqueda();
            filtro.setCampo("FECHA_ASIGNACION", SOL_SOLICITUD);
            filtro.setValor(formateador.format(fechaAsignacionHasta), Date.class);
            filtro.setFechaHasta(true);
            filtros.add(filtro);
    	}

    	return filtros;
    }
    
    /**
     * Genera una lista con los filtros que se han definido.
     * @return Lista de objetos FiltroBusqueda con la información solicitada
     */
    public ArrayList<FiltroBusqueda> getListaSubFiltrosSolicitudCambioConRedBloNng() {

    	ArrayList<FiltroBusqueda> filtros = new ArrayList<FiltroBusqueda>();
    	
    	if (sna != null) {
            FiltroBusqueda filtro = new FiltroBusqueda();
            filtro.setCampo("SNA", NNG_INTEGRACION_CIR_SOLICITADOS_RED_BLO);
            filtro.setValor(sna.intValue(), Integer.class);
            filtros.add(filtro);
        }

    	if (claveServicio != null) {
            FiltroBusqueda filtro = new FiltroBusqueda();
            filtro.setCampo("ID_CLAVE_SERVICIO", NNG_INTEGRACION_CIR_SOLICITADOS_RED_BLO);
            filtro.setValor(claveServicio.intValue(), Integer.class);
            filtros.add(filtro);
        }
   
    	if (cliente != null) {
            FiltroBusqueda filtro = new FiltroBusqueda();
            filtro.setCampo("CLIENTE", NNG_INTEGRACION_CIR_SOLICITADOS_RED_BLO);
            filtro.setValor(cliente, String.class);
            filtros.add(filtro);
        }

    	return filtros;
    }

    /**
     * Genera una lista con los filtros que se han definido para solicitudes 
     * de Cambio de RED de NNGBLO en especifico para la tabla de SOL_OFICIO
     * 
     * @return Lista de objetos FiltroBusqueda con la información solicitada
     */
    public ArrayList<FiltroBusqueda> getListaSubFiltrosOficiosCambioCambioConRedBloNng() {

    	ArrayList<FiltroBusqueda> filtros = new ArrayList<FiltroBusqueda>();

    	if (fechaOficio != null) {
            FiltroBusqueda filtro = new FiltroBusqueda();
            filtro.setCampo("FECHA_OFICIO", NG_OFICIOS);
            filtro.setValor(formateador.format(fechaOficio), Date.class);
            filtros.add(filtro);
        }
    	
    	if (idTipoDestinatario != null) {
            FiltroBusqueda filtro = new FiltroBusqueda();
            filtro.setCampo("ID_TIPO_DESTINATARIO", NG_OFICIOS);
            filtro.setValor(idTipoDestinatario, Integer.class);
            filtros.add(filtro);
        }
    	
    	return filtros;
    }
    
	/**
	 * @return the consecutivo
	 */
	public String getConsecutivo() {
		return consecutivo;
	}

	/**
	 * @param consecutivo the consecutivo to set
	 */
	public void setConsecutivo(String consecutivo) {
		this.consecutivo = consecutivo;
	}

	/**
	 * @return the proveedor
	 */
	public Proveedor getProveedor() {
		return proveedor;
	}

	/**
	 * @param proveedor the proveedor to set
	 */
	public void setProveedor(Proveedor proveedor) {
		this.proveedor = proveedor;
	}

	/**
	 * @return the fechaRedistribucionDesde
	 */
	public Date getFechaRedistribucionDesde() {
		return fechaRedistribucionDesde;
	}

	/**
	 * @param fechaRedistribucionDesde the fechaRedistribucionDesde to set
	 */
	public void setFechaRedistribucionDesde(Date fechaRedistribucionDesde) {
		this.fechaRedistribucionDesde = fechaRedistribucionDesde;
	}

	/**
	 * @return the fechaRedistribucionHasta
	 */
	public Date getFechaRedistribucionHasta() {
		return fechaRedistribucionHasta;
	}

	/**
	 * @param fechaRedistribucionHasta the fechaRedistribucionHasta to set
	 */
	public void setFechaRedistribucionHasta(Date fechaRedistribucionHasta) {
		this.fechaRedistribucionHasta = fechaRedistribucionHasta;
	}

	/**
	 * @return the estado
	 */
	public EstadoSolicitud getEstado() {
		return estado;
	}

	/**
	 * @param estado the estado to set
	 */
	public void setEstado(EstadoSolicitud estado) {
		this.estado = estado;
	}

	/**
	 * @return the oficioPstSolicitante
	 */
	public String getOficioPstSolicitante() {
		return oficioPstSolicitante;
	}

	/**
	 * @param oficioPstSolicitante the oficioPstSolicitante to set
	 */
	public void setOficioPstSolicitante(String oficioPstSolicitante) {
		this.oficioPstSolicitante = oficioPstSolicitante;
	}

	/**
	 * @return the sna
	 */
	public BigDecimal getSna() {
		return sna;
	}

	/**
	 * @param sna the sna to set
	 */
	public void setSna(BigDecimal sna) {
		this.sna = sna;
	}

	/**
	 * @return the folioVE
	 */
	public BigDecimal getFolioVE() {
		return folioVE;
	}

	/**
	 * @param folioVE the folioVE to set
	 */
	public void setFolioVE(BigDecimal folioVE) {
		this.folioVE = folioVE;
	}

	/**
	 * @return the formateador
	 */
	public SimpleDateFormat getFormateador() {
		return formateador;
	}

	/**
	 * @param formateador the formateador to set
	 */
	public void setFormateador(SimpleDateFormat formateador) {
		this.formateador = formateador;
	}

	/**
	 * @return the usarPaginacion
	 */
	public boolean isUsarPaginacion() {
		return usarPaginacion;
	}

	/**
	 * @param usarPaginacion the usarPaginacion to set
	 */
	public void setUsarPaginacion(boolean usarPaginacion) {
		this.usarPaginacion = usarPaginacion;
	}

	/**
	 * @return the numeroPagina
	 */
	public int getNumeroPagina() {
		return numeroPagina;
	}

	/**
	 * @param numeroPagina the numeroPagina to set
	 */
	public void setNumeroPagina(int numeroPagina) {
		this.numeroPagina = numeroPagina;
	}

	/**
	 * @return the resultadosPagina
	 */
	public int getResultadosPagina() {
		return resultadosPagina;
	}

	/**
	 * @param resultadosPagina the resultadosPagina to set
	 */
	public void setResultadosPagina(int resultadosPagina) {
		this.resultadosPagina = resultadosPagina;
	}

	/**
	 * @return the idEstadoSolicitud
	 */
	public String getIdEstadoSolicitud() {
		return idEstadoSolicitud;
	}

	/**
	 * @param idEstadoSolicitud the idEstadoSolicitud to set
	 */
	public void setIdEstadoSolicitud(String idEstadoSolicitud) {
		this.idEstadoSolicitud = idEstadoSolicitud;
	}

	/**
	 * @return the idPSTSolicitante
	 */
	public Integer getIdPSTSolicitante() {
		return idPSTSolicitante;
	}

	/**
	 * @param idPSTSolicitante the idPSTSolicitante to set
	 */
	public void setIdPSTSolicitante(Integer idPSTSolicitante) {
		this.idPSTSolicitante = idPSTSolicitante;
	}

	/**
	 * @return the fechaSolicitudDesde
	 */
	public Date getFechaSolicitudDesde() {
		return fechaSolicitudDesde;
	}

	/**
	 * @param fechaSolicitudDesde the fechaSolicitudDesde to set
	 */
	public void setFechaSolicitudDesde(Date fechaSolicitudDesde) {
		this.fechaSolicitudDesde = fechaSolicitudDesde;
	}

	/**
	 * @return the fechaSolicitudHasta
	 */
	public Date getFechaSolicitudHasta() {
		return fechaSolicitudHasta;
	}

	/**
	 * @param fechaSolicitudHasta the fechaSolicitudHasta to set
	 */
	public void setFechaSolicitudHasta(Date fechaSolicitudHasta) {
		this.fechaSolicitudHasta = fechaSolicitudHasta;
	}

	/**
	 * @return the fechaAsignacionDesde
	 */
	public Date getFechaAsignacionDesde() {
		return fechaAsignacionDesde;
	}

	/**
	 * @param fechaAsignacionDesde the fechaAsignacionDesde to set
	 */
	public void setFechaAsignacionDesde(Date fechaAsignacionDesde) {
		this.fechaAsignacionDesde = fechaAsignacionDesde;
	}

	/**
	 * @return the fechaAsignacionHasta
	 */
	public Date getFechaAsignacionHasta() {
		return fechaAsignacionHasta;
	}

	/**
	 * @param fechaAsignacionHasta the fechaAsignacionHasta to set
	 */
	public void setFechaAsignacionHasta(Date fechaAsignacionHasta) {
		this.fechaAsignacionHasta = fechaAsignacionHasta;
	}

	/**
	 * @return the claveServicio
	 */
	public BigDecimal getClaveServicio() {
		return claveServicio;
	}

	/**
	 * @param claveServicio the claveServicio to set
	 */
	public void setClaveServicio(BigDecimal claveServicio) {
		this.claveServicio = claveServicio;
	}

	/**
	 * @return the cliente
	 */
	public String getCliente() {
		return cliente;
	}

	/**
	 * @param cliente the cliente to set
	 */
	public void setCliente(String cliente) {
		this.cliente = cliente;
	}

	/**
	 * @return the fechaOficio
	 */
	public Date getFechaOficio() {
		return fechaOficio;
	}

	/**
	 * @param fechaOficio the fechaOficio to set
	 */
	public void setFechaOficio(Date fechaOficio) {
		this.fechaOficio = fechaOficio;
	}

	/**
	 * @return the idTipoDestinatario
	 */
	public Integer getIdTipoDestinatario() {
		return idTipoDestinatario;
	}

	/**
	 * @param idTipoDestinatario the idTipoDestinatario to set
	 */
	public void setIdTipoDestinatario(Integer idTipoDestinatario) {
		this.idTipoDestinatario = idTipoDestinatario;
	}

}
