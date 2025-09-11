
package mx.ift.sns.web.backend.util;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import mx.ift.sns.modelo.nng.ClaveServicio;
import mx.ift.sns.modelo.nng.RangoSerieNng;
import mx.ift.sns.modelo.nng.RangoSerieNngPK;
import mx.ift.sns.modelo.series.EstadoRango;
import mx.ift.sns.modelo.series.IRangoSerie;
import mx.ift.sns.negocio.nng.INumeracionNoGeograficaFacade;
import mx.ift.sns.utils.series.RangosSeriesUtil;

/**
 * Clase que contiene métodos necesarios para fraccionar rangos NNG
 *
 */
public class FraccionesDeRangos implements Serializable {

	/**
	 * Objeto único de clase
	 */
	private static final long serialVersionUID = 3878608567685531515L;

	/** Logger de la clase. */
	private static final Logger LOGGER = LoggerFactory.getLogger(FraccionesDeRangos.class);

	/**
	 * Indica la cantidad de rango que se ha de fraccionar a partir del número
	 * inicial.
	 */
	private String cantidad = "1";

	/** Indica el primer número de la serie o rango a fraccionar. */
	private String numInicial = "";

	/** Indica el último numero reservado para la serie o rango fraccionado. */
	private int numFinal = 0;

	/** Lista de fracciones sobre una serie o rango seleccionadas. */
	private List<IRangoSerie> listaRangosFracciones;

	/** Rango seleccionado para fraccionar. */
	private RangoSerieNng rangoAFraccionar;

	/** Fracción de rango en la tabla de Fracciones. */
	private RangoSerieNng rangoFraccionado;

	/**
	 * Lista de fracciones sobre una serie o rangos resultado de las fracciones
	 * indicadas.
	 */
	private List<RangoSerieNng> listaRangoFraccionados;

	/** Lista de Fracciones por Rango. */
	private HashMap<String, List<IRangoSerie>> fraccionesByRango;

	/** Indica si estamos actualizando los campos al editar la solicitud. */
	private boolean actualizandoCampos = false;

	private HashMap<String, String> error;

	/** Facade de Servicios de Numeración No Geográfica. */
	private INumeracionNoGeograficaFacade nngFacade;

	/** Rango Seleccionado de la lista de Rangos. */
	private RangoSerieNng rangoSeleccionado;
	/** Lista de fracciones guardadas **/
	private List<RangoSerieNng> listaFraccionesGuardados;

	/**
	 * Constructor
	 */
	public FraccionesDeRangos() {

	}

	/** Método invocado al cambiar el checkbox de 'Fraccionar'. */
	public void seleccionUsarFraccionamiento() {
		cantidad = "1";
		numInicial = "0";
		numFinal = 0;
		fraccionesByRango = new HashMap<>(1);
		error = new HashMap<>(1);
		listaRangosFracciones = new ArrayList<>();
	}

	/** Agrega un rango para su fraccionamiento. */
	public void agregarPorFraccionar(boolean tieneFraccionamiento) {
		try {
			if (rangoSeleccionado != null) {
				if (tieneFraccionamiento) {
					listaRangosFracciones.add(rangoSeleccionado);
					rangoAFraccionar = rangoSeleccionado;
				}
			} else {
				error.put("Es necesario seleccionar un rango.", null);
			}
		} catch (Exception e) {
			LOGGER.error("Error inesperado", e);
			error.put("", "Error en BDDD.");
		}
	}

	/**
	 * Realiza validaciones para comprobar que se puede agregar el rango
	 * seleccionado para cesión con fraccionamiento.
	 * 
	 * @return True si se puede agregar el rango a la tabla rangos a ceder.
	 * @throws Exception en caso de error.
	 */
	public boolean validarRangoConFraccionamiento() throws Exception {
		// Solo es posible ceder Rangos asignados

		if (!rangoSeleccionado.getEstatus().getCodigo().equals(EstadoRango.ASIGNADO)) {
			error.put("El rango no esta en estatus disponible ", "");
			return false;
		}
		return true;
	}

	/**
	 * Método invocado al seleccionar un rango a fraccionar en la tabla de rangos
	 * para fraccionar.
	 * 
	 * @param event SelectEvent
	 */
	public void seleccionRangoAFraccionar() {
		try {
			if (rangoAFraccionar != null) {
				if (LOGGER.isDebugEnabled()) {

				}
				String key = rangoAFraccionar.getIdentificadorRango();
				if (!fraccionesByRango.containsKey(key)) {
					fraccionesByRango.put(key, new ArrayList<IRangoSerie>(1));
				}

				listaRangoFraccionados = ajustarFraccionesRango(rangoAFraccionar);
			} else {
				error.put("Es necesario seleccionar un rango.", "");
			}
		} catch (Exception e) {
			LOGGER.error("Error inesperado", e);
			error.put("", "Error en BDDD.");
		}
	}

