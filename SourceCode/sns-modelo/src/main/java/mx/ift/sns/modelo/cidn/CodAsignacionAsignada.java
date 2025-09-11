package mx.ift.sns.modelo.cidn;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.SequenceGenerator;
import javax.persistence.Table;
import javax.persistence.Temporal;
import javax.persistence.TemporalType;

import mx.ift.sns.modelo.pst.Proveedor;
import mx.ift.sns.modelo.pst.ProveedorConvenio;

/**
 * Representa una Solicitud de ASIGNACION DE CÓDIGOS. H3119
 */
@Entity
@Table(name = "CDG_IDENTIFICACION_CONVENIO")
@SequenceGenerator(name = "SEQ_ID_ASIGNA_CODIGO", sequenceName = "SEQ_ID_ASIGNA_CODIGO", allocationSize = 1)
public class CodAsignacionAsignada implements Serializable, Cloneable {

    /** Serialización. */
    private static final long serialVersionUID = 1L;

    /** Identificador. */
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "SEQ_ID_ASIGNA_CODIGO")
    @Column(name = "ID_ASIGNA_CODIGO", unique = true, nullable = false)
    private BigDecimal id;

    /** Relación: Muchas Asignaciones Solicitadas pueden ser de una misma solicitud. */
    @ManyToOne
    @JoinColumn(name = "ID_SOL_SOLICITUD", nullable = false)
    private SolicitudAsignacionCodIdn solicitudAsignacion;

    /** Relación: Muchas Asignaciones Solicitadas pueden tener el mismo Proveedor Solicitante. */
    @ManyToOne
    @JoinColumn(name = "ID_PST", nullable = false)
    private Proveedor proveedorSolicitante;

    /** Relación: Muchas Asignaciones Solicitadas pueden tener el mismo convenio. */
    @ManyToOne
    @JoinColumn(name = "ID_CONVENIO", nullable = true)
    private ProveedorConvenio convenio;

    /** Tipo codigo libre. */
    @ManyToOne
    @JoinColumn(name = "ID_TIPO_CODIGO", nullable = true)
    private CatalogoTipoCodigo tipoCodigo;

    /** Codigo libre. */
    // @ManyToOne
    // @JoinColumn(name = "ID_CODIGO", nullable = true)
    // private CatalogoCodigosLibres codigoLibre;
    @Column(name = "ID_CODIGO", nullable = true)
    private BigDecimal codigoLibre;

    @ManyToOne
    @JoinColumn(name = "ID_ESTATUS_ASIGNACION", nullable = true)
    private EstatusAsignacionCidn estatus;

    @Temporal(TemporalType.DATE)
    @Column(name = "FECHA_ASIGNACION")
    private Date fechaAsignacion;

    /** Constructor, por defecto vacío. */
    public CodAsignacionAsignada() {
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

    public ProveedorConvenio getConvenio() {
        return convenio;
    }

    public void setConvenio(ProveedorConvenio convenio) {
        this.convenio = convenio;
    }

    public CatalogoTipoCodigo getTipoCodigo() {
        return tipoCodigo;
    }

    public void setTipoCodigo(CatalogoTipoCodigo tipoCodigo) {
        this.tipoCodigo = tipoCodigo;
    }

    public BigDecimal getCodigoLibre() {
        return codigoLibre;
    }

    public void setCodigoLibre(BigDecimal codigoLibre) {
        this.codigoLibre = codigoLibre;
    }

    public EstatusAsignacionCidn getEstatus() {
        return estatus;
    }

    public void setEstatus(EstatusAsignacionCidn estatus) {
        this.estatus = estatus;
    }

    public Date getFechaAsignacion() {
        return fechaAsignacion;
    }

    public void setFechaAsignacion(Date fechaAsignacion) {
        this.fechaAsignacion = fechaAsignacion;
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof CodAsignacionAsignada)) {
            return false;
        }
        CodAsignacionAsignada castOther = (CodAsignacionAsignada) other;
        return (this.id == castOther.id)
                && (this.proveedorSolicitante == castOther.proveedorSolicitante)
                && (this.solicitudAsignacion == castOther.solicitudAsignacion);
    }

    @Override
    public String toString() {
        StringBuilder builder = new StringBuilder();
        builder.append("CodAsignacionAsignada = {");
        builder.append("id=").append(this.id);
        builder.append(", solicitudAsignacion=").append(this.solicitudAsignacion);
        builder.append(", proveedorSolicitante=").append(this.proveedorSolicitante);
        builder.append(", Convenio=").append(this.convenio);
        builder.append(", tipoCodigo=").append(this.tipoCodigo);
        builder.append(", codigoLibre=").append(this.codigoLibre);
        builder.append(", estatus=").append(this.estatus.toString());
        builder.append(", fechaAsignacion=").append(this.fechaAsignacion);
        builder.append("}");
        return builder.toString();
    }

    @Override
    public Object clone() throws CloneNotSupportedException {
        // Clonamos todas las variables exception el Id
        CodAsignacionAsignada codAsignCloned = (CodAsignacionAsignada) super.clone();
        codAsignCloned.setId(null);
        return codAsignCloned;
    }
}
