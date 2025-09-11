package mx.ift.sns.modelo.filtros;

import java.io.Serializable;
import java.math.BigDecimal;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;

import mx.ift.sns.modelo.solicitud.EstadoLiberacionSolicitada;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import mx.ift.sns.modelo.oficios.TipoDestinatario;
import mx.ift.sns.modelo.pst.Proveedor;
import mx.ift.sns.modelo.pst.TipoRed;
import mx.ift.sns.modelo.solicitud.EstadoSolicitud;

/**
 * Clase auxiliar para búsqueda de solicitudes genérica. Contiene los filtros que negocio enviará a los DAOS para que
 * construya las querys. Cada variable asignada se considerará un filtro a satisfacer.
 */
public class FiltrosBusquedaSolicitudesCodigoIdaIdo implements Serializable {

	/** Serial UID. */
	private static final long serialVersionUID = -5987587560942925975L;
	/** Logger de la clase. */
    private static final Logger LOGGER = LoggerFactory.getLogger(FiltrosBusquedaSolicitudesCodigoIdaIdo.class);
    /** Formateador de fechas. */
    private SimpleDateFormat formateador = new SimpleDateFormat("dd/MM/yyyy");
    /** Indica si se ha de utilizar paginación en la búsqueda. */
    private boolean usarPaginacion = false;
    /** Usando paginación, indica en el número de bloque. */
    private int numeroPagina = 0;
    /** Usando paginación, indica el número de resultados por bloque. */
    private int resultadosPagina = 10;


    /** Consecutivo, entero de 9 dígitos (String) en la tabla. */
    private String consecutivo;
    /** Folio de la ventanilla electronica, viene siendo el id_tramite_control en la BD */
    private BigDecimal folioVE;
    /** Rango inicio fchSolicitud. */
    private Date numIniciofchSolicitud;
    /** Rango final fchSolicitud. */
    private Date numFinalfchSolicitud;
    /** Fecha de Oficio. */
    private Date fechaOficio;
    /** Proveedor de servicios PST. */
    private Proveedor proveedor;
    /** Estado de solicitud. */
    private EstadoSolicitud estado;
    /** Número de oficio del PST Solicitante. */
    private String oficioPstSolicitante;
    /** Rango inicio fecha Asignación. */
    private Date fechaAsignacionDesde;
    /** Rango final fecha Asignación. */
    private Date fechaAsignacionHasta;
    /** Tipo de oficio */
    private TipoDestinatario tipoOficio;
    /** Tipo de red */
    private TipoRed tipoRed;
    /** Rango inicio fecha Liberación. */
    private Date fechaLiberacionDesde;
    /** Rango final fecha Liberación. */
    private Date fechaLiberacionHasta;

