package mx.ift.sns.web.backend.cidn;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.security.MessageDigest;
import java.util.*;

import mx.ift.sns.modelo.bitacora.CatalogoModulo;
import mx.ift.sns.modelo.bitacora.CatalogoSubmodulo;
import mx.ift.sns.modelo.cidn.*;
import mx.ift.sns.negocio.IBitacoraService;
import mx.ift.sns.negocio.usu.IUsuariosService;
import mx.ift.sns.web.backend.util.TipoFET;
import mx.ift.sns.web.backend.util.UsoFET;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import mx.ift.sns.modelo.cps.EstatusAsignacionCps;
import mx.ift.sns.modelo.pst.EstadoConvenio;
import mx.ift.sns.modelo.pst.Proveedor;
import mx.ift.sns.modelo.pst.ProveedorConvenio;
import mx.ift.sns.modelo.pst.TipoProveedor;
import mx.ift.sns.modelo.pst.TipoRed;
import mx.ift.sns.modelo.solicitud.EstadoSolicitud;
import mx.ift.sns.modelo.solicitud.Solicitud;
import mx.ift.sns.modelo.usu.Usuario;
import mx.ift.sns.negocio.cidn.IAsignacionCodIdnService;
import mx.ift.sns.negocio.conf.IParametrosService;
import mx.ift.sns.negocio.exceptions.RegistroModificadoException;
import mx.ift.sns.web.backend.common.Errores;
import mx.ift.sns.web.backend.common.MensajesBean;
import mx.ift.sns.web.backend.components.TabWizard;
import mx.ift.sns.web.backend.components.Wizard;
import mx.ift.sns.web.backend.util.ErroresUtil;

public class AsignacionCodIdnTab extends TabWizard {
	private static final String IDA="IDA";

	private static final String MIN_VAL_COD_LIBRES_IDA="MIN_VAL_COD_LIBRES_IDA";

    /** Logger de la clase. */
    private static final Logger LOGGER = LoggerFactory.getLogger(AsignacionCodIdnTab.class);

    /** Serialización. */
    private static final long serialVersionUID = 1L;

    /** Id general de Asignaciones. */
    private static final String MSG_ID = "MSG_AsignacionesCodIdn";

    /** Información de la petición de Solicitud. */
    private SolicitudAsignacionCodIdn solicitud;

    /** Clase Pojo para los datos de tab analisis Asignacion */
    private AsignacionCodDatos datos;

    /** Servicio de Asignación Códigos PST. */
    private IAsignacionCodIdnService serviceAsignacion;

    /** Objeto para guardar el codigo de pst y convenio */
    private CodAsignacionAsignada codIdnConvenio;

    /** Lista de objetos para tabla de asgiancion */
    private List<CodAsignacionAsignada> listaAsignacionCodigos;

    /** Se encarga de guardar el número de registros por página al cargar la misma. */
    private int registroPorPagina;

    /** Indica si se desea crear convenio o no. */
    private boolean aplicarConvenio = false;

    /** Indica si se va deshabilitar el boton de crear convenio */
    private boolean desabBotonCrearConvenio = true;

    /** Indica si se va deshabilitar el boton de agregar convenio en formulario */
    private boolean desacBotonAgregarConvenio = true;

    /** Indica si esta habilitado el boton ultimo antes de seleccionar */
    private boolean desacBotonSelect = false;

    /** Indica si esta habilitado el boton de aplicar asignacion */
    private boolean desacAplicarAsignCodigo = true;

    /** Indica si se podra registrar el convenio o no */
    private boolean registrarConvenio = true;

    /** Indica si la contrasena a editar o del usuario es segura */
    private boolean passSegura = false;

    /**Servicion para registrar en bitacora**/
    private IBitacoraService bitacoraService;

	private IParametrosService parametrosService;

    private boolean solicitudManual = true;

    private boolean obligatorioConvenio = false;

    private IUsuariosService usuariosService;

    /**
     * Constructor de la clase de respaldo para el tab/pestaña de 'Análisis'.
     * @param pWizard Referencia a la clase Wizard que instancia este Tab
     * @param pNgService Servicio de Asignacion de Códigos IDn
     */
    public AsignacionCodIdnTab(Wizard pWizard, IAsignacionCodIdnService asignacionService, IParametrosService parametrosService, IBitacoraService bitacoraService,
                               IUsuariosService usuariosService) {
    	this.parametrosService=parametrosService;
        // Asociamos el Wizard padre a la pestaña que reprsenta este Tab
        setWizard(pWizard);
        setIdMensajes(MSG_ID);

        // Asociamos la solicitud que usaremos en todo el Wizard
        solicitud = (SolicitudAsignacionCodIdn) getWizard().getSolicitud();

        // Asociamos el Servicio
        serviceAsignacion = asignacionService;

        //asiganacion de servicio
        this.bitacoraService = bitacoraService;

        this.usuariosService = usuariosService;

    }

    @Override
    public boolean isAvanzar() {
        boolean resultado = true;

        if (this.isTabHabilitado()) {
            // Continuamos siempre y cuando haya cesiones por procesar
            if (listaAsignacionCodigos.isEmpty()) {
                MensajesBean.addErrorMsg(MSG_ID,
                        "Es necesario seleccionar o agregar al menos una asignación de código.", "");
                resultado = false;
            } else {
                for(CodAsignacionAsignada codigo :listaAsignacionCodigos){
                    if (codigo.getEstatus().getCodigo().equals(EstatusAsignacionCidn.PENDIENTE)){
                        MensajesBean.addErrorMsg(MSG_ID,
                                "Es necesario aplicar la asignacion de codigo.", "");
                        resultado = false;
                        break;
                    }
                }
                if (resultado) {
                    validarPatronContrasena(solicitud.getProveedorSolicitante().getUsuario().getContrasenna().trim(), false);
                    if (passSegura) {
                        resultado = (this.guardarCambios() && this.aplicarAsignacionesAsignadas());
                        try {
                            this.realizarProcesoPasarCodigoLibre();
                            this.actualizarTotalesCalcularPorcentaje();
                            terminarSolicitud();
                        } catch (Exception e) {
                            e.printStackTrace();
                            LOGGER.error("ERROR: " + e.getMessage());
                        }
                    } else {
                        MensajesBean.addWarningMsg(MSG_ID,
                                "La contraseña no es segura, vuelve a intentar antes de continuar.", "");
                        resultado = false;
                    }
                }
            }
        }

        if (!resultado) {
            // Al no permitirse avanzar se muestra en el Wizard el mensaje indicado por el TabWizard
            this.setSummaryError(MensajesBean.getTextoResource("error.avanzar"));
        }

        return resultado;

    }

    /**
     * Método para inicializar las variables o parametros de uso del tab
     */
    private void iniciarValores() {
        datos = new AsignacionCodDatos();
        aplicarConvenio = false;
        desabBotonCrearConvenio = true;
        desacBotonAgregarConvenio = true;
        desacAplicarAsignCodigo = true;
        desacBotonSelect = false;
        listaAsignacionCodigos = new ArrayList<CodAsignacionAsignada>();
        validaSolicitudManual();
    }

