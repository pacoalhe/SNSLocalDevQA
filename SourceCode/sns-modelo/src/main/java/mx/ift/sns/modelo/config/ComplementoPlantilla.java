package mx.ift.sns.modelo.config;

import java.io.Serializable;
import java.math.BigDecimal;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.NamedQuery;
import javax.persistence.SequenceGenerator;
import javax.persistence.Table;

/**
 * Representa un Oficio de un trámite. Contiene la información de la documentación generada al finalizar un trámite.
 */
@Entity
@Table(name = "CAT_COMPLEMENTO_PLANTILLA")
@SequenceGenerator(name = "SEQ_ID_PLANTILLA", sequenceName = "SEQ_ID_PLANTILLA", allocationSize = 1)
@NamedQuery(name = "ComplementoPlantilla.findAll", query = "SELECT o FROM ComplementoPlantilla o")
public class ComplementoPlantilla implements Serializable {
	
    /** Serialización. */
    private static final long serialVersionUID = 1L;

    /** Identificador. */
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "SEQ_ID_PLANTILLA")
    @Column(name = "ID_COMPLEMENTO_PLANTILLA", unique = true, nullable = false)
    private BigDecimal id;
    
    /** Número de oficio. */
    @Column(name = "DESCRIPCION", length = 55)
    private String descripcion;

    /** Número de oficio. */
    @Column(name = "PLAN", length = 55)
    private String plan;
    
    @Column(name = "ID_TIPO_SOLICITUD", nullable = false)
    private BigDecimal tipoSolicitud;

    /** Número de oficio. */
    @Column(name = "NUMERAL", length = 55)
    private String numeral;
    
    /** Número de oficio. */
    @Column(name = "TIPO_OFICIO", length = 55)
    private String tipoOficio;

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

	public String getPlan() {
		return plan;
	}

	public void setPlan(String plan) {
		this.plan = plan;
	}

	public String getNumeral() {
		return numeral;
	}

	public void setNumeral(String numeral) {
		this.numeral = numeral;
	}

	public String getTipoOficio() {
		return tipoOficio;
	}

	public void setTipoOficio(String tipoOficio) {
		this.tipoOficio = tipoOficio;
	}

	public BigDecimal getTipoSolicitud() {
		return tipoSolicitud;
	}

	public void setTipoSolicitud(BigDecimal tipoSolicitud) {
		this.tipoSolicitud = tipoSolicitud;
	}    
    
}
