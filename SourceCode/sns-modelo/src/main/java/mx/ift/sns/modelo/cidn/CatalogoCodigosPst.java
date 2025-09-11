package mx.ift.sns.modelo.cidn;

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
import javax.persistence.SequenceGenerator;
import javax.persistence.Table;

import mx.ift.sns.modelo.pst.Proveedor;

@Entity
@Table(name = "CAT_CODIGOS_PST")
@SequenceGenerator(name = "SEQ_ID_CODIGO_PST", sequenceName = "SEQ_ID_CODIGO_PST", allocationSize = 1)
public class CatalogoCodigosPst implements Serializable {

	/** Serial UID. */
	private static final long serialVersionUID = 1L;

	/* Tipos concesion */
	public static final String TIPO_CONCESION_COMERCIALIZADORA = "COMERCIALIZADORA";
	public static final String TIPO_CONCESION_RPT = "RED PÚBLICA DE TELECOMUNICACIONES";

	/** Id. */
	@Id
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "SEQ_ID_CODIGO_PST")
	@Column(name = "ID_CODIGO_PST", unique = true, nullable = false)
	private BigDecimal id;

	@Column(name = "CODIGO")
	private BigDecimal codigo;

	@ManyToOne
	@JoinColumn(name = "ID_TIPO_CODIGO", nullable = true)
	private CatalogoTipoCodigo tipoCodigo;

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "ID_PST", nullable = false)
	private Proveedor pst;

	/** FET del operador. */
	@Column(name = "FET", nullable = true)
	private String fet;
	
	/** Bandera de la concesión del operador. */
	@Column(name = "CONCESION_VIGENTE")
	private Boolean concesionVigente;
	
	/** Tipo RPC */
	@Column(name = "TIPO")
	private String tipo;
	
	/** Uso RPC */
	@Column(name = "USO")
	private String uso;
	
	/** Tipo Concesión RPC */
	@Column(name = "TIPO_CONCESION")
	private String tipoConcesion;
	

	public CatalogoCodigosPst() {
		// TODO Auto-generated constructor stub
	}

	public BigDecimal getId() {
		return id;
	}

	public void setId(BigDecimal id) {
		this.id = id;
	}

	public BigDecimal getCodigo() {
		return codigo;
	}

	public void setCodigo(BigDecimal codigo) {
		this.codigo = codigo;
	}

	public CatalogoTipoCodigo getTipoCodigo() {
		return tipoCodigo;
	}

	public void setTipoCodigo(CatalogoTipoCodigo tipoCodigo) {
		this.tipoCodigo = tipoCodigo;
	}

	public Proveedor getPst() {
		return pst;
	}

	public void setPst(Proveedor pst) {
		this.pst = pst;
	}

	/**
	 * Proveedor FET.
	 * 
	 * @return the FET
	 */
	public String getFet() {
		return fet;
	}

	/**
	 * Proveedor FET.
	 * 
	 * @param fet the FET to set
	 */
	public void setFet(String fet) {
		this.fet = fet;
	}
	
	public Boolean getConcesionVigente() {
		return concesionVigente;
	}

	public void setConcesionVigente(Boolean concesionVigente) {
		this.concesionVigente = concesionVigente;
	}

	public String getTipo() {
		return tipo;
	}

	public void setTipo(String tipo) {
		this.tipo = tipo;
	}

	public String getUso() {
		return uso;
	}

	public void setUso(String uso) {
		this.uso = uso;
	}

	public String getTipoConcesion() {
		return tipoConcesion;
	}

	public void setTipoConcesion(String tipoConcesion) {
		this.tipoConcesion = tipoConcesion;
	}

	@Override
	public int hashCode() {
		final int prime = 31;
		int result = 1;
		result = prime * result + ((id == null) ? 0 : id.hashCode());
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
		CatalogoCodigosPst other = (CatalogoCodigosPst) obj;
		if (id == null) {
			if (other.id != null)
				return false;
		} else if (!id.equals(other.id))
			return false;
		return true;
	}

	@Override
	public String toString() {
		StringBuilder builder = new StringBuilder();
		builder.append(id);
		builder.append(" - ");
		builder.append(codigo);
		builder.append(" - ");
		builder.append(tipoCodigo);
		return builder.toString();
	}
}