    /**
     * Busca el tipo de codigo solicitado
     * @param idSolicitud
     * @return
     * @throws Exception
     */
    private String getTipoCodigoSolicitud(BigDecimal idSolicitud) throws Exception {
        if (!solicitudManual){
            CodAsignacionSolicitada asignacionSolicitada = serviceAsignacion.findAsignacionSolicitadaBySolicitud(idSolicitud);
            String idoIda = (asignacionSolicitada.getConcesionario_rpt() ? "IDO" : "IDA");
            List<String> listTipos = serviceAsignacion.findAllTiposCodigosValores();
            for (String tipo : listTipos) {
                if (tipo.equals(idoIda)) {
                    return tipo;
                }
            }
        }
        return null;
    }

    /**
     * Valida si el pst debe informar el convenio
     * @return boolean
     */
    public void validarAplicaConvenio(){
        Solicitud solicitud = getWizard().getSolicitud();
        String fet = solicitud.getFET();
        CatalogoCodigosPst codigosPst = this.serviceAsignacion.findByFet(fet);
        if (codigosPst.getTipo().equalsIgnoreCase(TipoFET.CONCESION.getValue()) && (Objects.nonNull(codigosPst.getUso()) &&
        codigosPst.getUso().equals(UsoFET.COMERCIAL.getValue()))){
            obligatorioConvenio = false;
            aplicarConvenio = false;
        } else{
            obligatorioConvenio = true;
            aplicarConvenio = true;
        }
        this.iniciarValoresConvenio();
    }

    /**
     * Valida si el tramite es por flujo manual
     */
    private void validaSolicitudManual(){
        this.solicitudManual = Objects.isNull(solicitud.getIdTramiteControl());
    }


    @Override
    public void actualizaCampos() {
        // La solicitud del Wizard ha cambiado de instancia desde que se generó en
        // el constructor. Es necesario actualizar la referecnia en el tab.
        solicitud = (SolicitudAsignacionCodIdn) getWizard().getSolicitud();
        iniciarValores();

        try {

            //validar si aplica convenio
            validarAplicaConvenio();
            serviceAsignacion.findAsignacionSolicitadaBySolicitud(solicitud.getId());
            // datos.setProveedor(new Proveedor());
            datos.setProveedor(solicitud.getProveedorSolicitante());
            datos.setTipoCodigoSeleccionado(getTipoCodigoSolicitud(solicitud.getId()));
            // datos.setProvConvenio(null);
            datos.setListadoTipoPst(serviceAsignacion.findAllTiposProveedor());
            datos.setListadoTiposRed(serviceAsignacion.findAllTiposRed());
            datos.setListadoEstados(serviceAsignacion.findAllEstados());
            datos.setListadoEstatus(serviceAsignacion.findAllEstatus());

            // inicar combos para tipos de codigos y codigos libres
            // datos.setListadoTipoCodigo(serviceAsignacion.findAllTiposCodigos());
            // datos.setListadoCodigosLibres(serviceAsignacion.findAllCodigosLibres());
            actualizarListadosCodigos();

            if (solicitud.getProveedorSolicitante().getUsuario() == null) {
                solicitud.getProveedorSolicitante().setUsuario(new Usuario());
                datos.getProveedor().setUsuario(new Usuario());
            } else {
                if (solicitud.getProveedorSolicitante().getUsuario().getContrasenna() != null) {
                    datos.getProveedor().setUsuario(solicitud.getProveedorSolicitante().getUsuario());
                	validarPatronContrasena(solicitud.getProveedorSolicitante().getUsuario().getContrasenna().trim(), false);
                }else {
                	Proveedor proveedorSolicitante = serviceAsignacion.findProveedorById(solicitud.getProveedorSolicitante().getId());
                	if (proveedorSolicitante.getUsuario().getContrasenna() != null) {
                        datos.getProveedor().setUsuario(proveedorSolicitante.getUsuario());
                        validarPatronContrasena(solicitud.getProveedorSolicitante().getUsuario().getContrasenna().trim(), false);
                	}
                }
            }

            actualizarTotalesCalcularPorcentaje();

            listaAsignacionCodigos = serviceAsignacion.findAllAsignacionesAsignadas(solicitud.getId());
            if (listaAsignacionCodigos != null && !listaAsignacionCodigos.isEmpty()) {
                desacAplicarAsignCodigo = false;
                solicitud.setAsignacionesAsignadas(listaAsignacionCodigos);
                //obtenemos el convenio
                ProveedorConvenio convenio =obtenerConvenioPrecargado(listaAsignacionCodigos);
                if (Objects.nonNull(convenio)){
                    datos.setTipoRedConvenio(convenio.getTipoRed());
                    datos.setProvSeleccionado(convenio.getProveedorConcesionario());
                    datos.setIdoSeleccionado(convenio.getCodigoProveedorConvenio());
                    datos.setBcdSeleccionado(convenio.getCodigoProveedorConcesionario());
                    datos.setContrato(convenio.getContrato());
                    datos.setFechaCelebracion(convenio.getFechaCelebracion());
                    datos.setObservaciones(convenio.getObservaciones());

                    this.colocarValoresConvenio();
                    datos.setProvConvenio(convenio);
                    desacBotonAgregarConvenio = true;
                    desacBotonSelect = false;
                }

            }

        } catch (Exception e) {
            e.printStackTrace();
            LOGGER.error("Error inesperado", e);
            MensajesBean.addErrorMsg(MSG_ID, Errores.ERROR_0004);

        }
    }

    private ProveedorConvenio obtenerConvenioPrecargado(List<CodAsignacionAsignada> listaAsignacionCodigos){
        ProveedorConvenio convenio = null;
        for (CodAsignacionAsignada asignacion: listaAsignacionCodigos){
            if (Objects.nonNull(asignacion.getConvenio())){
                convenio = asignacion.getConvenio();
                break;
            }
        }
        return convenio;
    }

    /**
     * Método para colocar los datos de codigos ido e idd en los text en relacion al proveedor seleccionado de la lista
     */
    public void colocarValoresConvenio() {
        datos.setCodigosIdo(new ArrayList<>());
        datos.setCodigosBcd(new ArrayList<>());
        //se setea para que no se resete el valor cada que se llame el metodo
        registrarConvenio = true;
        if (datos.getProvSeleccionado() != null) {
            // relizar la consulta de los codigos a tablas CAT_CODIGOS_LIBRES y CAT_CODIGOS_PST
            // de manera que puedan consultar y setear valores de NC_IDOConvenio y NC_IDDConvenio
            List<CatalogoCodigosPst> catCodPst = new ArrayList<>();

            try {
                catCodPst = serviceAsignacion.findCodigosPstByIdProvedor(datos.getProvSeleccionado().getId());
                //TODO: colocar lista de ido y BCD

                if (catCodPst != null && !catCodPst.isEmpty()) {
                    for (CatalogoCodigosPst catalogoCodigosPst : catCodPst) {
                        if (catalogoCodigosPst.getTipoCodigo().getTipoCodigo().equals(CatalogoTipoCodigo.IDO_STR)){
                            datos.getCodigosIdo().add(catalogoCodigosPst);
                        }
                        if (catalogoCodigosPst.getTipoCodigo().getTipoCodigo().equals(CatalogoTipoCodigo.BCD_STR)){
                            datos.getCodigosBcd().add(catalogoCodigosPst);
                        }
                    }
                }

                if (!registrarConvenio)
                    MensajesBean.addWarningMsg(MSG_ID, "No se puede registrar convenio con código IDA.", "");

            } catch (Exception e) {
                e.printStackTrace();
                LOGGER.error("ERROR: " + e.getMessage());
            }

        }

    }

