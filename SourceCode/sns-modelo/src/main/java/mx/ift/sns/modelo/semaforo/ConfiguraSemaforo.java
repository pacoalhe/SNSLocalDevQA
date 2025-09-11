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
import javax.persistence.ManyToOne;
import javax.persistence.NamedQuery;
import javax.persistence.OneToOne;
import javax.persistence.SequenceGenerator;
import javax.persistence.Table;

import mx.ift.sns.modelo.solicitud.TipoSolicitud;

/**
 * Entidad de Catalogo de Configuracion del Semaforo.
 */
@Entity
@Table(name = "CAT_CONF_SEMAFORO")
@SequenceGenerator(name = "SEQ_ID_CONF_SEMAFORO", sequenceName = "SEQ_ID_CONF_SEMAFORO", allocationSize = 1)
@NamedQuery(name = "ConfiguraSemaforo.findAll", query = "SELECT se FROM ConfiguraSemaforo se")
public class ConfiguraSemaforo implements Serializable {

    /** Serialización. */
    private static final long serialVersionUID = 1L;

    /** Identificador. */
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "SEQ_ID_CONF_SEMAFORO")
    @Column(name = "ID_CONF_SEMAFORO", unique = true, nullable = false)
    private BigDecimal semaforoId;

    /** Dias Limite de Prevencion. */
    @Column(name = "DIAS_LIMITE_PREVENCION", length = 2)
    private Integer diasLimitePrevencion;

    /** Dias Limite de Desahogo. */
    @Column(name = "DIAS_LIMITE_DESAHOGO", length = 2)
    private Integer diasLimiteDesahogo;

    /** Dias Limite de Prorroga. */
    @Column(name = "DIAS_LIMITE_PRORROGA", length = 2)
    private Integer diasLimiteProrroga;

    /** Dias Limite de Respuesta. */
    @Column(name = "DIAS_LIMITE_RESPUESTA", length = 2)
    private Integer diasLimiteRespuesta;

    /** Dias Limite de Entrega. */
    @Column(name = "DIAS_LIMITE_ENTREGA", length = 2)
    private Integer diasLimiteEntrega;

    /** Indica si el Semaforo Habilitado. */
    @Column(name = "HABILITADO", length = 1)
    private String habilitado;

    /** Relacion a un Tipo de Tramite. */
    @ManyToOne
    @JoinColumn(name = "ID_TIPO_SOLICITUD", nullable = false)
    private TipoSolicitud tipoSolicitud;

    /** Relacion bidireccional con Calculo de Semaforo. */
    // @OneToOne(mappedBy = "configuraSemaforo", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @OneToOne(mappedBy = "configuraSemaforo", cascade = CascadeType.PERSIST)
    private CalculoDiasSemaforo calculoDiasSemaforo;

    /**
     * Default Constructor.
     */
    public ConfiguraSemaforo() {
    }

    public BigDecimal getSemaforoId() {
        return semaforoId;
    }

    public void setSemaforoId(BigDecimal semaforoId) {
        this.semaforoId = semaforoId;
    }

    public Integer getDiasLimitePrevencion() {
        return diasLimitePrevencion;
    }

    public void setDiasLimitePrevencion(Integer diasLimitePrevencion) {
        this.diasLimitePrevencion = diasLimitePrevencion;
    }

    public Integer getDiasLimiteDesahogo() {
        return diasLimiteDesahogo;
    }

    public void setDiasLimiteDesahogo(Integer diasLimiteDesahogo) {
        this.diasLimiteDesahogo = diasLimiteDesahogo;
    }

    public Integer getDiasLimiteProrroga() {
        return diasLimiteProrroga;
    }

    public void setDiasLimiteProrroga(Integer diasLimiteProrroga) {
        this.diasLimiteProrroga = diasLimiteProrroga;
    }

    public Integer getDiasLimiteRespuesta() {
        return diasLimiteRespuesta;
    }

    public void setDiasLimiteRespuesta(Integer diasLimiteRespuesta) {
        this.diasLimiteRespuesta = diasLimiteRespuesta;
    }

    public Integer getDiasLimiteEntrega() {
        return diasLimiteEntrega;
    }

    public void setDiasLimiteEntrega(Integer diasLimiteEntrega) {
        this.diasLimiteEntrega = diasLimiteEntrega;
    }

    public String getHabilitado() {
        return habilitado;
    }

    public void setHabilitado(String habilitado) {
        this.habilitado = habilitado;
    }

    public TipoSolicitud getTipoSolicitud() {
        return tipoSolicitud;
    }

    public void setTipoSolicitud(TipoSolicitud tipoSolicitud) {
        this.tipoSolicitud = tipoSolicitud;
    }

    public CalculoDiasSemaforo getCalculoDiasSemaforo() {
        return calculoDiasSemaforo;
    }

    public void setCalculoDiasSemaforo(CalculoDiasSemaforo calculoDiasSemaforo) {
        this.calculoDiasSemaforo = calculoDiasSemaforo;
    }

}
