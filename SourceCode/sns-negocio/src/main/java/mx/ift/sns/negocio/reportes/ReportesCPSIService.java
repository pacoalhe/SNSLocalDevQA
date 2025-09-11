package mx.ift.sns.negocio.reportes;

import java.util.Date;

import javax.ejb.Remote;
import javax.ejb.Stateless;
import javax.inject.Inject;

import mx.ift.sns.dao.reportes.IReportesCPSIDAO;

/**
 * Implementación del servicio de Reportes de CPSI.
 * @author Silvia Esther Miranda Bravo
 */
@Stateless(name = "ReportesCPSIService", mappedName = "ReportesCPSIService")
@Remote(IReportesCPSIService.class)
public class ReportesCPSIService implements IReportesCPSIService {

	/** DAO Para los reportes de CPSI. */
    @Inject
	private IReportesCPSIDAO iReportesCPSIDAO;
    
	@Override
	public StringBuilder obtenerReporteCPSIAsignadosParaPST() {
		return iReportesCPSIDAO.obtenerReporteCPSIAsignadosParaPST();
	}

	@Override
	public StringBuilder obtenerReporteCPSIAsignadosParaIFT() {
		return iReportesCPSIDAO.obtenerReporteCPSIAsignadosParaIFT();
	}

	@Override
	public StringBuilder obtenerReporteCPSIEnReserva() {
		return iReportesCPSIDAO.obtenerReporteCPSIEnReserva();
	}

	@Override
	public StringBuilder obtenerReporteCPSILiberados(Date fechaInicioLiberacion, Date fechaFinLiberacion) {
		return iReportesCPSIDAO.obtenerReporteCPSILiberados(fechaInicioLiberacion, fechaFinLiberacion);
	}

	@Override
	public StringBuilder obtenerReporteCPSIDevueltosPST() {
		return iReportesCPSIDAO.obtenerReporteCPSIDevueltosPST();
	}

	@Override
	public StringBuilder obtenerReporteCPSIPendienteDevolucion() {
		return iReportesCPSIDAO.obtenerReporteCPSIPendienteDevolucion();
	}

	@Override
	public StringBuilder obtenerReporteCPSIPendienteCesion() {
		return iReportesCPSIDAO.obtenerReporteCPSIPendienteCesion();
	}
}
