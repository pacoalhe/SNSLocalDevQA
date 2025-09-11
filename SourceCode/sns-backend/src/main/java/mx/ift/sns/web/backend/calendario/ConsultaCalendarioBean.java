package mx.ift.sns.web.backend.calendario;

import java.io.IOException;
import java.io.Serializable;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;

import javax.annotation.PostConstruct;
import javax.ejb.EJB;
import javax.faces.bean.ManagedBean;
import javax.faces.bean.ViewScoped;
import javax.faces.context.ExternalContext;
import javax.faces.context.FacesContext;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpSession;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import mx.ift.sns.modelo.bitacora.CatalogoModulo;
import mx.ift.sns.modelo.bitacora.CatalogoSubmodulo;
import mx.ift.sns.modelo.calendario.CatalogoCalendar;
import mx.ift.sns.modelo.usu.Usuario;
import mx.ift.sns.negocio.IBitacoraService;
import mx.ift.sns.negocio.calendario.ICalendarioService;
import mx.ift.sns.negocio.usu.IUsuariosService;
import mx.ift.sns.web.backend.common.MensajesBean;

@ManagedBean(name = "consultaCalendarioBean")
@ViewScoped
public class ConsultaCalendarioBean implements Serializable {

    /**
     * Serial Version.
     */
    private static final long serialVersionUID = 1L;

    /** Logger. */
    private static final Logger log = LoggerFactory.getLogger(ConsultaCalendarioBean.class);

    /** Id del mensaje. */
    private static final String MSG_ID = "MSG_Calendario";

    private static Locale localeES = new Locale("es", "ES");

    private static SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy", localeES);

    /** Servicio de Calendario. */
    @EJB(mappedName = "CalendarioService")
    private ICalendarioService calendarioService;
    
    /** Servicio de BitacoraService. */
    @EJB(mappedName = "BitacoraService")
    private IBitacoraService bitacoraService;

    /** Servicio de UsuarioService. */
    @EJB(mappedName = "UsuariosService")
    private IUsuariosService usuariosService;

    /** Uid del usuario en sesión. */
    private String uid;
    
    /** Usuario en sesión **/
    private Usuario user;

    private CatalogoCalendar calendario;

    private CatalogoCalendar catSeleccionado;

    private List<CatalogoCalendar> inhabilesEnero;

    private List<CatalogoCalendar> inhabilesFebrero;

    private List<CatalogoCalendar> inhabilesMarzo;

    private List<CatalogoCalendar> inhabilesAbril;

    private List<CatalogoCalendar> inhabilesMayo;

    private List<CatalogoCalendar> inhabilesJunio;

    private List<CatalogoCalendar> inhabilesJulio;

    private List<CatalogoCalendar> inhabilesAgosto;

    private List<CatalogoCalendar> inhabilesSeptiembre;

    private List<CatalogoCalendar> inhabilesOctubre;

    private List<CatalogoCalendar> inhabilesNoviembre;

    private List<CatalogoCalendar> inhabilesDiciembre;

    private List<Integer> anios;

    private Integer anio = 2000;

    private Integer anioSeleccionado = 0;

    private Date fechaEnero;
    private Date fechaFinalEnero;
    private Date diaEnero;

    private Date fechaFebrero;
    private Date fechaFinalFebrero;
    private Date diaFebrero;

    private Date fechaMarzo;
    private Date fechaFinalMarzo;
    private Date diaMarzo;

    private Date fechaAbril;
    private Date fechaFinalAbril;
    private Date diaAbril;

    private Date fechaMayo;
    private Date fechaFinalMayo;
    private Date diaMayo;

    private Date fechaJunio;
    private Date fechaFinalJunio;
    private Date diaJunio;

    private Date fechaJulio;
    private Date fechaFinalJulio;
    private Date diaJulio;

    private Date fechaAgosto;
    private Date fechaFinalAgosto;
    private Date diaAgosto;

    private Date fechaSeptiembre;
    private Date fechaFinalSeptiembre;
    private Date diaSeptiembre;

    private Date fechaOctubre;
    private Date fechaFinalOctubre;
    private Date diaOctubre;

    private Date fechaNoviembre;
    private Date fechaFinalNoviembre;
    private Date diaNoviembre;

    private Date fechaDiciembre;
    private Date fechaFinalDiciembre;
    private Date diaDiciembre;

    private String anioEnero;
    private Calendar calendarJan;

    private String anioFebrero;
    private Calendar calendarFeb;

    private String anioMarzo;
    private Calendar calendarMar;

    private String anioAbril;
    private Calendar calendarAbr;

    private String anioMayo;
    private Calendar calendarMay;

    private String anioJunio;
    private Calendar calendarJun;

    private String anioJulio;
    private Calendar calendarJul;

    private String anioAgosto;
    private Calendar calendarAgo;

    private String anioSeptiembre;
    private Calendar calendarSep;

    private String anioOctubre;
    private Calendar calendarOct;

    private String anioNoviembre;
    private Calendar calendarNov;

    private String anioDiciembre;
    private Calendar calendarDic;
    
    private boolean mostrarCalendario = false;

    public ConsultaCalendarioBean() {
    }

    @PostConstruct
    public void init() {
        log.debug("Iniciando ConsultaCalendarioBean..........!");
        calendario = new CatalogoCalendar();
        
        ExternalContext ec = FacesContext.getCurrentInstance().getExternalContext();
        HttpSession session = (HttpSession) ec.getSession(false);
        uid = (String) session.getAttribute("uid");
        user = usuariosService.findUsuario(uid);

    }

    public void reload() throws IOException {
        ExternalContext ec = FacesContext.getCurrentInstance().getExternalContext();
        ec.redirect(((HttpServletRequest) ec.getRequest()).getRequestURI());
        // ec.isResponseCommitted();
    }

    public void busqueda() {
        log.debug("Inicia busqueda()......................");
        log.debug("Año seleccionado: " + anio);
        
        if (anio != null && anio >= Calendar.YEAR) {
        	mostrarCalendario =  true;
	        try {
	            gets();
	        } catch (ParseException e) {
	            e.printStackTrace();
	        }
        }else {
        	MensajesBean.addErrorMsg(
                    MSG_ID, "Debe seleccionar un año para continuar", "");
        }
    }

    public void gets() throws ParseException {
        getInhabilesEnero();
        getInhabilesFebrero();
        getInhabilesMarzo();
        getInhabilesAbril();
        getInhabilesMayo();
        getInhabilesJunio();
        getInhabilesJulio();
        getInhabilesAgosto();
        getInhabilesSeptiembre();
        getInhabilesOctubre();
        getInhabilesNoviembre();
        getInhabilesDiciembre();
    }

    public void removeDay(CatalogoCalendar calendar) {
        log.debug("Inicia removeDay()......................");
        catSeleccionado = calendar;
        log.debug("Dia seleccionado: " + catSeleccionado);
        calendarioService.eliminaDiaInhabil(catSeleccionado);
        
        String mensaje = "Se eliminó el día " + sdf.format(catSeleccionado.getDiaInhabil()) + " del calendario de días inhábiles";
    	bitacoraService.add(user, mensaje, CatalogoModulo.CATALOGOS, null, CatalogoSubmodulo.CALENDARIOS);

    }

    /////////////////////// ENERO //////////////////
    public Date getFechaEnero() throws ParseException {
        anioEnero = "01/01/" + anio + "";
        calendarJan = Calendar.getInstance();
        calendarJan.setTime(sdf.parse(anioEnero));

        if (calendarJan.get(Calendar.YEAR) > 2022 && calendarJan.get(Calendar.YEAR) < 2050) {
            return fechaEnero = sdf.parse(anioEnero);
        }

        return fechaEnero;
    }

    public Date getFechaFinalEnero() throws ParseException {
        anioEnero = "31/01/" + anio + "";
        calendarJan = Calendar.getInstance();
        calendarJan.setTime(sdf.parse(anioEnero));

        if (calendarJan.get(Calendar.YEAR) > 2022 && calendarJan.get(Calendar.YEAR) < 2050) {
            return fechaFinalEnero = sdf.parse(anioEnero);
        }

        log.debug("Enero final: " + fechaFinalEnero);
        return fechaFinalEnero;
    }

