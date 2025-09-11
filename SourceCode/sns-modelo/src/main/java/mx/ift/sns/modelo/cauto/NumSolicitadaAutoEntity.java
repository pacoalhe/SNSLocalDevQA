package mx.ift.sns.modelo.cauto;

import java.io.Serializable;
import java.math.BigDecimal;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.SequenceGenerator;
import javax.persistence.Table;
import javax.persistence.Transient;

import mx.ift.sns.modelo.ot.Region;
import mx.ift.sns.modelo.pst.TipoModalidad;

@Entity
@Table(name = "NG_NUM_SOLICITADA")
@SequenceGenerator(name = "SEQ_ID_NUMS_SOLI", sequenceName = "SEQ_ID_NUMS_SOLI", allocationSize = 1)
public class NumSolicitadaAutoEntity implements Serializable {

    /**
     * 
     */
    private static final long serialVersionUID = 1L;

    /**
     * ID.
     */
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "SEQ_ID_NUMS_SOLI")
    @Column(name = "ID_NG_NUM_SOLICITADA", unique = true, nullable = false)
    private BigDecimal id;

    /** Solicitud. */
    @Column(name = "ID_SOL", nullable = false)
    private BigDecimal idSolicitud;

    @ManyToOne
    @JoinColumn(name = "ID_REGION", nullable = false)
    private Region idRegion;

    /** Tipo modalidad. */
    @ManyToOne
    @JoinColumn(name = "ID_TIPO_MODALIDAD", nullable = false)
    private TipoModalidad tipoModalidad;

    /** Cantidad solicitada. */
    @Column(name = "CANT_SOLICITADA", nullable = false, precision = 5)
    private BigDecimal cantSolicitada;

    /** Tipo de red. */
    @Column(name = "ID_TIPO_RED", length = 1)
    private char tipoRed;

    @Column(name = "ID_PST_CONCESIONARIO")
    private int idPstConcesionario;

    @Transient
    private String strModalidad;

    public NumSolicitadaAutoEntity() {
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

    public Region getIdRegion() {
        return idRegion;
    }

    public void setIdRegion(Region idRegion) {
        this.idRegion = idRegion;
    }

    public TipoModalidad getTipoModalidad() {
        return tipoModalidad;
    }

    public void setTipoModalidad(TipoModalidad tipoModalidad) {
        this.tipoModalidad = tipoModalidad;
    }

    public BigDecimal getCantSolicitada() {
        return cantSolicitada;
    }

    public void setCantSolicitada(BigDecimal cantSolicitada) {
        this.cantSolicitada = cantSolicitada;
    }

    public char getTipoRed() {
        return tipoRed;
    }

    public void setTipoRed(char tipoRed) {
        this.tipoRed = tipoRed;
    }

    public String getStrModalidad() {
        strModalidad = obtentipoModalidad();
        return strModalidad;
    }

    public void setStrModalidad(String strModalidad) {
        this.strModalidad = strModalidad;
    }

    private String obtentipoModalidad() {
        String modalidad = null;
        if (tipoModalidad != null)
            modalidad = tipoModalidad.getDescripcion();
        else {
            if (tipoRed == 'F')
                modalidad = "FIJO";
            else if (tipoRed == 'A')
                modalidad = "AMBOS";
            else if (tipoRed == 'M')
                modalidad = "MOVIL";
        }

        return modalidad;
    }

    @Override
    public String toString() {
        return "NumSolicitadaAutoEntity [id=" + id + ", idSolicitud=" + idSolicitud + ", idRegion=" + idRegion
                + ", tipoModalidad=" + tipoModalidad + ", cantSolicitada=" + cantSolicitada + ", tipoRed=" + tipoRed
                + ", idPstConcesionario=" + idPstConcesionario + ", strModalidad=" + strModalidad + "]";
    }

}