	/**
	 * Método invocado al modificar los campos de texto 'Cantidad' y 'Num.Incial'.
	 */
	public int calcularFinalRango() {
		try {

			// Los validadores de TXT_Cantidad y TXT_NumInicial en Client-Side nos aseguran
			// valores correctos.
			int cantidad = (Integer.valueOf(this.cantidad));
			int inicio = (Integer.valueOf(this.numInicial));

			numFinal = (cantidad + inicio) - 1; // Restamos siempre 1 por que el cero cuenta
		} catch (Exception e) {
			LOGGER.error("Error inesperado", e);
			error.put("", "Error en BDDD.");
			cantidad = "1";
			numFinal = 0;
		}
		return numFinal;
	}

	/** Método invocado al pulsar el botón 'Fraccionar'. */
	public void aplicarFraccionamiento() {

		try {
			if (rangoAFraccionar != null) {
				if (numFinal != 0) {
					RangoSerieNng fraccion = new RangoSerieNng();
					fraccion.setNumInicio(StringUtils.leftPad(String.valueOf(numInicial), 4, '0'));
					fraccion.setNumFinal(StringUtils.leftPad(String.valueOf(numFinal), 4, '0'));
					fraccion.setSerie(rangoAFraccionar.getSerie());
					fraccion.setId(rangoAFraccionar.getId());

					// Comprobamos que la numeración esté dentro del rango
					if ((Integer.valueOf(numInicial).intValue() >= rangoAFraccionar.getNumInicioAsInt())
							&& (numFinal <= rangoAFraccionar.getNumFinalAsInt())) {

						// Comprobamos que no se intente hacer una fracción con toda la franja del rango
						if ((Integer.valueOf(numInicial).intValue() == rangoAFraccionar.getNumInicioAsInt())
								&& (numFinal == rangoAFraccionar.getNumFinalAsInt())) {
							error.put("No se puede realizar una fracción de " + "la totalidad del rango.", null);

						} else {
							// Comprobamos que la franja no este ocupada ya por otra fracción del mismo
							// rango
							if (RangosSeriesUtil.fraccionRangoOcupado(fraccion, fraccionesByRango)) {
								error.put("La numeración a ceder " + "ya existe en otra fracción.", null);

							} else {

								// Si estamos actualizando campos no es necesario volver a cargar la fracción.
								RangoSerieNng rangoActualizado = null;
								if (!actualizandoCampos) {
									// Volvemos a comprobar el estado del rango ya que no se modifica hasta que
									// no se agrega un fraccionamiento y mientras tanto ha podido ser reservado
									// por otro agente.
									rangoActualizado = nngFacade.getRangoSerie(
											rangoAFraccionar.getId().getIdClaveServicio(),
											rangoAFraccionar.getId().getSna(), rangoAFraccionar.getNumInicio(),
											rangoAFraccionar.getAsignatario());

								} else {
									// Si estamos actualizando campos el Rango ya está actualizado.
									rangoActualizado = rangoAFraccionar;
								}

								// Si estamos actualizando campos los rangos sí estarán reservados, pero se
								// trata
								// solo de volver a pintarlos en la tabla. Si no, se trata de un fraccionamiento
								// nuevo que hay que validar.
								if (rangoActualizado.getEstatus().getCodigo().equals(EstadoRango.ASIGNADO)
										|| actualizandoCampos) {

									// Clonamos el rango original para mantener los mismos valores.
									fraccion = (RangoSerieNng) rangoAFraccionar.clone();

									// Usamos el mismo id para que nos dé la misma Key en la hashmap de fracciones.
									fraccion.getId().setId(rangoAFraccionar.getId().getId());

									// Al clonar hemos vuelto a los valores inicial y final del origianl, los
									// rehacemos.
									fraccion.setNumInicio(StringUtils.leftPad(String.valueOf(numInicial), 4, '0'));
									fraccion.setNumFinal(StringUtils.leftPad(String.valueOf(numFinal), 4, '0'));
									fraccion.setEstatus(nngFacade.getEstadoRangoByCodigo(EstadoRango.AFECTADO));
									fraccion.setSolicitud(rangoAFraccionar.getSolicitud());
									if (rangoAFraccionar.getIdCodigo() != null) {
										fraccion.setIdCodigo(rangoAFraccionar.getIdCodigo());
									} else {
										fraccion.setIdCodigo(rangoAFraccionar.getAsignatario().getCodigosPst().get(0));
									}
									// Agregamos la fracción por su serie
									String key = fraccion.getIdentificadorRango();
									if (!fraccionesByRango.containsKey(key)) {
										fraccionesByRango.put(key, new ArrayList<IRangoSerie>(1));
									}
									fraccionesByRango.get(key).add(fraccion);

									// Organizamos las fracciones de la tabla.
									listaRangoFraccionados = ajustarFraccionesRango(rangoAFraccionar);
								} else {
									error.put("El rango no esta disponible, estado: "
											+ rangoActualizado.getEstatus().getDescripcion(), "");
									LOGGER.error("El rango no esta disponible, estado: "
											+ rangoActualizado.getEstatus().getDescripcion());
								}
							}
						}
					} else {
						error.put("La numeración introducida no corresponde a la franja del rango.", "");
						LOGGER.error("La numeración introducida no corresponde a la franja del rango.");
					}
				} else {
					error.put("Introduzca la numeración a fraccionar", "");
					LOGGER.error("Introduzca la numeración a fraccionar");
				}
			} else {
				error.put("Seleccione un rango para fraccionar", "");
				LOGGER.error("Seleccione un rango para fraccionar");
			}
		} catch (Exception e) {
			LOGGER.error("Error inesperado", e);
			error.put("", "Error en BDDD.");
		}
	}

