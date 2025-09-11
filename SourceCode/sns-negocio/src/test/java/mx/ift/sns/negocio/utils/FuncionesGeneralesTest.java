package mx.ift.sns.negocio.utils;

import junit.framework.TestCase;
import mx.ift.sns.negocio.cauto.ValidacionesAutomaticas;
import org.junit.jupiter.api.Assertions;

public class FuncionesGeneralesTest extends TestCase {

    public void testConvertIdoToDouble() {
        Assertions.assertEquals( 1 , FuncionesGenerales.convertStringToDouble("001").doubleValue());
        Assertions.assertEquals(12 , FuncionesGenerales.convertStringToDouble("012").doubleValue());
        Assertions.assertEquals(912, FuncionesGenerales.convertStringToDouble("912").doubleValue());
    }

    public void testConvertIdoToDoubleErr() {
        Assertions.assertNotEquals(1, FuncionesGenerales.convertStringToDouble("00T").doubleValue());
        Assertions.assertNotEquals(12, FuncionesGenerales.convertStringToDouble("0R2").doubleValue());
        Assertions.assertNotEquals(912, FuncionesGenerales.convertStringToDouble("9G2").doubleValue());
    }
}