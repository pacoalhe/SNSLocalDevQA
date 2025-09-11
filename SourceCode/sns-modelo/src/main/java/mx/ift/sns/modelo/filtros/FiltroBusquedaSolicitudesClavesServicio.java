package mx.ift.sns.modelo.filtros;

import java.io.Serializable;
import java.math.BigDecimal;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import mx.ift.sns.modelo.cauto.CatClaveServicio;
import mx.ift.sns.modelo.central.Estatus;
import mx.ift.sns.modelo.nng.ClaveServicio;
import mx.ift.sns.modelo.oficios.TipoDestinatario;
import mx.ift.sns.modelo.pst.Proveedor;
import mx.ift.sns.modelo.solicitud.EstadoSolicitud;

/**
 * Clase auxiliar para búsqueda de solicitudes genérica. Contiene los filtros que negocio enviará a los DAOS para que
 * construya las querys. Cada variable asignada se considerará un filtro a satisfacer.
 */
public class FiltroBusquedaSolicitudesClavesServicio implements Serializable {
	
	/** Serial UID. */
	private static final long serialVersionUID = -8977849359793760702L;
	/** Logger de la clase. */
    private static final Logger LOGGER = LoggerFactory.getLogger(FiltroBusquedaSolicitudesClavesServicio.class);
	/** Tipo de oficio */
    private TipoDestinatario tipoOficio;
    /** Consecutivo, entero de 9 dígitos (String) en la tabla. */
    private String consecutivo;
    /** Proveedor de servicios PST. */
    private Proveedor proveedor;
    /** Rango inicio fechaCreacionDesde. */
    private Date fechaCreacionDesde;
    /** Rango final fechaCreacionHasta. */
    private Date fechaCreacionHasta;
    /** Rango inicio fechaModificacionDesde. */
    private Date fechaModificacionDesde;
    /** Rango final fechaModificacionHasta. */
    private Date fechaModificacionHasta;
    /** Rango inicio fechaBajaDesde. */
    private Date fechaBajaDesde;
    /** Rango final fechaBajaHasta. */
    private Date fechaBajaHasta;
    /** Rango inicio fechaSolicitudDesde. */
    private Date fechaSolicitudDesde;
    /** Rango final fechaSolicitudHasta. */
    private Date fechaSolicitudHasta;
    /** Estado de solicitud. */
    private EstadoSolicitud estadoSolicitiud;
    /** Número de oficio del PST Solicitante. */
    private String oficioPstSolicitante;
    /** Folio de la ventanilla electronica, viene siendo el id_tramite_control en la BD */
    private BigDecimal folioVE;
    /** Clave de servicio. */
    private ClaveServicio claveServicio;
    /** Estatus de clave de servicio. */
    private Estatus estatusClave;
    /** Fecha de Oficio. */
    private Date fechaOficio;
    
    /** Indica si se ha de utilizar paginación en la búsqueda. */
    private boolean usarPaginacion = false;
    /** Usando paginación, indica en el número de bloque. */
    private int numeroPagina = 0;
    /** Usando paginación, indica el número de resultados por bloque. */
    private int resultadosPagina = 10;


    /** Formateador de fechas. */
    private SimpleDateFormat formateador = new SimpleDateFormat("dd/MM/yyyy");
    
