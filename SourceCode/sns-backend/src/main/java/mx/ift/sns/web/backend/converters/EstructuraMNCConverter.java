package mx.ift.sns.web.backend.converters;

import java.math.BigDecimal;

import javax.ejb.EJB;
import javax.faces.bean.ManagedBean;
import javax.faces.bean.RequestScoped;
import javax.faces.component.UIComponent;
import javax.faces.context.FacesContext;
import javax.faces.convert.Converter;
import javax.faces.convert.ConverterException;

import mx.ift.sns.modelo.mnc.EstructuraMNC;
import mx.ift.sns.negocio.mnc.ICodigoMNCFacade;

/**
 * Clase converter para el tipo de estructura MNC.
 * @author Roberto Shirásago Domínguez
 */
@ManagedBean(name = "estructuramncconverter")
@RequestScoped
public class EstructuraMNCConverter implements Converter {

	/** Facade de Servicios para Códigos de Red Movil. */
    @EJB(mappedName = "CodigoMNCFacade")
    private ICodigoMNCFacade mncFacade;

    /**
     * Devuelve la representación contacto de JAVA a partir del valor de un componente JSF.
     * @param context contexto
     * @param component componente
     * @param value valor
     * @return EstructuraMNC
     * @throws ConverterException converter
     */
    public Object getAsObject(FacesContext context, UIComponent component, String value)
            throws ConverterException {
        EstructuraMNC tipoEstructura = new EstructuraMNC();
        if (!"".equals(value)) {
            try {
            	tipoEstructura = mncFacade.getTipoEstructuraById(new BigDecimal(value));
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
        return tipoEstructura;
    }

    /**
     * Devuelve la representacion cadena de un contacto.
     * @param context contexto
     * @param component componente
     * @param value valor
     * @throws ConverterException converter
     */
    public String getAsString(FacesContext context, UIComponent component, Object value)
            throws ConverterException {
        String resultado = "";
        if (value != null) {
            try {
                resultado = String.valueOf(((EstructuraMNC) value).getIdEstructuraMnc());
            } catch (Exception e) {
                resultado = "";
            }
        }
        return resultado;
    }
}
