package mx.ift.sns.web.backend.cauto.formatos;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.List;

import javax.inject.Named;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import mx.ift.sns.modelo.cidn.CodAsignacionSolicitada;
import mx.ift.sns.negocio.cidn.IAsignacionCodIdnService;

@Named
public class EFormato119 implements Serializable {

    /**
     * 
     */
    private static final long serialVersionUID = 1L;

    /** Logger. */
    private static final Logger LOGGER = LoggerFactory.getLogger(EFormato119.class);

    private IAsignacionCodIdnService asignacionCodigoService;

    public EFormato119() {
        // TODO Auto-generated constructor stub
    }

    public List<CodAsignacionSolicitada> verSolicitudAsignacionCodigosIdn(BigDecimal idSolicitud) {
        LOGGER.debug("entro en verSolicitudAsignacionCodigosIdn() " + idSolicitud);
        List<CodAsignacionSolicitada> listAux = null;
        try {
            listAux = asignacionCodigoService.findAllAsignacionesSolicitadas(idSolicitud);
        } catch (Exception e) {
            e.printStackTrace();
        }
        return listAux;
    }

    public IAsignacionCodIdnService getAsignacionCodigoService() {
        return asignacionCodigoService;
    }

    public void setAsignacionCodigoService(IAsignacionCodIdnService asignacionCodigoService) {
        this.asignacionCodigoService = asignacionCodigoService;
    }

}
