package cat.fortune.rellotge;

import java.util.EventListener;

/** Contracte que implementa el formulari que vol rebre l'alarma. */
@FunctionalInterface
public interface AlarmaListener extends EventListener {
    void alarmaActivada(AlarmaEvent event);
}