    /**
     * Metodo para activar el boton de crear convenio al seleccionar el checkboolean de si y no
     */
    public void activarBotonCrearConvenio() {
        /* Habilitar el boton para guardar convenio */
        if (datos.getProvSeleccionado() != null && datos.getFechaCelebracion() != null && registrarConvenio){
            desacBotonAgregarConvenio = false;
        }else {
            desacAplicarAsignCodigo = true;
        }
    }

    /**
     * Método para aplicar codigos de identificación al dar seleccionar su código libre y tipo de código
     */
    public void aplicarCodigosIdentificacion() {
        boolean procesarAsignacion = true;
        boolean mismotipoCodigo = true;

        if ((datos.getCodigoLibreSeleccionado() != null
                && !String.valueOf(datos.getCodigoLibreSeleccionado()).isEmpty()) &&
                (datos.getTipoCodigoSeleccionado() != null && !datos.getTipoCodigoSeleccionado().isEmpty())) {

            if (!listaAsignacionCodigos.isEmpty() && listaAsignacionCodigos.size() > 0) {
                for (CodAsignacionAsignada codAsigAsignado : listaAsignacionCodigos) {
                    if (codAsigAsignado.getCodigoLibre().equals(datos.getCodigoLibreSeleccionado())) {
                        procesarAsignacion = false;
                    }
                    if (!codAsigAsignado.getTipoCodigo().getTipoCodigo()
                            .equals(datos.getTipoCodigoSeleccionado())) {
                        mismotipoCodigo = false;
                    }
                }
            }


            if (!mismotipoCodigo) {
                // si no es el mismo tipo de codigo mostrar mensaje de advertencia ya que soalo se permiten cargar
                // asignaciones con el mismo tipo de codigo
                MensajesBean.addWarningMsg(MSG_ID,
                        "El tipo de código seleccionado: " + datos.getTipoCodigoSeleccionado()
                                + ", debe ser el mismo a las asignaciones ya cargadas.",
                        "");
            } else {
                if (procesarAsignacion) {
                    // validar datos y procesar guardado con form para codigos libres y tipo codigo
                    registrarAsignacionConvenio();
                    if (codIdnConvenio.getId() != null) {
                        if (codIdnConvenio.getTipoCodigo() != null && codIdnConvenio.getCodigoLibre() != null) {
                            listaAsignacionCodigos.add(codIdnConvenio);
                            desacAplicarAsignCodigo = false;
                            MensajesBean.addInfoMsg(MSG_ID, "Éxito al agregar la asignación de código", "");
                            //this.guardarCambios();
                        }
                    }
                    solicitud.setAsignacionesAsignadas(listaAsignacionCodigos);
                } else {
                    // el codigo libre seleccionado ya esta asignado previamente
                    MensajesBean.addWarningMsg(MSG_ID,
                            "El código libre seleccionado: " + datos.getCodigoLibreSeleccionado()
                                    + ", ya ha sido asignado.",
                            "");
                }
            }
        } else {
            // validar y mostrar mensaje si estan vacios
            if (datos.getCodigoLibreSeleccionado() == null
                    || String.valueOf(datos.getCodigoLibreSeleccionado()).isEmpty()) {
                MensajesBean.addErrorMsg(MSG_ID,
                        "Es necesario un codigo libre para avanzar", "");
            }
            if ((datos.getTipoCodigoSeleccionado() == null || datos.getTipoCodigoSeleccionado().isEmpty())) {
                MensajesBean.addErrorMsg(MSG_ID,
                        "Es necesario un tipo de codigo para avanzar", "");
            }
        }

    }

    /**
     * Metodo para registrar la asignación y su respectivo convenio para mostrar en la tabla
     */
    private void registrarAsignacionConvenio() {
        codIdnConvenio = new CodAsignacionAsignada();
        try {

            // llenar el objeto para codigo de identificacion y convenio
            codIdnConvenio.setSolicitudAsignacion(solicitud);
            codIdnConvenio.setFechaAsignacion(new Date());

            if (datos.getProveedor() != null)
                codIdnConvenio.setProveedorSolicitante(datos.getProveedor());

            if (datos.getProvConvenio() != null) {
                codIdnConvenio.setConvenio(datos.getProvConvenio());
                if (datos.getBcdSeleccionado() != null) {
                    codIdnConvenio.getConvenio().getProveedorConvenio().setBcd(datos.getBcdSeleccionado().getCodigo());
                }
            }

            if (datos.getCodigoLibreSeleccionado() != null)
                codIdnConvenio.setCodigoLibre(datos.getCodigoLibreSeleccionado());

            if (datos.getTipoCodigoSeleccionado() != null) {
                // realizar find para colocar el id del tipo codigo seleccionado
                CatalogoTipoCodigo catTipoCode = serviceAsignacion
                        .findTipoCodigoByTipo(datos.getTipoCodigoSeleccionado());
                codIdnConvenio.setTipoCodigo(catTipoCode);
            }

            EstatusAsignacionCidn edoAsign = new EstatusAsignacionCidn();
            edoAsign.setCodigo(EstatusAsignacionCidn.PENDIENTE);
            edoAsign.setDescripcion(EstatusAsignacionCidn.TXT_PENDIENTE);
            codIdnConvenio.setEstatus(edoAsign);

            codIdnConvenio = serviceAsignacion.saveOrUpdateCodAsignacionAsignada(codIdnConvenio);
        } catch (Exception e) {
            e.printStackTrace();
            LOGGER.error("ERROR: " + e.getMessage());
            MensajesBean.addErrorMsg(MSG_ID, "Error: " + e.getMessage(), "");
        }
    }

