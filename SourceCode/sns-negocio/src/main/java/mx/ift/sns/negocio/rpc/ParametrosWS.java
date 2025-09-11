package mx.ift.sns.negocio.rpc;

public class ParametrosWS {

	/** Usuario del WS del RPC. */
    public static final String RPC_USER = "rpc.user";

    /** Contrasena del WS del RPC. */
    public static final String RPC_PASS = "rpc.password";

    /** URL del WS del RPC */
    public static final String RPC_URL = "rpc.url";

    /** username para conectarse a los WS del RPC. */
    private String username;

    /** password del usuario para conectarse a los WS del RPC. */
    private String password;

    /** URL de los WS del RPC. */
    private String url;

    /**
     * Constructor privado.
     */
    private ParametrosWS() {
    }

    /**
     * @return the username
     */
    public String getUsername() {
        return username;
    }

    /**
     * @param host the username to set
     */
    public void setUsername(String username) {
        this.username = username;
    }

    /**
     * @return the password
     */
    public String getPassword() {
        return password;
    }

    /**
     * @param port the password to set
     */
    public void setPassword(String password) {
        this.password = password;
    }

    /**
     * @return the url
     */
    public String getUrl() {
        return url;
    }

    /**
     * @param url the url to set
     */
    public void setUrl(String url) {
        this.url = url;
    }

    
}
