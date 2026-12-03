package cat.fortune.rellotge;

import java.awt.Font;
import java.beans.Beans;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.time.Clock;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import java.util.Objects;
import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.SwingConstants;
import javax.swing.Timer;

/** JavaBean visual reutilitzable. Les propietats s'exposen amb accessors públics. */
public class RellotgeDigital extends JLabel {
    private static final long serialVersionUID = 1L;
    private static final DateTimeFormatter FORMAT_24 = DateTimeFormatter.ofPattern("HH:mm:ss");
    private static final DateTimeFormatter FORMAT_12 = DateTimeFormatter.ofPattern("hh:mm:ss a", Locale.ENGLISH);

    private boolean format24Hores = true;
    private boolean alarmaActiva;
    private int horaAlarma;
    private int minutAlarma;
    private String missatgeAlarma = "Ha arribat l'hora de l'alarma.";

    private transient Clock rellotge;
    private transient Timer temporitzador;
    private transient LocalDateTime darrerMinutNotificat;

    /** Constructor públic sense arguments necessari per a la paleta de NetBeans. */
    public RellotgeDigital() {
        this(Clock.systemDefaultZone());
    }

    // Permet comprovar hores concretes sense canviar el rellotge de l'ordinador.
    RellotgeDigital(Clock rellotge) {
        this.rellotge = Objects.requireNonNull(rellotge);
        setHorizontalAlignment(SwingConstants.CENTER);
        setFont(new Font(Font.MONOSPACED, Font.BOLD, 36));
        setBorder(BorderFactory.createEmptyBorder(12, 20, 12, 20));
        mostrarHora(LocalDateTime.now(rellotge));
    }

    public boolean isFormat24Hores() {
        return format24Hores;
    }

    public void setFormat24Hores(boolean format24Hores) {
        boolean anterior = this.format24Hores;
        this.format24Hores = format24Hores;
        mostrarHora(LocalDateTime.now(rellotge));
        firePropertyChange("format24Hores", anterior, format24Hores);
    }

    public boolean isAlarmaActiva() {
        return alarmaActiva;
    }

    public void setAlarmaActiva(boolean alarmaActiva) {
        boolean anterior = this.alarmaActiva;
        this.alarmaActiva = alarmaActiva;
        firePropertyChange("alarmaActiva", anterior, alarmaActiva);
    }

    public int getHoraAlarma() {
        return horaAlarma;
    }

    public void setHoraAlarma(int horaAlarma) {
        if (horaAlarma < 0 || horaAlarma > 23) {
            throw new IllegalArgumentException("L'hora de l'alarma ha d'estar entre 0 i 23.");
        }
        int anterior = this.horaAlarma;
        this.horaAlarma = horaAlarma;
        firePropertyChange("horaAlarma", anterior, horaAlarma);
    }

    public int getMinutAlarma() {
        return minutAlarma;
    }

    public void setMinutAlarma(int minutAlarma) {
        if (minutAlarma < 0 || minutAlarma > 59) {
            throw new IllegalArgumentException("El minut de l'alarma ha d'estar entre 0 i 59.");
        }
        int anterior = this.minutAlarma;
        this.minutAlarma = minutAlarma;
        firePropertyChange("minutAlarma", anterior, minutAlarma);
    }

    public String getMissatgeAlarma() {
        return missatgeAlarma;
    }

    public void setMissatgeAlarma(String missatgeAlarma) {
        if (missatgeAlarma == null) {
            throw new IllegalArgumentException("El missatge de l'alarma no pot ser nul.");
        }
        String anterior = this.missatgeAlarma;
        this.missatgeAlarma = missatgeAlarma;
        firePropertyChange("missatgeAlarma", anterior, missatgeAlarma);
    }

    public void addAlarmaListener(AlarmaListener listener) {
        listenerList.add(AlarmaListener.class, listener);
    }

    public void removeAlarmaListener(AlarmaListener listener) {
        listenerList.remove(AlarmaListener.class, listener);
    }

    public AlarmaListener[] getAlarmaListeners() {
        return listenerList.getListeners(AlarmaListener.class);
    }

    @Override
    public void addNotify() {
        super.addNotify();
        if (!Beans.isDesignTime()) {
            if (temporitzador == null) {
                temporitzador = new Timer(1000, event -> actualitzarHora());
                temporitzador.setInitialDelay(0);
            }
            temporitzador.start();
        }
    }

    @Override
    public void removeNotify() {
        if (temporitzador != null) {
            temporitzador.stop();
        }
        super.removeNotify();
    }

    private void mostrarHora(LocalDateTime ara) {
        setText(ara.format(format24Hores ? FORMAT_24 : FORMAT_12));
    }

    // El Timer de Swing executa aquest mètode al fil d'esdeveniments de la interfície.
    void actualitzarHora() {
        LocalDateTime ara = LocalDateTime.now(rellotge);
        mostrarHora(ara);
        LocalDateTime minutActual = ara.truncatedTo(ChronoUnit.MINUTES);
        if (alarmaActiva && ara.getHour() == horaAlarma && ara.getMinute() == minutAlarma
                && !minutActual.equals(darrerMinutNotificat)) {
            // Es marca abans de notificar per evitar repeticions amb diàlegs modals.
            darrerMinutNotificat = minutActual;
            AlarmaEvent event = new AlarmaEvent(this, missatgeAlarma, ara);
            for (AlarmaListener listener : getAlarmaListeners()) {
                listener.alarmaActivada(event);
            }
        }
    }

    private void readObject(ObjectInputStream entrada) throws IOException, ClassNotFoundException {
        entrada.defaultReadObject();
        rellotge = Clock.systemDefaultZone();
    }
}
