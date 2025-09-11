package mx.ift.sns.web.backend.ng.asignacion;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import javax.faces.event.ActionEvent;

import org.primefaces.context.RequestContext;
import org.primefaces.event.SelectEvent;
import org.primefaces.event.ToggleSelectEvent;
import org.primefaces.event.UnselectEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import mx.ift.sns.modelo.central.Central;
import mx.ift.sns.modelo.ng.NumeracionSolicitada;
import mx.ift.sns.modelo.ng.SolicitudAsignacion;
import mx.ift.sns.modelo.ot.Region;
import mx.ift.sns.modelo.pst.Proveedor;
import mx.ift.sns.modelo.pst.TipoModalidad;
import mx.ift.sns.modelo.pst.TipoProveedor;
import mx.ift.sns.modelo.pst.TipoRed;
import mx.ift.sns.modelo.pst.TipoRedModalidad;
import mx.ift.sns.modelo.solicitud.EstadoSolicitud;
import mx.ift.sns.negocio.exceptions.RegistroModificadoException;
import mx.ift.sns.negocio.ng.INumeracionGeograficaService;
import mx.ift.sns.web.backend.common.Errores;
import mx.ift.sns.web.backend.common.MensajesBean;
import mx.ift.sns.web.backend.components.TabWizard;
import mx.ift.sns.web.backend.components.Wizard;
import mx.ift.sns.web.backend.selectablemodels.NumeracionSeleccionadaNgModel;

/**
 * Asignacion de Numeracion.
 */
public class NumeracionAsignacionNgTab extends TabWizard {

    /** Serial uid. */
    private static final long serialVersionUID = -6977772487921944690L;

    /** Logger de la clase. */
    private static final Logger LOGGER = LoggerFactory.getLogger(NumeracionAsignacionNgTab.class);

    /** Servicio de numeracion geografica. */
    private INumeracionGeograficaService ngService;

    /** Campo solicitud asignación. */
    private SolicitudAsignacion solicitud;

    /** Indicador guardado. */
    private boolean guardado;

    /** Lista que contiene los posibles tipo de red con su modalidad. */
    private List<TipoRedModalidad> listaTiposRedModalidad;

    /** Lista que contiene las zonas/regiones que vienen del catalogo de regiones CAT_REGION. */
    private List<Region> listaZonas;

    /** Numeración solicitada. */
    private NumeracionSolicitada numeracionSolicitada;

    /** Seleccion multiple tabla resumen. */
    private List<NumeracionSolicitada> selectedNumeracionSolicitada;

    /** Data model tabla resumen. */
    private NumeracionSeleccionadaNgModel numeracionesSolicitadas;

    /** Lista de concesionarios. */
    private List<Proveedor> listaConcesionarios;

    /** IDO seleccionado. */
    private String ido;

    /** Total fijo. Actualizar al dar añadir. */
    private long totalFijo;

    /** Total movil. Actualizar al dar añadir. */
    private long totalMovil;

    /** Total cpp. Actualizar al dar añadir. */
    private long totalCpp;

    /** Total mpp. Actualizar al dar añadir. */
    private long totalMpp;

    /** Total numeraciones. Actualizar al dar añadir. */
    private long totalNum;

    /** Total registros. Actualizar al dar añadir. */
    private long totalReg;

    /** Escenario asignacion. */
    private int tipoEscenarioAsignacion;

    /** Habilita boton guardar. */
    private boolean habilitarGuardar = false;

    /** Habilita boton guardar cambios. */
    private boolean habilitarEditar = false;
    
    /** Habilita boton agregar. */
    private boolean habilitarAgregar = true;

    /** Se encarga de guardar el número de registros por página al cargar la misma. */
    private int registroPorPagina;

    /**
     * Constructor para cargar los datos genereales.
     * @param pBeanPadre bean del padre
     * @param ngService servicio
     * @throws Exception excepcion
     */
    public NumeracionAsignacionNgTab(Wizard pBeanPadre, INumeracionGeograficaService ngService) {

        LOGGER.debug("NumeracionAsignacionTab");

        guardado = false;
        setWizard(pBeanPadre);
        this.ngService = ngService;

        listaTiposRedModalidad = new ArrayList<TipoRedModalidad>();
        listaZonas = new ArrayList<Region>();
        listaConcesionarios = new ArrayList<Proveedor>();

        numeracionSolicitada = new NumeracionSolicitada();

        selectedNumeracionSolicitada = new ArrayList<NumeracionSolicitada>();

        totalCpp = 0;
        totalFijo = 0;
        totalMovil = 0;
        totalMpp = 0;
        totalNum = 0;
        totalReg = 0;

        habilitarGuardar = false;
        habilitarEditar = false;
        habilitarAgregar = true;
        guardado = false;
    }

