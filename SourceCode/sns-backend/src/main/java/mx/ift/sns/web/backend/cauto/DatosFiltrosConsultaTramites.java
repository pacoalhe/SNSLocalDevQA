package mx.ift.sns.web.backend.cauto;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

import mx.ift.sns.modelo.cauto.ProveedorEntity;
import mx.ift.sns.modelo.solicitud.EstadoSolicitud;
import mx.ift.sns.modelo.solicitud.TipoSolicitud;

public class DatosFiltrosConsultaTramites implements Serializable {

    /**
     * 
     */
    private static final long serialVersionUID = 1L;

    private BigDecimal idfolioVE;

    //private Date fechaSolicitud;

    private List<ProveedorEntity> listProveedores;

    private ProveedorEntity provSeleccionado;

    private List<TipoSolicitud> listTipoSolicitudes;

    private TipoSolicitud tipoSolicitud;

    /** Estado de solicitud seleccionado para la búsqueda. */
    private EstadoSolicitud estadoSeleccionado;

    /** Rango inicio fchSolicitud. */
    private Date numIniciofchSolicitud;
    /** Rango final fchSolicitud. */
    private Date numFinalfchSolicitud;

    public DatosFiltrosConsultaTramites() {
        // TODO Auto-generated constructor stub
    }

    public BigDecimal getIdfolioVE() {
        return idfolioVE;
    }

    public void setIdfolioVE(BigDecimal idfolioVE) {
        this.idfolioVE = idfolioVE;
    }
/*
    public Date getFechaSolicitud() {
        return fechaSolicitud;
    }

    public void setFechaSolicitud(Date fechaSolicitud) {
        this.fechaSolicitud = fechaSolicitud;
    }*/

    public List<ProveedorEntity> getListProveedores() {
        return listProveedores;
    }

    public void setListProveedores(List<ProveedorEntity> listProveedores) {
        this.listProveedores = listProveedores;
    }

    public ProveedorEntity getProvSeleccionado() {
        return provSeleccionado;
    }

    public void setProvSeleccionado(ProveedorEntity provSeleccionado) {
        this.provSeleccionado = provSeleccionado;
    }

    public List<TipoSolicitud> getListTipoSolicitudes() {
        return listTipoSolicitudes;
    }

    public void setListTipoSolicitudes(List<TipoSolicitud> listTipoSolicitudes) {
        this.listTipoSolicitudes = listTipoSolicitudes;
    }

    public TipoSolicitud getTipoSolicitud() {
        return tipoSolicitud;
    }

    public void setTipoSolicitud(TipoSolicitud tipoSolicitud) {
        this.tipoSolicitud = tipoSolicitud;
    }

    public EstadoSolicitud getEstadoSeleccionado() {
        return estadoSeleccionado;
    }

    public void setEstadoSeleccionado(EstadoSolicitud estadoSeleccionado) {
        this.estadoSeleccionado = estadoSeleccionado;
    }

    public Date getNumIniciofchSolicitud() {
        return numIniciofchSolicitud;
    }

    public void setNumIniciofchSolicitud(Date numIniciofchSolicitud) {
        this.numIniciofchSolicitud = numIniciofchSolicitud;
    }

    public Date getNumFinalfchSolicitud() {
        return numFinalfchSolicitud;
    }

    public void setNumFinalfchSolicitud(Date numFinalfchSolicitud) {
        this.numFinalfchSolicitud = numFinalfchSolicitud;
    }
}
