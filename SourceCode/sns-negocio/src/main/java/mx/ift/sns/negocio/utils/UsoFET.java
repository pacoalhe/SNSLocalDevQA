package mx.ift.sns.negocio.utils;

public enum UsoFET {
    PUBLICO("PUBLICO"),
    SOCIAL_INDIGENA("SOCIAL INDIGENA"),
    SOCIAL("SOCIAL"),
    COMERCIAL("COMERCIAL");
    private String value;

    UsoFET(String value){
        this.value = value;
    }

    public String getValue(){
        return value;
    }
}
