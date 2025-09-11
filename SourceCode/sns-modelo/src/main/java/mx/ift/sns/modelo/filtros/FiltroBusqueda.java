package mx.ift.sns.modelo.filtros;

import java.io.Serializable;

/** Filtro concreto para búsqueda. Contiene información específica de campo, tabla, etc. */
public class FiltroBusqueda implements Serializable {

    /** Serialziación. */
    private static final long serialVersionUID = 1L;

    /** Variable de la entidad JPA. */
    private String campo;

    /** Valor de búsqueda para el campo. */
    private Object valor;

    /** Variable de la entidad JPA. */
    private String campoSecundario;

    /** Valor de búsqueda para el campo. */
    private Object valorSecundario;

    /** Clase del tipo de valor. */
    @SuppressWarnings("rawtypes")
    private Class clase;

    /** Prefijo para el campo. */
    private String prefijo;
    
    /**Indica el nombre del campo en la bd en caso de que no se pueda utilizar JPA*/
    private String campoBase;

    /** Indica si se trata de un campo 'Fecha Desde'. */
    private boolean fechaDesde = false;

    /** Indica si se trata de un campo 'Fecha Hasta'. */
    private boolean fechaHasta = false;

    /** Variable booleana a comprobar en la query. */
    private boolean distinto = false;

    /** Variable booleana a comprobar en la query. */
    private boolean like = false;

    /** Variable booleana a comprobar en la query. */
    private boolean poblacion = false;

    /** Variable booleana a comprobar en la query. */
    private boolean filtroTipoSolicitud = false;

    /** Variable booleana a comprobar en la query. */
    private boolean estadoMun = false;

    /** Variable booleana a comprobar en la query. */
    private boolean municipio = false;

    /** Variable booleana a comprobar en la query que una solicitud tiene al menos una numeración de una zona en especifico. */
    private boolean zonaExiste = false;

    /** Variable que indica si el filtro debe convertirse en fecha */
    private boolean toDate = false;
    
    /** Variable que indica si el filtro se busca por substring, ligada al substringIncial, substringFinal **/
    private boolean searchBySubstring;
    
    private int substringInicial;
    
    private int substringFinal;


    /**
     * Indica el campo de la entidad JPA y el prefijo utilizado para la tabla.
     * @param pCampo Nombre de la variable de la entidad JPA
     * @param pPrefijo Nombre del prefijo utilizado para la tabla en las Querys
     */
    public void setCampo(String pCampo, String pPrefijo) {
        campo = pCampo;
        prefijo = pPrefijo;
    }

    /**
     * Indica el campo de la entidad JPA y el prefijo utilizado para la tabla.
     * @param pCampo Nombre de la variable de la entidad JPA
     * @param pPrefijo Nombre del prefijo utilizado para la tabla en las Querys
     */
    public void setCampoSecundario(String pCampo, String pPrefijo) {
        campoSecundario = pCampo;
        prefijo = pPrefijo;
    }

    /**
     * Asocia un valor para la búsqueda e indica su clase.
     * @param pValor Valor a buscar
     * @param pClase Clase del objeto que representa el valor a buscar
     */
    @SuppressWarnings("rawtypes")
    public void setValor(Object pValor, Class pClase) {
        valor = pValor;
        clase = pClase;
    }

    /**
     * Asocia un valor para la búsqueda e indica su clase.
     * @param pValor Valor a buscar
     * @param pClase Clase del objeto que representa el valor a buscar
     */
    @SuppressWarnings("rawtypes")
    public void setValorSecundario(Object pValor, Class pClase) {
        valorSecundario = pValor;
        clase = pClase;
    }

    /**
     * Nombre de la variable de la entidad JPA.
     * @return String
     */
    public String getCampo() {
        return campo;
    }

    /**
     * Nombre de la variable de la entidad JPA.
     * @return String
     */
    public String getCampoSecundario() {
        return campoSecundario;
    }

    /**
     * Valor a buscar.
     * @return Object
     */
    public Object getValor() {
        return valor;
    }

    /**
     * Valor a buscar.
     * @return Object
     */
    public Object getValorSecundario() {
        return valorSecundario;
    }

    /**
     * Clase del objeto que representa el valor a buscar.
     * @return Class
     */
    @SuppressWarnings("rawtypes")
    public Class getClase() {
        return clase;
    }

    /**
     * Nombre del prefijo utilizado para la tabla en las Querys.
     * @return String
     */
    public String getPrefijo() {
        return prefijo;
    }