    /**
     * Método para crear un nuevo convenio cuando se da agregar
     */
    public void generarNuevoConvenio() {
        ProveedorConvenio provConvenio = new ProveedorConvenio();

        boolean hayError = false;
        List<String> errores = new ArrayList<String>();

        try {
            EstadoConvenio edoConvenio = new EstadoConvenio();
            edoConvenio.setCdg(EstadoConvenio.VIGENTE);
            edoConvenio.setDescripcion(EstadoConvenio.VIGENTE_STR);
            provConvenio.setEstatus(edoConvenio);
            provConvenio.setContrato(datos.getContrato());
            provConvenio.setFechaCreacion(new Date());
            provConvenio.setUsuarioCreacion(this.usuariosService.getCurrentUser());
            if (datos.getObservaciones() != null)
                provConvenio.setObservaciones(datos.getObservaciones());
            provConvenio.setFechaCelebracion(datos.getFechaCelebracion());
            //El proveedor solicitante es quien tiene el convenio
            provConvenio.setProveedorConvenio(solicitud.getProveedorSolicitante());
            provConvenio.setTipoRed(datos.getTipoRedConvenio());
            provConvenio.setFechaInicio(new Date());
            //El proveedor seleccionado debe ser concesionario para poder crear el convenio
            provConvenio.setProveedorConcesionario(datos.getProvSeleccionado());
            provConvenio.setCodigoProveedorConvenio(datos.getIdoSeleccionado());
            provConvenio.setCodigoProveedorConcesionario(datos.getBcdSeleccionado());
            
            if (provConvenio.getProveedorConcesionario() == null) {
                errores.add("catalogo.proveedores.validacion.error.pstConvenio");
                hayError = true;
            }
            if (provConvenio.getContrato() == null || provConvenio.getContrato().isEmpty()) {
                errores.add("catalogo.proveedores.validacion.error.contratoConvenio");
                hayError = true;
            }
            if (provConvenio.getFechaInicio() == null) {
                errores.add("catalogo.proveedores.validacion.error.fecInicioConvenio");
                hayError = true;
            }
            if (provConvenio.getTipoRed() == null) {
                errores.add("catalogo.proveedores.validacion.error.convenio.tipoRed");
                hayError = true;
            }

            if (provConvenio.getTipoRed() != null && TipoRed.AMBAS.equals(provConvenio.getTipoRed().getCdg())) {
                errores.add("catalogo.proveedores.validacion.error.convenio.tipoRed");
                hayError = true;
            }

            if (!hayError) {
                ProveedorConvenio newProvConv = serviceAsignacion.saveOrUpdateProveedorConvenio(provConvenio);
                if (newProvConv != null) {
                    datos.setProvConvenio(newProvConv);
                    desacBotonSelect = false;
                    desacBotonAgregarConvenio = true;
                    this.guardarCambios();
                    //aplicarConvenio = false;
                    MensajesBean.addInfoMsg(MSG_ID, "Éxito al registrar el convenio: " + newProvConv.getId() + ".", "");

                    this.bitacoraService.add("Convenio guardado ID:"+newProvConv.getId() , CatalogoModulo.CODIGOS_DE_IDENTIFICACION,datos.getProveedor().getId(), CatalogoSubmodulo.ASIGNACION_CODIGO_IDENTIFICACION_A_PST);
                }
            }else {
                ErroresUtil.generarErrores(errores, MSG_ID);
            }

        } catch (Exception e) {
            e.printStackTrace();
            LOGGER.debug("Error: " + e.getMessage());
            MensajesBean.addErrorMsg(MSG_ID, "Error al registrar el convenio: " + e.getMessage(), "");
        }
    }

    /**
     * Metodo para asginar la contrase mediante blur después de colocar el usuario
     */
    public void asignarContrasenaUsuario() {
        String passAux = datos.getProveedor().getUsuario().getUserid() + "Ift123&+";
        datos.getProveedor().getUsuario().setContrasenna(passAux);
        datos.setPassSinEncriptar(passAux);
    }

    /**
     * Método para editar la contraseña con blur después de colocar en el campo respectivo
     */
    public void editarContrasenaUsuario() {
        validarPatronContrasena(datos.getProveedor().getUsuario().getContrasenna().trim(), true);
    }

    /**
     * Método para validar la contraseña y mostrar mensaje de advertencia o éxito
     * @param cadenaPass
     * @param isShowMsg
     */
    private void validarPatronContrasena(String cadenaPass, boolean isShowMsg) {
        // Pattern pat = Pattern
        // .compile("^(?=.*\\d)(?=.*[\\u0021-\\u002b\\u003c-\\u0040])(?=.*[A-Z])(?=.*[a-z])\\S{8,32}$");
        // LOGGER.debug("cadenaPass=> " + cadenaPass);
        // Matcher mat = pat.matcher(cadenaPass);
        // if (mat.matches()) {
        if (cadenaPass.length() >= 8) {
            if (isShowMsg)
                MensajesBean.addInfoMsg(MSG_ID,
                        "La contraseña cumple con el patrón de seguridad necesario, se puede continuar.", "");
            passSegura = true;
        } else {
            if (isShowMsg)
                MensajesBean.addWarningMsg(MSG_ID,
                        "La contraseña no contiene el patrón de seguridad necesario, vuelve a intentar.", "");
            passSegura = false;
        }
        datos.setPassSinEncriptar(cadenaPass);
        String hashAuxSha1 = encriptarSha1ToString(
                cadenaPass);
        datos.getProveedor().getUsuario().setContrasenna(hashAuxSha1);
    }

    /**
     * Método para encriptar cadena a SHA-1
     * @param cadena
     * @return
     */
    private String encriptarSha1ToString(String cadena) {
        String hashtext = null;

        try {
            MessageDigest md = MessageDigest.getInstance("SHA-1");
            byte[] messageDigest = md.digest(cadena.getBytes());

            BigInteger no = new BigInteger(1, messageDigest);
            hashtext = no.toString(16);
            while (hashtext.length() < 32) {
                hashtext = "0" + hashtext;
            }
            return hashtext;

        } catch (Exception e) {
            e.printStackTrace();
            LOGGER.error("Error: " + e.getMessage());
        }

        return hashtext;
    }

    /**
     * Método invocado al pulsar sobre el botón 'Guardar'.
     */
    public void guardarCambiosManual() {
        // Guardamos los cambios realizados en la solicitud.
        // se puede guardar sin valores de asignaciones solo para guardar valores del proveedor como su usuario

        if (listaAsignacionCodigos != null && listaAsignacionCodigos.size() > 0) {
            //validar de nuevo la contraseña
            editarContrasenaUsuario();
            // entraria directo a guardar los datos del proveedor su usario y contraseña
            if (passSegura) {
                if (this.guardarCambios()) {
                    // pasamos el estado a terminado
                    //terminarSolicitud();
                    // Mensaje de información al usuario.
                    StringBuffer sBuf = new StringBuffer();
                    sBuf.append(MensajesBean.getTextoResource("manual.generales.exito.guardar")).append(" ");
                    sBuf.append(solicitud.getId());
                    MensajesBean.addInfoMsg(MSG_ID, sBuf.toString(), "");

                    this.bitacoraService.add("Solicitud actualizada SOL_ID:"+solicitud.getId(), CatalogoModulo.CODIGOS_DE_IDENTIFICACION,datos.getProveedor().getId(), CatalogoSubmodulo.ASIGNACION_CODIGO_IDENTIFICACION_A_PST);
                }
            } else {
                MensajesBean.addWarningMsg(MSG_ID, "La contraseña no es segura, vuelve a intentar antes de continuar.",
                        "");
            }
        } else {
            MensajesBean.addErrorMsg(MSG_ID,
                    "Es necesario seleccionar o agregar al menos una asignación de código.", "");
        }
    }

