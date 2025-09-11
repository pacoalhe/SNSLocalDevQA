package mx.ift.sns.modelo.cauto;

import java.io.Serializable;

import javax.persistence.Column;
import javax.persistence.Embeddable;

@Embeddable
public class CargaAutoEntityPK implements Serializable {

    /** Serial UID. */
    private static final long serialVersionUID = 1L;

    /** id */
    @Column(name = "ID_ARCHIVO")
    private Integer idArchivo;

    public Integer getIdArchivo() {
        return idArchivo;
    }

    public void setIdArchivo(Integer idArchivo) {
        this.idArchivo = idArchivo;
    }

}
