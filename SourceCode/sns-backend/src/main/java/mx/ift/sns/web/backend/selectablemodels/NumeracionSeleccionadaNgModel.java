package mx.ift.sns.web.backend.selectablemodels;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.List;
import java.util.Objects;

import javax.faces.model.ListDataModel;

import mx.ift.sns.modelo.ng.NumeracionSolicitada;

import org.primefaces.model.SelectableDataModel;

/**
 * Data Model de NumeracionSolicitada.
 * @author X36155QU
 */
public class NumeracionSeleccionadaNgModel extends ListDataModel<NumeracionSolicitada> implements
        SelectableDataModel<NumeracionSolicitada>, Serializable {

    /**
     * Serial UID.
     */
    private static final long serialVersionUID = 1L;

    /**
     * Constructor.
     * @param data dato
     */
    public NumeracionSeleccionadaNgModel(List<NumeracionSolicitada> data) {
        super(data);
    }

    @Override
    public Object getRowKey(NumeracionSolicitada object) {

        String codConcesionario = "null";
        if (object.getConcesionario() != null) {
            codConcesionario = object.getConcesionario().getCdgPst().toString();
        }
        String tipoModalidad = "null";
        if (object.getTipoModalidad() != null) {
            tipoModalidad = object.getTipoModalidad().getCdg();
        }

        return (object.getIdRegion() != null ? object.getIdRegion().getIdRegion() : "") + "-" + object.getTipoRed().getCdg() + "-" + 
        	   object.getCantSolicitada().toString() + "-" + codConcesionario + "-" + tipoModalidad;
    }

    @SuppressWarnings("unchecked")
    @Override
    public NumeracionSolicitada getRowData(String rowKey) {
        List<NumeracionSolicitada> numsSolicitadas = (List<NumeracionSolicitada>) getWrappedData();

        for (int i = 0; i < numsSolicitadas.size(); i++) {

            String[] clave = rowKey.split("-");

                boolean encontradoConcesionario = false;

                if (numsSolicitadas.get(i).getConcesionario() == null && clave[3].equals("null")) {
                    encontradoConcesionario = true;
                } else if (numsSolicitadas.get(i).getConcesionario() != null) {
                    if (numsSolicitadas.get(i).getConcesionario().getCdgPst().toString().equals(clave[3])) {
                        encontradoConcesionario = true;
                    }
                }

                boolean encontradoModalidad = false;

                if (numsSolicitadas.get(i).getTipoModalidad() == null && clave[4].equals("null")) {
                    encontradoModalidad = true;
                } else if (numsSolicitadas.get(i).getTipoModalidad() != null) {
                    if (numsSolicitadas.get(i).getTipoModalidad().getCdg().equals(clave[4])) {
                        encontradoModalidad = true;
                    }
                }

                boolean zonaEncontrada = false;
                if (Objects.isNull(numsSolicitadas.get(i).getIdRegion()) && clave[0].equals("null")) {
                    zonaEncontrada = true;
                }else if(Objects.nonNull(numsSolicitadas.get(i).getIdRegion()) &&
                        numsSolicitadas.get(i).getIdRegion().getIdRegion().toString().equals(clave[0])){
                    zonaEncontrada = true;
                }

                if (encontradoConcesionario && encontradoModalidad && zonaEncontrada) {
                    return numsSolicitadas.get(i);
                }


        }

        return null;
    }

}
