package mx.ift.sns.modelo.ng;

import java.io.Serializable;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.NamedQuery;
import javax.persistence.Table;

import org.eclipse.persistence.annotations.ReadOnly;

/**
 * The persistent class for the CAT_ESTATUS_INTEGRACION_CIR_NN database table.
 */
@Entity
@Table(name = "CAT_ESTATUS_INTEGRACION_CIR_NN")
@ReadOnly
@NamedQuery(name = "EstatusIntegracionNnCIR.findAll", query = "SELECT e FROM EstatusIntegracionNnCIR e")
public class EstatusIntegracionNnCIR implements Serializable {

	/** Serialización. */
	private static final long serialVersionUID = -3335181639625025590L;

	/** Estado Pendiente. */
    public static final String PENDIENTE = "P";

    /** Estado Redistribuido. */
    public static final String REDISTRIBUIDO = "R";

    /** Estado Cancelado. */
    public static final String CANCELADO = "X";
    
    /** Estado Programado. */
    public static final String PROGRAMADO = "G";

    /** Estado Pendiente. */
    public static final String PENDIENTE_STR = "Pendiente";

    /** Estado Redistribuido. */
    public static final String REDISTRIBUIDO_STR = "Redistribuido";

    /** Estado Cancelado. */
    public static final String CANCELADO_STR = "Cancelado";
    
    /** Estado Programado. */
    public static final String PROGRAMADO_STR = "Programado";


    /** Identificador de estatus. */
    @Id
    @Column(name = "ID_ESTATUS_I_CIR_NN", unique = true, nullable = false, length = 1)
    private String codigo;

    /** Descripción. */
    @Column(name = "DESCRIPCION", nullable = false, length = 100)
    private String descripcion;

    
    /** Constructor, por defecto vacío. */
    public EstatusIntegracionNnCIR() {
    }

	/**
	 * @return the codigo
	 */
	public String getCodigo() {
		return codigo;
	}

	/**
	 * @param codigo the codigo to set
	 */
	public void setCodigo(String codigo) {
		this.codigo = codigo;
	}

	/**
	 * @return the descripcion
	 */
	public String getDescripcion() {
		return descripcion;
	}

	/**
	 * @param descripcion the descripcion to set
	 */
	public void setDescripcion(String descripcion) {
		this.descripcion = descripcion;
	}

}
