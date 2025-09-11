package mx.ift.sns.web.backend.cauto.formatos;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import mx.ift.sns.modelo.cpsn.LiberacionSolicitadaCpsn;
import mx.ift.sns.negocio.cauto.ICPSNLiberacionSolicitadaService;

public class EFormato128 implements Serializable {
	
	/**
	 * 
	 */
	private static final long serialVersionUID = -6086719559998327194L;
	
	private static final Logger log = LoggerFactory.getLogger(EFormato128.class);
	
	private ICPSNLiberacionSolicitadaService icpnsLiberacionSolicitadaService;
	
	
	

	public EFormato128()
	{
		
	}
	
	public List <LiberacionSolicitadaCpsn> consultaDevolucion(BigDecimal idSol)
	{
		
		return icpnsLiberacionSolicitadaService.findLiberacionById(idSol);
		
	}

	public ICPSNLiberacionSolicitadaService getIcpnsLiberacionSolicitadaService() {
		return icpnsLiberacionSolicitadaService;
	}

	public void setIcpnsLiberacionSolicitadaService(ICPSNLiberacionSolicitadaService icpnsLiberacionSolicitadaService) {
		this.icpnsLiberacionSolicitadaService = icpnsLiberacionSolicitadaService;
	}

	
	
	
}
