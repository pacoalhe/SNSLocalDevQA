package mx.ift.sns.dao.nng;

import java.math.BigDecimal;

import mx.ift.sns.dao.IBaseDAO;
import mx.ift.sns.modelo.nng.CesionSolicitadaNng;
import mx.ift.sns.modelo.pst.Proveedor;

public interface ICesionSolicitadaNngDao extends IBaseDAO<CesionSolicitadaNng>{
	CesionSolicitadaNng getCesionSolicitadaNngbyIdSolicitud(BigDecimal idSolSolicitud, BigDecimal claveI, 
			BigDecimal idSerieI, Proveedor cedente, String numeracionInicioI, String numeracionInicioF);
}
