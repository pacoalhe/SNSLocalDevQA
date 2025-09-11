package mx.ift.sns.negocio.cauto.formatos;

import junit.framework.TestCase;
import mx.ift.sns.negocio.formatos.ErroresFormato;
import mx.ift.sns.negocio.utils.TipoConcesion;
import mx.ift.sns.negocio.utils.TipoFET;
import mx.ift.sns.negocio.utils.UsoFET;

public class EFormatoH3119Test extends TestCase {

    public void testIsValidaCorrespondenciaFetUsoOk() {
        EFormatoH3119 e = new EFormatoH3119();
        ErroresFormato eform1 =  e.isValidaCorrespondenciaFetUso(null, "IDA", TipoFET.AUTORIZACION.getValue(), null);
        ErroresFormato eform2 =  e.isValidaCorrespondenciaFetUso(null, "IDA", TipoFET.PERMISO.getValue(), null);
        ErroresFormato eform3 =  e.isValidaCorrespondenciaFetUso("IDO", null, TipoFET.CONCESION.getValue(), UsoFET.COMERCIAL.getValue());
        ErroresFormato eform5 =  e.isValidaCorrespondenciaFetUso(null, "IDA", TipoFET.CONCESION.getValue(), UsoFET.SOCIAL_INDIGENA.getValue());
        ErroresFormato eform6 =  e.isValidaCorrespondenciaFetUso(null, "IDA", TipoFET.CONCESION.getValue(), UsoFET.PUBLICO.getValue());
        assertNull(eform1);
        assertNull(eform2);
        assertNull(eform3);
        assertNull(eform5);
        assertNull(eform6);
    }

    public void testIsValidaCorrespondenciaFetUsoError() {
        EFormatoH3119 e = new EFormatoH3119();
        ErroresFormato eform1 =  e.isValidaCorrespondenciaFetUso("IDO", null, TipoFET.AUTORIZACION.getValue(), null);
        ErroresFormato eform2 =  e.isValidaCorrespondenciaFetUso("IDO", null, TipoFET.PERMISO.getValue(), null);
        ErroresFormato eform3 =  e.isValidaCorrespondenciaFetUso(null, "IDA", TipoFET.CONCESION.getValue(), UsoFET.COMERCIAL.getValue());
        ErroresFormato eform5 =  e.isValidaCorrespondenciaFetUso("IDO", null, TipoFET.CONCESION.getValue(), UsoFET.PUBLICO.getValue());
        ErroresFormato eform6 =  e.isValidaCorrespondenciaFetUso("IDO", null, TipoFET.CONCESION.getValue(), UsoFET.SOCIAL_INDIGENA.getValue());
        assertNotNull(eform1);
        assertNotNull(eform2);
        assertNotNull(eform3);
        assertNotNull(eform5);
        assertNotNull(eform6);
    }
}