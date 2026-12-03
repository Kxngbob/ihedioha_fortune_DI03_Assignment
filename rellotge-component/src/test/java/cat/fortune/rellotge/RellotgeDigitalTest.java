package cat.fortune.rellotge;

import java.beans.Introspector;
import java.io.*;
import java.time.*;
import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;
import javax.swing.SwingUtilities;
import javax.swing.Timer;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class RellotgeDigitalTest {
    static class RellotgeProva extends Clock {
        private Instant instant = Instant.parse("2026-12-01T13:05:00Z");
        public ZoneId getZone() { return ZoneOffset.UTC; }
        public Clock withZone(ZoneId zone) { return Clock.fixed(instant, zone); }
        public Instant instant() { return instant; }
        void fixar(String text) { instant = Instant.parse(text); }
    }

    @Test
    void formatsIActualitzacioDelsSegons() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            RellotgeProva temps = new RellotgeProva();
            RellotgeDigital bean = new RellotgeDigital(temps);
            assertEquals("13:05:00", bean.getText());
            bean.setFormat24Hores(false);
            assertEquals("01:05:00 PM", bean.getText());
            temps.fixar("2026-12-01T00:00:01Z");
            bean.actualitzarHora();
            assertEquals("12:00:01 AM", bean.getText());
            bean.setFormat24Hores(true);
            assertEquals("00:00:01", bean.getText());
        });
    }

    @Test
    void alarmaUnCopPerMinutAmbMissatgeIOrigen() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            RellotgeProva temps = new RellotgeProva();
            RellotgeDigital bean = new RellotgeDigital(temps);
            bean.setHoraAlarma(13);
            bean.setMinutAlarma(5);
            bean.setMissatgeAlarma("Prova");
            List<AlarmaEvent> rebuts = new ArrayList<>();
            bean.addAlarmaListener(rebuts::add);
            bean.actualitzarHora();
            assertTrue(rebuts.isEmpty());
            bean.setAlarmaActiva(true);
            bean.actualitzarHora();
            temps.fixar("2026-12-01T13:05:01Z");
            bean.actualitzarHora();
            bean.setFormat24Hores(false);
            bean.actualitzarHora();
            assertEquals(1, rebuts.size());
            assertSame(bean, rebuts.get(0).getSource());
            assertEquals("Prova", rebuts.get(0).getMissatge());
            temps.fixar("2026-12-02T13:05:00Z");
            bean.actualitzarHora();
            assertEquals(2, rebuts.size());
        });
    }

    @Test
    void escoltadorsEsPodenEliminarIMultiplicar() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            RellotgeProva temps = new RellotgeProva();
            RellotgeDigital bean = new RellotgeDigital(temps);
            AtomicInteger primer = new AtomicInteger(), segon = new AtomicInteger();
            AlarmaListener listener = e -> primer.incrementAndGet();
            bean.addAlarmaListener(listener);
            bean.addAlarmaListener(e -> segon.incrementAndGet());
            bean.removeAlarmaListener(listener);
            bean.setHoraAlarma(13); bean.setMinutAlarma(5); bean.setAlarmaActiva(true);
            bean.actualitzarHora();
            assertEquals(0, primer.get()); assertEquals(1, segon.get());
        });
    }

    @Test
    void propietatsValidadesSenseModificarValorAnterior() {
        RellotgeDigital bean = new RellotgeDigital();
        bean.setHoraAlarma(23); bean.setMinutAlarma(59);
        assertThrows(IllegalArgumentException.class, () -> bean.setHoraAlarma(24));
        assertThrows(IllegalArgumentException.class, () -> bean.setHoraAlarma(-1));
        assertThrows(IllegalArgumentException.class, () -> bean.setMinutAlarma(60));
        assertThrows(IllegalArgumentException.class, () -> bean.setMinutAlarma(-1));
        assertThrows(IllegalArgumentException.class, () -> bean.setMissatgeAlarma(null));
        assertEquals(23, bean.getHoraAlarma()); assertEquals(59, bean.getMinutAlarma());
    }

    @Test
    void netBeansDescobreixCincPropietatsIEvent() throws Exception {
        var info = Introspector.getBeanInfo(RellotgeDigital.class);
        Map<String, Class<?>> esperades = Map.of("format24Hores", boolean.class, "alarmaActiva", boolean.class,
                "horaAlarma", int.class, "minutAlarma", int.class, "missatgeAlarma", String.class);
        for (var propietat : info.getPropertyDescriptors()) {
            assertEquals(esperades.get(propietat.getName()), propietat.getPropertyType());
            assertNotNull(propietat.getReadMethod()); assertNotNull(propietat.getWriteMethod());
        }
        assertEquals(5, info.getPropertyDescriptors().length);
        assertEquals("alarma", info.getEventSetDescriptors()[0].getName());
        assertEquals("alarmaActivada", info.getEventSetDescriptors()[0].getListenerMethods()[0].getName());
        assertNotNull(RellotgeDigital.class.getConstructor());
    }

    @Test
    void serialitzacioConservaConfiguracio() throws Exception {
        RellotgeDigital bean = new RellotgeDigital();
        bean.setFormat24Hores(false); bean.setHoraAlarma(8); bean.setMinutAlarma(30);
        bean.setMissatgeAlarma("Bon dia"); bean.setAlarmaActiva(true);
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        try (ObjectOutputStream sortida = new ObjectOutputStream(bytes)) { sortida.writeObject(bean); }
        RellotgeDigital copia;
        try (ObjectInputStream entrada = new ObjectInputStream(new ByteArrayInputStream(bytes.toByteArray()))) {
            copia = (RellotgeDigital) entrada.readObject();
        }
        assertFalse(copia.isFormat24Hores()); assertTrue(copia.isAlarmaActiva());
        assertEquals(8, copia.getHoraAlarma()); assertEquals(30, copia.getMinutAlarma());
        assertEquals("Bon dia", copia.getMissatgeAlarma());
        assertDoesNotThrow(copia::actualitzarHora);
    }

    @Test
    void temporitzadorTeIntervalDunSegonISaturaEnRetirarComponent() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            RellotgeDigital bean = new RellotgeDigital();
            bean.addNotify();
            try {
                var camp = RellotgeDigital.class.getDeclaredField("temporitzador"); camp.setAccessible(true);
                Timer timer = (Timer) camp.get(bean);
                assertEquals(1000, timer.getDelay()); assertTrue(timer.isRunning());
                bean.removeNotify(); assertFalse(timer.isRunning());
                bean.addNotify(); assertSame(timer, camp.get(bean)); assertTrue(timer.isRunning());
            } catch (ReflectiveOperationException ex) { throw new AssertionError(ex); }
            finally { bean.removeNotify(); }
        });
    }
}
