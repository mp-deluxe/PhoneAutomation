# PhoneAutomation

Kleine Android-App: Beginnt das Handy kabellos zu laden, wartet sie 5 Sekunden und
verbindet dann ein ausgewähltes, bereits gekoppeltes Bluetooth-Gerät.

## Aufs Handy bringen

1. In Android Studio **File > New > Project from Version Control** wählen und dieses Repo klonen.
2. Fehlende SDK-Teile installieren lassen, wenn Android Studio danach fragt.
3. Am Handy unter **Einstellungen > Über das Telefon** siebenmal auf **Build-Nummer** tippen,
   dann unter **System > Entwickleroptionen** das **USB-Debugging** einschalten.
4. Handy per USB anschließen und in Android Studio auf **Run** klicken.

## Einrichten

1. Berechtigungen erlauben und das Zielgerät antippen.
2. Mit **Jetzt verbinden (Test)** prüfen, ob die Verbindung klappt.
3. Den Schalter oben einschalten. Das Handy darf dabei nicht schon auf der Ladeschale liegen,
   denn ausgelöst wird nur beim Auflegen.

## Gut zu wissen

- Android stellt Lademeldungen nur laufenden Apps zu. Deshalb läuft ein Dienst mit einer
  dauerhaften, stummen Benachrichtigung. Nach einem Neustart startet er von selbst.
- Zum Verbinden nutzt die App die versteckte Funktion `BluetoothA2dp.connect`. Eine
  öffentliche gibt es nicht, ein künftiges Android-Update könnte sie also sperren.
- Das Zielgerät muss Medienton (A2DP) unterstützen.
- Apps dürfen Bluetooth nicht selbst einschalten, es muss an sein.
