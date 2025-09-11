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

import mx.ift.sns.modelo.pst.Proveedor;
import mx.ift.sns.modelo.solicitud.EstadoSolicitud;

public class FiltroReportesUtilizacion implements Serializable {
	
	
	/** Numeración serializable */
	private static final long serialVersionUID = 3277064548047680480L;
	/** Logger de la clase. */
	private static final Logger LOGGER = LoggerFactory.getLogger(FiltroReportesUtilizacion.class);
	/** Formateador de fechas. */
    private SimpleDateFormat formateador = new SimpleDateFormat("dd/MM/yyyy");
    /** Indica si se ha de utilizar paginación en la búsqueda. */
    private boolean usarPaginacion = false;
    /** Usando paginación, indica en el número de bloque. */
    private int numeroPagina = 0;
    /** Usando paginación, indica el número de resultados por bloque. */
    private int resultadosPagina = 10;
    private static final String NG_REPORTES_UTIL_SOLICITUD = "sl";
    private static final String NG_SOLICITUD_REPORTES_UTIL = "rs";
    private static final String NNG_REPORTES_UTIL_SOLICITUD = "sl";

	/** Consecutivo, entero de 9 dígitos (String) en la tabla. */
    private String consecutivo;
    /** Proveedor de servicios PST. */
    private Proveedor proveedor;
    /** Número de oficio del PST Solicitante. */
    private String oficioPstSolicitante;
    /** Rango inicio fecha Asignación. */
    private Date fechaAsignacionDesde;
    /** Rango final fecha Asignación. */
    private Date fechaAsignacionHasta;
    /** Rango Inicial Fecha del reporte de Utilizacion. */
    private Date fechaSolicitudDesde;
    /** Rango Inicial Fecha del reporte de Utilizacion. */
    private Date fechaSolicitudHasta;
    /** Estado de solicitud. */
    private EstadoSolicitud estado;
    /** Folio de la ventanilla electronica, viene siendo el id_tramite_control en la BD */
    private BigDecimal folioVE;
    /** Bimestre por el que se hace la busqueda */
    private BigDecimal bimestre;
    /** Bimestre por el que se hace la busqueda */
    private BigDecimal anio;
    /** Mes por el que se hace la busqueda */
    private Integer mes;
    /** Bimestre por el que se hace la busqueda */
    private BigDecimal estatusEntrega;

