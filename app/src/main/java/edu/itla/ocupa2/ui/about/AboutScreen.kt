package edu.itla.ocupa2.ui.about

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Send
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp

private data class TeamMember(
    val name: String,
    val matricula: String,
    val phone: String,
    val telegramUsername: String?
)

private val teamMembers = listOf(
    TeamMember(
        name = "Vladimir Pérez Soto",
        matricula = "2024-0061",
        phone = "849-273-0349",
        telegramUsername = "vladimirp25"
    ),
    TeamMember(
        name = "Danny Enmanuel Guerrero",
        matricula = "2024-0092",
        phone = "829-921-2615",
        telegramUsername = null
    )
)

@Composable
fun AboutScreen(modifier: Modifier = Modifier) {
    val context = LocalContext.current

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text("Ocupa2", style = MaterialTheme.typography.headlineMedium)
            Text(
                "Proyecto Final · Desarrollo de Apps · ITLA",
                style = MaterialTheme.typography.bodyMedium
            )
        }

        item {
            Text("Equipo de desarrollo", style = MaterialTheme.typography.titleMedium)
        }

        items(teamMembers) { member ->
            TeamMemberCard(
                member = member,
                onCall = {
                    val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:${member.phone}"))
                    context.startActivity(intent)
                },
                onOpenTelegram = { username ->
                    val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://t.me/$username"))
                    context.startActivity(intent)
                }
            )
        }
    }
}

@Composable
private fun TeamMemberCard(
    member: TeamMember,
    onCall: () -> Unit,
    onOpenTelegram: (String) -> Unit
) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(
                Icons.Filled.Person,
                contentDescription = null,
                modifier = Modifier.size(48.dp)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(member.name, style = MaterialTheme.typography.titleMedium)
                Text("Matrícula: ${member.matricula}", style = MaterialTheme.typography.bodySmall)
                Text(member.phone, style = MaterialTheme.typography.bodySmall)
            }
            IconButton(onClick = onCall) {
                Icon(Icons.Filled.Call, contentDescription = "Llamar a ${member.name}")
            }
            IconButton(
                onClick = { member.telegramUsername?.let { onOpenTelegram(it) } },
                enabled = member.telegramUsername != null
            ) {
                Icon(Icons.Filled.Send, contentDescription = "Telegram de ${member.name}")
            }
        }
    }
}