    @Override
    public void resetTab() {

        LOGGER.debug("");

        solicitud = new SolicitudAsignacion();
        numeracionSolicitada = new NumeracionSolicitada();
        listaTiposRedModalidad = new ArrayList<TipoRedModalidad>();
        listaZonas = new ArrayList<Region>();
        selectedNumeracionSolicitada = new ArrayList<NumeracionSolicitada>();
        listaConcesionarios = new ArrayList<Proveedor>();

        this.setSummaryError(null);

        habilitarEditar = false;
        habilitarAgregar = true;
		
    }

    /**
     * Método que válida si hay numeración solicitada.
     * @return boolean valida
     */
    public boolean isValido() {
        return solicitud.getNumeracionSolicitadas().size() > 0;
    }

    /**
     * Boton de salvar numeracion solicitada.
     * @return true/false
     */
    public boolean guardar() {
        try {

            // Guardamos la solicitud y recargamos los datos de la pestaña
            solicitud = ngService.saveSolicitudAsignacion(solicitud);
            this.getWizard().setSolicitud(solicitud);

            numeracionesSolicitadas = new NumeracionSeleccionadaNgModel(solicitud.getNumeracionSolicitadas());

            StringBuilder sBuilder = new StringBuilder();
            sBuilder.append(MensajesBean.getTextoResource("manual.generales.exito.guardar")).append(" ");
            sBuilder.append(solicitud.getId());
            MensajesBean.addInfoMsg("MSG_Numeracion", sBuilder.toString(), "");

            guardado = true;
            habilitarEditar = false;
            habilitarAgregar = true;
            limpiarDatosNumeracion();
            selectedNumeracionSolicitada = new ArrayList<NumeracionSolicitada>();
        } catch (RegistroModificadoException rme) {
            MensajesBean.addErrorMsg("MSG_Numeracion", Errores.ERROR_0015);
            return false;
        } catch (Exception e) {
            LOGGER.error("error", e);

            MensajesBean.addErrorMsg("MSG_Numeracion", MensajesBean.getTextoResource("manual.generales.error.guardar"),
                    "");
            guardado = false;
        }

        return guardado;
    }

    @Override
    public String getMensajeError() {
        return MensajesBean.getTextoResource("manual.generales.necesario.guardar");
    }

    @Override
    public boolean isRetroceder() {
        getWizard().setSolicitud(solicitud);
        return super.isRetroceder();
    }

    @Override
    public boolean isAvanzar() {
        boolean res = false;
        if (this.isTabHabilitado()) {
            if (isValido()) {
                if (guardado) {
                    return true;
                } else {
                    this.setSummaryError(Errores.getDescripcionError(Errores.ERROR_0008));
                    return false;
                }
            } else {
                this.setSummaryError("No hay numeraciones seleccionadas.");
                return false;
            }
        } else {
            res = true;
        }
        return res;
    }

    @Override
    public void actualizaCampos() {

        LOGGER.debug("");
        solicitud = (SolicitudAsignacion) getWizard().getSolicitud();
        try {
        	//Modalidades
            if (this.solicitud.getProveedorSolicitante() != null) {
                listaTiposRedModalidad.clear();
                if (this.solicitud.getProveedorSolicitante().getTipoRed().getCdg().equals(TipoRed.AMBAS)) {
                	listaTiposRedModalidad = this.ngService.findAllTipoRedModalidad();
                } else {
                    listaTiposRedModalidad = this.ngService.findTipoRedModalidadByTipoRed(this.solicitud.getProveedorSolicitante().getTipoRed().getCdg());
                }
                numeracionSolicitada.setIdoPnn(Objects.nonNull(this.solicitud.getProveedorSolicitante().getIdo())
                ? this.solicitud.getProveedorSolicitante().getIdo() : this.solicitud.getProveedorSolicitante().getIda());
            }

            //Tipo Escenario
            if (this.solicitud.getProveedorSolicitante().getTipoProveedor().getCdg().equals(TipoProveedor.CONCESIONARIO)) {
                tipoEscenarioAsignacion = 1;
            } else if (this.solicitud.getProveedorSolicitante().getTipoProveedor().getCdg().equals(TipoProveedor.COMERCIALIZADORA)) {
                tipoEscenarioAsignacion = 2;
            } else {
                tipoEscenarioAsignacion = 3;
            }
            
            //Zonas
            listaZonas = this.ngService.findRegionesWithOutFirst();

            // Cargamos los combos
            TipoProveedor tipoProveedor = new TipoProveedor();
            tipoProveedor.setCdg(this.solicitud.getProveedorSolicitante().getTipoProveedor().getCdg());

            // Cargamos la tabla de numeraciones solicitadas
            List<NumeracionSolicitada> numsSolicitadasAux = new ArrayList<NumeracionSolicitada>();

            numsSolicitadasAux = ngService.getNumeracionesSolicitadas(solicitud.getId());

            solicitud.setNumeracionSolicitadas(numsSolicitadasAux);

            numeracionesSolicitadas = new NumeracionSeleccionadaNgModel(solicitud.getNumeracionSolicitadas());

            // Si la solicitud ya tiene numeraciones solicitadas las guardamos con el IDO/IDA seteado.
            if (numeracionesSolicitadas.getRowCount() > 0) {
                solicitud = ngService.saveSolicitudAsignacion(solicitud);
                this.getWizard().setSolicitud(solicitud);
                habilitarGuardar = true;
                guardado = true;
            }

            // Cargamos los totales de la tabla
            sumTotales(solicitud.getNumeracionSolicitadas());

            totalReg = solicitud.getNumeracionSolicitadas().size();
            RequestContext requestContext = RequestContext.getCurrentInstance();
			requestContext.execute("PF('wvtbl_resumen').clearFilters()");
			requestContext.execute("PF('wvtbl_resumen').filter()");
            
        } catch (RegistroModificadoException rme) {
            MensajesBean.addErrorMsg("MSG_Numeracion", Errores.ERROR_0015);
        } catch (Exception e) {
            LOGGER.error("Se ha producido un error al cargar la pestaña de numeración: " + e);
            MensajesBean.addErrorMsg("MSG_Numeracion", Errores.ERROR_0004);
        }

    }

