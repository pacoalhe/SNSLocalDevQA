package mx.ift.sns.negocio.psts;

import java.util.List;

import javax.ejb.EJB;
import javax.ejb.Remote;
import javax.ejb.Stateless;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.google.gson.Gson;

import mx.ift.sns.modelo.central.Estatus;
import mx.ift.sns.modelo.cidn.CatalogoCodigosPst;
import mx.ift.sns.modelo.ot.Estado;
import mx.ift.sns.modelo.pst.Contacto;
import mx.ift.sns.modelo.pst.DomicilioProveedor;
import mx.ift.sns.modelo.pst.Proveedor;
import mx.ift.sns.modelo.pst.TipoContacto;
import mx.ift.sns.negocio.IBitacoraService;
import mx.ift.sns.negocio.rpc.IRegistroPublicoService;
import mx.ift.sns.negocio.rpc.modelo.Concesion;
import mx.ift.sns.negocio.rpc.modelo.ResponseInformacionRPC;
import mx.ift.sns.negocio.rpc.modelo.ResponseObtenerToken;

@Stateless(name = "JobPSTCronService", mappedName = "JobPSTCronService")
@Remote(IJobPSTCronService.class)
public class JobPSTCronService implements IJobPSTCronService{
	
	/** Logger. */
    private static final Logger LOGGER = LoggerFactory.getLogger(JobPSTCronService.class);
    
    @EJB(name = "ProveedoresService")
    private IProveedoresService proveedoresService;
        
    @EJB(name = "RegistroPublicoService")
    private IRegistroPublicoService registroPublicoService;
    
    @EJB(name = "BitacoraService")
    private IBitacoraService bitacoraService;

