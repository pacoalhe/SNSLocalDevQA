package mx.ift.sns.modelo.filtros;

import java.io.Serializable;
import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;

import mx.ift.sns.modelo.solicitud.EstadoSolicitud;

/**
 * Clase auxiliar para búsqueda de solicitudes de MNC. Contiene los filtros que negocio enviará a los DAOS para que
 * construya las querys. Cada variable asignada se considerará un filtro a satisfacer.
 */
public class FiltroBusquedaSolicitudesMNC implements Serializable {

	/** Serial UID. */
	private static final long serialVersionUID = 7568867369046486096L;

    /** Se utiliza para distinguir que el campo se encuentra en la tabla de SOL_SOLICITUD */
    private static final String SOL_SOLICITUD = "sl";
    
    /** Se utiliza para distinguir que el campo se encuentra en la tabla de MNC_SOLICITUD_ASIGNACION */
    private static final String MNC_SOLICITUD_ASIGNACION = "msa";

    /** Se utiliza para distinguir que el campo se encuentra en la tabla de MNC_SOLICITUD_CESION */
    private static final String MNC_SOLICITUD_CESION = "msc";
    
    /** Se utiliza para distinguir que el campo se encuentra en la tabla de MNC_CESION_SOLICITADA */
    private static final String MNC_CESION_SOLICITADA = "mcs";

    /** Se utiliza para el prefijo de una consulta que se genera a partir de la tabla de MNC_CESION_SOLICITADA */
    private static final String MNC_CESION_SOLICITADA_FECHA_IMPL = "selfechimpl";
    
    /** Constante para identificar el origen de tabla MNC_SOLICITUD_LIBERACION*/
    private static final String MNC_SOLICITUD_LIBERACION= "msl";
    
    /** Constante para identificar el origen de tabla MNC_LIBERACION_SOLICITADA*/
    private static final String MNC_LIBERACION_SOLICITADA = "mls";

    /** Constante para identificar el origen de tabla SOL_OFICIO */
    private static final String MNC_OFICIOS = "so";

    /** Estado de solicitud. */
    private EstadoSolicitud estado;
    
    /** Indica si se ha de utilizar paginación en la búsqueda. */
    private boolean usarPaginacion = false;

    /** Usando paginación, indica en el número de bloque. */
    private int numeroPagina = 0;

    /** Usando paginación, indica el número de resultados por bloque. */
    private int resultadosPagina = 10;
    
    /** Consecutivo, entero de 9 dígitos (String) en la tabla. */
    private Integer consecutivo;

    /** Identificador del PST solicitante */
    private Integer idPSTSolicitante;

    /** Identificador del PST cesionario. */
    private Integer idPSTCesionario;

    /** Rango inicio fchSolicitud. */
    private Date fechaSolicitudDesde;

    /** Rango final fchSolicitud. */
    private Date fechaSolicitudHasta;
    
    /** Rango inicio fecha Asignación. */
    private Date fechaAsignacionDesde;

    /** Rango final fecha Asignación. */
    private Date fechaAsignacionHasta;
    
    /** Rango inicio fecha Implementación. */
    private Date fechaImplementacionDesde;

    /** Rango final fecha Implementación. */
    private Date fechaImplementacionHasta;

    /** Fecha de elaboración del */
    private Date fechaOficio;

    /** Identificador del estado de solicitud. */
    private String idEstadoSolicitud;

    /** Número de oficio del PST Solicitante. */
    private String oficioPstSolicitante;

    /** Folio de la ventanilla electronica, viene siendo el id_tramite_control en la BD */
    private Integer folioVE;

    /** Identificador del MNC */
    private Integer idMnc;

    /** Identificador del tipo de oficio */
    private Integer idTipoDestinatario;

    /** Formateador de fechas. */
    private SimpleDateFormat formateador = new SimpleDateFormat("dd/MM/yyyy");


    /** Constructor, por defect vacío. */
    public FiltroBusquedaSolicitudesMNC() {
    }
    