    /**
     * Autocomplete del combo de centrales destino.
     * @param query nombre central
     * @return lista central
     * @throws Exception error
     */
    public List<Central> completeCentralDestino(String query) throws Exception {

        List<Central> result = new ArrayList<Central>();

        if(!query.isEmpty() || query.compareTo("") != 0)
            result = ngService.findAllCentralesByName(query);

        return result;

    }

    /**
     * Suma de los totales de la tabla.
     * @param numeracionSolicitadas List<NumeracionSolicitada>
     */
    private void sumTotales(List<NumeracionSolicitada> numeracionSolicitadas) {
        LOGGER.debug("");
        totalCpp = 0;
        totalFijo = 0;
        totalMovil = 0;
        totalMpp = 0;
        totalNum = 0;
        totalReg = 0;

        totalReg = numeracionSolicitadas.size();

        for (int i = 0; i < numeracionSolicitadas.size(); i++) {
            NumeracionSolicitada dato = numeracionSolicitadas.get(i);
            if (dato.getTipoRed().getCdg().equals(TipoRed.MOVIL)) {
                totalMovil = totalMovil + dato.getCantSolicitada().longValue();
                if (dato.getTipoModalidad().getCdg().equals(TipoModalidad.MPP)) {
                    totalMpp = totalMpp + dato.getCantSolicitada().longValue();
                } else if (dato.getTipoModalidad().getCdg().equals(TipoModalidad.CPP)) {
                    totalCpp = totalCpp + dato.getCantSolicitada().longValue();
                }
            } else if (dato.getTipoRed().getCdg().equals(TipoRed.FIJA)) {
                totalFijo = totalFijo + dato.getCantSolicitada().longValue();
            }

            totalNum += dato.getCantSolicitada().longValue();
        }

    }

    /**
     * Agrega una numeracion seleccionada a la tabla Resumen.
     */
    public void agregarAction() {
        LOGGER.debug("");

        if (validarNumeracion()) {

            if (tipoEscenarioAsignacion == 1) {
                numeracionSolicitada.setIdoPnn(solicitud.getProveedorSolicitante().getIdo());
                numeracionSolicitada.setIdaPnn(solicitud.getProveedorSolicitante().getIdo());
            } else if (tipoEscenarioAsignacion == 2) {
                numeracionSolicitada.setIdoPnn(numeracionSolicitada.getConcesionario().getIdo());
                numeracionSolicitada.setIdaPnn(solicitud.getProveedorSolicitante().getIda());

            } else if (tipoEscenarioAsignacion == 3) {
                numeracionSolicitada.setIdaPnn(solicitud.getProveedorSolicitante().getIdo());
                if (numeracionSolicitada.getConcesionario() == null) {
                    numeracionSolicitada.setIdoPnn(solicitud.getProveedorSolicitante().getIdo());
                }
            }

            numeracionSolicitada.setCantAsignada(new BigDecimal(0));

            numeracionSolicitada.setSolicitudAsignacion(solicitud);
            NumeracionSolicitada numSolicitudAux = new NumeracionSolicitada();
            numSolicitudAux = numeracionSolicitada;
            numSolicitudAux.setId(null);

            solicitud.getNumeracionSolicitadas().add(numSolicitudAux);
            EstadoSolicitud estadoSolicitud = new EstadoSolicitud();
            estadoSolicitud.setCodigo(EstadoSolicitud.SOLICITUD_EN_TRAMITE);
            solicitud.setEstadoSolicitud(estadoSolicitud);

            numeracionesSolicitadas = new NumeracionSeleccionadaNgModel(solicitud.getNumeracionSolicitadas());
            sumTotales(solicitud.getNumeracionSolicitadas());

            limpiarDatosNumeracion();

            habilitarGuardar = true;
            habilitarEditar = false;
            habilitarAgregar = true;

            guardado = false;
        }

    }

