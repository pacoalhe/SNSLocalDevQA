package mx.ift.sns.dao.ng;

import mx.ift.sns.dao.IBaseDAO;
import mx.ift.sns.modelo.ng.CesionSolicitadaNg;
import mx.ift.sns.modelo.ng.NumeracionSolicitada;
import mx.ift.sns.modelo.ng.SolicitudAsignacion;
import mx.ift.sns.modelo.pst.Proveedor;

import java.math.BigDecimal;
import java.util.List;

/**
 * Interfaz de definición de los métodos para base de numeraciones solicitadas.
 */
public interface ICesionSolicitadaDAO extends IBaseDAO<CesionSolicitadaNg> {

    /**
     * Elimina las cesiones solicitadas por le idSolicitud
     * @param idSolicitud
     */
    void deleteCesionSolicitada(BigDecimal idSolicitud);
}
