package mx.ift.sns.modelo.config;

import java.io.Serializable;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.NamedQuery;
import javax.persistence.Table;

/**
 * Parámetro de configuración del Sistema.
 */
@Entity
@Table(name = "CFG_CONEXION_WS")
@NamedQuery(name = "ConexionWS.findAll", query = "SELECT c FROM ConexionWS c")
public class ConexionWS implements Serializable {

    /** Serial UID. */
    private static final long serialVersionUID = 1L;

    /** Nombre del parametro. */
    @Id
    @Column(name = "PARAMETRO")
    private String parametro;
  
    /** Valor del parametro. */
    @Column(name = "VALOR")
    private String valor;

    /**
     * Nombre del parametro.
     * @return the parametro
     */
    public String getParametro() {
        return parametro;
    }

    /**
     * Nombre del parametro.
     * @param parametro the parametro to set
     */
    public void setParametro(String parametro) {
        this.parametro = parametro;
    }

    /**
     * Valor del parametro.
     * @return the valor
     */
    public String getValor() {
        return valor;
    }

    /**
     * Valor del parametro.
     * @param valor the valor to set
     */
    public void setValor(String valor) {
        this.valor = valor;
    }
}