	/**
	 * Organiza las fracciones hechas sobre un rango.
	 * 
	 * @param pRango Rango original fraccionado
	 * @return Lista de fracciones sobre el rango original
	 * @throws Exception en caso de error.
	 */
	private List<RangoSerieNng> ajustarFraccionesRango(RangoSerieNng pRango) throws Exception {

		// Lista de fracciones sobre un mismo rango
		List<IRangoSerie> fraccionesSerie = fraccionesByRango.get(pRango.getIdentificadorRango());

		// Estatus Asignado para los rangos Ficticios
		EstadoRango statusAsignado = nngFacade.getEstadoRangoByCodigo(EstadoRango.ASIGNADO);

		if (!fraccionesSerie.isEmpty()) {
			List<IRangoSerie> fraccionesIRango = RangosSeriesUtil.getFracciones(fraccionesSerie, pRango,
					statusAsignado);

			List<RangoSerieNng> fracciones = RangosSeriesUtil.castListaRangoSerieNNG(fraccionesIRango);

			// Añadimos id's ficticios para poder hacer selección en las tablas
			int counter = 0;
			for (RangoSerieNng rango : fracciones) {
				rango.getId().setId(new BigDecimal(counter));

				counter++;
			}
			return fracciones;
		} else {
			return new ArrayList<RangoSerieNng>();
		}
	}

	public boolean guardaFracciones(List<RangoSerieNng> rangosFraccionadosPorGuardar) {
		try {
			listaFraccionesGuardados = new ArrayList<RangoSerieNng>();
			for (RangoSerieNng rango : rangosFraccionadosPorGuardar) {
				// guarda rangos nuevos
				EstadoRango estatusRango = new EstadoRango();
				estatusRango.setCodigo(EstadoRango.ASIGNADO);

				rango.setEstatus(estatusRango);
				ClaveServicio clave = rango.getClaveServicio();
				BigDecimal sna = rango.getSna();
				rango.setId(new RangoSerieNngPK());
				rango.getId().setIdClaveServicio(clave.getCodigo());
				rango.getId().setSna(sna);
				listaFraccionesGuardados.add(nngFacade.saveRangoSerie(rango));

			}
			// Borra rango anterior
			nngFacade.removeRango(rangoAFraccionar);
			return true;
		} catch (Exception e) {
			error.put("Error al guardar el fraccionamiento", "");
			LOGGER.error("Error al guardar el fraccionamiento", e);
			return false;
		}
	}

	/**
	 * Metodo que permite obtener el valor
	 * 
	 * @return cantidad
	 */
	public String getCantidad() {
		return cantidad;
	}

