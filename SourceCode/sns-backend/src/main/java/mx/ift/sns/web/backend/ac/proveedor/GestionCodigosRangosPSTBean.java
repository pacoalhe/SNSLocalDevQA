package mx.ift.sns.web.backend.ac.proveedor;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.List;

import javax.annotation.PostConstruct;
import javax.ejb.EJB;
import javax.faces.bean.ManagedBean;
import javax.faces.bean.ViewScoped;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import mx.ift.sns.modelo.cidn.CatalogoCodigosPst;
import mx.ift.sns.modelo.cidn.CatalogoTipoCodigo;
import mx.ift.sns.modelo.filtros.FiltroBusquedaRangos;
import mx.ift.sns.modelo.filtros.FiltroBusquedaSeries;
import mx.ift.sns.modelo.nng.ClaveServicio;
import mx.ift.sns.modelo.nng.RangoSerieNng;
import mx.ift.sns.modelo.nng.SerieNng;
import mx.ift.sns.modelo.pst.Proveedor;
import mx.ift.sns.modelo.pst.TipoProveedor;
import mx.ift.sns.negocio.IAdminCatalogosFacade;
import mx.ift.sns.negocio.nng.INumeracionNoGeograficaFacade;
import mx.ift.sns.web.backend.common.MensajesBean;

/**
 * Gestiona el buscador de proveedores de telecomunicaciones.
 */
@ManagedBean(name = "gestionCodigosRangosPSTBean")
@ViewScoped
public class GestionCodigosRangosPSTBean implements Serializable {

	/** Serialización. */
	private static final long serialVersionUID = -5785404698676639015L;

	/** Logger de la clase. */
	private static final Logger logger = LoggerFactory.getLogger(GestionCodigosRangosPSTBean.class);

	/** Identificador del componente de mensajes JSF. */
	private static final String MSG_ID = "MSG_code_generator";

	/** Servicio de Numeración No Geográfica. */
	@EJB(mappedName = "NumeracionNoGeograficaFacade")
	private INumeracionNoGeograficaFacade nngFacade;

	/** Servicio de Catalogo. */
	@EJB(mappedName = "AdminCatalogosFacade")
	private IAdminCatalogosFacade catalogoService;

	/** Listado de Proveedores. */
	private List<Proveedor> listaProveedores;

	/** Proveedor seleccionado. */
	private Proveedor proveedorSelected;

	/** Lista de claves* */
	private List<ClaveServicio> listaClaves;

	/** Clave seleccionada **/
	private ClaveServicio claveSelected;

	/** Código de la serie sobre la que se van a actualizar los rangos */
	private String sna;

	/** Número inicial del rango a actualizar */
	private String numInicial;

	/** Número final del rango a actualizar */
	private String numFinal;

	/** Constructor vacio. */
	public GestionCodigosRangosPSTBean() {

	}

	/**
	 * Método que inicializa los combos del buscador de proveedores.
	 */
	@PostConstruct
	public void init() {
		try {
			// Carga la lista de proveedores
			// Carga la lista de claves
			listaClaves = nngFacade.findAllClaveServicioActivas();
			listaProveedores = nngFacade.findAllProveedores();
			// Limpia los datos
			sna = null;
			numInicial = null;
			numFinal = null;
			proveedorSelected = null;
		} catch (Exception ex) {
			logger.error("Error al generar el bean de gestión de códigos", ex);
		}
	}