    public void setFechaFinalEnero(Date fechaFinalEnero) {
        this.fechaFinalEnero = fechaFinalEnero;
    }

    public String getJanuaryDay() {
        if (fechaEnero == null) {
            return "";
        } else {
            String message = String.format("Seleccionó '%s'",
                    sdf.format(fechaEnero));
            diaEnero = fechaEnero;
            return message;
        }
    }

    public void configuraEnero() {
        log.debug("Inicia configuraEnero.......................!");

        Calendar calendarMonth = Calendar.getInstance();
        calendarMonth.setTime(getDiaEnero());

        if (calendarMonth.get(Calendar.YEAR) == getAnio()) {

            if (calendarMonth.get(Calendar.MONTH) == Calendar.JANUARY) {

                if (!(calendarMonth.get(Calendar.DAY_OF_WEEK) == Calendar.SATURDAY)
                        && !(calendarMonth.get(Calendar.DAY_OF_WEEK) == Calendar.SUNDAY)) {

                    try {
                        if (!(calendarioService.diaInhabilExistente(getDiaEnero()))) {
                            calendario.setAnio(getAnio());
                            calendario.setDiaInhabil(getDiaEnero());
                            calendarioService.configuraDiaCalendario(calendario);
                            
                            String mensaje = "Se agregó el día " + sdf.format(getDiaEnero()) + " al calendario de días inhábiles";
                        	bitacoraService.add(user, mensaje, CatalogoModulo.CATALOGOS, null, CatalogoSubmodulo.CALENDARIOS);
                        	
                            MensajesBean.addInfoMsg(MSG_ID, "Se agrego el dia inhabil: " + sdf.format(getDiaEnero()),
                                    "");
                        } else {
                            MensajesBean.addErrorMsg(
                                    MSG_ID, "El dia: " + sdf.format(getDiaEnero()) + " ya esta configurado!", "");
                        }
                    } catch (ParseException e) {
                        log.debug("Error al tratar la fecha seleccionada.");
                        e.printStackTrace();
                    }

                } else {
                    MensajesBean.addErrorMsg(MSG_ID, "Seleccione un dia de Lunes a Viernes!", "");
                }
            } else {
                MensajesBean.addErrorMsg(MSG_ID, "Seleccione un dia de Enero!", "");
            }
        } else {
            MensajesBean.addErrorMsg(MSG_ID, "Seleccione el mes de Enero del año: " + getAnio(), " seleccionado");
        }
    }

    public void setFechaEnero(Date fechaEnero) {
        this.fechaEnero = fechaEnero;
    }

    public Date getDiaEnero() {
        return diaEnero;
    }

    public void setDiaEnero(Date diaEnero) {
        this.diaEnero = diaEnero;
    }

    public List<CatalogoCalendar> getInhabilesEnero() throws ParseException {
        if (inhabilesEnero == null) {
            inhabilesEnero = new ArrayList<>();

            inhabilesEnero = calendarioService.getDiasInhabilesByMonth(getFechaEnero(), getFechaFinalEnero());

        } else {
            inhabilesEnero.clear();

            inhabilesEnero = calendarioService.getDiasInhabilesByMonth(getFechaEnero(), getFechaFinalEnero());

        }

        return inhabilesEnero;
    }

    public void setInhabilesEnero(List<CatalogoCalendar> inhabilesEnero) {
        this.inhabilesEnero = inhabilesEnero;
    }

    ////////////////// FEBRERO //////////////////////
    public Date getFechaFebrero() throws ParseException {
        anioFebrero = "01/02/" + anio + "";
        calendarFeb = Calendar.getInstance();
        calendarFeb.setTime(sdf.parse(anioFebrero));

        if (calendarFeb.get(Calendar.YEAR) > 2022 && calendarFeb.get(Calendar.YEAR) < 2050) {
            return fechaFebrero = sdf.parse(anioFebrero);
        }

        return fechaFebrero;
    }

    public Date getFechaFinalFebrero() throws ParseException {
        anioFebrero = "28/02/" + anio + "";
        calendarFeb = Calendar.getInstance();
        calendarFeb.setTime(sdf.parse(anioFebrero));

        if (calendarFeb.get(Calendar.YEAR) > 2022 && calendarFeb.get(Calendar.YEAR) < 2050) {
            return fechaFinalFebrero = sdf.parse(anioFebrero);
        }

        log.debug("Febrero final: " + fechaFinalFebrero);
        return fechaFinalFebrero;
    }

    public void setFechaFinalFebrero(Date fechaFinalFebrero) {
        this.fechaFinalFebrero = fechaFinalFebrero;
    }

    public String getFebruaryDay() {
        if (fechaFebrero == null) {
            return "";
        } else {
            String message = String.format("Seleccionó '%s'",
                    sdf.format(fechaFebrero));
            diaFebrero = fechaFebrero;
            return (message);
        }
    }

    public void configuraFebrero() {
        log.debug("Inicia configuraFebrero.......................!");

        Calendar calendarMonth = Calendar.getInstance();
        calendarMonth.setTime(getDiaFebrero());

        if (calendarMonth.get(Calendar.YEAR) == getAnio()) {
            if (calendarMonth.get(Calendar.MONTH) == Calendar.FEBRUARY) {
                if (!(calendarMonth.get(Calendar.DAY_OF_WEEK) == Calendar.SATURDAY)
                        && !(calendarMonth.get(Calendar.DAY_OF_WEEK) == Calendar.SUNDAY)) {
                    try {
                        if (!(calendarioService.diaInhabilExistente(getDiaFebrero()))) {
                            calendario.setAnio(getAnio());
                            calendario.setDiaInhabil(getDiaFebrero());
                            calendarioService.configuraDiaCalendario(calendario);
                            
                            String mensaje = "Se agregó el día " + sdf.format(getDiaFebrero()) + " al calendario de días inhábiles";
                        	bitacoraService.add(user, mensaje, CatalogoModulo.CATALOGOS, null, CatalogoSubmodulo.CALENDARIOS);
                        	
                            MensajesBean.addInfoMsg(MSG_ID, "Se agrego el dia inhabil: " + sdf.format(getDiaFebrero()),
                                    "");
                        } else {
                            MensajesBean.addErrorMsg(
                                    MSG_ID, "El dia: " + sdf.format(getDiaFebrero()) + " ya esta configurado!", "");
                        }
                    } catch (ParseException e) {
                        log.debug("Error al tratar la fecha seleccionada.");
                        e.printStackTrace();
                    }
                } else {
                    MensajesBean.addErrorMsg(MSG_ID, "Seleccione un dia de Lunes a Viernes!", "");
                }
            } else {
                MensajesBean.addErrorMsg(MSG_ID, "Seleccione un dia de Febrero!", "");
            }
        } else {
            MensajesBean.addErrorMsg(MSG_ID, "Seleccione el mes de Febrero del año: " + getAnio(), " seleccionado");
        }
    }

    public void setFechaFebrero(Date fechaFebrero) {
        this.fechaFebrero = fechaFebrero;
    }

    public Date getDiaFebrero() {
        return diaFebrero;
    }

    public void setDiaFebrero(Date diaFebrero) {
        this.diaFebrero = diaFebrero;
    }

    public List<CatalogoCalendar> getInhabilesFebrero() throws ParseException {
        if (inhabilesFebrero == null) {
            inhabilesFebrero = new ArrayList<>();

            inhabilesFebrero = calendarioService.getDiasInhabilesByMonth(getFechaFebrero(), getFechaFinalFebrero());

        } else {
            inhabilesFebrero.clear();
            inhabilesFebrero = calendarioService.getDiasInhabilesByMonth(getFechaFebrero(), getFechaFinalFebrero());

        }
        return inhabilesFebrero;
    }

    public void setInhabilesFebrero(List<CatalogoCalendar> inhabilesFebrero) {
        this.inhabilesFebrero = inhabilesFebrero;
    }