	/**
     * Genera una lista con los filtros que se han definido.
     * @return Lista de pares (clave, valor)
     * @throws Exception exception
     */
    public ArrayList<FiltroBusqueda> getListaFiltrosSolicitudReportesUtilizacionNn() {

        ArrayList<FiltroBusqueda> filtros = new ArrayList<FiltroBusqueda>();

        if (consecutivo != null) {
            FiltroBusqueda filtro = new FiltroBusqueda();
            filtro.setCampo("id", NG_REPORTES_UTIL_SOLICITUD);
            filtro.setValor(Long.parseLong(consecutivo), Long.class);
            filtros.add(filtro);
        }

        if (proveedor != null) {
            FiltroBusqueda filtro = new FiltroBusqueda();
            filtro.setCampo("proveedorSolicitante", NG_REPORTES_UTIL_SOLICITUD);
            filtro.setValor(proveedor, Proveedor.class);
            filtros.add(filtro);
        }

        if (oficioPstSolicitante != null) {
            FiltroBusqueda filtro = new FiltroBusqueda();
            filtro.setCampo("numOficioSolicitante", NG_REPORTES_UTIL_SOLICITUD);
            filtro.setValor(oficioPstSolicitante, String.class);
            filtros.add(filtro);
        }

        if (fechaAsignacionDesde != null) {
            try {
                FiltroBusqueda filtro = new FiltroBusqueda();
                filtro.setCampo("fechaSolicitud", NG_REPORTES_UTIL_SOLICITUD);
                filtro.setValor(formateador.parse(formateador.format(fechaAsignacionDesde)), Date.class);
                filtro.setFechaDesde(true);
                filtros.add(filtro);
            } catch (ParseException e) {
                LOGGER.error("Fecha incorrecta: " + fechaAsignacionDesde.toString());
            }
        }

        if (fechaAsignacionHasta != null) {
            FiltroBusqueda filtro = new FiltroBusqueda();
            filtro.setCampo("fechaSolicitud", NG_REPORTES_UTIL_SOLICITUD);
            filtro.setFechaHasta(true);

            Calendar calendarInstance = Calendar.getInstance();
            calendarInstance.setTime(fechaAsignacionHasta);
            calendarInstance.add(Calendar.DAY_OF_MONTH, 1);

            filtro.setValor(calendarInstance.getTime(), Date.class);
            filtros.add(filtro);
        }

        if (estado != null) {
            FiltroBusqueda filtro = new FiltroBusqueda();
            filtro.setCampo("estadoSolicitud", NG_REPORTES_UTIL_SOLICITUD);
            filtro.setValor(estado, EstadoSolicitud.class);
            filtros.add(filtro);
        }

        if (folioVE != null) {
            FiltroBusqueda filtro = new FiltroBusqueda();
            filtro.setCampo("folioVentanilla", NG_REPORTES_UTIL_SOLICITUD);
            filtro.setValor(folioVE, BigDecimal.class);
            filtros.add(filtro);
        }
        
        if (bimestre != null) {
            FiltroBusqueda filtro = new FiltroBusqueda();
            filtro.setCampo("periodoReporte", NG_SOLICITUD_REPORTES_UTIL);
            filtro.setValor(bimestre, BigDecimal.class);
            filtros.add(filtro);
        }
        
        if (anio != null) {
            FiltroBusqueda filtro = new FiltroBusqueda();
            filtro.setCampo("anioReporte", NG_SOLICITUD_REPORTES_UTIL);
            filtro.setValor(anio, BigDecimal.class);
            filtros.add(filtro);
        }
        
        if (mes != null) {
            FiltroBusqueda filtro = new FiltroBusqueda();
            filtro.setCampo("mes", NG_SOLICITUD_REPORTES_UTIL);
            filtro.setValor(mes, Integer.class);
            filtros.add(filtro);
        }
        
        if (estatusEntrega != null) {
            FiltroBusqueda filtro = new FiltroBusqueda();
            filtro.setCampo("estatusEntrega", NG_REPORTES_UTIL_SOLICITUD);
            filtro.setValor(estatusEntrega, BigDecimal.class);
            filtros.add(filtro);
        }
        
        if (fechaSolicitudDesde != null) {
            try {
                FiltroBusqueda filtro = new FiltroBusqueda();
                filtro.setCampo("fechaSolicitud", NNG_REPORTES_UTIL_SOLICITUD);
                filtro.setValor(formateador.parse(formateador.format(fechaSolicitudDesde)), Date.class);
                filtro.setFechaDesde(true);
                filtros.add(filtro);
            } catch (ParseException e) {
                LOGGER.error("Fecha incorrecta: " + fechaSolicitudDesde.toString());
            }
        }

        if (fechaSolicitudHasta != null) {
            FiltroBusqueda filtro = new FiltroBusqueda();
            filtro.setCampo("fechaSolicitud", NNG_REPORTES_UTIL_SOLICITUD);
            filtro.setFechaHasta(true);

            Calendar calendarInstance = Calendar.getInstance();
            calendarInstance.setTime(fechaSolicitudHasta);
            calendarInstance.add(Calendar.DAY_OF_MONTH, 1);

            filtro.setValor(calendarInstance.getTime(), Date.class);
            filtros.add(filtro);
        }

        return filtros;
    }
    
