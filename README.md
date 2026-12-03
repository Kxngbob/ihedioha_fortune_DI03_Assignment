# Rellotge digital amb alarma

**Alumne:** Fortune Ihedioha  
**Nom provisional:** ihedioha_fortune_DI03_Assignment

El número DI03 s'ha pres de l'exemple de l'enunciat. Cal substituir-lo si la unitat real és una altra. Només s'ha proporcionat el llinatge Ihedioha.

## Requisits i estructura

JDK 17 o superior, NetBeans amb suport Maven. Sense biblioteques externes en temps d'execució. JUnit només s'utilitza per executar les proves.

- `rellotge-component` genera la biblioteca reutilitzable.
- `rellotge-demo` és un projecte independent que utilitza la biblioteca.
- `dist/rellotge-component-1.0.jar` es pot importar a qualsevol formulari Swing.
- `dist/rellotge-demo-1.0.jar` executa el formulari de prova si els dos JAR es mantenen junts.

## Obrir i executar a NetBeans

1. Extraieu tot el ZIP. File > Open Project i seleccioneu la carpeta principal que conté `pom.xml`.
2. Obriu els dos mòduls si no apareixen automàticament.
3. Feu Clean and Build al projecte pare per compilar, executar les proves i instal·lar la biblioteca al repositori Maven local.
4. Executeu el mòdul `rellotge-demo`. Classe principal `cat.fortune.rellotge.demo.ProvaRellotge`.

Amb Maven des d'un terminal, a la carpeta principal:

```sh
mvn clean install
mvn -f rellotge-demo/pom.xml exec:java
```

També es pot executar el JAR preparat amb Java:

```sh
java -jar dist/rellotge-demo-1.0.jar
```

## Importar el component a un altre projecte de prova

**Amb el dissenyador de NetBeans:**

1. Creeu un JFrame Form en el vostre projecte Swing.
2. Afegiu `dist/rellotge-component-1.0.jar` a les dependències del projecte. En projectes Ant, Libraries > Add JAR/Folder. En Maven, podeu instal·lar la biblioteca fent `mvn install` en aquest projecte i afegir la dependència indicada més avall.
3. Tools > Palette > Swing/AWT Components > Add from JAR. Seleccioneu el JAR del component.
4. Seleccioneu `cat.fortune.rellotge.RellotgeDigital` i una categoria de la paleta.
5. Arrossegueu el component al formulari. Les cinc propietats es mostren a Properties. L'esdeveniment `alarmaActivada` apareix a Events > alarma.
6. Configureu l'hora entre 0 i 23 i el minut entre 0 i 59. Configureu el missatge i activeu l'alarma.

Dependència Maven del projecte consumidor després d'instal·lar la biblioteca:

```xml
<dependency>
    <groupId>cat.fortune</groupId>
    <artifactId>rellotge-component</artifactId>
    <version>1.0</version>
</dependency>
```

**Ús directe des de Java** dins del fil d'esdeveniments de Swing:

```java
RellotgeDigital rellotge = new RellotgeDigital();
rellotge.setFormat24Hores(false);
rellotge.setHoraAlarma(14);
rellotge.setMinutAlarma(30);
rellotge.setMissatgeAlarma("Recordatori");
rellotge.addAlarmaListener(event ->
    JOptionPane.showMessageDialog(null, event.getMissatge()));
rellotge.setAlarmaActiva(true);
panel.add(rellotge);
```

Imports del fragment: `cat.fortune.rellotge.RellotgeDigital` i `javax.swing.JOptionPane`.

## Propietats i funcionament

| Propietat | Tipus | Accessors públics |
| --- | --- | --- |
| format24Hores | boolean | isFormat24Hores / setFormat24Hores |
| alarmaActiva | boolean | isAlarmaActiva / setAlarmaActiva |
| horaAlarma | int | getHoraAlarma / setHoraAlarma |
| minutAlarma | int | getMinutAlarma / setMinutAlarma |
| missatgeAlarma | String | getMissatgeAlarma / setMissatgeAlarma |

Les propietats JavaBean són públiques a través dels getters i setters. Els camps interns són privats per conservar la validació. BeanInfo permet descobrir les propietats i l'esdeveniment al dissenyador.

Un Timer de Swing actualitza l'hora cada 1000 ms, sense bloquejar la interfície. Comença en afegir el component a una interfície i s'atura en retirar-lo. El dissenyador mostra l'hora sense executar l'alarma.

El format de 12 hores mostra AM/PM. L'hora de configuració de l'alarma sempre utilitza 0–23 per evitar ambigüitats. L'alarma genera un `AlarmaEvent`, que hereta d'EventObject. El formulari implementa `AlarmaListener` i mostra el missatge amb JOptionPane. El component es limita a generar l'esdeveniment i permet que qualsevol consumidor decideixi com presentar-lo.

Es genera un únic esdeveniment per minut coincident, evitant 60 avisos repetits. Si es manté activa, l'alarma es repeteix cada dia. Si s'activa durant el mateix minut programat, sona en la següent actualització. L'aplicació ha d'estar oberta per comprovar l'alarma.

## Demostració ràpida

1. Obriu el formulari i comproveu que els segons avancen.
2. Desmarqueu Format de 24 hores: apareix AM/PM.
3. Escriviu un missatge i premeu Programar per al pròxim minut.
4. Espereu al canvi de minut. Apareix el missatge i l'estat confirma la recepció de l'esdeveniment.
5. Tanqueu el missatge. No es repeteix durant el mateix minut.
6. Desmarqueu Activar alarma i premeu Aplicar configuració per desactivar-la.

## Relació amb els criteris

| Criteri | Implementació |
| --- | --- |
| Component, 1 punt | RellotgeDigital extends JLabel, constructor públic sense arguments |
| Propietats i accessors, 2 punts | Cinc propietats, getters/setters i BeanInfo |
| EventObject, 1 punt | AlarmaEvent |
| Actualització cada segon, 2 punts | javax.swing.Timer amb interval de 1000 ms |
| Generació de l'alarma, 2 punts | Comprovació d'hora i minut i notificació als listeners |
| Formulari de prova, 1 punt | ProvaRellotge, canvi de format i configuració d'alarma |
| Captura i missatge, 1 punt | ProvaRellotge implements AlarmaListener i JOptionPane |

## Lliurament a GitHub

L'enunciat demana un enllaç de GitHub. Publiqueu tota aquesta carpeta en un repositori i entregueu-ne l'URL. Incloeu els dos mòduls, els POM, el README i dist. Les carpetes target són generades i queden excloses de Git. Aquest paquet no crea cap repositori ni cap historial de commits.

## Verificació de la versió lliurada

`mvn clean install` completat amb èxit amb JDK 21, generant bytecode Java 17. Les 7 proves JUnit han passat, sense errors ni fallades. Comproven formats i segons, esdeveniments únics per minut i repetició diària, listeners, validació, introspecció JavaBean, serialització i cicle de vida del temporitzador. La importació visual a la paleta i l’obertura del formulari dins de NetBeans s’han de comprovar a l’ordinador de l’alumne.
