package mx.ift.sns.web.backend.claveser;

import java.io.Serializable;
import java.util.List;

import javax.faces.model.ListDataModel;

import org.primefaces.model.SelectableDataModel;

import mx.ift.sns.modelo.cauto.CatClaveServicio;

/**
 * Data Model de Clave Servicio.
 * @author Luis Almazan
 */
public class ClaveServicioNngModel extends ListDataModel<CatClaveServicio> implements
        SelectableDataModel<CatClaveServicio>, Serializable {

    /** Serial ID. */
    private static final long serialVersionUID = 1L;

    /**
     * Constructor.
     * @param arrayList dato
     */
    public ClaveServicioNngModel(CatClaveServicio data) {
        super();
    }

    @Override
    public Object getRowKey(CatClaveServicio object) {
        String idClaveServicio = "null";
        if (object.getIdClaveServicio() > 0) {
            idClaveServicio = String.valueOf(object.getIdClaveServicio());
        }

        String descripcion = "null";
        if (object.getDescripcion() != null) {
            descripcion = String.valueOf(object.getDescripcion());
        }

        return String.valueOf(object.getIdClaveServicio()) + "-" + object.getDescripcion();

    }

    @SuppressWarnings("unchecked")
    @Override
    public CatClaveServicio getRowData(String rowKey) {
        List<CatClaveServicio> claveServicio = (List<CatClaveServicio>) getWrappedData();

        return null;
    }
}
