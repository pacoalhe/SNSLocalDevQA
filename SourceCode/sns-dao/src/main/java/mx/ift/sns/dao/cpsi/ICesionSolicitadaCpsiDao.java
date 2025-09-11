package mx.ift.sns.dao.cpsi;

import java.math.BigDecimal;
import java.util.List;

import mx.ift.sns.dao.IBaseDAO;
import mx.ift.sns.modelo.cpsi.CesionSolicitadaCpsi;
import mx.ift.sns.modelo.solicitud.Solicitud;

public interface ICesionSolicitadaCpsiDao extends IBaseDAO<CesionSolicitadaCpsi> {

	CesionSolicitadaCpsi getCesionSolicitadaCpsi(BigDecimal cpsi, Solicitud solicitud);

	List<CesionSolicitadaCpsi> findByIdSolicitudCesion(BigDecimal idSolicitud);

}