    /**
     * Metodo para registrar y/o actualizar el proveedor solicitante con todos sus datos
     */
    private void registroActualizaProveedorSolicitante() {

        try {
            Proveedor provAuz = this.serviceAsignacion.findProveedorById(solicitud.getProveedorSolicitante().getId());

            if (datos.getProveedor().getUsuario().getId() != null) {
                datos.getProveedor().getUsuario().setContrasenna(datos.getPassSinEncriptar());
                solicitud.getProveedorSolicitante().setUsuario(datos.getProveedor().getUsuario());
                solicitud.getProveedorSolicitante().getUsuario().setNombre(datos.getProveedor().getUsuario().getUserid());
                solicitud.getProveedorSolicitante().getUsuario().setFechaModificacion(new Date());
            } else {
                Usuario user = new Usuario();
                user.setUserid(datos.getProveedor().getUsuario().getUserid());
                user.setContrasenna(datos.getProveedor().getUsuario().getContrasenna());
                user.setEmail(datos.getProveedor().getUsuario().getUserid() + "@ift.org.mx");
                user.setNombre(datos.getProveedor().getUsuario().getUserid());
                user.setFechaCreacion(new Date());
                datos.getProveedor().setUsuario(user);
            }

            // Colocar datos del prooveedor editados, ver el service y DAO para registrar el proveedor.
            solicitud.setProveedorSolicitante(datos.getProveedor());
            solicitud.getProveedorSolicitante().setCodigosPst(provAuz.getCodigosPst());

            Proveedor newProv = serviceAsignacion
                    .saveOrUpdateProveedorSolicitante(solicitud.getProveedorSolicitante());
            if (newProv != null)
                solicitud.setProveedorSolicitante(newProv);

        } catch (Exception e) {
            e.printStackTrace();
            LOGGER.error("ERROR: " + e.getMessage());
        }
    }

    /**
     * Guarda los cambios realizados hasta el momento en el trámite.
     * @return 'True' si se ha podido guardar correctamente.
     */
    private boolean guardarCambios() {
        try {
            solicitud.setAsignacionesAsignadas(serviceAsignacion.findAllAsignacionesAsignadas(solicitud.getId()));

            // asignadas para eliminarlas de base de datos si se habían almacenado anteriormente.
            ArrayList<CodAsignacionAsignada> asignSolEliminar = new ArrayList<CodAsignacionAsignada>();
            for (CodAsignacionAsignada asignSol : solicitud.getAsignacionesAsignadas()) {
                // Procesamos solo las asginaciones en estado pendiente. Las que estan en estado Cedida
                // ya se han ejecutado o se borrar al cancelarlas.
                // if (asignSol.getEstatus().getCodigo().equals(EstatusAsignacionCps.PENDIENTE)) {
                if ((!arrayContains(listaAsignacionCodigos, asignSol))) {
                    // No podemos eliminar una redistribución solicitada de la lista mientras estamos
                    // recorriendo la misma lista (ConcurrentModificationException).
                    // Por lo tanto la añadimos a otra lista para eliminarla al salir del bucle.
                    asignSolEliminar.add(asignSol);
                }
                // }
            }

            // Eliminamos las asignacionesAsignadas Solicitadas que se han cancelado en la tabla resumen.
            for (CodAsignacionAsignada asignSol : asignSolEliminar) {
                solicitud.removeAsignacionCodigoAsignada(asignSol);
            }

            // Agregamos a la solicitud las asignacionesAsignadas agregadas a la tabla resumen
            // y las persistimos
            for (CodAsignacionAsignada asignSol : listaAsignacionCodigos) {
                if ((!arrayContains(solicitud.getAsignacionesAsignadas(), asignSol))) {
                    solicitud.addAsignacionCodigoAsignada(asignSol);
                }
            }

            // proceso para actualizar o registrar el proveedor solicitante
            registroActualizaProveedorSolicitante();

            // Guardamos los cambios y generamos los nuevos registros
            solicitud = serviceAsignacion
                    .saveOrUpdateSolicitudAsignacionCodigo((SolicitudAsignacionCodIdn) solicitud);
            // Actualizamos la solicitud para todos los tabs
            getWizard().setSolicitud(solicitud);

            // Una vez persistidas las Asignaciones asignadas rehacemos la tabla resumen para que todas
            // tengan el id ya generado
            listaAsignacionCodigos.clear();
            // listaAsignacionCodigos.addAll(serviceAsignacion.findAllAsignacionesAsignadas(solicitud.getId()));
            listaAsignacionCodigos.addAll(solicitud.getAsignacionesAsignadas());

            return true;
        } catch (RegistroModificadoException rme) {
            MensajesBean.addErrorMsg(MSG_ID, Errores.ERROR_0015);
        } catch (Exception e) {
            LOGGER.error("Error inesperado", e);
            MensajesBean.addErrorMsg(MSG_ID, Errores.ERROR_0004);
        }
        return false;
    }

    /**
     * Aplica las asignaciones seleccionadas por el usuario.
     * @return True si se han aplicado correctamente las asignaciones.
     */
    private boolean aplicarAsignacionesAsignadas() {
        try {
            // Aplicamos las redistribuciones solicitadas
            SolicitudAsignacionCodIdn solAsign = serviceAsignacion.applyAsignacionesAsignadas(solicitud);
            // Asociamos la nueva instancia de solicitud al Wizard
            this.getWizard().setSolicitud(solAsign);
            // Continuamos a la siguiente pestaña
            return true;
        } catch (RegistroModificadoException rme) {
            MensajesBean.addErrorMsg(MSG_ID, Errores.ERROR_0015);
        } catch (Exception e) {
            LOGGER.error("Error inesperado", e);
            MensajesBean.addErrorMsg(MSG_ID, Errores.ERROR_0004);
        }
        return false;
    }

    /**
     * Metodo para cambiar el estado de la solicitud a Terminada
     */
    private void terminarSolicitud() {
        Set<String> edosATerminar = new HashSet<>(
                Arrays.asList(EstadoSolicitud.SOLICITUD_CANCELADA,
                        EstadoSolicitud.SOLICITUD_TERMINADA,
                        EstadoSolicitud.SOLICITUD_DESECHADO));

        if (!edosATerminar.contains(solicitud.getEstadoSolicitud().getCodigo())) {
            try {
                EstadoSolicitud es = new EstadoSolicitud();
                es.setCodigo(EstadoSolicitud.SOLICITUD_TERMINADA);
                es.setDescripcion(EstadoSolicitud.SOLICITUD_TERMINADA_STR);
                solicitud.setEstadoSolicitud(es);

                EstatusAsignacionCidn estatusAsignacionCidn = new EstatusAsignacionCidn();
                estatusAsignacionCidn.setCodigo(EstatusAsignacionCidn.ASIGNADO);
                estatusAsignacionCidn.setDescripcion(EstatusAsignacionCidn.TXT_ASIGNADO);
                for (CodAsignacionSolicitada asignSol : solicitud.getAsignacionesSolicitadas()) {
                    if (asignSol.getSolicitudAsignacion().getId().equals(solicitud.getId())) {
                        asignSol.setEstatus(estatusAsignacionCidn);
                        break;
                    }
                }

                serviceAsignacion.saveOrUpdateSolicitudAsignacionCodigo(solicitud);

            } catch (Exception e) {
                LOGGER.error("Error: " + e.getMessage());
            }
        }
    }

