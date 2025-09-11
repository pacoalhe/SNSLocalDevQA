/**
 * 
 */
package mx.ift.sns.web.backend.mnc.liberacion;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import mx.ift.sns.modelo.mnc.SolicitudLiberacionMnc;
import mx.ift.sns.modelo.pst.Contacto;
import mx.ift.sns.modelo.pst.Proveedor;
import mx.ift.sns.modelo.pst.TipoContacto;
import mx.ift.sns.modelo.pst.TipoProveedor;
import mx.ift.sns.modelo.solicitud.ClasificacionArchivistica;
import mx.ift.sns.modelo.solicitud.EstadoSolicitud;
import mx.ift.sns.modelo.solicitud.TipoSolicitud;
import mx.ift.sns.negocio.exceptions.RegistroModificadoException;
import mx.ift.sns.negocio.mnc.IDevolucionLiberacionFacade;
import mx.ift.sns.web.backend.ApplicationException;
import mx.ift.sns.web.backend.common.Errores;
import mx.ift.sns.web.backend.common.MensajesBean;
import mx.ift.sns.web.backend.components.TabWizard;
import mx.ift.sns.web.backend.components.Wizard;

/**
 * Clase que implementa la pestaña de Datos Generales de una liberaciíon MNC
 * 
 * @author MAVO
 * @since 20 de septiembre de 2023
 * @version 1.0
 */
public class GeneralesLiberacionMncTab  extends TabWizard {

	/**
	 * 
	 */
	private static final long serialVersionUID = 4790787627019045794L;

	/** Logger de la clase. */
	private static final Logger log = LoggerFactory.getLogger(GeneralesLiberacionMncTab.class);
	  
	 /** Id del campo de errores. */
	private static final String MSG_ID = "MSG_Generales";
	  
	/**
	 * Servicio de manejo de solicitudes de Liberación
	 */
	  private IDevolucionLiberacionFacade liberacionFacade;
	  
	/**
	 * Objetos que se encuentran en el Tab Generales
	 */
	  
	/**Solicitud de liberacion MNC*/
	  private SolicitudLiberacionMnc solicitud;

    /** Lista de proveedores disponibles para seleccionar. */
    private List<Proveedor> listaProveedores;

    /** Lista de representantes legales del proveedor. */
    private List<Contacto> listaRepresentantes;
    
    /** Lista de valores para la clasificación archivistica que provienen del catálogo de CAT_CLASIFICACION_ARCHIVISTICA */
    private List<ClasificacionArchivistica> listaClasificacionArchivistica;
    /** Indica si se ha de expandir el panel de información de Proveedor. */
    private boolean expandirPST = false;

    /** Indica si se ha de expandir el panel de información de Represenatante Legal. */
    private boolean expandirRepresentante = false;

    /** Indica si se se ha de habilitar el botón de 'Guardar'. */
    private boolean salvarHabilitado = false;

    /** Muestra los campos de identificación de un Proveedor de Tipo 'Comercializadora'. */
    private boolean pstComercializadora = false;

    /** Muestra los campos de identificación de un Proveedor de Tipo 'Concesionario'. */
    private boolean pstConcesionario = false;

    /** Indica si existen movimientos para el trámite. */
    private boolean solicitudIniciada = false;
    
    /** Indica si es una liberación solicitada por IFT. */
    private boolean liberacionIft = false;
	
	/**
	 * Constructor de la clase del tab/pestaña de Generales.
	 * 
	 * @param pWizard Wizard
	 * @param facade  IDevolucionLiberacionFacade
	 */
	
