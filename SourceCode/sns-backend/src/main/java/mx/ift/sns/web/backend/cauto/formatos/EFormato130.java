package mx.ift.sns.web.backend.cauto.formatos;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import mx.ift.sns.modelo.cpsi.CesionSolicitadaCpsi;
import mx.ift.sns.negocio.cauto.ICPSICesionSolicitadaService;

/**
 * Clase que implementa la lógica para la consulta de las solicitudes de numeración no geográfica para cesión en VE

 */
public class EFormato130 implements Serializable{
	
	/**
	 * 
	 */
	private static final long serialVersionUID = -2172937050254092217L;

	/** Logger. */
    private static final Logger log = LoggerFactory.getLogger(EFormato130.class);

    /** Servicio para consumo de datos */
    private ICPSICesionSolicitadaService numCpsiService;

    /**
     * Método que permite consultar los datos de las numeraciones no geográficas de cierta solicitud
     * @param idSolicitud
     * @return
     */
    public List<CesionSolicitadaCpsi> verSolicitudCesionCpsi(BigDecimal idSolicitud) {
        // consulta para obtener el listado de datos de NNG Específica| H3116 con el id de la solicitud
        List<CesionSolicitadaCpsi> listNumSolicitada = null;
        try {
            listNumSolicitada = numCpsiService.findByIdSolicitudCesion(idSolicitud);
        } catch (Exception e) {
            e.printStackTrace();
            log.error("Error: " + e.getMessage());
        }

        return listNumSolicitada;
    }

	public ICPSICesionSolicitadaService getNumCpsiService() {
		return numCpsiService;
	}

	public void setNumCpsiService(ICPSICesionSolicitadaService numCpsiService) {
		this.numCpsiService = numCpsiService;
	}


}
