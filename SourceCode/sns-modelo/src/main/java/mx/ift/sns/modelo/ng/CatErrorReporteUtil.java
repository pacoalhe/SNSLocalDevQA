package mx.ift.sns.modelo.ng;

import java.io.Serializable;
import java.math.BigDecimal;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.NamedQuery;
import javax.persistence.Table;

@Entity
@Table(name = "RU_CAT_ERRORES")
@NamedQuery(name = "CatErrorReporteUtil.findAll", query = "SELECT eru FROM CatErrorReporteUtil eru")
public class CatErrorReporteUtil implements Serializable{

	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;

	/** Identificador. */
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "SEQ_ID_ERROR")
    @Column(name = "ID_ERROR", unique = true, nullable = false)
    private BigDecimal id;

    /** Tipo. */
    @Column
    private String descripcion;

	public BigDecimal getId() {
		return id;
	}

	public void setId(BigDecimal id) {
		this.id = id;
	}

	public String getDescripcion() {
		return descripcion;
	}

	public void setDescripcion(String descripcion) {
		this.descripcion = descripcion;
	}

    
}
