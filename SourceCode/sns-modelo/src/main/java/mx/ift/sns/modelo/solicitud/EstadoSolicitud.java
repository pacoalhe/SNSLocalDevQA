package mx.ift.sns.modelo.solicitud;

import java.io.Serializable;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.NamedQuery;
import javax.persistence.Table;

import org.eclipse.persistence.annotations.ReadOnly;

/**
 * Estado de una solicitud.
 */
@Entity
@Table(name = "CAT_ESTATUS_SOLICITUD")
@ReadOnly
@NamedQuery(name = "EstadoSolicitud.findAll", query = "SELECT e FROM EstadoSolicitud e")
public class EstadoSolicitud implements Serializable {

    /** Serialización. */
    private static final long serialVersionUID = 1L;

    /** Solicitud en tramite. */
    public static final String SOLICITUD_EN_TRAMITE = "E";

    /** Solicitud en tramite. */
    public static final String SOLICITUD_EN_TRAMITE_STR = "En trámite";

    /** Solicitud terminada. */
    public static final String SOLICITUD_TERMINADA = "T";

    /** Solicitud terminada. */
    public static final String SOLICITUD_TERMINADA_STR = "Terminado";

    /** Solicitud cancelada. */
    public static final String SOLICITUD_CANCELADA = "C";

    /** Solicitud cancelada. */
    public static final String SOLICITUD_CANCELADA_STR = "Cancelado";

    /** Solicitud prevenida. */
    public static final String SOLICITUD_PREVENIDA = "P";

    /** Solicitud prevenida. */
    public static final String SOLICITUD_PREVENIDA_STR = "Prevenido";

    /** Solicitud iniciada. */
    public static final String SOLICITUD_INICIADA = "I";

    /** Solicitud iniciada. */
    public static final String SOLICITUD_INICIADA_STR = "Iniciada";

    /** Solicitud negativa. */
    public static final String SOLICITUD_NEGATIVA = "N";

    /** Solicitud negativa. */
    public static final String SOLICITUD_NEGATIVA_STR = "Negativa";

    /** Solicitud desistida. */
    public static final String SOLICITUD_DESISTIDA = "D";

    /** Solicitud desistida. */
    public static final String SOLICITUD_DESISTIDA_STR = "Desistido";

    /** Solicitud prorroga. */
    public static final String SOLICITUD_PRORROGA = "R";

    /** Solicitud prorroga. */
    public static final String SOLICITUD_PRORROGA_STR = "Con Prórroga";

    /** Solicitud desechado. */
    public static final String SOLICITUD_DESECHADO = "H";

    /** Solicitud desechado. */
    public static final String SOLICITUD_DESECHADO_STR = "Desechado";
    
    /** Solicitud con errores. */
    public static final String SOLICITUD_CON_ERRORES = "X";

    /** Solicitud con errores. */
    public static final String SOLICITUD_CON_ERRORES_STR = "Con Errores";

    public static final String SOLICITUD_PRORROGA_VENCIDA = "V";

    public static final String SOLICITUD_PRORROGA_VENCIDA_STR = "Prorr. Vencida";

    public static final String SOLICITUD_PREVENCION_NO_ATENDIDA = "B";

    public static final String SOLICITUD_PREVENCION_NO_ATENDIDA_STR = "Prev. No Atendida";
    
    /** Solicitud con errores. */
    public static final String REPORTE_EN_PROCESO = "O";

    /** Solicitud con errores. */
    public static final String REPORTE_EN_PROCESO_STR = "En proceso";
    
    /** Solicitud con errores. */
    public static final String REPORTE_ENTREGADO = "A";

    /** Solicitud con errores. */
    public static final String REPORTE_ENTREGADO_STR = "Entregado";
    
    /** Solicitud con errores. */
    public static final String REPORTE_NO_ENTREGADO = "G";

    /** Solicitud con errores. */
    public static final String REPORTE_NO_ENTREGADO_STR = "No entregado";
    
    /** Solicitud con errores. */
    public static final String REPORTE_ENTREGADO_FT = "F";

    /** Solicitud con errores. */
    public static final String REPORTE_ENTREGADO_FT_STR = "Entregado FT";
    
    /** Tipo trámite solicitud. */
    public static final String TIPO_TRAMITE_SOLICITUD = "S";
    
    /** Tipo trámite reporte. */
    public static final String TIPO_TRAMITE_REPORTE = "R";
    
    /** Tipo trámite ambos. */
    public static final String TIPO_TRAMITE_AMBOS = "A";
    
    /** Tipo trámite ambos. */
    public static final String TIPO_TRAMITE_CARGA_MASIVA = "C";

    /** Identificador de estatus. */
    @Id
    @Column(name = "ID_ESTATUS_SOLICITUD", length = 1)
    private String codigo;

    /** Descripción de tipo. */
    @Column(name = "DESCRIPCION", length = 40)
    private String descripcion;
    
    /** Identificador de tipo de trámite. */
    @Column(name = "TIPO_TRAMITE", length = 1)
    private String tipoTramite;

    /** Constructor, por defecto vacío. */
    public EstadoSolicitud() {
    }

    /**
     * Identificador de estatus.
     * @return String
     */
    public String getCodigo() {
        return codigo;
    }

    /**
     * Identificador de estatus.
     * @param codigo String
     */
    public void setCodigo(String codigo) {
        this.codigo = codigo;
    }

    /**
     * Descripción de tipo.
     * @return String
     */
    public String getDescripcion() {
        return this.descripcion;
    }

    /**
     * Descripción de tipo.
     * @param descripcion String
     */
    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public String getTipoTramite() {
		return tipoTramite;
	}

	public void setTipoTramite(String tipoTramite) {
		this.tipoTramite = tipoTramite;
	}

	@Override
    public boolean equals(Object other) {
        return (other instanceof EstadoSolicitud) && (codigo != null)
                ? codigo.equals(((EstadoSolicitud) other).codigo)
                : (other == this);
    }

    @Override
    public int hashCode() {
        return (codigo != null)
                ? (this.getClass().hashCode() + codigo.hashCode())
                : super.hashCode();
    }

}