    ////////////////////// MARZO ///////////////////
    public Date getFechaMarzo() throws ParseException {
        anioMarzo = "01/03/" + anio + "";
        calendarMar = Calendar.getInstance();
        calendarMar.setTime(sdf.parse(anioMarzo));

        if (calendarMar.get(Calendar.YEAR) > 2022 && calendarMar.get(Calendar.YEAR) < 2050) {
            return fechaMarzo = sdf.parse(anioMarzo);
        }

        // log.debug("Marzo: " + fechaMarzo);
        return fechaMarzo;
    }

    public Date getFechaFinalMarzo() throws ParseException {
        anioMarzo = "31/03/" + anio + "";
        calendarMar = Calendar.getInstance();
        calendarMar.setTime(sdf.parse(anioMarzo));

        if (calendarMar.get(Calendar.YEAR) > 2022 && calendarMar.get(Calendar.YEAR) < 2050) {
            return fechaFinalMarzo = sdf.parse(anioMarzo);
        }

        log.debug("Marzo final: " + fechaFinalMarzo);
        return fechaFinalMarzo;
    }

    public void setFechaFinalMarzo(Date fechaFinalMarzo) {
        this.fechaFinalMarzo = fechaFinalMarzo;
    }

    public String getMarchDay() {
        if (fechaMarzo == null) {
            return "";
        } else {
            String message = String.format("Seleccionó '%s'",
                    sdf.format(fechaMarzo));
            diaMarzo = fechaMarzo;
            return (message);
        }
    }

    public void configuraMarzo() {
        log.debug("Inicia configuraMarzo.......................!");

        Calendar calendarMonth = Calendar.getInstance();
        calendarMonth.setTime(getDiaMarzo());

        if (calendarMonth.get(Calendar.YEAR) == getAnio()) {
            if (calendarMonth.get(Calendar.MONTH) == Calendar.MARCH) {
                if (!(calendarMonth.get(Calendar.DAY_OF_WEEK) == Calendar.SATURDAY)
                        && !(calendarMonth.get(Calendar.DAY_OF_WEEK) == Calendar.SUNDAY)) {
                    try {
                        if (!(calendarioService.diaInhabilExistente(getDiaMarzo()))) {
                            calendario.setAnio(getAnio());
                            calendario.setDiaInhabil(getDiaMarzo());
                            calendarioService.configuraDiaCalendario(calendario);
                            
                            String mensaje = "Se agregó el día " + sdf.format(getDiaMarzo()) + " al calendario de días inhábiles";
                        	bitacoraService.add(user, mensaje, CatalogoModulo.CATALOGOS, null, CatalogoSubmodulo.CALENDARIOS);
                        	
                            MensajesBean.addInfoMsg(MSG_ID, "Se agrego el dia inhabil: " + sdf.format(getDiaMarzo()),
                                    "");
                        } else {
                            MensajesBean.addErrorMsg(
                                    MSG_ID, "El dia: " + sdf.format(getDiaMarzo()) + " ya esta configurado!", "");
                        }
                    } catch (ParseException e) {
                        log.debug("Error al tratar la fecha seleccionada.");
                        e.printStackTrace();
                    }
                } else {
                    MensajesBean.addErrorMsg(MSG_ID, "Seleccione un dia de Lunes a Viernes!", "");
                }
            } else {
                MensajesBean.addErrorMsg(MSG_ID, "Seleccione un dia de Marzo!", "");
            }
        } else {
            MensajesBean.addErrorMsg(MSG_ID, "Seleccione el mes de Marzo del año: " + getAnio(), " seleccionado");
        }
    }

    public void setFechaMarzo(Date fechaMarzo) {
        this.fechaMarzo = fechaMarzo;
    }

    public Date getDiaMarzo() {
        return diaMarzo;
    }

    public void setDiaMarzo(Date diaMarzo) {
        this.diaMarzo = diaMarzo;
    }

    public List<CatalogoCalendar> getInhabilesMarzo() throws ParseException {
        if (inhabilesMarzo == null) {
            inhabilesMarzo = new ArrayList<>();

            inhabilesMarzo = calendarioService.getDiasInhabilesByMonth(getFechaMarzo(), getFechaFinalMarzo());

        } else {
            inhabilesMarzo.clear();
            inhabilesMarzo = calendarioService.getDiasInhabilesByMonth(getFechaMarzo(), getFechaFinalMarzo());

        }
        return inhabilesMarzo;
    }

    public void setInhabilesMarzo(List<CatalogoCalendar> inhabilesMarzo) {
        this.inhabilesMarzo = inhabilesMarzo;
    }

    /////////////////// ABRIL ///////////////
    public Date getFechaAbril() throws ParseException {
        anioAbril = "01/04/" + anio + "";
        calendarAbr = Calendar.getInstance();
        calendarAbr.setTime(sdf.parse(anioAbril));

        if (calendarAbr.get(Calendar.YEAR) > 2022 && calendarAbr.get(Calendar.YEAR) < 2050) {
            return fechaAbril = sdf.parse(anioAbril);
        }

        return fechaAbril;
    }

    public String getAprilDay() {
        if (fechaAbril == null) {
            return "";
        } else {
            String message = String.format("Seleccionó '%s'",
                    sdf.format(fechaAbril));
            diaAbril = fechaAbril;
            return (message);
        }
    }

    public void configuraAbril() {
        log.debug("Inicia configuraAbril.......................!");

        Calendar calendarMonth = Calendar.getInstance();
        calendarMonth.setTime(getDiaAbril());

        if (calendarMonth.get(Calendar.YEAR) == getAnio()) {
            if (calendarMonth.get(Calendar.MONTH) == Calendar.APRIL) {
                if (!(calendarMonth.get(Calendar.DAY_OF_WEEK) == Calendar.SATURDAY)
                        && !(calendarMonth.get(Calendar.DAY_OF_WEEK) == Calendar.SUNDAY)) {
                    try {
                        if (!(calendarioService.diaInhabilExistente(getDiaAbril()))) {
                            calendario.setAnio(getAnio());
                            calendario.setDiaInhabil(getDiaAbril());
                            calendarioService.configuraDiaCalendario(calendario);
                            
                            String mensaje = "Se agregó el día " + sdf.format(getDiaAbril()) + " al calendario de días inhábiles";
                        	bitacoraService.add(user, mensaje, CatalogoModulo.CATALOGOS, null, CatalogoSubmodulo.CALENDARIOS);
                        	
                            MensajesBean.addInfoMsg(MSG_ID, "Se agrego el dia inhabil: " + sdf.format(getDiaAbril()),
                                    "");
                        } else {
                            MensajesBean.addErrorMsg(
                                    MSG_ID, "El dia: " + sdf.format(getDiaAbril()) + " ya esta configurado!", "");
                        }
                    } catch (ParseException e) {
                        log.debug("Error al tratar la fecha seleccionada.");
                        e.printStackTrace();
                    }
                } else {
                    MensajesBean.addErrorMsg(MSG_ID, "Seleccione un dia de Lunes a Viernes!", "");
                }
            } else {
                MensajesBean.addErrorMsg(MSG_ID, "Seleccione un dia de Abril!", "");
            }
        } else {
            MensajesBean.addErrorMsg(MSG_ID, "Seleccione el mes de Abril del año: " + getAnio(), " seleccionado");
        }
    }

    public void setFechaAbril(Date fechaAbril) {
        this.fechaAbril = fechaAbril;
    }

    public Date getDiaAbril() {
        return diaAbril;
    }

    public void setDiaAbril(Date diaAbril) {
        this.diaAbril = diaAbril;
    }

    public List<CatalogoCalendar> getInhabilesAbril() throws ParseException {
        if (inhabilesAbril == null) {
            inhabilesAbril = new ArrayList<>();

            inhabilesAbril = calendarioService.getDiasInhabilesByMonth(getFechaAbril(), getFechaFinalAbril());

        } else {
            inhabilesAbril.clear();
            inhabilesAbril = calendarioService.getDiasInhabilesByMonth(getFechaAbril(), getFechaFinalAbril());

        }
        return inhabilesAbril;
    }

