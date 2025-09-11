package mx.ift.sns.web.backend.cauto.formatos;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import mx.ift.sns.modelo.cauto.NumSolicitadaNngAutoEntity;
import mx.ift.sns.negocio.cauto.INumNngSolicitadaService;

/**
 * Clase que implementa la lógica para la consulta de las solicitudes de numeración no geográfica cargadas desde la carga de archivos de VE
 * @author MAVO
 * @since 22 de septiembre de 2023
 * @version 1.0
 */
public class EFormato113 implements Serializable{
	
	 /**
	 *Identificador serial de la clase 
	 */
	private static final long serialVersionUID = -5596963268729613343L;

	/** Logger. */
    private static final Logger log = LoggerFactory.getLogger(EFormato107.class);

     /*Servicio para consumo de datos*/
    private INumNngSolicitadaService numNngService;

    /**
     * Método que permite consultar los datos de las numeraciones no geográficas de cierta solicitud
     * @param idSolicitud
     * @return
     */
    public List<NumSolicitadaNngAutoEntity> verSolicitudAsignacionNngEspecífica(BigDecimal idSolicitud) {
        // consulta para obtener el listado de datos de NNG Específica| H3113 con el id de la solicitud
        List<NumSolicitadaNngAutoEntity> listNumSolicitada = null;
        try {
            listNumSolicitada = numNngService.findByIdSolicitud(idSolicitud);
        } catch (Exception e) {
            e.printStackTrace();
            log.error("Error: " + e.getMessage());
        }

        return listNumSolicitada;
    }

	/**Metodo que permite obtener el valor del servicio
	 * @return  numNngService
	 */
	public INumNngSolicitadaService getNumNngService() {
		return numNngService;
	}

	/**Método que permite agregar el valor del servicio
	 * @param numNngService the numNngService to set
	 */
	public void setNumNngService(INumNngSolicitadaService numNngService) {
		this.numNngService = numNngService;
	}

    

}
