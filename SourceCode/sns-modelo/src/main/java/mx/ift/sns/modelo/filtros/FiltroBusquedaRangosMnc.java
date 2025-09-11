package mx.ift.sns.modelo.filtros;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;

import mx.ift.sns.modelo.central.Estatus;
import mx.ift.sns.modelo.pst.Proveedor;
import mx.ift.sns.modelo.series.EstadoRango;

/**
 *  Filtros de búsqueda para Rangos ded MNC
 * @author MAVO
 *
 */
public class FiltroBusquedaRangosMnc implements Serializable, Cloneable {

	/**
	 * Identificador único de clase 
	 */
	private static final long serialVersionUID = 1655926293535528546L;

	  /** Ordenación de campos ascendente. */
    public static final String ORDEN_ASC = "ASC";

    /** Ordenación de campos descendente. */
    public static final String ORDEN_DESC = "DESC";

    /** Identificador de Mnc. */
    private BigDecimal mnc;

    /** Identificador de numeración. */
    private BigDecimal mcc;

    /** Proveedor arrendatario de los rangos pertenecientes a la serie. */
    private Proveedor asignatario;

    /** Indica si se ha de utilizar paginación en la búsqueda. */
    private boolean usarPaginacion = false;

    /** Usando paginación, indica en el número de bloque. */
    private int numeroPagina = 0;

    /** Usando paginación, indica el número de resultados por bloque. */
    private int resultadosPagina = 10;

    /** Identificador de la solicitud que asignó / modificó la numeracionón. */
    private BigDecimal idSolicitud;

    /** Inicio del Rango. */
    private String msinInicio;

    /** Final del Rango. */
    private String msinFinal;

    /** Estatus Rango. */
    private EstadoRango estatusRango;


    /** Indica los campos para ordenar y el tipo de ordenación. */
    private HashMap<String, String> ordenCampos = new HashMap<String, String>(1);

    /**Indica si el rango a buscar es de otro PST*/
    private boolean otroAsignatario;
    
    /**Indica si el rango a buscar está libre*/
    private boolean rangosLibres;
    
    /**Indica si el rango a buscar está disponible*/
    private boolean rangosDisponibles;

	
	/**
	 * 
	 */
	public FiltroBusquedaRangosMnc() {
		// TODO Auto-generated constructor stub
	}

	/** Limpia los filtros. */
    public void clear() {
        mnc = null;
        mcc = null;
        asignatario = null;
        usarPaginacion = false;
        numeroPagina = 0;
        resultadosPagina = 0;
        msinFinal = null;
        msinInicio = null;
        estatusRango = null;
        ordenCampos.clear();
    }
    
    @Override
    public String toString() {
        StringBuffer trace = new StringBuffer();
        trace.append("usarPaginacion").append(": ").append(usarPaginacion).append(", ");
        if (usarPaginacion) {
            trace.append("numeroPagina").append(": ").append(numeroPagina).append(", ");
            trace.append("resultadosPagina").append(": ").append(resultadosPagina).append(", ");
        }
        if (mnc != null) {
            trace.append("idAbn").append(": ").append(mnc).append(", ");
        }
        if (mcc != null) {
            trace.append("idSna").append(": ").append(mcc).append(", ");
        }
        
        if (asignatario != null) {
            trace.append("asignatario").append(": ").append(asignatario).append(", ");
        }
        
        if (estatusRango != null) {
            trace.append("estatusRango").append(": ").append(estatusRango.getCodigo()).append(", ");
        }
       
        if (msinInicio != null) {
            trace.append("numInicio").append(": ").append(msinInicio).append(", ");
        }
        if (msinFinal != null) {
            trace.append("numFinal").append(": ").append(msinFinal);
        }

        return trace.toString();
    }
    