    /**
     * Indica si se trata de un campo 'Fecha Desde'.
     * @return boolean
     */
    public boolean isFechaDesde() {
        return fechaDesde;
    }

    /**
     * Indica si se trata de un campo 'Fecha Desde'.
     * @param fechaDesde boolean
     */
    public void setFechaDesde(boolean fechaDesde) {
        this.fechaDesde = fechaDesde;
    }

    /**
     * Indica si se trata de un campo 'Fecha Hasta'.
     * @return boolean
     */
    public boolean isFechaHasta() {
        return fechaHasta;
    }

    /**
     * Indica si se trata de un campo 'Fecha Hasta'.
     * @param fechaHasta boolean
     */
    public void setFechaHasta(boolean fechaHasta) {
        this.fechaHasta = fechaHasta;
    }

    /**
     * Variable booleana a comprobar en la query.
     * @return the distinto
     */
    public boolean isDistinto() {
        return distinto;
    }

    /**
     * Variable booleana a comprobar en la query.
     * @param distinto the distinto to set
     */
    public void setDistinto(boolean distinto) {
        this.distinto = distinto;
    }

    /**
     * Variable booleana a comprobar en la query.
     * @return the poblacion
     */
    public boolean isPoblacion() {
        return poblacion;
    }

    /**
     * Variable booleana a comprobar en la query.
     * @param poblacion the poblacion to set
     */
    public void setPoblacion(boolean poblacion) {
        this.poblacion = poblacion;
    }

    /**
     * Variable booleana a comprobar en la query.
     * @return the filtroTipoSolicitud
     */
    public boolean isFiltroTipoSolicitud() {
        return filtroTipoSolicitud;
    }

    /**
     * Variable booleana a comprobar en la query.
     * @param filtroTipoSolicitud the filtroTipoSolicitud to set
     */
    public void setFiltroTipoSolicitud(boolean filtroTipoSolicitud) {
        this.filtroTipoSolicitud = filtroTipoSolicitud;
    }

    /**
     * Variable booleana a comprobar en la query.
     * @return the estadoMun
     */
    public boolean isEstadoMun() {
        return estadoMun;
    }

    /**
     * Variable booleana a comprobar en la query.
     * @param estadoMun the estadoMun to set
     */
    public void setEstadoMun(boolean estadoMun) {
        this.estadoMun = estadoMun;
    }

    /**
     * Variable booleana a comprobar en la query.
     * @return the municipio
     */
    public boolean isMunicipio() {
        return municipio;
    }

    /**
     * Variable booleana a comprobar en la query.
     * @param municipio the municipio to set
     */
    public void setMunicipio(boolean municipio) {
        this.municipio = municipio;
    }

    /**
     * Variable booleana a comprobar en la query.
     * @return the like
     */
    public boolean isLike() {
        return like;
    }

    /**
     * Variable booleana a comprobar en la query.
     * @param like the like to set
     */
    public void setLike(boolean like) {
        this.like = like;
    }

	/**
	 * @return the zonaExiste
	 */
	public boolean isZonaExiste() {
		return zonaExiste;
	}

	/**
	 * @param zonaExiste the zonaExiste to set
	 */
	public void setZonaExiste(boolean zonaExiste) {
		this.zonaExiste = zonaExiste;
	}

	/**Metodo que permite obtener el valor
	 * @return  campoBase
	 */
	public String getCampoBase() {
		return campoBase;
	}

	/**Método que permite agregar el valor
	 * @param campoBase the campoBase to set
	 */
	public void setCampoBase(String campoBase) {
		this.campoBase = campoBase;
	}

	/**
	 * @return the toDate
	 */
	public boolean isToDate() {
		return toDate;
	}

	/**
	 * @param toDate the toDate to set
	 */
	public void setToDate(boolean toDate) {
		this.toDate = toDate;
	}

	public boolean isSearchBySubstring() {
		return searchBySubstring;
	}

	public void setSearchBySubstring(boolean searchBySubstring) {
		this.searchBySubstring = searchBySubstring;
	}

	public int getSubstringInicial() {
		return substringInicial;
	}

	public void setSubstringInicial(int substringInicial) {
		this.substringInicial = substringInicial;
	}

	public int getSubstringFinal() {
		return substringFinal;
	}

	public void setSubstringFinal(int substringFinal) {
		this.substringFinal = substringFinal;
	}
	
	

}