	private EstadoLiberacionSolicitada estadoLiberacionSolicitada;
    
	
	/**
     * Genera una lista con los filtros que se han definido.
     * @return Lista de objetos FiltroBusqueda con la información solicitada H3119
     */
    public ArrayList<FiltroBusqueda> getListaFiltrosSolicitudAsignacionCodigosIdn() {
        ArrayList<FiltroBusqueda> filtros = new ArrayList<FiltroBusqueda>();

        // Búsqueda sobre la tabla SOL_SOLICITUD
        if (consecutivo != null) {
            FiltroBusqueda filtro = new FiltroBusqueda();
            filtro.setCampo("id", "sl");
            filtro.setValor(Long.parseLong(consecutivo), Long.class);
            filtros.add(filtro);
        }

        if (folioVE != null) {
            FiltroBusqueda filtro = new FiltroBusqueda();
            filtro.setCampo("idTramiteControl", "sl");
            filtro.setValor(folioVE, BigDecimal.class);
            filtros.add(filtro);
        }

        if (numIniciofchSolicitud != null) {
            try {
                FiltroBusqueda filtro = new FiltroBusqueda();
                filtro.setCampo("fechaSolicitud", "sl");
                filtro.setValor(formateador.parse(formateador.format(numIniciofchSolicitud)), Date.class);
                filtro.setFechaDesde(true);
                filtros.add(filtro);
            } catch (ParseException e) {
                LOGGER.error("Fecha incorrecta: " + numIniciofchSolicitud.toString());
            }
        }

        if (numFinalfchSolicitud != null) {
            FiltroBusqueda filtro = new FiltroBusqueda();
            filtro.setCampo("fechaSolicitud", "sl");
            filtro.setFechaHasta(true);

            Calendar calendarInstance = Calendar.getInstance();
            calendarInstance.setTime(numFinalfchSolicitud);
            calendarInstance.add(Calendar.DAY_OF_MONTH, 1);

            filtro.setValor(calendarInstance.getTime(), Date.class);
            filtros.add(filtro);
        }

        if (proveedor != null) {
            FiltroBusqueda filtro = new FiltroBusqueda();
            filtro.setCampo("proveedorSolicitante", "sl");
            filtro.setValor(proveedor, Proveedor.class);
            filtros.add(filtro);
        }

        if (fechaAsignacionDesde != null) {
            try {
                FiltroBusqueda filtro = new FiltroBusqueda();
                filtro.setCampo("fechaAsignacion", "sl");
                filtro.setValor(formateador.parse(formateador.format(fechaAsignacionDesde)), Date.class);
                filtro.setFechaDesde(true);
                filtros.add(filtro);
            } catch (ParseException e) {
                LOGGER.error("Fecha incorrecta: " + fechaAsignacionDesde.toString());
            }
        }

        if (fechaAsignacionHasta != null) {
            FiltroBusqueda filtro = new FiltroBusqueda();
            filtro.setCampo("fechaAsignacion", "sl");
            filtro.setFechaHasta(true);

            Calendar calendarInstance = Calendar.getInstance();
            calendarInstance.setTime(fechaAsignacionHasta);
            calendarInstance.add(Calendar.DAY_OF_MONTH, 1);

            filtro.setValor(calendarInstance.getTime(), Date.class);
            filtros.add(filtro);
        }

        if (estado != null) {
            FiltroBusqueda filtro = new FiltroBusqueda();
            filtro.setCampo("estadoSolicitud", "sl");
            filtro.setValor(estado, EstadoSolicitud.class);
            filtros.add(filtro);
        }

      
        
        if (tipoRed != null) {
        	FiltroBusqueda filtro = new FiltroBusqueda();
            filtro.setCampo("tipoRed", "pst");
            filtro.setValor(tipoRed, TipoRed.class);
            filtros.add(filtro);
        }
        
        if (fechaOficio != null) {
            try {
                FiltroBusqueda filtro = new FiltroBusqueda();
                filtro.setCampo("fechaOficio", "of");
                filtro.setValor(formateador.parse(formateador.format(fechaOficio)), Date.class);
                filtros.add(filtro);
            } catch (ParseException e) {
                LOGGER.error("Fecha incorrecta: " + fechaOficio.toString());
            }
        }
        
        if (tipoOficio != null) {
        	FiltroBusqueda filtro = new FiltroBusqueda();
            filtro.setCampo("tipoDestinatario", "of");
            filtro.setValor(tipoOficio, TipoDestinatario.class);
            filtros.add(filtro);
        }
        if (oficioPstSolicitante != null) {
            FiltroBusqueda filtro = new FiltroBusqueda();
            filtro.setCampo("numOficio", "of");
            filtro.setValor(oficioPstSolicitante, String.class);
            filtros.add(filtro);
        }

        return filtros;
    }

