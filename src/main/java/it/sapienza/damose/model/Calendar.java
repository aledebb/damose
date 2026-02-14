package it.sapienza.damose.model;
import java.time.LocalDate;
/**
 * Classe rappresentante entità calendario
 */
public class Calendar {
    private final String serviceId;
    private final LocalDate date;
    private final int exception;  // 1 = servizio aggiunto, 2 = servizio rimosso
    /**
     *
     * @param serviceId
     * @param date
     * @param exception
     */
    public Calendar(String serviceId, LocalDate date, int exception) {
        this.serviceId = serviceId;
        this.date = date;
        this.exception = exception;
    }
    /**
     *
     * @return
     */
    public String getServiceId() {return serviceId;}
    /**
     *
     * @return
     */
    public LocalDate getDate() {return date;}
    /**
     *
     * @return
     */
    public int getException() {return exception;}
}

