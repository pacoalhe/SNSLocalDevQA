package mx.ift.sns.web.backend.nng.asignacion;

import java.io.Serializable;

import mx.ift.sns.modelo.nng.ClaveServicio;

/**
 * Detalle del porcentaje de uso de una clave de servicio.
 * @author X36155QU
 */
public class DetalleClaveServicioAnalisisNng implements Serializable {

    /**
     * Serial UID.
     */
    private static final long serialVersionUID = 1L;

    /** Clave de servicio. */
    private ClaveServicio claveServicio;

    /** Total numeracion asignada. */
    private Integer totalNumeracionAsignada;

    /** Total numeracion disponible. */
    private Integer totalNumeracionDisponible;

    /** Total series con asigacion. */
    private Integer totalSeriesOcupadas;
    
    /** Total Series con asignación de numeración disponible PST (Solicitante). */
    private Integer totalSeriesPst;
    
    /** Total Series con asignaciones de numeración disponibles de otros PST´s. */
    private Integer totalSeriesOtroPst;

    /** Total series disponibles. */
    private Integer totalSeriesDisponibles;

    /** Porcentaje utilización numeracion. */
    private String porcentajeUsoNumeracion;

    /** Porcentaje en serie. */
    private String porcentajeUsoSerie;
    
    /**
     * Total de numeraciones de la clave seleccionada
     */
    private Integer totalNumeracionesClave;
    
    /**
     *  Porcentaje de series ocupadas de la clave seleccionada
     */
    private String porcentajeSeriesOcupadas;
    /**
     * Porcentaje de series disponibles de la clave seleccionada
     */
    private String porcentajeSeriesDisponibles;
    /**
     * Total de millares ocupados de la clave seleccionada 
     */
    private Integer totalMillaresAsignacion;
    /**
     * Total de millares disponibles de la clave seleccionada
     */
    private Integer totalMillaresDisponibles;
    /**
     * Porcentaje de millares ocupados de la clave seleccionada
     */
    private String porcentajeMillaresOcupados;
    /**
     * Porcentaje de millares ocupados de la clave seleccionada
     */
    private String porcentajeMillaresDisponibles; 
    
    /**
     * Porcentaje mínimo requerido de registros de la solicitud
     */
    private String porcentajeMinimo;
    

    /**
     * Clave de servicio.
     * @return claveServicio
     */
    public ClaveServicio getClaveServicio() {
        return claveServicio;
    }

    /**
     * Clave de servicio.
     * @param claveServicio claveServicio to set
     */
    public void setClaveServicio(ClaveServicio claveServicio) {
        this.claveServicio = claveServicio;
    }

    /**
     * Total numeracion asignada.
     * @return totalNumeracionAsignada
     */
    public Integer getTotalNumeracionAsignada() {
        return totalNumeracionAsignada;
    }

    /**
     * Total numeracion asignada.
     * @param totalNumeracionAsignada totalNumeracionAsignada to set
     */
    public void setTotalNumeracionAsignada(Integer totalNumeracionAsignada) {
        this.totalNumeracionAsignada = totalNumeracionAsignada;
    }

    /**
     * Total numeracion disponible.
     * @return totalNumeracionDisponible
     */
    public Integer getTotalNumeracionDisponible() {
        return totalNumeracionDisponible;
    }

    /**
     * Total numeracion disponible.
     * @param totalNumeracionDisponible totalNumeracionDisponible to set
     */
    public void setTotalNumeracionDisponible(Integer totalNumeracionDisponible) {
        this.totalNumeracionDisponible = totalNumeracionDisponible;
    }

    /**
     * Total series con asigacion.
     * @return totalSeriesOcupadas
     */
    public Integer getTotalSeriesOcupadas() {
        return totalSeriesOcupadas;
    }

    /**
     * Total series con asigacion.
     * @param totalSeriesOcupadas totalSeriesOcupadas to set
     */
    public void setTotalSeriesOcupadas(Integer totalSeriesOcupadas) {
        this.totalSeriesOcupadas = totalSeriesOcupadas;
    }

    /**
     * Total series disponibles.
     * @return totalSeriesDisponibles
     */
    public Integer getTotalSeriesDisponibles() {
        return totalSeriesDisponibles;
    }

    /**
     * Total series disponibles.
     * @param totalSeriesDisponibles totalSeriesDisponibles to set
     */
    public void setTotalSeriesDisponibles(Integer totalSeriesDisponibles) {
        this.totalSeriesDisponibles = totalSeriesDisponibles;
    }

    /**
     * Porcentaje utilización numeracion.
     * @return porcentajeUsoNumeracion
     */
    public String getPorcentajeUsoNumeracion() {
        return porcentajeUsoNumeracion;
    }

    /**
     * Porcentaje utilización numeracion.
     * @param porcentajeUsoNumeracion porcentajeUsoNumeracion to set
     */
    public void setPorcentajeUsoNumeracion(String porcentajeUsoNumeracion) {
        this.porcentajeUsoNumeracion = porcentajeUsoNumeracion;
    }

    /**
     * Porcentaje en serie.
     * @return porcentajeUsoSerie
     */
    public String getPorcentajeUsoSerie() {
        return porcentajeUsoSerie;
    }

