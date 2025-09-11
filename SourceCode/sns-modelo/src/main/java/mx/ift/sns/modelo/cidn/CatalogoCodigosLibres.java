package mx.ift.sns.modelo.cidn;

import java.io.Serializable;
import java.math.BigDecimal;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.SequenceGenerator;
import javax.persistence.Table;

@Entity
@Table(name = "CAT_CODIGOS_LIBRES")
@SequenceGenerator(name = "SEQ_ID_CODIGO_LIBRE", sequenceName = "SEQ_ID_CODIGO_LIBRE", allocationSize = 1)
public class CatalogoCodigosLibres implements Serializable {

    /** Serial UID. */
    private static final long serialVersionUID = 1L;

    /** Id. */
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "SEQ_ID_CODIGO_LIBRE")
    @Column(name = "ID_CODIGO", unique = true, nullable = false)
    private BigDecimal id;

    @Column(name = "CODIGO")
    private BigDecimal codigo;

    @ManyToOne
    @JoinColumn(name = "ID_TIPO_CODIGO", nullable = true)
    private CatalogoTipoCodigo tipoCodigo;

    public CatalogoCodigosLibres() {
        // TODO Auto-generated constructor stub
    }

    public BigDecimal getId() {
        return id;
    }

    public void setId(BigDecimal id) {
        this.id = id;
    }

    public BigDecimal getCodigo() {
        return codigo;
    }

    public void setCodigo(BigDecimal codigo) {
        this.codigo = codigo;
    }

    public CatalogoTipoCodigo getTipoCodigo() {
        return tipoCodigo;
    }

    public void setTipoCodigo(CatalogoTipoCodigo tipoCodigo) {
        this.tipoCodigo = tipoCodigo;
    }

    @Override
    public String toString() {
        StringBuilder builder = new StringBuilder();
        builder.append(id);
        builder.append(" - ");
        builder.append(codigo);
        builder.append(" - ");
        builder.append(tipoCodigo);
        return builder.toString();
    }
}