    /**
     * Metodo encargado de limpiar los filtros de edicion de la numeracion.
     */
    private void limpiarDatosNumeracion() {

        LOGGER.debug("");

        // Limpiamos los datos
        numeracionSolicitada = new NumeracionSolicitada();
        numeracionSolicitada.setIdoPnn(Objects.nonNull(this.solicitud.getProveedorSolicitante().getIdo())
        ? this.solicitud.getProveedorSolicitante().getIdo(): this.solicitud.getProveedorSolicitante().getIda());


        selectedNumeracionSolicitada = new ArrayList<NumeracionSolicitada>();
        listaConcesionarios = new ArrayList<Proveedor>();
    }

    /**
     * Valida una numeracion seleccionada.
     * @return true/false
     */
    private boolean validarNumeracion() {
        LOGGER.debug("");

        boolean valido = true;

        if (numeracionSolicitada.getTipoRedModalidad() == null) {
            MensajesBean.addErrorMsg("MSG_Numeracion", "El campo 'Tipo modalidad' es obligatorio", "");
            valido = false;
        } 
        if (numeracionSolicitada.getCantSolicitada() == null) {
            MensajesBean.addErrorMsg("MSG_Numeracion", "El campo 'Cantidad numeraciones' es obligatorio", "");
            valido = false;
        }

        if (tipoEscenarioAsignacion == 2 && numeracionSolicitada.getConcesionario() == null) {
            MensajesBean.addErrorMsg("MSG_Numeracion", "El campo 'Concesionario de red' es obligatorio", "");
            valido = false;
        }

        return valido && !numeracionRepetida();
    }

    /**
     * Comprueba si una numeracion solicitada esta repetida.
     * @return true/false
     */
    private boolean numeracionRepetida() {
        LOGGER.debug("");

        String rowKey = (String) numeracionesSolicitadas.getRowKey(numeracionSolicitada);
        NumeracionSolicitada numeracionSolicitadaEncontrada = numeracionesSolicitadas.getRowData(rowKey);
        if (numeracionSolicitadaEncontrada != null && !Objects.equals(numeracionSolicitada.getId(), numeracionSolicitadaEncontrada.getId())) {
            MensajesBean.addErrorMsg("MSG_Numeracion",
                    "La numeración solicitada esta repetida. Por favor, seleccione otros datos", "");
            return true;
        }

        return false;
    }

    /**
     * Elimina una numeracion seleccionada a la tabla Resumen.
     * @param actionEvent ActionEvent
     * @throws Exception error
     */
    @SuppressWarnings("unchecked")
    public void eliminarAction(ActionEvent actionEvent) {

        LOGGER.debug("");

        try {
            for (int i = 0; i < selectedNumeracionSolicitada.size(); i++) {
                int index =foundIndex(selectedNumeracionSolicitada.get(i),  ((List<NumeracionSolicitada>) numeracionesSolicitadas.getWrappedData()));
                if (!tieneRangos(selectedNumeracionSolicitada.get(i))) {
                    int indexInSol= foundIndex(selectedNumeracionSolicitada.get(i), solicitud.getNumeracionSolicitadas());
                    solicitud.getNumeracionSolicitadas().remove(indexInSol);
                    guardado = false;
                } else {
                    MensajesBean
                            .addErrorMsg(
                                    "MSG_Numeracion",
                                    "No se puede eliminar la numeración solicitada de la fila " + String.valueOf(index)
                                            + " porqué ya tiene rangos de series asociados "
                                            + "en estado pendiente o asignado", "");
                }
            }

            EstadoSolicitud estadoSolicitud = new EstadoSolicitud();
            estadoSolicitud.setCodigo(EstadoSolicitud.SOLICITUD_EN_TRAMITE);
            solicitud.setEstadoSolicitud(estadoSolicitud);

            solicitud = ngService.saveSolicitudAsignacion(solicitud);
            this.getWizard().setSolicitud(solicitud);

            numeracionesSolicitadas = new NumeracionSeleccionadaNgModel(solicitud.getNumeracionSolicitadas());

            sumTotales(solicitud.getNumeracionSolicitadas());

            if (numeracionesSolicitadas.getRowCount() == 0) {
                habilitarGuardar = false;
            }

            limpiarDatosNumeracion();
            habilitarEditar = false;
            habilitarAgregar = true;
            RequestContext requestContext = RequestContext.getCurrentInstance();
            requestContext.execute("PF('wvtbl_resumen').filter()");

        } catch (RegistroModificadoException rme) {
            MensajesBean.addErrorMsg("MSG_Numeracion", Errores.ERROR_0015);

        } catch (Exception e) {
            LOGGER.error("error", e);

            MensajesBean.addErrorMsg("MSG_Numeracion", MensajesBean.getTextoResource("manual.generales.error.guardar"),
                    "");
            guardado = false;
        }

    }
    
