package mx.ift.sns.modelo.cauto;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

import javax.persistence.*;

import mx.ift.sns.modelo.pst.Proveedor;
import mx.ift.sns.modelo.semaforo.CalculoSolicitudSemaforo;
import mx.ift.sns.modelo.solicitud.EstadoSolicitud;
import mx.ift.sns.modelo.solicitud.TipoSolicitud;

@Entity
@Table(name = "SOL_SOLICITUD")
@SequenceGenerator(name = "SEQ_ID_SOLICITUDES", sequenceName = "SEQ_ID_SOLICITUDES", allocationSize = 1)
public class SolicitudAutoEntity implements Serializable {

    /** Serialización. */
    private static final long serialVersionUID = 1L;

    /** Identificador. */
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "SEQ_ID_SOLICITUDES")
    @Column(name = "ID_SOL_SOLICITUD", unique = true, nullable = false)
    private BigDecimal id;

    /** Fecha de Solicitud. */
    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "FECHA_SOLICITUD", nullable = false)
    private Date fechaSolicitud;

    /** Relación: Muchas solicitudes pueden tener el mismo estado. */
    // bi-directional many-to-one association to EstadoSolicitud
    @ManyToOne
    @JoinColumn(name = "ID_ESTADO_SOLICITUD", nullable = false)
    private EstadoSolicitud estadoSolicitud;

    /** Relación: Un proveedor puede ser solicitante de muchas solicitudes. */
    // bi-directional many-to-one association to Proveedor
    @ManyToOne
    @JoinColumn(name = "ID_PST_SOLICITANTE", nullable = false)
    private Proveedor proveedorSolicitante;

    /** Identificador del tramite de la ventanilla electronica */
    @Column(name = "ID_TRAMITE_CONTROL")
    private BigDecimal idTramiteControl;

    @Column(name = "FET")
    private String fet;

    @Column(name = "ID_REPRESENTANTE_LEGAL")
    private Integer idRepresenanteLegal;

    // @Column(name = "ID_TIPO_SOLICITUD")
    // private int idTipoSolicitud;

    /** Relación: Muchas solicitudes pueden tener el mismo tipo de solicitud. */
    // bi-directional many-to-one association to TipoSolicitud
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "ID_TIPO_SOLICITUD", nullable = false)
    private TipoSolicitud tipoSolicitud;

    @Column(name = "REF_SOLICITUD")
    private String refSolicitud;

    /** Relacion con calculos del Semaforo. */
    @OneToOne
    @JoinColumn(name = "ID_PROC_CALCULO_SEMAFORO", nullable = true)
    private CalculoSolicitudSemaforo calculoSolicitudSemaforo;

    public SolicitudAutoEntity() {
        // TODO Auto-generated constructor stub
    }

    // GETTERS Y SETTERS

    public BigDecimal getId() {
        return id;
    }

    public void setId(BigDecimal id) {
        this.id = id;
    }

    public String getRefSolicitud() {
        return refSolicitud;
    }

    public void setRefSolicitud(String refSolicitud) {
        this.refSolicitud = refSolicitud;
    }

    public String getFet() {
        return fet;
    }

    public void setFet(String fet) {
        this.fet = fet;
    }

    public Integer getIdRepresenanteLegal() {
        return idRepresenanteLegal;
    }

    public void setIdRepresenanteLegal(Integer idRepresenanteLegal) {
        this.idRepresenanteLegal = idRepresenanteLegal;
    }

    // public int getIdTipoSolicitud() {
    // return idTipoSolicitud;
    // }
    //
    // public void setIdTipoSolicitud(int idTipoSolicitud) {
    // this.idTipoSolicitud = idTipoSolicitud;
    // }

    public TipoSolicitud getTipoSolicitud() {
        return tipoSolicitud;
    }

    public void setTipoSolicitud(TipoSolicitud tipoSolicitud) {
        this.tipoSolicitud = tipoSolicitud;
    }

    public Date getFechaSolicitud() {
        return fechaSolicitud;
    }

    public void setFechaSolicitud(Date fechaSolicitud) {
        this.fechaSolicitud = fechaSolicitud;
    }

    public EstadoSolicitud getEstadoSolicitud() {
        return estadoSolicitud;
    }

    public void setEstadoSolicitud(EstadoSolicitud estadoSolicitud) {
        this.estadoSolicitud = estadoSolicitud;
    }

    public Proveedor getProveedorSolicitante() {
        return proveedorSolicitante;
    }

    public void setProveedorSolicitante(Proveedor proveedorSolicitante) {
        this.proveedorSolicitante = proveedorSolicitante;
    }

    public BigDecimal getIdTramiteControl() {
        return idTramiteControl;
    }

    public void setIdTramiteControl(BigDecimal idTramiteControl) {
        this.idTramiteControl = idTramiteControl;
    }

    public CalculoSolicitudSemaforo getCalculoSolicitudSemaforo() {
        return calculoSolicitudSemaforo;
    }

    public void setCalculoSolicitudSemaforo(CalculoSolicitudSemaforo calculoSolicitudSemaforo) {
        this.calculoSolicitudSemaforo = calculoSolicitudSemaforo;
    }

    @Override
    public String toString() {
        return "SolicitudAutoEntity [id=" + id + ", fechaSolicitud=" + fechaSolicitud + ", estadoSolicitud="
                + estadoSolicitud + ", proveedorSolicitante=" + proveedorSolicitante + ", idTramiteControl="
                + idTramiteControl + ", fet=" + fet + ", idRepresenanteLegal=" + idRepresenanteLegal
                + ", idTipoSolicitud=" + tipoSolicitud.getDescripcion() + ", refSolicitud=" + refSolicitud + "]";
    }
}
