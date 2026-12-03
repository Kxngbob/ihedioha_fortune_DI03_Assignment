package cat.fortune.rellotge;

import java.time.LocalDateTime;
import java.util.EventObject;

/** Esdeveniment que informa de l'hora i del missatge de l'alarma. */
public class AlarmaEvent extends EventObject {
    private static final long serialVersionUID = 1L;
    private final String missatge;
    private final LocalDateTime instant;

    public AlarmaEvent(Object origen, String missatge, LocalDateTime instant) {
        super(origen);
        this.missatge = missatge;
        this.instant = instant;
    }

    public String getMissatge() {
        return missatge;
    }

    public LocalDateTime getInstant() {
        return instant;
    }
}
