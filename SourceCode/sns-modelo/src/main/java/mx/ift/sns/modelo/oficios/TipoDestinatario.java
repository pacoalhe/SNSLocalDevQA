package mx.ift.sns.modelo.oficios;

import java.io.Serializable;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.NamedQuery;
import javax.persistence.Table;
import javax.persistence.Transient;

import org.eclipse.persistence.annotations.ReadOnly;

/**
 * Representa un destinatario específico de un Oficio.
 */
@Entity
@Table(name = "CAT_TIPO_DESTINATARIO")
@ReadOnly
@NamedQuery(name = "TipoDestinatario.findAll", query = "SELECT t FROM TipoDestinatario t")
public class TipoDestinatario implements Serializable {

    /** Serialización. */
    private static final long serialVersionUID = 1L;

    /** Destinatario pst solicitante. */
    public static final String PST_SOLICITANTE = "1";

    /** Destinatario resto pst. */
    public static final String RESTO_PST = "2";

    /** Destinatario Cedula notificación. */
    public static final String CEDULA_NOTIFICACION = "3";

    /** Destinatario Acta Circustanciada. */
    public static final String ACTA_CIRCUNSTANCIADA = "4";

    /** Destinatario Entidad Gubernamental. */
    public static final String ENTIDAD_GUBERNAMENTAL = "5";

    /** Oficio de Unidad de Cumplimiento. */
    public static final String UNIDAD_CUMPLIMIENTO = "6";

    /** Oficio Aviso PST. */
    public static final String AVISO_PST = "7";

    /** Oficio Prevención. */
    public static final String PREVENCION = "8";

    /** Oficio de Negativa. */
    public static final String NEGATIVA = "9";

    /** Oficio Resolución a solicitante. */
    public static final String RESOLUCION_SOLICITANTE = "10";

    /** Oficio de Desechamiento. */
    public static final String DESECHAMIENTO = "11";

    /** Oficio Respuesta a Solicitud de Prórroga. */
    public static final String RESPUESTA_SOL_PRORROGA = "12";

    /** Oficio Respuesta a Solicitud de Desistimiento. */
    public static final String RESPUESTA_SOL_DESISTIMIENTO = "13";

    /** Oficio de Requerimiento Adicional. */
    public static final String REQUERIMIENTO = "14";

    /** Pruebas de JUnit. */
    public static final String JUNIT_TEST = "T ";

    /** Identificador interno. */
    @Id
    @Column(name = "ID_TIPO_DESTINATARIO", length = 2, insertable = false)
    private String cdg;

    /** Descripción del tipo. */
    @Column(name = "DESCRIPCION", length = 100)
    private String descripcion;

    /** Indica si el registro sirve como filtro en las pantallas de consulta del sistema*/
    @Column(name = "ES_FILTRO_BUSQUEDA", length = 1)
    private Integer esFiltroBusqueda;

    /** Descripción del Destinatario del Oficio. */
    @Transient
    private String destinatario;

    /** Constructor, por defecto vacío. */
    public TipoDestinatario() {
    }

    /**
     * Código de tipo.
     * @return String
     */
    public String getCdg() {
        return this.cdg;
    }

    /**
     * Código de tipo.
     * @param cdg String
     */
    public void setCdg(String cdg) {
        this.cdg = cdg;
    }

    /**
     * Descripción del tipo.
     * @return String
     */
    public String getDescripcion() {
        return descripcion;
    }

    /**
     * Descripción del tipo.
     * @param descripcion String
     */
    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }
    
    /**
	 * @return the esFiltroBusqueda
	 */
	public Integer getEsFiltroBusqueda() {
		return esFiltroBusqueda;
	}

	/**
	 * @param esFiltroBusqueda the esFiltroBusqueda to set
	 */
	public void setEsFiltroBusqueda(Integer esFiltroBusqueda) {
		this.esFiltroBusqueda = esFiltroBusqueda;
	}

	/**
     * Descripción del Destinatario del Oficio.
     * @return String
     */
    public String getDestinatario() {
        if (destinatario == null) {
            switch (cdg) {
            case PST_SOLICITANTE:
                destinatario = "Solicitante";
                break;

            case RESTO_PST:
                destinatario = "Resto PSTs";
                break;

            case CEDULA_NOTIFICACION:
                destinatario = "Cédula de Notificación";
                break;

            case ACTA_CIRCUNSTANCIADA:
                destinatario = "Acta Circunstanciada";
                break;

            case ENTIDAD_GUBERNAMENTAL:
                destinatario = "Entidad Gubernamental";
                break;

            case UNIDAD_CUMPLIMIENTO:
                destinatario = "Unidad de Cumplimiento";
                break;

            default:
                destinatario = "";
                break;
            }
        }
        return destinatario;
    }

    @Override
    public String toString() {
        return new String(cdg + " - " + descripcion);
    }

    @Override
    public boolean equals(Object other) {
        return (other instanceof TipoDestinatario) && (cdg != null)
                ? cdg.equals(((TipoDestinatario) other).cdg)
                : (other == this);
    }

    @Override
    public int hashCode() {
        return (cdg != null)
                ? (this.getClass().hashCode() + cdg.hashCode())
                : super.hashCode();
    }
}
