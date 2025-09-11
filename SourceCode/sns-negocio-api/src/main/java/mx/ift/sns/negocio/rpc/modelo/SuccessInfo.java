package mx.ift.sns.negocio.rpc.modelo;

import java.io.Serializable;
import java.util.ArrayList;

/**
 * Información exitosa.
 */
public class SuccessInfo implements Serializable{

	/**
	 * 
	 */
	private static final long serialVersionUID = -4099612671455216994L;
	
	/** Concesion localizada */
	private ArrayList<Concesion> Concesion;

	public ArrayList<Concesion> getConcesion() {
		return Concesion;
	}

	public void setConcesion(ArrayList<Concesion> Concesion) {
		this.Concesion = Concesion;
	}
	
}
