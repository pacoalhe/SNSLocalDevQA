package mx.ift.sns.web.backend.cidn;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

import javax.annotation.PostConstruct;
import javax.ejb.EJB;
import javax.faces.application.FacesMessage;
import javax.faces.bean.ManagedBean;
import javax.faces.bean.ViewScoped;
import javax.faces.context.FacesContext;

import org.primefaces.context.RequestContext;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import mx.ift.sns.modelo.cidn.CatalogoCodigosPst;
import mx.ift.sns.modelo.cidn.CatalogoTipoCodigo;
import mx.ift.sns.modelo.pst.EstadoConvenio;
import mx.ift.sns.modelo.pst.ProveedorConvenio;
import mx.ift.sns.negocio.cidn.ICrearConvenioService;
import mx.ift.sns.web.backend.common.MensajesBean;

@ManagedBean(name = "crearConvenioBean")
@ViewScoped
public class CrearNuevoConvenioBean implements Serializable {

    /**
     * serial Version.
     */
    private static final long serialVersionUID = 1L;

    /** Logger. */
    private static final Logger LOGGER = LoggerFactory.getLogger(CrearNuevoConvenioBean.class);

    /** Id del mensajes Crear Convenio. */
    private static final String MSG_ID = "MSG_CrearConvenio";

    /** Datos para la creacion de convenios */
    private CrearConvenioDatos datos;

    /** Indica si se va deshabilitar el boton de agregar convenio en formulario */
    private boolean desacBotonAgregarConvenio = false;

    /** Indica si los datos IDO son requeridos */
    private boolean requeridoIDO = false;

    /** Indica si los datos IDD son requeridos */
    private boolean requeridoIDD = false;

    /** Servicio de CrearConvenios. */
    @EJB(mappedName = "CrearConvenioService")
    private ICrearConvenioService serviceConvenio;

    /** Default Constructor. */

    public CrearNuevoConvenioBean() {
        // TODO Auto-generated constructor stub
    }

    @PostConstruct
    public void init() {
        LOGGER.debug("Inicia crear nuevo Convenio Bean...");
    }

    private void iniciarValores() {
        datos = new CrearConvenioDatos();
        desacBotonAgregarConvenio = false;
        requeridoIDO = false;
        requeridoIDD = false;
    }

    public void nuevoConvenio() {
        LOGGER.debug("ENTRO en nuevoConvenio()...");
        iniciarValores();

        try {
            datos.setListaProveedores(serviceConvenio.findAllProveedoresActivos());
            datos.setListadoTiposRed(serviceConvenio.findAllTiposRed());
        } catch (Exception e) {
            e.printStackTrace();
            LOGGER.error("Error: " + e.getMessage());
        }
    }

    /**
     * private boolean validarDatosObligatorios() { boolean resp = true; List<String> errores = new ArrayList<String>();
     * if (datos.getTipoRed() != null) LOGGER.debug("T-Red=> " + datos.getTipoRed()); else errores.add("Tipo de red.");
     * if (datos.getProvSeleccionado() != null && !datos.getProvSeleccionado().getNombre().isEmpty())
     * LOGGER.debug("Prov=> " + datos.getProvSeleccionado()); else errores.add("Proveedor."); if
     * (datos.getFechaCelebracion() != null) LOGGER.debug("fech-Celebra=> " + datos.getFechaCelebracion()); else
     * errores.add("Fecha de Celebración"); if (datos.getIdo() != null && !datos.getIdo().isEmpty()) LOGGER.debug("Ido=>
     * " + datos.getIdo()); else errores.add("Ido"); if (datos.getIdd() != null && !datos.getIdd().isEmpty())
     * LOGGER.debug("Idd=> " + datos.getIdd()); else errores.add("Idd"); if (datos.getContrato() != null &&
     * !datos.getContrato().isEmpty()) LOGGER.debug("contrato=> " + datos.getContrato()); else errores.add("Contrato");
     * if (!errores.isEmpty() && errores.size() > 0) { // StringBuffer mensajesError = new StringBuffer(); // for
     * (String string : errores) { // mensajesError.append(string + "<br/>
     * "); // } // String mErrores = mensajesError.toString(); // MensajesBean.addErrorMsg(MSG_ID, "" + mErrores);
     * StringBuffer sbAvisos = new StringBuffer(); sbAvisos.append("Los siguientes campos son obligatorios:<br>
     * "); for (String aviso : errores) { sbAvisos.append(aviso).append("<br>
     * "); } MensajesBean.addErrorMsg(MSG_ID, sbAvisos.toString(), ""); resp = false; } return resp; }
     */

