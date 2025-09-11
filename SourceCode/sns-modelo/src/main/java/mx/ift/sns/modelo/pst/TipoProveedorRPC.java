package mx.ift.sns.modelo.pst;

import java.io.Serializable;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.NamedQuery;
import javax.persistence.Table;

import org.eclipse.persistence.annotations.ReadOnly;

/**
 * Representa un Tipo de Proveedor de Servicios de Telecomunicación.
 */
@Entity
@Table(name = "CAT_TIPO_PST_RPC")
@ReadOnly
@NamedQuery(name = "TipoProveedorRPC.findAll", query = "SELECT t FROM TipoProveedorRPC t")
public class TipoProveedorRPC implements Serializable {

    /** Serialización. */
    private static final long serialVersionUID = 1L;

    /** Proveedor Concesionario de Uso Comercial. */
    public static final String CONCESIONARIO_USO_COMERCIAL = "C";

    /** Representante Comercializadora. */
    public static final String CONCESIONARIO_RED_PUBLICA = "R";

    /** Representante Permisonario. */
    public static final String 	PERMISONARIO = "O";
    
    /** Proveedor Autorizado. */
    public static final String AUTORIZADO = "U";

    /** Representante Concesionario de Uso Público. */
    public static final String CONCESIONARIO_USO_PUBLICO = "P";

    /** Representante Concesionario de Uso Social. */
    public static final String CONCESIONARIO_USO_SOCIAL = "S";

    /** Identificador interno. */
    @Id
    @Column(name = "ID_TIPO_PST_RPC", length = 1, insertable = false)
    private String cdgPstRpc;

    /** Descripción del tipo. */
    @Column(name = "TIPO", length = 50)
    private String tipo;
    
    /** Descripción del USO. */
    @Column(name = "USO", length = 50)
    private String uso;
    
    /** Descripción del tipo de concesión. */
    @Column(name = "TIPO_CONCESION", length = 50)
    private String tipoConcesion;
    
    /** Descripción del tipo de PST en el SNS. */
    @ManyToOne
    @JoinColumn(name = "ID_TIPO_PST", nullable = false)
    private TipoProveedor tipoProveedor;

    /** Constructor, por defecto vacío. */
    public TipoProveedorRPC() {
    }

    /**
     * Código de tipo.
     * @return String
     */
    public String getCdgPstRpc() {
        return this.cdgPstRpc;
    }

    /**
     * Código de tipo.
     * @param cdg String
     */
    public void setCdgPstRpc(String cdgPstRpc) {
        this.cdgPstRpc = cdgPstRpc;
    }

    /**
     * Descripción de tipo.
     * @return String
     */
    public String getTipo() {
        return this.tipo;
    }

    /**
     * Descripción de tipo.
     * @param tipo String
     */
    public void setTipo(String tipo) {
        this.tipo = tipo;
    }
    
    /**
     * Descripción de uso.
     * @return String
     */
    public String getUso() {
        return this.uso;
    }

    /**
     * Descripción de uso.
     * @param uso String
     */
    public void setUso(String uso) {
        this.uso = uso;
    }
    
    /**
     * Descripción de tipo de concesion.
     * @return String
     */
    public String getTipoConcesion() {
        return this.tipoConcesion;
    }

    /**
     * Descripción de tipo de concesion.
     * @param tipoConcesion String
     */
    public void setTipoConcesion(String tipoConcesion) {
        this.tipoConcesion = tipoConcesion;
    }
    
    /**
     * Tipo de Proveedor de servicios.
     * @return TipoProveedor
     */
    public TipoProveedor getTipoProveedor() {
        return tipoProveedor;
    }

    /**
     * Tipo de Proveedor de servicios.
     * @param tipoProveedor TipoProveedor
     */
    public void setTipoProveedor(TipoProveedor tipoProveedor) {
        this.tipoProveedor = tipoProveedor;
    }

    @Override
    public String toString() {
        return new String(cdgPstRpc + " - " + tipo + " - " + uso + " - " + tipoConcesion);
    }

    @Override
    public boolean equals(Object other) {
        return (other instanceof TipoProveedorRPC) && (cdgPstRpc != null)
                ? cdgPstRpc.equals(((TipoProveedorRPC) other).cdgPstRpc)
                : (other == this);
    }

    @Override
    public int hashCode() {
        return (cdgPstRpc != null)
                ? (this.getClass().hashCode() + cdgPstRpc.hashCode())
                : super.hashCode();
    }
}