    public void setInhabilesAbril(List<CatalogoCalendar> inhabilesAbril) {
        this.inhabilesAbril = inhabilesAbril;
    }

    public Date getFechaFinalAbril() throws ParseException {
        anioAbril = "30/04/" + anio + "";
        calendarAbr = Calendar.getInstance();
        calendarAbr.setTime(sdf.parse(anioAbril));

        if (calendarAbr.get(Calendar.YEAR) > 2022 && calendarAbr.get(Calendar.YEAR) < 2050) {
            return fechaFinalAbril = sdf.parse(anioAbril);
        }

        log.debug("Abril final: " + fechaFinalAbril);
        return fechaFinalAbril;
    }

    public void setFechaFinalAbril(Date fechaFinalAbril) {
        this.fechaFinalAbril = fechaFinalAbril;
    }

    //////////////////// MAYO ////////////////
    public Date getFechaMayo() throws ParseException {
        anioMayo = "01/05/" + anio + "";
        calendarMay = Calendar.getInstance();
        calendarMay.setTime(sdf.parse(anioMayo));

        if (calendarMay.get(Calendar.YEAR) > 2022 && calendarMay.get(Calendar.YEAR) < 2050) {
            return fechaMayo = sdf.parse(anioMayo);
        }

        return fechaMayo;
    }

    public String getMayDay() {
        if (fechaMayo == null) {
            return "";
        } else {
            String message = String.format("Seleccionó '%s'",
                    sdf.format(fechaMayo));
            diaMayo = fechaMayo;
            return (message);
        }
    }

    public void configuraMayo() {
        log.debug("Inicia configuraMayo.......................!");

        Calendar calendarMonth = Calendar.getInstance();
        calendarMonth.setTime(getDiaMayo());

        if (calendarMonth.get(Calendar.YEAR) == getAnio()) {
            if (calendarMonth.get(Calendar.MONTH) == Calendar.MAY) {
                if (!(calendarMonth.get(Calendar.DAY_OF_WEEK) == Calendar.SATURDAY)
                        && !(calendarMonth.get(Calendar.DAY_OF_WEEK) == Calendar.SUNDAY)) {
                    try {
                        if (!(calendarioService.diaInhabilExistente(getDiaMayo()))) {
                            calendario.setAnio(getAnio());
                            calendario.setDiaInhabil(getDiaMayo());
                            calendarioService.configuraDiaCalendario(calendario);
                            
                            String mensaje = "Se agregó el día " + sdf.format(getDiaMayo()) + " al calendario de días inhábiles";
                        	bitacoraService.add(user, mensaje, CatalogoModulo.CATALOGOS, null, CatalogoSubmodulo.CALENDARIOS);
                        	
                            MensajesBean.addInfoMsg(MSG_ID, "Se agrego el dia inhabil: " + sdf.format(getDiaMayo()), "");
                        } else {
                            MensajesBean.addErrorMsg(
                                    MSG_ID, "El dia: " + sdf.format(getDiaMayo()) + " ya esta configurado!", "");
                        }
                    } catch (ParseException e) {
                        log.debug("Error al tratar la fecha seleccionada.");
                        e.printStackTrace();
                    }
                } else {
                    MensajesBean.addErrorMsg(MSG_ID, "Seleccione un dia de Lunes a Viernes!", "");
                }
            } else {
                MensajesBean.addErrorMsg(MSG_ID, "Seleccione un dia de Mayo!", "");
            }
        } else {
            MensajesBean.addErrorMsg(MSG_ID, "Seleccione el mes de Mayo del año: " + getAnio(), " seleccionado");
        }
    }

    public void setFechaMayo(Date fechaMayo) {
        this.fechaMayo = fechaMayo;
    }

    public Date getDiaMayo() {
        return diaMayo;
    }

    public void setDiaMayo(Date diaMayo) {
        this.diaMayo = diaMayo;
    }

    public List<CatalogoCalendar> getInhabilesMayo() throws ParseException {
        if (inhabilesMayo == null) {
            inhabilesMayo = new ArrayList<>();

            inhabilesMayo = calendarioService.getDiasInhabilesByMonth(getFechaMayo(), getFechaFinalMayo());

        } else {
            inhabilesMayo.clear();
            inhabilesMayo = calendarioService.getDiasInhabilesByMonth(getFechaMayo(), getFechaFinalMayo());

        }
        return inhabilesMayo;
    }

    public void setInhabilesMayo(List<CatalogoCalendar> inhabilesMayo) {
        this.inhabilesMayo = inhabilesMayo;
    }

    public Date getFechaFinalMayo() throws ParseException {
        anioMayo = "31/05/" + anio + "";
        calendarMay = Calendar.getInstance();
        calendarMay.setTime(sdf.parse(anioMayo));

        if (calendarMay.get(Calendar.YEAR) > 2022 && calendarMay.get(Calendar.YEAR) < 2050) {
            return fechaFinalMayo = sdf.parse(anioMayo);
        }

        log.debug("Mayo final: " + fechaFinalMayo);
        return fechaFinalMayo;
    }

    public void setFechaFinalMayo(Date fechaFinalMayo) {
        this.fechaFinalMayo = fechaFinalMayo;
    }

    //////////////////// JUNIO ////////////////
    public Date getFechaJunio() throws ParseException {
        anioJunio = "01/06/" + anio + "";
        calendarJun = Calendar.getInstance();
        calendarJun.setTime(sdf.parse(anioJunio));

        if (calendarJun.get(Calendar.YEAR) > 2022 && calendarJun.get(Calendar.YEAR) < 2050) {
            return fechaJunio = sdf.parse(anioJunio);
        }

        return fechaJunio;
    }

    public String getJuneDay() {
        if (fechaJunio == null) {
            return "";
        } else {
            String message = String.format("Seleccionó '%s'",
                    sdf.format(fechaJunio));
            diaJunio = fechaJunio;
            return (message);
        }
    }

    public void configuraJunio() {
        log.debug("Inicia configuraJunio.......................!");

        Calendar calendarMonth = Calendar.getInstance();
        calendarMonth.setTime(getDiaJunio());

        if (calendarMonth.get(Calendar.YEAR) == getAnio()) {
            if (calendarMonth.get(Calendar.MONTH) == Calendar.JUNE) {
                if (!(calendarMonth.get(Calendar.DAY_OF_WEEK) == Calendar.SATURDAY)
                        && !(calendarMonth.get(Calendar.DAY_OF_WEEK) == Calendar.SUNDAY)) {
                    try {
                        if (!(calendarioService.diaInhabilExistente(getDiaJunio()))) {
                            calendario.setAnio(getAnio());
                            calendario.setDiaInhabil(getDiaJunio());
                            calendarioService.configuraDiaCalendario(calendario);
                            
                            String mensaje = "Se agregó el día " + sdf.format(getDiaJunio()) + " al calendario de días inhábiles";
                        	bitacoraService.add(user, mensaje, CatalogoModulo.CATALOGOS, null, CatalogoSubmodulo.CALENDARIOS);
                        	
                            MensajesBean.addInfoMsg(MSG_ID, "Se agrego el dia inhabil: " + sdf.format(getDiaJunio()),
                                    "");
                        } else {
                            MensajesBean.addErrorMsg(
                                    MSG_ID, "El dia: " + sdf.format(getDiaJunio()) + " ya esta configurado!", "");
                        }
                    } catch (ParseException e) {
                        log.debug("Error al tratar la fecha seleccionada.");
                        e.printStackTrace();
                    }
                } else {
                    MensajesBean.addErrorMsg(MSG_ID, "Seleccione un dia de Lunes a Viernes!", "");
                }
            } else {
                MensajesBean.addErrorMsg(MSG_ID, "Seleccione un dia de Junio!", "");
            }
        } else {
            MensajesBean.addErrorMsg(MSG_ID, "Seleccione el mes de Junio del año: " + getAnio(), " seleccionado");
        }
    }

