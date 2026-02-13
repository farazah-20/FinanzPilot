package com.finanzpilot.app.ui.screens.settings

import android.widget.Toast
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

@Composable
fun SettingsScreen(
    isDarkTheme: Boolean,
    onToggleTheme: () -> Unit,
    onNavigateToAccounts: () -> Unit,
    onNavigateToBankConnection: () -> Unit = {}
) {
    val context = LocalContext.current
    var showPrivacyPolicy by remember { mutableStateOf(false) }
    var showDataHandling by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = "Einstellungen",
            style = MaterialTheme.typography.headlineLarge,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(8.dp))

        // Appearance Section
        Text(
            "Darstellung",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.primary
        )
        Card(shape = RoundedCornerShape(16.dp)) {
            SettingsItem(
                icon = if (isDarkTheme) Icons.Filled.DarkMode else Icons.Outlined.LightMode,
                title = "Dark Mode",
                subtitle = if (isDarkTheme) "Aktiviert" else "Deaktiviert",
                trailing = {
                    Switch(checked = isDarkTheme, onCheckedChange = { onToggleTheme() })
                }
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Automation Section
        Text(
            "Automatisierung",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.primary
        )
        Card(shape = RoundedCornerShape(16.dp)) {
            SettingsItem(
                icon = Icons.Outlined.Link,
                title = "Bank verbinden",
                subtitle = "Automatischer Import via Open Banking (PSD2)",
                onClick = onNavigateToBankConnection
            )
            HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp))
            SettingsItem(
                icon = Icons.Outlined.UploadFile,
                title = "CSV importieren",
                subtitle = "Bank-Exporte einlesen (Sparkasse, DKB, ING...)",
                onClick = {
                    Toast.makeText(context, "CSV-Import: Wähle eine CSV-Datei deiner Bank", Toast.LENGTH_LONG).show()
                }
            )
            HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp))
            SettingsItem(
                icon = Icons.Outlined.Sync,
                title = "Auto-Sync",
                subtitle = "Transaktionen werden täglich automatisch synchronisiert",
                trailing = {
                    Icon(Icons.Filled.CheckCircle, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
                }
            )
            HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp))
            SettingsItem(
                icon = Icons.Outlined.Category,
                title = "Auto-Kategorisierung",
                subtitle = "100+ Händler werden automatisch erkannt",
                trailing = {
                    Icon(Icons.Filled.CheckCircle, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
                }
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Account Section
        Text(
            "Konten & Daten",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.primary
        )
        Card(shape = RoundedCornerShape(16.dp)) {
            SettingsItem(
                icon = Icons.Outlined.AccountBalance,
                title = "Konten verwalten",
                subtitle = "Konten hinzufügen, bearbeiten und löschen",
                onClick = onNavigateToAccounts
            )
            HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp))
            SettingsItem(
                icon = Icons.Outlined.FileDownload,
                title = "Daten exportieren",
                subtitle = "Transaktionen als CSV exportieren",
                onClick = {
                    Toast.makeText(context, "Export wird vorbereitet...", Toast.LENGTH_SHORT).show()
                }
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Legal / Privacy Section
        Text(
            "Rechtliches",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.primary
        )
        Card(shape = RoundedCornerShape(16.dp)) {
            SettingsItem(
                icon = Icons.Outlined.PrivacyTip,
                title = "Datenschutzerklärung",
                subtitle = "Wie wir mit deinen Daten umgehen",
                onClick = { showPrivacyPolicy = true }
            )
            HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp))
            SettingsItem(
                icon = Icons.Outlined.Shield,
                title = "Datenverarbeitung",
                subtitle = "Lokale Speicherung • Keine Cloud • Keine Weitergabe",
                onClick = { showDataHandling = true }
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        // About Section
        Text(
            "Über die App",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.primary
        )
        Card(shape = RoundedCornerShape(16.dp)) {
            SettingsItem(
                icon = Icons.Outlined.Info,
                title = "Version",
                subtitle = "1.0.0"
            )
            HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp))
            SettingsItem(
                icon = Icons.Outlined.Code,
                title = "Entwickelt mit",
                subtitle = "Kotlin • Jetpack Compose • Room • Hilt"
            )
            HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp))
            SettingsItem(
                icon = Icons.Outlined.Favorite,
                title = "FinanzPilot",
                subtitle = "Dein persönlicher Finanz-Tracker"
            )
        }

        Spacer(modifier = Modifier.height(72.dp))
    }

    // Privacy Policy Dialog
    if (showPrivacyPolicy) {
        AlertDialog(
            onDismissRequest = { showPrivacyPolicy = false },
            icon = { Icon(Icons.Outlined.PrivacyTip, contentDescription = null) },
            title = { Text("Datenschutzerklärung") },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        "Letzte Aktualisierung: Februar 2026",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    SectionText(
                        "1. Verantwortlicher",
                        "Der Verantwortliche für die Datenverarbeitung in dieser App ist der jeweilige Entwickler/Herausgeber der App FinanzPilot."
                    )
                    SectionText(
                        "2. Welche Daten werden erfasst?",
                        "FinanzPilot erfasst ausschließlich die von Ihnen eingegebenen Finanzdaten:\n" +
                        "• Transaktionen (Beträge, Kategorien, Daten, Notizen)\n" +
                        "• Kontoinformationen (Name, Typ, Saldo)\n" +
                        "• Budgets (Kategoriebasierte Limits)\n" +
                        "• App-Einstellungen (Theme-Präferenz)"
                    )
                    SectionText(
                        "3. Speicherung der Daten",
                        "Alle Daten werden ausschließlich lokal auf Ihrem Gerät in einer verschlüsselten SQLite-Datenbank gespeichert. Es findet keine Übertragung an externe Server oder Cloud-Dienste statt."
                    )
                    SectionText(
                        "4. Datenweitergabe",
                        "Ihre Daten werden nicht an Dritte weitergegeben. Es werden keine Analysedienste, Werbenetzwerke oder sonstige Drittanbieter-SDKs verwendet, die Zugriff auf Ihre Daten haben."
                    )
                    SectionText(
                        "5. Berechtigungen",
                        "Die App benötigt keine besonderen Geräteberechtigungen. Alle Daten werden im internen App-Speicher abgelegt, der nur für FinanzPilot zugänglich ist."
                    )
                    SectionText(
                        "6. Datenlöschung",
                        "Sie können jederzeit einzelne Transaktionen, Konten oder Budgets innerhalb der App löschen. Durch Deinstallation der App werden alle Daten vollständig und unwiderruflich von Ihrem Gerät entfernt."
                    )
                    SectionText(
                        "7. Ihre Rechte",
                        "Sie haben das Recht auf Auskunft, Berichtigung und Löschung Ihrer Daten. Da alle Daten lokal gespeichert sind, haben Sie jederzeit vollständige Kontrolle über Ihre Daten direkt in der App."
                    )
                    SectionText(
                        "8. Kontakt",
                        "Bei Fragen zum Datenschutz kontaktieren Sie uns bitte unter der im Google Play Store hinterlegten E-Mail-Adresse."
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = { showPrivacyPolicy = false }) {
                    Text("Verstanden")
                }
            }
        )
    }

    // Data Handling Dialog
    if (showDataHandling) {
        AlertDialog(
            onDismissRequest = { showDataHandling = false },
            icon = { Icon(Icons.Outlined.Shield, contentDescription = null) },
            title = { Text("Datenverarbeitung") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    DataInfoRow(
                        icon = Icons.Outlined.PhoneAndroid,
                        title = "Lokale Speicherung",
                        description = "Alle Daten bleiben auf deinem Gerät"
                    )
                    DataInfoRow(
                        icon = Icons.Outlined.CloudOff,
                        title = "Keine Cloud",
                        description = "Keine Synchronisation mit externen Servern"
                    )
                    DataInfoRow(
                        icon = Icons.Outlined.PersonOff,
                        title = "Keine Weitergabe",
                        description = "Deine Daten werden nie an Dritte weitergegeben"
                    )
                    DataInfoRow(
                        icon = Icons.Outlined.AdsClick,
                        title = "Keine Werbung",
                        description = "Keine Werbe-SDKs oder Tracking"
                    )
                    DataInfoRow(
                        icon = Icons.Outlined.Analytics,
                        title = "Keine Analyse",
                        description = "Kein Firebase Analytics, kein Crashlytics"
                    )
                    DataInfoRow(
                        icon = Icons.Outlined.DeleteForever,
                        title = "Volle Kontrolle",
                        description = "Lösche jederzeit einzelne Daten oder deinstalliere die App"
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = { showDataHandling = false }) {
                    Text("Verstanden")
                }
            }
        )
    }
}

@Composable
private fun SectionText(title: String, body: String) {
    Column {
        Text(
            text = title,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.SemiBold
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = body,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun DataInfoRow(
    icon: ImageVector,
    title: String,
    description: String
) {
    Row(verticalAlignment = Alignment.Top) {
        Icon(
            icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(24.dp)
        )
        Spacer(modifier = Modifier.width(12.dp))
        Column {
            Text(title, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
            Text(
                description,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun SettingsItem(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: (() -> Unit)? = null,
    trailing: @Composable (() -> Unit)? = null
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .then(
                if (onClick != null) Modifier.clickable(onClick = onClick)
                else Modifier
            )
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(24.dp)
        )
        Spacer(modifier = Modifier.width(16.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.bodyLarge)
            Text(
                subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        if (trailing != null) {
            trailing()
        } else if (onClick != null) {
            Icon(
                Icons.Filled.ChevronRight,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}
