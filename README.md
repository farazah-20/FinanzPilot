# FinanzPilot 💰

Personal Finance Tracker App für Android – gebaut mit Kotlin, Jetpack Compose, Room, Hilt & Material 3.

## Features

- 📊 **Dashboard** – Übersicht über Kontostand, letzte Transaktionen, monatliche Zusammenfassung
- 💳 **Transaktionen** – Einnahmen & Ausgaben verwalten mit Suche und Filter
- 📈 **Statistiken** – Donut- und Balkendiagramme für Ausgabenanalyse
- 💰 **Budgets** – Monatliche Budgets pro Kategorie mit Fortschrittsanzeige
- 🏦 **Konten** – Mehrere Konten verwalten (Bargeld, Bank, Kreditkarte)
- 🔄 **Auto-Sync** – Automatischer Bank-Import via Open Banking (PSD2/GoCardless)
- 🏷️ **Auto-Kategorisierung** – 100+ deutsche Händler werden automatisch erkannt
- 📅 **Wiederkehrende Buchungen** – Automatisches Booking am Fälligkeitstag
- 🔔 **Budget-Warnungen** – Push-Benachrichtigungen bei 80% und 100%
- 📄 **CSV-Import** – Sparkasse, DKB, ING, Commerzbank Exporte einlesen
- 🌙 **Dark Mode** – Material 3 Design mit dynamischer Farbpalette

## Tech Stack

| Technologie | Verwendung |
|------------|------------|
| Kotlin | Sprache |
| Jetpack Compose | UI |
| Room | Lokale Datenbank |
| Hilt | Dependency Injection |
| Retrofit + OkHttp | Netzwerk (Banking API) |
| WorkManager | Hintergrund-Jobs |
| Material 3 | Design System |
| DataStore | Einstellungen |

## Setup

1. Projekt in Android Studio öffnen
2. Gradle Sync durchführen
3. Auf Emulator oder Gerät (min. API 26) ausführen

## Lizenz

MIT
