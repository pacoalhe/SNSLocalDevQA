package mx.ift.sns.negocio.utils;

public enum TipoFET{
        AUTORIZACION("AUTORIZACIÓN"),
        PERMISO("PERMISO"),
        CONCESION("CONCESION");

        private String value;
        TipoFET(String value){
            this.value = value;
        }

        public String getValue(){
            return value;
        }
}
