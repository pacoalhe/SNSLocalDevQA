package mx.ift.sns.modelo.mnc;

import java.io.Serializable;
import java.math.BigDecimal;

import javax.persistence.EmbeddedId;
import javax.persistence.Entity;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.NamedQuery;
import javax.persistence.OneToOne;
import javax.persistence.Table;
import javax.persistence.Transient;
import javax.persistence.Version;

import mx.ift.sns.modelo.central.Estatus;
import mx.ift.sns.modelo.usu.Auditoria;

@Entity
@Table(name = "CAT_MNC")
@NamedQuery(name = "MNC.findAll", query = "SELECT s FROM MNC s")
public class MNC extends Auditoria implements Serializable {

	/** Seralización. */
	private static final long serialVersionUID = 1052920208161477077L;

	/** Clave primaria compuesta. */
    @EmbeddedId
    private MNCPK id;
    
    /** Relación: Un mcc puede tener muchos mnc. */
    @ManyToOne
    @JoinColumn(name = "ID_MCC", nullable = false)
    private MCC mcc;

    /** Relación: Una estructura puede tener muchos mnc. */
    @ManyToOne
    @JoinColumn(name = "ID_ESTRUCTURA_MNC", nullable = false)
    private EstructuraMNC estructuraMNC;

    /** Relación: Un codigo puede tener varios estados. */
    @ManyToOne
    @JoinColumn(name = "ID_ESTATUS", nullable = false)
    private Estatus estatus;

    /** Relación: Un código de red móvil puede tener un rango (esto pasa cuando ha sido asignado). */
    @OneToOne(mappedBy = "mnc")
    private RangoMNC rangoMNC;

    /** Version JPA. */
    @Version
    private long version;

    @Transient
    private String estatusDescripcionMNC;

    /** Constructor, por defecto vacío. */
    public MNC() {
    }

	/**
	 * @return the id
	 */
	public MNCPK getId() {
		return id;
	}

	/**
	 * @param id the id to set
	 */
	public void setId(MNCPK id) {
		this.id = id;
	}

	/**
	 * @return the mcc
	 */
	public MCC getMcc() {
		return mcc;
	}

	/**
	 * @param mcc the mcc to set
	 */
	public void setMcc(MCC mcc) {
		this.mcc = mcc;
	}

	/**
	 * @return the estructuraMNC
	 */
	public EstructuraMNC getEstructuraMNC() {
		return estructuraMNC;
	}

	/**
	 * @param estructuraMNC the estructuraMNC to set
	 */
	public void setEstructuraMNC(EstructuraMNC estructuraMNC) {
		this.estructuraMNC = estructuraMNC;
	}

	/**
	 * @return the estatus
	 */
	public Estatus getEstatus() {
		return estatus;
	}

	/**
	 * @param estatus the estatus to set
	 */
	public void setEstatus(Estatus estatus) {
		this.estatus = estatus;
	}

	/**
	 * @return the rangoMNC
	 */
	public RangoMNC getRangoMNC() {
		return rangoMNC;
	}

	/**
	 * @param rangoMNC the rangoMNC to set
	 */
	public void setRangoMNC(RangoMNC rangoMNC) {
		this.rangoMNC = rangoMNC;
	}

	/**
	 * @return the version
	 */
	public long getVersion() {
		return version;
	}

	/**
	 * @param version the version to set
	 */
	public void setVersion(long version) {
		this.version = version;
	}

	/**
	 * @return the estatusDescripcionMNC
	 */
	public String getEstatusDescripcionMNC() {
		return estatusDescripcionMNC;
	}

	/**
	 * @param estatusDescripcionMNC the estatusDescripcionMNC to set
	 */
	public void setEstatusDescripcionMNC(String estatusDescripcionMNC) {
		this.estatusDescripcionMNC = estatusDescripcionMNC;
	}

	@Override
    public boolean equals(Object obj) {
        if (this.id.equals(((MNC) obj).getId())) {
            return true;
        } else {
            return false;
        }
    }

	/**
	 * Método para obtener por logica la estructura de un MNC
	 * NOTA: Este método dejaria de funcionar correctamente en caso de que hubiera mas de 2 estructuras para MNC
	 * 
	 * @param idMNC: Identificador del MNC
	 * @return: EstructuraMNC generada
	 */
	public static EstructuraMNC getEstructuraMNCbyIdMNC(BigDecimal idMNC) {
		
		if (idMNC == null) {
			return null;
		}
		
		Integer idMNCint = idMNC.intValue();
		String idMNCStr = String.valueOf(idMNCint);
		char ultimoDigitoIdMNC = idMNCStr.charAt(idMNCStr.length()-1);
		
		EstructuraMNC estructuraGenerada = new EstructuraMNC();
		
		if (ultimoDigitoIdMNC == '0') {
			estructuraGenerada.setIdEstructuraMnc(new BigDecimal(EstructuraMNC.ID_XX0));
			estructuraGenerada.setDescripcion(EstructuraMNC.DESCRIPCION_XX0);
		} else {
			estructuraGenerada.setIdEstructuraMnc(new BigDecimal(EstructuraMNC.ID_XXY));
			estructuraGenerada.setDescripcion(EstructuraMNC.DESCRIPCION_XXY);
		}

		return estructuraGenerada;
	}
	
	/**
	 * Método para obtener por logica el identificador de la estructura de un MNC
	 * NOTA: Este método dejaria de funcionar correctamente en caso de que hubiera mas de 2 estructuras para MNC
	 * 
	 * @param idMNC: Identificador del MNC
	 * @return: EstructuraMNC generada
	 */
	public static BigDecimal getIdEstructuraMNCbyIdMNC(BigDecimal idMNC) {
		
		if (idMNC == null) {
			return null;
		}
		
		Integer idMNCint = idMNC.intValue();
		String idMNCStr = String.valueOf(idMNCint);
		char ultimoDigitoIdMNC = idMNCStr.charAt(idMNCStr.length()-1);
		
		
		if (ultimoDigitoIdMNC == '0') {
			return new BigDecimal(EstructuraMNC.ID_XX0);
		} else {
			return new BigDecimal(EstructuraMNC.ID_XXY);
		}
	}
}