    private int foundIndex(NumeracionSolicitada buscar, List<NumeracionSolicitada> solicitadas) {
		for (int i = 0; i < solicitadas.size(); i++) {
			if (buscar.getIdRegion().getIdRegion().equals(solicitadas.get(i).getIdRegion().getIdRegion())
					&& buscar.getTipoRed().getDescripcion().equals(solicitadas.get(i).getTipoRed().getDescripcion())) {
				if (buscar.getTipoModalidad() != null) {
					if (solicitadas.get(i).getTipoModalidad() != null) {
						if (buscar.getTipoModalidad().getCdg().equals(solicitadas.get(i).getTipoModalidad().getCdg())) {
							return i;
						} else {
							continue;
						}
					} else {
						continue;
					}
				}
				if (solicitadas.get(i).getTipoModalidad() != null) {
					continue;
				} else {
					return i;
				}
			}
		}
		return -1;
    }

    /**
     * Comprueba si una numeracion solicitada tiene numeraciones asignadas.
     * @param numeracionSolicitada numeracionSolicitada
     * @return true/false
     */
    private boolean tieneRangos(NumeracionSolicitada numeracionSolicitada) {

        return ngService.existNumeracionAsignadaBySolicita(numeracionSolicitada);

    }

    /**
     * Se carga la numeracion seleccionada.
     * @param event SelectEvent
     */
    public void onRowSelect(SelectEvent event) {

        LOGGER.debug("");

        try {
            if (selectedNumeracionSolicitada.size() == 1) {
                NumeracionSolicitada numeracionSolicitadaAux = (NumeracionSolicitada) event.getObject();

                // Seteamos los datos seleccionados
                String idTipoRedModalidad = numeracionSolicitadaAux.getTipoRed().getCdg() + "-" + 
						  numeracionSolicitadaAux.getTipoRed().getDescripcion() + "-" + 
						  (numeracionSolicitadaAux.getTipoModalidad() != null ? numeracionSolicitadaAux.getTipoModalidad().getCdg() : "") + "-" + 
						  (numeracionSolicitadaAux.getTipoModalidad() != null ? numeracionSolicitadaAux.getTipoModalidad().getDescripcion() : "");
						  
				String tipoRedModalidad = numeracionSolicitadaAux.getTipoRed().getCdg() + 
										  (numeracionSolicitadaAux.getTipoModalidad() != null ? (" " + numeracionSolicitadaAux.getTipoModalidad().getCdg()) : "");
										  
				TipoRedModalidad tipoRedModalidadObj = new TipoRedModalidad();
				tipoRedModalidadObj.setTipoRedModalidad(tipoRedModalidad);
				tipoRedModalidadObj.setIdTipoRedModalidad(idTipoRedModalidad);
				
				numeracionSolicitada.setIdRegion(numeracionSolicitadaAux.getIdRegion());
				numeracionSolicitada.setTipoRedModalidad(tipoRedModalidadObj);
                numeracionSolicitada.setConcesionario(numeracionSolicitadaAux.getConcesionario());
                numeracionSolicitada.setCantSolicitada(numeracionSolicitadaAux.getCantSolicitada());
                numeracionSolicitada.setIdaPnn(numeracionSolicitadaAux.getIdaPnn());
                numeracionSolicitada.setIdoPnn(numeracionSolicitadaAux.getIdoPnn());
                numeracionSolicitada.setTipoRed(numeracionSolicitadaAux.getTipoRed());
                numeracionSolicitada.setTipoModalidad(numeracionSolicitadaAux.getTipoModalidad());
                numeracionSolicitada.setId(numeracionSolicitadaAux.getId());
                
                TipoProveedor tipoProveedor = new TipoProveedor();
                tipoProveedor.setCdg(this.solicitud.getProveedorSolicitante().getTipoProveedor().getCdg());
                listaConcesionarios = ngService.findAllConcesionariosByComercializador(
                        numeracionSolicitada.getTipoRed(), solicitud.getProveedorSolicitante());
                
                habilitarEditar = true;
                habilitarAgregar = false;

            } else {
                // Limpiamos los datos
                numeracionSolicitada = new NumeracionSolicitada();
                habilitarEditar = false;
                habilitarAgregar = true;
            }
        } catch (Exception e) {
            LOGGER.error("error", e);
            MensajesBean.addErrorMsg("MSG_Numeracion", Errores.ERROR_0004);
        }
    }