	/**
	 * Método que permite agregar el valor
	 * 
	 * @param cantidad the cantidad to set
	 */
	public void setCantidad(String cantidad) {
		this.cantidad = cantidad;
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
	public int getNumFinal() {
		return numFinal;
	}

	/**
	 * Método que permite agregar el valor
	 * 
	 * @param numFinal the numFinal to set
	 */
	public void setNumFinal(int numFinal) {
		this.numFinal = numFinal;
	}

	/**
	 * Metodo que permite obtener el valor
	 * 
	 * @return listaRangosFracciones
	 */
	public List<IRangoSerie> getListaRangosFracciones() {
		return listaRangosFracciones;
	}

	/**
	 * Método que permite agregar el valor
	 * 
	 * @param listaRangosFracciones the listaRangosFracciones to set
	 */
	public void setListaRangosFracciones(List<IRangoSerie> listaRangosFracciones) {
		this.listaRangosFracciones = listaRangosFracciones;
	}

	/**
	 * Metodo que permite obtener el valor
	 * 
	 * @return rangoAFraccionar
	 */
	public RangoSerieNng getRangoAFraccionar() {
		return rangoAFraccionar;
	}

	/**
	 * Método que permite agregar el valor
	 * 
	 * @param rangoAFraccionar the rangoAFraccionar to set
	 */
	public void setRangoAFraccionar(RangoSerieNng rangoAFraccionar) {
		this.rangoAFraccionar = rangoAFraccionar;
	}

	/**
	 * Metodo que permite obtener el valor
	 * 
	 * @return rangoFraccionado
	 */
	public RangoSerieNng getRangoFraccionado() {
		return rangoFraccionado;
	}

	/**
	 * Método que permite agregar el valor
	 * 
	 * @param rangoFraccionado the rangoFraccionado to set
	 */
	public void setRangoFraccionado(RangoSerieNng rangoFraccionado) {
		this.rangoFraccionado = rangoFraccionado;
	}

	/**
	 * Metodo que permite obtener el valor
	 * 
	 * @return listaRangoFraccionados
	 */
	public List<RangoSerieNng> getListaRangoFraccionados() {
		return listaRangoFraccionados;
	}

	/**
	 * Método que permite agregar el valor
	 * 
	 * @param listaRangoFraccionados the listaRangoFraccionados to set
	 */
	public void setListaRangoFraccionados(List<RangoSerieNng> listaRangoFraccionados) {
		this.listaRangoFraccionados = listaRangoFraccionados;
	}

	/**
	 * Metodo que permite obtener el valor
	 * 
	 * @return fraccionesByRango
	 */
	public HashMap<String, List<IRangoSerie>> getFraccionesByRango() {
		return fraccionesByRango;
	}

	/**
	 * Método que permite agregar el valor
	 * 
	 * @param fraccionesByRango the fraccionesByRango to set
	 */
	public void setFraccionesByRango(HashMap<String, List<IRangoSerie>> fraccionesByRango) {
		this.fraccionesByRango = fraccionesByRango;
	}

	/**
	 * Metodo que permite obtener el valor
	 * 
	 * @return actualizandoCampos
	 */
	public boolean isActualizandoCampos() {
		return actualizandoCampos;
	}

	/**
	 * Método que permite agregar el valor
	 * 
	 * @param actualizandoCampos the actualizandoCampos to set
	 */
	public void setActualizandoCampos(boolean actualizandoCampos) {
		this.actualizandoCampos = actualizandoCampos;
	}

	/**
	 * Metodo que permite obtener el valor
	 * 
	 * @return error
	 */
	public HashMap<String, String> getError() {
		return error;
	}

	/**
	 * Método que permite agregar el valor
	 * 
	 * @param error the error to set
	 */
	public void setError(HashMap<String, String> error) {
		this.error = error;
	}

	/**
	 * Metodo que permite obtener el valor
	 * 
	 * @return nngFacade
	 */
	public INumeracionNoGeograficaFacade getNngFacade() {
		return nngFacade;
	}

	/**
	 * Método que permite agregar el valor
	 * 
	 * @param nngFacade the nngFacade to set
	 */
	public void setNngFacade(INumeracionNoGeograficaFacade nngFacade) {
		this.nngFacade = nngFacade;
	}

	/**
	 * Metodo que permite obtener el valor
	 * 
	 * @return rangoSeleccionado
	 */
	public RangoSerieNng getRangoSeleccionado() {
		return rangoSeleccionado;
	}

	/**
	 * Método que permite agregar el valor
	 * 
	 * @param rangoSeleccionado the rangoSeleccionado to set
	 */
	public void setRangoSeleccionado(RangoSerieNng rangoSeleccionado) {
		this.rangoSeleccionado = rangoSeleccionado;
	}

	/**
	 * Metodo que permite obtener el valor
	 * 
	 * @return listaFraccionesGuardados
	 */
	public List<RangoSerieNng> getListaFraccionesGuardados() {
		return listaFraccionesGuardados;
	}

	/**
	 * Método que permite agregar el valor
	 * 
	 * @param listaFraccionesGuardados the listaFraccionesGuardados to set
	 */
	public void setListaFraccionesGuardados(List<RangoSerieNng> listaFraccionesGuardados) {
		this.listaFraccionesGuardados = listaFraccionesGuardados;
	}

}
