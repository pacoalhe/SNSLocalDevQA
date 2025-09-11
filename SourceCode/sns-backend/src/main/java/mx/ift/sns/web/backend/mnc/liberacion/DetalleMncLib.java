package mx.ift.sns.web.backend.mnc.liberacion;

import java.io.Serializable;

import mx.ift.sns.modelo.mnc.MNC;
import mx.ift.sns.modelo.mnc.RangoMNC;

public class DetalleMncLib implements Serializable {

   

    /**
	 * Número serial que hiace único al objeto
	 */
	private static final long serialVersionUID = 5738574520104021817L;

	/** MNC. */
    private MNC mnc;
    
    /** Rango del MNC. */
    private RangoMNC rango;
    

	/**Metodo que permite obtener el valor
	 * @return  mnc
	 */
	public MNC getMnc() {
		return mnc;
	}

	/**Método que permite agregar el valor
	 * @param mnc the mnc to set
	 */
	public void setMnc(MNC mnc) {
		this.mnc = mnc;
	}

	/**Metodo que permite obtener el valor
	 * @return  rango
	 */
	public RangoMNC getRango() {
		return rango;
	}

	/**Método que permite agregar el valor
	 * @param rango the rango to set
	 */
	public void setRango(RangoMNC rango) {
		this.rango = rango;
	}

   
	 @Override
	    public int hashCode() {
	        final int prime = 31;
	        int result = 1;
	        result = prime * result + ((mnc == null) ? 0 : mnc.hashCode());
	        return result;
	    }

	    @Override
	    public boolean equals(Object obj) {
	        if (!(obj instanceof DetalleMncLib)) {
	            return false;
	        }
	        return this.mnc.equals(((DetalleMncLib) obj).getMnc());
	    }
}

