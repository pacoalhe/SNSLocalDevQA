package mx.ift.sns.modelo.ng;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * Clase para formar las tablas de numeraciones disponibles en analisis de asignacion.
 */
public class NumeracionDisponible implements Serializable {
	
    /**
	 * 
	 */
	private static final long serialVersionUID = -2135681057303241892L;

	/**
     * Constructor.
     */
    public NumeracionDisponible() {

    }

    private BigDecimal sna;

    /**
     * Identificador del Nir
     */
    private BigDecimal idNir;
    
    /**
     * Codigo del Nir
     */
    private int codigoNir;

    /**
     * Identificador de la zona
     */
    private BigDecimal idRegion;

    /**
     * Identificador de la serie
     */
    private BigDecimal idSerie;
    
    /**
     * Ocupacion en la serie.
     */
    private Integer ocupacion;

    /**
     * Disponibilidad en la serie.
     */
    private Integer disponible;

    /**
     * Obtiene Ocupacion en la serie.
     * @return ocupacion
     */
    public Integer getOcupacion() {
        return ocupacion;
    }

    /**
     * Carga Ocupacion en la serie.
     * @param ocupacion ocupacion to set
     */
    public void setOcupacion(Integer ocupacion) {
        this.ocupacion = ocupacion;
    }

    /**
     * Obtiene Disponibilidad en la serie.
     * @return disponible
     */
    public Integer getDisponible() {
        return disponible;
    }

    /**
     * Carga Disponibilidad en la serie.
     * @param disponible disponible to set
     */
    public void setDisponible(Integer disponible) {
        this.disponible = disponible;
    }

	@Override
	public int hashCode() {
		final int prime = 31;
		int result = 1;
		result = prime * result + ((idNir == null) ? 0 : idNir.hashCode());
		result = prime * result + ((idSerie == null) ? 0 : idSerie.hashCode());
		return result;
	}

	@Override
	public boolean equals(Object obj) {
		if (this == obj)
			return true;
		if (obj == null)
			return false;
		if (getClass() != obj.getClass())
			return false;
		NumeracionDisponible other = (NumeracionDisponible) obj;
		if (idNir == null) {
			if (other.idNir != null)
				return false;
		} else if (!idNir.equals(other.idNir))
			return false;
		if (idSerie == null) {
			if (other.idSerie != null)
				return false;
		} else if (!idSerie.equals(other.idSerie))
			return false;
		return true;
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
	 * @return the codigoNir
	 */
	public int getCodigoNir() {
		return codigoNir;
	}

	/**
	 * @param codigoNir the codigoNir to set
	 */
	public void setCodigoNir(int codigoNir) {
		this.codigoNir = codigoNir;
	}

	/**
	 * @return the idRegion
	 */
	public BigDecimal getIdRegion() {
		return idRegion;
	}

	/**
	 * @param idRegion the idRegion to set
	 */
	public void setIdRegion(BigDecimal idRegion) {
		this.idRegion = idRegion;
	}

	/**
	 * @return the idSerie
	 */
	public BigDecimal getIdSerie() {
		return idSerie;
	}

	/**
	 * @param idSerie the idSerie to set
	 */
	public void setIdSerie(BigDecimal idSerie) {
		this.idSerie = idSerie;
	}
}
