package mx.ift.sns.modelo.semaforo;

import java.io.Serializable;
import java.math.BigDecimal;

import javax.persistence.CascadeType;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.NamedQuery;
import javax.persistence.OneToOne;
import javax.persistence.SequenceGenerator;
import javax.persistence.Table;

/**
 * Entidad de Calculo de dias del Semaforo.
 */
@Entity
@Table(name = "PROCESO_CALCULO_DIAS")
@SequenceGenerator(name = "SEQ_ID_CALCULO_DIAS", sequenceName = "SEQ_ID_CALCULO_DIAS", allocationSize = 1)
@NamedQuery(name = "CalculoDiasSemaforo.findAll", query = "SELECT cal FROM CalculoDiasSemaforo cal")
public class CalculoDiasSemaforo implements Serializable {

    /** Serialización. */
    private static final long serialVersionUID = 1L;

    /** Identificador. */
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "SEQ_ID_CALCULO_DIAS")
    @Column(name = "ID_CALCULO_DIAS", unique = true, nullable = false)
    private BigDecimal calculoId;

    /** Indica el total de dias configurados de los estados. */
    @Column(name = "TOTAL_DIAS_CONFIGURADOS")
    private Integer totalDiasConfigurados;

    /** Indica el porcentaje de base. */
    @Column(name = "PORCENTAJE")
    private Integer porcentajeAlta;

    /** Indica el porcentaje del color verde del semaforo. */
    @Column(name = "PORCENTAJE_CV")
    private Integer porcentajeColorVerde;

    /** Indica el porcentaje del color amarillo del semaforo. */
    @Column(name = "PORCENTAJE_CA")
    private Integer porcentajeColorAmarillo;

    /** Indica el porcentaje del color rojo del semaforo. */
    @Column(name = "PORCENTAJE_CR")
    private Integer porcentajeColorRojo;

    /** Relacion a ConfiguraSemaforo. */
    @OneToOne(cascade = CascadeType.ALL)
    // @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "ID_CONF_SEMAFORO", nullable = false)
    private ConfiguraSemaforo configuraSemaforo;

    public BigDecimal getCalculoId() {
        return calculoId;
    }

    public void setCalculoId(BigDecimal calculoId) {
        this.calculoId = calculoId;
    }

    public Integer getTotalDiasConfigurados() {
        return totalDiasConfigurados;
    }

    public void setTotalDiasConfigurados(Integer totalDiasConfigurados) {
        this.totalDiasConfigurados = totalDiasConfigurados;
    }

    public Integer getPorcentajeAlta() {
        return porcentajeAlta;
    }

    public void setPorcentajeAlta(Integer porcentajeAlta) {
        this.porcentajeAlta = porcentajeAlta;
    }

    public Integer getPorcentajeColorVerde() {
        return porcentajeColorVerde;
    }

    public void setPorcentajeColorVerde(Integer porcentajeColorVerde) {
        this.porcentajeColorVerde = porcentajeColorVerde;
    }

    public Integer getPorcentajeColorAmarillo() {
        return porcentajeColorAmarillo;
    }

    public void setPorcentajeColorAmarillo(Integer porcentajeColorAmarillo) {
        this.porcentajeColorAmarillo = porcentajeColorAmarillo;
    }

    public Integer getPorcentajeColorRojo() {
        return porcentajeColorRojo;
    }

    public void setPorcentajeColorRojo(Integer porcentajeColorRojo) {
        this.porcentajeColorRojo = porcentajeColorRojo;
    }

    public ConfiguraSemaforo getConfiguraSemaforo() {
        return configuraSemaforo;
    }

    public void setConfiguraSemaforo(ConfiguraSemaforo configuraSemaforo) {
        this.configuraSemaforo = configuraSemaforo;
    }

}
