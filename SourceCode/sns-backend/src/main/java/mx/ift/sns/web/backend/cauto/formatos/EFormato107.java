package mx.ift.sns.web.backend.cauto.formatos;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.List;

import javax.inject.Named;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import mx.ift.sns.modelo.cauto.NumSolicitadaAutoEntity;
import mx.ift.sns.negocio.cauto.INumSolicitadaService;

@Named
public class EFormato107 implements Serializable {

    /**
     * 
     */
    private static final long serialVersionUID = 1L;

    /** Logger. */
    private static final Logger LOGGER = LoggerFactory.getLogger(EFormato107.class);

    private INumSolicitadaService numSolicitadaAutoService;

    public EFormato107() {
        // TODO Auto-generated constructor stub
    }

    public List<NumSolicitadaAutoEntity> verSolicitudAsignacionNumeracion(BigDecimal idSolicitud) {
        // consulta para obtener el listado de datos en NG_NUM_SOLICITADA | H3107 con el id de la solicitud
        List<NumSolicitadaAutoEntity> listNumSolicitada = null;
        try {
            listNumSolicitada = numSolicitadaAutoService.findByIdSolicitud(idSolicitud);
        } catch (Exception e) {
            e.printStackTrace();
            LOGGER.error("Error: " + e.getMessage());
        }

        return listNumSolicitada;
    }

    // GETTER Y SETTERS

    public INumSolicitadaService getNumSolicitadaAutoService() {
        return numSolicitadaAutoService;
    }

    public void setNumSolicitadaAutoService(INumSolicitadaService numSolicitadaAutoService) {
        this.numSolicitadaAutoService = numSolicitadaAutoService;
    }

}
