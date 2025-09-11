package mx.ift.sns.web.backend.ng.asignacion.manual.analisis;

import java.math.BigDecimal;

import mx.ift.sns.modelo.cidn.CatalogoCodigosPst;

/**
 * Clase para formar la tabla de sugerencias en el analisis de la asignacion.
 */
public class SugerenciaNumeracion {

    /**
     * Numero inicial.
     */
    private BigDecimal numInicial;

    /**
     * Numero final.
     */
    private BigDecimal numFinal;
    
    /**
     * Número inicial en cadena
     */
    private String numInicialStr;

    /**
     * Número final en cadena
     */
    private String numFinalStr;
    
    /**
     * 
     */
    private String estado;
    
    /**
     * Se agrega el tipo de código que va a tener el rango
     */
    private CatalogoCodigosPst idCodigo;
    
    /**
     * Numero inicial.
     * @return numInicial
     */
    public BigDecimal getNumInicial() {
        return numInicial;
    }

    /**
     * Numero inicial.
     * @param numInicial BigDecimal
     */
    public void setNumInicial(BigDecimal numInicial) {
        this.numInicial = numInicial;
    }

    /**
     * Numero final.
     * @return numFinal
     */
    public BigDecimal getNumFinal() {
        return numFinal;
    }

    /**
     * Numero final.
     * @param numFinal BigDecimal
     */
    public void setNumFinal(BigDecimal numFinal) {
        this.numFinal = numFinal;
    }

	/**Metodo que permite obtener el valor
	 * @return  numInicialStr
	 */
	public String getNumInicialStr() {
		return numInicialStr;
	}

	/**Método que permite agregar el valor
	 * @param numInicialStr the numInicialStr to set
	 */
	public void setNumInicialStr(String numInicialStr) {
		this.numInicialStr = numInicialStr;
	}

	/**Metodo que permite obtener el valor
	 * @return  numFinalStr
	 */
	public String getNumFinalStr() {
		return numFinalStr;
	}

	/**Método que permite agregar el valor
	 * @param numFinalStr the numFinalStr to set
	 */
	public void setNumFinalStr(String numFinalStr) {
		this.numFinalStr = numFinalStr;
	}

	/**Metodo que permite obtener el valor
	 * @return  estado
	 */
	public String getEstado() {
		return estado;
	}

	/**Método que permite agregar el valor
	 * @param estado the estado to set
	 */
	public void setEstado(String estado) {
		this.estado = estado;
	}

	/**Metodo que permite obtener el valor
	 * @return  idCodigo
	 */
	public CatalogoCodigosPst getIdCodigo() {
		return idCodigo;
	}

	/**Método que permite agregar el valor
	 * @param idCodigo the idCodigo to set
	 */
	public void setIdCodigo(CatalogoCodigosPst idCodigo) {
		this.idCodigo = idCodigo;
	}

}
