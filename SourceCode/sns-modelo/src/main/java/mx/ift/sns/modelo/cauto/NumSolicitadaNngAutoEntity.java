package mx.ift.sns.modelo.cauto;

import java.io.Serializable;
import java.math.BigDecimal;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.NamedQuery;
import javax.persistence.SequenceGenerator;
import javax.persistence.Table;
import javax.persistence.Transient;

@Entity
@Table(name = "NNG_NUM_SOLICITADA")
@SequenceGenerator(name = "SEQ_ID_NUMS_SOLI", sequenceName = "SEQ_ID_NUMS_SOLI", allocationSize = 1)
@NamedQuery(name = "NumeracionSolicitadaNng.findAll", query = "SELECT ns FROM NumeracionSolicitadaNng ns")
public class NumSolicitadaNngAutoEntity implements Serializable {

	/** Serialización. */
    private static final long serialVersionUID = 1L;

    /**
     * ID.
     */
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "SEQ_ID_NUMS_SOLI")
    @Column(name = "ID_NNG_NUM_SOLI", unique = true, nullable = false)
    private BigDecimal id;

    /** Solicitud. */
    @Column(name = "ID_SOL_SOLICITUD", nullable = false)
    private BigDecimal idSolicitud;
    
    /** Clave de servicio*/
    @Column(name = "ID_CLAVE_SERVICIO", nullable = false)
    private int idClaveServicio;
    
    /** SNA. */
    @Column(name = "SNA", nullable = false)
    private int sna;
    
    /** Cliente. */
    @Column(name = "CLIENTE", nullable = false)
    private String cliente;
    
    /** Inicial. */
    @Column(name = "NUM_INICIAL", nullable = false)
    private String numInicial;
    
    /** Final. */
    @Column(name = "NUM_FINAL", nullable = false)
    private String numFinal;
    
    /** Cantidad solicitada. */
    @Column(name = "CANT_SOLICITADA", nullable = false, precision = 5)
    private BigDecimal cantSolicitada;

    /** Concesionario. */
    @Column(name = "ID_PST_CONCESIONARIO")
    private int idPstConcesionario;

    @Transient
    private String strModalidad;
    
    @Transient
    private String strNoInicialCompleto;

    @Transient
    private String strNoFinalCompleto;

    public NumSolicitadaNngAutoEntity() {
        // TODO Auto-generated constructor stub
    }

    public int getIdPstConcesionario() {
        return idPstConcesionario;
    }

    public void setIdPstConcesionario(int idPstConcesionario) {
        this.idPstConcesionario = idPstConcesionario;
    }

    public BigDecimal getId() {
        return id;
    }

    public void setId(BigDecimal id) {
        this.id = id;
    }

    public BigDecimal getIdSolicitud() {
        return idSolicitud;
    }

    public void setIdSolicitud(BigDecimal idSolicitud) {
        this.idSolicitud = idSolicitud;
    }
  
    public BigDecimal getCantSolicitada() {
        return cantSolicitada;
    }

    public void setCantSolicitada(BigDecimal cantSolicitada) {
        this.cantSolicitada = cantSolicitada;
    }

    public String getStrModalidad() {
        return strModalidad;
    }

    public void setStrModalidad(String strModalidad) {
        this.strModalidad = strModalidad;
    }

    /**Metodo que permite obtener el valor de la clave del número no geográfico solicitado
	 * @return  idClaveServicio
	 */
	public int getIdClaveServicio() {
		return idClaveServicio;
	}

	/**Método que permite agregar el valor de la clave del número no geográfico solicitado
	 * @param idClaveServicio the idClaveServicio to set
	 */
	public void setIdClaveServicio(int idClaveServicio) {
		this.idClaveServicio = idClaveServicio;
	}

	/**Metodo que permite obtener el valor del número de serie
	 * @return  sna
	 */
	public int getSna() {
		return sna;
	}

	/**Método que permite agregar el valor del número de serie
	 * @param sna the sna to set
	 */
	public void setSna(int sna) {
		this.sna = sna;
	}

	/**Metodo que permite obtener el valor del nombre del cliente
	 * @return  cliente
	 */
	public String getCliente() {
		return cliente;
	}

	/**Método que permite agregar el valor del nombre del cliente
	 * @param cliente the cliente to set
	 */
	public void setCliente(String cliente) {
		this.cliente = cliente;
	}

	public String getStrNoInicialCompleto() {
        strNoInicialCompleto = idClaveServicio + String.format("%03d", sna) + numInicial;
        return strNoInicialCompleto;
    }

    public void setStrNoInicialCompleto(String strNoInicialCompleto) {
        this.strNoInicialCompleto = strNoInicialCompleto;
    }

    public String getStrNoFinalCompleto() {
        strNoFinalCompleto = idClaveServicio + String.format("%03d", sna) + numFinal;
        return strNoFinalCompleto;
    }

    public void setStrNoFinalCompleto(String strNoFinalCompleto) {
        this.strNoFinalCompleto = strNoFinalCompleto;
    }	
}
