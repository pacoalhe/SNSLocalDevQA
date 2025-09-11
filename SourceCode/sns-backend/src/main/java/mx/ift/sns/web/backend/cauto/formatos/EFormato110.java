package mx.ift.sns.web.backend.cauto.formatos;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.List;

import javax.inject.Named;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import mx.ift.sns.modelo.cauto.NgLiberacionSolicitada;
import mx.ift.sns.negocio.cauto.INgLiberacionSolicitadaService;

@Named
public class EFormato110 implements Serializable {

    /**
     * 
     */
    private static final long serialVersionUID = 1L;

    /** Logger. */
    private static final Logger LOGGER = LoggerFactory.getLogger(EFormato110.class);

    private INgLiberacionSolicitadaService ngLiberacionService;

    public EFormato110() {
        // TODO Auto-generated constructor stub
    }

    public List<NgLiberacionSolicitada> verSolicitudLiberacion(BigDecimal idSolicitud) {
        // consulta para obtener el listado de datos en NG_LIBERACION_SOLICITADA | H3110 con el id de la solicitud
        List<NgLiberacionSolicitada> listLiberacion = null;
        try {
            listLiberacion = ngLiberacionService.findByIdSolicitud(idSolicitud);
        } catch (Exception e) {
            e.printStackTrace();
            LOGGER.error("Error: " + e.getMessage());
        }

        return listLiberacion;
    }

    // GETTER Y SETTERS

    public INgLiberacionSolicitadaService getNgLiberacionService() {
        return ngLiberacionService;
    }

    public void setNgLiberacionService(INgLiberacionSolicitadaService ngLiberacionService) {
        this.ngLiberacionService = ngLiberacionService;
    }

}
