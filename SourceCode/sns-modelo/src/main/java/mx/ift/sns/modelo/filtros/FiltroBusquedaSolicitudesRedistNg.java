package mx.ift.sns.modelo.filtros;

import java.io.Serializable;
import java.math.BigDecimal;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import mx.ift.sns.modelo.oficios.TipoDestinatario;
import mx.ift.sns.modelo.pst.Proveedor;
import mx.ift.sns.modelo.solicitud.EstadoSolicitud;

/**
 * Clase auxiliar para búsqueda de solicitudes genérica. Contiene los filtros que negocio enviará a los DAOS para que
 * construya las querys. Cada variable asignada se considerará un filtro a satisfacer.
 */
public class FiltroBusquedaSolicitudesRedistNg implements Serializable {

	/** Serial UID. */
	private static final long serialVersionUID = 105375204493378772L;

	/** Logger de la clase. */
    private static final Logger LOGGER = LoggerFactory.getLogger(FiltroBusquedaSolicitudesRedistNg.class);

    /** Se utiliza para distinguir que el campo se encuentra en la tabla de SOL_SOLICITUD */
    private static final String SOL_SOLICITUD = "sl";
    
    /** Se utiliza para distinguir que el campo se encuentra en la tabla de SOLICITUD_INTEGRACION_CIR */
    private static final String SOLICITUD_INTEGRACION_CIR = "sic";
    
    /** Se utiliza para distinguir que el campo se encuentra en la tabla de NG_INTEGRACION_CIR_SOLICITADOS */
    private static final String NG_INTEGRACION_CIR_SOLICITADOS = "mcs";

    /** Se utiliza para distinguir que el campo se encuentra en la tabla de SOLICITUD_INTEGRACION_CIR_IDA */
    private static final String SOLICITUD_INTEGRACION_CIR_IDA = "sic";

    /** Se utiliza para distinguir que el campo se encuentra en la tabla de NG_INTEGRACION_CIR_SOLICITADOS_IDA */
    private static final String NG_INTEGRACION_CIR_SOLICITADOS_IDA = "mcs";
    
    /** Se utiliza para distinguir que el campo se encuentra en la tabla de SOLICITUD_INTEGRACION_CIR_RED_NN */
    private static final String SOLICITUD_INTEGRACION_CIR_RED = "sic";

    /** Se utiliza para distinguir que el campo se encuentra en la tabla de NG_INTEGRACION_CIR_SOLICITADOS_IDA */
    private static final String NG_INTEGRACION_CIR_SOLICITADOS_RED = "mcs";
    
    /** Constante para identificar el origen de tabla SOL_OFICIO */
    private static final String NG_OFICIOS = "so";

	
	/** Consecutivo, entero de 9 dígitos (String) en la tabla. */
    private String consecutivo;
    
    /** Rango inicio fchSolicitud. */
    private Date numIniciofchSolicitud;

    /** Rango final fchSolicitud. */
    private Date numFinalfchSolicitud;

    /** Fecha de Oficio. */
    private Date fechaOficio;
    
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
    
    /** Identificador de Numeración de la región. */
    private BigDecimal idNir;

    /** Identificador de la serie. */
    private BigDecimal sna;

    /** Folio de la ventanilla electronica, viene siendo el id_tramite_control en la BD */
    private BigDecimal folioVE;

    /** Es el id_region que viene del catalogo de CAT_REGION o es el primer digito del codigo del NIR */
    private BigDecimal zona;
    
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

    /** Tipo de oficio */
    private TipoDestinatario tipoOficio;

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
	