    /**
     * Genera una lista con los filtros que se han definido sobre Rangos de MNC
     * @return ArrayList<FiltroBusqueda>
     */
    public ArrayList<FiltroBusqueda> getListaFiltros() {

        ArrayList<FiltroBusqueda> filtros = new ArrayList<FiltroBusqueda>();

        // Primer Filtro: Estado de la Serie Activa
        Estatus estadoSerie = new Estatus();
        estadoSerie.setCdg(Estatus.ACTIVO);

        // Filtros de la tabla de Series (CAT_SERIE y CAT_SERIE_NG) -> sSerie
        FiltroBusqueda filtroSerie = new FiltroBusqueda();
        filtroSerie.setCampo("estatus", "sSerie");
        filtroSerie.setValor(estadoSerie, Estatus.class);
        filtros.add(filtroSerie);

        if (mnc != null) {
            FiltroBusqueda filtro = new FiltroBusqueda();
            filtro.setCampo("id.mnc", "sRango");
            filtro.setValor(mnc, BigDecimal.class);
            filtros.add(filtro);
        }
        if (mcc != null) {
            FiltroBusqueda filtro = new FiltroBusqueda();
            filtro.setCampo("id.mcc", "sRango");
            filtro.setValor(mcc, BigDecimal.class);
            filtros.add(filtro);
        }

        if (asignatario != null) {
            FiltroBusqueda filtro = new FiltroBusqueda();
            filtro.setCampo("asignatario", "sRango");
            filtro.setValor(asignatario, Proveedor.class);
            filtros.add(filtro);
        }


        if (idSolicitud != null) {
            FiltroBusqueda filtro = new FiltroBusqueda();
            filtro.setCampo("solicitud.id", "sRango");
            filtro.setValor(idSolicitud, BigDecimal.class);
            filtros.add(filtro);
        }
        if (msinInicio != null) {
            FiltroBusqueda filtro = new FiltroBusqueda();
            filtro.setCampo("numInicio", "sRango");
            filtro.setValor(msinInicio, String.class);
            filtros.add(filtro);
        }
        if (msinFinal != null) {
            FiltroBusqueda filtro = new FiltroBusqueda();
            filtro.setCampo("numFinal", "sRango");
            filtro.setValor(msinFinal, String.class);
            filtros.add(filtro);
        }
        if (estatusRango != null) {
            FiltroBusqueda filtro = new FiltroBusqueda();
            filtro.setCampo("estatus", "sRango");
            filtro.setValor(estatusRango, EstadoRango.class);
            filtros.add(filtro);
        }

        return filtros;
    }

	/**Metodo que permite obtener el valor
	 * @return  mnc
	 */
	public BigDecimal getMnc() {
		return mnc;
	}

	/**Método que permite agregar el valor
	 * @param mnc the mnc to set
	 */
	public void setMnc(BigDecimal mnc) {
		this.mnc = mnc;
	}

	/**Metodo que permite obtener el valor
	 * @return  mcc
	 */
	public BigDecimal getMcc() {
		return mcc;
	}

	/**Método que permite agregar el valor
	 * @param mcc the mcc to set
	 */
	public void setMcc(BigDecimal mcc) {
		this.mcc = mcc;
	}

	/**Metodo que permite obtener el valor
	 * @return  asignatario
	 */
	public Proveedor getAsignatario() {
		return asignatario;
	}

	/**Método que permite agregar el valor
	 * @param asignatario the asignatario to set
	 */
	public void setAsignatario(Proveedor asignatario) {
		this.asignatario = asignatario;
	}

	/**Metodo que permite obtener el valor
	 * @return  usarPaginacion
	 */
	public boolean isUsarPaginacion() {
		return usarPaginacion;
	}

	/**Método que permite agregar el valor
	 * @param usarPaginacion the usarPaginacion to set
	 */
	public void setUsarPaginacion(boolean usarPaginacion) {
		this.usarPaginacion = usarPaginacion;
	}

	/**Metodo que permite obtener el valor
	 * @return  numeroPagina
	 */
	public int getNumeroPagina() {
		return numeroPagina;
	}

	/**Método que permite agregar el valor
	 * @param numeroPagina the numeroPagina to set
	 */
	public void setNumeroPagina(int numeroPagina) {
		this.numeroPagina = numeroPagina;
	}

