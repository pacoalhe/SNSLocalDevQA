package mx.ift.sns.dao.cidn.devolucion;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

import mx.ift.sns.dao.IBaseDAO;
import mx.ift.sns.modelo.cidn.devolucion.DevolucionSolicitud;

public interface IDevolucionSolicitudDao extends IBaseDAO<DevolucionSolicitud> {

    List<DevolucionSolicitud> findCodigosIdentificacionByCodeStatusAndPst(BigDecimal codigoSelect, String estadoCodigoId,
            BigDecimal proveedorSolicitante);

    List<DevolucionSolicitud> findCodigosIdentificacionByCodePstAndSolicitud(BigDecimal solicitudId,
            BigDecimal codigoReq, BigDecimal pst);

    List<DevolucionSolicitud> findCodigosIdentificacionByCodePstAndSolicitud(BigDecimal solicitudId,
            BigDecimal codigoReq, BigDecimal pst, String estadoHabilitado);

    void cambiaHabilitadoLiberacion(DevolucionSolicitud devolucion, String string);

    void cambiaEstadoLiberacion(DevolucionSolicitud devolucionReq, String estatusReq);

    List<DevolucionSolicitud> findDevolucionesPendientesLiberar(Date today);

    boolean findPstCesionarioWithNumAsignNg(BigDecimal pstId);

    boolean findPstAsignatarioWithNumAsignNg(BigDecimal pstId);

    boolean findPstArrendatarioWithNumAsignNg(BigDecimal pstId);

    boolean findPstArrendatarioWithNumAsignNng(BigDecimal pstId);

    boolean findPstConcesionarioWithNumAsignNng(BigDecimal pstId);

    boolean findPstWithNumAsignMNC(BigDecimal pstId);

    DevolucionSolicitud findLiberacionRealizadaByPstId(BigDecimal pst);

    boolean existeCodigoLiberado(BigDecimal codigoSelect, BigDecimal pstId);

    void cambiaFechaLiberacion(DevolucionSolicitud devolucionReq, Date fechaLiberacion);

    public boolean checkIfPstHasNumeraciones(BigDecimal idPst);

    public boolean checkIfPstHasCPSN(BigDecimal idPst);

    public boolean checkIfPstHasCPSI(BigDecimal idPst);

    public boolean checkIfPstHasMNC(BigDecimal idPst);

    public boolean deleteDevolucionSolicitud(DevolucionSolicitud devolucionSolicitud);

    public boolean liberarCodigo(BigDecimal idCodigo) ;

}
