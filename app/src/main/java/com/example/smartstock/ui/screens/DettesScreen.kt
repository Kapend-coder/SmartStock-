package com.example.smartstock.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.smartstock.data.model.ClientEntity
import com.example.smartstock.data.model.ProduitEntity
import com.example.smartstock.data.model.RemboursementEntity
import com.example.smartstock.data.model.VenteEntity
import com.example.smartstock.ui.theme.BluePrimary
import com.example.smartstock.ui.theme.RedDanger
import com.example.smartstock.ui.theme.TealGreen
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun DettesScreen(
    activeDebts: List<VenteEntity>,
    clients: List<ClientEntity>,
    produits: List<ProduitEntity>,
    remboursements: List<RemboursementEntity>,
    language: String,
    onBack: () -> Unit = {},
    onRecordRepayment: (VenteEntity, Double, String) -> Unit
) {
    val context = LocalContext.current
    var selectedDebtForRepayment by remember { mutableStateOf<VenteEntity?>(null) }
    var showHistoryDialogForDebt by remember { mutableStateOf<VenteEntity?>(null) }

    val totalDebtAmount = activeDebts.sumOf { it.totalFc - it.montantPaye }

    // Repayment Dialog
    selectedDebtForRepayment?.let { vente ->
        val client = clients.find { it.id == vente.clientId }
        val reste = vente.totalFc - vente.montantPaye
        var amountStr by remember { mutableStateOf(reste.toInt().toString()) }
        var note by remember { mutableStateOf("") }

        AlertDialog(
            onDismissRequest = { selectedDebtForRepayment = null },
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = { selectedDebtForRepayment = null },
                        modifier = Modifier.size(36.dp).testTag("repayment_top_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Retour"
                        )
                    }
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (language == "SW") "Lipa Deni (Madeni)" else "Remboursement de Dette",
                        fontWeight = FontWeight.Bold
                    )
                }
            },
            text = {
                Column {
                    Text(
                        text = "Client : ${client?.nom ?: "Inconnu"}",
                        fontWeight = FontWeight.Bold,
                        color = BluePrimary
                    )
                    Text(
                        text = "Reste total à payer : ${String.format("%,.0f", reste)} FC",
                        color = RedDanger,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedTextField(
                        value = amountStr,
                        onValueChange = { amountStr = it },
                        label = { Text("Montant Versé (FC) *") },
                        modifier = Modifier.fillMaxWidth().testTag("repayment_amount_input"),
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = MaterialTheme.colorScheme.onSurface,
                            unfocusedTextColor = MaterialTheme.colorScheme.onSurface
                        )
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = note,
                        onValueChange = { note = it },
                        label = { Text("Note / Commentaire") },
                        placeholder = { Text("Ex: Acompte remis en mains propres") },
                        modifier = Modifier.fillMaxWidth().testTag("repayment_note_input"),
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = MaterialTheme.colorScheme.onSurface,
                            unfocusedTextColor = MaterialTheme.colorScheme.onSurface
                        )
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val amount = amountStr.toDoubleOrNull() ?: 0.0
                        if (amount > 0) {
                            onRecordRepayment(vente, amount, note)
                            selectedDebtForRepayment = null
                        }
                    },
                    modifier = Modifier.testTag("submit_repayment_button"),
                    colors = ButtonDefaults.buttonColors(containerColor = TealGreen)
                ) {
                    Text(if (language == "SW") "Pokea Malipo" else "Valider Versement")
                }
            },
            dismissButton = {
                OutlinedButton(
                    onClick = { selectedDebtForRepayment = null },
                    modifier = Modifier.testTag("dismiss_repayment_button")
                ) {
                    Icon(imageVector = Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(if (language == "SW") "Rudi / Ghairi" else "Retour / Annuler")
                }
            }
        )
    }

    // Repayments History Dialog
    showHistoryDialogForDebt?.let { vente ->
        val client = clients.find { it.id == vente.clientId }
        val debtRemboursements = remboursements.filter { it.venteId == vente.id }

        AlertDialog(
            onDismissRequest = { showHistoryDialogForDebt = null },
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = { showHistoryDialogForDebt = null },
                        modifier = Modifier.size(36.dp).testTag("history_top_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Retour"
                        )
                    }
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Historique des Versements (#${vente.id})", fontWeight = FontWeight.Bold)
                }
            },
            text = {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Text("Client: ${client?.nom ?: "Inconnu"}", fontWeight = FontWeight.Bold)
                    Text("Total Dette: ${String.format("%,.0f", vente.totalFc)} FC")
                    Text("Payé: ${String.format("%,.0f", vente.montantPaye)} FC", color = TealGreen, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(10.dp))
                    Divider()
                    Spacer(modifier = Modifier.height(8.dp))

                    if (debtRemboursements.isEmpty()) {
                        Text("Aucun versement partiel enregistré à ce jour.")
                    } else {
                        debtRemboursements.forEach { r ->
                            val rDate = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.FRANCE).format(Date(r.timestamp))
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column {
                                    Text(rDate, style = MaterialTheme.typography.bodySmall)
                                    if (r.note.isNotBlank()) Text(r.note, style = MaterialTheme.typography.labelSmall)
                                }
                                Text("+${String.format("%,.0f", r.montantVerse)} FC", fontWeight = FontWeight.Bold, color = TealGreen)
                            }
                        }
                    }
                }
            },
            confirmButton = {
                OutlinedButton(
                    onClick = { showHistoryDialogForDebt = null },
                    modifier = Modifier.testTag("close_history_button")
                ) {
                    Icon(imageVector = Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(if (language == "SW") "Rudi / Funga" else "Retour / Fermer")
                }
            }
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(16.dp)
            .testTag("debts_screen")
    ) {
        // Top Header with Return Button
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier.testTag("debts_back_button")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Retour",
                    tint = MaterialTheme.colorScheme.onBackground
                )
            }
            Text(
                text = if (language == "SW") "Daftari la Madeni" else "Carnet des Dettes & Créances",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Header Banner with Total Debt
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = if (language == "SW") "Daftari la Madeni (Carnet Dettes)" else "Carnet des Dettes & Créances (Madeni)",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "${activeDebts.size} dettes impayées en cours",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Text(
                        text = "${String.format("%,.0f", totalDebtAmount)} FC",
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold,
                        color = RedDanger
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        Text(
            text = if (language == "SW") "Orodha ya Wateja Wanaodaiwa :" else "Liste des Clients Débiteurs :",
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(6.dp))

        if (activeDebts.isEmpty()) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = Icons.Default.CheckCircle,
                        contentDescription = null,
                        tint = TealGreen,
                        modifier = Modifier.size(56.dp)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = if (language == "SW") "Hakuna madeni kwa sasa! Nzuri sana!" else "Aucune dette impayée ! Toutes les ventes sont soldées.",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = TealGreen
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                items(activeDebts) { debt ->
                    val client = clients.find { it.id == debt.clientId }
                    val produit = produits.find { it.id == debt.produitId }
                    val reste = debt.totalFc - debt.montantPaye
                    val dateStr = SimpleDateFormat("dd/MM/yyyy", Locale.FRANCE).format(Date(debt.timestamp))

                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 5.dp)
                            .testTag("debt_card_${debt.id}"),
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = client?.nom ?: "Client Inconnu",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = "Date : $dateStr • Article : ${produit?.nom ?: "Divers"} (x${debt.quantite})",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    if (!client?.telephone.isNullOrBlank()) {
                                        Text(
                                            text = "Tél : ${client?.telephone}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = BluePrimary
                                        )
                                    }
                                }

                                Column(horizontalAlignment = Alignment.End) {
                                    Text(
                                        text = "Reste dû :",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Text(
                                        text = "${String.format("%,.0f", reste)} FC",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = RedDanger
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(10.dp))

                            // Action buttons: Pay, History, Call/SMS
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.End,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                // Call client if phone available
                                if (!client?.telephone.isNullOrBlank()) {
                                    IconButton(
                                        onClick = {
                                            val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:${client.telephone}"))
                                            context.startActivity(intent)
                                        }
                                    ) {
                                        Icon(imageVector = Icons.Default.Phone, contentDescription = "Appeler", tint = TealGreen)
                                    }
                                }

                                TextButton(onClick = { showHistoryDialogForDebt = debt }) {
                                    Icon(imageVector = Icons.Default.History, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(if (language == "SW") "Historia" else "Historique")
                                }

                                Spacer(modifier = Modifier.width(6.dp))

                                Button(
                                    onClick = { selectedDebtForRepayment = debt },
                                    shape = RoundedCornerShape(8.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = TealGreen),
                                    modifier = Modifier.testTag("pay_debt_button_${debt.id}")
                                ) {
                                    Icon(imageVector = Icons.Default.Payments, contentDescription = null)
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(if (language == "SW") "Lipa Sasa" else "Encaisser")
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