    /**
     * Genera una lista con los filtros que se han definido para solicitudes de ASIGNACION de MNC.
     * @return Lista de objetos FiltroBusqueda con la información solicitada
     */
    public ArrayList<FiltroBusqueda> getListaFiltrosSolicitudAsignacionMNC() {

    	ArrayList<FiltroBusqueda> filtros = new ArrayList<FiltroBusqueda>();
    	
    	if (idEstadoSolicitud != null) {
	   		FiltroBusqueda filtro = new FiltroBusqueda();
            filtro.setCampo("ID_ESTADO_SOLICITUD", SOL_SOLICITUD);
            filtro.setValor(idEstadoSolicitud, String.class);
            filtros.add(filtro);
	   	}
    	
    	if (consecutivo != null) {
            FiltroBusqueda filtro = new FiltroBusqueda();
            filtro.setCampo("ID_SOL_SOLICITUD", MNC_SOLICITUD_ASIGNACION);
            filtro.setValor(consecutivo, Integer.class);
            filtros.add(filtro);
        }
    	
    	if (folioVE != null) {
            FiltroBusqueda filtro = new FiltroBusqueda();
            filtro.setCampo("ID_TRAMITE_CONTROL", SOL_SOLICITUD);
            filtro.setValor(folioVE, Integer.class);
            filtros.add(filtro);
        }
    	
    	if (idPSTSolicitante != null) {
            FiltroBusqueda filtro = new FiltroBusqueda();
            filtro.setCampo("ID_PST_SOLICITANTE", SOL_SOLICITUD);
            filtro.setValor(idPSTSolicitante, Integer.class);
            filtros.add(filtro);
        }
  
    	if (oficioPstSolicitante != null) {
            FiltroBusqueda filtro = new FiltroBusqueda();
            filtro.setCampo("NUM_OFICIO_SOLICITANTE", SOL_SOLICITUD);
            filtro.setValor(oficioPstSolicitante, String.class);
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
     * Genera una lista con los filtros que se han definido para solicitudes 
     * de ASIGNACION de MNC en especifico para la tabla de SOL_OFICIO
     * 
     * @return Lista de objetos FiltroBusqueda con la información solicitada
     */
    public ArrayList<FiltroBusqueda> getListaSubFiltrosAsignacionOficiosMNC() {

    	ArrayList<FiltroBusqueda> filtros = new ArrayList<FiltroBusqueda>();

    	if (fechaOficio != null) {
            FiltroBusqueda filtro = new FiltroBusqueda();
            filtro.setCampo("FECHA_OFICIO", MNC_OFICIOS);
            filtro.setValor(formateador.format(fechaOficio), Date.class);
            filtros.add(filtro);
        }
    	
    	if (idTipoDestinatario != null) {
            FiltroBusqueda filtro = new FiltroBusqueda();
            filtro.setCampo("ID_TIPO_DESTINATARIO", MNC_OFICIOS);
            filtro.setValor(idTipoDestinatario, Integer.class);
            filtros.add(filtro);
        }
    	
    	return filtros;
    }

    /**
     * Genera una lista con los filtros que se han definido para solicitudes de CESION de MNC.
     * @return Lista de objetos FiltroBusqueda con la información solicitada
     */
    public ArrayList<FiltroBusqueda> getListaFiltrosSolicitudCesionMNC() {
    	
    	ArrayList<FiltroBusqueda> filtros = new ArrayList<FiltroBusqueda>();
    	
    	if (idEstadoSolicitud != null) {
	   		FiltroBusqueda filtro = new FiltroBusqueda();
            filtro.setCampo("ID_ESTADO_SOLICITUD", SOL_SOLICITUD);
            filtro.setValor(idEstadoSolicitud, String.class);
            filtros.add(filtro);
	   	}
    	
    	if (consecutivo != null) {
            FiltroBusqueda filtro = new FiltroBusqueda();
            filtro.setCampo("ID_SOL_SOLICITUD", MNC_SOLICITUD_CESION);
            filtro.setValor(consecutivo, Integer.class);
            filtros.add(filtro);
        }

    	if (folioVE != null) {
            FiltroBusqueda filtro = new FiltroBusqueda();
            filtro.setCampo("ID_TRAMITE_CONTROL", SOL_SOLICITUD);
            filtro.setValor(folioVE, Integer.class);
            filtros.add(filtro);
        }
    	
    	if (idPSTSolicitante != null) {
            FiltroBusqueda filtro = new FiltroBusqueda();
            filtro.setCampo("ID_PST_SOLICITANTE", SOL_SOLICITUD);
            filtro.setValor(idPSTSolicitante, Integer.class);
            filtros.add(filtro);
        }
    	
    	if (idPSTCesionario != null) {
            FiltroBusqueda filtro = new FiltroBusqueda();
            filtro.setCampo("ID_PST_CESIONARIO", MNC_SOLICITUD_CESION);
            filtro.setValor(idPSTCesionario, Integer.class);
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
	   	
	   	if (fechaImplementacionDesde != null) {
            FiltroBusqueda filtro = new FiltroBusqueda();
            filtro.setCampo("FECHA_IMPLEMENTACION", MNC_CESION_SOLICITADA_FECHA_IMPL);
            filtro.setValor(formateador.format(fechaImplementacionDesde), Date.class);
            filtro.setFechaDesde(true);
            filtro.setToDate(true);
            filtros.add(filtro);
    	}
	   	
	   	if (fechaImplementacionHasta != null) {
            FiltroBusqueda filtro = new FiltroBusqueda();
            filtro.setCampo("FECHA_IMPLEMENTACION", MNC_CESION_SOLICITADA_FECHA_IMPL);
            filtro.setValor(formateador.format(fechaImplementacionHasta), Date.class);
            filtro.setFechaHasta(true);
            filtros.add(filtro);
    	}

    	return filtros;
    }
    
    /**
     * Genera una lista con los filtros con los que se consultarán las solicitudes de liberación
     * @return Lista de objetos FiltroBusqueda con la información solicitada
     */
    public ArrayList<FiltroBusqueda> getListaFiltrosSolicitudLiberacionMNC() {
    	
    	ArrayList<FiltroBusqueda> filtros = new ArrayList<FiltroBusqueda>();
    	
    	if (idEstadoSolicitud != null) {
	   		FiltroBusqueda filtro = new FiltroBusqueda();
            filtro.setCampo("ID_ESTADO_SOLICITUD", SOL_SOLICITUD);
            filtro.setValor(idEstadoSolicitud, String.class);
            filtros.add(filtro);
	   	}
    	
    	if (consecutivo != null) {
            FiltroBusqueda filtro = new FiltroBusqueda();
            filtro.setCampo("ID_SOL_SOLICITUD", MNC_SOLICITUD_LIBERACION);
            filtro.setValor(consecutivo, Integer.class);
            filtros.add(filtro);
        }

    	if (folioVE != null) {
            FiltroBusqueda filtro = new FiltroBusqueda();
            filtro.setCampo("ID_TRAMITE_CONTROL", SOL_SOLICITUD);
            filtro.setValor(folioVE, Integer.class);
            filtros.add(filtro);
        }
    	
    	if (idPSTSolicitante != null) {
            FiltroBusqueda filtro = new FiltroBusqueda();
            filtro.setCampo("ID_PST_SOLICITANTE", SOL_SOLICITUD);
            filtro.setValor(idPSTSolicitante, Integer.class);
            filtros.add(filtro);
        }
    	
    	if (idPSTCesionario != null) {
            FiltroBusqueda filtro = new FiltroBusqueda();
            filtro.setCampo("ID_PST", MNC_LIBERACION_SOLICITADA);
            filtro.setValor(idPSTCesionario, Integer.class);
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
	   	
	   	if (fechaImplementacionDesde != null) {
            FiltroBusqueda filtro = new FiltroBusqueda();
            filtro.setCampo("FECHA_LIBERACION", MNC_LIBERACION_SOLICITADA);
            filtro.setValor(formateador.format(fechaImplementacionDesde), Date.class);
            filtro.setFechaDesde(true);
            filtro.setToDate(true);
            filtros.add(filtro);
    	}
	   	
	   	if (fechaImplementacionHasta != null) {
            FiltroBusqueda filtro = new FiltroBusqueda();
            filtro.setCampo("FECHA_LIBERACION", MNC_LIBERACION_SOLICITADA);
            filtro.setValor(formateador.format(fechaImplementacionHasta), Date.class);
            filtro.setFechaHasta(true);
            filtros.add(filtro);
    	}

    	return filtros;
    }
    
    
    /**
     * Genera una lista con los filtros que se han definido para solicitudes 
     * de CESION de MNC en especifico para la tabla de MNC_CESION_SOLICITADA
     * 
     * @return Lista de objetos FiltroBusqueda con la información solicitada
     */
    public ArrayList<FiltroBusqueda> getListaSubFiltrosCesionSolicitadaMNC() {

    	ArrayList<FiltroBusqueda> filtros = new ArrayList<FiltroBusqueda>();

    	if (idMnc != null) {
            FiltroBusqueda filtro = new FiltroBusqueda();
            filtro.setCampo("ID_MNC", MNC_CESION_SOLICITADA);
            filtro.setValor(idMnc, Integer.class);
            filtros.add(filtro);
        }
    	
    	return filtros;
    }

    /**
     * Genera una lista con los filtros que se han definido para solicitudes 
     * de CESION de MNC en especifico para la tabla de SOL_OFICIO
     * 
     * @return Lista de objetos FiltroBusqueda con la información solicitada
     */
    public ArrayList<FiltroBusqueda> getListaSubFiltrosCesionOficiosMNC() {

    	ArrayList<FiltroBusqueda> filtros = new ArrayList<FiltroBusqueda>();

    	if (fechaOficio != null) {
            FiltroBusqueda filtro = new FiltroBusqueda();
            filtro.setCampo("FECHA_OFICIO", MNC_OFICIOS);
            filtro.setValor(formateador.format(fechaOficio), Date.class);
            filtros.add(filtro);
        }
    	
    	if (idTipoDestinatario != null) {
            FiltroBusqueda filtro = new FiltroBusqueda();
            filtro.setCampo("ID_TIPO_DESTINATARIO", MNC_OFICIOS);
            filtro.setValor(idTipoDestinatario, Integer.class);
            filtros.add(filtro);
        }
    	
    	return filtros;
    }
    
    /**
     * Genera una lista con los filtros que se han definido de solicitudes 
     * de liberación de MNC para la tabla de MNC_LIBERACION_SOLICITADA
     * 
     * @return Lista de objetos FiltroBusqueda con la información solicitada
     */
    public ArrayList<FiltroBusqueda> getListaSubFiltrosLiberacionSolicitadaMNC() {

    	ArrayList<FiltroBusqueda> filtros = new ArrayList<FiltroBusqueda>();

    	if (idMnc != null) {
            FiltroBusqueda filtro = new FiltroBusqueda();
            filtro.setCampo("ID_MNC", MNC_LIBERACION_SOLICITADA);
            filtro.setValor(idMnc, Integer.class);
            filtros.add(filtro);
        }
    	
    	return filtros;
    }

    /**
     * Genera una lista con los filtros que se han definido para solicitudes 
     * de LIBERACION de MNC en especifico para la tabla de SOL_OFICIO
     * 
     * @return Lista de objetos FiltroBusqueda con la información solicitada
     */
    public ArrayList<FiltroBusqueda> getListaSubFiltrosLiberacionOficiosMNC() {

    	ArrayList<FiltroBusqueda> filtros = new ArrayList<FiltroBusqueda>();

    	if (fechaOficio != null) {
            FiltroBusqueda filtro = new FiltroBusqueda();
            filtro.setCampo("FECHA_OFICIO", MNC_OFICIOS);
            filtro.setValor(formateador.format(fechaOficio), Date.class);
            filtros.add(filtro);
        }
    	
    	if (idTipoDestinatario != null) {
            FiltroBusqueda filtro = new FiltroBusqueda();
            filtro.setCampo("ID_TIPO_DESTINATARIO", MNC_OFICIOS);
            filtro.setValor(idTipoDestinatario, Integer.class);
            filtros.add(filtro);
        }
    	
    	return filtros;
    }

    /** Limpia los filtros. */
    public void clear() {
    	consecutivo = null;
    	folioVE = null;
    	idPSTCesionario = null;
        idPSTSolicitante = null;
        usarPaginacion = false;
        numeroPagina = 0;
        resultadosPagina = 0;
        idEstadoSolicitud = null;
        fechaSolicitudDesde = null;
        fechaSolicitudHasta = null;
        fechaAsignacionHasta = null;
        fechaAsignacionDesde = null;
        fechaImplementacionDesde = null;
        fechaImplementacionHasta = null;
        oficioPstSolicitante = null;
        idMnc = null;
        idEstadoSolicitud = null;
        idTipoDestinatario = null;
        fechaOficio = null;
    }
    
	/**
	 * @return the consecutivo
	 */
	public Integer getConsecutivo() {
		return consecutivo;
	}

	/**
	 * @param consecutivo the consecutivo to set
	 */
	public void setConsecutivo(Integer consecutivo) {
		this.consecutivo = consecutivo;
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
	public Integer getFolioVE() {
		return folioVE;
	}

	/**
	 * @param integer the folioVE to set
	 */
	public void setFolioVE(Integer integer) {
		this.folioVE = integer;
	}

	/**
	 * @return the idMnc
	 */
	public Integer getIdMnc() {
		return idMnc;
	}

	/**
	 * @param idMnc the idMnc to set
	 */
	public void setIdMnc(Integer idMnc) {
		this.idMnc = idMnc;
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
	 * @return the idPSTCesionario
	 */
	public Integer getIdPSTCesionario() {
		return idPSTCesionario;
	}

	/**
	 * @param idPSTCesionario the idPSTCesionario to set
	 */
	public void setIdPSTCesionario(Integer idPSTCesionario) {
		this.idPSTCesionario = idPSTCesionario;
	}

	/**
	 * @return the fechaImplementacionDesde
	 */
	public Date getFechaImplementacionDesde() {
		return fechaImplementacionDesde;
	}

	/**
	 * @param fechaImplementacionDesde the fechaImplementacionDesde to set
	 */
	public void setFechaImplementacionDesde(Date fechaImplementacionDesde) {
		this.fechaImplementacionDesde = fechaImplementacionDesde;
	}

	/**
	 * @return the fechaImplementacionHasta
	 */
	public Date getFechaImplementacionHasta() {
		return fechaImplementacionHasta;
	}

	/**
	 * @param fechaImplementacionHasta the fechaImplementacionHasta to set
	 */
	public void setFechaImplementacionHasta(Date fechaImplementacionHasta) {
		this.fechaImplementacionHasta = fechaImplementacionHasta;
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

	public void setEstado(EstadoSolicitud estado) {
		this.estado = estado;
	}

}
