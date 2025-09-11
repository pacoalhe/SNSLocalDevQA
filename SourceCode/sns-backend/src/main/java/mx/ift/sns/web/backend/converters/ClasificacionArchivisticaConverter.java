package mx.ift.sns.web.backend.converters;

import java.math.BigDecimal;

import javax.ejb.EJB;
import javax.faces.bean.ManagedBean;
import javax.faces.bean.RequestScoped;
import javax.faces.component.UIComponent;
import javax.faces.context.FacesContext;
import javax.faces.convert.Converter;
import javax.faces.convert.ConverterException;

import mx.ift.sns.modelo.solicitud.ClasificacionArchivistica;
import mx.ift.sns.negocio.ng.INumeracionGeograficaService;

/**
 * Clase converter para clasificacion archivistica.
 * @author Roberto Shirásago Domínguez
 */
@ManagedBean(name = "clasificacionarchivisticaconverter")
@RequestScoped
public class ClasificacionArchivisticaConverter implements Converter {

    /**
     * Injection de INumeracionGeograficaService.
     */
    @EJB(mappedName = "NumeracionGeograficaService")
    private INumeracionGeograficaService ngService;

    /**
     * Devuelve la representación de un objeto ClasificacionArchivistica de JAVA a partir del valor de un componente JSF.
     *
     * @param context contexto
     * @param component componente
     * @param value valor
     * @return contacto
     * @throws ConverterException converter
     */
    public Object getAsObject(FacesContext context, UIComponent component, String value)
            throws ConverterException {

        ClasificacionArchivistica clasificacion = new ClasificacionArchivistica();

        if (!value.isEmpty()) {
            try {
            	clasificacion = ngService.getClasificacionArchivisticaById(new BigDecimal(value));
            } catch (Exception e) {
                e.printStackTrace();
            }
        }

        return clasificacion;
    }

    /**
     * Devuelve la representacion cadena de un contacto.
     * @param context contexto
     * @param component componente
     * @param value valor
     * @return contacto
     * @throws ConverterException converter
     */
    public String getAsString(FacesContext context, UIComponent component, Object value)
            throws ConverterException {
        String resultado = "";
        if (value != null) {
            try {
                resultado = String.valueOf(((ClasificacionArchivistica) value).getId());
            } catch (Exception e) {
                resultado = "";
            }
        }
        return resultado;
    }
}
