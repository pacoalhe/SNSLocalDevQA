package mx.ift.sns.negocio.sprogra;

import java.util.List;

import javax.ejb.EJB;
import javax.ejb.Remote;
import javax.ejb.Stateless;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import mx.ift.sns.modelo.ng.SolicitudRedistribucionNg;
import mx.ift.sns.modelo.solicitud.Solicitud;
import mx.ift.sns.negocio.ng.INumeracionGeograficaService;
import mx.ift.sns.negocio.ng.ISolicitudesService;

@Stateless(name = "JobSolProgramadasService", mappedName = "JobSolProgramadasService")
@Remote(IJobSolsProgramadasService.class)
public class JobSolsProgramadasService implements IJobSolsProgramadasService {

    /** Logger. */
    private static final Logger LOGGER = LoggerFactory.getLogger(JobSolsProgramadasService.class);

    @EJB(name = "SolicitudesService")
    private ISolicitudesService solicitudesService;

    @EJB(name = "NumeracionGeograficaService")
    private INumeracionGeograficaService numGeograficaService;

    @Override
    public void procesarSolicitudesProgramadas() throws Exception {
        // TODO Auto-generated method stub
        List<Solicitud> lista = solicitudesService.findSolicitudesProgramadas();
        if (lista != null) {
            for (Solicitud solicitud : lista) {
                LOGGER.debug("Solicitud=> " + solicitud.getId() + " código trámite: "
                        + solicitud.getTipoSolicitud().getCodigoTramite());

                if (solicitud.getTipoSolicitud().getCodigoTramite() != null) {
                    switch (solicitud.getTipoSolicitud().getCodigoTramite().trim()) {
                    case "H3109":
                        // REDISTRIBUCION
                        SolicitudRedistribucionNg sRedistribucion = (SolicitudRedistribucionNg) solicitud;
                        LOGGER.debug("Estado solicitud Antes: " + sRedistribucion.getEstadoSolicitud().getDescripcion());

                        SolicitudRedistribucionNg solRedis = numGeograficaService
                                .applyRedistribucionesProgramadas(sRedistribucion);
                        LOGGER.debug("Estado solicitud Despues: " + solRedis.getEstadoSolicitud().getDescripcion());

                        break;
                    case "H3120":

                        break;

                    default:
                        LOGGER.debug("Tipo de solicitud no implementada...");
                        break;
                    }
                } else {
                    LOGGER.error(
                            "Error: No se puede procesar la solicitud correspondiente porque no tiene un código de trámite...");
                }

            }
        }
    }

}
