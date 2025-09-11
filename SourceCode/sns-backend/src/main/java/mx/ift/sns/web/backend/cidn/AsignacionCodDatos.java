package mx.ift.sns.web.backend.cidn;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

import mx.ift.sns.modelo.central.Estatus;
import mx.ift.sns.modelo.cidn.CatalogoCodigosPst;
import mx.ift.sns.modelo.ot.Estado;
import mx.ift.sns.modelo.pst.Proveedor;
import mx.ift.sns.modelo.pst.ProveedorConvenio;
import mx.ift.sns.modelo.pst.TipoProveedor;
import mx.ift.sns.modelo.pst.TipoRed;

public class AsignacionCodDatos implements Serializable {

    /**
     * 
     */
    private static final long serialVersionUID = 1L;

    /** Proveedor. */
    private Proveedor proveedor;

    /** Proveedor convenio */
    private ProveedorConvenio provConvenio;

    /** Listado de Tipos de PST. */
    private List<TipoProveedor> listadoTipoPst;

    /** Listado de los Tipos de Red. */
    private List<TipoRed> listadoTiposRed;

    /** Listado de Estados. */
    private List<Estado> listadoEstados;

    /** Listado de estatus del proveedor. */
    private List<Estatus> listadoEstatus;

    /** Listado de los Tipos de Red del convenio */
    private List<TipoRed> listadoTiposRedConvenio;

    /** Tipo de Red del Convenio */
    private TipoRed tipoRedConvenio;

    /** Lista de proveedoresEntity disponibles para seleccionar. */
    private List<Proveedor> listaProveedores;

    /** objeto para obtener el provedor seleccionado */
    private Proveedor provSeleccionado;

    /** Listado de tipos codigos */
    private List<String> listadoTipoCodigo;

    /** Dato para el tipo codigo seleccionado */
    private String tipoCodigoSeleccionado;

    /** Listado para codigos libres */
    private List<Integer> listadoCodigosLibres;

    /** Dato para codigo libre seleccionado */
    private BigDecimal codigoLibreSeleccionado;

    /** Valor de código para ido */
    private CatalogoCodigosPst idoSeleccionado;

    /** Valor de código para idd */
    private CatalogoCodigosPst bcdSeleccionado;

    /**Lista para mostrar los codigos pst de tipo ido**/
    private List<CatalogoCodigosPst> codigosIdo;

    /**Lista para mostrar los codigos pst de tipo bcd**/
    private List<CatalogoCodigosPst> codigosBcd;

    /** Identificador de contrato del convenio */
    private String contrato;

    /** Fecha para la celebracion de convenio */
    private Date fechaCelebracion;

    /** Observaciones del convenio */
    private String observaciones;

    /** Lista dedatos para la tabla de porcentaje */
    private List<DatosTotalesAsign> listaTotalesPorcentaje;

    /** Indica la contraseña asignada al usuario sin encriptar */
    private String passSinEncriptar;

    public AsignacionCodDatos() {
        // TODO Auto-generated constructor stub
    }

    public Proveedor getProveedor() {
        return proveedor;
    }

    public void setProveedor(Proveedor proveedor) {
        this.proveedor = proveedor;
    }

    public ProveedorConvenio getProvConvenio() {
        return provConvenio;
    }

    public void setProvConvenio(ProveedorConvenio provConvenio) {
        this.provConvenio = provConvenio;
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

    public List<Integer> getListadoCodigosLibres() {
        return listadoCodigosLibres;
    }

    public List<String> getListadoTipoCodigo() {
        return listadoTipoCodigo;
    }

    public void setListadoTipoCodigo(List<String> listadoTipoCodigo) {
        this.listadoTipoCodigo = listadoTipoCodigo;
    }

    public String getTipoCodigoSeleccionado() {
        return tipoCodigoSeleccionado;
    }

    public void setTipoCodigoSeleccionado(String tipoCodigoSeleccionado) {
        this.tipoCodigoSeleccionado = tipoCodigoSeleccionado;
    }

    public void setListadoCodigosLibres(List<Integer> listadoCodigosLibres) {
        this.listadoCodigosLibres = listadoCodigosLibres;
    }

    public BigDecimal getCodigoLibreSeleccionado() {
        return codigoLibreSeleccionado;
    }

    public void setCodigoLibreSeleccionado(BigDecimal codigoLibreSeleccionado) {
        this.codigoLibreSeleccionado = codigoLibreSeleccionado;
    }

    public List<TipoRed> getListadoTiposRedConvenio() {
        return listadoTiposRedConvenio;
    }

    public void setListadoTiposRedConvenio(List<TipoRed> listadoTiposRedConvenio) {
        this.listadoTiposRedConvenio = listadoTiposRedConvenio;
    }

    public TipoRed getTipoRedConvenio() {
        return tipoRedConvenio;
    }

    public void setTipoRedConvenio(TipoRed tipoRedConvenio) {
        this.tipoRedConvenio = tipoRedConvenio;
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

    public String getContrato() {
        return contrato;
    }

    public void setContrato(String contrato) {
        this.contrato = contrato;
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

    public List<DatosTotalesAsign> getListaTotalesPorcentaje() {
        return listaTotalesPorcentaje;
    }

    public void setListaTotalesPorcentaje(List<DatosTotalesAsign> listaTotalesPorcentaje) {
        this.listaTotalesPorcentaje = listaTotalesPorcentaje;
    }

    public String getPassSinEncriptar() {
        return passSinEncriptar;
    }

    public void setPassSinEncriptar(String passSinEncriptar) {
        this.passSinEncriptar = passSinEncriptar;
    }

    public List<CatalogoCodigosPst> getCodigosBcd() {
        return codigosBcd;
    }

    public void setCodigosBcd(List<CatalogoCodigosPst> codigosBcd) {
        this.codigosBcd = codigosBcd;
    }

    public List<CatalogoCodigosPst> getCodigosIdo() {
        return codigosIdo;
    }

    public void setCodigosIdo(List<CatalogoCodigosPst> codigosIdo) {
        this.codigosIdo = codigosIdo;
    }

    public CatalogoCodigosPst getIdoSeleccionado() {
        return idoSeleccionado;
    }

    public void setIdoSeleccionado(CatalogoCodigosPst idoSeleccionado) {
        this.idoSeleccionado = idoSeleccionado;
    }

    public CatalogoCodigosPst getBcdSeleccionado() {
        return bcdSeleccionado;
    }

    public void setBcdSeleccionado(CatalogoCodigosPst bcdSeleccionado) {
        this.bcdSeleccionado = bcdSeleccionado;
    }
}
