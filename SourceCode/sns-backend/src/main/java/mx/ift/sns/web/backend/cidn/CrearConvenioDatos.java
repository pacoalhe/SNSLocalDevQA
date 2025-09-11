package mx.ift.sns.web.backend.cidn;

import java.io.Serializable;
import java.util.Date;
import java.util.List;

import mx.ift.sns.modelo.central.Estatus;
import mx.ift.sns.modelo.ot.Estado;
import mx.ift.sns.modelo.pst.Proveedor;
import mx.ift.sns.modelo.pst.TipoProveedor;
import mx.ift.sns.modelo.pst.TipoRed;

public class CrearConvenioDatos implements Serializable {

    /**
     * 
     */
    private static final long serialVersionUID = 1L;

    /** Lista de proveedoresEntity disponibles para seleccionar. */
    private List<Proveedor> listaProveedores;

    /** objeto para obtener el provedor seleccionado en proveedoresEntity */
    private Proveedor provSeleccionado;

    /** Listado de Tipos de PST. */
    private List<TipoProveedor> listadoTipoPst;

    /** Listado de los Tipos de Red. */
    private List<TipoRed> listadoTiposRed;

    /** Listado de Estados. */
    private List<Estado> listadoEstados;

    /** Listado de estatus del proveedor. */
    private List<Estatus> listadoEstatus;

    /** Tipo de Red. */
    // private TipoRed tipoRedSeleccionada;
    private TipoRed tipoRed;

    /** Fecha para la celebracion de convenio */
    private Date fechaCelebracion;

    /** Observaciones del convenio */
    private String observaciones;

    /** Identificador de contrato del convenio */
    private String contrato;

    /** Valor de código para ido */
    private String ido;

    /** Valor de código para idd */
    private String idd;

    public CrearConvenioDatos() {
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

    public List<TipoProveedor> getListadoTipoPst() {
        return listadoTipoPst;
    }

    public void setListadoTipoPst(List<TipoProveedor> listadoTipoPst) {
        this.listadoTipoPst = listadoTipoPst;
    }

    public List<TipoRed> getListadoTiposRed() {
        return listadoTiposRed;
    }

    public void setListadoTiposRed(List<TipoRed> listadoTiposRed) {
        this.listadoTiposRed = listadoTiposRed;
    }

    public List<Estado> getListadoEstados() {
        return listadoEstados;
    }

    public void setListadoEstados(List<Estado> listadoEstados) {
        this.listadoEstados = listadoEstados;
    }

    public List<Estatus> getListadoEstatus() {
        return listadoEstatus;
    }

    public void setListadoEstatus(List<Estatus> listadoEstatus) {
        this.listadoEstatus = listadoEstatus;
    }

    public TipoRed getTipoRed() {
        return tipoRed;
    }

    public void setTipoRed(TipoRed tipoRed) {
        this.tipoRed = tipoRed;
    }

    public Date getFechaCelebracion() {
        return fechaCelebracion;
    }

    public void setFechaCelebracion(Date fechaCelebracion) {
        this.fechaCelebracion = fechaCelebracion;
    }

    public String getObservaciones() {
        return observaciones;
    }

    public void setObservaciones(String observaciones) {
        this.observaciones = observaciones;
    }

    public String getContrato() {
        return contrato;
    }

    public void setContrato(String contrato) {
        this.contrato = contrato;
    }

    public String getIdo() {
        return ido;
    }

    public void setIdo(String ido) {
        this.ido = ido;
    }

    public String getIdd() {
        return idd;
    }

    public void setIdd(String idd) {
        this.idd = idd;
    }

}
