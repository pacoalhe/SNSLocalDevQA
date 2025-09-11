package mx.ift.sns.modelo.cauto;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.NamedQuery;
import javax.persistence.Table;
import javax.persistence.Temporal;
import javax.persistence.TemporalType;
@Entity
@Table(name = "NNG_LIBERACION_SOLICITADA")
@NamedQuery(name = "SolicitudLiberacionNg.findAll", query = "SELECT s FROM SolicitudLiberacionNg s")
public class LiberacionSolicitadaEntity implements Serializable {

    /** Serializacion. */
    private static final long serialVersionUID = 1L;
    
    /** Identificador. */
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "SEQ_ID_NNG_LIBERACION_SOL")
    @Column(name = "ID_NNG_LIBERACION_SOL", unique = true, nullable = false)
    private BigDecimal id;
    
    @Column(name = "ID_SOL_SOLICITUD", nullable = false)
    private int idSolSolicitud;
    
    @Column(name = "ID_PST", nullable = false)
    private int idPst;
    
    @Column(name = "ID_CLAVE_SERVICIO", nullable = false)
    private int idClaveServicio;
    
    @Column(name = "SNA", nullable = false)
    private int sna;
    
    @Column(name = "NUM_INICIO")
    private String numInicio;
    
    @Column(name = "NUM_FINAL")
    private String numFinal;
    
    @Temporal(TemporalType.DATE)
    @Column(name = "FECHA_LIBERACION")
    private Date fechaLiberacion;
    
    @Temporal(TemporalType.DATE)
    @Column(name = "FECHA_ASIGNACION")
    private Date fechaAsignacion;
    
    @Column(name = "ABC")
    private int abc;
    
    @Column(name = "BCD")
    private int bcd;
    
    @Column(name = "CONSECUTIVO_ASIGNACION")
    private int consecutivoAsingacion;
    
    @Column(name = "ID_PST_ARRENDATARIO")
    private int idPstArrendatario;
    
    @Column(name = "ID_PST_CONCESIONARIO")
    private int idPstConcesionario;
    
    @Column(name = "FRACCIONAMIENTO_RANGO")
    private char fraccionamientoRango;
    
    @Column(name = "NUM_OFICIO_ASIG_RANGO")
    private String numOficioRango;
    
    @Column(name = "PERIODO_RESERVA")
    private String periodoReserva;
    
    @Temporal(TemporalType.DATE)
    @Column(name = "FECHA_FIN_RESERVA")
    private Date fechaFinReserva;
    
    @Column(name = "ID_ESTATUS_LIBERACION")
    private char idEstatusLiberacion;
    
    @Column(name = "CLIENTE")
    private String cliente;
    
    @Column(name = "IDA")
    private int ida;

    public LiberacionSolicitadaEntity() {
        super();
    }

    public BigDecimal getId() {
        return id;
    }

    public void setId(BigDecimal id) {
        this.id = id;
    }

    public int getIdSolSolicitud() {
        return idSolSolicitud;
    }

    public void setIdSolSolicitud(int idSolSolicitud) {
        this.idSolSolicitud = idSolSolicitud;
    }

    public int getIdPst() {
        return idPst;
    }

    public void setIdPst(int idPst) {
        this.idPst = idPst;
    }

    public int getIdClaveServicio() {
        return idClaveServicio;
    }

    public void setIdClaveServicio(int idClaveServicio) {
        this.idClaveServicio = idClaveServicio;
    }

    public int getSna() {
        return sna;
    }

    public void setSna(int sna) {
        this.sna = sna;
    }

    public String getNumInicio() {
        return numInicio;
    }

    public void setNumInicio(String numInicio) {
        this.numInicio = numInicio;
    }

    public String getNumFinal() {
        return numFinal;
    }

    public void setNumFinal(String numFinal) {
        this.numFinal = numFinal;
    }

    public Date getFechaLiberacion() {
        return fechaLiberacion;
    }

    public void setFechaLiberacion(Date fechaLiberacion) {
        this.fechaLiberacion = fechaLiberacion;
    }

    public Date getFechaAsignacion() {
        return fechaAsignacion;
    }

    public void setFechaAsignacion(Date fechaAsignacion) {
        this.fechaAsignacion = fechaAsignacion;
    }

    public int getAbc() {
        return abc;
    }

    public void setAbc(int abc) {
        this.abc = abc;
    }

    public int getBcd() {
        return bcd;
    }

    public void setBcd(int bcd) {
        this.bcd = bcd;
    }

    public int getConsecutivoAsingacion() {
        return consecutivoAsingacion;
    }

    public void setConsecutivoAsingacion(int consecutivoAsingacion) {
        this.consecutivoAsingacion = consecutivoAsingacion;
    }

    public int getIdPstArrendatario() {
        return idPstArrendatario;
    }

    public void setIdPstArrendatario(int idPstArrendatario) {
        this.idPstArrendatario = idPstArrendatario;
    }

    public int getIdPstConcesionario() {
        return idPstConcesionario;
    }

    public void setIdPstConcesionario(int idPstConcesionario) {
        this.idPstConcesionario = idPstConcesionario;
    }

    public char getFraccionamientoRango() {
        return fraccionamientoRango;
    }

    public void setFraccionamientoRango(char fraccionamientoRango) {
        this.fraccionamientoRango = fraccionamientoRango;
    }

    public String getNumOficioRango() {
        return numOficioRango;
    }

    public void setNumOficioRango(String numOficioRango) {
        this.numOficioRango = numOficioRango;
    }

    public String getPeriodoReserva() {
        return periodoReserva;
    }

    public void setPeriodoReserva(String periodoReserva) {
        this.periodoReserva = periodoReserva;
    }

    public Date getFechaFinReserva() {
        return fechaFinReserva;
    }

    public void setFechaFinReserva(Date fechaFinReserva) {
        this.fechaFinReserva = fechaFinReserva;
    }

    public char getIdEstatusLiberacion() {
        return idEstatusLiberacion;
    }

    public void setIdEstatusLiberacion(char idEstatusLiberacion) {
        this.idEstatusLiberacion = idEstatusLiberacion;
    }

    public String getCliente() {
        return cliente;
    }

    public void setCliente(String cliente) {
        this.cliente = cliente;
    }

    public int getIda() {
        return ida;
    }

    public void setIda(int ida) {
        this.ida = ida;
    }

    @Override
    public String toString() {
        return "LiberacionSolicitadaEntity [id=" + id + ", idSolSolicitud=" + idSolSolicitud + ", idPst=" + idPst
                + ", idClaveServicio=" + idClaveServicio + ", sna=" + sna + ", numInicio=" + numInicio + ", numFinal="
                + numFinal + ", fechaLiberacion=" + fechaLiberacion + ", fechaAsignacion=" + fechaAsignacion + ", abc="
                + abc + ", bcd=" + bcd + ", consecutivoAsingacion=" + consecutivoAsingacion + ", idPstArrendatario="
                + idPstArrendatario + ", idPstConcesionario=" + idPstConcesionario + ", fraccionamientoRango="
                + fraccionamientoRango + ", numOficioRango=" + numOficioRango + ", periodoReserva=" + periodoReserva
                + ", fechaFinReserva=" + fechaFinReserva + ", idEstatusLiberacion=" + idEstatusLiberacion + ", cliente="
                + cliente + ", ida=" + ida + "]";
    }


    
    

}