    public void setFechaJunio(Date fechaJunio) {
        this.fechaJunio = fechaJunio;
    }

    public Date getDiaJunio() {
        return diaJunio;
    }

    public void setDiaJunio(Date diaJunio) {
        this.diaJunio = diaJunio;
    }

    public List<CatalogoCalendar> getInhabilesJunio() throws ParseException {
        if (inhabilesJunio == null) {
            inhabilesJunio = new ArrayList<>();

            inhabilesJunio = calendarioService.getDiasInhabilesByMonth(getFechaJunio(), getFechaFinalJunio());

        } else {
            inhabilesJunio.clear();
            inhabilesJunio = calendarioService.getDiasInhabilesByMonth(getFechaJunio(), getFechaFinalJunio());

        }
        return inhabilesJunio;
    }

    public void setInhabilesJunio(List<CatalogoCalendar> inhabilesJunio) {
        this.inhabilesJunio = inhabilesJunio;
    }

    public Date getFechaFinalJunio() throws ParseException {
        anioJunio = "30/06/" + anio + "";
        calendarJun = Calendar.getInstance();
        calendarJun.setTime(sdf.parse(anioJunio));

        if (calendarJun.get(Calendar.YEAR) > 2022 && calendarJun.get(Calendar.YEAR) < 2050) {
            return fechaFinalJunio = sdf.parse(anioJunio);
        }

        log.debug("Junio final: " + fechaFinalJunio);
        return fechaFinalJunio;
    }

    public void setFechaFinalJunio(Date fechaFinalJunio) {
        this.fechaFinalJunio = fechaFinalJunio;
    }

    //////////////////// JULIO ////////////////
    public String getJulyDay() {
        if (fechaJulio == null) {
            return "";
        } else {
            String message = String.format("Seleccionó '%s'",
                    sdf.format(fechaJulio));
            diaJulio = fechaJulio;
            return (message);
        }
    }

    public void configuraJulio() {
        log.debug("Inicia configuraJulio.......................!");

        Calendar calendarMonth = Calendar.getInstance();
        calendarMonth.setTime(getDiaJulio());

        if (calendarMonth.get(Calendar.YEAR) == getAnio()) {
            if (calendarMonth.get(Calendar.MONTH) == Calendar.JULY) {
                if (!(calendarMonth.get(Calendar.DAY_OF_WEEK) == Calendar.SATURDAY)
                        && !(calendarMonth.get(Calendar.DAY_OF_WEEK) == Calendar.SUNDAY)) {
                    try {
                        if (!(calendarioService.diaInhabilExistente(getDiaJulio()))) {
                            calendario.setAnio(getAnio());
                            calendario.setDiaInhabil(getDiaJulio());
                            calendarioService.configuraDiaCalendario(calendario);
                            
                            String mensaje = "Se agregó el día " + sdf.format(getDiaJulio()) + " al calendario de días inhábiles";
                        	bitacoraService.add(user, mensaje, CatalogoModulo.CATALOGOS, null, CatalogoSubmodulo.CALENDARIOS);
                        	
                            MensajesBean.addInfoMsg(MSG_ID, "Se agrego el dia inhabil: " + sdf.format(getDiaJulio()),
                                    "");
                        } else {
                            MensajesBean.addErrorMsg(
                                    MSG_ID, "El dia: " + sdf.format(getDiaJulio()) + " ya esta configurado!", "");
                        }
                    } catch (ParseException e) {
                        log.debug("Error al tratar la fecha seleccionada.");
                        e.printStackTrace();
                    }
                } else {
                    MensajesBean.addErrorMsg(MSG_ID, "Seleccione un dia de Lunes a Viernes!", "");
                }
            } else {
                MensajesBean.addErrorMsg(MSG_ID, "Seleccione un dia de Julio!", "");
            }
        } else {
            MensajesBean.addErrorMsg(MSG_ID, "Seleccione el mes de Julio del año: " + getAnio(), " seleccionado");
        }
    }

    public Date getFechaJulio() throws ParseException {
        anioJulio = "01/07/" + anio + "";
        calendarJul = Calendar.getInstance();
        calendarJul.setTime(sdf.parse(anioJulio));

        if (calendarJul.get(Calendar.YEAR) > 2022 && calendarJul.get(Calendar.YEAR) < 2050) {
            return fechaJulio = sdf.parse(anioJulio);
        }

        return fechaJulio;
    }

    public void setFechaJulio(Date fechaJulio) {
        this.fechaJulio = fechaJulio;
    }

    public Date getDiaJulio() {
        return diaJulio;
    }

    public void setDiaJulio(Date diaJulio) {
        this.diaJulio = diaJulio;
    }

    public List<CatalogoCalendar> getInhabilesJulio() throws ParseException {
        if (inhabilesJulio == null) {
            inhabilesJulio = new ArrayList<>();

            inhabilesJulio = calendarioService.getDiasInhabilesByMonth(getFechaJulio(), getFechaFinalJulio());

        } else {
            inhabilesJulio.clear();
            inhabilesJulio = calendarioService.getDiasInhabilesByMonth(getFechaJulio(), getFechaFinalJulio());

        }
        return inhabilesJulio;
    }

    public void setInhabilesJulio(List<CatalogoCalendar> inhabilesJulio) {
        this.inhabilesJulio = inhabilesJulio;
    }

    public Date getFechaFinalJulio() throws ParseException {
        anioJulio = "31/07/" + anio + "";
        calendarJul = Calendar.getInstance();
        calendarJul.setTime(sdf.parse(anioJulio));

        if (calendarJul.get(Calendar.YEAR) > 2022 && calendarJul.get(Calendar.YEAR) < 2050) {
            return fechaFinalJulio = sdf.parse(anioJulio);
        }

        log.debug("Julio final: " + fechaFinalJulio);
        return fechaFinalJulio;
    }

    public void setFechaFinalJulio(Date fechaFinalJulio) {
        this.fechaFinalJulio = fechaFinalJulio;
    }

    //////////////////// AGOSTO ////////////////
    public String getAugustDay() {
        if (fechaAgosto == null) {
            return "";
        } else {
            String message = String.format("Seleccionó '%s'",
                    sdf.format(fechaAgosto));
            diaAgosto = fechaAgosto;
            return (message);
        }
    }

    public void configuraAgosto() {
        log.debug("Inicia configuraAgosto.......................!");

        Calendar calendarMonth = Calendar.getInstance();
        calendarMonth.setTime(getDiaAgosto());

        if (calendarMonth.get(Calendar.YEAR) == getAnio()) {
            if (calendarMonth.get(Calendar.MONTH) == Calendar.AUGUST) {
                if (!(calendarMonth.get(Calendar.DAY_OF_WEEK) == Calendar.SATURDAY)
                        && !(calendarMonth.get(Calendar.DAY_OF_WEEK) == Calendar.SUNDAY)) {
                    try {
                        if (!(calendarioService.diaInhabilExistente(getDiaAgosto()))) {
                            calendario.setAnio(getAnio());
                            calendario.setDiaInhabil(getDiaAgosto());
                            calendarioService.configuraDiaCalendario(calendario);
                            
                            String mensaje = "Se agregó el día " + sdf.format(getDiaAgosto()) + " al calendario de días inhábiles";
                        	bitacoraService.add(user, mensaje, CatalogoModulo.CATALOGOS, null, CatalogoSubmodulo.CALENDARIOS);
                        	                            
                            MensajesBean.addInfoMsg(MSG_ID, "Se agrego el dia inhabil: " + sdf.format(getDiaAgosto()),
                                    "");
                        } else {
                            MensajesBean.addErrorMsg(
                                    MSG_ID, "El dia: " + sdf.format(getDiaAgosto()) + " ya esta configurado!", "");
                        }
                    } catch (ParseException e) {
                        log.debug("Error al tratar la fecha seleccionada.");
                        e.printStackTrace();
                    }
                } else {
                    MensajesBean.addErrorMsg(MSG_ID, "Seleccione un dia de Lunes a Viernes!", "");
                }
            } else {
                MensajesBean.addErrorMsg(MSG_ID, "Seleccione un dia de Agosto!", "");
            }
        } else {
            MensajesBean.addErrorMsg(MSG_ID, "Seleccione el mes de Agosto del año: " + getAnio(), " seleccionado");
        }
    }

