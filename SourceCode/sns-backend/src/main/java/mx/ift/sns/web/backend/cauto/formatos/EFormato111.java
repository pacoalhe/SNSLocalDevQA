package mx.ift.sns.web.backend.cauto.formatos;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;
import java.util.stream.Collectors;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import mx.ift.sns.modelo.cauto.CatClaveServicio;
import mx.ift.sns.modelo.nng.ClaveServicio;
import mx.ift.sns.negocio.cauto.ICatClaveService;

public class EFormato111 implements Serializable {

	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;
	
	private static final Logger log = LoggerFactory.getLogger(EFormato111.class);
	
	private ICatClaveService catClaveService;
	
	public EFormato111() {
		
	}
	
	public List<ClaveServicio> consultaClavesNoGeografico(BigDecimal idSolicitud)
	{
		
		List<CatClaveServicio> listCatService = catClaveService.buscarCatClavePorIdSolicitudNativo(idSolicitud.longValue());

		Function<CatClaveServicio, ClaveServicio> mapToClaveServicio = cat -> {
		    ClaveServicio clave = new ClaveServicio();
		    clave.setCodigo(BigDecimal.valueOf(cat.getIdClaveServicio()));
		    clave.setDescripcion(cat.getDescripcion());
		    clave.setDescripcionLarga(cat.getDescripcionLarga());
		    clave.setVisibleWeb(cat.getVisibleWeb());
		    clave.setEstatus(cat.getIdEstatus());
		    clave.setSolicitudClaveServicio(cat.getClaveServicio());
		    clave.setFechaBaja(cat.getFechaBaja());
		    clave.setVersion(cat.getVersion());
		    return clave;
		};

		List<ClaveServicio> listaClaves = listCatService.stream()
		    .map(mapToClaveServicio)
		    .collect(Collectors.toList());

		return listaClaves;
	}
	
	

	public ICatClaveService getCatClaveService() {
		return catClaveService;
	}

	public void setCatClaveService(ICatClaveService catClaveService) {
		this.catClaveService = catClaveService;
	}
	
	
	

}
