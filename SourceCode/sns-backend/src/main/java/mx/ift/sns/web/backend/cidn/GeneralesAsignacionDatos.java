package mx.ift.sns.web.backend.cidn;

import java.io.Serializable;
import java.util.List;

import mx.ift.sns.modelo.pst.Contacto;
import mx.ift.sns.modelo.pst.Proveedor;
import mx.ift.sns.modelo.solicitud.ClasificacionArchivistica;

public class GeneralesAsignacionDatos implements Serializable {

    /**
     * 
     */
    private static final long serialVersionUID = 1L;

    /** Lista de proveedores disponibles para seleccionar. */
    private List<Proveedor> listaProveedores;

    /** Lista de proveedoresEntity disponibles para seleccionar. */
    // private List<ProveedorEntity> listaProveedores;

    /** objeto para obtener el provedor seleccionado en proveedoresEntity */
    // private ProveedorEntity provSeleccionado;
    private Proveedor provSeleccionado;

    /** Lista del cátalogo CAT_CLASIFICACION_ARCHIVISTICA */
    private List<ClasificacionArchivistica> listaClasificacionArchivistica;

    /** Lista de representantes legales del proveedor. */
    private List<Contacto> listaRepresentantes;

    public GeneralesAsignacionDatos() {
        // TODO Auto-generated constructor stub
    }

    public List<Proveedor> getListaProveedores() {
        return listaProveedores;
    }

    public void setListaProveedores(List<Proveedor> listaProveedores) {
        this.listaProveedores = listaProveedores;
    }

    public Proveedor getProvSeleccionado() {
        return provSeleccionado;
    }

    public void setProvSeleccionado(Proveedor provSeleccionado) {
        this.provSeleccionado = provSeleccionado;
    }

    public List<ClasificacionArchivistica> getListaClasificacionArchivistica() {
        return listaClasificacionArchivistica;
    }

    public void setListaClasificacionArchivistica(List<ClasificacionArchivistica> listaClasificacionArchivistica) {
        this.listaClasificacionArchivistica = listaClasificacionArchivistica;
    }

    public List<Contacto> getListaRepresentantes() {
        return listaRepresentantes;
    }

    public void setListaRepresentantes(List<Contacto> listaRepresentantes) {
        this.listaRepresentantes = listaRepresentantes;
    }

}
