package mx.ift.sns.negocio.cauto;

import java.math.BigDecimal;
import java.util.List;

import mx.ift.sns.modelo.cpsi.CesionSolicitadaCpsi;


public interface ICPSICesionSolicitadaService {

    /**
     * Obtiene los datos de la numeración de una solicitud
     * @param idSolicitud 
     * @return lista de nuemraciones pertenecientes a la solicitud 
     */
    List<CesionSolicitadaCpsi> findByIdSolicitudCesion(BigDecimal idSolicitud);


}
