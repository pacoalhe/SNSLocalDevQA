package mx.ift.sns.negocio.rpc;

import java.io.IOException;
import java.security.KeyManagementException;
import java.security.KeyStoreException;
import java.security.NoSuchAlgorithmException;
import java.security.cert.CertificateException;
import java.security.cert.X509Certificate;
import java.util.HashMap;

import javax.annotation.PostConstruct;
import javax.annotation.Resource;
import javax.ejb.Remote;
import javax.ejb.SessionContext;
import javax.ejb.Stateless;
import javax.ejb.TransactionAttribute;
import javax.ejb.TransactionAttributeType;
import javax.inject.Inject;
import javax.net.ssl.SSLContext;

import org.apache.http.client.methods.CloseableHttpResponse;
import org.apache.http.client.methods.HttpPost;
import org.apache.http.conn.ssl.SSLConnectionSocketFactory;
import org.apache.http.entity.StringEntity;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.HttpClientBuilder;
import org.apache.http.ssl.SSLContexts;
import org.apache.http.ssl.TrustStrategy;
import org.apache.http.util.EntityUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.google.gson.Gson;

import mx.ift.sns.dao.ng.IEstatusDao;
import mx.ift.sns.dao.ot.IEstadoDao;
import mx.ift.sns.dao.pst.IConfigWSDao;
import mx.ift.sns.dao.pst.IProveedorDao;
import mx.ift.sns.dao.pst.ITipoProveedorRPCDao;
import mx.ift.sns.modelo.central.Estatus;
import mx.ift.sns.modelo.ot.Estado;
import mx.ift.sns.modelo.pst.TipoProveedorRPC;
import mx.ift.sns.negocio.rpc.modelo.ResponseInformacionRPC;
import mx.ift.sns.negocio.rpc.modelo.ResponseObtenerToken;

/**
 * Servicio del Registro Público de Concesiones.
 */
@Stateless(name = "RegistroPublicoService", mappedName = "RegistroPublicoService")
@Remote(IRegistroPublicoService.class)
public class RegistroPublicoService implements IRegistroPublicoService {

    /** Logger de la clase. */
    private static final Logger LOGGER = LoggerFactory.getLogger(RegistroPublicoService.class);

    /** DAO de ConfigWS. */
    @Inject
    private IConfigWSDao configWSDAO;

    /** DAO de Tipo PST. */
    @Inject
    private IProveedorDao proveedorDAO; 
    
    /** DAO de Estado. */
    @Inject
    private IEstadoDao estadoDAO;
    
    /** DAO de Estatus. */
    @Inject
    private IEstatusDao estatusDAO;
    
    /** DAO de Tipo PST RPC. */
    @Inject
    private ITipoProveedorRPCDao tipoProveedorRpcDAO;

    /** username para conectarse a los WS del RPC. */
    private String username;

    /** password del usuario para conectarse a los WS del RPC. */
    private String password;

    /** URL de los WS del RPC. */
    private String url;

    /** Contexto. */
    @Resource
    private SessionContext sc;

    /** me. */
    private IRegistroPublicoService me;

    private HashMap<String, String> conectionParams;

    /**
     * Inicialización del ejb.
     */
    @PostConstruct
    public void init() {
        this.me = this.sc.getBusinessObject(IRegistroPublicoService.class);
    }


    /**
     * Realiza la búsquedqa de información del concesionario.
     */
    @Override
    @TransactionAttribute(TransactionAttributeType.NOT_SUPPORTED)
    public ResponseObtenerToken generarToken() throws Exception {
        LOGGER.debug("ENTRO en generarToken();");

        url = configWSDAO.getParamByName(ParametrosWS.RPC_URL);
        username = configWSDAO.getParamByName(ParametrosWS.RPC_USER);
        password = configWSDAO.getParamByName(ParametrosWS.RPC_PASS);

        Gson gson = new Gson();
        ResponseObtenerToken tokenResponse = new ResponseObtenerToken();

        try {
            String paramsToken = "{\"usuario\":\"" + username + "\",\"contrasenia\":\"" + password + "\"}";
            //LOGGER.debug("url=> " + url);
            //LOGGER.debug("params=> " + paramsToken);
            String responseTokenString = sendPOST(paramsToken, url + "/obtenToken", "");
            //LOGGER.debug("responseTokenString=> " + responseTokenString);
            tokenResponse = gson.fromJson(responseTokenString, ResponseObtenerToken.class);
            return tokenResponse;

        } catch (Exception e) {
            LOGGER.info("ERROR INESPERADO: \n" + e.getMessage());
            throw e;
        } finally {

        }
    }

    /**
     * Realiza la búsqueda de información del concesionario.
     */
    @Override
    @TransactionAttribute(TransactionAttributeType.NOT_SUPPORTED)
    public ResponseInformacionRPC buscarInformacionConcesionario(String fetBusqueda, String token) throws Exception {
        LOGGER.debug("ENTRO en buscarInformacionConcesionario();");

        url = configWSDAO.getParamByName(ParametrosWS.RPC_URL);

        Gson gson = new Gson();
        ResponseInformacionRPC response = new ResponseInformacionRPC();

        try {

            String fetBusquedaJson = "{\"cadenaFet\":\"" + fetBusqueda + "\"}";
            //LOGGER.debug("fetBusquedaJson=> " + fetBusquedaJson);
            String responseString = sendPOST(fetBusquedaJson, url + "/informacion-rpc", token);
            //LOGGER.debug("responseString=> " + responseString);
            response = gson.fromJson(responseString, ResponseInformacionRPC.class);
            return response;

        } catch (Exception e) {
            LOGGER.info("ERROR INESPERADO: \n" + e.getMessage());
            throw e;
        } finally {

        }
    }
    
    @Override
    public Estado obtenerEstadoPorNombre(String estado){
    	return estadoDAO.getEstadoByName(estado);
    }

    @Override
    public Estatus obtenerEstausPorId(String idEstatus) {
    	return estatusDAO.getEstatusById(idEstatus);
    }
    
    /**
     * Realiza la búsqueda del tipo de PST conforme a los parametros del RPC.
     */
    @Override
    public TipoProveedorRPC obtenerTipoProveedorRPC(String tipo, String uso, String tipoConcesion) {
    	return tipoProveedorRpcDAO.getTipoProveedorByParamsRpc(tipo, uso, tipoConcesion);
    }

    private String sendPOST(String param, String url, String token) throws IOException, KeyManagementException {
        String result = "";
        try {
        	
        	SSLContext sslContext = SSLContexts.custom().loadTrustMaterial(null, 
    		    new TrustStrategy() {
    		        @Override
    		        public boolean isTrusted(final X509Certificate[] chain, final String authType) 
    		        throws CertificateException {
    		            return true;
    		        }
    		    }).build();

        	
        	SSLConnectionSocketFactory sslsf = new SSLConnectionSocketFactory(sslContext); 
        	
            CloseableHttpClient httpclient = HttpClientBuilder.create().setSSLSocketFactory(sslsf).build();

            HttpPost post = new HttpPost(url);

            StringEntity stringEntity = new StringEntity(param);
            post.addHeader("Content-Type", "application/json");

            if (!token.equals(""))
                post.addHeader("Authorization", token);

            post.setEntity(stringEntity);
            CloseableHttpResponse response = httpclient.execute(post);
            result = EntityUtils.toString(response.getEntity());
            
            //LOGGER.debug("RESULT ==>" + result);

        } catch (NoSuchAlgorithmException e) {
            e.printStackTrace();
        } catch (KeyStoreException e) {
            e.printStackTrace();
        }
        return result;
    }
}
