package cat.fortune.rellotge.demo;

import cat.fortune.rellotge.AlarmaEvent;
import cat.fortune.rellotge.AlarmaListener;
import cat.fortune.rellotge.RellotgeDigital;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import javax.swing.*;

/** Formulari consumidor: captura l'esdeveniment i mostra el missatge. */
public class ProvaRellotge extends JFrame implements AlarmaListener {
    private final RellotgeDigital rellotge = new RellotgeDigital();
    private final JCheckBox format24 = new JCheckBox("Format de 24 hores", true);
    private final JCheckBox alarmaActiva = new JCheckBox("Activar alarma");
    private final JSpinner hora = new JSpinner(new SpinnerNumberModel(0, 0, 23, 1));
    private final JSpinner minut = new JSpinner(new SpinnerNumberModel(0, 0, 59, 1));
    private final JTextField missatge = new JTextField("És l'hora de l'alarma!", 26);
    private final JLabel estat = new JLabel("Alarma desactivada.");

    public ProvaRellotge() {
        super("Prova del rellotge digital — Fortune Ihedioha");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        rellotge.addAlarmaListener(this);
        format24.addActionListener(event -> rellotge.setFormat24Hores(format24.isSelected()));

        JPanel configuracio = new JPanel(new GridLayout(0, 2, 12, 12));
        configuracio.setBorder(BorderFactory.createTitledBorder("Configuració de l'alarma"));
        configuracio.add(new JLabel("Estat"));
        configuracio.add(alarmaActiva);
        configuracio.add(new JLabel("Hora (0–23)"));
        configuracio.add(hora);
        configuracio.add(new JLabel("Minut (0–59)"));
        configuracio.add(minut);
        configuracio.add(new JLabel("Missatge"));
        configuracio.add(missatge);

        JButton aplicar = new JButton("Aplicar configuració");
        aplicar.addActionListener(event -> aplicarConfiguracio());
        JButton prova = new JButton("Programar per al pròxim minut");
        prova.addActionListener(event -> {
            LocalTime properMinut = LocalTime.now().plusMinutes(1);
            hora.setValue(properMinut.getHour());
            minut.setValue(properMinut.getMinute());
            alarmaActiva.setSelected(true);
            aplicarConfiguracio();
        });
        JPanel botons = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        botons.add(prova);
        botons.add(aplicar);

        JPanel capcalera = new JPanel(new BorderLayout());
        capcalera.add(rellotge, BorderLayout.CENTER);
        capcalera.add(format24, BorderLayout.SOUTH);
        JPanel peu = new JPanel(new BorderLayout(8, 8));
        peu.add(botons, BorderLayout.NORTH);
        peu.add(estat, BorderLayout.SOUTH);

        JPanel contingut = new JPanel(new BorderLayout(16, 16));
        contingut.setBorder(BorderFactory.createEmptyBorder(18, 18, 18, 18));
        contingut.add(capcalera, BorderLayout.NORTH);
        contingut.add(configuracio, BorderLayout.CENTER);
        contingut.add(peu, BorderLayout.SOUTH);
        setContentPane(contingut);
        getRootPane().setDefaultButton(aplicar);
        pack();
        setMinimumSize(getSize());
        setLocationRelativeTo(null);
    }

    private void aplicarConfiguracio() {
        try {
            // commitEdit també valida els números escrits manualment als spinners.
            hora.commitEdit();
            minut.commitEdit();
            rellotge.setHoraAlarma((Integer) hora.getValue());
            rellotge.setMinutAlarma((Integer) minut.getValue());
            rellotge.setMissatgeAlarma(missatge.getText());
            rellotge.setAlarmaActiva(alarmaActiva.isSelected());
            if (rellotge.isAlarmaActiva()) {
                String programada = String.format("%02d:%02d", rellotge.getHoraAlarma(), rellotge.getMinutAlarma());
                estat.setText("Alarma activa a les " + programada + ".");
            } else {
                estat.setText("Alarma desactivada.");
            }
        } catch (java.text.ParseException | IllegalArgumentException exception) {
            JOptionPane.showMessageDialog(this,
                    "Revisa l'hora (0–23) i el minut (0–59).", "Configuració incorrecta", JOptionPane.ERROR_MESSAGE);
        }
    }

    @Override
    public void alarmaActivada(AlarmaEvent event) {
        String instant = event.getInstant().format(DateTimeFormatter.ofPattern("HH:mm:ss"));
        estat.setText("Esdeveniment rebut a les " + instant + ".");
        JOptionPane.showMessageDialog(this, event.getMissatge(), "Alarma", JOptionPane.INFORMATION_MESSAGE);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new ProvaRellotge().setVisible(true));
    }
}
