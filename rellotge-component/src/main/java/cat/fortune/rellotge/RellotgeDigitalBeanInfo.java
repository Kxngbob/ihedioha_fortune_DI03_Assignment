package cat.fortune.rellotge;

import java.beans.BeanDescriptor;
import java.beans.EventSetDescriptor;
import java.beans.IntrospectionException;
import java.beans.PropertyDescriptor;
import java.beans.SimpleBeanInfo;

/** Noms i descripcions que NetBeans mostra al panell de propietats. */
public class RellotgeDigitalBeanInfo extends SimpleBeanInfo {
    @Override
    public BeanDescriptor getBeanDescriptor() {
        BeanDescriptor descriptor = new BeanDescriptor(RellotgeDigital.class);
        descriptor.setDisplayName("Rellotge digital");
        descriptor.setShortDescription("Rellotge de 12/24 hores amb alarma i esdeveniments.");
        return descriptor;
    }

    @Override
    public PropertyDescriptor[] getPropertyDescriptors() {
        try {
            return new PropertyDescriptor[]{
                propietat("format24Hores", "Format de 24 hores", "Activa el format de 24 hores; desactivat mostra 12 hores amb AM/PM."),
                propietat("alarmaActiva", "Alarma activa", "Activa o desactiva l'alarma."),
                propietat("horaAlarma", "Hora de l'alarma", "Hora entre 0 i 23, també en el format visual de 12 hores."),
                propietat("minutAlarma", "Minut de l'alarma", "Minut entre 0 i 59."),
                propietat("missatgeAlarma", "Missatge de l'alarma", "Text que rebrà el formulari quan es generi l'esdeveniment.")
            };
        } catch (IntrospectionException exception) {
            throw new IllegalStateException("No s'han pogut definir les propietats del component.", exception);
        }
    }

    private PropertyDescriptor propietat(String nom, String titol, String descripcio)
            throws IntrospectionException {
        PropertyDescriptor descriptor = new PropertyDescriptor(nom, RellotgeDigital.class);
        descriptor.setDisplayName(titol);
        descriptor.setShortDescription(descripcio);
        descriptor.setBound(true);
        descriptor.setPreferred(true);
        return descriptor;
    }

    @Override
    public EventSetDescriptor[] getEventSetDescriptors() {
        try {
            return new EventSetDescriptor[]{new EventSetDescriptor(
                    RellotgeDigital.class, "alarma", AlarmaListener.class,
                    new String[]{"alarmaActivada"}, "addAlarmaListener", "removeAlarmaListener")};
        } catch (IntrospectionException exception) {
            throw new IllegalStateException("No s'ha pogut definir l'esdeveniment de l'alarma.", exception);
        }
    }
}