    /**
     * Porcentaje en serie.
     * @param porcentajeUsoSerie porcentajeUsoSerie to set
     */
    public void setPorcentajeUsoSerie(String porcentajeUsoSerie) {
        this.porcentajeUsoSerie = porcentajeUsoSerie;
    }

	/**Metodo que permite obtener el valor
	 * @return  totalSeriesPst
	 */
	public Integer getTotalSeriesPst() {
		return totalSeriesPst;
	}

	/**Método que permite agregar el valor
	 * @param totalSeriesPst the totalSeriesPst to set
	 */
	public void setTotalSeriesPst(Integer totalSeriesPst) {
		this.totalSeriesPst = totalSeriesPst;
	}

	/**Metodo que permite obtener el valor
	 * @return  totalSeriesOtroPst
	 */
	public Integer getTotalSeriesOtroPst() {
		return totalSeriesOtroPst;
	}

	/**Método que permite agregar el valor
	 * @param totalSeriesOtroPst the totalSeriesOtroPst to set
	 */
	public void setTotalSeriesOtroPst(Integer totalSeriesOtroPst) {
		this.totalSeriesOtroPst = totalSeriesOtroPst;
	}

	/**Metodo que permite obtener el valor
	 * @return  totalNumeracionesClave
	 */
	public Integer getTotalNumeracionesClave() {
		return totalNumeracionesClave;
	}

	/**Método que permite agregar el valor
	 * @param totalNumeracionesClave the totalNumeracionesClave to set
	 */
	public void setTotalNumeracionesClave(Integer totalNumeracionesClave) {
		this.totalNumeracionesClave = totalNumeracionesClave;
	}

	/**Metodo que permite obtener el valor
	 * @return  porcentajeSeriesOcupadas
	 */
	public String getPorcentajeSeriesOcupadas() {
		return porcentajeSeriesOcupadas;
	}

	/**Método que permite agregar el valor
	 * @param porcentajeSeriesOcupadas the porcentajeSeriesOcupadas to set
	 */
	public void setPorcentajeSeriesOcupadas(String porcentajeSeriesOcupadas) {
		this.porcentajeSeriesOcupadas = porcentajeSeriesOcupadas;
	}

	/**Metodo que permite obtener el valor
	 * @return  porcentajeSeriesDisponibles
	 */
	public String getPorcentajeSeriesDisponibles() {
		return porcentajeSeriesDisponibles;
	}

	/**Método que permite agregar el valor
	 * @param porcentajeSeriesDisponibles the porcentajeSeriesDisponibles to set
	 */
	public void setPorcentajeSeriesDisponibles(String porcentajeSeriesDisponibles) {
		this.porcentajeSeriesDisponibles = porcentajeSeriesDisponibles;
	}

	/**Metodo que permite obtener el valor
	 * @return  totalMillaresAsignacion
	 */
	public Integer getTotalMillaresAsignacion() {
		return totalMillaresAsignacion;
	}

	/**Método que permite agregar el valor
	 * @param totalMillaresAsignacion the totalMillaresAsignacion to set
	 */
	public void setTotalMillaresAsignacion(Integer totalMillaresAsignacion) {
		this.totalMillaresAsignacion = totalMillaresAsignacion;
	}

	/**Metodo que permite obtener el valor
	 * @return  totalMillaresDisponibles
	 */
	public Integer getTotalMillaresDisponibles() {
		return totalMillaresDisponibles;
	}

	/**Método que permite agregar el valor
	 * @param totalMillaresDisponibles the totalMillaresDisponibles to set
	 */
	public void setTotalMillaresDisponibles(Integer totalMillaresDisponibles) {
		this.totalMillaresDisponibles = totalMillaresDisponibles;
	}

	/**Metodo que permite obtener el valor
	 * @return  porcentajeMillaresOcupados
	 */
	public String getPorcentajeMillaresOcupados() {
		return porcentajeMillaresOcupados;
	}

	/**Método que permite agregar el valor
	 * @param porcentajeMillaresOcupados the porcentajeMillaresOcupados to set
	 */
	public void setPorcentajeMillaresOcupados(String porcentajeMillaresOcupados) {
		this.porcentajeMillaresOcupados = porcentajeMillaresOcupados;
	}

	/**Metodo que permite obtener el valor
	 * @return  porcentajeMillaresDisponibles
	 */
	public String getPorcentajeMillaresDisponibles() {
		return porcentajeMillaresDisponibles;
	}

	/**Método que permite agregar el valor
	 * @param porcentajeMillaresDisponibles the porcentajeMillaresDisponibles to set
	 */
	public void setPorcentajeMillaresDisponibles(String porcentajeMillaresDisponibles) {
		this.porcentajeMillaresDisponibles = porcentajeMillaresDisponibles;
	}

	/**Metodo que permite obtener el valor
	 * @return  porcentajeMinimo
	 */
	public String getPorcentajeMinimo() {
		return porcentajeMinimo;
	}

	/**Método que permite agregar el valor
	 * @param porcentajeMinimo the porcentajeMinimo to set
	 */
	public void setPorcentajeMinimo(String porcentajeMinimo) {
		this.porcentajeMinimo = porcentajeMinimo;
	}

}
