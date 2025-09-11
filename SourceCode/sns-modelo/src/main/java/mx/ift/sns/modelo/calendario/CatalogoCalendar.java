package mx.ift.sns.modelo.calendario;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.NamedQuery;
import javax.persistence.SequenceGenerator;
import javax.persistence.Table;
import javax.persistence.Temporal;
import javax.persistence.TemporalType;

/**
 * Entidad de Catalogo de Dias a configurar del Calendario.
 */
@Entity
@Table(name = "CAT_CONF_CALENDARIO")
@SequenceGenerator(name = "SEQ_ID_CONF_CALENDARIO", sequenceName = "SEQ_ID_CONF_CALENDARIO", allocationSize = 1)
@NamedQuery(name = "CatalogoCalendar.findAll", query = "SELECT cal FROM CatalogoCalendar cal")
public class CatalogoCalendar implements Serializable {

    /** Serialización. */
    private static final long serialVersionUID = 1L;

    /** Identificador. */
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "SEQ_ID_CONF_CALENDARIO")
    @Column(name = "ID_CONF_CALENDARIO", unique = true, nullable = false)
    private BigDecimal calendarId;

    /** Año. */
    @Column(name = "ANIO", nullable = false)
    private Integer anio;

    /** Dias Inhabiles. */
    @Temporal(TemporalType.DATE)
    @Column(name = "DIA_INHABIL")
    private Date diaInhabil;

    public BigDecimal getCalendarId() {
        return calendarId;
    }

    public void setCalendarId(BigDecimal calendarId) {
        this.calendarId = calendarId;
    }

    public Integer getAnio() {
        return anio;
    }

    public void setAnio(Integer anio) {
        this.anio = anio;
    }

    public Date getDiaInhabil() {
        return diaInhabil;
    }

    public void setDiaInhabil(Date diaInhabil) {
        this.diaInhabil = diaInhabil;
    }

}
