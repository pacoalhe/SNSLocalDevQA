package mx.ift.sns.negocio.cidn.devolucion;

import java.text.ParseException;

public interface IJobFinalizaDevolucionService {

    /** Fecha de ejecucion del cron. */
    boolean isDiaHabilEjecucionCron() throws ParseException;

    /** Liberaciones pendientes a configurar. */
    void terminaLiberacionesPendientes();

}
