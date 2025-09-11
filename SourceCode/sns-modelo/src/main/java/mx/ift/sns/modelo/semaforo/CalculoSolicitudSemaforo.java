package mx.ift.sns.modelo.semaforo;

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
import javax.persistence.NamedQuery;
import javax.persistence.OneToOne;
import javax.persistence.SequenceGenerator;
import javax.persistence.Table;
import javax.persistence.Temporal;
import javax.persistence.TemporalType;

import org.apache.commons.lang3.StringUtils;

import mx.ift.sns.modelo.solicitud.Solicitud;

/**
 * Entidad de calculo por cada Solicitud y por cada Proceso de calculo de dias de configuracion.
 */
@Entity
@Table(name = "PROC_CALCULO_SOLICITUD_SEMAFORO")
@SequenceGenerator(name = "SEQ_ID_PROC_CALCULO_SEMAFORO", sequenceName = "SEQ_ID_PROC_CALCULO_SEMAFORO", allocationSize = 1)
@NamedQuery(name = "CalculoSolicitudSemaforo.findAll", query = "SELECT cal FROM CalculoSolicitudSemaforo cal")
public class CalculoSolicitudSemaforo implements Serializable {

	/** Serialización. */
	private static final long serialVersionUID = 3634914971917461073L;

    /** Valores de los colores que se guardan en el campo COLOR */
    private static final String VALOR_COLOR_SEMAFORO_VERDE = "V";
    private static final String VALOR_COLOR_SEMAFORO_ROJO = "R";
    private static final String VALOR_COLOR_SEMAFORO_AMARILLO = "A";

    /** Valores ruta imagenes para colores */
    private static final String RUTA_IMAGEN_SEMAFORO_VERDE = "/img/circulo_verde.png";
    private static final String RUTA_IMAGEN_SEMAFORO_ROJO = "/img/circulo_rojo.png";
    private static final String RUTA_IMAGEN_SEMAFORO_AMARILLO = "/img/circulo_amarillo.png";
    
    /** Identificador. */
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "SEQ_ID_PROC_CALCULO_SEMAFORO")
    @Column(name = "ID_PROC_CALCULO_SEMAFORO", unique = true, nullable = false)
    private BigDecimal calculoSolicitudId;

    /** Indica el color del progreso de variacion de la fecha. */
    @Column(name = "COLOR", length = 1)
    private String bandColor;

    /** Indica el total de dias configurados de los estados. */
    @Column(name = "TOTAL_DIAS_CONFIG_TEMP")
    private Integer diasConfiguradosTemp;

    /** Indica el porcentaje de variacion. */
    @Column(name = "PORCENTAJE_TEMP")
    private Integer porcentajeTemp;

    /** Fecha temp configurada, partiendo de la fecha solicitud sin calculo de dias inhabiles y sin fines de semana. */
    @Temporal(TemporalType.DATE)
    @Column(name = "FECHA_CONFIGURADA_TEMP")
    private Date fechaConfiguradaTemp;

    /** Fecha Final configurada, resultante del calculo de dias inhabiles y fines de semana. */
    @Temporal(TemporalType.DATE)
    @Column(name = "FECHA_CONFIG_FINAL")
    private Date fechaFinalConfigurada;

    /** Relacion a CalculoDiasSemaforo. */
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "ID_CALCULO_DIAS", nullable = false)
    private CalculoDiasSemaforo calculoDiasSemaforo;

    /** Relacion a Solicitud. */
    @OneToOne
    @JoinColumn(name = "ID_SOL_SOLICITUD", nullable = false)
    private Solicitud solicitud;
    
    public BigDecimal getCalculoSolicitudId() {
        return calculoSolicitudId;
    }

    public void setCalculoSolicitudId(BigDecimal calculoSolicitudId) {
        this.calculoSolicitudId = calculoSolicitudId;
    }

    public String getBandColor() {
        return bandColor;
    }

    public void setBandColor(String bandColor) {
        this.bandColor = bandColor;
    }

    public Integer getDiasConfiguradosTemp() {
        return diasConfiguradosTemp;
    }

    public void setDiasConfiguradosTemp(Integer diasConfiguradosTemp) {
        this.diasConfiguradosTemp = diasConfiguradosTemp;
    }

    public Integer getPorcentajeTemp() {
        return porcentajeTemp;
    }

    public void setPorcentajeTemp(Integer porcentajeTemp) {
        this.porcentajeTemp = porcentajeTemp;
    }

    public Date getFechaFinalConfigurada() {
        return fechaFinalConfigurada;
    }

    public Date getFechaConfiguradaTemp() {
        return fechaConfiguradaTemp;
    }

    public void setFechaConfiguradaTemp(Date fechaConfiguradaTemp) {
        this.fechaConfiguradaTemp = fechaConfiguradaTemp;
    }

    public void setFechaFinalConfigurada(Date fechaFinalConfigurada) {
        this.fechaFinalConfigurada = fechaFinalConfigurada;
    }

    public CalculoDiasSemaforo getCalculoDiasSemaforo() {
        return calculoDiasSemaforo;
    }

    public void setCalculoDiasSemaforo(CalculoDiasSemaforo calculoDiasSemaforo) {
        this.calculoDiasSemaforo = calculoDiasSemaforo;
    }

    public Solicitud getSolicitud() {
        return solicitud;
    }

    public void setSolicitud(Solicitud solictud) {
        this.solicitud = solictud;
    }

    /**
     * Método para obtener la ruta de la imagen dependiendo del color del semáforo
     * 
     * @return String: Cadena que contiene la ruta de la imagen
     * @author Roberto Shirásago Domínguez
     */
	public String getRutaImagenBandColor() {

		if (StringUtils.isEmpty(this.bandColor)) {
			return null;
		}

		if (this.bandColor.equalsIgnoreCase(VALOR_COLOR_SEMAFORO_VERDE)) {
			return RUTA_IMAGEN_SEMAFORO_VERDE;
		} else if (this.bandColor.equalsIgnoreCase(VALOR_COLOR_SEMAFORO_AMARILLO)) {
			return RUTA_IMAGEN_SEMAFORO_AMARILLO;
		} else if (this.bandColor.equalsIgnoreCase(VALOR_COLOR_SEMAFORO_ROJO)) {
			return RUTA_IMAGEN_SEMAFORO_ROJO;
		}

		return null;
	}

}
