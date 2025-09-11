package mx.ift.sns.web.backend.cauto.formatos;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import mx.ift.sns.modelo.cidn.devolucion.DevolucionSolicitud;
import mx.ift.sns.negocio.cidn.devolucion.ISolicitudAutoDevolucionService;

public class EFormato122 implements Serializable {
    /**
     * 
     */
    private static final long serialVersionUID = 1L;

    /** Logger. */
    private static final Logger log = LoggerFactory.getLogger(EFormato122.class);

    private ISolicitudAutoDevolucionService devolucionAutoService;

    public EFormato122() {
    }

    public List<DevolucionSolicitud> verSolicitudDevolucionCodigosIdn(BigDecimal idSolicitud) {
        log.debug("entro en verSolicitudDevolucionCodigosIdn() " + idSolicitud);
        List<DevolucionSolicitud> listAux = null;
        try {
            listAux = devolucionAutoService.findAllDevolucionesSolicitadas(idSolicitud);
        } catch (Exception e) {
            e.printStackTrace();
        }
        return listAux;
    }

    public ISolicitudAutoDevolucionService getDevolucionAutoService() {
        return devolucionAutoService;
    }

    public void setDevolucionAutoService(ISolicitudAutoDevolucionService devolucionAutoService) {
        this.devolucionAutoService = devolucionAutoService;
    }

}