	  public GeneralesLiberacionMncTab(Wizard pWizard, IDevolucionLiberacionFacade facade) { 
		  try{ 
			  // Asociamos el Wizard padre a la pestaña que reprsenta este Tab
			  setWizard(pWizard);
	          setIdMensajes(MSG_ID);
			  
			  // Asociamos la solicitud que usaremos en todo el Wizard
	          solicitud = (SolicitudLiberacionMnc) getWizard().getSolicitud();
			  
			  // Asociamos el Servicio
	          liberacionFacade = facade;
	          
	          // Cargamos el combo de proveedores
	            listaProveedores = liberacionFacade.findAllProveedores();
	          
	         // Catálogo de Clasificaciones Archivisticas
	            listaClasificacionArchivistica = liberacionFacade.findAllClasificacionesArchivisticas();
	            ClasificacionArchivistica clasif = new ClasificacionArchivistica();
	            clasif.setId(new BigDecimal(14));
	            solicitud.setClasificacionArchivistica(clasif);

			  //Inicializamos valores
	            expandirPST = false;
	            expandirRepresentante = false;
	            salvarHabilitado = false;
	            pstComercializadora = false;
	            pstConcesionario = false;
		  
		  } catch (Exception e) {
	            log.error(e.getMessage());
	            throw new ApplicationException();
	      }
	  }
	  
	 /**
	 * Método invocado al dar clic en siguiente dentro del Tab Generales
	 */
	  @Override public boolean isAvanzar() { 
		  boolean r = false;	  
		  if (isTabHabilitado()) {
		  
			  if (isGuardado() || solicitud.getId() != null) { 
				  r = validaGeneral(); 
			  } else { 
				  this.setSummaryError(Errores.getDescripcionError(Errores.ERROR_0008));
				  r = false; 
			  } 
		  } else { 
			  r = true; 
		  }
		  return r; 
	  }
			 

	/**
	 * Método invocado al actualizar los campos del Tab Generales
	 */
	
	  @Override public void actualizaCampos() {
		  solicitud = (SolicitudLiberacionMnc) getWizard().getSolicitud();
		  try {
	          // Representantes
	          if (solicitud.getProveedorSolicitante() != null) {
	              listaRepresentantes = liberacionFacade.getRepresentantesLegales(TipoContacto.REPRESENTANTE_LEGAL, solicitud.getProveedorSolicitante().getId());
	
	              // Referencia de Solicitud
	              salvarHabilitado = (!StringUtils.isEmpty(this.solicitud.getReferencia()));
	
	              // Tipo de Proveedor
	              String tipoProveedor = solicitud.getProveedorSolicitante().getTipoProveedor().getCdg();
	              pstComercializadora = (tipoProveedor.equals(TipoProveedor.COMERCIALIZADORA));
	              pstConcesionario = ((tipoProveedor.equals(TipoProveedor.CONCESIONARIO)) || (tipoProveedor.equals(TipoProveedor.AMBOS)));
	
	              // Bloque de información de Proveedor
	              expandirPST = true;
	
	          } else {
	              pstComercializadora = false;
	              pstConcesionario = false;
	              salvarHabilitado = false;
	              expandirPST = false;
	          }
	
	          // Deshabilitamos el combo de selección de proveedor si ya se han grabado movimientos.
	          if (solicitud.getLiberacionesSolicitadas() != null) {
	              solicitudIniciada = (!solicitud.getLiberacionesSolicitadas().isEmpty());
	          }
	          // Habilitamos el botón de guardar.
	          this.habilitarGuardarBoton();
	
	      } catch (Exception e) {
	          log.error("Error inesperado", e);
	          MensajesBean.addErrorMsg(MSG_ID, Errores.ERROR_0004);
	      }
	  }
	  
	 /**
	  * Método invocado para limpiar el Tab Generales
	  */
	  @Override public void resetTab() {
		solicitud = new SolicitudLiberacionMnc();
        setGuardado(false);
        listaRepresentantes = new ArrayList<Contacto>(1);
        expandirPST = false;
        expandirRepresentante = false;
        salvarHabilitado = false;
        pstComercializadora = false;
        pstConcesionario = false;
        solicitudIniciada = false;
        liberacionIft = false;
        ClasificacionArchivistica clasif = new ClasificacionArchivistica();
        clasif.setId(new BigDecimal(7));
        solicitud.setClasificacionArchivistica(clasif);
	  }
			 
