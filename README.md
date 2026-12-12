# Bedrock Animations (Fabric, Minecraft Java 1.21.11)

Client-Mod, die Teile des Kampf- und Item-Verhaltens der Bedrock Edition in Java nachbildet.
Per Keybind (Standard: **B**, frei belegbar unter Optionen > Steuerung > Tastenbelegung) öffnet sich ein Menü
mit AN/AUS-Schalter. Die Einstellung steht in `config/bedrockanimations.json` und bleibt nach Neustarts erhalten.
Änderungen wirken sofort, ohne Neustart.

## Installation

Voraussetzungen: Minecraft Java 1.21.11, Fabric Loader >= 0.18.1, Fabric API für 1.21.11.

1. Fabric Loader für 1.21.11 installieren (https://fabricmc.net/use/installer/).
2. Fabric API (`0.141.x+1.21.11`) in den `mods`-Ordner legen.
3. `bedrock-animations-1.0.0.jar` ebenfalls in den `mods`-Ordner legen und Minecraft starten.

## Jar bauen

**Variante A, ohne lokale Entwicklungsumgebung (GitHub Actions):**
Projekt in ein GitHub-Repo pushen. Der Workflow `.github/workflows/build.yml` baut die Jar. Sie liegt danach
im Tab *Actions* beim letzten Lauf unter *Artifacts* (`bedrock-animations-jar`).

**Variante B, lokal:** JDK 21 und Gradle 9.x installieren, dann im Projektordner `gradle build` ausführen.
Die Jar liegt in `build/libs/` (die Datei ohne `-sources`).

## Was nachgebildet wird

| Funktion | AN | Technik |
|---|---|---|
| Schlagkurve in Ego-Perspektive | früherer Ausschlag, längeres Zurückschwingen (Näherung) | Mixin auf `HeldItemRenderer.renderFirstPersonItem` |
| Kein Item-Absenken nach Schlägen | Item bleibt oben (kein Cooldown-Dip) | Mixin auf `PlayerEntity.getAttackCooldownProgress`, nur lokaler Client-Spieler |
| Kein Cooldown-Indikator am Fadenkreuz | ausgeblendet (wie Bedrock) | gleicher Mixin |
| Kein erneutes "Hochfahren" bei Komponentenänderung (z. B. Haltbarkeit) | Item bleibt stehen | Mixin auf `HeldItemRenderer.shouldSkipHandAnimationOnSwap` |
| Item-Pose (Position, Neigung, Größe) | per Regler einstellbar, spiegelt sich für Links-/Rechtshänder | Mixin auf `HeldItemRenderer.applyEquipOffset` |
| Seitlicher Schwungbogen Richtung Bildmitte | per Regler einstellbar | Mixin auf `HeldItemRenderer.applySwingOffset` |

## Menü

Taste **B** öffnet das Menü mit zwei Seiten: *Funktionen* (Hauptschalter AN/AUS und jede Funktion einzeln)
und *Pose & Schwung* (Regler, Vorgaben "Standard" und "Java-Werte"). Zusätzlich gibt es unter Steuerung eine
unbelegte Taste *Schnell an/aus*, die den Hauptschalter umlegt und den Zustand in der Actionbar anzeigt.

Bei AUS laufen alle Mixins direkt in den Originalcode, das Verhalten ist identisch zu Java.

## Einschränkungen (ehrlich)

- **Nicht kompiliert/getestet:** Diese Mod wurde ohne Zugriff auf die Fabric-Maven-Repos geschrieben. Namen und
  Signaturen stammen aus der Yarn-1.21.11-Dokumentation, ein Testlauf im Spiel stand aus. Beim ersten Build kann
  eine kleine Anpassung nötig sein. `defaultRequire: 1` sorgt dafür, dass ein fehlgeschlagener Mixin laut
  fehlschlägt statt still nichts zu tun.
- **Bedrock-Schlagkurve ist eine Näherung.** Die exakten Bedrock-Werte sind nicht öffentlich. Der Faktor
  `BedrockSwing.SNAP` lässt sich anpassen (1.0 = Java-Original).
- **Kein Server-Verhalten:** Der Angriffs-Cooldown wirkt in Java serverseitig auf den Schaden. Das kann ein
  Client-Mod nicht ändern; Spam-Klicken macht auf Java-Servern weiterhin weniger Schaden. Auch Blocken, Crits
  und Reichweite bleiben Java-Logik.
- **Nicht enthalten:** Third-Person-Armbewegung, Bedrock-spezifische Nutz-Animationen (Essen, Bogen, Schild),
  Touch-/Controller-Steuerung. Sie erfordern Eingriffe in Player-Modell und Rendering-Pipeline, die in 1.21.11
  stark umgebaut wurden (Render-State und Command-Queue).
- Mappings: Yarn 1.21.11+build.6 (die letzte Version mit Yarn). Für 26.1 und neuer muss auf Mojang-Mappings
  migriert werden.
