package com.example.smartstock.ui.screens

import android.content.Context
import android.content.Intent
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.FileProvider
import com.example.smartstock.data.model.*
import com.example.smartstock.ui.theme.BluePrimary
import com.example.smartstock.ui.theme.RedDanger
import com.example.smartstock.ui.theme.TealGreen
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun FinancesScreen(
    shopProfile: ShopProfile?,
    ventes: List<VenteEntity>,
    depenses: List<DepenseEntity>,
    pertes: List<PerteStockEntity>,
    produits: List<ProduitEntity>,
    language: String,
    onBack: () -> Unit = {},
    onAddExpense: (String, Double, String, String) -> Unit,
    onDeleteExpense: (DepenseEntity) -> Unit,
    onAddPerteStock: (Long, Int, String) -> Unit,
    onExportPdf: () -> File
) {
    val context = LocalContext.current
    val rate = shopProfile?.tauxUsdCdf ?: 2850.0

    var showExpenseDialog by remember { mutableStateOf(false) }
    var showPerteDialog by remember { mutableStateOf(false) }
    var exportedPdfFile by remember { mutableStateOf<File?>(null) }

    val totalVentes = ventes.sumOf { it.totalFc }
    val totalDepenses = depenses.sumOf { it.montantFc }
    val netBenefice = totalVentes - totalDepenses

    // Add Expense Dialog
    if (showExpenseDialog) {
        var titre by remember { mutableStateOf("") }
        var montantStr by remember { mutableStateOf("") }
        var categorie by remember { mutableStateOf("Loyer/Énergie") }
        var note by remember { mutableStateOf("") }

        AlertDialog(
            onDismissRequest = { showExpenseDialog = false },
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = { showExpenseDialog = false },
                        modifier = Modifier.size(36.dp).testTag("expense_top_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Retour"
                        )
                    }
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(if (language == "SW") "Ongeza Gharama" else "Ajouter une Dépense")
                }
            },
            text = {
                Column {
                    OutlinedTextField(
                        value = titre,
                        onValueChange = { titre = it },
                        label = { Text("Motif / Titre de la dépense *") },
                        modifier = Modifier.fillMaxWidth().testTag("expense_title_input"),
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = MaterialTheme.colorScheme.onSurface,
                            unfocusedTextColor = MaterialTheme.colorScheme.onSurface
                        )
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = montantStr,
                        onValueChange = { montantStr = it },
                        label = { Text("Montant (FC) *") },
                        modifier = Modifier.fillMaxWidth().testTag("expense_amount_input"),
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = MaterialTheme.colorScheme.onSurface,
                            unfocusedTextColor = MaterialTheme.colorScheme.onSurface
                        )
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = categorie,
                        onValueChange = { categorie = it },
                        label = { Text("Catégorie") },
                        modifier = Modifier.fillMaxWidth(),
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
                        val m = montantStr.toDoubleOrNull() ?: 0.0
                        if (titre.isNotBlank() && m > 0) {
                            onAddExpense(titre, m, categorie, note)
                            showExpenseDialog = false
                        }
                    },
                    modifier = Modifier.testTag("submit_expense_button")
                ) {
                    Text(if (language == "SW") "Hifadhi" else "Enregistrer")
                }
            },
            dismissButton = {
                OutlinedButton(
                    onClick = { showExpenseDialog = false },
                    modifier = Modifier.testTag("dismiss_expense_button")
                ) {
                    Icon(imageVector = Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(if (language == "SW") "Rudi / Ghairi" else "Retour / Annuler")
                }
            }
        )
    }

    // Add Stock Loss Dialog
    if (showPerteDialog) {
        var selectedProdId by remember { mutableStateOf(produits.firstOrNull()?.id ?: 0L) }
        var qteStr by remember { mutableStateOf("1") }
        var motif by remember { mutableStateOf("Casse") }

        AlertDialog(
            onDismissRequest = { showPerteDialog = false },
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = { showPerteDialog = false },
                        modifier = Modifier.size(36.dp).testTag("loss_top_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Retour"
                        )
                    }
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(if (language == "SW") "Upotevu wa Bidhaa (Perte)" else "Déclarer une Perte de Stock")
                }
            },
            text = {
                Column {
                    Text("Produit concerné :", fontWeight = FontWeight.SemiBold)
                    Spacer(modifier = Modifier.height(4.dp))
                    produits.take(4).forEach { p ->
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            RadioButton(
                                selected = selectedProdId == p.id,
                                onClick = { selectedProdId = p.id }
                            )
                            Text("${p.nom} (Stock: ${p.quantiteStock})")
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = qteStr,
                        onValueChange = { qteStr = it },
                        label = { Text("Quantité perdue *") },
                        modifier = Modifier.fillMaxWidth().testTag("loss_quantity_input"),
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = MaterialTheme.colorScheme.onSurface,
                            unfocusedTextColor = MaterialTheme.colorScheme.onSurface
                        )
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = motif,
                        onValueChange = { motif = it },
                        label = { Text("Motif (Casse, Vol, Péremption)") },
                        modifier = Modifier.fillMaxWidth(),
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
                        val qte = qteStr.toIntOrNull() ?: 0
                        if (selectedProdId > 0 && qte > 0) {
                            onAddPerteStock(selectedProdId, qte, motif)
                            showPerteDialog = false
                        }
                    },
                    modifier = Modifier.testTag("submit_loss_button"),
                    colors = ButtonDefaults.buttonColors(containerColor = RedDanger)
                ) {
                    Text(if (language == "SW") "Hifadhi Upotevu" else "Valider Perte")
                }
            },
            dismissButton = {
                OutlinedButton(
                    onClick = { showPerteDialog = false },
                    modifier = Modifier.testTag("dismiss_loss_button")
                ) {
                    Icon(imageVector = Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(if (language == "SW") "Rudi / Ghairi" else "Retour / Annuler")
                }
            }
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(16.dp)
            .testTag("finances_screen")
    ) {
        // Top Header with Return Button
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier.testTag("finances_back_button")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Retour",
                    tint = MaterialTheme.colorScheme.onBackground
                )
            }
            Text(
                text = if (language == "SW") "Hesabu na Fedha" else "Finances & Comptabilité",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Financial Balance Header Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = if (language == "SW") "Ripoti ya Hesabu na Faida" else "Résultats & Bilan Financier",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = BluePrimary
                )
                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text("Ventes (Chiffre d'Affaires)", style = MaterialTheme.typography.bodySmall)
                        Text("+${String.format("%,.0f", totalVentes)} FC", fontWeight = FontWeight.Bold, color = TealGreen)
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text("Dépenses Totales", style = MaterialTheme.typography.bodySmall)
                        Text("-${String.format("%,.0f", totalDepenses)} FC", fontWeight = FontWeight.Bold, color = RedDanger)
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))
                Divider()
                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("BÉNÉFICE NET ESTIMÉ :", fontWeight = FontWeight.Bold)
                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = "${String.format("%,.0f", netBenefice)} FC",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = if (netBenefice >= 0) TealGreen else RedDanger
                        )
                        Text(
                            text = "≈ ${String.format("%.2f", netBenefice / rate)} $",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Actions Row: Export PDF, Add Expense, Add Loss
        Row(modifier = Modifier.fillMaxWidth()) {
            Button(
                onClick = {
                    val pdfFile = onExportPdf()
                    exportedPdfFile = pdfFile
                    shareOrOpenPdf(context, pdfFile)
                },
                modifier = Modifier
                    .weight(1.2f)
                    .height(48.dp)
                    .testTag("export_financial_pdf_button"),
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.buttonColors(containerColor = BluePrimary)
            ) {
                Icon(imageVector = Icons.Default.PictureAsPdf, contentDescription = null)
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = if (language == "SW") "Pakua PDF" else "Bilan PDF",
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.width(8.dp))

            Button(
                onClick = { showExpenseDialog = true },
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .testTag("add_expense_button"),
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.buttonColors(containerColor = RedDanger)
            ) {
                Icon(imageVector = Icons.Default.Add, contentDescription = null)
                Spacer(modifier = Modifier.width(4.dp))
                Text(if (language == "SW") "+ Gharama" else "+ Dépense")
            }

            Spacer(modifier = Modifier.width(8.dp))

            OutlinedButton(
                onClick = { showPerteDialog = true },
                modifier = Modifier
                    .weight(0.9f)
                    .height(48.dp)
                    .testTag("add_loss_button"),
                shape = RoundedCornerShape(10.dp)
            ) {
                Text(if (language == "SW") "Upotevu" else "Perte", fontSize = 12.sp)
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = if (language == "SW") "Orodha ya Gharama zilizopita :" else "Historique des Dépenses Récentes :",
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(6.dp))

        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) {
            items(depenses) { dep ->
                val dateStr = SimpleDateFormat("dd/MM/yyyy", Locale.FRANCE).format(Date(dep.timestamp))
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    shape = RoundedCornerShape(10.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(dep.titre, fontWeight = FontWeight.Bold)
                            Text("$dateStr • Cat: ${dep.categorie}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("-${String.format("%,.0f", dep.montantFc)} FC", fontWeight = FontWeight.Bold, color = RedDanger)
                            IconButton(onClick = { onDeleteExpense(dep) }) {
                                Icon(imageVector = Icons.Default.Delete, contentDescription = "Supprimer", tint = RedDanger, modifier = Modifier.size(18.dp))
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun shareOrOpenPdf(context: Context, pdfFile: File) {
    try {
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", pdfFile)
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "application/pdf"
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_SUBJECT, "Bilan Financier SmartStock")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(intent, "Partager ou Imprimer Bilan PDF"))
    } catch (e: Exception) {
        e.printStackTrace()
    }
}