	/**
	 * Método que permie realizar la carga del código de PST a toda la tabla
	 */
	public void generarTodosCodigosNng() {
		logger.debug("Comienza a generar los códigos de toda la tabla");
		// consulta todas las series
		for (ClaveServicio clave : listaClaves) {
			FiltroBusquedaSeries filtros = new FiltroBusquedaSeries();
			filtros.setClave(clave.getCodigo());
			List<SerieNng> listaSna = nngFacade.findAllSeries(filtros);
			for (SerieNng serie : listaSna) {
				// actualiza cada rango para todas las claves y todos los proveedores
				for (Proveedor pst : listaProveedores) {
					FiltroBusquedaRangos filtroR = new FiltroBusquedaRangos();
					filtroR.setClaveServicio(clave.getCodigo());
					filtroR.setAsignatario(pst);
					filtroR.setIdSna(serie.getId().getSna());
					claveSelected = clave;
					sna = serie.getId().getSna().toString();
					proveedorSelected = pst;
					List<RangoSerieNng> listaRangos = nngFacade.findAllRangos(filtroR);
					for (RangoSerieNng rango : listaRangos) {
						actualizaCadaRando(rango);

					}

				}
			}
		}
	}

	/**
	 * Método que permie realizar la carga del código de PST de los rangos
	 * pertenecientes al PST seleccionado
	 */
	public void generarCodigosNngPorPst() {
		logger.debug("Comienza a generar los códigos del PST seleccionado");
		if (proveedorSelected != null) {
			for (ClaveServicio clave : listaClaves) {
				FiltroBusquedaSeries filtros = new FiltroBusquedaSeries();
				filtros.setClave(clave.getCodigo());
				List<SerieNng> listaSna = nngFacade.findAllSeries(filtros);
				for (SerieNng serie : listaSna) {
					// actualiza cada rango para todas las claves y todos los proveedores
					FiltroBusquedaRangos filtroR = new FiltroBusquedaRangos();
					filtroR.setClaveServicio(clave.getCodigo());
					filtroR.setAsignatario(proveedorSelected);
					filtroR.setIdSna(serie.getId().getSna());
					claveSelected = clave;
					sna = serie.getId().getSna().toString();
					List<RangoSerieNng> listaRangos = nngFacade.findAllRangos(filtroR);
					for (RangoSerieNng rango : listaRangos) {
						actualizaCadaRando(rango);

					}

				}
			}
		}else {
			MensajesBean.addErrorMsg(MSG_ID, "Debe llenar el los campos");
		}
	}

	/**
	 * Método que permie realizar la carga del código de PST a la serie capturada
	 */
	public void generarCodigosNngPorClave() {
		if (claveSelected != null) {
			logger.debug("Comienza a generar los códigos de la serie capturada");

			FiltroBusquedaSeries filtros = new FiltroBusquedaSeries();
			filtros.setClave(claveSelected.getCodigo());
			List<SerieNng> listaSna = nngFacade.findAllSeries(filtros);
			for (SerieNng serie : listaSna) {
				// actualiza cada rango para todas las claves y todos los proveedores
				for (Proveedor pst : listaProveedores) {
					FiltroBusquedaRangos filtroR = new FiltroBusquedaRangos();
					filtroR.setClaveServicio(claveSelected.getCodigo());
					filtroR.setAsignatario(pst);
					filtroR.setIdSna(serie.getId().getSna());
					sna = serie.getId().getSna().toString();
					proveedorSelected = pst;
					List<RangoSerieNng> listaRangos = nngFacade.findAllRangos(filtroR);
					for (RangoSerieNng rango : listaRangos) {
						actualizaCadaRando(rango);

					}

				}
			}
		} else {
			MensajesBean.addErrorMsg(MSG_ID, "Debe llenar el los campos");
		}
	}