    /**
     * Genera una lista con los filtros que se han definido.
     * @return Lista de pares (clave, valor)
     * @throws Exception exception
     */
    public ArrayList<FiltroBusqueda> getListaFiltrosSolicitudReportesUtilizacionNng() {

        ArrayList<FiltroBusqueda> filtros = new ArrayList<FiltroBusqueda>();

        if (consecutivo != null) {
            FiltroBusqueda filtro = new FiltroBusqueda();
            filtro.setCampo("id", NNG_REPORTES_UTIL_SOLICITUD);
            filtro.setValor(Long.parseLong(consecutivo), Long.class);
            filtros.add(filtro);
        }

        if (proveedor != null) {
            FiltroBusqueda filtro = new FiltroBusqueda();
            filtro.setCampo("proveedorSolicitante", NNG_REPORTES_UTIL_SOLICITUD);
            filtro.setValor(proveedor, Proveedor.class);
            filtros.add(filtro);
        }

        if (oficioPstSolicitante != null) {
            FiltroBusqueda filtro = new FiltroBusqueda();
            filtro.setCampo("numOficioSolicitante", NNG_REPORTES_UTIL_SOLICITUD);
            filtro.setValor(oficioPstSolicitante, String.class);
            filtros.add(filtro);
        }

        if (fechaAsignacionDesde != null) {
            try {
                FiltroBusqueda filtro = new FiltroBusqueda();
                filtro.setCampo("fechaSolicitud", NNG_REPORTES_UTIL_SOLICITUD);
                filtro.setValor(formateador.parse(formateador.format(fechaAsignacionDesde)), Date.class);
                filtro.setFechaDesde(true);
                filtros.add(filtro);
            } catch (ParseException e) {
                LOGGER.error("Fecha incorrecta: " + fechaAsignacionDesde.toString());
            }
        }

        if (fechaAsignacionHasta != null) {
            FiltroBusqueda filtro = new FiltroBusqueda();
            filtro.setCampo("fechaSolicitud", NNG_REPORTES_UTIL_SOLICITUD);
            filtro.setFechaHasta(true);

            Calendar calendarInstance = Calendar.getInstance();
            calendarInstance.setTime(fechaAsignacionHasta);
            calendarInstance.add(Calendar.DAY_OF_MONTH, 1);

            filtro.setValor(calendarInstance.getTime(), Date.class);
            filtros.add(filtro);
        }

        if (estado != null) {
            FiltroBusqueda filtro = new FiltroBusqueda();
            filtro.setCampo("estadoSolicitud", NNG_REPORTES_UTIL_SOLICITUD);
            filtro.setValor(estado, EstadoSolicitud.class);
            filtros.add(filtro);
        }

        if (folioVE != null) {
            FiltroBusqueda filtro = new FiltroBusqueda();
            filtro.setCampo("folioVentanilla", NNG_REPORTES_UTIL_SOLICITUD);
            filtro.setValor(folioVE, BigDecimal.class);
            filtros.add(filtro);
        }
        
        if (bimestre != null) {
            FiltroBusqueda filtro = new FiltroBusqueda();
            filtro.setCampo("periodoReporte", NNG_REPORTES_UTIL_SOLICITUD);
            filtro.setValor(bimestre, BigDecimal.class);
            filtros.add(filtro);
        }
        
        if (anio != null) {
            FiltroBusqueda filtro = new FiltroBusqueda();
            filtro.setCampo("anioReporte", NNG_REPORTES_UTIL_SOLICITUD);
            filtro.setValor(anio, BigDecimal.class);
            filtros.add(filtro);
        }
        
        if (estatusEntrega != null) {
            FiltroBusqueda filtro = new FiltroBusqueda();
            filtro.setCampo("estatusEntrega", NNG_REPORTES_UTIL_SOLICITUD);
            filtro.setValor(estatusEntrega, BigDecimal.class);
            filtros.add(filtro);
        }
        
        if (fechaSolicitudDesde != null) {
            try {
                FiltroBusqueda filtro = new FiltroBusqueda();
                filtro.setCampo("fechaSolicitud", NNG_REPORTES_UTIL_SOLICITUD);
                filtro.setValor(formateador.parse(formateador.format(fechaSolicitudDesde)), Date.class);
                filtro.setFechaDesde(true);
                filtros.add(filtro);
            } catch (ParseException e) {
                LOGGER.error("Fecha incorrecta: " + fechaSolicitudDesde.toString());
            }
        }

        if (fechaSolicitudHasta != null) {
            FiltroBusqueda filtro = new FiltroBusqueda();
            filtro.setCampo("fechaSolicitud", NNG_REPORTES_UTIL_SOLICITUD);
            filtro.setFechaHasta(true);

            Calendar calendarInstance = Calendar.getInstance();
            calendarInstance.setTime(fechaSolicitudHasta);
            calendarInstance.add(Calendar.DAY_OF_MONTH, 1);

            filtro.setValor(calendarInstance.getTime(), Date.class);
            filtros.add(filtro);
        }
        
        return filtros;
    }
    
    /** Limpia los filtros. */
    public void clear() {
        consecutivo = null;
        proveedor = null;
        usarPaginacion = false;
        numeroPagina = 0;
        resultadosPagina = 0;
        estado = null;
        fechaAsignacionHasta = null;
        fechaAsignacionDesde = null;
        oficioPstSolicitante = null;
        folioVE = null;
        bimestre = null;
        anio = null;
        estatusEntrega = null;
        fechaSolicitudDesde = null;
        fechaSolicitudHasta = null;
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
	 * @return the bimestre
	 */
	public BigDecimal getBimestre() {
		return bimestre;
	}

	/**
	 * @param bimestre the bimestre to set
	 */
	public void setBimestre(BigDecimal bimestre) {
		this.bimestre = bimestre;
	}

	/**
	 * @return the anio
	 */
	public BigDecimal getAnio() {
		return anio;
	}

	/**
	 * @param anio the anio to set
	 */
	public void setAnio(BigDecimal anio) {
		this.anio = anio;
	}

	/**
	 * @return the mes
	 */
	public Integer getMes() {
		return mes;
	}

	/**
	 * @param mes the mes to set
	 */
	public void setMes(Integer mes) {
		this.mes = mes;
	}

	public BigDecimal getEstatusEntrega() {
		return estatusEntrega;
	}

	public void setEstatusEntrega(BigDecimal estatusEntrega) {
		this.estatusEntrega = estatusEntrega;
	}

	public Date getFechaSolicitudDesde() {
		return fechaSolicitudDesde;
	}

	public void setFechaSolicitudDesde(Date fechaSolicitudDesde) {
		this.fechaSolicitudDesde = fechaSolicitudDesde;
	}

	public Date getFechaSolicitudHasta() {
		return fechaSolicitudHasta;
	}

	public void setFechaSolicitudHasta(Date fechaSolicitudHasta) {
		this.fechaSolicitudHasta = fechaSolicitudHasta;
	}
	
}