    /**
     * Se carga la numeracion seleccionada.
     */
    public void onRowUnSelect() {

        LOGGER.debug("");

        try {
            if (selectedNumeracionSolicitada.size() == 1) {
                NumeracionSolicitada numeracionSolicitadaAux = selectedNumeracionSolicitada.get(0);
                
                // Seteamos los datos seleccionados
                String idTipoRedModalidad = numeracionSolicitadaAux.getTipoRed().getCdg() + "-" + 
						  numeracionSolicitadaAux.getTipoRed().getDescripcion() + "-" + 
						  numeracionSolicitadaAux.getTipoModalidad() != null ? numeracionSolicitadaAux.getTipoModalidad().getCdg() : "" + "-" + 
						  numeracionSolicitadaAux.getTipoModalidad() != null ? numeracionSolicitadaAux.getTipoModalidad().getDescripcion() : "";
						  
				String tipoRedModalidad = numeracionSolicitadaAux.getTipoRed().getCdg() + 
										  numeracionSolicitadaAux.getTipoModalidad() != null ? " " + numeracionSolicitadaAux.getTipoModalidad().getCdg() : "";
										  
				TipoRedModalidad tipoRedModalidadObj = new TipoRedModalidad();
				tipoRedModalidadObj.setTipoRedModalidad(tipoRedModalidad);
				tipoRedModalidadObj.setIdTipoRedModalidad(idTipoRedModalidad);
				
				numeracionSolicitada.setTipoRedModalidad(tipoRedModalidadObj);
                numeracionSolicitada.setConcesionario(numeracionSolicitadaAux.getConcesionario());
                numeracionSolicitada.setCantSolicitada(numeracionSolicitadaAux.getCantSolicitada());
                numeracionSolicitada.setIdaPnn(numeracionSolicitadaAux.getIdaPnn());
                numeracionSolicitada.setIdoPnn(numeracionSolicitadaAux.getIdoPnn());
                numeracionSolicitada.setTipoRed(numeracionSolicitadaAux.getTipoRed());
                numeracionSolicitada.setTipoModalidad(numeracionSolicitadaAux.getTipoModalidad());
                TipoProveedor tipoProveedor = new TipoProveedor();
                tipoProveedor.setCdg(this.solicitud.getProveedorSolicitante().getTipoProveedor().getCdg());
                listaConcesionarios = ngService.findAllConcesionariosByComercializador(
                        numeracionSolicitada.getTipoRed(), solicitud.getProveedorSolicitante());
                habilitarEditar = true;
                habilitarAgregar = false;

            } else {
                // Limpiamos los datos
                numeracionSolicitada = new NumeracionSolicitada();
                habilitarEditar = false;
                habilitarAgregar = true;
            }
        } catch (Exception e) {
            LOGGER.error("error", e);
            MensajesBean.addErrorMsg("MSG_Numeracion", Errores.ERROR_0004);
        }
    }

    
    /**
     * Se carga la numeracion seleccionada.
     */
    public void onRowUnSelectNumeracion(UnselectEvent event) {

        LOGGER.debug("");

        try {
            if (selectedNumeracionSolicitada.size() == 1) {
                NumeracionSolicitada numeracionSolicitadaAux = (NumeracionSolicitada) selectedNumeracionSolicitada.get(0);

                // Seteamos los datos seleccionados
                String idTipoRedModalidad = numeracionSolicitadaAux.getTipoRed().getCdg() + "-" + 
						  numeracionSolicitadaAux.getTipoRed().getDescripcion() + "-" + 
						  (numeracionSolicitadaAux.getTipoModalidad() != null ? numeracionSolicitadaAux.getTipoModalidad().getCdg() : "") + "-" + 
						  (numeracionSolicitadaAux.getTipoModalidad() != null ? numeracionSolicitadaAux.getTipoModalidad().getDescripcion() : "");
						  
				String tipoRedModalidad = numeracionSolicitadaAux.getTipoRed().getCdg() + 
										  (numeracionSolicitadaAux.getTipoModalidad() != null ? (" " + numeracionSolicitadaAux.getTipoModalidad().getCdg()) : "");
										  
				TipoRedModalidad tipoRedModalidadObj = new TipoRedModalidad();
				tipoRedModalidadObj.setTipoRedModalidad(tipoRedModalidad);
				tipoRedModalidadObj.setIdTipoRedModalidad(idTipoRedModalidad);
				
				numeracionSolicitada.setIdRegion(numeracionSolicitadaAux.getIdRegion());
				numeracionSolicitada.setTipoRedModalidad(tipoRedModalidadObj);
                numeracionSolicitada.setConcesionario(numeracionSolicitadaAux.getConcesionario());
                numeracionSolicitada.setCantSolicitada(numeracionSolicitadaAux.getCantSolicitada());
                numeracionSolicitada.setIdaPnn(numeracionSolicitadaAux.getIdaPnn());
                numeracionSolicitada.setIdoPnn(numeracionSolicitadaAux.getIdoPnn());
                numeracionSolicitada.setTipoRed(numeracionSolicitadaAux.getTipoRed());
                numeracionSolicitada.setTipoModalidad(numeracionSolicitadaAux.getTipoModalidad());
                
                TipoProveedor tipoProveedor = new TipoProveedor();
                tipoProveedor.setCdg(this.solicitud.getProveedorSolicitante().getTipoProveedor().getCdg());
                listaConcesionarios = ngService.findAllConcesionariosByComercializador(
                        numeracionSolicitada.getTipoRed(), solicitud.getProveedorSolicitante());
                
                habilitarEditar = true;
                habilitarAgregar = false;

            } else {
                // Limpiamos los datos
                numeracionSolicitada = new NumeracionSolicitada();
                habilitarEditar = false;
                habilitarAgregar = true;
            }
        } catch (Exception e) {
            LOGGER.error("error", e);
            MensajesBean.addErrorMsg("MSG_Numeracion", Errores.ERROR_0004);
        }
    }

    
    public void onRowSelectall(ToggleSelectEvent event) {
    	try {
                numeracionSolicitada = new NumeracionSolicitada();
                habilitarEditar = false;
                habilitarAgregar = true;
            
        } catch (Exception e) {
            LOGGER.error("error", e);
            MensajesBean.addErrorMsg("MSG_Numeracion", Errores.ERROR_0004);
        }
    }
    /**
     * Edita una numeracion solicitada de la tabla resumen.
     */
    public void editarAction() {

        LOGGER.debug("");

        NumeracionSolicitada editNumSolicitada = selectedNumeracionSolicitada.get(0);

        if (tieneRangos(editNumSolicitada)) {
        	
        	MensajesBean.addErrorMsg("MSG_Numeracion",
                    "No se puede modificar la numeración solicitada porqué ya tiene rangos de series asociados " + 
                    "en estado pendiente o asignado", "");
        	return;
        }
        
        if (!validarNumeracion()) {
        	return;
        }

        int index = solicitud.getNumeracionSolicitadas().indexOf(editNumSolicitada);

        if (tipoEscenarioAsignacion == 1) {
            numeracionSolicitada.setIdoPnn(solicitud.getProveedorSolicitante().getIdo());
            numeracionSolicitada.setIdaPnn(solicitud.getProveedorSolicitante().getIdo());
        } else if (tipoEscenarioAsignacion == 2) {
            numeracionSolicitada.setIdoPnn(numeracionSolicitada.getConcesionario().getIdo());
            numeracionSolicitada.setIdaPnn(solicitud.getProveedorSolicitante().getIda());
        } else if (tipoEscenarioAsignacion == 3) {
            numeracionSolicitada.setIdaPnn(solicitud.getProveedorSolicitante().getIdo());
        }
        // Seteamos los datos cambiados
        editNumSolicitada.setConcesionario(numeracionSolicitada.getConcesionario());
        editNumSolicitada.setCantSolicitada(numeracionSolicitada.getCantSolicitada());
        editNumSolicitada.setIdaPnn(numeracionSolicitada.getIdaPnn());
        editNumSolicitada.setIdoPnn(numeracionSolicitada.getIdoPnn());
        editNumSolicitada.setTipoRed(numeracionSolicitada.getTipoRed());
        editNumSolicitada.setTipoModalidad(numeracionSolicitada.getTipoModalidad());
        editNumSolicitada.setTipoRedModalidad(numeracionSolicitada.getTipoRedModalidad());
        editNumSolicitada.setIdRegion(numeracionSolicitada.getIdRegion());
        solicitud.getNumeracionSolicitadas().set(index, editNumSolicitada);

        EstadoSolicitud estadoSolicitud = new EstadoSolicitud();
        estadoSolicitud.setCodigo(EstadoSolicitud.SOLICITUD_EN_TRAMITE);
        solicitud.setEstadoSolicitud(estadoSolicitud);

        numeracionesSolicitadas = new NumeracionSeleccionadaNgModel(solicitud.getNumeracionSolicitadas());

        sumTotales(solicitud.getNumeracionSolicitadas());
        guardado = false;
        habilitarAgregar = true;
        habilitarEditar = false;
        
        limpiarDatosNumeracion();
    }