    public Date getFechaAgosto() throws ParseException {
        anioAgosto = "01/08/" + anio + "";
        calendarAgo = Calendar.getInstance();
        calendarAgo.setTime(sdf.parse(anioAgosto));

        if (calendarAgo.get(Calendar.YEAR) > 2022 && calendarAgo.get(Calendar.YEAR) < 2050) {
            return fechaAgosto = sdf.parse(anioAgosto);
        }

        return fechaAgosto;
    }

    public void setFechaAgosto(Date fechaAgosto) {
        this.fechaAgosto = fechaAgosto;
    }

    public Date getDiaAgosto() {
        return diaAgosto;
    }

    public void setDiaAgosto(Date diaAgosto) {
        this.diaAgosto = diaAgosto;
    }

    public List<CatalogoCalendar> getInhabilesAgosto() throws ParseException {
        if (inhabilesAgosto == null) {
            inhabilesAgosto = new ArrayList<>();

            inhabilesAgosto = calendarioService.getDiasInhabilesByMonth(getFechaAgosto(), getFechaFinalAgosto());

        } else {
            inhabilesAgosto.clear();
            inhabilesAgosto = calendarioService.getDiasInhabilesByMonth(getFechaAgosto(), getFechaFinalAgosto());

        }
        return inhabilesAgosto;
    }

    public void setInhabilesAgosto(List<CatalogoCalendar> inhabilesAgosto) {
        this.inhabilesAgosto = inhabilesAgosto;
    }

    public Date getFechaFinalAgosto() throws ParseException {
        anioAgosto = "31/08/" + anio + "";
        calendarAgo = Calendar.getInstance();
        calendarAgo.setTime(sdf.parse(anioAgosto));

        if (calendarAgo.get(Calendar.YEAR) > 2022 && calendarAgo.get(Calendar.YEAR) < 2050) {
            return fechaFinalAgosto = sdf.parse(anioAgosto);
        }

        log.debug("Agosto final: " + fechaFinalAgosto);
        return fechaFinalAgosto;
    }

    public void setFechaFinalAgosto(Date fechaFinalAgosto) {
        this.fechaFinalAgosto = fechaFinalAgosto;
    }

    //////////////////// SEPTIEMBRE ////////////////
    public String getSeptemberDay() {
        if (fechaSeptiembre == null) {
            return "";
        } else {
            String message = String.format("Seleccionó '%s'",
                    sdf.format(fechaSeptiembre));
            diaSeptiembre = fechaSeptiembre;
            return (message);
        }
    }

    public void configuraSeptiembre() {
        log.debug("Inicia configuraSeptiembre.......................!");

        Calendar calendarMonth = Calendar.getInstance();
        calendarMonth.setTime(getDiaSeptiembre());

        if (calendarMonth.get(Calendar.YEAR) == getAnio()) {
            if (calendarMonth.get(Calendar.MONTH) == Calendar.SEPTEMBER) {
                if (!(calendarMonth.get(Calendar.DAY_OF_WEEK) == Calendar.SATURDAY)
                        && !(calendarMonth.get(Calendar.DAY_OF_WEEK) == Calendar.SUNDAY)) {
                    try {
                        if (!(calendarioService.diaInhabilExistente(getDiaSeptiembre()))) {
                            calendario.setAnio(getAnio());
                            calendario.setDiaInhabil(getDiaSeptiembre());
                            calendarioService.configuraDiaCalendario(calendario);
                            
                            String mensaje = "Se agregó el día " + sdf.format(getDiaSeptiembre()) + " al calendario de días inhábiles";
                        	bitacoraService.add(user, mensaje, CatalogoModulo.CATALOGOS, null, CatalogoSubmodulo.CALENDARIOS);
                        	                            
                            MensajesBean.addInfoMsg(MSG_ID,
                                    "Se agrego el dia inhabil: " + sdf.format(getDiaSeptiembre()),
                                    "");
                        } else {
                            MensajesBean.addErrorMsg(
                                    MSG_ID, "El dia: " + sdf.format(getDiaSeptiembre()) + " ya esta configurado!", "");
                        }
                    } catch (ParseException e) {
                        log.debug("Error al tratar la fecha seleccionada.");
                        e.printStackTrace();
                    }
                } else {
                    MensajesBean.addErrorMsg(MSG_ID, "Seleccione un dia de Lunes a Viernes!", "");
                }
            } else {
                MensajesBean.addErrorMsg(MSG_ID, "Seleccione un dia de Septiembre!", "");
            }
        } else {
            MensajesBean.addErrorMsg(MSG_ID, "Seleccione el mes de Sepriembre del año: " + getAnio(), " seleccionado");
        }
    }

    public Date getFechaSeptiembre() throws ParseException {
        anioSeptiembre = "01/09/" + anio + "";
        calendarSep = Calendar.getInstance();
        calendarSep.setTime(sdf.parse(anioSeptiembre));

        if (calendarSep.get(Calendar.YEAR) > 2022 && calendarSep.get(Calendar.YEAR) < 2050) {
            return fechaSeptiembre = sdf.parse(anioSeptiembre);
        }

        return fechaSeptiembre;
    }

    public void setFechaSeptiembre(Date fechaSeptiembre) {
        this.fechaSeptiembre = fechaSeptiembre;
    }

    public Date getDiaSeptiembre() {
        return diaSeptiembre;
    }

    public void setDiaSeptiembre(Date diaSeptiembre) {
        this.diaSeptiembre = diaSeptiembre;
    }

    public List<CatalogoCalendar> getInhabilesSeptiembre() throws ParseException {
        if (inhabilesSeptiembre == null) {
            inhabilesSeptiembre = new ArrayList<>();

            inhabilesSeptiembre = calendarioService.getDiasInhabilesByMonth(getFechaSeptiembre(),
                    getFechaFinalSeptiembre());

        } else {
            inhabilesSeptiembre.clear();
            inhabilesSeptiembre = calendarioService.getDiasInhabilesByMonth(getFechaSeptiembre(),
                    getFechaFinalSeptiembre());

        }
        return inhabilesSeptiembre;
    }

    public void setInhabilesSeptiembre(List<CatalogoCalendar> inhabilesSeptiembre) {
        this.inhabilesSeptiembre = inhabilesSeptiembre;
    }

    public Date getFechaFinalSeptiembre() throws ParseException {
        anioSeptiembre = "30/09/" + anio + "";
        calendarSep = Calendar.getInstance();
        calendarSep.setTime(sdf.parse(anioSeptiembre));

        if (calendarSep.get(Calendar.YEAR) > 2022 && calendarSep.get(Calendar.YEAR) < 2050) {
            return fechaFinalSeptiembre = sdf.parse(anioSeptiembre);
        }

        log.debug("Septiembre final: " + fechaFinalSeptiembre);
        return fechaFinalSeptiembre;
    }

    public void setFechaFinalSeptiembre(Date fechaFinalSeptiembre) {
        this.fechaFinalSeptiembre = fechaFinalSeptiembre;
    }

    //////////////////// OCTUBRE ////////////////
    public String getOctoberDay() {
        if (fechaOctubre == null) {
            return "";
        } else {
            String message = String.format("Seleccionó '%s'",
                    sdf.format(fechaOctubre));
            diaOctubre = fechaOctubre;
            return (message);
        }
    }