	@Override
	public void actualizaPstDesdeRpc() throws Exception {
		
		Gson gson = new Gson();
		
		List<Proveedor> proveedores = proveedoresService.findAllProveedores();
		
		ResponseObtenerToken tokenResp  = registroPublicoService.generarToken();
		String token = "";
		
		if (tokenResp != null) {
			token = tokenResp.getToken();
			
			for (Proveedor proveedor:proveedores) {

            	LOGGER.debug("Buscando códigos de proveedor :::: " + proveedor.getNombre());
				
				List<CatalogoCodigosPst> codigos = proveedoresService.getFETByIdPst(proveedor.getId().longValue());
				
				for (CatalogoCodigosPst codigo:codigos) {
					
					if (codigo.getFet() !=  null && !codigo.getFet().equals("")) {
						
						LOGGER.debug("Realizando búsqueda del FET :::: " + proveedor.getFet());
						
						ResponseInformacionRPC response = registroPublicoService.buscarInformacionConcesionario(codigo.getFet(),token);
						
						//En caso de que el token haya expirado se vuelve a generar uno nuevo
						if (response.getSuccessInfo() != null
                                && response.getErrorDescription().equalsIgnoreCase("Token ha expirado")) {
							tokenResp  = registroPublicoService.generarToken();
							
							if (tokenResp != null) {
								token = tokenResp.getToken();
								response = registroPublicoService.buscarInformacionConcesionario(codigo.getFet(),token);
							}
						}
						
                        if (response.getSuccessInfo() != null
                                && response.getErrorDescription().equalsIgnoreCase("succesfull")) {

                            try {
                            	LOGGER.debug("Se procesan datos del registro localizado");
                            	Concesion concesionario = response.getSuccessInfo().getConcesion().get(0);
                            	
                            	if (concesionario != null) {
                            		LOGGER.debug("Se procesan datos de la concesión localizada");
	                            	String tipo = "";
	                            	String uso = "";
	                            	String tipoConcesion = "";
	                            	try {
	                            		tipo = concesionario.getTipo() != null ? concesionario.getTipo().trim() : "";
	                            	}catch(NullPointerException npe) {
			                            LOGGER.debug("NO EXISTE INFO TIPO DEL PROVEEDOR ::::: ");
		                            }	
	                                
	                            	try {
	                            		uso = concesionario.getUso() != null ? concesionario.getUso().trim() : "";
	                            	}catch(NullPointerException npe) {
			                            LOGGER.debug("NO EXISTE INFO USO DEL PROVEEDOR ::::: ");
		                            }	
	                            	
	                            	try {
	                            		tipoConcesion = concesionario.getTipoConcesion() != null
	                                            ? concesionario.getTipoConcesion().trim()
	                                            : "";
	                            	}catch(NullPointerException npe) {
			                            LOGGER.debug("NO EXISTE TIPO DE CONCESIÓN DEL PROVEEDOR ::::: ");
		                            }	
	                            	
		                            String idEstatus = concesionario.getEstatus().equals("ACTIVO") ? Estatus.ACTIVO
		                                    : Estatus.INACTIVO;
		                            
		                            //Se actualizan los datos de la concesión con la información del RPC
		                            codigo.setConcesionVigente(idEstatus.equals(Estatus.ACTIVO) ? true : false);
		                            codigo.setTipo(tipo);
		                            codigo.setUso(uso);
		                            codigo.setTipoConcesion(tipoConcesion);
		                            codigo.setPst(proveedor);
		                            
		                            proveedoresService.saveOrUpdateCatCodigoPst(codigo);
		                            
		                            bitacoraService.add("Se actualizo el registro del código: " + codigo.getId().toString());
		                            
		                            try {
			                            if (concesionario.getContacto() != null) {
			                            	
				                            Contacto contactoProveedor = proveedor.getRepresentanteLegal();
				                            
				                            contactoProveedor.setNombre(concesionario.getContacto().getNombreCompleto() != null ? concesionario.getContacto().getNombreCompleto() : "");
				                            TipoContacto tipoContacto = new TipoContacto();
				                            tipoContacto.setCdg(TipoContacto.REPRESENTANTE_LEGAL);
			
				                            contactoProveedor.setTipoContacto(tipoContacto);
				                            contactoProveedor.setEmail(concesionario.getContacto().getCorreo() != null ? concesionario.getContacto().getCorreo() : "");
				                            contactoProveedor.setTelefono1(concesionario.getContacto().getTelefono() != null ? concesionario.getContacto().getTelefono() : "");
				                            
				                            proveedoresService.saveOrUpdateContacto(contactoProveedor);
				                            
				                            bitacoraService.add("Se actualizo el registro de contacto: " + contactoProveedor.getId().toString());
				                            
				                            LOGGER.debug("Se actualizó la información del representante legal");
			                            }
		                            }catch(NullPointerException npe) {
		                            	LOGGER.error("Error al actualizar el representante legal en el RPC para el PST");
		                            }
		                            
		                            try {
			                            if (concesionario.getDomicilio() != null) {
			                            	
				                            DomicilioProveedor domicilioProveedor = proveedoresService.findDomicilioProveedor(proveedor.getId().longValue());
				
				                            domicilioProveedor.setCalle(concesionario.getDomicilio().getCalle() != null ? concesionario.getDomicilio().getCalle() : "");
				                            domicilioProveedor.setNumInt(concesionario.getDomicilio().getNumInterior() != null ? concesionario.getDomicilio().getNumInterior() : "");
				                            domicilioProveedor.setNumExt(concesionario.getDomicilio().getNumExterior() != null ? concesionario.getDomicilio().getNumExterior() : "");
				                            domicilioProveedor.setColonia(concesionario.getDomicilio().getColonia() != null ? concesionario.getDomicilio().getColonia() : "");
				                            domicilioProveedor.setCp(concesionario.getDomicilio().getCodigoPostal() != null ? concesionario.getDomicilio().getCodigoPostal() : "");
				                            domicilioProveedor.setCiudad(concesionario.getDomicilio().getCiudad() != null ? concesionario.getDomicilio().getCiudad() : "");
				                            				                            
				                            Estado estado = registroPublicoService.obtenerEstadoPorNombre(concesionario.getDomicilio().getEstado());
				
				                            domicilioProveedor.setEstado(estado);
				                            
				                            domicilioProveedor.setDomicilioPrincipal(true);
				                            domicilioProveedor.setProveedor(proveedor);
				                            
				                            proveedoresService.saveOrUpdateDomicilioProveedor(domicilioProveedor);

				                            bitacoraService.add("Se actualizo el registro de domicilio: " + domicilioProveedor.getId().toString());
				                            
				                            LOGGER.debug("Se actualizó la información del domicilio del PST");
			                            }
		                            
		                            }catch(NullPointerException npe) {
		                            	LOGGER.error("Error al actualizar el domicilio en el RPC para el PST");
		                            }
		                            
		                            LOGGER.debug("Se actualizó información del FET ::::: " + codigo.getFet());
		                        }else {
	                            	
		                        	LOGGER.error("No se localizó el FET en el RPC");
	                            }
                            }catch (Exception e){
                            	LOGGER.error("Se presentó un error al recuperar la información desde el RPC");
                            }
                        }else {

                        	LOGGER.error("Se presentó un error al buscar la información desde el RPC");
                        }
					}
				}
			}
			
		} else {
			LOGGER.error("Se presentó un error al generar el token para consultar desde el RPC");
		}
	}
	
}
