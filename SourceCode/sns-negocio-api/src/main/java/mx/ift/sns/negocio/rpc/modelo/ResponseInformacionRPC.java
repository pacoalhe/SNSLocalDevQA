package mx.ift.sns.negocio.rpc.modelo;

import java.io.Serializable;

/**
 * Response Información RPC.
 */
public class ResponseInformacionRPC implements Serializable{

	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;

	private String type;
	
    private Boolean critical;
    
    private Integer errorCode;
    
    private String errorDescription;
    
    private SuccessInfo successInfo;
    
	public String getType() {
		return type;
	}
	
	public void setType(String type) {
		this.type = type;
	}
	
	public Boolean getCritical() {
		return critical;
	}
	
	public void setCritical(Boolean critical) {
		this.critical = critical;
	}
	
	public Integer getErrorCode() {
		return errorCode;
	}
	
	public void setErrorCode(Integer errorCode) {
		this.errorCode = errorCode;
	}
	
	public String getErrorDescription() {
		return errorDescription;
	}
	
	public void setErrorDescription(String errorDescription) {
		this.errorDescription = errorDescription;
	}
	
	public SuccessInfo getSuccessInfo() {
		return successInfo;
	}
	
	public void setSuccessInfo(SuccessInfo successInfo) {
		this.successInfo = successInfo;
	}
    
}