    public void configuraOctubre() {
        log.debug("Inicia configuraOctubre.......................!");

        Calendar calendarMonth = Calendar.getInstance();
        calendarMonth.setTime(getDiaOctubre());

        if (calendarMonth.get(Calendar.YEAR) == getAnio()) {
            if (calendarMonth.get(Calendar.MONTH) == Calendar.OCTOBER) {
                if (!(calendarMonth.get(Calendar.DAY_OF_WEEK) == Calendar.SATURDAY)
                        && !(calendarMonth.get(Calendar.DAY_OF_WEEK) == Calendar.SUNDAY)) {
                    try {
                        if (!(calendarioService.diaInhabilExistente(getDiaOctubre()))) {
                            calendario.setAnio(getAnio());
                            calendario.setDiaInhabil(getDiaOctubre());
                            calendarioService.configuraDiaCalendario(calendario);
                            
                            String mensaje = "Se agregó el día " + sdf.format(getDiaOctubre()) + " al calendario de días inhábiles";
                        	bitacoraService.add(user, mensaje, CatalogoModulo.CATALOGOS, null, CatalogoSubmodulo.CALENDARIOS);
                        	
                            MensajesBean.addInfoMsg(MSG_ID,
                                    "Se agrego el dia inhabil: " + sdf.format(getDiaOctubre()),
                                    "");
                        } else {
                            MensajesBean.addErrorMsg(
                                    MSG_ID, "El dia: " + sdf.format(getDiaOctubre()) + " ya esta configurado!", "");
                        }
                    } catch (ParseException e) {
                        log.debug("Error al tratar la fecha seleccionada.");
                        e.printStackTrace();
                    }
                } else {
                    MensajesBean.addErrorMsg(MSG_ID, "Seleccione un dia de Lunes a Viernes!", "");
                }
            } else {
                MensajesBean.addErrorMsg(MSG_ID, "Seleccione un dia de Octubre!", "");
            }
        } else {
            MensajesBean.addErrorMsg(MSG_ID, "Seleccione el mes de Octubre del año: " + getAnio(), " seleccionado");
        }
    }

    public Date getFechaOctubre() throws ParseException {
        anioOctubre = "01/10/" + anio + "";
        calendarOct = Calendar.getInstance();
        calendarOct.setTime(sdf.parse(anioOctubre));

        if (calendarOct.get(Calendar.YEAR) > 2022 && calendarOct.get(Calendar.YEAR) < 2050) {
            return fechaOctubre = sdf.parse(anioOctubre);
        }

        return fechaOctubre;
    }

    public void setFechaOctubre(Date fechaOctubre) {
        this.fechaOctubre = fechaOctubre;
    }

    public Date getDiaOctubre() {
        return diaOctubre;
    }

    public void setDiaOctubre(Date diaOctubre) {
        this.diaOctubre = diaOctubre;
    }

    public List<CatalogoCalendar> getInhabilesOctubre() throws ParseException {
        if (inhabilesOctubre == null) {
            inhabilesOctubre = new ArrayList<>();

            inhabilesOctubre = calendarioService.getDiasInhabilesByMonth(getFechaOctubre(), getFechaFinalOctubre());

        } else {
            inhabilesOctubre.clear();
            inhabilesOctubre = calendarioService.getDiasInhabilesByMonth(getFechaOctubre(), getFechaFinalOctubre());

        }
        return inhabilesOctubre;
    }

    public void setInhabilesOctubre(List<CatalogoCalendar> inhabilesOctubre) {
        this.inhabilesOctubre = inhabilesOctubre;
    }

    public Date getFechaFinalOctubre() throws ParseException {
        anioOctubre = "31/10/" + anio + "";
        calendarOct = Calendar.getInstance();
        calendarOct.setTime(sdf.parse(anioOctubre));

        if (calendarOct.get(Calendar.YEAR) > 2022 && calendarOct.get(Calendar.YEAR) < 2050) {
            return fechaFinalOctubre = sdf.parse(anioOctubre);
        }

        log.debug("Octubre final: " + fechaFinalOctubre);
        return fechaFinalOctubre;
    }

    public void setFechaFinalOctubre(Date fechaFinalOctubre) {
        this.fechaFinalOctubre = fechaFinalOctubre;
    }

    //////////////////// NOVIEMBRE ////////////////
    public String getNovemberDay() {
        if (fechaNoviembre == null) {
            return "";
        } else {
            String message = String.format("Seleccionó '%s'",
                    sdf.format(fechaNoviembre));
            diaNoviembre = fechaNoviembre;
            return (message);
        }
    }

    public void configuraNoviembre() {
        log.debug("Inicia configuraNoviembre.......................!");

        Calendar calendarMonth = Calendar.getInstance();
        calendarMonth.setTime(getDiaNoviembre());

        if (calendarMonth.get(Calendar.YEAR) == getAnio()) {
            if (calendarMonth.get(Calendar.MONTH) == Calendar.NOVEMBER) {
                if (!(calendarMonth.get(Calendar.DAY_OF_WEEK) == Calendar.SATURDAY)
                        && !(calendarMonth.get(Calendar.DAY_OF_WEEK) == Calendar.SUNDAY)) {
                    try {
                        if (!(calendarioService.diaInhabilExistente(getDiaNoviembre()))) {
                            calendario.setAnio(getAnio());
                            calendario.setDiaInhabil(getDiaNoviembre());
                            calendarioService.configuraDiaCalendario(calendario);
                            
                            String mensaje = "Se agregó el día " + sdf.format(getDiaNoviembre()) + " al calendario de días inhábiles";
                        	bitacoraService.add(user, mensaje, CatalogoModulo.CATALOGOS, null, CatalogoSubmodulo.CALENDARIOS);
                        	
                            MensajesBean.addInfoMsg(MSG_ID,
                                    "Se agrego el dia inhabil: " + sdf.format(getDiaNoviembre()),
                                    "");
                        } else {
                            MensajesBean.addErrorMsg(
                                    MSG_ID, "El dia: " + sdf.format(getDiaNoviembre()) + " ya esta configurado!", "");
                        }
                    } catch (ParseException e) {
                        log.debug("Error al tratar la fecha seleccionada.");
                        e.printStackTrace();
                    }
                } else {
                    MensajesBean.addErrorMsg(MSG_ID, "Seleccione un dia de Lunes a Viernes!", "");
                }
            } else {
                MensajesBean.addErrorMsg(MSG_ID, "Seleccione un dia de Noviembre!", "");
            }
        } else {
            MensajesBean.addErrorMsg(MSG_ID, "Seleccione el mes de Noviembre del año: " + getAnio(), " seleccionado");
        }
    }

    public Date getFechaNoviembre() throws ParseException {
        anioNoviembre = "01/11/" + anio + "";
        calendarNov = Calendar.getInstance();
        calendarNov.setTime(sdf.parse(anioNoviembre));

        if (calendarNov.get(Calendar.YEAR) > 2022 && calendarNov.get(Calendar.YEAR) < 2050) {
            return fechaNoviembre = sdf.parse(anioNoviembre);
        }

        return fechaNoviembre;
    }

    public void setFechaNoviembre(Date fechaNoviembre) {
        this.fechaNoviembre = fechaNoviembre;
    }

    public Date getDiaNoviembre() {
        return diaNoviembre;
    }

    public void setDiaNoviembre(Date diaNoviembre) {
        this.diaNoviembre = diaNoviembre;
    }

    public List<CatalogoCalendar> getInhabilesNoviembre() throws ParseException {
        if (inhabilesNoviembre == null) {
            inhabilesNoviembre = new ArrayList<>();

            inhabilesNoviembre = calendarioService.getDiasInhabilesByMonth(getFechaNoviembre(),
                    getFechaFinalNoviembre());

        } else {
            inhabilesNoviembre.clear();
            inhabilesNoviembre = calendarioService.getDiasInhabilesByMonth(getFechaNoviembre(),
                    getFechaFinalNoviembre());

        }
        return inhabilesNoviembre;
    }

    public void setInhabilesNoviembre(List<CatalogoCalendar> inhabilesNoviembre) {
        this.inhabilesNoviembre = inhabilesNoviembre;
    }

    public Date getFechaFinalNoviembre() throws ParseException {
        anioNoviembre = "30/11/" + anio + "";
        calendarNov = Calendar.getInstance();
        calendarNov.setTime(sdf.parse(anioNoviembre));

        if (calendarNov.get(Calendar.YEAR) > 2022 && calendarNov.get(Calendar.YEAR) < 2050) {
            return fechaFinalNoviembre = sdf.parse(anioNoviembre);
        }

        log.debug("Noviembre final: " + fechaFinalNoviembre);
        return fechaFinalNoviembre;
    }