    public void generarNuevoConvenio() {
        LOGGER.debug("ENTRO en generarNuevoConvenio()...");
        ProveedorConvenio provConvenio = new ProveedorConvenio();

        try {
            // if (validarDatosObligatorios()) {

            EstadoConvenio edoConvenio = new EstadoConvenio();
            edoConvenio.setCdg(EstadoConvenio.VIGENTE);
            edoConvenio.setDescripcion(EstadoConvenio.VIGENTE_STR);
            provConvenio.setEstatus(edoConvenio);
            provConvenio.setContrato(datos.getContrato());
            if (datos.getObservaciones() != null)
                provConvenio.setObservaciones(datos.getObservaciones());
            provConvenio.setFechaCelebracion(datos.getFechaCelebracion());
            provConvenio.setProveedorConvenio(datos.getProvSeleccionado());
            provConvenio.setTipoRed(datos.getTipoRed());
            provConvenio.setFechaInicio(new Date());

            LOGGER.debug("provConvenio=> " + provConvenio.toString());
            if (provConvenio.getProveedorConvenio() != null && provConvenio.getTipoRed() != null
                    && provConvenio.getContrato() != null) {
                // ProveedorConvenio provConv = serviceConvenio.saveOrUpdateProveedorConvenio(provConvenio);
                // if (provConv != null) {
                // LOGGER.debug("PROV-CONVENIO=> " + provConv);
                // MensajesBean.addInfoMsg(MSG_ID, "Éxito al registrar convenio: ", "");
                FacesMessage message = new FacesMessage(FacesMessage.SEVERITY_INFO, "Éxito al registrar convenio:", "");
                FacesContext.getCurrentInstance().addMessage(null, message);
                RequestContext.getCurrentInstance().update(":FRM_crearConvenioNuevo:MSG_CrearConvenio");
                // // TODO VER COMO PASAR EL ID DEL NUEVO CONVENIO HACIA EL PROCESO DE ASIGNACION DE CODIGOS
                limpiarDatos();
                // }
            }

        } catch (

        Exception e) {
            e.printStackTrace();
            LOGGER.debug("Error: " + e.getMessage());
            MensajesBean.addErrorMsg(MSG_ID, "Hubo un error al registrar el convenio: " + e.getMessage());
        }

    }

    public void colocarValoresConvenio() {
        LOGGER.debug("ENTRO en habilitarSalvarBotonConvenio()");
        datos.setIdo(null);
        datos.setIdd(null);
        requeridoIDO = false;
        requeridoIDD = false;

        if (datos.getProvSeleccionado() != null) {
            // relizar la consulta de los codigos a tablas CAT_CODIGOS_LIBRES y CAT_CODIGOS_PST
            // de manera que puedan consultar y setear valores de NC_IDOConvenio y NC_IDDConvenio
            List<CatalogoCodigosPst> catCodPst = serviceConvenio
                    .findCodigosPstByIdProvedor(datos.getProvSeleccionado().getId());
            if (catCodPst != null && catCodPst.size() > 0) {
                for (CatalogoCodigosPst catalogoCodigosPst : catCodPst) {
                    LOGGER.debug("CatCodPST=> " + catalogoCodigosPst.toString());
                    if (catalogoCodigosPst.getTipoCodigo().getId()
                            .equals(BigDecimal.valueOf(CatalogoTipoCodigo.IDO_ID))) {
                        datos.setIdo(String.valueOf(catalogoCodigosPst.getCodigo()));
                        requeridoIDO = true;
                    } else if (catalogoCodigosPst.getTipoCodigo().getId()
                            .equals(BigDecimal.valueOf(CatalogoTipoCodigo.IDD_ID))) {
                        datos.setIdd(String.valueOf(catalogoCodigosPst.getCodigo()));
                        requeridoIDD = true;
                    }
                }
            }
        }

    }

    public void activarBotonCrearConvenio() {
        /* Habilitar el boton para guardar convenio */
        if (datos.getProvSeleccionado() != null && datos.getFechaCelebracion() != null)
            desacBotonAgregarConvenio = true;

        LOGGER.debug("desacBotonAgregarConvenio=> " + desacBotonAgregarConvenio);
    }

    // GETTERS Y SETTERS

    private void limpiarDatos() {
        datos.setTipoRed(null);
        datos.setContrato(null);
        datos.setFechaCelebracion(null);
        datos.setProvSeleccionado(null);
        datos.setIdd(null);
        datos.setIdo(null);
        datos.setObservaciones(null);
        requeridoIDD = false;
        requeridoIDO = false;
        desacBotonAgregarConvenio = false;
    }

    public CrearConvenioDatos getDatos() {
        return datos;
    }

    public void setDatos(CrearConvenioDatos datos) {
        this.datos = datos;
    }

    public boolean isDesacBotonAgregarConvenio() {
        return desacBotonAgregarConvenio;
    }

    public void setDesacBotonAgregarConvenio(boolean desacBotonAgregarConvenio) {
        this.desacBotonAgregarConvenio = desacBotonAgregarConvenio;
    }

    public boolean isRequeridoIDO() {
        return requeridoIDO;
    }

    public void setRequeridoIDO(boolean requeridoIDO) {
        this.requeridoIDO = requeridoIDO;
    }

    public boolean isRequeridoIDD() {
        return requeridoIDD;
    }

    public void setRequeridoIDD(boolean requeridoIDD) {
        this.requeridoIDD = requeridoIDD;
    }

}