	/**
	 * Método que permie realizar la carga del código de PST al rango deseado
	 */
	public void generarCodigosNngPorRango() {
		try {
			logger.debug("Comienza a generar los códigos del rango capturada");
			if (claveSelected != null && sna != null && numInicial != null && numFinal != null
					&& proveedorSelected != null) {

				// Obtiene rango NNg
				RangoSerieNng rango = nngFacade.getRangoSerieByFraccion(claveSelected.getCodigo(), new BigDecimal(sna),
						numInicial, numFinal, proveedorSelected);
				// Identifica el tipo de PST
				String tipoProveedor = proveedorSelected.getTipoProveedor().getCdg();
				logger.debug("tipo de proveedor:" + tipoProveedor);
				// Obtiene la lista de códigos del PST
				List<CatalogoCodigosPst> listaCodigos = null;
				if (tipoProveedor.equalsIgnoreCase(TipoProveedor.COMERCIALIZADORA)) {
					listaCodigos = nngFacade.findCodigosPstByIdProveedorAndTipo(proveedorSelected.getId(),
							new BigDecimal(CatalogoTipoCodigo.IDA_ID));
				} else {
					listaCodigos = nngFacade.findCodigosPstByIdProveedorAndTipo(proveedorSelected.getId(),
							new BigDecimal(CatalogoTipoCodigo.IDO_ID));
				}
				logger.debug("Tamaño de la lista de códigos:" + listaCodigos.size());
				if (rango != null && rango.getId() != null) {
					if (tipoProveedor.equalsIgnoreCase(TipoProveedor.COMERCIALIZADORA)) {
						// Si es comencializador, obtiene el IDA
						if (proveedorSelected.getIda() != null) {
							int ida = proveedorSelected.getIda().intValue();
							// se busca el código de la lista que coincida con el ida que tiene en el campo
							// ida el proveedor
							for (CatalogoCodigosPst codigo : listaCodigos) {
								if (codigo.getTipoCodigo().getTipoCodigo()
										.equalsIgnoreCase(CatalogoTipoCodigo.IDA_STR)) {
									int idaCatCode = codigo.getCodigo().intValue();
									if (idaCatCode == ida) {
										// asigna el código al rango
										rango.setIdCodigo(codigo);
										logger.debug("IDA comparado");
										break;
									}
								}
							}
						} else {
							// Se realizará el cambio de código con el ida que encuentre en la lista sin
							// comparación porque el campo está vacío
							MensajesBean.addInfoMsg(MSG_ID,
									"El proveedor selecciona es comercializadora y no tiene ida en el campo de ida del PST");
							for (CatalogoCodigosPst codigo : listaCodigos) {
								if (codigo.getTipoCodigo().getTipoCodigo()
										.equalsIgnoreCase(CatalogoTipoCodigo.IDA_STR)) {
									rango.setIdCodigo(codigo);
									logger.debug("IDA sin comparar");
									break;
								}
							}
						}
					} else {
						// Si es Ambos o Concesionario, obtiene IDO
						if (proveedorSelected.getIdo() != null) {
							int ido = proveedorSelected.getIdo().intValue();
							// se busca el código de la lista que coincida con el ido que tiene en el campo
							// ida el proveedor
							for (CatalogoCodigosPst codigo : listaCodigos) {
								if (codigo.getTipoCodigo().getTipoCodigo()
										.equalsIgnoreCase(CatalogoTipoCodigo.IDO_STR)) {
									int idoCatCode = codigo.getCodigo().intValue();
									if (idoCatCode == ido) {
										// asigna el código al rango
										rango.setIdCodigo(codigo);
										logger.debug("IDO comparado");
										break;
									}
								}
							}
						} else {
							MensajesBean.addInfoMsg(MSG_ID,
									"El proveedor selecciona es concesionario o ambos y no tiene ido en el campo de ido del PST");
							for (CatalogoCodigosPst codigo : listaCodigos) {
								if (codigo.getTipoCodigo().getTipoCodigo()
										.equalsIgnoreCase(CatalogoTipoCodigo.IDO_STR)) {
									rango.setIdCodigo(codigo);
									logger.debug("IDO sin comparar");
									break;
								}
							}
						}
					}
					// Guarda el rango
					logger.debug("el codigo que se agregará:" + rango.getIdCodigo().getCodigo() + "con id:"
							+ rango.getIdCodigo().getId());
					nngFacade.saveRangoSerie(rango);
					MensajesBean.addInfoMsg(MSG_ID, "Se guardó con éxito");
				} else {
					MensajesBean.addErrorMsg(MSG_ID, "No se encontró el rango");
				}
			} else {
				MensajesBean.addErrorMsg(MSG_ID, "Debe llenar todos los campos");
			}
		} catch (Exception ex) {
			logger.error("Error al asignar el código al rango seleccionado", ex);
			MensajesBean.addErrorMsg(MSG_ID, "Error al asignar el código al rango seleccionado");
		}
	}

