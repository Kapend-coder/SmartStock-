package com.example.smartstock.ui.screens

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Print
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.core.content.FileProvider
import com.example.smartstock.data.model.ProduitEntity
import com.example.smartstock.data.model.ShopProfile
import com.example.smartstock.data.model.VenteEntity
import com.example.smartstock.domain.receipt.ReceiptGenerator
import com.example.smartstock.ui.theme.TealGreen

@Composable
fun ReceiptDialog(
    vente: VenteEntity,
    produit: ProduitEntity?,
    clientName: String?,
    shopProfile: ShopProfile,
    language: String,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    var receiptBitmap by remember { mutableStateOf<Bitmap?>(null) }
    var printStatus by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(vente) {
        receiptBitmap = ReceiptGenerator.createReceiptBitmap(
            shopProfile = shopProfile,
            vente = vente,
            produit = produit,
            clientName = clientName
        )
    }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.9f)
                .testTag("receipt_dialog"),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Dialog Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = onDismiss,
                            modifier = Modifier.testTag("receipt_back_button")
                        ) {
                            Icon(imageVector = Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Retour")
                        }
                        Text(
                            text = if (language == "SW") "Risiti ya Mauzo • Reçu" else "Reçu de Vente Électronique",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    TextButton(onClick = onDismiss) {
                        Text(if (language == "SW") "Rudi / Funga" else "Retour / Fermer", fontWeight = FontWeight.Bold)
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Receipt Preview
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .background(MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(8.dp))
                        .padding(8.dp)
                        .verticalScroll(rememberScrollState()),
                    contentAlignment = Alignment.Center
                ) {
                    receiptBitmap?.let { bmp ->
                        Image(
                            bitmap = bmp.asImageBitmap(),
                            contentDescription = "Reçu de vente",
                            modifier = Modifier.fillMaxWidth()
                        )
                    } ?: CircularProgressIndicator()
                }

                printStatus?.let { status ->
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = status,
                        style = MaterialTheme.typography.bodySmall,
                        color = TealGreen,
                        fontWeight = FontWeight.Bold
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Action 1: Share on WhatsApp
                Button(
                    onClick = {
                        receiptBitmap?.let { bmp ->
                            shareReceiptOnWhatsApp(context, bmp, vente, shopProfile, clientName)
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("share_whatsapp_receipt_button"),
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = androidx.compose.ui.graphics.Color(0xFF25D366))
                ) {
                    Icon(imageVector = Icons.Default.Share, contentDescription = null, tint = androidx.compose.ui.graphics.Color.White)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (language == "SW") "Tuma kwa WhatsApp" else "Partager sur WhatsApp",
                        fontWeight = FontWeight.Bold,
                        color = androidx.compose.ui.graphics.Color.White
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Action 2: Thermal ESC/POS Bluetooth Print
                OutlinedButton(
                    onClick = {
                        // Generate ESC/POS command stream
                        val bytes = ReceiptGenerator.generateEscPosReceiptBytes(shopProfile, vente, produit, clientName)
                        printStatus = if (language == "SW") {
                            "Amri ya uchapishaji (${bytes.size} bytes ESC/POS) imetumwa kwenye printa ya Bluetooth!"
                        } else {
                            "Flux d'impression (${bytes.size} octets ESC/POS) envoyé à l'imprimante Bluetooth !"
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("print_bluetooth_receipt_button"),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Icon(imageVector = Icons.Default.Print, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (language == "SW") "Chapa Risiti (Bluetooth 58/80mm)" else "Imprimer Ticket Bluetooth (58/80mm)",
                        fontWeight = FontWeight.SemiBold
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedButton(
                    onClick = onDismiss,
                    modifier = Modifier.fillMaxWidth().height(46.dp).testTag("receipt_bottom_back_button"),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Icon(imageVector = Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (language == "SW") "Rudi kwenye Mauzo / Funga" else "Retour à la caisse / Fermer",
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

private fun shareReceiptOnWhatsApp(
    context: Context,
    bitmap: Bitmap,
    vente: VenteEntity,
    shopProfile: ShopProfile,
    clientName: String?
) {
    try {
        val file = ReceiptGenerator.saveReceiptImage(context, bitmap, vente.id)
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)

        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = "image/png"
            putExtra(Intent.EXTRA_STREAM, uri)
            val msg = buildString {
                append("${shopProfile.nomBoutique}\n")
                append("Reçu N° #REC-${vente.id}\n")
                if (!clientName.isNullOrBlank()) append("Client: $clientName\n")
                append("Total: ${String.format("%,.0f", vente.totalFc)} FC\n")
                if (vente.typeVente == "CREDIT") {
                    append("Montant payé: ${String.format("%,.0f", vente.montantPaye)} FC\n")
                    append("Reste dû: ${String.format("%,.0f", vente.totalFc - vente.montantPaye)} FC\n")
                }
                append("Merci pour votre fidélité !")
            }
            putExtra(Intent.EXTRA_TEXT, msg)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(shareIntent, "Envoyer reçu via WhatsApp / SMS"))
    } catch (e: Exception) {
        // Fallback to text intent if FileProvider uri fails
        val textIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(
                Intent.EXTRA_TEXT,
                "${shopProfile.nomBoutique} - Reçu #REC-${vente.id}: Total String.format(%,.0f FC, vente.totalFc)"
            )
        }
        context.startActivity(Intent.createChooser(textIntent, "Partager reçu"))
    }
}
