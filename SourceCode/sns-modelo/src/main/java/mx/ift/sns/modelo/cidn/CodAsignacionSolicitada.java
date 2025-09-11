package mx.ift.sns.modelo.cidn;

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

import mx.ift.sns.modelo.pst.Proveedor;

/**
 * Representa una Solicitud de ASIGNACION DE CÓDIGOS. H3119
 */
@Entity
@Table(name = "CDG_ASIGNACION_SOLICITUD")
@SequenceGenerator(name = "SEQ_ID_CDGASIG_SOLICITUD", sequenceName = "SEQ_ID_CDGASIG_SOLICITUD", allocationSize = 1)
public class CodAsignacionSolicitada implements Serializable, Cloneable {

    /** Serialización. */
    private static final long serialVersionUID = 1L;

    /** Identificador. */
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "SEQ_ID_CDGASIG_SOLICITUD")
    @Column(name = "ID_CDGASIG_SOLICITUD", unique = true, nullable = false)
    private BigDecimal id;

    /** Relación: Muchas Asignaciones Solicitadas pueden ser de una misma solicitud. */
    @ManyToOne
    @JoinColumn(name = "ID_SOL", nullable = false)
    private SolicitudAsignacionCodIdn solicitudAsignacion;

    /** Relación: Muchas Asignaciones Solicitadas pueden tener el mismo Proveedor Solicitante. */
    @ManyToOne
    @JoinColumn(name = "ID_PST", nullable = false)
    private Proveedor proveedorSolicitante;

    /** Relación: Muchas Asignaciones Solicitadas pueden tener el mismo estado. */
    @ManyToOne
    @JoinColumn(name = "ID_ESTATUS_CDGASIG", nullable = false)
    private EstatusAsignacionCidn estatus;

    /** Concesionario RPT. */
    @Column(name = "CONCESIONARIO_RPT")
    private Boolean concesionario_rpt;

    /** Concesionario Publico. */
    @Column(name = "CONCESIONARIO_PUBLICO")
    private Boolean concesionario_publico;

    /** Constructor, por defecto vacío. */
    public CodAsignacionSolicitada() {
    }

    public BigDecimal getId() {
        return id;
    }

    public void setId(BigDecimal id) {
        this.id = id;
    }

    public SolicitudAsignacionCodIdn getSolicitudAsignacion() {
        return solicitudAsignacion;
    }

    public void setSolicitudAsignacion(SolicitudAsignacionCodIdn solicitudAsignacion) {
        this.solicitudAsignacion = solicitudAsignacion;
    }

    public Proveedor getProveedorSolicitante() {
        return proveedorSolicitante;
    }

    public void setProveedorSolicitante(Proveedor proveedorSolicitante) {
        this.proveedorSolicitante = proveedorSolicitante;
    }

    public EstatusAsignacionCidn getEstatus() {
        return estatus;
    }

    public void setEstatus(EstatusAsignacionCidn estatus) {
        this.estatus = estatus;
    }

    public Boolean getConcesionario_rpt() {
        return concesionario_rpt;
    }

    public void setConcesionario_rpt(Boolean concesionario_rpt) {
        this.concesionario_rpt = concesionario_rpt;
    }

    public Boolean getConcesionario_publico() {
        return concesionario_publico;
    }

    public void setConcesionario_publico(Boolean concesionario_publico) {
        this.concesionario_publico = concesionario_publico;
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof CodAsignacionSolicitada)) {
            return false;
        }
        CodAsignacionSolicitada castOther = (CodAsignacionSolicitada) other;
        return (this.id == castOther.id)
                && (this.proveedorSolicitante == castOther.proveedorSolicitante)
                && (this.solicitudAsignacion == castOther.solicitudAsignacion);
    }

    @Override
    public String toString() {
        StringBuilder builder = new StringBuilder();
        builder.append("CodAsignacionSolicitada = {");
        builder.append("id=").append(this.id);
        builder.append(", solicitudAsignacion=").append(this.solicitudAsignacion);
        builder.append(", proveedorSolicitante=").append(this.proveedorSolicitante);
        builder.append(", concesionario_rpt=").append(this.concesionario_rpt);
        builder.append(", concesionario_publico=").append(this.concesionario_publico);
        builder.append(", estatus=").append(this.estatus);
        builder.append("}");
        return builder.toString();
    }

    @Override
    public Object clone() throws CloneNotSupportedException {
        // Clonamos todas las variables exception el Id
        CodAsignacionSolicitada redistCloned = (CodAsignacionSolicitada) super.clone();
        redistCloned.setId(null);
        return redistCloned;
    }
}