	/*
	 * Método invocado al salir de la modal de Edición de Proveedores para
	 * actualizar el formulario con los cambios.
	 */
	public void actualizarEdicionProveedor() {
		try {
            // Se actualiza la lista de proveedores
            listaProveedores = liberacionFacade.findAllProveedores();

            if (solicitud.getProveedorSolicitante() != null) {
                // Actualizamos el Proveedor Seleccionado
                int index = listaProveedores.indexOf(solicitud.getProveedorSolicitante());
                solicitud.setProveedorSolicitante(listaProveedores.get(index));

                // Se actualiza la Lista de Reprensentantes
                listaRepresentantes = liberacionFacade.getRepresentantesLegales( TipoContacto.REPRESENTANTE_LEGAL, solicitud.getProveedorSolicitante().getId());

                // Actualizamos el representante Legal seleccionado
                if (solicitud.getRepresentanteLegal() != null) {
                    index = listaRepresentantes.indexOf(solicitud.getRepresentanteLegal());
                    solicitud.setRepresentanteLegal(listaRepresentantes.get(index));
                }
            }

            MensajesBean.addInfoMsg(MSG_ID, "Información de Proveedor y Representantes Legales actualizada", "");

        } catch (Exception e) {
            log.error("Error inesperado", e);
            MensajesBean.addErrorMsg(MSG_ID, Errores.ERROR_0004);
        }
	}

	/*
	 * Método que actualiza campos al seleccionar un proveedor del combo
	 */
	public void seleccionProveedor() {
		try{
		 if (validaProveedor()) {
	            // Representantes
	            listaRepresentantes = liberacionFacade.getRepresentantesLegales(TipoContacto.REPRESENTANTE_LEGAL, solicitud.getProveedorSolicitante().getId());

	            // Tipo de Proveedor
	            String tipoProveedor = solicitud.getProveedorSolicitante().getTipoProveedor().getCdg();
	            pstComercializadora = (tipoProveedor.equals(TipoProveedor.COMERCIALIZADORA));
	            pstConcesionario = ((tipoProveedor.equals(TipoProveedor.CONCESIONARIO))
	                    || (tipoProveedor.equals(TipoProveedor.AMBOS)));

	            // Bloque de información de Proveedor
	            expandirPST = true;
	            solicitud.setRepresentanteLegal(null);

	            habilitarGuardarBoton();
	        } else {
	            solicitud.setProveedorSolicitante(null);
	        }
		}catch(Exception e) {
			log.error("Error al seleccionar el proveedor"+e.getStackTrace());
		}
	}

	

	/*
	 * Método invocado al seleccionar un tipo de representante del combo de
	 * representantes legales.
	 */
	public void seleccionRepresentante() {
        expandirRepresentante = (solicitud.getRepresentanteLegal() != null);
        expandirPST = false;
        habilitarGuardarBoton();
	}

	/*
	 * Método que valida los datos de la pestaña generales.
	 * 
	 * @return regresa true cuando los datos de la pestaña generales son válidos.
	 */
	public boolean validaGeneral() {
		return true;
	}

	/*
	 * Método que habilita el boton de guardar cuando ya esté validados los campos
	 * requeridos.
	 */
	public void habilitarGuardarBoton() {
		  salvarHabilitado = false;
	        if (solicitud.getProveedorSolicitante() != null && solicitud.getFechaSolicitud() != null
	                && solicitud.getRepresentanteLegal() != null) {
	        	salvarHabilitado = true;
	        }
	}
	

    /**
     * Método invocado al pulsar sobre el botón 'Guardar'.
     */
    public void guardarSolicitud() {
        // Guardamos los cambios realizados en la solicitud.
        if (this.guardar()) {
            // Mensaje de información al usuario.
            StringBuffer sBuf = new StringBuffer();
            sBuf.append(MensajesBean.getTextoResource("manual.generales.exito.guardar")).append(" ");
            sBuf.append(solicitud.getId());
            MensajesBean.addInfoMsg(MSG_ID, sBuf.toString(), "");
        }
    }
    