    public void setFechaFinalNoviembre(Date fechaFinalNoviembre) {
        this.fechaFinalNoviembre = fechaFinalNoviembre;
    }

    //////////////////// DICIEMBRE ////////////////
    public String getDecemberDay() {
        if (fechaDiciembre == null) {
            return "";
        } else {
            String message = String.format("Seleccionó '%s'",
                    sdf.format(fechaDiciembre));
            diaDiciembre = fechaDiciembre;
            return (message);
        }
    }

    public void configuraDiciembre() {
        log.debug("Inicia configuraDiciembre.......................!");

        Calendar calendarMonth = Calendar.getInstance();
        calendarMonth.setTime(getDiaDiciembre());

        if (calendarMonth.get(Calendar.YEAR) == getAnio()) {
            if (calendarMonth.get(Calendar.MONTH) == Calendar.DECEMBER) {
                if (!(calendarMonth.get(Calendar.DAY_OF_WEEK) == Calendar.SATURDAY)
                        && !(calendarMonth.get(Calendar.DAY_OF_WEEK) == Calendar.SUNDAY)) {
                    try {
                        if (!(calendarioService.diaInhabilExistente(getDiaDiciembre()))) {
                            calendario.setAnio(getAnio());
                            calendario.setDiaInhabil(getDiaDiciembre());
                            calendarioService.configuraDiaCalendario(calendario);
                            
                            String mensaje = "Se agregó el día " + sdf.format(getDiaDiciembre()) + " al calendario de días inhábiles";
                        	bitacoraService.add(user, mensaje, CatalogoModulo.CATALOGOS, null, CatalogoSubmodulo.CALENDARIOS);
                        	
                            MensajesBean.addInfoMsg(MSG_ID,
                                    "Se agrego el dia inhabil: " + sdf.format(getDiaDiciembre()),
                                    "");
                        } else {
                            MensajesBean.addErrorMsg(
                                    MSG_ID, "El dia: " + sdf.format(getDiaDiciembre()) + " ya esta configurado!", "");
                        }
                    } catch (ParseException e) {
                        log.debug("Error al tratar la fecha seleccionada.");
                        e.printStackTrace();
                    }
                } else {
                    MensajesBean.addErrorMsg(MSG_ID, "Seleccione un dia de Lunes a Viernes!", "");
                }
            } else {
                MensajesBean.addErrorMsg(MSG_ID, "Seleccione un dia de Diciembre!", "");
            }
        } else {
            MensajesBean.addErrorMsg(MSG_ID, "Seleccione el mes de Diciembre del año: " + getAnio(), " seleccionado");
        }
    }

    public Date getFechaDiciembre() throws ParseException {
        anioDiciembre = "01/12/" + anio + "";
        calendarDic = Calendar.getInstance();
        calendarDic.setTime(sdf.parse(anioDiciembre));

        if (calendarDic.get(Calendar.YEAR) > 2022 && calendarDic.get(Calendar.YEAR) < 2050) {
            return fechaDiciembre = sdf.parse(anioDiciembre);
        }

        return fechaDiciembre;
    }

    public void setFechaDiciembre(Date fechaDiciembre) {
        this.fechaDiciembre = fechaDiciembre;
    }

    public Date getDiaDiciembre() {
        return diaDiciembre;
    }

    public void setDiaDiciembre(Date diaDiciembre) {
        this.diaDiciembre = diaDiciembre;
    }

    public List<CatalogoCalendar> getInhabilesDiciembre() throws ParseException {
        if (inhabilesDiciembre == null) {
            inhabilesDiciembre = new ArrayList<>();

            inhabilesDiciembre = calendarioService.getDiasInhabilesByMonth(getFechaDiciembre(),
                    getFechaFinalDiciembre());

        } else {
            inhabilesDiciembre.clear();
            inhabilesDiciembre = calendarioService.getDiasInhabilesByMonth(getFechaDiciembre(),
                    getFechaFinalDiciembre());

        }
        return inhabilesDiciembre;
    }

    public void setInhabilesDiciembre(List<CatalogoCalendar> inhabilesDiciembre) {
        this.inhabilesDiciembre = inhabilesDiciembre;
    }

    public Date getFechaFinalDiciembre() throws ParseException {
        anioDiciembre = "30/12/" + anio + "";
        calendarDic = Calendar.getInstance();
        calendarDic.setTime(sdf.parse(anioDiciembre));

        if (calendarDic.get(Calendar.YEAR) > 2022 && calendarDic.get(Calendar.YEAR) < 2050) {
            return fechaFinalDiciembre = sdf.parse(anioDiciembre);
        }

        log.debug("Diciembre final: " + fechaFinalDiciembre);
        return fechaFinalDiciembre;
    }

    public void setFechaFinalDiciembre(Date fechaFinalDiciembre) {
        this.fechaFinalDiciembre = fechaFinalDiciembre;
    }

    public CatalogoCalendar getCatSeleccionado() {
        return catSeleccionado;
    }

    public void setCatSeleccionado(CatalogoCalendar catSeleccionado) {
        this.catSeleccionado = catSeleccionado;
    }

    public Integer getAnioSeleccionado() {
        return anioSeleccionado;
    }

    public void setAnioSeleccionado(Integer anioSeleccionado) {
        this.anioSeleccionado = anioSeleccionado;
    }

    public Integer getAnio() {
        return anio;
    }

    public void setAnio(Integer anio) {
        this.anio = anio;
    }

    // Lista de años. Obtiene año actual mas el siguiente y si el mes es Diciembre se agrega uno adicional.
    public List<Integer> getAnios() {
        anios = new ArrayList<>();
        Calendar calendarCurrent = Calendar.getInstance();
        Calendar calendarNext = Calendar.getInstance();
        Integer anioActual;
        Integer anioSiguiente;
        Integer anioAdicional = null;
        Date currentDate = new Date();

        // Obtiene el año y mes en curso.
        calendarCurrent = Calendar.getInstance();
        calendarCurrent.setTime(currentDate);
        anioActual = calendarCurrent.get(Calendar.YEAR);
        calendarCurrent.add(Calendar.MONTH, 1);

        // Obtiene el año siguiente para agregar.
        if (calendarCurrent.get(Calendar.MONTH) == 12) {
            calendarCurrent.setTime(currentDate);
            calendarCurrent.add(Calendar.YEAR, 1);
            anioSiguiente = calendarCurrent.get(Calendar.YEAR);

            Date fechaSiguiente = calendarCurrent.getTime();

            calendarNext.setTime(fechaSiguiente);
            calendarNext.add(Calendar.YEAR, 1);
            anioAdicional = calendarNext.get(Calendar.YEAR);
            // Si el mes es Diciembre. Obtiene un año adicional para agregarlo.
        } else {
            calendarCurrent.setTime(currentDate);
            calendarCurrent.add(Calendar.YEAR, 1);
            anioSiguiente = calendarCurrent.get(Calendar.YEAR);
        }

        // anio = anioActual;
        log.debug("Año: " + anioActual);
        log.debug("Año siguiente: " + anioSiguiente);

        // se agregan el año actual y el siguiente a la lista.
        anios.add(anioActual);
        anios.add(anioSiguiente);
        // Cuando se llega al Diciembre a agrega un año adicional para listar. En total seran 3.
        if (anioAdicional != null) {
            log.debug("Año Adicional: " + anioAdicional);
            anios.add(anioAdicional);
        }

        log.debug("Lista años: " + anios);

        return anios;
    }

    public void setAnios(List<Integer> anios) {
        this.anios = anios;
    }

	public boolean isMostrarCalendario() {
		return mostrarCalendario;
	}

	public void setMostrarCalendario(boolean mostrarCalendario) {
		this.mostrarCalendario = mostrarCalendario;
	}   

}