	/**Metodo que permite obtener el valor
	 * @return  resultadosPagina
	 */
	public int getResultadosPagina() {
		return resultadosPagina;
	}

	/**Método que permite agregar el valor
	 * @param resultadosPagina the resultadosPagina to set
	 */
	public void setResultadosPagina(int resultadosPagina) {
		this.resultadosPagina = resultadosPagina;
	}

	/**Metodo que permite obtener el valor
	 * @return  idSolicitud
	 */
	public BigDecimal getIdSolicitud() {
		return idSolicitud;
	}

	/**Método que permite agregar el valor
	 * @param idSolicitud the idSolicitud to set
	 */
	public void setIdSolicitud(BigDecimal idSolicitud) {
		this.idSolicitud = idSolicitud;
	}

	/**Metodo que permite obtener el valor
	 * @return  msinInicio
	 */
	public String getMsinInicio() {
		return msinInicio;
	}

	/**Método que permite agregar el valor
	 * @param msinInicio the msinInicio to set
	 */
	public void setMsinInicio(String msinInicio) {
		this.msinInicio = msinInicio;
	}

	/**Metodo que permite obtener el valor
	 * @return  msinFinal
	 */
	public String getMsinFinal() {
		return msinFinal;
	}

	/**Método que permite agregar el valor
	 * @param msinFinal the msinFinal to set
	 */
	public void setMsinFinal(String msinFinal) {
		this.msinFinal = msinFinal;
	}

	/**Metodo que permite obtener el valor
	 * @return  estatusRango
	 */
	public EstadoRango getEstatusRango() {
		return estatusRango;
	}

	/**Método que permite agregar el valor
	 * @param estatusRango the estatusRango to set
	 */
	public void setEstatusRango(EstadoRango estatusRango) {
		this.estatusRango = estatusRango;
	}

	/**Metodo que permite obtener el valor
	 * @return  ordenCampos
	 */
	public HashMap<String, String> getOrdenCampos() {
		return ordenCampos;
	}

	/**Método que permite agregar el valor
	 * @param ordenCampos the ordenCampos to set
	 */
	public void setOrdenCampos(HashMap<String, String> ordenCampos) {
		this.ordenCampos = ordenCampos;
	}

	/**Metodo que permite obtener el valor
	 * @return  otroAsignatario
	 */
	public boolean isOtroAsignatario() {
		return otroAsignatario;
	}

	/**Método que permite agregar el valor
	 * @param otroAsignatario the otroAsignatario to set
	 */
	public void setOtroAsignatario(boolean otroAsignatario) {
		this.otroAsignatario = otroAsignatario;
	}

	/**Metodo que permite obtener el valor
	 * @return  rangosLibres
	 */
	public boolean isRangosLibres() {
		return rangosLibres;
	}

	/**Método que permite agregar el valor
	 * @param rangosLibres the rangosLibres to set
	 */
	public void setRangosLibres(boolean rangosLibres) {
		this.rangosLibres = rangosLibres;
	}

	/**Metodo que permite obtener el valor
	 * @return  rangosDisponibles
	 */
	public boolean isRangosDisponibles() {
		return rangosDisponibles;
	}

	/**Método que permite agregar el valor
	 * @param rangosDisponibles the rangosDisponibles to set
	 */
	public void setRangosDisponibles(boolean rangosDisponibles) {
		this.rangosDisponibles = rangosDisponibles;
	}
    
	 /**
     * Indica cómo se ha de ordenar el resultado de la búsqueda.
     * @param pCampo Campo a ordenar
     * @param pTipoOrden Ascendente o Descendente
     * @see FiltroBusquedaRangos.ORDEN_ASC
     * @see FiltroBusquedaRangos.ORDEN_DESC
     */
    public void setOrdernarPor(String pCampo, String pTipoOrden) {
        ordenCampos.put(pCampo, pTipoOrden);
    }
}