	// Método que actualiza cada rango
	private void actualizaCadaRando(RangoSerieNng rango) {
		try {
			logger.debug("Comienza a generar los códigos de cada rango");

			String tipoProveedor = proveedorSelected.getTipoProveedor().getCdg();
			logger.debug("tipo de proveedor:" + tipoProveedor);
			// Obtiene la lista de códigos del PST
			List<CatalogoCodigosPst> listaCodigos = null;
			if (tipoProveedor.equalsIgnoreCase(TipoProveedor.COMERCIALIZADORA)) {
				listaCodigos = nngFacade.findCodigosPstByIdProveedorAndTipo(proveedorSelected.getId(),
						new BigDecimal(CatalogoTipoCodigo.IDA_ID));
			} else {
				listaCodigos = nngFacade.findCodigosPstByIdProveedorAndTipo(proveedorSelected.getId(),
						new BigDecimal(CatalogoTipoCodigo.IDO_ID));
			}
			logger.debug("Tamaño de la lista de códigos:" + listaCodigos.size());
			if (rango != null && rango.getId() != null) {
				if (tipoProveedor.equalsIgnoreCase(TipoProveedor.COMERCIALIZADORA)) {
					// Si es comencializador, obtiene el IDA
					if (proveedorSelected.getIda() != null) {
						int ida = proveedorSelected.getIda().intValue();
						// se busca el código de la lista que coincida con el ida que tiene en el campo
						// ida el proveedor
						for (CatalogoCodigosPst codigo : listaCodigos) {
							if (codigo.getTipoCodigo().getTipoCodigo().equalsIgnoreCase(CatalogoTipoCodigo.IDA_STR)) {
								int idaCatCode = codigo.getCodigo().intValue();
								if (idaCatCode == ida) {
									// asigna el código al rango
									rango.setIdCodigo(codigo);
									logger.debug("IDA comparado");
									break;
								}
							}
						}
					} else {
						// Se realizará el cambio de código con el ida que encuentre en la lista sin
						// comparación porque el campo está vacío
						MensajesBean.addInfoMsg(MSG_ID,
								"El proveedor selecciona es comercializadora y no tiene ida en el campo de ida del PST");
						for (CatalogoCodigosPst codigo : listaCodigos) {
							if (codigo.getTipoCodigo().getTipoCodigo().equalsIgnoreCase(CatalogoTipoCodigo.IDA_STR)) {
								rango.setIdCodigo(codigo);
								logger.debug("IDA sin comparar");
								break;
							}
						}
					}
				} else {
					// Si es Ambos o Concesionario, obtiene IDO
					if (proveedorSelected.getIdo() != null) {
						int ido = proveedorSelected.getIdo().intValue();
						// se busca el código de la lista que coincida con el ido que tiene en el campo
						// ida el proveedor
						for (CatalogoCodigosPst codigo : listaCodigos) {
							if (codigo.getTipoCodigo().getTipoCodigo().equalsIgnoreCase(CatalogoTipoCodigo.IDO_STR)) {
								int idoCatCode = codigo.getCodigo().intValue();
								if (idoCatCode == ido) {
									// asigna el código al rango
									rango.setIdCodigo(codigo);
									logger.debug("IDO comparado");
									break;
								}
							}
						}
					} else {
						MensajesBean.addInfoMsg(MSG_ID,
								"El proveedor selecciona es concesionario o ambos y no tiene ido en el campo de ido del PST");
						for (CatalogoCodigosPst codigo : listaCodigos) {
							if (codigo.getTipoCodigo().getTipoCodigo().equalsIgnoreCase(CatalogoTipoCodigo.IDO_STR)) {
								rango.setIdCodigo(codigo);
								logger.debug("IDO sin comparar");
								break;
							}
						}
					}
				}
				// Guarda el rango
				logger.debug("el codigo que se agregará:" + rango.getIdCodigo().getCodigo() + "con id:"
						+ rango.getIdCodigo().getId());
				nngFacade.saveRangoSerie(rango);
				MensajesBean.addInfoMsg(MSG_ID, "Se guardó con éxito");
			} else {
				MensajesBean.addErrorMsg(MSG_ID, "No se encontró el rango");
			}

		} catch (Exception ex) {
			logger.error("Error al asignar el código al rango seleccionado", ex);
			MensajesBean.addErrorMsg(MSG_ID, "Error al asignar el código al rango seleccionado");
		}
	}

