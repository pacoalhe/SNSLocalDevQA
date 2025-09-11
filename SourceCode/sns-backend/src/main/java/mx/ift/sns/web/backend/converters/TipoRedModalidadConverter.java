package mx.ift.sns.web.backend.converters;

import javax.faces.bean.ManagedBean;
import javax.faces.bean.RequestScoped;
import javax.faces.component.UIComponent;
import javax.faces.context.FacesContext;
import javax.faces.convert.Converter;
import javax.faces.convert.ConverterException;

import org.apache.commons.lang3.StringUtils;

import mx.ift.sns.modelo.pst.TipoRedModalidad;

/**
 * Clase converter para tipo de red con modalidad.
 * @author 67059279
 */
@ManagedBean(name = "TipoRedModalidadConverter")
@RequestScoped
public class TipoRedModalidadConverter implements Converter {

    /**
     * Devuelve la representación tipo de red de JAVA a partir del valor de un componente JSF.
     * @param context contexto
     * @param component componente
     * @param value valor
     * @return tipo de red
     * @throws ConverterException converter
     */
    public Object getAsObject(FacesContext context, UIComponent component, String value) throws ConverterException {

    	TipoRedModalidad tipoRedModalidad = new TipoRedModalidad();

    	if (StringUtils.isNotEmpty(value)) {
            try {
            	
            	String[] arregloValores = value.split("-");
            	
            	if (arregloValores.length > 2) {
            		tipoRedModalidad.setTipoRedModalidad(arregloValores[0]+" "+arregloValores[2]);
            	} else {
            		tipoRedModalidad.setTipoRedModalidad(arregloValores[0]);
            	}
            	
            	tipoRedModalidad.setIdTipoRedModalidad(value);
            	
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
        return tipoRedModalidad;
    }

    /**
     * Devuelve la representacion cadena de un tipo de red.
     * @param context contexto
     * @param component componente
     * @param value valor
     * @return tipo de red
     * @throws ConverterException converter
     */
    public String getAsString(FacesContext context, UIComponent component, Object value) throws ConverterException {
        
    	String resultado = "";
        
    	if (value != null) {
            try {
                resultado = ((TipoRedModalidad) value).getIdTipoRedModalidad();
            } catch (Exception e) {
                resultado = "";
            }
        }
        return resultado;
    }
}