    /**
     * Se encarga de obtener los proveedores a los que es posible arrendar numeraciones por tipo de servicio.
     */
    public void actualizarListadoConcesionarios() {

    	LOGGER.debug("");
    	
        try {
 
            TipoProveedor tipoProveedor = new TipoProveedor();
            tipoProveedor.setCdg(this.solicitud.getProveedorSolicitante().getTipoProveedor().getCdg());

            if (null == numeracionSolicitada.getTipoRed()) {
            	listaConcesionarios = new ArrayList<Proveedor>();
            } else {
            	listaConcesionarios = ngService.findAllConcesionariosByComercializador(
                        numeracionSolicitada.getTipoRed(), solicitud.getProveedorSolicitante());
            }

        } catch (Exception e) {
            LOGGER.error("error", e);
            MensajesBean.addErrorMsg("MSG_Numeracion", Errores.ERROR_0004);
        }
    }

    public void actualizarIdoIda(){
        if (Objects.nonNull(this.numeracionSolicitada)){
            numeracionSolicitada.setIdoPnn(Objects.nonNull(this.solicitud.getProveedorSolicitante().getIdo())
                    ? this.solicitud.getProveedorSolicitante().getIdo() : this.numeracionSolicitada.getConcesionario().getIdo());
        }
    }

    /**
     * Obtiene Campo solicitud asignación.
     * @return solicitud
     */
    public SolicitudAsignacion getSolicitud() {
        return solicitud;
    }

    /**
     * Indica si tramite guardado.
     * @return guardado
     */
    @Override
    public boolean isGuardado() {
        return guardado;
    }

    /**
     * Obtiene Numeración solicitada.
     * @return numeracionSolicitada
     */
    public NumeracionSolicitada getNumeracionSolicitada() {
        return numeracionSolicitada;
    }

