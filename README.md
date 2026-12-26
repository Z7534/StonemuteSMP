# 🔇 StonemuteSMP – LiteBans <-> SimpleVoiceChat Mute-Sync (Folia 26.2)

Willkommen in der offiziellen Dokumentation für **StonemuteSMP** (Version 1.3.0).  
StonemuteSMP ist die vollständig **Folia-26.2-native** Edition von Stonemute (Java 25, `folia-supported: true`) zur Synchronisation von LiteBans-Mutes mit SimpleVoiceChat.

---

## 📑 Inhaltsverzeichnis
1. [Übersicht & Funktionsweise](#-übersicht--funktionsweise)
2. [Befehle & Berechtigungen](#1-befehle--berechtigungen)
3. [Konfiguration](#2-konfiguration)
4. [Folia-26.2-Architektur](#3-folia-262-architektur)
5. [Kompilierung & Entwicklung](#4-kompilierung--entwicklung)
6. [Changelog v1.0.0](#5-changelog-v100)
7. [Changelog v1.1.0](#6-changelog-v110)
8. [Changelog v1.1.1](#7-changelog-v111)
9. [Changelog v1.1.2](#changelog-v112)
10. [Changelog v1.2.0](#changelog-v120)
11. [Changelog v1.3.0](#changelog-v130)

---

## 🧩 Übersicht & Funktionsweise

* **Automatischer Voice-Mute:** Sobald ein Spieler über **LiteBans** gemutet wird, blockiert StonemuteSMP sofort eingehende Mikrofon-Pakete im **SimpleVoiceChat** (`MicrophonePacketEvent`).
* **Kein Lag im Voice-Thread:** Der Voicechat-Thread liest ausschließlich aus einem Thread-sicheren In-Memory-Cache (`ConcurrentHashMap`) und führt niemals Datenbankabfragen aus.
* **Echtzeit- & Intervall-Sync:** Reagiert sofort auf LiteBans-Events (`entryAdded`/`entryRemoved`) und synchronisiert zusätzlich periodisch (auch für netzwerkweite Mutes anderer Server).
* **LuckPerms-Bypass:** Optionaler Bypass über `stonemute.bypass`.

---

## 1. Befehle & Berechtigungen

| Befehl | Beschreibung | Berechtigung |
| :--- | :--- | :--- |
| `/stonemute` | Zeigt Plugin-Version und Hilfe an | `stonemute.admin` |
| `/stonemute reload` | Lädt `config.yml` neu und aktualisiert den Mute-Cache | `stonemute.admin` |

* `stonemute.admin` (Standard: `op`) – Zugriff auf `/stonemute reload`.
* `stonemute.bypass` (Standard: `false`) – Erlaubt Sprechen im VoiceChat trotz aktivem LiteBans-Mute.

---

## 2. Konfiguration

*Konfigurationsdatei:* `plugins/StonemuteSMP/config.yml`  
Abhängigkeiten: `depend: [voicechat, LiteBans]`, `softdepend: [LuckPerms]`.

---

## 3. Folia-26.2-Architektur

* Periodischer Mute-Refresh über `Bukkit.getGlobalRegionScheduler().runAtFixedRate(...)`.
* LiteBans-Datenbankabfragen asynchron über `Bukkit.getAsyncScheduler().runNow(...)`.
* ActionBar-Hinweise an gemutete Spieler über den spielereigenen `player.getScheduler().execute(...)`.

---

## 4. Kompilierung & Entwicklung

```powershell
$env:JAVA_HOME = "C:\Program Files\Java\jdk-25.0.3"
.\gradlew.bat build --no-daemon
```
Die fertige JAR liegt unter `build/libs/StonemuteSMP-1.1.2.jar`.

---

## 5. Changelog v1.0.0

### 🚀 Folia-26.2-Migration (aus Stonemute portiert)
* **Vollständige Folia-26.2-Portierung:** Alle `BukkitScheduler`-Aufrufe in `MuteService`, `LiteBansHook` und `VoiceChatHook` auf `GlobalRegionScheduler`, `AsyncScheduler` und `EntityScheduler` umgestellt (`folia-supported: true`).
* **SmallCaps-Ausgaben:** Alle Command- und ActionBar-Nachrichten einheitlich auf Deutsch in SmallCaps.

---

## 6. Changelog v1.1.0

### 🔄 Automatisches Config-Update & GitHub-Update-Checker
* **Versionierung:** Plugin auf Version `1.1.0` (`+0.1.0` Minor) angehoben.
* **Automatisches Config-Update (`ConfigUtil.loadAndSync`):** Fehlende Optionen in `config.yml` werden bei Start & `/stonemute reload` automatisch aus dem JAR ergänzt, ohne bestehende Einstellungen zu überschreiben.
* **Folia-nativer GitHub-Update-Checker:** Prüft beim Start über `AsyncScheduler` auf neue Releases (`Z7534/StonemuteSMP`) und informiert Admins (`stonemute.admin`) beim Join.

---

## 7. Changelog v1.1.1

### 🧹 Memory-Leak- & Folia-Thread-Safety-Fixes
* **Versionierung:** Plugin auf Version `1.1.1` (`+0.0.1` Patch) angehoben.
* **Offline-Guard & Task-Sync (`MuteService`):** Verhindert das Wiedereinfügen ausgeloggter Spieler in `muted`; `start`/`updateSettings`/`shutdown` synchronisiert.
* **`HttpClient`-Cleanup:** `GitHubUpdateChecker` schließt `HttpClient` per `try-with-resources`.

---

## Changelog v1.1.2

* **Versionierung:** Patch-Update auf `1.1.2`.
* **Build-Fix:** Die Version in der `plugin.yml` wurde nicht neu erzeugt, daher zeigte `/pl` eine alte Version. `processResources` registriert Version und Beschreibung nun als Task-Inputs.

---

## Changelog v1.2.0

### 🔔 Live GitHub-Release-Update-Benachrichtigung im Chat (Folia 26.2)
* **Versionierung:** Plugin auf Version `1.2.0` (`+0.1.0` Minor) angehoben.
* **Live-Update-Checker (`GitHubUpdateChecker`):**
  * Prüft im laufenden Betrieb alle 5 Minuten über den Folia `AsyncScheduler` mit HTTP-`ETag`/`If-None-Match` (`304 Not Modified`) auf neue GitHub Releases.
  * Informiert alle aktuell online befindlichen Admins (OP oder `stonemute.admin`) sofort per `GlobalRegionScheduler` + `EntityScheduler` mit klickbarer SmallCaps-Nachricht, einheitlichem `»`-Prefix & Hover-URL (1× pro neuer Version, Join-Hinweis bleibt zusätzlich aktiv).

---

## Changelog v1.3.0

### ⏱️ Restdauer & Grund im Voice-Mute + Reload- & Performance-Fixes (Folia 26.2)
* **Versionierung:** Plugin auf Version `1.3.0` (`+0.1.0` Minor) angehoben.
* **Restdauer & Grund in Voice-Mute-Nachricht (`MuteService`, `StonemuteConfig`, `VoiceChatHook`):**
  * LiteBans-Abfragen cachen nun einen `MuteInfo`-Record (`reason`, `untilMillis`) statt nur eines `boolean` (inkl. sofortiger Ablaufprüfung im Cache).
  * Neue MiniMessage-Platzhalter `<reason>` und `<duration>` (schön formatiert auf Deutsch in SmallCaps, z. B. `2ᴛ 4ꜱᴛᴅ 15ᴍɪɴ`, `35ꜱᴇᴋ` oder `ᴘᴇʀᴍᴀɴᴇɴᴛ`) in `messages.muted-actionbar` (sicher via `Placeholder.unparsed`).
* **Reload-Bug behoben (`VoiceChatHook`, `LuckPermsHook`):** Greifen nun live auf die aktuelle `StonemuteConfig` (`plugin.getSettings()`) zu und nutzen vor-gecachte MiniMessage-`Component`s.
* **LiteBans N-Query-Storm behoben (`LiteBansHook`):** `entryAdded`/`entryRemoved` aktualisiert gezielt nur den betroffenen Spieler (`entry.getUuid()`) bzw. bei IP-Mutes nur Online-Spieler mit derselben IP statt `refreshAll()`.
