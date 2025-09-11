package mx.ift.sns.web.backend.cidn.devolucion;

import java.io.Serializable;
import java.util.List;

import mx.ift.sns.modelo.cidn.CatalogoCodigosPst;
import mx.ift.sns.modelo.cidn.devolucion.DevolucionSolicitud;
import mx.ift.sns.modelo.pst.Proveedor;

public class DevolucionLibCiDpDatos implements Serializable {

    /**
     * Serial Version.
     */
    private static final long serialVersionUID = 1L;

    /** Proveedor. */
    private Proveedor proveedor;

    private CatalogoCodigosPst codigosPst;

    // private List<CatalogoCodigosPst> listaCodigosPst;

    // private List<SolicitudDevolucionCodId> listaSolicitudDevolucion; // quit

    // private SolicitudDevolucionCodId solicitudDevolucion; // quit

    private List<DevolucionSolicitud> listaDevoluciones;

    private List<DevolucionSolicitud> listaDevolucionesHabilitadas;

    private DevolucionSolicitud devolucion;

    private List<DevolucionModel> listaDevolucionesTemp;

    private DevolucionModel devolucionModel;

    // /** Listado de Estados. */
    // private List<Estado> listaEstados;
    //
    // /** Listado de estatus del proveedor. */
    // private List<Estatus> listaEstatus;

    /** Listado de los Tipos de Red del convenio */
    // private List<TipoRed> listTipoRedConvenios;

    /** Tipo de Red del Convenio */
    // private TipoRed tipoRedConvenio;

    /** Lista de proveedoresEntity disponibles para seleccionar. */
    private List<Proveedor> listaProveedores;

    /** objeto para obtener el provedor seleccionado */
    private Proveedor provSeleccionado;

    public DevolucionLibCiDpDatos() {
    }

    public Proveedor getProveedor() {
        return proveedor;
    }

    public void setProveedor(Proveedor proveedor) {
        this.proveedor = proveedor;
    }

    // public ProveedorConvenio getProvConvenio() {
    // return provConvenio;
    // }
    //
    // public void setProvConvenio(ProveedorConvenio provConvenio) {
    // this.provConvenio = provConvenio;
    // }
    //
    // public List<TipoProveedor> getListadoTipoPst() {
    // return listadoTipoPst;
    // }
    //
    // public void setListadoTipoPst(List<TipoProveedor> listadoTipoPst) {
    // this.listadoTipoPst = listadoTipoPst;
    // }
    //
    // public List<TipoRed> getListaTipoRedes() {
    // return listaTipoRedes;
    // }
    //
    // public void setListaTipoRedes(List<TipoRed> listaTipoRedes) {
    // this.listaTipoRedes = listaTipoRedes;
    // }
    //
    // public List<Estado> getListaEstados() {
    // return listaEstados;
    // }
    //
    // public void setListaEstados(List<Estado> listaEstados) {
    // this.listaEstados = listaEstados;
    // }
    //
    // public List<Estatus> getListaEstatus() {
    // return listaEstatus;
    // }
    //
    // public void setListaEstatus(List<Estatus> listaEstatus) {
    // this.listaEstatus = listaEstatus;
    // }
    //
    // public List<TipoRed> getListTipoRedConvenios() {
    // return listTipoRedConvenios;
    // }
    //
    // public void setListTipoRedConvenios(List<TipoRed> listTipoRedConvenios) {
    // this.listTipoRedConvenios = listTipoRedConvenios;
    // }
    //
    // public TipoRed getTipoRedConvenio() {
    // return tipoRedConvenio;
    // }
    //
    // public void setTipoRedConvenio(TipoRed tipoRedConvenio) {
    // this.tipoRedConvenio = tipoRedConvenio;
    // }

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

    public CatalogoCodigosPst getCodigosPst() {
        return codigosPst;
    }

    public void setCodigosPst(CatalogoCodigosPst codigosPst) {
        this.codigosPst = codigosPst;
    }

    // public List<CatalogoCodigosPst> getListaCodigosPst() {
    // return listaCodigosPst;
    // }
    //
    // public void setListaCodigosPst(List<CatalogoCodigosPst> listaCodigosPst) {
    // this.listaCodigosPst = listaCodigosPst;
    // }

    public DevolucionSolicitud getDevolucion() {
        return devolucion;
    }

    public void setDevolucion(DevolucionSolicitud devolucion) {
        this.devolucion = devolucion;
    }

    public List<DevolucionSolicitud> getListaDevoluciones() {
        return listaDevoluciones;
    }

    public void setListaDevoluciones(List<DevolucionSolicitud> listaDevoluciones) {
        this.listaDevoluciones = listaDevoluciones;
    }

    public List<DevolucionSolicitud> getListaDevolucionesHabilitadas() {
        return listaDevolucionesHabilitadas;
    }

    public void setListaDevolucionesHabilitadas(List<DevolucionSolicitud> listaDevolucionesHabilitadas) {
        this.listaDevolucionesHabilitadas = listaDevolucionesHabilitadas;
    }

    public List<DevolucionModel> getListaDevolucionesTemp() {
        return listaDevolucionesTemp;
    }

    public void setListaDevolucionesTemp(List<DevolucionModel> listaDevolucionesTemp) {
        this.listaDevolucionesTemp = listaDevolucionesTemp;
    }

    public DevolucionModel getDevolucionModel() {
        return devolucionModel;
    }

    public void setDevolucionModel(DevolucionModel devolucionModel) {
        this.devolucionModel = devolucionModel;
    }

}
