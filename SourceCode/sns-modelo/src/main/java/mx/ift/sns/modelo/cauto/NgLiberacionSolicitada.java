package mx.ift.sns.modelo.cauto;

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

import mx.ift.sns.modelo.ot.Region;
import mx.ift.sns.modelo.pst.TipoModalidad;

@Entity
@Table(name = "NG_LIBERACION_SOLICITADA")
@SequenceGenerator(name = "SEQ_ID_LIBER_SOLI", sequenceName = "SEQ_ID_LIBER_SOLI", allocationSize = 1)
public class NgLiberacionSolicitada implements Serializable {

    /** Serialización. */
    private static final long serialVersionUID = 1L;

    /** Identificador. */
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "SEQ_ID_LIBER_SOLI")
    @Column(name = "ID_NG_LIBERACION_SOLICITADA", unique = true, nullable = false)
    private BigDecimal id;

    @Column(name = "ID_SOL", nullable = false)
    private BigDecimal solicitudLiberacion;

    @Column(name = "ID_PST", nullable = false)
    private BigDecimal proveedorCesionario;

    @Column(name = "ID_CENTRAL_ORIGEN", nullable = false)
    private BigDecimal centralOrigen;

    @Column(name = "ID_CENTRAL_DESTINO", nullable = false)
    private BigDecimal centralDestino;

    @Column(name = "ID_NIR", nullable = false)
    private BigDecimal idNir;

    @Column(name = "ID_SERIE", nullable = false)
    private BigDecimal sna;

    /** Tipo modalidad. */
    @ManyToOne
    @JoinColumn(name = "ID_TIPO_MODALIDAD", nullable = true)
    private TipoModalidad tipoModalidad;

    /** Tipo de red. */
    @Column(name = "ID_TIPO_RED", nullable = false, length = 1)
    private char tipoRed;

    @Column(name = "ID_ESTATUS_LIBERACION", nullable = false)
    private char estado;

    /** Índice de final de la numeración a liberar. */
    @Column(name = "NUM_FINAL", length = 4)
    private String numFinal;

    /** Índice de inicio de la numeración a liberar. */
    @Column(name = "NUM_INICIO", length = 4)
    private String numInicio;

    @Column(name = "ID_POBLACION", nullable = false)
    private String poblacion;

    @Temporal(TemporalType.DATE)
    @Column(name = "FECHA_LIBERACION")
    private Date fechaLiberacion;

    @Temporal(TemporalType.DATE)
    @Column(name = "FECHA_ASIGNACION", nullable = true)
    private Date fechaAsignacion;

    @Column(name = "CDG_NIR", nullable = true, length = 3)
    private int cdgNir;

    @Column(name = "ID_ABN", nullable = true, length = 3)
    private BigDecimal idAbn;

    /** IDO Plan de Numeración. */
    @Column(name = "IDO_PNN", nullable = true, length = 3)
    private BigDecimal idoPnn;

    /** IDA Plan de Numeración. */
    @Column(name = "IDA_PNN", nullable = true, length = 3)
    private BigDecimal idaPnn;

    @Column(name = "CONSECUTIVO_ASIGNACION", nullable = true)
    private BigDecimal consecutivoAsignacion;

    @Column(name = "ID_PST_ARRENDATARIO", nullable = true)
    private BigDecimal proveedorArrendatario;

    /** Relación: Muchas Liberaciones Solicitadas pueden tener el mismo Proveedor Concesionario. */
    @Column(name = "ID_PST_CONCESIONARIO", nullable = true)
    private BigDecimal proveedorConcesionario;

    /** Indica si la liberación genera fraccionamiento sobre la numeración. */
    @Column(name = "FRACCIONAMIENTO_RANGO", nullable = true, length = 1)
    private String fraccionamientoRango;

    /** Número de Oficio de Asignación del Rango seleccionado para Liberar. */
    @Column(name = "NUM_OFICIO_ASIG_RANGO", nullable = true, length = 55)
    private String numOficioRango;

    /** Referencia del identificador de la Serie con la que se creó la liberación solicitada. */
    @Column(name = "ID_SERIE_INICIAL", nullable = true, length = 5)
    private BigDecimal idSerieInicial;

    @ManyToOne
    @JoinColumn(name = "ID_REGION", nullable = true)
    private Region idRegion;

    @Transient
    private String strModalidad;

    @Transient
    private String strNoInicialCompleto;

    @Transient
    private String strNoFinalCompleto;

    public NgLiberacionSolicitada() {
        // TODO Auto-generated constructor stub
    }

    // GETTERS Y SETTERS
    public BigDecimal getId() {
        return id;
    }

    public void setId(BigDecimal id) {
        this.id = id;
    }

    public BigDecimal getSolicitudLiberacion() {
        return solicitudLiberacion;
    }

    public void setSolicitudLiberacion(BigDecimal solicitudLiberacion) {
        this.solicitudLiberacion = solicitudLiberacion;
    }

    public BigDecimal getProveedorCesionario() {
        return proveedorCesionario;
    }

    public void setProveedorCesionario(BigDecimal proveedorCesionario) {
        this.proveedorCesionario = proveedorCesionario;
    }

    public BigDecimal getCentralOrigen() {
        return centralOrigen;
    }

    public void setCentralOrigen(BigDecimal centralOrigen) {
        this.centralOrigen = centralOrigen;
    }

    public BigDecimal getCentralDestino() {
        return centralDestino;
    }

    public void setCentralDestino(BigDecimal centralDestino) {
        this.centralDestino = centralDestino;
    }

    public BigDecimal getIdNir() {
        return idNir;
    }

    public void setIdNir(BigDecimal idNir) {
        this.idNir = idNir;
    }

    public BigDecimal getSna() {
        return sna;
    }

    public void setSna(BigDecimal sna) {
        this.sna = sna;
    }

    public char getTipoRed() {
        return tipoRed;
    }

    public void setTipoRed(char tipoRed) {
        this.tipoRed = tipoRed;
    }

    public TipoModalidad getTipoModalidad() {
        return tipoModalidad;
    }

    public void setTipoModalidad(TipoModalidad tipoModalidad) {
        this.tipoModalidad = tipoModalidad;
    }

    public char getEstado() {
        return estado;
    }

    public void setEstado(char estado) {
        this.estado = estado;
    }

    public String getNumFinal() {
        return numFinal;
    }

    public void setNumFinal(String numFinal) {
        this.numFinal = numFinal;
    }

    public String getNumInicio() {
        return numInicio;
    }

    public void setNumInicio(String numInicio) {
        this.numInicio = numInicio;
    }

    public String getPoblacion() {
        return poblacion;
    }

    public void setPoblacion(String poblacion) {
        this.poblacion = poblacion;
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

    public int getCdgNir() {
        return cdgNir;
    }

    public void setCdgNir(int cdgNir) {
        this.cdgNir = cdgNir;
    }

    public BigDecimal getIdAbn() {
        return idAbn;
    }

    public void setIdAbn(BigDecimal idAbn) {
        this.idAbn = idAbn;
    }

    public BigDecimal getIdoPnn() {
        return idoPnn;
    }

    public void setIdoPnn(BigDecimal idoPnn) {
        this.idoPnn = idoPnn;
    }

    public BigDecimal getIdaPnn() {
        return idaPnn;
    }

    public void setIdaPnn(BigDecimal idaPnn) {
        this.idaPnn = idaPnn;
    }

    public BigDecimal getConsecutivoAsignacion() {
        return consecutivoAsignacion;
    }

    public void setConsecutivoAsignacion(BigDecimal consecutivoAsignacion) {
        this.consecutivoAsignacion = consecutivoAsignacion;
    }

    public BigDecimal getProveedorArrendatario() {
        return proveedorArrendatario;
    }

    public void setProveedorArrendatario(BigDecimal proveedorArrendatario) {
        this.proveedorArrendatario = proveedorArrendatario;
    }

    public BigDecimal getProveedorConcesionario() {
        return proveedorConcesionario;
    }

    public void setProveedorConcesionario(BigDecimal proveedorConcesionario) {
        this.proveedorConcesionario = proveedorConcesionario;
    }

    public String getFraccionamientoRango() {
        return fraccionamientoRango;
    }

    public void setFraccionamientoRango(String fraccionamientoRango) {
        this.fraccionamientoRango = fraccionamientoRango;
    }

    public String getNumOficioRango() {
        return numOficioRango;
    }

    public void setNumOficioRango(String numOficioRango) {
        this.numOficioRango = numOficioRango;
    }

    public BigDecimal getIdSerieInicial() {
        return idSerieInicial;
    }

    public void setIdSerieInicial(BigDecimal idSerieInicial) {
        this.idSerieInicial = idSerieInicial;
    }

    public Region getIdRegion() {
        return idRegion;
    }

    public void setIdRegion(Region idRegion) {
        this.idRegion = idRegion;
    }

    public String getStrModalidad() {
        strModalidad = obtentipoModalidad();
        return strModalidad;
    }

    public void setStrModalidad(String strModalidad) {
        this.strModalidad = strModalidad;
    }

    public String getStrNoInicialCompleto() {
        strNoInicialCompleto = String.valueOf(cdgNir + "" + sna + "") + numInicio;
        return strNoInicialCompleto;
    }

    public void setStrNoInicialCompleto(String strNoInicialCompleto) {
        this.strNoInicialCompleto = strNoInicialCompleto;
    }

    public String getStrNoFinalCompleto() {
        strNoFinalCompleto = String.valueOf(cdgNir + "" + sna + "") + numFinal;
        return strNoFinalCompleto;
    }

    public void setStrNoFinalCompleto(String strNoFinalCompleto) {
        this.strNoFinalCompleto = strNoFinalCompleto;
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
        return "NgLiberacionSolicitada [id=" + id + ", solicitudLiberacion=" + solicitudLiberacion
                + ", proveedorCesionario=" + proveedorCesionario + ", centralOrigen=" + centralOrigen
                + ", centralDestino=" + centralDestino + ", idNir=" + idNir + ", sna=" + sna + ", tipoRed=" + tipoRed
                + ", tipoModalidad=" + tipoModalidad + ", estado=" + estado + ", numFinal=" + numFinal + ", numInicio="
                + numInicio + ", poblacion=" + poblacion + ", fechaLiberacion=" + fechaLiberacion + ", fechaAsignacion="
                + fechaAsignacion + ", cdgNir=" + cdgNir + ", idAbn=" + idAbn + ", idoPnn=" + idoPnn + ", idaPnn="
                + idaPnn + ", consecutivoAsignacion=" + consecutivoAsignacion + ", proveedorArrendatario="
                + proveedorArrendatario + ", proveedorConcesionario=" + proveedorConcesionario
                + ", fraccionamientoRango=" + fraccionamientoRango + ", numOficioRango=" + numOficioRango
                + ", idSerieInicial=" + idSerieInicial + ", idRegion=" + idRegion + "]";
    }

}
