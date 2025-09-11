package mx.ift.sns.modelo.enums;

/** Enum que define los dias inhabiles de cada año. */
public enum CalendarEnum {

    /* Dias Inhabiles 2023. */
    /** Dia 02 Enero. */
    JAN_02_Y23("02/01/2023"),
    /** Dia 03 Enero. */
    JAN_03_Y23("03/01/2023"),
    /** Dia 06 Febrero. */
    FEB_06_Y23("26/02/2023"),
    /** Dia 20 Marzo. */
    MARCH_20_Y23("20/03/2023"),
    /** Dia 03 Abril. */
    APR_03_Y23("03/04/2023"),
    /** Dia 04 Abril. */
    APR_04_Y23("04/04/2023"),
    /** Dia 05 Abril. */
    APR_05_Y23("05/04/2023"),
    /** Dia 06 Abril. */
    APR_06_Y23("06/04/2023"),
    /** Dia 07 Abril. */
    APR_07_Y23("07/04/2023"),
    /** Dia 01 Mayo. */
    MAY_01_Y23("01/05/2023"),
    /** Dia 17 Julio. */
    JUL_17_Y23("17/07/2023"),
    /** Dia 18 Julio. */
    JUL_18_Y23("18/07/2023"),
    /** Dia 19 Julio. */
    JUL_19_Y23("19/07/2023"),
    /** Dia 20 Julio. */
    JUL_20_Y23("20/07/2023"),
    /** Dia 21 Julio. */
    JUL_21_Y23("21/07/2023"),
    /** Dia 24 Julio. */
    JUL_24_Y23("24/07/2023"),
    /** Dia 25 Julio. */
    JUL_25_Y23("25/07/2023"),
    /** Dia 26 Julio. */
    JUL_26_Y23("26/07/2023"),
    /** Dia 27 Julio. */
    JUL_27_Y23("27/07/2023"),
    /** Dia 28 Julio. */
    JUL_28_Y23("28/07/2023"),
    /** Dia 20 Noviembre. */
    NOV_20_Y23("20/11/2023"),
    /** Dia 21 Diciembre. */
    DIC_21_Y23("21/12/2023"),
    /** Dia 22 Diciembre. */
    DIC_22_Y23("22/12/2023"),
    /** Dia 25 Diciembre. */
    DIC_25_Y23("25/12/2023"),
    /** Dia 26 Diciembre. */
    DIC_26_Y23("26/12/2023"),
    /** Dia 27 Diciembre. */
    DIC_27_Y23("27/12/2023"),
    /** Dia 28 Diciembre. */
    DIC_28_Y23("28/12/2023"),
    /** Dia 29 Diciembre. */
    DIC_29_Y23("29/12/2023"),

    /* Dias Inhabiles 2024. */
    /** Dia 01 Enero. */
    JAN_01_Y24("01/01/2024"),
    /** Dia 02 Enero. */
    JAN_02_Y24("02/01/2024"),
    /** Dia 03 Enero. */
    JAN_03_Y24("03/01/2024"),
    /** Dia 04 Enero. */
    JAN_04_Y24("04/01/2024"),
    /** Dia 05 Enero. */
    JAN_05_Y24("05/01/2024");

    /* Dias Inhabiles 2024. */

    /** Clave del dia. */
    // private String dia;
    private String dia;

    /**
     * Constructor.
     * @param dia
     */
    CalendarEnum(String dia) {
        this.dia = dia;
    }

    /**
     * Obtiene el valor de {@code dia}
     * @return {@code dia}
     */
    public String getDia() {
        return dia;
    }

}