    // Filtro busqueda solicitudes
    /**
     * Lista con filtros correpondientes para SolicitudDevolucionCodId.
     * @return Lista de objetos FiltroBusqueda con la información de la solicitud H3122.
     */
    public ArrayList<FiltroBusqueda> getListaFiltrosSolicitudDevolucionCodigosIdPst() {
        ArrayList<FiltroBusqueda> filtros = new ArrayList<FiltroBusqueda>();

        if (consecutivo != null) {
            FiltroBusqueda filtro = new FiltroBusqueda();
            filtro.setCampo("id", "sl");
            filtro.setValor(Long.parseLong(consecutivo), Long.class);
            filtros.add(filtro);
        }

        if (folioVE != null) {
            FiltroBusqueda filtro = new FiltroBusqueda();
            filtro.setCampo("idTramiteControl", "sl");
            filtro.setValor(folioVE, BigDecimal.class);
            filtros.add(filtro);
        }

        if (numIniciofchSolicitud != null) {
            try {
                FiltroBusqueda filtro = new FiltroBusqueda();
                filtro.setCampo("fechaSolicitud", "sl");
                filtro.setValor(formateador.parse(formateador.format(numIniciofchSolicitud)), Date.class);
                filtro.setFechaDesde(true);
                filtros.add(filtro);
            } catch (ParseException e) {
                LOGGER.error("Fecha incorrecta: " + numIniciofchSolicitud.toString());
            }
        }

        if (numFinalfchSolicitud != null) {
            FiltroBusqueda filtro = new FiltroBusqueda();
            filtro.setCampo("fechaSolicitud", "sl");
            filtro.setFechaHasta(true);

            Calendar calendarInstance = Calendar.getInstance();
            calendarInstance.setTime(numFinalfchSolicitud);
            calendarInstance.add(Calendar.DAY_OF_MONTH, 1);

            filtro.setValor(calendarInstance.getTime(), Date.class);
            filtros.add(filtro);
        }

        if (fechaOficio != null) {
            try {
                FiltroBusqueda filtro = new FiltroBusqueda();
                filtro.setCampo("fechaOficio", "sl");
                filtro.setValor(formateador.parse(formateador.format(fechaOficio)), Date.class);
                filtros.add(filtro);
            } catch (ParseException e) {
                LOGGER.error("Fecha incorrecta: " + fechaOficio.toString());
            }
        }

        if (proveedor != null) {
            FiltroBusqueda filtro = new FiltroBusqueda();
            filtro.setCampo("proveedorSolicitante", "sl");
            filtro.setValor(proveedor, Proveedor.class);
            filtros.add(filtro);
        }

        if (estado != null) {
            FiltroBusqueda filtro = new FiltroBusqueda();
            filtro.setCampo("estadoSolicitud", "sl");
            filtro.setValor(estado, EstadoSolicitud.class);
            filtros.add(filtro);
        }

        if (oficioPstSolicitante != null) {
            FiltroBusqueda filtro = new FiltroBusqueda();
            filtro.setCampo("numOficioSolicitante", "sl");
            filtro.setValor(oficioPstSolicitante, String.class);
            filtros.add(filtro);
        }
		if(estadoLiberacionSolicitada!=null){
			FiltroBusqueda filtro = new FiltroBusqueda();
			filtro.setCampo("estatus", "rs");
			filtro.setValor(estadoLiberacionSolicitada, EstadoLiberacionSolicitada.class);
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
    	numIniciofchSolicitud = null;
    	numFinalfchSolicitud = null;
    	fechaOficio = null;
    	proveedor = null;
    	fechaAsignacionDesde = null;
    	fechaAsignacionHasta = null;
    	estado = null;
    	oficioPstSolicitante = null;
    	tipoOficio = null;
    	tipoRed = null;
    	fechaLiberacionDesde = null;
    	fechaLiberacionHasta = null;
		estadoLiberacionSolicitada=null;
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
	 * @return the numIniciofchSolicitud
	 */
	public Date getNumIniciofchSolicitud() {
		return numIniciofchSolicitud;
	}

	/**
	 * @param numIniciofchSolicitud the numIniciofchSolicitud to set
	 */
	public void setNumIniciofchSolicitud(Date numIniciofchSolicitud) {
		this.numIniciofchSolicitud = numIniciofchSolicitud;
	}

	/**
	 * @return the numFinalfchSolicitud
	 */
	public Date getNumFinalfchSolicitud() {
		return numFinalfchSolicitud;
	}

	/**
	 * @param numFinalfchSolicitud the numFinalfchSolicitud to set
	 */
	public void setNumFinalfchSolicitud(Date numFinalfchSolicitud) {
		this.numFinalfchSolicitud = numFinalfchSolicitud;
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
	 * @return the tipoRed
	 */
	public TipoRed getTipoRed() {
		return tipoRed;
	}

	/**
	 * @param tipoRed the tipoRed to set
	 */
	public void setTipoRed(TipoRed tipoRed) {
		this.tipoRed = tipoRed;
	}

	/**
	 * @return the fechaLiberacionDesde
	 */
	public Date getFechaLiberacionDesde() {
		return fechaLiberacionDesde;
	}

	/**
	 * @param fechaLiberacionDesde the fechaLiberacionDesde to set
	 */
	public void setFechaLiberacionDesde(Date fechaLiberacionDesde) {
		this.fechaLiberacionDesde = fechaLiberacionDesde;
	}

	/**
	 * @return the fechaLiberacionHasta
	 */
	public Date getFechaLiberacionHasta() {
		return fechaLiberacionHasta;
	}

	/**
	 * @param fechaLiberacionHasta the fechaLiberacionHasta to set
	 */
	public void setFechaLiberacionHasta(Date fechaLiberacionHasta) {
		this.fechaLiberacionHasta = fechaLiberacionHasta;
	}

	public EstadoLiberacionSolicitada getEstadoLiberacionSolicitada() {
		return estadoLiberacionSolicitada;
	}

	public void setEstadoLiberacionSolicitada(EstadoLiberacionSolicitada estadoLiberacionSolicitada) {
		this.estadoLiberacionSolicitada = estadoLiberacionSolicitada;
	}
}