	/*
	 * Método que guarda los cambios realizados en la pestaña generales.
	 * 
	 * @return regresa true cuando ya están guardados los datos.
	 */
	public boolean guardar() {
		log.debug("Entra a guardar la solicitud");
		 try {
	            if (validaGeneral()) {
	                if (solicitud.getEstadoSolicitud() == null) {
	                    // Solicitud en trámite
	                    EstadoSolicitud estado = new EstadoSolicitud();
	                    estado.setCodigo(EstadoSolicitud.SOLICITUD_EN_TRAMITE);
	                 
	                    solicitud.setEstadoSolicitud(estado);
	                }
	                
	                if (solicitud.getTipoSolicitud() == null) {
	                    TipoSolicitud tipoSol = new TipoSolicitud();
	                    tipoSol.setCdg(TipoSolicitud.DEVOLUCION_LIBERACION_CODIGOS_RED_MOVIL);
	                    solicitud.setTipoSolicitud(tipoSol);
	                }
	             // Guardamos la Solicitud
	                solicitud.setLiberacionIft(liberacionIft);
	                
	                solicitud = liberacionFacade.saveSolicitudLiberacion(solicitud);

	                // Actualizamos la nueva instancia en el Wizard padre.
	                getWizard().setSolicitud(solicitud);
	                setGuardado(true);

	                return true;
	            } else {
	                return false;
	            }
	        } catch (RegistroModificadoException rme) {
	            MensajesBean.addErrorMsg(MSG_ID, Errores.ERROR_0015);
	            return false;
	        } catch (Exception e) {
	            log.error("Error inesperado", e);
	            MensajesBean.addErrorMsg(MSG_ID, Errores.ERROR_0004);
	            return false;
	        }
	}
	
	/**
     * Valida el proveedor seleccionado.
     * @return boolean
     */
    private boolean validaProveedor() {

        boolean proveedorCorrecto = true;

        if (solicitud.getProveedorSolicitante() != null) {
            if (solicitud.getProveedorSolicitante().getTipoProveedor().getCdg().equals(TipoProveedor.CONCESIONARIO)) {
                if (solicitud.getProveedorSolicitante().getBcd() == null) {
                    proveedorCorrecto = false;
                    MensajesBean.addErrorMsg(MSG_ID, "El proveedor seleccionado no tiene BCD", "");
                }
            } else if (solicitud.getProveedorSolicitante().getTipoProveedor().getCdg()
                    .equals(TipoProveedor.COMERCIALIZADORA)) {
                if (solicitud.getProveedorSolicitante().getIda() == null
                        || !liberacionFacade.existeConcesionarioConvenioConBcd(solicitud.getProveedorSolicitante())) {
                    MensajesBean.addErrorMsg(MSG_ID,
                            "El PST seleccionado no tiene IDA o no tiene un convenio con un concesionario con BCD", "");
                }
            } else if (solicitud.getProveedorSolicitante().getTipoProveedor().getCdg().equals(TipoProveedor.AMBOS)) {
                if (solicitud.getProveedorSolicitante().getBcd() == null) {
                    proveedorCorrecto = false;
                    MensajesBean.addErrorMsg(MSG_ID, "El proveedor seleccionado no tiene BCD", "");
                }
            }
        } else {
            proveedorCorrecto = false;
        }
        return proveedorCorrecto;

    }

	/**Metodo que permite obtener el valor
	 * @return  liberacionFacade
	 */
	public IDevolucionLiberacionFacade getLiberacionFacade() {
		return liberacionFacade;
	}

	/**Método que permite agregar el valor
	 * @param liberacionFacade the liberacionFacade to set
	 */
	public void setLiberacionFacade(IDevolucionLiberacionFacade liberacionFacade) {
		this.liberacionFacade = liberacionFacade;
	}

	/**Metodo que permite obtener el valor
	 * @return  solicitud
	 */
	public SolicitudLiberacionMnc getSolicitud() {
		return solicitud;
	}

	/**Método que permite agregar el valor
	 * @param solicitud the solicitud to set
	 */
	public void setSolicitud(SolicitudLiberacionMnc solicitud) {
		this.solicitud = solicitud;
	}

	/**Metodo que permite obtener el valor
	 * @return  listaProveedores
	 */
	public List<Proveedor> getListaProveedores() {
		return listaProveedores;
	}