    /**
     * Genera una lista con los filtros que se han definido.
     * @return Lista de objetos FiltroBusqueda con la información solicitada
     */
    public ArrayList<FiltroBusqueda> getListaFiltrosSolicitudCambioModalidadNg() {

        ArrayList<FiltroBusqueda> filtros = new ArrayList<FiltroBusqueda>();

        // Búsqueda sobre la tabla NG_SOLICITUD_REDISTRIBUCION -> sl
        if (consecutivo != null) {
            FiltroBusqueda filtro = new FiltroBusqueda();
            filtro.setCampo("id", SOL_SOLICITUD);
            filtro.setValor(Long.parseLong(consecutivo), Long.class);
            filtros.add(filtro);
        }

        if (numIniciofchSolicitud != null) {
            try {
                FiltroBusqueda filtro = new FiltroBusqueda();
                filtro.setCampo("fechaSolicitud", SOL_SOLICITUD);
                filtro.setValor(formateador.parse(formateador.format(numIniciofchSolicitud)), Date.class);
                filtro.setFechaDesde(true);
                filtros.add(filtro);
            } catch (ParseException e) {
                LOGGER.error("Fecha incorrecta: " + numIniciofchSolicitud.toString());
            }
        }

        if (numFinalfchSolicitud != null) {
            FiltroBusqueda filtro = new FiltroBusqueda();
            filtro.setCampo("fechaSolicitud", SOL_SOLICITUD);
            filtro.setFechaHasta(true);

            Calendar calendarInstance = Calendar.getInstance();
            calendarInstance.setTime(numFinalfchSolicitud);
            calendarInstance.add(Calendar.DAY_OF_MONTH, 1);

            filtro.setValor(calendarInstance.getTime(), Date.class);
            filtros.add(filtro);
        }

        if (proveedor != null) {
            FiltroBusqueda filtro = new FiltroBusqueda();
            filtro.setCampo("proveedorSolicitante", SOL_SOLICITUD);
            filtro.setValor(proveedor, Proveedor.class);
            filtros.add(filtro);
        }

        if (fechaRedistribucionDesde != null) {
            try {
                FiltroBusqueda filtro = new FiltroBusqueda();
                filtro.setCampo("fechaAsignacion", SOL_SOLICITUD);
                filtro.setValor(formateador.parse(formateador.format(fechaRedistribucionDesde)), Date.class);
                filtro.setFechaDesde(true);
                filtros.add(filtro);
            } catch (ParseException e) {
                LOGGER.error("Fecha incorrecta: " + fechaRedistribucionDesde.toString());
            }
        }

        if (fechaRedistribucionHasta != null) {
            FiltroBusqueda filtro = new FiltroBusqueda();
            filtro.setCampo("fechaAsignacion", SOL_SOLICITUD);
            filtro.setFechaHasta(true);

            Calendar calendarInstance = Calendar.getInstance();
            calendarInstance.setTime(fechaRedistribucionHasta);
            calendarInstance.add(Calendar.DAY_OF_MONTH, 1);

            filtro.setValor(calendarInstance.getTime(), Date.class);
            filtros.add(filtro);
        }

        if (estado != null) {
            FiltroBusqueda filtro = new FiltroBusqueda();
            filtro.setCampo("estadoSolicitud", SOL_SOLICITUD);
            filtro.setValor(estado, EstadoSolicitud.class);
            filtros.add(filtro);
        }

        if (oficioPstSolicitante != null) {
            FiltroBusqueda filtro = new FiltroBusqueda();
            filtro.setCampo("numOficioSolicitante", SOL_SOLICITUD);
            filtro.setValor(oficioPstSolicitante, String.class);
            filtros.add(filtro);
        }

        // Búsqueda sobre tabla NG_REDISTRIBUCION_SOL -> rs
        if (idNir != null) {
            FiltroBusqueda filtro = new FiltroBusqueda();
            filtro.setCampo("idNir", "rs");
            filtro.setValor(idNir, BigDecimal.class);
            filtros.add(filtro);
        }

        if (sna != null) {
            FiltroBusqueda filtro = new FiltroBusqueda();
            filtro.setCampo("sna", "rs");
            filtro.setValor(sna, BigDecimal.class);
            filtros.add(filtro);
        }

        if (folioVE != null) {
            FiltroBusqueda filtro = new FiltroBusqueda();
            filtro.setCampo("idTramiteControl", SOL_SOLICITUD);
            filtro.setValor(folioVE, BigDecimal.class);
            filtros.add(filtro);
        }

        if (zona != null) {
            FiltroBusqueda filtro = new FiltroBusqueda();
            filtro.setValor(zona, BigDecimal.class);
            filtro.setCampo("cdgNir", "ls");
            filtro.setZonaExiste(true);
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

    /**
     * Genera una lista con los filtros que se han definido.
     * @return Lista de objetos FiltroBusqueda con la información solicitada
     */
    public ArrayList<FiltroBusqueda> getListaFiltrosSolicitudCambioIdoNg() {

    	ArrayList<FiltroBusqueda> filtros = new ArrayList<FiltroBusqueda>();
    	
    	if (idEstadoSolicitud != null) {
	   		FiltroBusqueda filtro = new FiltroBusqueda();
            filtro.setCampo("ID_ESTADO_SOLICITUD", SOL_SOLICITUD);
            filtro.setValor(idEstadoSolicitud, String.class);
            filtros.add(filtro);
	   	}
    	
    	if (consecutivo != null) {
            FiltroBusqueda filtro = new FiltroBusqueda();
            filtro.setCampo("ID_SOL_SOLICITUD", SOLICITUD_INTEGRACION_CIR);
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
     * Genera una lista con los sub filtros que se han definido.
     * @return Lista de objetos FiltroBusqueda con la información solicitada
     */
    public ArrayList<FiltroBusqueda> getListaSubFiltrosSolicitudCambioIdoNg() {

    	ArrayList<FiltroBusqueda> filtros = new ArrayList<FiltroBusqueda>();
    	
    	if (sna != null) {
            FiltroBusqueda filtro = new FiltroBusqueda();
            filtro.setCampo("ID_SERIE", NG_INTEGRACION_CIR_SOLICITADOS);
            filtro.setValor(sna.intValue(), Integer.class);
            filtros.add(filtro);
        }

    	if (idNir != null) {
            FiltroBusqueda filtro = new FiltroBusqueda();
            filtro.setCampo("ID_NIR", NG_INTEGRACION_CIR_SOLICITADOS);
            filtro.setValor(idNir.intValue(), Integer.class);
            filtros.add(filtro);
        }
    	
    	if (zona != null) {
            FiltroBusqueda filtro = new FiltroBusqueda();
            filtro.setCampo("ID_REGION", NG_INTEGRACION_CIR_SOLICITADOS);
            filtro.setValor(zona.intValue(), Integer.class);
            filtros.add(filtro);
        }
    	
    	return filtros;
    }
    
    /**
     * Genera una lista con los filtros que se han definido para solicitudes 
     * de Cambio de IDO de NN en especifico para la tabla de SOL_OFICIO
     * 
     * @return Lista de objetos FiltroBusqueda con la información solicitada
     */
    public ArrayList<FiltroBusqueda> getListaSubFiltrosOficiosCambioIdoNg() {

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
    public ArrayList<FiltroBusqueda> getListaFiltrosSolicitudCambioIdaNg() {

    	ArrayList<FiltroBusqueda> filtros = new ArrayList<FiltroBusqueda>();
    	
    	if (idEstadoSolicitud != null) {
	   		FiltroBusqueda filtro = new FiltroBusqueda();
            filtro.setCampo("ID_ESTADO_SOLICITUD", SOL_SOLICITUD);
            filtro.setValor(idEstadoSolicitud, String.class);
            filtros.add(filtro);
	   	}
    	
    	if (consecutivo != null) {
            FiltroBusqueda filtro = new FiltroBusqueda();
            filtro.setCampo("ID_SOL_SOLICITUD", SOLICITUD_INTEGRACION_CIR_IDA);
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
     * Genera una lista con los sub filtros que se han definido.
     * @return Lista de objetos FiltroBusqueda con la información solicitada
     */
    public ArrayList<FiltroBusqueda> getListaSubFiltrosSolicitudCambioIdaNg() {

    	ArrayList<FiltroBusqueda> filtros = new ArrayList<FiltroBusqueda>();
    	
    	if (sna != null) {
            FiltroBusqueda filtro = new FiltroBusqueda();
            filtro.setCampo("ID_SERIE", NG_INTEGRACION_CIR_SOLICITADOS_IDA);
            filtro.setValor(sna.intValue(), Integer.class);
            filtros.add(filtro);
        }

    	if (idNir != null) {
            FiltroBusqueda filtro = new FiltroBusqueda();
            filtro.setCampo("ID_NIR", NG_INTEGRACION_CIR_SOLICITADOS_IDA);
            filtro.setValor(idNir.intValue(), Integer.class);
            filtros.add(filtro);
        }
    	
    	if (zona != null) {
            FiltroBusqueda filtro = new FiltroBusqueda();
            filtro.setCampo("ID_REGION", NG_INTEGRACION_CIR_SOLICITADOS_IDA);
            filtro.setValor(zona.intValue(), Integer.class);
            filtros.add(filtro);
        }
    	
    	return filtros;
    }
 
    /**
     * Genera una lista con los filtros que se han definido para solicitudes 
     * de Cambio de IDA de NN en especifico para la tabla de SOL_OFICIO
     * 
     * @return Lista de objetos FiltroBusqueda con la información solicitada
     */
    public ArrayList<FiltroBusqueda> getListaSubFiltrosOficiosCambioIdaNg() {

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
    public ArrayList<FiltroBusqueda> getListaFiltrosSolicitudCambioRedNg() {

    	ArrayList<FiltroBusqueda> filtros = new ArrayList<FiltroBusqueda>();
    	
    	if (idEstadoSolicitud != null) {
	   		FiltroBusqueda filtro = new FiltroBusqueda();
            filtro.setCampo("ID_ESTADO_SOLICITUD", SOL_SOLICITUD);
            filtro.setValor(idEstadoSolicitud, String.class);
            filtros.add(filtro);
	   	}
    	
    	if (consecutivo != null) {
            FiltroBusqueda filtro = new FiltroBusqueda();
            filtro.setCampo("ID_SOL_SOLICITUD", SOLICITUD_INTEGRACION_CIR_RED);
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
     * Genera una lista con los sub filtros que se han definido.
     * @return Lista de objetos FiltroBusqueda con la información solicitada
     */
    public ArrayList<FiltroBusqueda> getListaSubFiltrosSolicitudCambioRedNg() {

    	ArrayList<FiltroBusqueda> filtros = new ArrayList<FiltroBusqueda>();
    	
    	if (sna != null) {
            FiltroBusqueda filtro = new FiltroBusqueda();
            filtro.setCampo("ID_SERIE", NG_INTEGRACION_CIR_SOLICITADOS_RED);
            filtro.setValor(sna.intValue(), Integer.class);
            filtros.add(filtro);
        }

    	if (idNir != null) {
            FiltroBusqueda filtro = new FiltroBusqueda();
            filtro.setCampo("ID_NIR", NG_INTEGRACION_CIR_SOLICITADOS_RED);
            filtro.setValor(idNir.intValue(), Integer.class);
            filtros.add(filtro);
        }
    	
    	if (zona != null) {
            FiltroBusqueda filtro = new FiltroBusqueda();
            filtro.setCampo("ID_REGION", NG_INTEGRACION_CIR_SOLICITADOS_RED);
            filtro.setValor(zona.intValue(), Integer.class);
            filtros.add(filtro);
        }
    	
    	return filtros;
    }

    /**
     * Genera una lista con los filtros que se han definido para solicitudes 
     * de Cambio de RED de NN en especifico para la tabla de SOL_OFICIO
     * 
     * @return Lista de objetos FiltroBusqueda con la información solicitada
     */
    public ArrayList<FiltroBusqueda> getListaSubFiltrosOficiosCambioRedNg() {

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

    
    /** Limpia los filtros. */
    public void clear() {
    	idEstadoSolicitud = null;
        consecutivo = null;
        proveedor = null;
        usarPaginacion = false;
        numeroPagina = 0;
        resultadosPagina = 0;
        estado = null;
        idNir = null;
        sna = null;
        numIniciofchSolicitud = null;
        numFinalfchSolicitud = null;
        fechaRedistribucionDesde = null;
        fechaRedistribucionHasta = null;
        oficioPstSolicitante = null;
        folioVE = null;
        zona = null;
        fechaOficio = null;
        tipoOficio = null;
        idTipoDestinatario = null;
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
	 * @return the idNir
	 */
	public BigDecimal getIdNir() {
		return idNir;
	}

	/**
	 * @param idNir the idNir to set
	 */
	public void setIdNir(BigDecimal idNir) {
		this.idNir = idNir;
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
	 * @return the zona
	 */
	public BigDecimal getZona() {
		return zona;
	}

	/**
	 * @param zona the zona to set
	 */
	public void setZona(BigDecimal zona) {
		this.zona = zona;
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
