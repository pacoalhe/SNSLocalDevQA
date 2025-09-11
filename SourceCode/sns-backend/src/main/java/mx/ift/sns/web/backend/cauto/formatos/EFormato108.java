package mx.ift.sns.web.backend.cauto.formatos;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.List;

import javax.inject.Named;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import mx.ift.sns.modelo.cauto.NgCesionSolicitada;
import mx.ift.sns.negocio.cauto.INgCesionService;

@Named
public class EFormato108 implements Serializable {

    /**
     * 
     */
    private static final long serialVersionUID = 1L;

    /** Logger. */
    private static final Logger LOGGER = LoggerFactory.getLogger(EFormato108.class);

    private INgCesionService ngCesionService;

    public EFormato108() {
        // TODO Auto-generated constructor stub
    }

    public List<NgCesionSolicitada> verSolicitudCesionDerechos(BigDecimal idSolicitud) {
        // consulta para obtener el listado de datos en NG_CESION_SOLICITUD | H3108 con el id de la solicitud
        List<NgCesionSolicitada> listCesionSolicitada = null;
        try {
            listCesionSolicitada = ngCesionService.findByIdSolicitud(idSolicitud);
        } catch (Exception e) {
            e.printStackTrace();
            LOGGER.error("Error: " + e.getMessage());

        }
        return listCesionSolicitada;

    }

    // GETTER Y SETTERS

    public INgCesionService getNgCesionService() {
        return ngCesionService;
    }

    public void setNgCesionService(INgCesionService ngCesionService) {
        this.ngCesionService = ngCesionService;
    }

}
