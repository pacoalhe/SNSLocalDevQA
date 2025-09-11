package mx.ift.sns.web.backend.cidn.devolucion;

import java.io.Serializable;
import java.util.List;

import mx.ift.sns.modelo.cidn.CatalogoCodigosPst;
import mx.ift.sns.modelo.cidn.devolucion.SolicitudDevolucionCodId;
import mx.ift.sns.modelo.pst.Contacto;
import mx.ift.sns.modelo.pst.Proveedor;
import mx.ift.sns.modelo.solicitud.ClasificacionArchivistica;

public class GeneralesDevolucionDatos implements Serializable {

    /**
     * Serial Version.
     */
    private static final long serialVersionUID = 1L;

    /** Lista de proveedores disponibles para seleccionar. */
    private List<Proveedor> listaProveedores;

    /** Proveedor seleccionado. */
    private Proveedor provSeleccionado;

    /** Codigos PST. */
    private CatalogoCodigosPst codigoSeleccionado;

    /** Lista Codigos PST. */
    private List<CatalogoCodigosPst> listaCodigosPst;

    /** Lista de CAT clasificacion Archivo. */
    private List<ClasificacionArchivistica> listaClasificacionArchivistica;

    /** Lista de representantes legales del proveedor. */
    private List<Contacto> listaRepresentantes;

    /** Devolucion solicitada. */
    private SolicitudDevolucionCodId solicitud;

    /** Indica si es solicitud SNS . */
    private String solicitudIFT;
    
    private List<CatalogoCodigosPst> listaFets;

    public GeneralesDevolucionDatos() {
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

    public CatalogoCodigosPst getCodigoSeleccionado() {
        return codigoSeleccionado;
    }

    public void setCodigoSeleccionado(CatalogoCodigosPst codigoSeleccionado) {
        this.codigoSeleccionado = codigoSeleccionado;
    }

    public List<CatalogoCodigosPst> getListaCodigosPst() {
        return listaCodigosPst;
    }

    public void setListaCodigosPst(List<CatalogoCodigosPst> listaCodigosPst) {
        this.listaCodigosPst = listaCodigosPst;
    }

    public String getSolicitudIFT() {
        return solicitudIFT;
    }

    public void setSolicitudIFT(String solicitudIFT) {
        this.solicitudIFT = solicitudIFT;
    }

    public SolicitudDevolucionCodId getSolicitud() {
        return solicitud;
    }

    public void setSolicitud(SolicitudDevolucionCodId solicitud) {
        this.solicitud = solicitud;
    }

	public List<CatalogoCodigosPst> getListaFets() {
		return listaFets;
	}

	public void setListaFets(List<CatalogoCodigosPst> listaFets) {
		this.listaFets = listaFets;
	}

}
