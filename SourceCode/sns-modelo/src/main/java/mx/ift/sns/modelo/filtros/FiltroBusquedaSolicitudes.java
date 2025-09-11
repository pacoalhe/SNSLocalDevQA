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

import mx.ift.sns.modelo.abn.Abn;
import mx.ift.sns.modelo.cidn.CatalogoTipoCodigo;
import mx.ift.sns.modelo.ng.EstadoAbnConsolidar;
import mx.ift.sns.modelo.nng.ClaveServicio;
import mx.ift.sns.modelo.nng.TipoAsignacion;
import mx.ift.sns.modelo.oficios.TipoDestinatario;
import mx.ift.sns.modelo.ot.Estado;
import mx.ift.sns.modelo.ot.Municipio;
import mx.ift.sns.modelo.ot.Poblacion;
import mx.ift.sns.modelo.pst.Proveedor;
import mx.ift.sns.modelo.solicitud.EstadoCesionSolicitada;
import mx.ift.sns.modelo.solicitud.EstadoLiberacionSolicitada;
import mx.ift.sns.modelo.solicitud.EstadoSolicitud;
import mx.ift.sns.modelo.solicitud.TipoNumeracionSol;
import mx.ift.sns.modelo.solicitud.TipoSolicitud;

/**
 * Clase auxiliar para búsqueda de solicitudes genérica. Contiene los filtros que negocio enviará a los DAOS para que
 * construya las querys. Cada variable asignada se considerará un filtro a satisfacer.
 */
public class FiltroBusquedaSolicitudes implements Serializable {

    /** Serial UID. */
    private static final long serialVersionUID = 1L;
    /** Logger de la clase. */
    private static final Logger LOGGER = LoggerFactory.getLogger(FiltroBusquedaSolicitudes.class);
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
    /** Proveedor de servicios PST cesionario. */
    private Proveedor pstCesionario;
    /** Proveedor de servicios PST. */
    private Proveedor proveedor;
    /** Referencia de la solicitud. */
    private String referenciaSolicitud;
    /** Fecha de solicitud. */
    private Date fechaSolicitud;
    /** Fecha de Oficio. */
    private Date fechaOficio;
    /** Rango inicio fecha Asignación. */
    private Date fechaAsignacionDesde;
    /** Rango final fecha Asignación. */
    private Date fechaAsignacionHasta;
    /** Rango inicio fecha Liberación. */
    private Date fechaLiberacionDesde;
    /** Rango final fecha Liberación. */
    private Date fechaLiberacionHasta;
    /** Rango inicio fecha de Implementación. */
    private Date fechaImplementacionDesde;
    /** Rango inicio final de Implementación. */
    private Date fechaImplementacionHasta;
    /** Estado de solicitud. */
    private EstadoSolicitud estado;
    /** Estado de Liberaciones Solicitadas. */
    private EstadoLiberacionSolicitada estatusLibSol;
    /** Estado de Cesiones Solicitadas. */
    private EstadoCesionSolicitada estatusCesSol;
    /** Identificador de Numeración de la región. */
    private BigDecimal idNir;
    /** Identificador de la serie. */
    private BigDecimal sna;
    /** Rango inicio fchSolicitud. */
    private Date numIniciofchSolicitud;
    /** Rango final fchSolicitud. */
    private Date numFinalfchSolicitud;
    /** Rango inicio FechaAsignacion. */
    private Date numInicioFechaAsignacion;
    /** Rango final FechaAsignacion. **/
    private Date numFinalFechaAsignacion;
    /** abnEntrega. **/
    private String abnEntrega;
    /** abnRecibe. **/
    private String abnRecibe;
    /** fechaIniConsolidacion. **/
    private Date fechaIniConsolidacion;
    /** fechaFinConsolidacion. **/
    private Date fechaFinConsolidacion;
    /** Rango inicio Fecha Redistribución. */
    private Date fechaRedistribucionDesde;
    /** Rango final Fecha Autorización. */
    private Date fechaRedistribucionHasta;
    /** Fecha inicio Cambio Ido Red. */
    private Date fechaCambioIdoRedDesde;
    /** Fecha final Cambio Ido Red. */
    private Date fechaCambioIdoRedHasta;
    /** Estado de Estado. */
    private Estado estadoMun; 
    /** Estado de Municipio. */
    private Municipio municipio;
    /** Estado de Poblacion. */
    private Poblacion poblacion;
    /** Tipo de trámite. */
    private TipoSolicitud tipoSolicitud;
    /** Número de oficio del PST Solicitante. */
    private String oficioPstSolicitante;
    /** Estado de Abn a Consolidar. */
    private EstadoAbnConsolidar estatusAbnConso;
    /** Identificador de la Clave de Servicio. */
    private BigDecimal idClaveServicio;
    /** Tipo de asignación. */
    private TipoAsignacion tipoAsignacion;
    /** Cliente. */
    private String cliente;
    /** Rango inicio FechaAsignacion. */
    private Date fechaIniTramitacion;
    /** Rango final FechaAsignacion. **/
    private Date fechaFinTramitacion;
    /** Clave de servicio. */
    private ClaveServicio claveServicio;
    /** Folio de la ventanilla electronica, viene siendo el id_tramite_control en la BD */
    private BigDecimal folioVE;
    /** Es el id_region que viene del catalogo de CAT_REGION o es el primer digito del codigo del NIR */
    private BigDecimal zona;
    /** Nos indica si el tipo de numeracion, si es especifica (E) o por bloque (B) */
    private String tipoNumeracion;
    /** Filtro para indicar un numero especifico no geográfico */
    private String numeroEspecificoNoGeografico;
    /** Tipo de oficio */
    private TipoDestinatario tipoOficio;
    /** MAYRA */
    private String numeracionInicial;
    private String numeracionFinal;
    /** Variable que indica el tipo de numeración sobre el cual se va a realizar una integración */
    private TipoNumeracionSol idTipoNumeracion;
    /** Variable que indica el tipo de código sobre el cual se va a realizar una integración */
    private CatalogoTipoCodigo idTipoCodigo;
    /** Rango inicio fecha Liberación. */
    private Date fechaCuarentenaDesde;
    private Date fechaCuarentenaHasta;

    

    /** Constructor, por defect vacío. */
    public FiltroBusquedaSolicitudes() {
    }

