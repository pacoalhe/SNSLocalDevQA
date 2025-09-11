package mx.ift.sns.web.backend.util;

public enum UsoFET {
    PUBLICO("PUBLICO"),
    SOCIAL_INDIGENA("SOCIAL INDIGENA"),
    COMERCIAL("COMERCIAL");
    private String value;

    UsoFET(String value){
        this.value = value;
    }

    public String getValue(){
        return value;
    }
}
