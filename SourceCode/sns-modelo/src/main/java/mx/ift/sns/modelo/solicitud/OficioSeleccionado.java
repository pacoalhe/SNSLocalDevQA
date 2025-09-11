package mx.ift.sns.modelo.solicitud;

import java.io.Serializable;
import java.util.Date;

public class OficioSeleccionado implements Serializable {
    /** Serialización. */
    private static final long serialVersionUID = 1L;
    
	private String oficioSeleccionadoTemporal;
    private String tramite;
    private String numeral;
    private String plan;
    private String req;
    private Date fechaOficioGenerado;
    
	public String getOficioSeleccionadoTemporal() {
		return oficioSeleccionadoTemporal;
	}

	public void setOficioSeleccionadoTemporal(String oficioSeleccionadoTemporal) {
		this.oficioSeleccionadoTemporal = oficioSeleccionadoTemporal;
	}

	public String getTramite() {
		return tramite;
	}

	public void setTramite(String tramite) {
		this.tramite = tramite;
	}

	public String getNumeral() {
		return numeral;
	}

	public void setNumeral(String numeral) {
		this.numeral = numeral;
	}

	public String getPlan() {
		return plan;
	}

	public void setPlan(String plan) {
		this.plan = plan;
	}
	
	public String getReq() {
		return req;
	}

	public void setReq(String req) {
		this.req = req;
	}

	@Override
	public String toString() {
		return "OficioSeleccionado [oficioSeleccionadoTemporal=" + oficioSeleccionadoTemporal + ", tramite=" + tramite
				+ ", numeral=" + numeral + ", plan=" + plan + ", req=" + req + "]";
	}

	public Date getFechaOficioGenerado() {
		return fechaOficioGenerado;
	}

	public void setFechaOficioGenerado(Date fechaOficioGenerado) {
		this.fechaOficioGenerado = fechaOficioGenerado;
	}

	
}
