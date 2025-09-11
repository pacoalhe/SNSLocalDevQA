package mx.ift.sns.web.backend.converters;

import java.math.BigDecimal;

import javax.ejb.EJB;
import javax.faces.bean.ManagedBean;
import javax.faces.bean.RequestScoped;
import javax.faces.component.UIComponent;
import javax.faces.context.FacesContext;
import javax.faces.convert.Converter;
import javax.faces.convert.ConverterException;

import org.apache.commons.lang3.StringUtils;

import mx.ift.sns.modelo.mnc.MNC;
import mx.ift.sns.modelo.mnc.MNCPK;
import mx.ift.sns.negocio.mnc.ICodigoMNCFacade;

/**
 * Clase converter para los códigos de red móvil.
 * @author Roberto Shirásago Domínguez
 */
@ManagedBean(name = "mncconverter")
@RequestScoped
public class MncConverter implements Converter {
    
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
        MNC codigoRedMovil = new MNC();
        if (StringUtils.isNotEmpty(value)) {
            try {
            	String[] values = value.split("-");
            	String idMCC = values[0];
                String idEstructura= values[1];
                String idMNC = values[2];
                MNCPK id = new MNCPK();
                id.setIdMCC(new BigDecimal(idMCC));
                id.setIdEstructuraMNC(new BigDecimal(idEstructura));
                id.setIdMNC(new BigDecimal(idMNC));
            	codigoRedMovil = mncFacade.getMNCById(id);
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
        return codigoRedMovil;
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
                resultado = String.valueOf(((MNC) value).getId().toString());
            } catch (Exception e) {
                resultado = "";
            }
        }
        return resultado;
    }
}