	/**
     * Genera una lista con los filtros que se han definido.
     * @return Lista de pares (clave, valor)
     * @throws Exception exception
     */
    public ArrayList<FiltroBusqueda> getListaFiltrosSolicitudClaveServicioNng() throws Exception {

        ArrayList<FiltroBusqueda> filtros = new ArrayList<FiltroBusqueda>();

        if (tipoOficio != null) {
        	FiltroBusqueda filtro = new FiltroBusqueda();
            filtro.setCampo("tipoDestinatario", "of");
            filtro.setValor(tipoOficio, TipoDestinatario.class);
            filtros.add(filtro);
        }
        
        if (consecutivo != null) {
            FiltroBusqueda filtro = new FiltroBusqueda();
            filtro.setCampo("id", "sl");
            filtro.setValor(new BigDecimal(consecutivo), BigDecimal.class);
            filtros.add(filtro);
        }

        if (proveedor != null) {
            FiltroBusqueda filtro = new FiltroBusqueda();
            filtro.setCampo("proveedorSolicitante", "sl");
            filtro.setValor(proveedor, Proveedor.class);
            filtros.add(filtro);
        }

        if (fechaSolicitudDesde != null) {
            try {
                FiltroBusqueda filtro = new FiltroBusqueda();
                filtro.setCampo("fechaSolicitud", "sl");
                filtro.setValor(formateador.parse(formateador.format(fechaSolicitudDesde)), Date.class);
                filtro.setFechaDesde(true);
                filtros.add(filtro);
            } catch (ParseException e) {
                LOGGER.error("Fecha incorrecta: " + fechaSolicitudDesde.toString());
            }
        }

        if (fechaSolicitudHasta != null) {
        	try {
	        	FiltroBusqueda filtro = new FiltroBusqueda();
	            filtro.setCampo("fechaSolicitud", "sl");
	            filtro.setValor(formateador.parse(formateador.format(fechaSolicitudHasta)), Date.class);
	            filtro.setFechaHasta(true);
	            filtros.add(filtro);
        	} catch (ParseException e) {
                LOGGER.error("Fecha incorrecta: " + fechaSolicitudHasta.toString());
            }
        }
        
        if (fechaCreacionDesde != null) {
            try {
                FiltroBusqueda filtro = new FiltroBusqueda();
                filtro.setCampo("fechaCreacion", "ca");
                filtro.setValor(formateador.parse(formateador.format(fechaCreacionDesde)), Date.class);
                filtro.setFechaDesde(true);
                filtros.add(filtro);
            } catch (ParseException e) {
                LOGGER.error("Fecha incorrecta: " + fechaCreacionDesde.toString());
            }
        }

        if (fechaCreacionHasta != null) {
        	try {
	        	FiltroBusqueda filtro = new FiltroBusqueda();
	            filtro.setCampo("fechaCreacion", "ca");
	            filtro.setValor(formateador.parse(formateador.format(fechaCreacionHasta)), Date.class);
	            filtro.setFechaHasta(true);
	            filtros.add(filtro);
        	} catch (ParseException e) {
                LOGGER.error("Fecha incorrecta: " + fechaCreacionHasta.toString());
            }
        }
        
        if (fechaModificacionDesde != null) {
            try {
                FiltroBusqueda filtro = new FiltroBusqueda();
                filtro.setCampo("fechaModificacion", "ca");
                filtro.setValor(formateador.parse(formateador.format(fechaModificacionDesde)), Date.class);
                filtro.setFechaDesde(true);
                filtros.add(filtro);
            } catch (ParseException e) {
                LOGGER.error("Fecha incorrecta: " + fechaModificacionDesde.toString());
            }
        }

        if (fechaModificacionHasta != null) {
        	try {
	        	FiltroBusqueda filtro = new FiltroBusqueda();
	            filtro.setCampo("fechaModificacion", "ca");
	            filtro.setValor(formateador.parse(formateador.format(fechaModificacionHasta)), Date.class);
	            filtro.setFechaHasta(true);
	            filtros.add(filtro);
        	} catch (ParseException e) {
                LOGGER.error("Fecha incorrecta: " + fechaModificacionHasta.toString());
            }
        }

        if (fechaBajaDesde != null) {
            try {
                FiltroBusqueda filtro = new FiltroBusqueda();
                filtro.setCampo("fechaBaja", "ca");
                filtro.setValor(formateador.parse(formateador.format(fechaBajaDesde)), Date.class);
                filtro.setFechaDesde(true);
                filtros.add(filtro);
            } catch (ParseException e) {
                LOGGER.error("Fecha incorrecta: " + fechaBajaDesde.toString());
            }
        }

        if (fechaBajaHasta != null) {
        	try {
	        	FiltroBusqueda filtro = new FiltroBusqueda();
	            filtro.setCampo("fechaBaja", "ca");
	            filtro.setValor(formateador.parse(formateador.format(fechaBajaHasta)), Date.class);
	            filtro.setFechaHasta(true);
	            filtros.add(filtro);
        	} catch (ParseException e) {
                LOGGER.error("Fecha incorrecta: " + fechaBajaHasta.toString());
            }
        }
        
        if (estadoSolicitiud != null) {
            FiltroBusqueda filtro = new FiltroBusqueda();
            filtro.setCampo("estadoSolicitud", "sl");
            filtro.setValor(estadoSolicitiud, EstadoSolicitud.class);
            filtros.add(filtro);
        }

        if (estatusClave != null) {
        	FiltroBusqueda filtro = new FiltroBusqueda();
            filtro.setCampo("estatus", "ca");
            filtro.setValor(estatusClave, Estatus.class);
            filtros.add(filtro);
        }

        if (oficioPstSolicitante != null) {
            FiltroBusqueda filtro = new FiltroBusqueda();
            filtro.setCampo("numOficioSolicitante", "sl");
            filtro.setValor(oficioPstSolicitante, String.class);
            filtros.add(filtro);
        }

        if (folioVE != null) {
            FiltroBusqueda filtro = new FiltroBusqueda();
            filtro.setCampo("idTramiteControl", "sl");
            filtro.setValor(folioVE, BigDecimal.class);
            filtros.add(filtro);
        }

        if (claveServicio != null) {
            FiltroBusqueda filtro = new FiltroBusqueda();
            filtro.setCampo("claveSolicitada", "sl");
            filtro.setValor(claveServicio, CatClaveServicio.class);
            filtros.add(filtro);
        }

        if (fechaOficio != null) {
            try {
                FiltroBusqueda filtro = new FiltroBusqueda();
                filtro.setCampo("fechaOficio", "of");
                filtro.setValor(formateador.parse(formateador.format(fechaOficio)), Date.class);
                filtros.add(filtro);
            } catch (ParseException e) {
                LOGGER.error("Fecha oficio incorrecta: " + fechaOficio.toString());
            }
        }

        if (tipoOficio != null) {
        	FiltroBusqueda filtro = new FiltroBusqueda();
            filtro.setCampo("tipoDestinatario", "of");
            filtro.setValor(tipoOficio, TipoDestinatario.class);
            filtros.add(filtro);
        }

        return filtros;
    }

