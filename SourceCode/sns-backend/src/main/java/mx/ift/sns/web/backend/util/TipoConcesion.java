package mx.ift.sns.web.backend.util;

public enum TipoConcesion {
    COMERCIALIZADORA("COMERCIALIZADORA"),
    RED_PUBLICA_TELECOMUNICACIONES("RED PÚBLICA DE TELECOMUNICACIONES"),
    RED_MAYORISTA("RED MAYORISTA"),
    CONCESION_UNICA("CONCESION ÚNICA"),
    USO_COMERCIAL("USO COMERCIAL");

        private String value;
        TipoConcesion(String value){
            this.value = value;
        }

        public String getValue(){
            return value;
        }
}