    /**
     * Genera una lista con los filtros que se han definido.
     * @return Lista de objetos FiltroBusqueda con la información solicitada
     */
    public ArrayList<FiltroBusqueda> getListaFiltrosSolicitudCesionNg() {

        ArrayList<FiltroBusqueda> filtros = new ArrayList<FiltroBusqueda>();

        // Búsqueda sobre tabla NG_SOLICITUD_CESION -> sl
        if (referenciaSolicitud != null) {
            FiltroBusqueda filtro = new FiltroBusqueda();
            filtro.setCampo("referencia", "sl");
            filtro.setValor(referenciaSolicitud, String.class);
            filtros.add(filtro);
        }

        if (consecutivo != null) {
            FiltroBusqueda filtro = new FiltroBusqueda();
            filtro.setCampo("id", "sl");
            filtro.setValor(Long.parseLong(consecutivo), Long.class);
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

        if (estado != null) {
            FiltroBusqueda filtro = new FiltroBusqueda();
            filtro.setCampo("estadoSolicitud", "sl");
            filtro.setValor(estado, EstadoSolicitud.class);
            filtros.add(filtro);
        }

        if (proveedor != null) {
            FiltroBusqueda filtro = new FiltroBusqueda();
            filtro.setCampo("proveedorSolicitante", "sl");
            filtro.setValor(proveedor, Proveedor.class);
            filtros.add(filtro);
        }

        if (pstCesionario != null) {
            FiltroBusqueda filtro = new FiltroBusqueda();
            filtro.setCampo("proveedorCesionario", "sl");
            filtro.setValor(pstCesionario, Proveedor.class);
            filtros.add(filtro);
        }

        if (oficioPstSolicitante != null) {
            FiltroBusqueda filtro = new FiltroBusqueda();
            filtro.setCampo("numOficio", "of");
            filtro.setValor(oficioPstSolicitante, String.class);
            filtro.setLike(true);
            filtros.add(filtro);
        }

        // Búsqueda sobre tabla NG_CESION_SOLICITADA -> cs
        if (fechaImplementacionDesde != null) {
            try {
                FiltroBusqueda filtro = new FiltroBusqueda();
                filtro.setCampo("fechaCesion", "cl");
                filtro.setValor(formateador.parse(formateador.format(fechaImplementacionDesde)), Date.class);
                filtro.setFechaDesde(true);
                filtros.add(filtro);
            } catch (ParseException e) {
                LOGGER.error("Fecha incorrecta: " + numIniciofchSolicitud.toString());
            }
        }

        if (fechaImplementacionHasta != null) {
            FiltroBusqueda filtro = new FiltroBusqueda();
            filtro.setCampo("fechaCesion", "cl");
            filtro.setFechaHasta(true);

            Calendar calendarInstance = Calendar.getInstance();
            calendarInstance.setTime(fechaImplementacionHasta);
            calendarInstance.add(Calendar.DAY_OF_MONTH, 1);

            filtro.setValor(calendarInstance.getTime(), Date.class);
            filtros.add(filtro);
        }

        if (idNir != null) {
            FiltroBusqueda filtro = new FiltroBusqueda();
            filtro.setCampo("idNir", "cl");
            filtro.setValor(idNir, BigDecimal.class);
            filtros.add(filtro);
        }

        if (sna != null) {
            FiltroBusqueda filtro = new FiltroBusqueda();
            filtro.setCampo("sna", "cl");
            filtro.setValor(sna, BigDecimal.class);
            filtros.add(filtro);
        }

        if (estatusCesSol != null) {
            FiltroBusqueda filtro = new FiltroBusqueda();
            filtro.setCampo("estado", "cl");
            filtro.setValor(estatusCesSol, EstadoCesionSolicitada.class);
            filtros.add(filtro);
        }

        if (folioVE != null) {
            FiltroBusqueda filtro = new FiltroBusqueda();
            filtro.setCampo("idTramiteControl", "sl");
            filtro.setValor(folioVE, BigDecimal.class);
            filtros.add(filtro);
        }

        if (zona != null) {
            FiltroBusqueda filtro = new FiltroBusqueda();
            filtro.setValor(zona, BigDecimal.class);
            filtro.setCampo("cdgNir", "cl");
            filtro.setZonaExiste(true);
            filtro.setSearchBySubstring(true);
            filtro.setSubstringFinal(0);
            filtro.setSubstringFinal(1);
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
    public ArrayList<FiltroBusqueda> getListaFiltrosSolicitudCesionNng() {

        ArrayList<FiltroBusqueda> filtros = new ArrayList<FiltroBusqueda>();

        // Búsqueda sobre tabla NNG_SOLICITUD_CESION -> sl
        if (referenciaSolicitud != null) {
            FiltroBusqueda filtro = new FiltroBusqueda();
            filtro.setCampo("referencia", "sl");
            filtro.setValor(referenciaSolicitud, String.class);
            filtros.add(filtro);
        }

        if (consecutivo != null) {
            FiltroBusqueda filtro = new FiltroBusqueda();
            filtro.setCampo("id", "sl");
            filtro.setValor(Long.parseLong(consecutivo), Long.class);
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

        if (estado != null) {
            FiltroBusqueda filtro = new FiltroBusqueda();
            filtro.setCampo("estadoSolicitud", "sl");
            filtro.setValor(estado, EstadoSolicitud.class);
            filtros.add(filtro);
        }

        if (proveedor != null) {
            FiltroBusqueda filtro = new FiltroBusqueda();
            filtro.setCampo("proveedorSolicitante", "sl");
            filtro.setValor(proveedor, Proveedor.class);
            filtros.add(filtro);
        }

        if (pstCesionario != null) {
            FiltroBusqueda filtro = new FiltroBusqueda();
            filtro.setCampo("proveedorCesionario", "sl");
            filtro.setValor(pstCesionario, Proveedor.class);
            filtros.add(filtro);
        }

        if (oficioPstSolicitante != null) {
            FiltroBusqueda filtro = new FiltroBusqueda();
            filtro.setCampo("numOficioSolicitante", "sl");
            filtro.setValor(oficioPstSolicitante, String.class);
            filtros.add(filtro);
        }

        // Búsqueda sobre tabla NNG_CESION_SOLICITADA -> cs
        if (fechaImplementacionDesde != null) {
            try {
                FiltroBusqueda filtro = new FiltroBusqueda();
                filtro.setCampo("fechaCesion", "cl");
                filtro.setValor(formateador.parse(formateador.format(fechaImplementacionDesde)), Date.class);
                filtro.setFechaDesde(true);
                filtros.add(filtro);
            } catch (ParseException e) {
                LOGGER.error("Fecha incorrecta: " + numIniciofchSolicitud.toString());
            }
        }

        if (fechaImplementacionHasta != null) {
            FiltroBusqueda filtro = new FiltroBusqueda();
            filtro.setCampo("fechaCesion", "cl");
            filtro.setFechaHasta(true);

            Calendar calendarInstance = Calendar.getInstance();
            calendarInstance.setTime(fechaImplementacionHasta);
            calendarInstance.add(Calendar.DAY_OF_MONTH, 1);

            filtro.setValor(calendarInstance.getTime(), Date.class);
            filtros.add(filtro);
        }

        if (idClaveServicio != null) {
            FiltroBusqueda filtro = new FiltroBusqueda();
            filtro.setCampo("idClaveServicio", "cl");
            filtro.setValor(idClaveServicio, BigDecimal.class);
            filtros.add(filtro);
        }

        if (sna != null) {
            FiltroBusqueda filtro = new FiltroBusqueda();
            filtro.setCampo("sna", "cl");
            filtro.setValor(sna, BigDecimal.class);
            filtros.add(filtro);
        }

        if (estatusCesSol != null) {
            FiltroBusqueda filtro = new FiltroBusqueda();
            filtro.setCampo("estatus", "cl");
            filtro.setValor(estatusCesSol, EstadoCesionSolicitada.class);
            filtros.add(filtro);
        }

        if (folioVE != null) {
            FiltroBusqueda filtro = new FiltroBusqueda();
            filtro.setCampo("idTramiteControl", "sl");
            filtro.setValor(folioVE, BigDecimal.class);
            filtros.add(filtro);
        }

        if (tipoNumeracion != null) {
            FiltroBusqueda filtro = new FiltroBusqueda();
            filtro.setCampo("tipoNumeracion", "sl");
            filtro.setValor(tipoNumeracion, String.class);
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
     * @return Lista de pares (clave, valor)
     * @throws Exception exception
     */
    public ArrayList<FiltroBusqueda> getListaFiltrosSolicitudAsignacionNg() throws Exception {

        ArrayList<FiltroBusqueda> filtros = new ArrayList<FiltroBusqueda>();

        if (referenciaSolicitud != null) {
            FiltroBusqueda filtro = new FiltroBusqueda();
            filtro.setCampo("referencia", "sl");
            filtro.setValor(referenciaSolicitud, String.class);
            filtros.add(filtro);
        }

        if (consecutivo != null) {
            FiltroBusqueda filtro = new FiltroBusqueda();
            filtro.setCampo("id", "sl");
            filtro.setValor(Long.parseLong(consecutivo), Long.class);
            filtros.add(filtro);
        }

        if (proveedor != null) {
            FiltroBusqueda filtro = new FiltroBusqueda();
            filtro.setCampo("proveedorSolicitante", "sl");
            filtro.setValor(proveedor, Proveedor.class);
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

        if (numInicioFechaAsignacion != null) {
            try {
                FiltroBusqueda filtro = new FiltroBusqueda();
                filtro.setCampo("fechaAsignacion", "sl");
                filtro.setValor(formateador.parse(formateador.format(numInicioFechaAsignacion)), Date.class);
                filtro.setFechaDesde(true);
                filtros.add(filtro);
            } catch (ParseException e) {
                LOGGER.error("Fecha incorrecta: " + numIniciofchSolicitud.toString());
            }
        }

        if (numFinalFechaAsignacion != null) {
            FiltroBusqueda filtro = new FiltroBusqueda();
            filtro.setCampo("fechaAsignacion", "sl");
            filtro.setFechaHasta(true);

            Calendar calendarInstance = Calendar.getInstance();
            calendarInstance.setTime(numFinalFechaAsignacion);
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

        if (numeracionInicial != null) {
            FiltroBusqueda filtro = new FiltroBusqueda();
            filtro.setCampo("numeroInicial", "ns");
            filtro.setValor(numeracionInicial, BigDecimal.class);
            filtros.add(filtro);
        }

        if (numeracionFinal != null) {
            FiltroBusqueda filtro = new FiltroBusqueda();
            filtro.setCampo("numeroFinal", "ns");
            filtro.setValor(numeracionFinal, BigDecimal.class);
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
     * @return Lista de pares (clave, valor)
     * @throws Exception exception
     */
    public ArrayList<FiltroBusqueda> getListaFiltrosSolicitudAsignacionNng() throws Exception {

        ArrayList<FiltroBusqueda> filtros = new ArrayList<FiltroBusqueda>();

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

        if (numInicioFechaAsignacion != null) {
            try {
                FiltroBusqueda filtro = new FiltroBusqueda();
                filtro.setCampo("fechaAsignacion", "sl");
                filtro.setValor(formateador.parse(formateador.format(numInicioFechaAsignacion)), Date.class);
                filtro.setFechaDesde(true);
                filtros.add(filtro);
            } catch (ParseException e) {
                LOGGER.error("Fecha incorrecta: " + numIniciofchSolicitud.toString());
            }
        }

        if (numFinalFechaAsignacion != null) {
            FiltroBusqueda filtro = new FiltroBusqueda();
            filtro.setCampo("fechaAsignacion", "sl");
            filtro.setFechaHasta(true);

            Calendar calendarInstance = Calendar.getInstance();
            calendarInstance.setTime(numFinalFechaAsignacion);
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

        if (oficioPstSolicitante != null) {
            FiltroBusqueda filtro = new FiltroBusqueda();
            filtro.setCampo("numOficioSolicitante", "sl");
            filtro.setValor(oficioPstSolicitante, String.class);
            filtros.add(filtro);
        }

        if (tipoAsignacion != null) {
            FiltroBusqueda filtro = new FiltroBusqueda();
            filtro.setCampo("tipoAsignacion", "sl");
            filtro.setValor(tipoAsignacion, TipoAsignacion.class);
            filtros.add(filtro);
        }

        if (folioVE != null) {
            FiltroBusqueda filtro = new FiltroBusqueda();
            filtro.setCampo("idTramiteControl", "sl");
            filtro.setValor(folioVE, BigDecimal.class);
            filtros.add(filtro);
        }

        if (cliente != null) {
            FiltroBusqueda filtro = new FiltroBusqueda();
            filtro.setCampo("cliente", "ns");
            filtro.setValor(cliente, String.class);
            filtros.add(filtro);
        }

        if (claveServicio != null) {
            FiltroBusqueda filtro = new FiltroBusqueda();
            filtro.setCampo("claveServicio", "na");
            filtro.setValor(claveServicio, ClaveServicio.class);
            filtros.add(filtro);
        }

        if (sna != null) {
            FiltroBusqueda filtro = new FiltroBusqueda();
            filtro.setCampo("sna", "na");
            filtro.setValor(sna, BigDecimal.class);
            filtros.add(filtro);
        }

        if (numeracionInicial != null) {
            FiltroBusqueda filtro = new FiltroBusqueda();
            filtro.setCampo("inicioRango", "na");
            filtro.setValor(numeracionInicial, BigDecimal.class);
            filtros.add(filtro);
        }

        if (numeracionFinal != null) {
            FiltroBusqueda filtro = new FiltroBusqueda();
            filtro.setCampo("finRango", "na");
            filtro.setValor(numeracionFinal, BigDecimal.class);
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
    public ArrayList<FiltroBusqueda> getListaFiltrosSolicitudLiberacionNg() {

        ArrayList<FiltroBusqueda> filtros = new ArrayList<FiltroBusqueda>();

        // Búsqueda sobre tabla NG_SOLICITUD_LIBERACION -> sl
        if (referenciaSolicitud != null) {
            FiltroBusqueda filtro = new FiltroBusqueda();
            filtro.setCampo("referencia", "sl");
            filtro.setValor(referenciaSolicitud, String.class);
            filtros.add(filtro);
        }

        if (consecutivo != null) {
            FiltroBusqueda filtro = new FiltroBusqueda();
            filtro.setCampo("id", "sl");
            filtro.setValor(Long.parseLong(consecutivo), Long.class);
            filtros.add(filtro);
        }

        if (proveedor != null) {
            FiltroBusqueda filtro = new FiltroBusqueda();
            filtro.setCampo("proveedorSolicitante", "sl");
            filtro.setValor(proveedor, Proveedor.class);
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

        // Búsqueda sobre tabla NG_LIBERACION_SOLICITADA -> ls
        if (fechaLiberacionDesde != null) {
            try {
                FiltroBusqueda filtro = new FiltroBusqueda();
                filtro.setCampo("fechaLiberacion", "ls");
                filtro.setValor(formateador.parse(formateador.format(fechaLiberacionDesde)), Date.class);
                filtro.setFechaDesde(true);
                filtros.add(filtro);
            } catch (ParseException e) {
                LOGGER.error("Fecha incorrecta: " + numIniciofchSolicitud.toString());
            }
        }

        if (fechaLiberacionHasta != null) {
            FiltroBusqueda filtro = new FiltroBusqueda();
            filtro.setCampo("fechaLiberacion", "ls");
            filtro.setFechaHasta(true);

            Calendar calendarInstance = Calendar.getInstance();
            calendarInstance.setTime(fechaLiberacionHasta);
            calendarInstance.add(Calendar.DAY_OF_MONTH, 1);

            filtro.setValor(calendarInstance.getTime(), Date.class);
            filtros.add(filtro);
        }

        if (fechaCuarentenaDesde != null) {
            try {
                FiltroBusqueda filtro = new FiltroBusqueda();
                filtro.setCampo("fechaFinCuarentena", "ls");
                filtro.setValor(formateador.parse(formateador.format(fechaCuarentenaDesde)), Date.class);
                filtro.setFechaDesde(true);
                filtros.add(filtro);
            } catch (ParseException e) {
                LOGGER.error("Fecha incorrecta: " + numIniciofchSolicitud.toString());
            }
        }
        if (fechaCuarentenaHasta != null) {
            try {
                FiltroBusqueda filtro = new FiltroBusqueda();
                filtro.setCampo("fechaFinCuarentena", "ls");
                filtro.setValor(formateador.parse(formateador.format(fechaCuarentenaHasta)), Date.class);
                filtro.setFechaHasta(true);
                filtros.add(filtro);
            } catch (ParseException e) {
                LOGGER.error("Fecha incorrecta: " + numIniciofchSolicitud.toString());
            }
        }

        if (idNir != null) {
            FiltroBusqueda filtro = new FiltroBusqueda();
            filtro.setCampo("idNir", "ls");
            filtro.setValor(idNir, BigDecimal.class);
            filtros.add(filtro);
        }

        if (sna != null) {
            FiltroBusqueda filtro = new FiltroBusqueda();
            filtro.setCampo("sna", "ls");
            filtro.setValor(sna, BigDecimal.class);
            filtros.add(filtro);
        }

        if (estatusLibSol != null) {
            FiltroBusqueda filtro = new FiltroBusqueda();
            filtro.setCampo("estado", "ls");
            filtro.setValor(estatusLibSol, EstadoLiberacionSolicitada.class);
            filtros.add(filtro);
        }

        if (folioVE != null) {
            FiltroBusqueda filtro = new FiltroBusqueda();
            filtro.setCampo("idTramiteControl", "sl");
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
    public ArrayList<FiltroBusqueda> getListaFiltrosSolicitudLiberacionNng() {

        ArrayList<FiltroBusqueda> filtros = new ArrayList<FiltroBusqueda>();

        // Búsqueda sobre tabla NNG_SOLICITUD_LIBERACION -> sl
        if (referenciaSolicitud != null) {
            FiltroBusqueda filtro = new FiltroBusqueda();
            filtro.setCampo("referencia", "sl");
            filtro.setValor(referenciaSolicitud, String.class);
            filtros.add(filtro);
        }

        if (consecutivo != null) {
            FiltroBusqueda filtro = new FiltroBusqueda();
            filtro.setCampo("id", "sl");
            filtro.setValor(Long.parseLong(consecutivo), Long.class);
            filtros.add(filtro);
        }

        if (proveedor != null) {
            FiltroBusqueda filtro = new FiltroBusqueda();
            filtro.setCampo("proveedorSolicitante", "sl");
            filtro.setValor(proveedor, Proveedor.class);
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

        // Búsqueda sobre tabla NNG_LIBERACION_SOLICITADA -> ls
        if (fechaLiberacionDesde != null) {
            try {
                FiltroBusqueda filtro = new FiltroBusqueda();
                filtro.setCampo("fechaLiberacion", "ls");
                filtro.setValor(formateador.parse(formateador.format(fechaLiberacionDesde)), Date.class);
                filtro.setFechaDesde(true);
                filtros.add(filtro);
            } catch (ParseException e) {
                LOGGER.error("Fecha incorrecta: " + numIniciofchSolicitud.toString());
            }
        }

        if (fechaLiberacionHasta != null) {
            FiltroBusqueda filtro = new FiltroBusqueda();
            filtro.setCampo("fechaLiberacion", "ls");
            filtro.setFechaHasta(true);

            Calendar calendarInstance = Calendar.getInstance();
            calendarInstance.setTime(fechaLiberacionHasta);
            calendarInstance.add(Calendar.DAY_OF_MONTH, 1);

            filtro.setValor(calendarInstance.getTime(), Date.class);
            filtros.add(filtro);
        }

        if (idClaveServicio != null) {
            FiltroBusqueda filtro = new FiltroBusqueda();
            filtro.setCampo("idClaveServicio", "ls");
            filtro.setValor(idClaveServicio, BigDecimal.class);
            filtros.add(filtro);
        }

        if (sna != null) {
            FiltroBusqueda filtro = new FiltroBusqueda();
            filtro.setCampo("sna", "ls");
            filtro.setValor(sna, BigDecimal.class);
            filtros.add(filtro);
        }

        if (estatusLibSol != null) {
            FiltroBusqueda filtro = new FiltroBusqueda();
            filtro.setCampo("estatus", "ls");
            filtro.setValor(estatusLibSol, EstadoLiberacionSolicitada.class);
            filtros.add(filtro);
        }

        if (folioVE != null) {
            FiltroBusqueda filtro = new FiltroBusqueda();
            filtro.setCampo("idTramiteControl", "sl");
            filtro.setValor(folioVE, BigDecimal.class);
            filtros.add(filtro);
        }

        if (tipoNumeracion != null) {
            FiltroBusqueda filtro = new FiltroBusqueda();
            filtro.setCampo("tipoNumeracion", "sl");
            filtro.setValor(tipoNumeracion, String.class);
            filtros.add(filtro);
        }

        if (cliente != null) {
            FiltroBusqueda filtro = new FiltroBusqueda();
            filtro.setCampo("cliente", "ls");
            filtro.setValor(cliente, String.class);
            filtro.setLike(true);
            filtros.add(filtro);
        }

        if (numeroEspecificoNoGeografico != null) { // Para el numero especifico ambos cambos deben tener el mismo valor
            FiltroBusqueda filtro = new FiltroBusqueda();
            filtro.setCampo("numInicio", "ls");
            filtro.setValor(numeroEspecificoNoGeografico, String.class);
            filtros.add(filtro);

            FiltroBusqueda filtro2 = new FiltroBusqueda();
            filtro2.setCampo("numFinal", "ls");
            filtro2.setValor(numeroEspecificoNoGeografico, String.class);
            filtros.add(filtro2);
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
    public ArrayList<FiltroBusqueda> getListaFiltrosSolicitudRedistribucionNng() {

        ArrayList<FiltroBusqueda> filtros = new ArrayList<FiltroBusqueda>();

        // Búsqueda sobre la tabla NNG_SOLICITUD_REDISTRIBUCION -> sl
        if (consecutivo != null) {
            FiltroBusqueda filtro = new FiltroBusqueda();
            filtro.setCampo("id", "sl");
            filtro.setValor(Long.parseLong(consecutivo), Long.class);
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

        if (fechaRedistribucionDesde != null) {
            try {
                FiltroBusqueda filtro = new FiltroBusqueda();
                filtro.setCampo("fechaAsignacion", "sl");
                filtro.setValor(formateador.parse(formateador.format(fechaRedistribucionDesde)), Date.class);
                filtro.setFechaDesde(true);
                filtros.add(filtro);
            } catch (ParseException e) {
                LOGGER.error("Fecha incorrecta: " + fechaRedistribucionDesde.toString());
            }
        }

        if (fechaRedistribucionHasta != null) {
            FiltroBusqueda filtro = new FiltroBusqueda();
            filtro.setCampo("fechaAsignacion", "sl");
            filtro.setFechaHasta(true);

            Calendar calendarInstance = Calendar.getInstance();
            calendarInstance.setTime(fechaRedistribucionHasta);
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

        if (oficioPstSolicitante != null) {
            FiltroBusqueda filtro = new FiltroBusqueda();
            filtro.setCampo("numOficioSolicitante", "sl");
            filtro.setValor(oficioPstSolicitante, String.class);
            filtros.add(filtro);
        }

        // Búsqueda sobre tabla NNG_REDISTRIBUCION_SOL -> rs
        if (idClaveServicio != null) {
            FiltroBusqueda filtro = new FiltroBusqueda();
            filtro.setCampo("idClaveServicio", "rs");
            filtro.setValor(idClaveServicio, BigDecimal.class);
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
            filtro.setCampo("idTramiteControl", "sl");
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

        return filtros;
    }

    /**
     * Genera una lista con los filtros que se han definido para la consulta de consolidaciones.
     * @return Lista de pares (clave, valor)
     */
    public ArrayList<FiltroBusqueda> getListaFiltrosSolicitudConsolidacion() {

        ArrayList<FiltroBusqueda> filtros = new ArrayList<FiltroBusqueda>();

        // Búsqueda sobre tabla SOL_SOLICITUD -> sl
        if (consecutivo != null) {
            FiltroBusqueda filtro = new FiltroBusqueda();
            filtro.setCampo("id", "sl");
            filtro.setValor(Long.parseLong(consecutivo), Long.class);
            filtros.add(filtro);
        }

        if (estado != null) {
            FiltroBusqueda filtro = new FiltroBusqueda();
            filtro.setCampo("estadoSolicitud", "sl");
            filtro.setValor(estado, EstadoSolicitud.class);
            filtros.add(filtro);
        }

        if (poblacion != null) {
            Abn abn = new Abn();
            abn.setCodigoAbn(poblacion.getAbn().getCodigoAbn());
            FiltroBusqueda filtro = new FiltroBusqueda();
            filtro.setCampo("abnEntrega", "sl");
            filtro.setValor(abn, BigDecimal.class);
            filtro.setCampoSecundario("abnRecibe", "sl");
            filtro.setValorSecundario(abn, BigDecimal.class);
            filtros.add(filtro);
            filtro.setPoblacion(true);
        }

        if (estadoMun != null) {
            FiltroBusqueda filtro = new FiltroBusqueda();
            filtro.setCampo("estado", "pa");
            filtro.setValor(estadoMun, Estado.class);
            filtros.add(filtro);
            filtro.setEstadoMun(true);
        }

        if (municipio != null) {
            FiltroBusqueda filtro = new FiltroBusqueda();
            filtro.setCampo("municipio", "pa");
            filtro.setValor(municipio, Municipio.class);
            filtros.add(filtro);
            filtro.setMunicipio(true);
        }

        if (abnEntrega != null && !abnEntrega.isEmpty()) {
            Abn abn = new Abn();
            abn.setCodigoAbn(new BigDecimal(abnEntrega));
            FiltroBusqueda filtro = new FiltroBusqueda();
            filtro.setCampo("abnEntrega", "sl");
            filtro.setValor(abn, BigDecimal.class);
            filtros.add(filtro);
        }

        if (abnRecibe != null && !abnRecibe.isEmpty()) {
            Abn abn = new Abn();
            abn.setCodigoAbn(new BigDecimal(abnRecibe));
            FiltroBusqueda filtro = new FiltroBusqueda();
            filtro.setCampo("abnRecibe", "sl");
            filtro.setValor(abn, BigDecimal.class);
            filtros.add(filtro);
        }

        // Búsqueda sobre tabla NG_ABN_CONSOLIDAR -> ac
        if (estatusAbnConso != null) {
            FiltroBusqueda filtro = new FiltroBusqueda();
            filtro.setCampo("estado", "ac");
            filtro.setValor(estatusAbnConso, EstadoAbnConsolidar.class);
            filtros.add(filtro);
        }

        if (fechaIniConsolidacion != null) {
            try {
                FiltroBusqueda filtro = new FiltroBusqueda();
                filtro.setCampo("fechaConsolidacion", "ac");
                filtro.setValor(formateador.parse(formateador.format(fechaIniConsolidacion)), Date.class);
                filtro.setFechaDesde(true);
                filtros.add(filtro);
            } catch (ParseException e) {
                LOGGER.error("Fecha incorrecta: " + fechaIniConsolidacion.toString());
            }
        }

        if (fechaFinConsolidacion != null) {
            FiltroBusqueda filtro = new FiltroBusqueda();
            filtro.setCampo("fechaConsolidacion", "ac");
            filtro.setFechaHasta(true);

            Calendar calendarInstance = Calendar.getInstance();
            calendarInstance.setTime(fechaFinConsolidacion);
            calendarInstance.add(Calendar.DAY_OF_MONTH, 1);

            filtro.setValor(calendarInstance.getTime(), Date.class);
            filtros.add(filtro);
        }

        return filtros;
    }

    /**
     * Genera una lista con los filtros que se han definido para la consulta genérica de solicitudes.
     * @return Lista de pares (clave, valor)
     * @throws Exception exception
     */
    public ArrayList<FiltroBusqueda> getListaFiltrosConsultaGenerica() {
        ArrayList<FiltroBusqueda> filtros = new ArrayList<FiltroBusqueda>();

        // Búsqueda sobre la vista V_SOLICITUD_POBLACION
        if (consecutivo != null) {
            FiltroBusqueda filtro = new FiltroBusqueda();
            filtro.setCampo("solicitud", "vsp");
            filtro.setValor(Long.parseLong(consecutivo), Long.class);
            filtros.add(filtro);
        }
        if (proveedor != null) {
            FiltroBusqueda filtro = new FiltroBusqueda();
            filtro.setCampo("proveedor", "vsp");
            filtro.setValor(proveedor, Proveedor.class);
            filtros.add(filtro);
        }

        if (numIniciofchSolicitud != null) {
            try {
                FiltroBusqueda filtro = new FiltroBusqueda();
                filtro.setCampo("desde-fechaSolicitud", "vsp");
                filtro.setValor(formateador.parse(formateador.format(numIniciofchSolicitud)), Date.class);
                filtro.setFechaDesde(true);
                filtros.add(filtro);
            } catch (ParseException e) {
                LOGGER.error("Fecha incorrecta: " + numIniciofchSolicitud.toString());
            }
        }

        if (numFinalfchSolicitud != null) {
            FiltroBusqueda filtro = new FiltroBusqueda();
            filtro.setCampo("hasta-fechaSolicitud", "vsp");
            filtro.setFechaHasta(true);

            Calendar calendarInstance = Calendar.getInstance();
            calendarInstance.setTime(numFinalfchSolicitud);
            calendarInstance.add(Calendar.DAY_OF_MONTH, 1);

            filtro.setValor(calendarInstance.getTime(), Date.class);
            filtros.add(filtro);
        }

        if (numInicioFechaAsignacion != null) {
            try {
                FiltroBusqueda filtro = new FiltroBusqueda();
                filtro.setCampo("desde-fechaAsignacion", "vsp");
                filtro.setValor(formateador.parse(formateador.format(numInicioFechaAsignacion)), Date.class);
                filtro.setFechaDesde(true);
                filtros.add(filtro);
            } catch (ParseException e) {
                LOGGER.error("Fecha incorrecta: " + numIniciofchSolicitud.toString());
            }
        }

        if (numFinalFechaAsignacion != null) {
            FiltroBusqueda filtro = new FiltroBusqueda();
            filtro.setCampo("hasta-fechaAsignacion", "vsp");
            filtro.setFechaHasta(true);

            Calendar calendarInstance = Calendar.getInstance();
            calendarInstance.setTime(numFinalFechaAsignacion);
            calendarInstance.add(Calendar.DAY_OF_MONTH, 1);

            filtro.setValor(calendarInstance.getTime(), Date.class);
            filtros.add(filtro);
        }
        if (estado != null) {
            FiltroBusqueda filtro = new FiltroBusqueda();
            filtro.setCampo("estatus", "vsp");
            filtro.setValor(estado, EstadoSolicitud.class);
            filtros.add(filtro);
        }
        if (tipoSolicitud != null) {
            FiltroBusqueda filtro = new FiltroBusqueda();
            filtro.setCampo("tipoSolicitud", "vsp");
            filtro.setValor(tipoSolicitud, TipoSolicitud.class);
            filtros.add(filtro);
        }

        if (poblacion != null) {
            FiltroBusqueda filtro = new FiltroBusqueda();
            filtro.setCampo("inegi", "vsp");
            filtro.setValor(poblacion.getInegi(), String.class);
            filtros.add(filtro);

        }

        if (estadoMun != null) {
            FiltroBusqueda filtro = new FiltroBusqueda();
            filtro.setCampo("codEstado", "vsp");
            filtro.setValor(estadoMun.getCodEstado(), String.class);
            filtros.add(filtro);

        }

        if (municipio != null) {
            FiltroBusqueda filtro = new FiltroBusqueda();
            filtro.setCampo("codMunicipio", "vsp");
            filtro.setValor(municipio.getId().getCodMunicipio(), String.class);
            filtros.add(filtro);

        }

        if (oficioPstSolicitante != null) {
            // Número de Oficio
            FiltroBusqueda filtro = new FiltroBusqueda();
            filtro.setCampo("numOficio", "vsp");
            filtro.setValor(oficioPstSolicitante, String.class);
            filtros.add(filtro);
        }

        return filtros;
    }

    /**
     * Genera una lista con los filtros que se han definido para la consulta genérica de solicitudes NNG.
     * @return Lista de pares (clave, valor)
     * @throws Exception exception
     */
    public ArrayList<FiltroBusqueda> getListaFiltrosConsultaGenericaNng() {
        ArrayList<FiltroBusqueda> filtros = new ArrayList<FiltroBusqueda>();

        // Búsqueda sobre la tabla SOL_SOLICITUD
        if (consecutivo != null) {
            FiltroBusqueda filtro = new FiltroBusqueda();
            filtro.setCampo("id", "ss");
            filtro.setValor(Long.parseLong(consecutivo), Long.class);
            filtros.add(filtro);
        }

        if (proveedor != null) {
            FiltroBusqueda filtro = new FiltroBusqueda();
            filtro.setCampo("proveedorSolicitante", "ss");
            filtro.setValor(proveedor, Proveedor.class);
            filtros.add(filtro);
        }

        if (numIniciofchSolicitud != null) {
            try {
                FiltroBusqueda filtro = new FiltroBusqueda();
                filtro.setCampo("fechaSolicitud", "ss");
                filtro.setValor(formateador.parse(formateador.format(numIniciofchSolicitud)), Date.class);
                filtro.setFechaDesde(true);
                filtros.add(filtro);
            } catch (ParseException e) {
                LOGGER.error("Fecha incorrecta: " + numIniciofchSolicitud.toString());
            }
        }

        if (numFinalfchSolicitud != null) {
            FiltroBusqueda filtro = new FiltroBusqueda();
            filtro.setCampo("fechaSolicitud", "ss");
            filtro.setFechaHasta(true);

            Calendar calendarInstance = Calendar.getInstance();
            calendarInstance.setTime(numFinalfchSolicitud);
            calendarInstance.add(Calendar.DAY_OF_MONTH, 1);

            filtro.setValor(calendarInstance.getTime(), Date.class);
            filtros.add(filtro);
        }

        if (fechaIniTramitacion != null) {
            try {
                FiltroBusqueda filtro = new FiltroBusqueda();
                filtro.setCampo("fechaAsignacion", "ss");
                filtro.setValor(formateador.parse(formateador.format(fechaIniTramitacion)), Date.class);
                filtro.setFechaDesde(true);
                filtros.add(filtro);
            } catch (ParseException e) {
                LOGGER.error("Fecha incorrecta: " + fechaIniTramitacion.toString());
            }
        }

        if (fechaFinTramitacion != null) {
            FiltroBusqueda filtro = new FiltroBusqueda();
            filtro.setCampo("fechaAsignacion", "ss");
            filtro.setFechaHasta(true);

            Calendar calendarInstance = Calendar.getInstance();
            calendarInstance.setTime(fechaFinTramitacion);
            calendarInstance.add(Calendar.DAY_OF_MONTH, 1);

            filtro.setValor(calendarInstance.getTime(), Date.class);
            filtros.add(filtro);
        }

        if (estado != null) {
            FiltroBusqueda filtro = new FiltroBusqueda();
            filtro.setCampo("estadoSolicitud", "ss");
            filtro.setValor(estado, EstadoSolicitud.class);
            filtros.add(filtro);
        }

        if (oficioPstSolicitante != null) {
            FiltroBusqueda filtro = new FiltroBusqueda();
            filtro.setCampo("numOficioSolicitante", "ss");
            filtro.setValor(oficioPstSolicitante, String.class);
            filtros.add(filtro);
        }

        if (tipoSolicitud != null) {
            FiltroBusqueda filtro = new FiltroBusqueda();
            filtro.setCampo("tipoSolicitud", "ss");
            filtro.setValor(tipoSolicitud, TipoSolicitud.class);
            filtro.setFiltroTipoSolicitud(true);
            filtros.add(filtro);
        }

        return filtros;
    }

    /**
     * Genera una lista con los filtros que se han definido.
     * @return Lista de objetos FiltroBusqueda con la información solicitada H3120
     */
    public ArrayList<FiltroBusqueda> getListaFiltrosSolicitudCambioIdoRedNg() {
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

        if (sna != null) {
            FiltroBusqueda filtro = new FiltroBusqueda();
            filtro.setCampo("sna", "cl");
            filtro.setValor(sna, BigDecimal.class);
            filtros.add(filtro);
        }

        if (zona != null) {
            FiltroBusqueda filtro = new FiltroBusqueda();
            filtro.setValor(zona, BigDecimal.class);
            filtro.setCampo("cdgNir", "cl");
            filtro.setZonaExiste(true);
            filtros.add(filtro);
        }

        if (idNir != null) {
            FiltroBusqueda filtro = new FiltroBusqueda();
            filtro.setCampo("idNir", "cl");
            filtro.setValor(idNir, BigDecimal.class);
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
            filtro.setCampo("proveedorSolicitante", "cl");
            filtro.setValor(proveedor, Proveedor.class);
            filtros.add(filtro);
        }

        if (fechaCambioIdoRedDesde != null) {
            try {
                FiltroBusqueda filtro = new FiltroBusqueda();
                filtro.setCampo("fechaAsignacion", "cl");
                filtro.setValor(formateador.parse(formateador.format(fechaCambioIdoRedDesde)), Date.class);
                filtro.setFechaDesde(true);
                filtros.add(filtro);
            } catch (ParseException e) {
                LOGGER.error("Fecha incorrecta: " + fechaCambioIdoRedDesde.toString());
            }
        }

        if (fechaCambioIdoRedHasta != null) {
            FiltroBusqueda filtro = new FiltroBusqueda();
            filtro.setCampo("fechaAsignacion", "cl");
            filtro.setFechaHasta(true);

            Calendar calendarInstance = Calendar.getInstance();
            calendarInstance.setTime(fechaCambioIdoRedHasta);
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

        if (oficioPstSolicitante != null) {
            FiltroBusqueda filtro = new FiltroBusqueda();
            filtro.setCampo("numOficioSolicitante", "cl");
            filtro.setValor(oficioPstSolicitante, String.class);
            filtros.add(filtro);
        }

        return filtros;
    }
    
    /**
     * Genera una lista con los filtros que se han definido.
     * @return Lista de pares (clave, valor)
     * @throws Exception exception
     */
    public ArrayList<FiltroBusqueda> getListaFiltrosSolicitudIntegracion() throws Exception {

        ArrayList<FiltroBusqueda> filtros = new ArrayList<FiltroBusqueda>();


        if (consecutivo != null) {
            FiltroBusqueda filtro = new FiltroBusqueda();
            filtro.setCampo("id", "sl");
            filtro.setValor(Long.parseLong(consecutivo), Long.class);
            filtros.add(filtro);
        }

        if (proveedor != null) {
            FiltroBusqueda filtro = new FiltroBusqueda();
            filtro.setCampo("proveedorSolicitante", "sl");
            filtro.setValor(proveedor, Proveedor.class);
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

        if (numInicioFechaAsignacion != null) {
            try {
                FiltroBusqueda filtro = new FiltroBusqueda();
                filtro.setCampo("fechaAsignacion", "sl");
                filtro.setValor(formateador.parse(formateador.format(numInicioFechaAsignacion)), Date.class);
                filtro.setFechaDesde(true);
                filtros.add(filtro);
            } catch (ParseException e) {
                LOGGER.error("Fecha incorrecta: " + numIniciofchSolicitud.toString());
            }
        }

        if (numFinalFechaAsignacion != null) {
            FiltroBusqueda filtro = new FiltroBusqueda();
            filtro.setCampo("fechaAsignacion", "sl");
            filtro.setFechaHasta(true);

            Calendar calendarInstance = Calendar.getInstance();
            calendarInstance.setTime(numFinalFechaAsignacion);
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

        if (fechaRedistribucionDesde != null) {
            try {
                FiltroBusqueda filtro = new FiltroBusqueda();
                filtro.setCampo("fechaAsignacion", "sl");
                filtro.setValor(formateador.parse(formateador.format(fechaRedistribucionDesde)), Date.class);
                filtro.setFechaDesde(true);
                filtros.add(filtro);
            } catch (ParseException e) {
                LOGGER.error("Fecha incorrecta: " + fechaRedistribucionDesde.toString());
            }
        }

        if (fechaRedistribucionHasta != null) {
            FiltroBusqueda filtro = new FiltroBusqueda();
            filtro.setCampo("fechaAsignacion", "sl");
            filtro.setFechaHasta(true);

            Calendar calendarInstance = Calendar.getInstance();
            calendarInstance.setTime(fechaRedistribucionHasta);
            calendarInstance.add(Calendar.DAY_OF_MONTH, 1);

            filtro.setValor(calendarInstance.getTime(), Date.class);
            filtros.add(filtro);
        }
        
        if (idTipoNumeracion != null) {
        	 FiltroBusqueda filtro = new FiltroBusqueda();
             filtro.setCampo("idTipoNumeracion", "sl");
             filtro.setValor(idTipoNumeracion, TipoNumeracionSol.class);
             filtros.add(filtro);
        }
        
        if (idTipoCodigo != null) {
       	 	FiltroBusqueda filtro = new FiltroBusqueda();
            filtro.setCampo("idTipoCodigo", "sl");
            filtro.setValor(idTipoCodigo, CatalogoTipoCodigo.class);
            filtros.add(filtro);
        }
        
        if (claveServicio != null) {
        	FiltroBusqueda filtro = new FiltroBusqueda();
            filtro.setCampo("claveServicio", "ns");
            filtro.setValor(claveServicio.getCodigo(), BigDecimal.class);
            filtros.add(filtro);
        }
        
        if (sna != null) {
        	FiltroBusqueda filtro = new FiltroBusqueda();
            filtro.setCampo("sna", "ns");
            filtro.setValor(sna, BigDecimal.class);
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
        consecutivo = null;
        pstCesionario = null;
        proveedor = null;
        usarPaginacion = false;
        numeroPagina = 0;
        resultadosPagina = 0;
        referenciaSolicitud = null;
        fechaSolicitud = null;
        estado = null;
        idNir = null;
        sna = null;
        numIniciofchSolicitud = null;
        numFinalfchSolicitud = null;
        numInicioFechaAsignacion = null;
        numFinalFechaAsignacion = null;
        abnEntrega = null;
        abnRecibe = null;
        fechaIniConsolidacion = null;
        fechaFinConsolidacion = null;
        estadoMun = null;
        municipio = null;
        tipoSolicitud = null;
        fechaAsignacionHasta = null;
        fechaAsignacionDesde = null;
        fechaRedistribucionDesde = null;
        fechaRedistribucionHasta = null;
        oficioPstSolicitante = null;
        idClaveServicio = null;
        tipoAsignacion = null;
        cliente = null;
        fechaIniTramitacion = null;
        fechaFinTramitacion = null;
        folioVE = null;
        zona = null;
        tipoNumeracion = null;
        numeracionInicial = null;
        numeracionFinal = null;
        tipoOficio = null;
        fechaOficio = null;
    }

    @Override
    public String toString() {
        StringBuilder trace = new StringBuilder();
        if (consecutivo != null) {
            trace.append("consecutivo").append(": ").append(consecutivo).append(", ");
        }
        if (proveedor != null) {
            trace.append("proveedor").append(": ").append(proveedor).append(", ");
        }
        if (pstCesionario != null) {
            trace.append("pstCesionario").append(": ").append(pstCesionario).append(", ");
        }
        if (fechaSolicitud != null) {
            trace.append("fechaSolicitud").append(": ").append(fechaSolicitud).append(", ");
        }
        if (fechaSolicitud != null) {
            trace.append("fechaOficio").append(": ").append(fechaOficio).append(", ");
        }
        if (numIniciofchSolicitud != null) {
            trace.append("numIniciofchSolicitud").append(": ").append(numIniciofchSolicitud).append(", ");
        }
        if (numFinalfchSolicitud != null) {
            trace.append("numFinalfchSolicitud").append(": ").append(numFinalfchSolicitud).append(", ");
        }
        if (fechaAsignacionDesde != null) {
            trace.append("fechaAsignacionDesde").append(": ").append(fechaAsignacionDesde).append(", ");
        }
        if (fechaAsignacionHasta != null) {
            trace.append("fechaAsignacionHasta").append(": ").append(fechaAsignacionHasta).append(", ");
        }
        if (numInicioFechaAsignacion != null) {
            trace.append("numInicioFechaAsignacion").append(": ").append(numInicioFechaAsignacion).append(", ");
        }
        if (numFinalFechaAsignacion != null) {
            trace.append("numFinalFechaAsignacion").append(": ").append(numFinalFechaAsignacion).append(", ");
        }
        if (fechaIniConsolidacion != null) {
            trace.append("fechaIniConsolidacion").append(": ").append(fechaIniConsolidacion).append(", ");
        }
        if (fechaFinConsolidacion != null) {
            trace.append("fechaFinConsolidacion").append(": ").append(fechaFinConsolidacion).append(", ");
        }
        if (fechaImplementacionDesde != null) {
            trace.append("fechaImplementacionDesde").append(": ").append(fechaImplementacionDesde).append(", ");
        }
        if (fechaImplementacionHasta != null) {
            trace.append("fechaImplementacionHasta").append(": ").append(fechaImplementacionHasta).append(", ");
        }
        if (fechaLiberacionDesde != null) {
            trace.append("fechaLiberacionDesde").append(": ").append(fechaLiberacionDesde).append(", ");
        }
        if (fechaLiberacionHasta != null) {
            trace.append("fechaLiberacionHasta").append(": ").append(fechaLiberacionHasta).append(", ");
        }
        if (fechaRedistribucionDesde != null) {
            trace.append("fechaRedistribucionDesde").append(": ").append(fechaRedistribucionDesde).append(", ");
        }
        if (fechaRedistribucionHasta != null) {
            trace.append("fechaRedistribucionHasta").append(": ").append(fechaRedistribucionHasta).append(", ");
        }
        if (oficioPstSolicitante != null) {
            trace.append("oficioPstSolicitante").append(": ").append(oficioPstSolicitante).append(", ");
        }
        if (estado != null) {
            trace.append("estado").append(": ").append(estado.getCodigo()).append(", ");
        }
        if (abnEntrega != null) {
            trace.append("abnEntrega").append(": ").append(abnEntrega).append(", ");
        }
        if (abnRecibe != null) {
            trace.append("abnRecibe").append(": ").append(abnRecibe).append(", ");
        }
        if (estadoMun != null) {
            trace.append("estadoMun").append(": ").append(estadoMun).append(", ");
        }
        if (municipio != null) {
            trace.append("municipio").append(": ").append(municipio).append(", ");
        }
        if (poblacion != null) {
            trace.append("poblacion").append(": ").append(poblacion).append(", ");
        }
        if (idNir != null) {
            trace.append("idNir").append(": ").append(idNir).append(", ");
        }
        if (idClaveServicio != null) {
            trace.append("idClaveServicio").append(": ").append(idClaveServicio).append(", ");
        }
        if (sna != null) {
            trace.append("sna").append(": ").append(sna).append(", ");
        }
        if (fechaIniTramitacion != null) {
            trace.append("fechaIniTramitacion").append(": ").append(fechaIniTramitacion).append(", ");
        }
        if (fechaFinTramitacion != null) {
            trace.append("fechaFinTramitacion").append(": ").append(fechaFinTramitacion).append(", ");
        }
        if (folioVE != null) {
            trace.append("folioVE").append(": ").append(folioVE).append(", ");
        }
        if (zona != null) {
            trace.append("zona").append(": ").append(zona).append(", ");
        }
        trace.append("usarPaginacion").append(": ").append(usarPaginacion).append(", ");
        if (usarPaginacion) {
            trace.append("numeroPagina").append(": ").append(numeroPagina).append(", ");
            trace.append("resultadosPagina").append(": ").append(resultadosPagina);
        }
        if (numeracionInicial != null) {
            trace.append("numeroInicial").append(": ").append(numeracionInicial).append(", ");
        }
        if (numeracionFinal != null) {
            trace.append("numeroFinal").append(": ").append(numeracionFinal).append(", ");
        }
        return trace.toString();
    }

    // GETTERS & SETTERS

    /**
     * Consecutivo, entero de 9 dígitos.
     * @return consecutivo consecutivo
     */
    public String getConsecutivo() {
        return consecutivo;
    }

    /**
     * Consecutivo, entero de 9 dígitos.
     * @param consecutivo consecutivo
     */
    public void setConsecutivo(String consecutivo) {
        this.consecutivo = consecutivo;
    }

    /**
     * Proveedor de servicios PST.
     * @return proveedor proveedor
     */
    public Proveedor getProveedor() {
        return proveedor;
    }

    /**
     * Proveedor de servicios PST.
     * @param proveedor proveedor
     */
    public void setProveedor(Proveedor proveedor) {
        this.proveedor = proveedor;
    }

    /**
     * Fecha de solicitud.
     * @return fechaSolicitud fechaSolicitud
     **/
    public Date getFechaSolicitud() {
        return fechaSolicitud;
    }

    /**
     * Fecha de solicitud.
     * @param fechaSolicitud fechaSolicitud
     **/
    public void setFechaSolicitud(Date fechaSolicitud) {
        this.fechaSolicitud = fechaSolicitud;
    }

    /**
     * Estado de solicitud.
     * @return estado estado
     **/
    public EstadoSolicitud getEstado() {
        return estado;
    }

    /**
     * Estado de solicitud.
     * @param estado estado
     **/
    public void setEstado(EstadoSolicitud estado) {
        this.estado = estado;
    }

    /**
     * @return the pstCesionario
     */
    public Proveedor getPstCesionario() {
        return pstCesionario;
    }

    /**
     * @param pstCesionario the pstCesionario to set
     */
    public void setPstCesionario(Proveedor pstCesionario) {
        this.pstCesionario = pstCesionario;
    }

    /** @return numIniciofchSolicitud */
    public Date getNumIniciofchSolicitud() {
        return numIniciofchSolicitud;
    }

    /** @param numIniciofchSolicitud */
    public void setNumIniciofchSolicitud(Date numIniciofchSolicitud) {
        this.numIniciofchSolicitud = numIniciofchSolicitud;
    }

    /** @return numFinalfchSolicitud */
    public Date getNumFinalfchSolicitud() {
        return numFinalfchSolicitud;
    }

    /** @param numFinalfchSolicitud */
    public void setNumFinalfchSolicitud(Date numFinalfchSolicitud) {
        this.numFinalfchSolicitud = numFinalfchSolicitud;
    }

    /**
     * abnEntrega.
     * @return the abnEntrega
     */
    public String getAbnEntrega() {
        return abnEntrega;
    }

    /**
     * abnEntrega.
     * @param abnEntrega the abnEntrega to set
     */
    public void setAbnEntrega(String abnEntrega) {
        this.abnEntrega = abnEntrega;
    }

    /**
     * abnRecibe.
     * @return the abnRecibe
     */
    public String getAbnRecibe() {
        return abnRecibe;
    }

    /**
     * abnRecibe.
     * @param abnRecibe the abnRecibe to set
     */
    public void setAbnRecibe(String abnRecibe) {
        this.abnRecibe = abnRecibe;
    }

    /**
     * fechaIniConsolidacion.
     * @return the fechaIniConsolidacion
     */
    public Date getFechaIniConsolidacion() {
        return fechaIniConsolidacion;
    }

    /**
     * fechaIniConsolidacion.
     * @param fechaIniConsolidacion the fechaIniConsolidacion to set
     */
    public void setFechaIniConsolidacion(Date fechaIniConsolidacion) {
        this.fechaIniConsolidacion = fechaIniConsolidacion;
    }

    /**
     * fechaFinConsolidacion.
     * @return the fechaFinConsolidacion
     */
    public Date getFechaFinConsolidacion() {
        return fechaFinConsolidacion;
    }

    /**
     * fechaFinConsolidacion.
     * @param fechaFinConsolidacion the fechaFinConsolidacion to set
     */
    public void setFechaFinConsolidacion(Date fechaFinConsolidacion) {
        this.fechaFinConsolidacion = fechaFinConsolidacion;
    }

    /**
     * Estado de Estado.
     * @return the estadoMun
     */
    public Estado getEstadoMun() {
        return estadoMun;
    }

    /**
     * Estado de Estado.
     * @param estadoMun the estadoMun to set
     */
    public void setEstadoMun(Estado estadoMun) {
        this.estadoMun = estadoMun;
    }

    /**
     * Estado de Municipio.
     * @return the municipio
     */
    public Municipio getMunicipio() {
        return municipio;
    }

    /**
     * Estado de Municipio.
     * @param municipio the municipio to set
     */
    public void setMunicipio(Municipio municipio) {
        this.municipio = municipio;
    }

    /**
     * Estado de Poblacion.
     * @return the poblacion
     */
    public Poblacion getPoblacion() {
        return poblacion;
    }

    /**
     * Estado de Poblacion.
     * @param poblacion the poblacion to set
     */
    public void setPoblacion(Poblacion poblacion) {
        this.poblacion = poblacion;
    }

    /**
     * Rango inicio FechaAsignacion.
     * @return the numInicioFechaAsignacion
     */
    public Date getNumInicioFechaAsignacion() {
        return numInicioFechaAsignacion;
    }

    /**
     * Rango inicio FechaAsignacion.
     * @param numInicioFechaAsignacion the numInicioFechaAsignacion to set
     */
    public void setNumInicioFechaAsignacion(Date numInicioFechaAsignacion) {
        this.numInicioFechaAsignacion = numInicioFechaAsignacion;
    }

    /**
     * Rango final FechaAsignacion.
     * @return the numFinalFechaAsignacion
     */
    public Date getNumFinalFechaAsignacion() {
        return numFinalFechaAsignacion;
    }

    /**
     * Rango final FechaAsignacion.
     * @param numFinalFechaAsignacion the numFinalFechaAsignacion to set
     */
    public void setNumFinalFechaAsignacion(Date numFinalFechaAsignacion) {
        this.numFinalFechaAsignacion = numFinalFechaAsignacion;
    }

    /**
     * Indica si se ha de utilizar paginación en la búsqueda.
     * @return boolean
     */
    public boolean isUsarPaginacion() {
        return usarPaginacion;
    }

    /**
     * Indica si se ha de utilizar paginación en la búsqueda.
     * @param usarPaginacion boolean
     */
    public void setUsarPaginacion(boolean usarPaginacion) {
        this.usarPaginacion = usarPaginacion;
    }

    /**
     * Usando paginación, indica en el número de bloque.
     * @return numeroPagina int
     */
    public int getNumeroPagina() {
        return numeroPagina;
    }

    /**
     * Usando paginación, indica en el número de bloque.
     * @param numeroPagina int
     */
    public void setNumeroPagina(int numeroPagina) {
        this.numeroPagina = numeroPagina;
    }

    /**
     * Usando paginación, indica el número de resultados por bloque.
     * @return int
     */
    public int getResultadosPagina() {
        return resultadosPagina;
    }

    /**
     * Usando paginación, indica el número de resultados por bloque.
     * @param resultadosPagina int
     */
    public void setResultadosPagina(int resultadosPagina) {
        this.resultadosPagina = resultadosPagina;
    }

    /**
     * identificador de referenciaSolicitud.
     * @return referenciaSolicitud
     */
    public String getReferenciaSolicitud() {
        return referenciaSolicitud;
    }

    /**
     * identificador de referenciaSolicitud.
     * @param referenciaSolicitud String
     */
    public void setReferenciaSolicitud(String referenciaSolicitud) {
        this.referenciaSolicitud = referenciaSolicitud;
    }

    /**
     * Identificador de Numeración de la región.
     * @return BigDecimal
     */
    public BigDecimal getIdNir() {
        return idNir;
    }

    /**
     * Identificador de Numeración de la región.
     * @param idNir BigDecimal
     */
    public void setIdNir(BigDecimal idNir) {
        this.idNir = idNir;
    }

    /**
     * Identificador de la serie.
     * @return BigDecimal
     */
    public BigDecimal getSna() {
        return sna;
    }

    /**
     * Identificador de la serie.
     * @param sna BigDecimal
     */
    public void setSna(BigDecimal sna) {
        this.sna = sna;
    }

    /**
     * Formateador de fechas.
     * @return the formateador
     */
    public SimpleDateFormat getFormateador() {
        return formateador;
    }

    /**
     * Formateador de fechas.
     * @param formateador the formateador to set
     */
    public void setFormateador(SimpleDateFormat formateador) {
        this.formateador = formateador;
    }

    /**
     * Tipo de trámite.
     * @return the tipoSolicitud
     */
    public TipoSolicitud getTipoSolicitud() {
        return tipoSolicitud;
    }

    /**
     * Tipo de trámite.
     * @param tipoSolicitud the tipoSolicitud to set
     */
    public void setTipoSolicitud(TipoSolicitud tipoSolicitud) {
        this.tipoSolicitud = tipoSolicitud;
    }

    /**
     * Rango inicio fecha Asingación.
     * @return Date
     */
    public Date getFechaAsignacionDesde() {
        return fechaAsignacionDesde;
    }

    /**
     * Rango inicio fecha Asingación.
     * @param fechaAsignacionDesde Date
     */
    public void setFechaAsignacionDesde(Date fechaAsignacionDesde) {
        this.fechaAsignacionDesde = fechaAsignacionDesde;
    }

    /**
     * Rango final fecha Asingación.
     * @return Date
     */
    public Date getFechaAsignacionHasta() {
        return fechaAsignacionHasta;
    }

    /**
     * Rango final fecha Asingación.
     * @param fechaAsignacionHasta Date
     */
    public void setFechaAsignacionHasta(Date fechaAsignacionHasta) {
        this.fechaAsignacionHasta = fechaAsignacionHasta;
    }

    /**
     * Rango inicio fecha Liberación.
     * @return Date
     */
    public Date getFechaLiberacionDesde() {
        return fechaLiberacionDesde;
    }

    /**
     * Rango inicio fecha Liberación.
     * @param fechaLiberacionDesde Date
     */
    public void setFechaLiberacionDesde(Date fechaLiberacionDesde) {
        this.fechaLiberacionDesde = fechaLiberacionDesde;
    }

    /**
     * Rango final fecha Liberación.
     * @return Date
     */
    public Date getFechaLiberacionHasta() {
        return fechaLiberacionHasta;
    }

    /**
     * Rango final fecha Liberación.
     * @param fechaLiberacionHasta Date
     */
    public void setFechaLiberacionHasta(Date fechaLiberacionHasta) {
        this.fechaLiberacionHasta = fechaLiberacionHasta;
    }

    /**
     * Rango Inicial fecha Redistribución.
     * @return Date
     */
    public Date getFechaRedistribucionDesde() {
        return fechaRedistribucionDesde;
    }

    /**
     * Rango Inicial fecha Redistribución.
     * @param fechaRedistribucionDesde Date
     */
    public void setFechaRedistribucionDesde(Date fechaRedistribucionDesde) {
        this.fechaRedistribucionDesde = fechaRedistribucionDesde;
    }

    /**
     * Rango Final fecha Redistribución.
     * @return Date
     */
    public Date getFechaRedistribucionHasta() {
        return fechaRedistribucionHasta;
    }

    /**
     * Rango Final fecha Redistribución.
     * @param fechaRedistribucionHasta Date
     */
    public void setFechaRedistribucionHasta(Date fechaRedistribucionHasta) {
        this.fechaRedistribucionHasta = fechaRedistribucionHasta;
    }

    /**
     * Estatus de las Liberaciones Solicitadas asociadas a la Solicitud.
     * @return EstadoLiberacionSolicitada
     */
    public EstadoLiberacionSolicitada getEstatusLibSol() {
        return estatusLibSol;
    }

    /**
     * Estatus de las Liberaciones Solicitadas asociadas a la Solicitud.
     * @param estatusLibSol EstadoLiberacionSolicitada
     */
    public void setEstatusLibSol(EstadoLiberacionSolicitada estatusLibSol) {
        this.estatusLibSol = estatusLibSol;
    }

    /**
     * Estatus de las Cesiones Solicitadas asociadas a la Solicitud.
     * @return EstadoCesionSolicitada
     */
    public EstadoCesionSolicitada getEstatusCesSol() {
        return estatusCesSol;
    }

    /**
     * Estatus de las Cesiones Solicitadas asociadas a la Solicitud.
     * @param estatusCesSol EstadoCesionSolicitada
     */
    public void setEstatusCesSol(EstadoCesionSolicitada estatusCesSol) {
        this.estatusCesSol = estatusCesSol;
    }

    /**
     * Número de oficio del PST Solicitante.
     * @return String
     */
    public String getOficioPstSolicitante() {
        return oficioPstSolicitante;
    }

    /**
     * Número de oficio del PST Solicitante.
     * @param oficioPstSolicitante String
     */
    public void setOficioPstSolicitante(String oficioPstSolicitante) {
        this.oficioPstSolicitante = oficioPstSolicitante;
    }

    /**
     * Estado de Abn a Consolidar.
     * @return the estatusAbnConso
     */
    public EstadoAbnConsolidar getEstatusAbnConso() {
        return estatusAbnConso;
    }

    /**
     * Estado de Abn a Consolidar.
     * @param estatusAbnConso the estatusAbnConso to set
     */
    public void setEstatusAbnConso(EstadoAbnConsolidar estatusAbnConso) {
        this.estatusAbnConso = estatusAbnConso;
    }

    /**
     * Rango inicio fecha de Implementación.
     * @return the fechaImplementacionDesde
     */
    public Date getFechaImplementacionDesde() {
        return fechaImplementacionDesde;
    }

    /**
     * Rango inicio fecha de Implementación.
     * @param fechaImplementacionDesde the fechaImplementacionDesde to set
     */
    public void setFechaImplementacionDesde(Date fechaImplementacionDesde) {
        this.fechaImplementacionDesde = fechaImplementacionDesde;
    }

    /**
     * Rango inicio final de Implementación.
     * @return the fechaImplementacionHasta
     */
    public Date getFechaImplementacionHasta() {
        return fechaImplementacionHasta;
    }

    /**
     * Rango inicio final de Implementación.
     * @param fechaImplementacionHasta the fechaImplementacionHasta to set
     */
    public void setFechaImplementacionHasta(Date fechaImplementacionHasta) {
        this.fechaImplementacionHasta = fechaImplementacionHasta;
    }

    /**
     * Tipo de asignación.
     * @return the tipoAsignacion
     */
    public TipoAsignacion getTipoAsignacion() {
        return tipoAsignacion;
    }

    /**
     * Tipo de asignación.
     * @param tipoAsignacion the tipoAsignacion to set
     */
    public void setTipoAsignacion(TipoAsignacion tipoAsignacion) {
        this.tipoAsignacion = tipoAsignacion;
    }

    /**
     * Cliente de la numeración.
     * @return String
     */
    public String getCliente() {
        return cliente;
    }

    /**
     * Cliente de la numeración.
     * @param cliente String
     */
    public void setCliente(String cliente) {
        this.cliente = cliente;
    }

    /**
     * Rango inicio FechaAsignacion.
     * @return the fechaIniTramitacion
     */
    public Date getFechaIniTramitacion() {
        return fechaIniTramitacion;
    }

    /**
     * Rango inicio FechaAsignacion.
     * @param fechaIniTramitacion the fechaIniTramitacion to set
     */
    public void setFechaIniTramitacion(Date fechaIniTramitacion) {
        this.fechaIniTramitacion = fechaIniTramitacion;
    }

    /**
     * Rango final FechaAsignacion.
     * @return the fechaFinTramitacion
     */
    public Date getFechaFinTramitacion() {
        return fechaFinTramitacion;
    }

    /**
     * Rango final FechaAsignacion.
     * @param fechaFinTramitacion the fechaFinTramitacion to set
     */
    public void setFechaFinTramitacion(Date fechaFinTramitacion) {
        this.fechaFinTramitacion = fechaFinTramitacion;
    }

    /**
     * Identificador de la clave de servicio.
     * @return BigDecimal
     */
    public BigDecimal getIdClaveServicio() {
        return idClaveServicio;
    }

    /**
     * Identificador de la clave de servicio.
     * @param idClaveServicio BigDecimal
     */
    public void setIdClaveServicio(BigDecimal idClaveServicio) {
        this.idClaveServicio = idClaveServicio;
    }

    /**
     * Clave de servicio.
     * @return the claveServicio
     */
    public ClaveServicio getClaveServicio() {
        return claveServicio;
    }

    /**
     * Clave de servicio.
     * @param claveServicio the claveServicio to set
     */
    public void setClaveServicio(ClaveServicio claveServicio) {
        this.claveServicio = claveServicio;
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
     * Fecha de Oficio
     * @return fechaOficio
     */
    public Date getFechaOficio() {
        return fechaOficio;
    }

    /**
     * setfechaOficio.
     * @param fechaOficio to set
     */
    public void setFechaOficio(Date fechaOficio) {
        this.fechaOficio = fechaOficio;
    }

    /**
     * @return the tipoNumeracion
     */
    public String getTipoNumeracion() {
        return tipoNumeracion;
    }

    /**
     * @param tipoNumeracion the tipoNumeracion to set
     */
    public void setTipoNumeracion(String tipoNumeracion) {
        this.tipoNumeracion = tipoNumeracion;
    }

    /**
     * @return the numeroEspecificoNoGeografico
     */
    public String getNumeroEspecificoNoGeografico() {
        return numeroEspecificoNoGeografico;
    }

    /**
     * @param numeroEspecificoNoGeografico the numeroEspecificoNoGeografico to set
     */
    public void setNumeroEspecificoNoGeografico(String numeroEspecificoNoGeografico) {
        this.numeroEspecificoNoGeografico = numeroEspecificoNoGeografico;
    }

    /**
     * Fecha Inicial Cambio Ido Red.
     * @return
     */
    public Date getFechaCambioIdoRedDesde() {
        return fechaCambioIdoRedDesde;
    }

    /**
     * Fecha Inicial Cambio Ido Red.
     * @param fechaCambioIdoRedDesde
     */
    public void setFechaCambioIdoRedDesde(Date fechaCambioIdoRedDesde) {
        this.fechaCambioIdoRedDesde = fechaCambioIdoRedDesde;
    }

    /**
     * Fecha Final Cambio Ido Red.
     * @return
     */
    public Date getFechaCambioIdoRedHasta() {
        return fechaCambioIdoRedHasta;
    }

    /**
     * Fecha Final Cambio Ido Red.
     * @param fechaCambioIdoRedHasta
     */
    public void setFechaCambioIdoRedHasta(Date fechaCambioIdoRedHasta) {
        this.fechaCambioIdoRedHasta = fechaCambioIdoRedHasta;
    }

    /**
     * Método para obtener el valor del filtro de búsqueda de numeración incial en la pantalla se llama número inicial
     * @return el número inicial
     */
    public String getNumeracionInicial() {
        return numeracionInicial;
    }

    /**
     * Método para guardar el valor del filtro de búsqueda de numeración inicial en la pantalla se llama número inicio
     * @param numeracionInicial
     */
    public void setNumeracionInicial(String numeracionInicial) {
        this.numeracionInicial = numeracionInicial;
    }

    /**
     * Método para obtener el valor del filtro de búsqueda de numeración final en la pantalla se llama número final
     * @return el número final
     */
    public String getNumeracionFinal() {
        return numeracionFinal;
    }

    /**
     * Método para guardar el valor del filtro de búsqueda de numeración final en la pantalla se llama número final
     * @param numeracionFinal
     */
    public void setNumeracionFinal(String numeracionFinal) {
        this.numeracionFinal = numeracionFinal;
    }

	/**Metodo que permite obtener el valor
	 * @return  idTipoNumeracion
	 */
	public TipoNumeracionSol getIdTipoNumeracion() {
		return idTipoNumeracion;
	}

	/**Método que permite agregar el valor
	 * @param idTipoNumeracion the idTipoNumeracion to set
	 */
	public void setIdTipoNumeracion(TipoNumeracionSol idTipoNumeracion) {
		this.idTipoNumeracion = idTipoNumeracion;
	}

	/**Metodo que permite obtener el valor
	 * @return  idTipoCodigo
	 */
	public CatalogoTipoCodigo getIdTipoCodigo() {
		return idTipoCodigo;
	}

	/**Método que permite agregar el valor
	 * @param idTipoCodigo the idTipoCodigo to set
	 */
	public void setIdTipoCodigo(CatalogoTipoCodigo idTipoCodigo) {
		this.idTipoCodigo = idTipoCodigo;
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

    public Date getFechaCuarentenaDesde() {
        return fechaCuarentenaDesde;
    }

    public void setFechaCuarentenaDesde(Date fechaCuarentenaDesde) {
        this.fechaCuarentenaDesde = fechaCuarentenaDesde;
    }

    public Date getFechaCuarentenaHasta() {
        return fechaCuarentenaHasta;
    }

    public void setFechaCuarentenaHasta(Date fechaCuarentenaHasta) {
        this.fechaCuarentenaHasta = fechaCuarentenaHasta;
    }
}
