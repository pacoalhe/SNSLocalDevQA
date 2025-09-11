package mx.ift.sns.web.backend.cauto.formatos;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.List;

import javax.inject.Named;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import mx.ift.sns.modelo.cauto.NgRedistribucionSolicitada;
import mx.ift.sns.negocio.cauto.INgRedistribucionService;

@Named
public class EFormato109 implements Serializable {

    /**
     * 
     */
    private static final long serialVersionUID = 1L;

    /** Logger. */
    private static final Logger LOGGER = LoggerFactory.getLogger(EFormato109.class);

    private INgRedistribucionService ngRedistribucionService;

    public EFormato109() {
        // TODO Auto-generated constructor stub
    }

    public List<NgRedistribucionSolicitada> verSolicitudRedistribucion(BigDecimal idSolicitud) {
        LOGGER.debug("entro en verSolicitudRedistribucion() " + idSolicitud);
        // consulta para obtener el listado de datos en NG_REDISTRIBUCION_SOL | H3109 con el id de la solicitud
        List<NgRedistribucionSolicitada> listRedistribucion = null;
        try {
            listRedistribucion = ngRedistribucionService.findByIdSolicitud(idSolicitud);
        } catch (Exception e) {
            e.printStackTrace();
            LOGGER.error("Error: " + e.getMessage());
        }

        return listRedistribucion;
    }

    // GETTER Y SETTERS

    public INgRedistribucionService getNgRedistribucionService() {
        return ngRedistribucionService;
    }

    public void setNgRedistribucionService(INgRedistribucionService ngRedistribucionService) {
        this.ngRedistribucionService = ngRedistribucionService;
    }

}