    /** Limpia los filtros. */
    public void clear() {
    	usarPaginacion = false;
        numeroPagina = 0;
        resultadosPagina = 0;
    	
    	consecutivo = null;
    	folioVE = null;
    	proveedor = null;
    	estadoSolicitiud = null;
    	oficioPstSolicitante = null;
    	claveServicio = null;
    	estatusClave = null;
    	fechaCreacionDesde = null;
    	fechaCreacionHasta = null;
    	fechaModificacionDesde = null;
    	fechaModificacionHasta = null;
    	fechaBajaDesde = null;
    	fechaBajaHasta = null;
    	fechaSolicitudDesde = null;
    	fechaSolicitudHasta = null;
    	fechaOficio = null;
    	tipoOficio = null;
    }

	/**
	 * @return the tipoOficio
	 */
	public TipoDestinatario getTipoOficio() {
		return tipoOficio;
	}

	/**
	 * @param tipoOficio the tipoOficio to set
	 */
	public void setTipoOficio(TipoDestinatario tipoOficio) {
		this.tipoOficio = tipoOficio;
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
	 * @return the estadoSolicitiud
	 */
	public EstadoSolicitud getEstadoSolicitiud() {
		return estadoSolicitiud;
	}

	/**
	 * @param estadoSolicitiud the estadoSolicitiud to set
	 */
	public void setEstadoSolicitiud(EstadoSolicitud estadoSolicitiud) {
		this.estadoSolicitiud = estadoSolicitiud;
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
	 * @return the claveServicio
	 */
	public ClaveServicio getClaveServicio() {
		return claveServicio;
	}

	/**
	 * @param claveServicio the claveServicio to set
	 */
	public void setClaveServicio(ClaveServicio claveServicio) {
		this.claveServicio = claveServicio;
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
	 * @return the serialversionuid
	 */
	public static long getSerialversionuid() {
		return serialVersionUID;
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
	 * @return the fechaCreacionDesde
	 */
	public Date getFechaCreacionDesde() {
		return fechaCreacionDesde;
	}

	/**
	 * @param fechaCreacionDesde the fechaCreacionDesde to set
	 */
	public void setFechaCreacionDesde(Date fechaCreacionDesde) {
		this.fechaCreacionDesde = fechaCreacionDesde;
	}

	/**
	 * @return the fechaCreacionHasta
	 */
	public Date getFechaCreacionHasta() {
		return fechaCreacionHasta;
	}

	/**
	 * @param fechaCreacionHasta the fechaCreacionHasta to set
	 */
	public void setFechaCreacionHasta(Date fechaCreacionHasta) {
		this.fechaCreacionHasta = fechaCreacionHasta;
	}

	/**
	 * @return the fechaModificacionDesde
	 */
	public Date getFechaModificacionDesde() {
		return fechaModificacionDesde;
	}

	/**
	 * @param fechaModificacionDesde the fechaModificacionDesde to set
	 */
	public void setFechaModificacionDesde(Date fechaModificacionDesde) {
		this.fechaModificacionDesde = fechaModificacionDesde;
	}

	/**
	 * @return the fechaModificacionHasta
	 */
	public Date getFechaModificacionHasta() {
		return fechaModificacionHasta;
	}

	/**
	 * @param fechaModificacionHasta the fechaModificacionHasta to set
	 */
	public void setFechaModificacionHasta(Date fechaModificacionHasta) {
		this.fechaModificacionHasta = fechaModificacionHasta;
	}

	/**
	 * @return the fechaBajaDesde
	 */
	public Date getFechaBajaDesde() {
		return fechaBajaDesde;
	}

	/**
	 * @param fechaBajaDesde the fechaBajaDesde to set
	 */
	public void setFechaBajaDesde(Date fechaBajaDesde) {
		this.fechaBajaDesde = fechaBajaDesde;
	}

	/**
	 * @return the fechaBajaHasta
	 */
	public Date getFechaBajaHasta() {
		return fechaBajaHasta;
	}

	/**
	 * @param fechaBajaHasta the fechaBajaHasta to set
	 */
	public void setFechaBajaHasta(Date fechaBajaHasta) {
		this.fechaBajaHasta = fechaBajaHasta;
	}

	/**
	 * @return the estatusClave
	 */
	public Estatus getEstatusClave() {
		return estatusClave;
	}

	/**
	 * @param estatusClave the estatusClave to set
	 */
	public void setEstatusClave(Estatus estatusClave) {
		this.estatusClave = estatusClave;
	}

}