    /**
     * Filtra los códigos libres si es IDA, dada la regla de negocio HU 1.13 IDA>500
     * @throws Exception
     */
   public void actualizaCodigosLibres() throws Exception {
       //validarAplicaConvenio();
	  if(datos.getTipoCodigoSeleccionado()!=null && datos.getTipoCodigoSeleccionado().equals(IDA)) {
		   BigDecimal minCodIDA= new BigDecimal(parametrosService.getParamByName(MIN_VAL_COD_LIBRES_IDA));
		   List<Integer> codLibres=serviceAsignacion.findAllCodigosLibresInteger();
		   List<Integer> codFiltrados= new ArrayList<>();
		   for(Object currentCode: codLibres) {
			   BigDecimal cCode= new BigDecimal(currentCode.toString());
			   if(cCode.compareTo(minCodIDA)>=0) {
				   codFiltrados.add(cCode.intValue());
			   }
		   }
		   datos.setListadoCodigosLibres(codFiltrados);
	   }
	   else {
		   datos.setListadoCodigosLibres(serviceAsignacion.findAllCodigosLibresInteger());
	   }

	   LOGGER.error("Codigo sel: " + datos.getTipoCodigoSeleccionado());
   }

    /**
     * Meotod para iniciarlizar los valores del convenio cuando se da SI
     */
    public void iniciarValoresConvenio() {
        try {
            if (aplicarConvenio) {
                // iniciar campos para crear convenios
                datos.setListadoTiposRedConvenio(serviceAsignacion.findAllTiposRed());
                datos.setListaProveedores(serviceAsignacion.findAllProveedoresActivosAux());
                limpiarDatosConvenio();
                desacBotonAgregarConvenio = true;
                desacBotonSelect = true;
            } else {
                desacBotonAgregarConvenio = false;
                desacBotonSelect = false;
            }
        } catch (Exception e) {
            e.printStackTrace();
            LOGGER.error("ERROR: " + e.getMessage());
        }
    }

    /**
     * Metodo para limpiar los datos del convenio
     */
    private void limpiarDatosConvenio() {
        datos.setContrato(null);
        datos.setObservaciones(null);
        datos.setCodigosIdo(new ArrayList<>());
        datos.setCodigosBcd(new ArrayList<>());
        datos.setIdoSeleccionado(null);
        datos.setBcdSeleccionado(null);
        datos.setFechaCelebracion(null);
        datos.setProvSeleccionado(null);
        datos.setTipoRedConvenio(null);
    }

    private boolean validaCodigosLibres(){
        boolean allAvialable = true;
        for (CodAsignacionAsignada codAsigAsignada : listaAsignacionCodigos) {
            // verificar si existe por si ya fue anteriormente asignada no hacer nada
            Boolean existeCodigo = serviceAsignacion.existeCodigoLibre(codAsigAsignada.getCodigoLibre());
            if (Boolean.FALSE.equals(existeCodigo)){
                MensajesBean.addErrorMsg(MSG_ID, "No fue posible realizar la asignación, el codigo "+codAsigAsignada.getCodigoLibre()+" no esta libre.", "");
                allAvialable = false;
            }
        }
        return allAvialable;
    }
    /**
     * Metodo para ejecución cuando se da clic en boton de aplicar asignaciones
     */
    public void asignarAsignacionesCodigos() {
        try {
            //valida si el codigo se encuentra libre aun {
            if (validaCodigosLibres()){
                this.aplicarAsignacionesAsignadas();
                listaAsignacionCodigos.clear();
                listaAsignacionCodigos.addAll(serviceAsignacion.findAllAsignacionesAsignadas(solicitud.getId()));
                realizarProcesoPasarCodigoLibre();
                actualizarTotalesCalcularPorcentaje();
                actualizaCodigosLibres();
                this.bitacoraService.add("Codigo asignado CDG:"+datos.getCodigoLibreSeleccionado() , CatalogoModulo.CODIGOS_DE_IDENTIFICACION,datos.getProveedor().getId(), CatalogoSubmodulo.ASIGNACION_CODIGO_IDENTIFICACION_A_PST);
                this.guardarCambios();
                this.terminarSolicitud();
                MensajesBean.addInfoMsg(MSG_ID, "Se registrarón las asignaciones correctamente.", "");
            }
        } catch (Exception e) {
            e.printStackTrace();
            LOGGER.error("ERROR: " + e.getMessage());
        }

    }


    /**
     * Obtiene el codigo bcd en caso de que el codigo pasado sea ido
     * @param newCodigo
     * @return
     */
    private CatalogoCodigosPst getCatalogoCodigoBCD(CatalogoCodigosPst newCodigo){
        CatalogoCodigosPst codigoBcd = null;
        try {
            if(newCodigo.getTipoCodigo().getTipoCodigo().equals(CatalogoTipoCodigo.IDO_STR)){
                codigoBcd = new CatalogoCodigosPst();
                CatalogoTipoCodigo tipoCodigoBcd= serviceAsignacion.findTipoCodigoByTipo(CatalogoTipoCodigo.BCD_STR);
                codigoBcd.setCodigo(newCodigo.getCodigo());
                codigoBcd.setTipoCodigo(tipoCodigoBcd);
                codigoBcd.setPst(newCodigo.getPst());
                codigoBcd.setFet(newCodigo.getFet());
                codigoBcd.setConcesionVigente(newCodigo.getConcesionVigente());
                codigoBcd.setTipo(newCodigo.getTipo());
                codigoBcd.setUso(newCodigo.getUso());
                codigoBcd.setTipoConcesion(newCodigo.getTipoConcesion());
            }
        }catch (Exception e) {
            LOGGER.error("ERROR: " + e.getMessage());
        }
        return codigoBcd;
    }

