package mx.ift.sns.modelo.cauto;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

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
import javax.persistence.Temporal;
import javax.persistence.TemporalType;

import mx.ift.sns.modelo.solicitud.Solicitud;

@Entity
@Table(name = "CA_ARCHIVOS")
@SequenceGenerator(name = "SEQ_ID_CA_ARCHIVOS", sequenceName = "SEQ_ID_CA_ARCHIVOS", allocationSize = 1)
public class CargaAutoEntity implements Serializable {

    /** Serial UID. */
    private static final long serialVersionUID = 1L;

    // @EmbeddedId
    // private CargaAutoEntityPK id;

    /** Id. */
    @Id
    // @GeneratedValue(strategy = GenerationType.AUTO)
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "SEQ_ID_CA_ARCHIVOS")
    @Column(name = "ID_ARCHIVO", unique = true, nullable = false)
    private BigDecimal idArchivo;

    // @ManyToOne
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "ID_SOL_SOLICITUD", nullable = true)
    // @OneToOne(fetch = FetchType.EAGER, cascade = CascadeType.ALL)
    // @OneToOne(fetch = FetchType.LAZY, mappedBy = "solicitud")
    // @OneToMany(fetch = FetchType.LAZY, mappedBy = "employee")
    // @JoinColumn(name = "ID_SOL_SOLICITUD", nullable = true)
    private Solicitud solicitud;

    @Column(name = "RUTA_ARCHIVO", length = 250)
    private String rutaArchivo;

    @Column(name = "NOMBRE_ARCHIVO", length = 100)
    private String nombreArchivo;

    @Column(name = "FECHA_REGISTRO")
    @Temporal(TemporalType.TIMESTAMP)
    private Date fechaRegistro;

    @Column(name = "FECHA_EDICION")
    @Temporal(TemporalType.TIMESTAMP)
    private Date fechaEdicion;

    // @Column(name = "ESTATUS", length = 20)
    // private String estatus;

    @Column(name = "IS_PROCESADO", length = 1)
    private boolean isProcesado;

    @Column(name = "COMENTARIOS")
    private String comentarios;

    @Column(name = "ERROR_JSON", length = 1000, nullable = false)
    private String errorJson;

    // bi-directional many-to-one association to EstadoSolicitud
    @ManyToOne
    @JoinColumn(name = "ID_ESTATUS_CARGA", nullable = true)
    private EstadoCargaArchivo estatusCarga;

    public CargaAutoEntity() {
        // TODO Auto-generated constructor stub
    }

    public BigDecimal getIdArchivo() {
        return idArchivo;
    }

    public void setIdArchivo(BigDecimal idArchivo) {
        this.idArchivo = idArchivo;
    }

    public Solicitud getSolicitud() {
        return solicitud;
    }

    public void setSolicitud(Solicitud solicitud) {
        this.solicitud = solicitud;
    }

    public String getRutaArchivo() {
        return rutaArchivo;
    }

    public void setRutaArchivo(String rutaArchivo) {
        this.rutaArchivo = rutaArchivo;
    }

    public String getNombreArchivo() {
        return nombreArchivo;
    }

    public void setNombreArchivo(String nombreArchivo) {
        this.nombreArchivo = nombreArchivo;
    }

    public Date getFechaRegistro() {
        return fechaRegistro;
    }

    public void setFechaRegistro(Date fechaRegistro) {
        this.fechaRegistro = fechaRegistro;
    }

    public Date getFechaEdicion() {
        return fechaEdicion;
    }

    public void setFechaEdicion(Date fechaEdicion) {
        this.fechaEdicion = fechaEdicion;
    }

    public boolean isProcesado() {
        return isProcesado;
    }

    public void setProcesado(boolean isProcesado) {
        this.isProcesado = isProcesado;
    }

    public String getComentarios() {
        return comentarios;
    }

    public void setComentarios(String comentarios) {
        this.comentarios = comentarios;
    }

    public EstadoCargaArchivo getEstatusCarga() {
        return estatusCarga;
    }

    public void setEstatusCarga(EstadoCargaArchivo estatusCarga) {
        this.estatusCarga = estatusCarga;
    }

    public String getErrorJson() {
        return errorJson;
    }

    public void setErrorJson(String errorJson) {
        this.errorJson = errorJson;
    }

    @Override
    public String toString() {
        StringBuilder builder = new StringBuilder();
        builder.append(idArchivo);
        builder.append(" - ");
        builder.append(nombreArchivo);
        builder.append(" - ");
        builder.append(estatusCarga);
        return builder.toString();
    }
}
