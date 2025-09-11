package mx.ift.sns.modelo.solicitud;

import java.io.Serializable;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.NamedQuery;
import javax.persistence.Table;

import org.eclipse.persistence.annotations.ReadOnly;

/**
 * Representación de un tipo de numeración
 * @author MAVO
 *
 */
@Entity
@Table(name = "CAT_TIPO_NUMERACION_SOL")
@ReadOnly
@NamedQuery(name = "TipoNumeracionSol.findAll", query = "SELECT t FROM TipoNumeracionSol t")
public class TipoNumeracionSol implements Serializable {

	/** Serializacion. */
	private static final long serialVersionUID = 5149816674178923469L;
	
    /** Solicitudes de numeración nacional */
    public static final String NACIONAL = "NN";
    
    /** Solicitudes de numeración  no Geográfica por Bloque */
    public static final String NNGBLOQUE = "NNGB";
    
    /** Solicitudes de numeración  no Geográfica por Específica */
    public static final String NNGESPECIFICA = "NNGE";
    
	 /** Identificador. **/
    @Id
    @Column(name = "ID_TIPO_NUMERACION", unique = true, nullable = false, length = 4)
    private String idTipoNumeracion;

    /** Descripción del tipo. */
    @Column(name = "TIPO_NUMERACION", nullable = false, length = 40)
    private String tipoNumeracion;
    
	public TipoNumeracionSol() {
		// TODO Auto-generated constructor stub
	}

	/**Metodo que permite obtener el valor
	 * @return  idTipoNumeracion
	 */
	public String getIdTipoNumeracion() {
		return idTipoNumeracion;
	}

	/**Método que permite agregar el valor
	 * @param idTipoNumeracion the idTipoNumeracion to set
	 */
	public void setIdTipoNumeracion(String idTipoNumeracion) {
		this.idTipoNumeracion = idTipoNumeracion;
	}

	/**Metodo que permite obtener el valor
	 * @return  tipoNumeracion
	 */
	public String getTipoNumeracion() {
		return tipoNumeracion;
	}

	/**Método que permite agregar el valor
	 * @param tipoNumeracion the tipoNumeracion to set
	 */
	public void setTipoNumeracion(String tipoNumeracion) {
		this.tipoNumeracion = tipoNumeracion;
	}

	
}
