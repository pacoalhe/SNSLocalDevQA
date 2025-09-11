package mx.ift.sns.modelo.solicitud;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Objects;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.NamedQuery;
import javax.persistence.Table;

import org.eclipse.persistence.annotations.ReadOnly;

@Entity
@Table(name = "CAT_CLASIFICACION_ARCHIVISTICA")
@NamedQuery(name = "ClasificacionArchivistica.findAll", query = "SELECT e FROM ClasificacionArchivistica e")
@ReadOnly
public class ClasificacionArchivistica implements Serializable {
	
	/**ASIGNACIÓN DE NUMERACIÓN NO GEOGRÁFICA POR BLOQUE**/
	public static final BigDecimal ASIGNACION_NNG_BLOQUE = new BigDecimal(12);
	/**ASIGNACIÓN DE NÚMEROS NO GEOGRÁFICOS ESPECÍFICOS**/
	public static final BigDecimal ASIGNACION_NNG_ESPECIFICA = new BigDecimal(13);
	/**PROCEDIMIENTO DE DEVOLUCIÓN DE CÓDIGOS DE RED MÓVIL**/
	public static final BigDecimal LIBERACION_MNC = new BigDecimal(26);
	/**PROCEDIMIENTO DE DEVOLUCIÓN DE CÓDIGOS DE IDENTIFICACIÓN DE PROVEEDORES DE SERVICIOS DE TELECOMUNICACIONES**/
	public static final BigDecimal INTEGRACION_CIR_IDO = new BigDecimal(22);
	/**PROCEDIMIENTO DE INTEGRACIÓN DE CÓDIGOS DE IDENTIFICACIÓN DE RED (IDO/IDD)**/
	public static final BigDecimal INTEGRACION_CIR_IDO_NN = new BigDecimal(21);
    /**PROCEDIMIENTO DE ASIGNACIÓN DE NÚMEROS NACIONALES**/
    public static final BigDecimal ASIGNACION_NN = new BigDecimal(7);
    /**PROCEDIMIENTO DE ASIGNACIÓN DE CÓDIGOS DE IDENTIFICACIÓN DE PROVEEDORES DE SERVICIOS DE TELECOMUNICACIONES**/
    public static final BigDecimal ASIGNACION_CIP = new BigDecimal(19);
	
    /** Serialización. */
    private static final long serialVersionUID = 1L;

    /** Identificador de clasificación. */
    @Id
    @Column(name = "ID_CLASIFICACION_ARCHIVISTICA", insertable = false)
    private BigDecimal id;

    /** Clasificación. */
    @Column(name = "CLASIFICACION_ARCHIVISTICA", nullable = false, length = 15)
    private String clasificacion;

    /** Descripción. */
    @Column(name = "TRAMITE", nullable = false, length = 300)
    private String tramite;

    /** Clave del Tramite. */
    @Column(name = "CLAVE_TRAMITE", nullable = true)
    private String claveTramite;

    /** Constructor, por defecto vacío. */
    public ClasificacionArchivistica() {
    }

    /**
     * Identificador interno de Clasificacion.
     * @return BigDecimal
     */
    public BigDecimal getId() {
        return this.id;
    }

    /**
     * Identificador interno de Clasificacion.
     * @param id BigDecimal
     */
    public void setId(BigDecimal id) {
        this.id = id;
    }

    /**
     * Descripción de clasificacion.
     * @return String
     */
    public String getClasificacion() {
        return this.clasificacion;
    }

    /**
     * Descripción de tipo.
     * @param clasificacion String
     */
    public void setClasificacion(String clasificacion) {
        this.clasificacion = clasificacion;
    }

    /**
     * @return the tramite
     */
    public String getTramite() {
        return tramite;
    }

    /**
     * @param tramite the tramite to set
     */
    public void setTramite(String tramite) {
        this.tramite = tramite;
    }

    /**
     * @return clave del tramite
     */
    public String getClaveTramite() {
        return claveTramite;
    }

    /**
     * @param clave del tramite
     */
    public void setClaveTramite(String claveTramite) {
        this.claveTramite = claveTramite;
    }

    @Override
    public int hashCode() {
        int hash = 3;
        hash = 53 * hash + Objects.hashCode(this.id);
        return hash;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (obj == null) {
            return false;
        }
        if (getClass() != obj.getClass()) {
            return false;
        }
        final ClasificacionArchivistica other = (ClasificacionArchivistica) obj;
        return Objects.equals(this.id, other.id);
    }

}
