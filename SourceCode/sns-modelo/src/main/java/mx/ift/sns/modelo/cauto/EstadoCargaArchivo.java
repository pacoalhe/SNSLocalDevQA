package mx.ift.sns.modelo.cauto;

import java.io.Serializable;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.Table;

import org.eclipse.persistence.annotations.ReadOnly;

/**
 * Estado de una carga de archivos.
 */
@Entity
@Table(name = "CAT_ESTATUS_CARGA")
@ReadOnly
public class EstadoCargaArchivo implements Serializable {

    /** Serialización. */
    private static final long serialVersionUID = 1L;

    /** Solicitud iniciada. */
    public static final Integer SOLICITUD_INICIADA = 1;

    /** Solicitud en tramite. */
    public static final Integer SOLICITUD_EN_TRAMITE = 2;

    /** Solicitud con errores. */
    public static final Integer SOLICITUD_CON_ERRORES = 3;

    /** Solicitud cancelada. */
    public static final Integer SOLICITUD_CANCELADA = 4;

    /** Solicitud iniciada. */
    public static final String SOLICITUD_INICIADA_STR = "Cargada";

    /** Solicitud en tramite. */
    public static final String SOLICITUD_EN_TRAMITE_STR = "En trámite";

    /** Solicitud con errores. */
    public static final String SOLICITUD_CON_ERRORES_STR = "Con errores";

    /** Solicitud cancelada. */
    public static final String SOLICITUD_CANCELADA_STR = "Cancelada";

    /** Identificador de estatus. */
    @Id
    @Column(name = "ID_ESTATUS_CARGA", unique = true, nullable = false)
    private Integer id;

    /** Descripción de tipo. */
    @Column(name = "ESTATUS", length = 50)
    private String estatus;

    /** Constructor, por defecto vacío. */
    public EstadoCargaArchivo() {
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getEstatus() {
        return estatus;
    }

    public void setEstatus(String estatus) {
        this.estatus = estatus;
    }

    @Override
    public boolean equals(Object other) {
        return (other instanceof EstadoCargaArchivo) && (id != null)
                ? id.equals(((EstadoCargaArchivo) other).id)
                : (other == this);
    }

    @Override
    public int hashCode() {
        return (id != null)
                ? (this.getClass().hashCode() + id.hashCode())
                : super.hashCode();
    }

    @Override
    public String toString() {
        StringBuilder builder = new StringBuilder();
        builder.append(id);
        builder.append(" - ");
        builder.append(estatus);
        return builder.toString();
    }
}