	/**Método que permite agregar el valor
	 * @param listaProveedores the listaProveedores to set
	 */
	public void setListaProveedores(List<Proveedor> listaProveedores) {
		this.listaProveedores = listaProveedores;
	}

	/**Metodo que permite obtener el valor
	 * @return  listaRepresentantes
	 */
	public List<Contacto> getListaRepresentantes() {
		return listaRepresentantes;
	}

	/**Método que permite agregar el valor
	 * @param listaRepresentantes the listaRepresentantes to set
	 */
	public void setListaRepresentantes(List<Contacto> listaRepresentantes) {
		this.listaRepresentantes = listaRepresentantes;
	}

	/**Metodo que permite obtener el valor
	 * @return  listaClasificacionArchivistica
	 */
	public List<ClasificacionArchivistica> getListaClasificacionArchivistica() {
		return listaClasificacionArchivistica;
	}

	/**Método que permite agregar el valor
	 * @param listaClasificacionArchivistica the listaClasificacionArchivistica to set
	 */
	public void setListaClasificacionArchivistica(List<ClasificacionArchivistica> listaClasificacionArchivistica) {
		this.listaClasificacionArchivistica = listaClasificacionArchivistica;
	}

	/**Metodo que permite obtener el valor
	 * @return  expandirPST
	 */
	public boolean isExpandirPST() {
		return expandirPST;
	}

	/**Método que permite agregar el valor
	 * @param expandirPST the expandirPST to set
	 */
	public void setExpandirPST(boolean expandirPST) {
		this.expandirPST = expandirPST;
	}

	/**Metodo que permite obtener el valor
	 * @return  expandirRepresentante
	 */
	public boolean isExpandirRepresentante() {
		return expandirRepresentante;
	}

	/**Método que permite agregar el valor
	 * @param expandirRepresentante the expandirRepresentante to set
	 */
	public void setExpandirRepresentante(boolean expandirRepresentante) {
		this.expandirRepresentante = expandirRepresentante;
	}

	/**Metodo que permite obtener el valor
	 * @return  salvarHabilitado
	 */
	public boolean isSalvarHabilitado() {
		return salvarHabilitado;
	}

	/**Método que permite agregar el valor
	 * @param salvarHabilitado the salvarHabilitado to set
	 */
	public void setSalvarHabilitado(boolean salvarHabilitado) {
		this.salvarHabilitado = salvarHabilitado;
	}

	/**Metodo que permite obtener el valor
	 * @return  pstComercializadora
	 */
	public boolean isPstComercializadora() {
		return pstComercializadora;
	}

	/**Método que permite agregar el valor
	 * @param pstComercializadora the pstComercializadora to set
	 */
	public void setPstComercializadora(boolean pstComercializadora) {
		this.pstComercializadora = pstComercializadora;
	}

	/**Metodo que permite obtener el valor
	 * @return  pstConcesionario
	 */
	public boolean isPstConcesionario() {
		return pstConcesionario;
	}

	/**Método que permite agregar el valor
	 * @param pstConcesionario the pstConcesionario to set
	 */
	public void setPstConcesionario(boolean pstConcesionario) {
		this.pstConcesionario = pstConcesionario;
	}

	/**Metodo que permite obtener el valor
	 * @return  solicitudIniciada
	 */
	public boolean isSolicitudIniciada() {
		return solicitudIniciada;
	}

	/**Método que permite agregar el valor
	 * @param solicitudIniciada the solicitudIniciada to set
	 */
	public void setSolicitudIniciada(boolean solicitudIniciada) {
		this.solicitudIniciada = solicitudIniciada;
	}

	/**Metodo que permite obtener el valor
	 * @return  liberacionIft
	 */
	public boolean isLiberacionIft() {
		return liberacionIft;
	}

	/**Método que permite agregar el valor
	 * @param liberacionIft the liberacionIft to set
	 */
	public void setLiberacionIft(boolean liberacionIft) {
		this.liberacionIft = liberacionIft;
	}
}
