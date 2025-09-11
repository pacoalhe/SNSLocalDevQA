package mx.ift.sns.modelo.cauto;

import java.io.Serializable;
import java.math.BigDecimal;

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
import javax.persistence.Transient;

import org.apache.commons.lang3.StringUtils;

import mx.ift.sns.modelo.ot.Region;
import mx.ift.sns.modelo.pst.TipoModalidad;
import mx.ift.sns.modelo.solicitud.Solicitud;

@Entity
@Table(name = "NG_CESION_SOLICITADA")
@SequenceGenerator(name = "SEQ_ID_CESION", sequenceName = "SEQ_ID_CESION", allocationSize = 1)
public class NgCesionSolicitada implements Serializable {

    /**
     * 
     */
    private static final long serialVersionUID = 1L;

    /** Identificador. */
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "SEQ_ID_CESION")
    @Column(name = "ID_NG_CESION_SOLICITADA", unique = true, nullable = false)
    private BigDecimal id;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "ID_SOL", nullable = false)
    private Solicitud solicitud;

    /** Índice de final de la numeración. */
    @Column(name = "NUM_FINAL", length = 4)
    private String numFinal;

    /** Índice de inicio de la numeración. */
    @Column(name = "NUM_INICIO", length = 4)
    private String numInicio;

    @ManyToOne
    @JoinColumn(name = "ID_REGION", nullable = true)
    private Region idRegion;

    /** Tipo modalidad. */
    @ManyToOne
    @JoinColumn(name = "ID_TIPO_MODALIDAD", nullable = true)
    private TipoModalidad tipoModalidad;

    /** Tipo de red. */
    @Column(name = "ID_TIPO_RED", nullable = false, length = 1)
    private char tipoRed;

    /** Código de NIR. */
    @Column(name = "CDG_NIR", nullable = true, length = 3)
    private int cdgNir;

    /** Identificador de la Serie. */
    @Column(name = "ID_SERIE", nullable = false, length = 5)
    private BigDecimal sna;

    @Transient
    private String strModalidad;

    @Transient
    private String strNoInicialCompleto;

    @Transient
    private String strNoFinalCompleto;

    public NgCesionSolicitada() {
        // TODO Auto-generated constructor stub
    }

    // GETTERS Y SETTERS
    public BigDecimal getId() {
        return id;
    }

    public void setId(BigDecimal id) {
        this.id = id;
    }

    public Solicitud getSolicitud() {
        return solicitud;
    }

    public void setSolicitud(Solicitud solicitud) {
        this.solicitud = solicitud;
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

    public int getCdgNir() {
        return cdgNir;
    }

    public void setCdgNir(int cdgNir) {
        this.cdgNir = cdgNir;
    }

    public BigDecimal getSna() {
        return sna;
    }

    public void setSna(BigDecimal sna) {
        this.sna = sna;
    }

    public String getStrNoInicialCompleto() {
        strNoInicialCompleto = formatNIRSNA(cdgNir + "" , sna + "") + numInicio;
        return strNoInicialCompleto;
    }

    public void setStrNoInicialCompleto(String strNoInicialCompleto) {
        this.strNoInicialCompleto = strNoInicialCompleto;
    }

    public String getStrNoFinalCompleto() {
        strNoFinalCompleto = formatNIRSNA(cdgNir + "" , sna + "") + numFinal;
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
        return "NgCesionSolicitada [id=" + id + ", solicitud=" + solicitud
                + ", tipoRed=" + tipoRed + ", tipoModalidad=" + tipoModalidad + ", idRegion=" + idRegion + "]";
    }
    
    private static String formatNIRSNA(String cdgNir,String sna) {
    	if(cdgNir.length()+sna.length()==6) {
    		return cdgNir.concat(sna);
    	}
    	int pos= 6-cdgNir.length();
    	String snaFormat= StringUtils.leftPad(sna, pos,'0');
    	return cdgNir.concat(snaFormat);
    }
    

}
