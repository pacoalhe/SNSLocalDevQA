package mx.ift.sns.modelo.cauto;

import java.io.Serializable;
import java.math.BigDecimal;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.SequenceGenerator;
import javax.persistence.Table;

@Entity
@Table(name = "CAT_PST")
@SequenceGenerator(name = "SEQ_ID_PROVEEDOR", sequenceName = "SEQ_ID_PROVEEDOR", allocationSize = 1)
public class ProveedorEntity implements Serializable {

    /**
     * 
     */
    private static final long serialVersionUID = 1L;

    /** Identificador. */
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "SEQ_ID_PROVEEDOR")
    @Column(name = "ID_PST", unique = true, nullable = false)
    private BigDecimal id;

    /** Nombre. */
    @Column(name = "NOMBRE", nullable = false, length = 100)
    private String nombre;

    /** Nombre abreviado. */
    @Column(name = "NOMBRE_CORTO", length = 35)
    private String nombreCorto;

    /** Relación: Muchos proveedores pueden tener el mismo estatus. */
    // @ManyToOne
    // @JoinColumn(name = "ID_ESTATUS", nullable = false)
    @Column(name = "ID_ESTATUS", nullable = false)
    private char estatus;

    public BigDecimal getId() {
        return id;
    }

    public void setId(BigDecimal id) {
        this.id = id;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getNombreCorto() {
        return nombreCorto;
    }

    public void setNombreCorto(String nombreCorto) {
        this.nombreCorto = nombreCorto;
    }

    public char getEstatus() {
        return estatus;
    }

    public void setEstatus(char estatus) {
        this.estatus = estatus;
    }

    @Override
    public boolean equals(Object other) {
        return (other instanceof ProveedorEntity) && (id != null)
                ? id.intValue() == ((ProveedorEntity) other).getId().intValue()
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
        builder.append(nombre);
        builder.append(" - ");
        builder.append(nombreCorto);
        return builder.toString();
    }
}