    /**
     * Carga Numeración solicitada.
     * @param numeracionSolicitada numeracionSolicitada to set
     */
    public void setNumeracionSolicitada(NumeracionSolicitada numeracionSolicitada) {
        this.numeracionSolicitada = numeracionSolicitada;
    }

    /**
     * Obtiene Seleccion multiple tabla resumen.
     * @return selectedNumeracionSolicitada
     */
    public List<NumeracionSolicitada> getSelectedNumeracionSolicitada() {
        return selectedNumeracionSolicitada;
    }

    /**
     * Carga Seleccion multiple tabla resumen.
     * @param selectedNumeracionSolicitada selectedNumeracionSolicitada to set
     */
    public void setSelectedNumeracionSolicitada(List<NumeracionSolicitada> selectedNumeracionSolicitada) {
        this.selectedNumeracionSolicitada = selectedNumeracionSolicitada;
    }

    /**
     * Obtiene Data model tabla resumen.
     * @return numeracionesSolicitadas
     */
    public NumeracionSeleccionadaNgModel getNumeracionesSolicitadas() {
        return numeracionesSolicitadas;
    }

    /**
     * Carga Data model tabla resumen.
     * @param numeracionesSolicitadas numeracionesSolicitadas to set
     */
    public void setNumeracionesSolicitadas(NumeracionSeleccionadaNgModel numeracionesSolicitadas) {
        this.numeracionesSolicitadas = numeracionesSolicitadas;
    }

    /**
     * Obtiene Lista de concesionarios.
     * @return listaConcesionarios
     */
    public List<Proveedor> getListaConcesionarios() {
        return listaConcesionarios;
    }

    /**
     * Carga Lista de concesionarios.
     * @param listaConcesionarios listaConcesionarios to set
     */
    public void setListaConcesionarios(List<Proveedor> listaConcesionarios) {
        this.listaConcesionarios = listaConcesionarios;
    }

    /**
     * Obtiene IDO seleccionado.
     * @return ido
     */
    public String getIdo() {
        return ido;
    }

    /**
     * Carga IDO seleccionado.
     * @param ido ido to set
     */
    public void setIdo(String ido) {
        this.ido = ido;
    }

    /**
     * Obtiene Total fijo.
     * @return totalFijo
     */
    public long getTotalFijo() {
        return totalFijo;
    }

    /**
     * Obtiene total Movil.
     * @return totalMovil
     */
    public long getTotalMovil() {
        return totalMovil;
    }

    /**
     * obtiene total Cpp.
     * @return totalCpp
     */
    public long getTotalCpp() {
        return totalCpp;
    }

    /**
     * Obtiene total Mpp.
     * @return totalMpp
     */
    public long getTotalMpp() {
        return totalMpp;
    }

    /**
     * Obtiene Total numeraciones.
     * @return totalNum
     */
    public long getTotalNum() {
        return totalNum;
    }

    /**
     * Obtiene Total registros.
     * @return totalReg
     */
    public long getTotalReg() {
        return totalReg;
    }

    /**
     * Obtiene el tipo de Escenario de asignacion.
     * @return tipoEscenarioAsignacion
     */
    public int getTipoEscenarioAsignacion() {
        return tipoEscenarioAsignacion;
    }

    /**
     * Indica si habilita guardar.
     * @return habilitarGuardar
     */
    public boolean isHabilitarGuardar() {
        return habilitarGuardar;
    }

    /**
     * Indica si habilita editar.
     * @return habilitarEditar
     */
    public boolean isHabilitarEditar() {
        return habilitarEditar;
    }

    /**
	 * @return the habilitarAgregar
	 */
	public boolean isHabilitarAgregar() {
		return habilitarAgregar;
	}

	/**
	 * @param habilitarAgregar the habilitarAgregar to set
	 */
	public void setHabilitarAgregar(boolean habilitarAgregar) {
		this.habilitarAgregar = habilitarAgregar;
	}

	/**
     * @return the registroPorPagina
     */
    public int getRegistroPorPagina() {
        return registroPorPagina;
    }

    /**
     * @param registroPorPagina the registroPorPagina to set
     */
    public void setRegistroPorPagina(int registroPorPagina) {
        this.registroPorPagina = registroPorPagina;
    }

	/**
	 * @return the listaTiposRedModalidad
	 */
	public List<TipoRedModalidad> getListaTiposRedModalidad() {
		return listaTiposRedModalidad;
	}

	/**
	 * @param listaTiposRedModalidad the listaTiposRedModalidad to set
	 */
	public void setListaTiposRedModalidad(List<TipoRedModalidad> listaTiposRedModalidad) {
		this.listaTiposRedModalidad = listaTiposRedModalidad;
	}

	/**
	 * @return the listaZonas
	 */
	public List<Region> getListaZonas() {
		return listaZonas;
	}

	/**
	 * @param listaZonas the listaZonas to set
	 */
	public void setListaZonas(List<Region> listaZonas) {
		this.listaZonas = listaZonas;
	}

}