	/**
	 * Metodo que permite obtener el valor
	 * 
	 * @return listaProveedores
	 */
	public List<Proveedor> getListaProveedores() {
		return listaProveedores;
	}

	/**
	 * Método que permite agregar el valor
	 * 
	 * @param listaProveedores the listaProveedores to set
	 */
	public void setListaProveedores(List<Proveedor> listaProveedores) {
		this.listaProveedores = listaProveedores;
	}

	/**
	 * Metodo que permite obtener el valor
	 * 
	 * @return proveedorSelected
	 */
	public Proveedor getProveedorSelected() {
		return proveedorSelected;
	}

	/**
	 * Método que permite agregar el valor
	 * 
	 * @param proveedorSelected the proveedorSelected to set
	 */
	public void setProveedorSelected(Proveedor proveedorSelected) {
		this.proveedorSelected = proveedorSelected;
	}

	/**
	 * Metodo que permite obtener el valor
	 * 
	 * @return listaClaves
	 */
	public List<ClaveServicio> getListaClaves() {
		return listaClaves;
	}

	/**
	 * Método que permite agregar el valor
	 * 
	 * @param listaClaves the listaClaves to set
	 */
	public void setListaClaves(List<ClaveServicio> listaClaves) {
		this.listaClaves = listaClaves;
	}

	/**
	 * Metodo que permite obtener el valor
	 * 
	 * @return claveSelected
	 */
	public ClaveServicio getClaveSelected() {
		return claveSelected;
	}

	/**
	 * Método que permite agregar el valor
	 * 
	 * @param claveSelected the claveSelected to set
	 */
	public void setClaveSelected(ClaveServicio claveSelected) {
		this.claveSelected = claveSelected;
	}

	/**
	 * Metodo que permite obtener el valor
	 * 
	 * @return sna
	 */
	public String getSna() {
		return sna;
	}

	/**
	 * Método que permite agregar el valor
	 * 
	 * @param sna the sna to set
	 */
	public void setSna(String sna) {
		this.sna = sna;
	}

	/**
	 * Metodo que permite obtener el valor
	 * 
	 * @return numInicial
	 */
	public String getNumInicial() {
		return numInicial;
	}

	/**
	 * Método que permite agregar el valor
	 * 
	 * @param numInicial the numInicial to set
	 */
	public void setNumInicial(String numInicial) {
		this.numInicial = numInicial;
	}

	/**
	 * Metodo que permite obtener el valor
	 * 
	 * @return numFinal
	 */
	public String getNumFinal() {
		return numFinal;
	}

	/**
	 * Método que permite agregar el valor
	 * 
	 * @param numFinal the numFinal to set
	 */
	public void setNumFinal(String numFinal) {
		this.numFinal = numFinal;
	}

	/**
	 * Metodo que permite obtener el valor
	 * 
	 * @return msgId
	 */
	public static String getMsgId() {
		return MSG_ID;
	}

}
