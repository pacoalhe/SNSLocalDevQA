package mx.ift.sns.modelo.cidn;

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
@Table(name = "CAT_TIPO_CODIGO")
@SequenceGenerator(name = "SEQ_ID_TIPO_CODIGO", sequenceName = "SEQ_ID_TIPO_CODIGO", allocationSize = 1)
public class CatalogoTipoCodigo implements Serializable {

    /** Serial UID. */
    private static final long serialVersionUID = 1L;

    /** Identificador IDO. */
    public static final Integer IDO_ID = 1;

    /** Identificador IDO. */
    public static final String IDO_STR = "IDO";

    /** Identificador IDA. */
    public static final Integer IDA_ID = 2;

    /** Identificador IDA. */
    public static final String IDA_STR = "IDA";

    /** Identificador IDD. */
    public static final Integer IDD_ID = 3;

    /** Identificador ABC. */
    public static final Integer ABC_ID = 4;
    /** Identificador BCD. */
    public static final String BCD_STR = "IDO/IDD (Antes BCD)";
    /** Cadena Vigente. */

    /** Id. */
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "SEQ_ID_TIPO_CODIGO")
    @Column(name = "ID_TIPO_CODIGO", unique = true, nullable = false)
    private BigDecimal id;

    @Column(name = "TIPO_CODIGO")
    private String tipoCodigo;

    public CatalogoTipoCodigo() {
        // TODO Auto-generated constructor stub
    }

    public BigDecimal getId() {
        return id;
    }

    public void setId(BigDecimal id) {
        this.id = id;
    }

    public String getTipoCodigo() {
        return tipoCodigo;
    }

    public void setTipoCodigo(String tipoCodigo) {
        this.tipoCodigo = tipoCodigo;
    }

    @Override
    public String toString() {
        StringBuilder builder = new StringBuilder();
        builder.append(id);
        builder.append(" - ");
        builder.append(tipoCodigo);
        return builder.toString();
    }
}
