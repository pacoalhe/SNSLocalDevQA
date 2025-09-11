package mx.ift.sns.modelo.cidn.devolucion;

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
import javax.persistence.Transient;

import mx.ift.sns.modelo.cidn.CatalogoCodigosPst;
import mx.ift.sns.modelo.pst.Proveedor;
import mx.ift.sns.modelo.solicitud.EstadoLiberacionSolicitada;

/**
 * Representa los datos de una Devolucion de Asignacion de Codigos de Identificacion para Carga Automatica y para
 * proceso de Devolucion o Edicion Manual.
 */
@Entity
@Table(name = "CDG_DEVOLUCION_SOLICITUD")
@SequenceGenerator(name = "SEQ_ID_DEVOLUCION_SOLICITUD", sequenceName = "SEQ_ID_DEVOLUCION_SOLICITUD", allocationSize = 1)
public class DevolucionSolicitud implements Serializable {

    /** Serialización. */
    private static final long serialVersionUID = 1L;

    /** Liberacion Habilitada por defecto. */
    public static final String LIBERACION_HABILITADA = "1";

    /** Manifestacion 'ACEPTO' por defecto. */
    public static final String MANIFIESTO = "ACEPTO";

    /** Identificador. */
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "SEQ_ID_DEVOLUCION_SOLICITUD")
    @Column(name = "ID_DEVOLUCION_SOL", unique = true, nullable = false)
    private BigDecimal id;

    /** Relación: muchas devoluciones a una solicitud. */
    @ManyToOne
    @JoinColumn(name = "ID_SOL_SOLICITUD", nullable = false)
    private SolicitudDevolucionCodId solicitudDevolucion;

    /** Relación: Muchos a una solicitud. */
    @ManyToOne
    @JoinColumn(name = "ID_PST")
    private Proveedor proveedorSolicitante;

    /** Relación: Muchos codigos a una solicitud. */
    @ManyToOne
    @JoinColumn(name = "ID_CODIGO_PST")
    private CatalogoCodigosPst codigosPst;

    /** Relación: Muchas Liberaciones Solicitadas pueden tener el mismo estado. */
    @ManyToOne
    @JoinColumn(name = "ID_ESTATUS_LIBERACION", nullable = false)
    private EstadoLiberacionSolicitada estatus;

    @Column(name = "MANIFIESTO")
    private String manifestacion;

    /** Fecha de aplicación de la devolucion. */
    @Temporal(TemporalType.DATE)
    @Column(name = "FECHA_DEVOLUCION")
    private Date fechaDevolucion;

    /** Fecha de implementacion. */
    @Temporal(TemporalType.DATE)
    @Column(name = "FECHA_IMPLEMENTACION")
    private Date fechaImplementacion;

    /** Tiempo de implementacion. */
    @Column(name = "TIEMPO_IMPLEMENTACION")
    private Integer tiempoImplementacion;

    /** Tiempo de Reserva. */
    @Column(name = "TIEMPO_RESERVA")
    private Integer tiempoReserva;

    /** Fecha de reserva. */
    @Temporal(TemporalType.DATE)
    @Column(name = "FECHA_RESERVA")
    private Date fechaReserva;

    /** Fecha de inicio reserva. */
    @Temporal(TemporalType.DATE)
    @Column(name = "FECHA_INICIO_RESERVA")
    private Date fechaInicioReserva;

    /** Fecha fin reserva. */
    @Temporal(TemporalType.DATE)
    @Column(name = "FECHA_FIN_RESERVA")
    private Date fechaFinReserva;

    @Column(name = "LIBERACION_HABILITADA")
    private String liberacionHabilitada;

    @Transient
    private boolean nuevoRegistro;

    @Transient
    private Date fechaAsignacion;

    @Transient
    private String numeroOficio;

    public DevolucionSolicitud() {
    }

    public BigDecimal getId() {
        return id;
    }

    public void setId(BigDecimal id) {
        this.id = id;
    }

    public SolicitudDevolucionCodId getSolicitudDevolucion() {
        return solicitudDevolucion;
    }

    public void setSolicitudDevolucion(SolicitudDevolucionCodId solicitudDevolucion) {
        this.solicitudDevolucion = solicitudDevolucion;
    }

    public Proveedor getProveedorSolicitante() {
        return proveedorSolicitante;
    }

    public void setProveedorSolicitante(Proveedor proveedorSolicitante) {
        this.proveedorSolicitante = proveedorSolicitante;
    }

    public CatalogoCodigosPst getCodigosPst() {
        return codigosPst;
    }

    public void setCodigosPst(CatalogoCodigosPst codigosPst) {
        this.codigosPst = codigosPst;
    }

    public EstadoLiberacionSolicitada getEstatus() {
        return estatus;
    }

    public void setEstatus(EstadoLiberacionSolicitada estatus) {
        this.estatus = estatus;
    }

    public String getManifestacion() {
        return manifestacion;
    }

    public void setManifestacion(String manifestacion) {
        this.manifestacion = manifestacion;
    }

    public Date getFechaDevolucion() {
        return fechaDevolucion;
    }

    public void setFechaDevolucion(Date fechaDevolucion) {
        this.fechaDevolucion = fechaDevolucion;
    }

    public Date getFechaImplementacion() {
        return fechaImplementacion;
    }

    public void setFechaImplementacion(Date fechaImplementacion) {
        this.fechaImplementacion = fechaImplementacion;
    }

    public Integer getTiempoImplementacion() {
        return tiempoImplementacion;
    }

    public void setTiempoImplementacion(Integer tiempoImplementacion) {
        this.tiempoImplementacion = tiempoImplementacion;
    }

    public Integer getTiempoReserva() {
        return tiempoReserva;
    }

    public void setTiempoReserva(Integer tiempoReserva) {
        this.tiempoReserva = tiempoReserva;
    }

    public Date getFechaReserva() {
        return fechaReserva;
    }

    public void setFechaReserva(Date fechaReserva) {
        this.fechaReserva = fechaReserva;
    }

    public Date getFechaInicioReserva() {
        return fechaInicioReserva;
    }

    public void setFechaInicioReserva(Date fechaInicioReserva) {
        this.fechaInicioReserva = fechaInicioReserva;
    }

    public Date getFechaFinReserva() {
        return fechaFinReserva;
    }

    public void setFechaFinReserva(Date fechaFinReserva) {
        this.fechaFinReserva = fechaFinReserva;
    }

    public String getLiberacionHabilitada() {
        return liberacionHabilitada;
    }

    public void setLiberacionHabilitada(String liberacionHabilitada) {
        this.liberacionHabilitada = liberacionHabilitada;
    }

    public boolean isNuevoRegistro() {
        return nuevoRegistro;
    }

    public void setNuevoRegistro(boolean nuevoRegistro) {
        this.nuevoRegistro = nuevoRegistro;
    }

    public Date getFechaAsignacion() {
        return fechaAsignacion;
    }

    public void setFechaAsignacion(Date fechaAsignacion) {
        this.fechaAsignacion = fechaAsignacion;
    }

    public String getNumeroOficio() {
        return numeroOficio;
    }

    public void setNumeroOficio(String numeroOficio) {
        this.numeroOficio = numeroOficio;
    }

    @Override
    public String toString() {
        StringBuilder builder = new StringBuilder();
        builder.append("Devolucion = {");
        builder.append("Id: ").append(this.getId()).append(", ");
        builder.append("estatus: ").append(this.getEstatus()).append(", ");
        builder.append("manifestacion: ").append(this.getManifestacion()).append(", ");
        builder.append("habilitada: ").append(this.getLiberacionHabilitada()).append("}");
        return builder.toString();
    }

}