    /**
     * Método para pasar el codigo libre al catalogo de codigos pst
     */
    private void realizarProcesoPasarCodigoLibre() {
        try {
            //consulta de codigoPst que tenga los datos de uso, tipo y tipoConcesion
            CatalogoCodigosPst codigosPst = this.serviceAsignacion.findByFet(solicitud.getFET());
            // pasar el codigo libre eliminar de catalogo libre y pasarlo a catalogo pst
            for (CodAsignacionAsignada codAsigAsignada : listaAsignacionCodigos) {
                // verificar si existe por si ya fue anteriormente asignada no hacer nada
                Boolean existeCodigo = serviceAsignacion.existeCodigoLibre(codAsigAsignada.getCodigoLibre());
                if (existeCodigo) {
                    // si el codigo esta pendiente procesar, en caso contrario ya fue procesao anteriormente
                    CatalogoCodigosLibres codLibre = serviceAsignacion
                            .findCodigoLibreByCodigo(codAsigAsignada.getCodigoLibre());

                    if (codLibre != null) {
                        Boolean eliminado = serviceAsignacion.eliminarCodigoLibre(codLibre.getId());
                        if (eliminado) {
                            // pasar el codigo libre colocando la bandera
                            CatalogoCodigosPst cCodPst = new CatalogoCodigosPst();
                      	
                        	List<CatalogoCodigosPst> codigos = datos.getProveedor().getCodigosPst();
                        	// Se agrega validación para identificar si existe un nuevo código IDA o IDO con valor de 0, derivado del proceso de alta desde el RPC, a fin de recuperar el identificador de dicho registro para asignar el valor del nuevo código
                        	for (CatalogoCodigosPst codigo:codigos) {
                                if(Objects.isNull(codigo.getTipoCodigo()) && Objects.isNull(codigo.getCodigo()) || (codigo.getTipoCodigo().getId().intValue() == codAsigAsignada.getTipoCodigo().getId().intValue() &&
                        				codigo.getCodigo().intValue() == 0)) {
                        			cCodPst.setId(codigo.getId());
                        		}
                        	}
                        	
                            cCodPst.setPst(datos.getProveedor());
                            cCodPst.setTipoCodigo(codAsigAsignada.getTipoCodigo());
                            cCodPst.setCodigo(codLibre.getCodigo());
                            cCodPst.setFet(solicitud.getFET());
                            if (Objects.nonNull(codigosPst)){
                                cCodPst.setTipo(codigosPst.getTipo());
                                cCodPst.setUso(codigosPst.getUso());
                                cCodPst.setTipoConcesion(codigosPst.getTipoConcesion());
                                cCodPst.setConcesionVigente(codigosPst.getConcesionVigente());
                            }

                            // cCodPst.setCodigoAsignado(true);
                            CatalogoCodigosPst newCodPST = serviceAsignacion.saveOrUpdateCatalogoCodigosPst(cCodPst);
                            CatalogoCodigosPst newBcd = this.getCatalogoCodigoBCD(newCodPST);

                            Proveedor provAuz = this.serviceAsignacion.findProveedorById(solicitud.getProveedorSolicitante().getId());

                            if (Objects.nonNull(newBcd)) {
                                serviceAsignacion.saveOrUpdateCatalogoCodigosPst(newBcd);
                                provAuz.getCodigosPst().add(newBcd);
                                provAuz.setBcd(newBcd.getCodigo());
                            }
                            solicitud.getProveedorSolicitante().getCodigosPst().add(newCodPST);
                            //seteamos el tipo de codigo al catalogo pst
                            if (newCodPST.getTipoCodigo().getTipoCodigo().equals(CatalogoTipoCodigo.IDO_STR)) {
                                provAuz.setIdo(newCodPST.getCodigo());
                                provAuz.setIdOperador(newCodPST.getCodigo());
                            }
                            if (newCodPST.getTipoCodigo().getTipoCodigo().equals(CatalogoTipoCodigo.IDA_STR)) {
                                provAuz.setIda(newCodPST.getCodigo());
                            }
                            Proveedor newProv = serviceAsignacion.saveOrUpdateProveedorSolicitante(provAuz);
                            this.solicitud.setProveedorSolicitante(newProv);

                            if (newCodPST != null)
                                MensajesBean.addInfoMsg(MSG_ID, "Se registro el código libre: " + newCodPST.getCodigo()
                                        + " correctamente con identificador: " + newCodPST.getId() + ".", "");

                        }
                    }
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
            LOGGER.error("ERROR: " + e.getMessage());
        }
    }

    /**
     * Metodo para eliminar la asignacion del codigo y a su vez regresar el codigo libre como disponible
     */
    public void eliminarAsignacionCodigo() {
        try {
            // Si no tiene ID, es que aún no se ha persistido y no existe en la solicitud.
            if (codIdnConvenio != null) {
                // if (codIdnConvenio.getEstatus().getCodigo().equals(EstatusAsignacionCps.PENDIENTE)) {
                List<CodAsignacionAsignada> listAux = listaAsignacionCodigos;
                CodAsignacionAsignada forRemove = null;
                for (CodAsignacionAsignada cod : listAux){
                    if (Objects.equals(cod.getId(), codIdnConvenio.getId())){
                        forRemove = cod;
                        break;
                    }
                }
                listaAsignacionCodigos.remove(forRemove);
                // Guardamos los cambios y actualizamos la solicitud y asignaciones asignadas
                this.guardarCambios();

                if (codIdnConvenio.getEstatus().getCodigo().equals(EstatusAsignacionCps.ASIGNADO)) {
                    // el codigo ya estaba asignado se puede regresar
                    realizarProcesoRegresarCodigoLibre(codIdnConvenio);
                }
                MensajesBean.addInfoMsg(MSG_ID, "Asignación de código cancelada correctamente.", "");
                this.bitacoraService.add("Cancelacion de asiganacion de codigo CDG:"+codIdnConvenio.getCodigoLibre(), CatalogoModulo.CODIGOS_DE_IDENTIFICACION,datos.getProveedor().getId(), CatalogoSubmodulo.ASIGNACION_CODIGO_IDENTIFICACION_A_PST);
                // } else {
                // MensajesBean.addWarningMsg(MSG_ID,
                // "No se puede cancelar la asignación seleccionada por que ya ha sido asignada anteriormente.",
                // "");
                // }
            }
            desacAplicarAsignCodigo = (listaAsignacionCodigos.isEmpty());

            // si ya fueron eliminados los codigos asignados previamente se vuelve a realizar el count para
            // actulizar valores
            actualizarTotalesCalcularPorcentaje();
            actualizarListadosCodigos();
            actualizaCodigosLibres();
        } catch (Exception e) {
            e.printStackTrace();
            LOGGER.error("ERROR: " + e.getMessage());
        }
    }

    /**
     * Metodo para regresar el codigo libre de cat pst a cat codigos libres y ponerlo como disponible
     * @param codIdnConvenio
     */
    private void realizarProcesoRegresarCodigoLibre(CodAsignacionAsignada codIdnConvenio) {
        // buscar si ya esta asignado eliminar el codigo pero volver a pasar de codigosPSt a codigosLibres
        try {
            CatalogoCodigosPst cCodPst = serviceAsignacion
                    .findCodigoPstByCodigoAndProv(codIdnConvenio.getCodigoLibre(),
                            codIdnConvenio.getProveedorSolicitante().getId());

            if (cCodPst != null) {
                Boolean eliminado = serviceAsignacion.eliminarCodigoPst(cCodPst.getId());
                if (eliminado) {
                    CatalogoCodigosLibres catCodLibre = new CatalogoCodigosLibres();
                    catCodLibre.setCodigo(codIdnConvenio.getCodigoLibre());
                    CatalogoCodigosLibres newCatCodLibre = serviceAsignacion
                            .saveOrUpdateCatalogoCodigosLibres(catCodLibre);

                    List<CatalogoCodigosPst> listAux = solicitud.getProveedorSolicitante().getCodigosPst();
                    for (CatalogoCodigosPst codigo: listAux){
                        if (codigo.getId().equals(cCodPst.getId())){
                            solicitud.getProveedorSolicitante().getCodigosPst().remove(codigo);
                            break;
                        }
                    }

                    if (newCatCodLibre != null)
                        MensajesBean.addInfoMsg(MSG_ID,
                                "Se registró nuevamente el código libre:" + codIdnConvenio.getCodigoLibre()
                                        + ", con identificador: " + newCatCodLibre.getId()
                                        + " en el catálogo correctamente.",
                                "");
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
            LOGGER.error("ERROR: " + e.getMessage());
        }

    }

    /**
     * Metodo para actualizar los totales a calcular de la tabla de codigos disponibles, usados y porcentaje
     */
    private void actualizarTotalesCalcularPorcentaje() {
        datos.setListaTotalesPorcentaje(new ArrayList<DatosTotalesAsign>());

        DatosTotalesAsign datTotales = new DatosTotalesAsign();
        try {
            datTotales.setTotalCodigosDisponibles(serviceAsignacion.countCodigosLibresDisponibles());
            // datTotales.setTotalCodigosAsignados(serviceAsignacion.countCodigosPstAsignados());

            /* FORMULA PARA PORCENTAJE */
            if (datTotales.getTotalCodigosDisponibles() > 0) {
                int asignadosAux = (datTotales.getTotalCodigos() - datTotales.getTotalCodigosDisponibles());
                datTotales.setTotalCodigosAsignados(asignadosAux);

                double vAsign = Math.round(asignadosAux * 100);
                Float porcentajeTot = (float) (vAsign / datTotales.getTotalCodigos());
                datTotales.setPorcentajeDeUso(porcentajeTot);
                datos.getListaTotalesPorcentaje().add(datTotales);
            }

        } catch (Exception e) {
            e.printStackTrace();
            LOGGER.error("ERROR: " + e.getMessage());
        }
    }

    /**
     * Metodo para actualizar el listado de codigos cada que sea necesario para actualizar los codigos libres
     */
    private void actualizarListadosCodigos() {
        try {
            datos.setListadoTipoCodigo(serviceAsignacion.findAllTiposCodigosValores());
            actualizaCodigosLibres();
        } catch (Exception e) {
            e.printStackTrace();
            LOGGER.error("ERROR: " + e.getMessage());
        }
    }

    /**
     * Indica si una lista contiene una CodIdentificacionConvenio sin usar los métos Equals de Object.
     * @param pList Lista de objetos CodIdentificacionConvenio
     * @param pAsignSol CodIdentificacionConvenio a comparar
     * @return True si la CodIdentificacionConvenio esta en la lista
     * @throws Exception en caso de error
     */
    private boolean arrayContains(List<CodAsignacionAsignada> pList, CodAsignacionAsignada pAsignSol)
            throws Exception {
        // Cuando se guardan los cambios las CodIdentificacionConvenio tienen otra instancia diferente dada
        // por JPA y, por lo tanto, no se pueden comparar con las almacenadas en la lista interna. Es necesario
        // comparar por los campos clave para saber si nos estamos refiriendo a la misma.
        for (CodAsignacionAsignada cIdn : pList) {
            if (cIdn.getCodigoLibre().equals(pAsignSol.getCodigoLibre()))
                return true;
        }
        return false;
    }

    @Override
    public void resetTab() {
        if (this.isIniciado()) {
            aplicarConvenio = false;
            desabBotonCrearConvenio = true;

            datos.setProveedor(null);
            datos.getListadoTiposRed().clear();
            datos.getListadoEstados().clear();
            datos.getListadoTipoPst().clear();
            datos.getListadoEstatus().clear();
        }
    }

    // GETTERS Y SETTERS

    public Solicitud getSolicitud() {
        return solicitud;
    }

    public int getRegistroPorPagina() {
        return registroPorPagina;
    }

    public void setRegistroPorPagina(int registroPorPagina) {
        this.registroPorPagina = registroPorPagina;
    }

    public AsignacionCodDatos getDatos() {
        return datos;
    }

    public void setDatos(AsignacionCodDatos datos) {
        this.datos = datos;
    }

    public boolean isAplicarConvenio() {
        return aplicarConvenio;
    }

    public void setAplicarConvenio(boolean aplicarConvenio) {
        this.aplicarConvenio = aplicarConvenio;
    }

    public boolean isDesabBotonCrearConvenio() {
        return desabBotonCrearConvenio;
    }

    public void setDesabBotonCrearConvenio(boolean desabBotonCrearConvenio) {
        this.desabBotonCrearConvenio = desabBotonCrearConvenio;
    }

    public boolean isDesacBotonAgregarConvenio() {
        return desacBotonAgregarConvenio;
    }

    public void setDesacBotonAgregarConvenio(boolean desacBotonAgregarConvenio) {
        this.desacBotonAgregarConvenio = desacBotonAgregarConvenio;
    }

    public CodAsignacionAsignada getCodIdnConvenio() {
        return codIdnConvenio;
    }

    public void setCodIdnConvenio(CodAsignacionAsignada codIdnConvenio) {
        this.codIdnConvenio = codIdnConvenio;
    }

    public List<CodAsignacionAsignada> getListaAsignacionCodigos() {
        return listaAsignacionCodigos;
    }

    public void setListaAsignacionCodigos(List<CodAsignacionAsignada> listaAsignacionCodigos) {
        this.listaAsignacionCodigos = listaAsignacionCodigos;
    }

    public boolean isDesacBotonSelect() {
        return desacBotonSelect;
    }

    public void setDesacBotonSelect(boolean desacBotonSelect) {
        this.desacBotonSelect = desacBotonSelect;
    }

    public boolean isDesacAplicarAsignCodigo() {
        return desacAplicarAsignCodigo;
    }

    public void setDesacAplicarAsignCodigo(boolean desacAplicarAsignCodigo) {
        this.desacAplicarAsignCodigo = desacAplicarAsignCodigo;
    }

    public boolean isRegistrarConvenio() {
        return registrarConvenio;
    }

    public void setRegistrarConvenio(boolean registrarConvenio) {
        this.registrarConvenio = registrarConvenio;
    }

    public boolean isPassSegura() {
        return passSegura;
    }

    public void setPassSegura(boolean passSegura) {
        this.passSegura = passSegura;
    }

    public boolean isSolicitudManual() {
        return solicitudManual;
    }

    public void setSolicitudManual(boolean solicitudManual) {
        this.solicitudManual = solicitudManual;
    }

    public boolean isObligatorioConvenio() {
        return obligatorioConvenio;
    }

    public void setObligatorioConvenio(boolean obligatorioConvenio) {
        this.obligatorioConvenio = obligatorioConvenio;
    }
}
