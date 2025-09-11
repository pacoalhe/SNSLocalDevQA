package mx.ift.sns.web.backend.cauto.formatos;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import mx.ift.sns.modelo.cauto.CIRSolicitudIntegracion;
import mx.ift.sns.negocio.cauto.ICIRIntegracionService;

public class EFormato121 implements Serializable {
    /**
     * 
     */
    private static final long serialVersionUID = 1L;

    /** Logger. */
    private static final Logger log = LoggerFactory.getLogger(EFormato121.class);

    private ICIRIntegracionService iCIRIntegracionService;

    public EFormato121() {
    }

    public List<CIRSolicitudIntegracion> verSolicitudIntegracionCIRNng(BigDecimal idSolicitud) {
        log.debug("entro en verSolicitudIntegracionCIRNng() " + idSolicitud);
        List<CIRSolicitudIntegracion> listAux = null;
        try {
            listAux = iCIRIntegracionService.findByIdSolicitud(idSolicitud);
        } catch (Exception e) {
            log.error("Error al verSolicitudIntegracionCIRNng con el idSolicitud"+idSolicitud, e);
        }
        return listAux;
    }

	public ICIRIntegracionService getiCIRIntegracionService() {
		return iCIRIntegracionService;
	}

	public void setiCIRIntegracionService(ICIRIntegracionService iCIRIntegracionService) {
		this.iCIRIntegracionService = iCIRIntegracionService;
	}


}
