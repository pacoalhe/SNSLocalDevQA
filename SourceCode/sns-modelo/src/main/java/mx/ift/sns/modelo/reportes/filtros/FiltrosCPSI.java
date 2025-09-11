package mx.ift.sns.modelo.reportes.filtros;

import java.io.Serializable;
import java.util.Date;

/**
 * Objeto para manejar los filtros en la pantalla para los reportes de CPSI
 * 
 * Ojo, todos los campos deben tener su atributo redered para saber si aparecen o no aparecen 
 * ya que no todos los filtros pintan para todos los reportes.
 * 
 * @author Silvia Esther Miranda Bravo
 */
public class FiltrosCPSI implements Serializable {

	/** Numero serializable */
	private static final long serialVersionUID = -2165221097515592316L;

	/** Indica si todo el componente de los filtros debe pintarse */
	private boolean renderedFiltrosCPSI;

	/** Filtros */
	private Date fechaInicioLiberacion;
	private Date fechaFinLiberacion;

	/** Rendered de los filtros (indica si se pintan o no) */
	private boolean renderedFechaInicioLiberacion;
	private boolean renderedFechaFinLiberacion;


	/**
	 * @return the renderedFiltrosCPSI
	 */
	public boolean isRenderedFiltrosCPSI() {
		return renderedFiltrosCPSI;
	}

	/**
	 * @param renderedFiltrosCPSI the renderedFiltrosCPSI to set
	 */
	public void setRenderedFiltrosCPSI(boolean renderedFiltrosCPSI) {
		this.renderedFiltrosCPSI = renderedFiltrosCPSI;
	}
	
	/**
	 * @return the fechaInicioLiberacion
	 */
	public Date getFechaInicioLiberacion() {
		return fechaInicioLiberacion;
	}

	/**
	 * @param fechaInicioLiberacion the fechaInicioLiberacion to set
	 */
	public void setFechaInicioLiberacion(Date fechaInicioLiberacion) {
		this.fechaInicioLiberacion = fechaInicioLiberacion;
	}

	/**
	 * @return the fechaFinLiberacion
	 */
	public Date getFechaFinLiberacion() {
		return fechaFinLiberacion;
	}

	/**
	 * @param fechaFinLiberacion the fechaFinLiberacion to set
	 */
	public void setFechaFinLiberacion(Date fechaFinLiberacion) {
		this.fechaFinLiberacion = fechaFinLiberacion;
	}

	/**
	 * @return the renderedFechaInicioLiberacion
	 */
	public boolean isRenderedFechaInicioLiberacion() {
		return renderedFechaInicioLiberacion;
	}

	/**
	 * @param renderedFechaInicioLiberacion the renderedFechaInicioLiberacion to set
	 */
	public void setRenderedFechaInicioLiberacion(boolean renderedFechaInicioLiberacion) {
		this.renderedFechaInicioLiberacion = renderedFechaInicioLiberacion;
	}

	/**
	 * @return the renderedFechaFinLiberacion
	 */
	public boolean isRenderedFechaFinLiberacion() {
		return renderedFechaFinLiberacion;
	}

	/**
	 * @param renderedFechaFinLiberacion the renderedFechaFinLiberacion to set
	 */
	public void setRenderedFechaFinLiberacion(boolean renderedFechaFinLiberacion) {
		this.renderedFechaFinLiberacion = renderedFechaFinLiberacion;
	}
}
