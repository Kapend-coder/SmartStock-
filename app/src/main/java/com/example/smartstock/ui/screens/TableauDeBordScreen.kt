package com.example.smartstock.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ReceiptLong
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.smartstock.data.model.ProduitEntity
import com.example.smartstock.data.model.ShopProfile
import com.example.smartstock.data.model.VenteEntity
import com.example.smartstock.domain.license.LicenseState
import com.example.smartstock.ui.theme.AmberWarning
import com.example.smartstock.ui.theme.BluePrimary
import com.example.smartstock.ui.theme.RedDanger
import com.example.smartstock.ui.theme.TealGreen

@Composable
fun TableauDeBordScreen(
    shopProfile: ShopProfile?,
    ventes: List<VenteEntity>,
    produits: List<ProduitEntity>,
    activeDebts: List<VenteEntity>,
    licenseState: LicenseState,
    language: String,
    onNavigateToSales: () -> Unit,
    onNavigateToStock: () -> Unit,
    onNavigateToStockMovement: () -> Unit = {},
    onNavigateToDebts: () -> Unit,
    onNavigateToLicense: () -> Unit
) {
    val scrollState = rememberScrollState()
    val rate = shopProfile?.tauxUsdCdf ?: 2850.0

    // Calculations
    val totalSalesFc = ventes.sumOf { it.totalFc }
    val cashSalesFc = ventes.filter { it.typeVente == "CASH" }.sumOf { it.totalFc }
    val totalDebtFc = activeDebts.sumOf { it.totalFc - it.montantPaye }
    val stockValuationFc = produits.sumOf { it.prixVente * it.quantiteStock }
    val lowStockCount = produits.count { it.quantiteStock <= 5 }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(scrollState)
            .padding(16.dp)
            .testTag("dashboard_screen")
    ) {
        // Welcome Header & Shop Info
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = shopProfile?.nomBoutique?.ifBlank { "Ma Boutique" } ?: "Ma Boutique",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    color = BluePrimary
                )
                Text(
                    text = if (!shopProfile?.nomGerant.isNullOrBlank()) "Gérant : ${shopProfile?.nomGerant}" else "Gérant : (Non configuré)",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            // Currency Rate Badge
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = MaterialTheme.colorScheme.primaryContainer
            ) {
                Text(
                    text = "1 $ = ${rate.toInt()} FC",
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Expiration Warning Banner if < 5 days
        if (licenseState.remainingDays <= 5) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("license_alert_card"),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFFFEBEE))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        modifier = Modifier.weight(1f),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(imageVector = Icons.Default.Warning, contentDescription = null, tint = RedDanger)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (language == "SW") "Leseni inaisha baada ya siku ${licenseState.remainingDays}!"
                            else "Licence expire dans ${licenseState.remainingDays} jours !",
                            color = RedDanger,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp
                        )
                    }
                    TextButton(onClick = onNavigateToLicense) {
                        Text(
                            text = if (language == "SW") "Wezesha" else "Activer",
                            color = RedDanger,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
        }

        // Summary KPI Grid
        Row(modifier = Modifier.fillMaxWidth()) {
            KpiCard(
                title = if (language == "SW") "Mauzo Yote" else "Chiffre d'Affaires",
                amountFc = totalSalesFc,
                rate = rate,
                icon = Icons.AutoMirrored.Filled.TrendingUp,
                color = BluePrimary,
                modifier = Modifier.weight(1f)
            )
            Spacer(modifier = Modifier.width(10.dp))
            KpiCard(
                title = if (language == "SW") "Mauzo ya Cash" else "Ventes Comptant",
                amountFc = cashSalesFc,
                rate = rate,
                icon = Icons.AutoMirrored.Filled.ReceiptLong,
                color = TealGreen,
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        Row(modifier = Modifier.fillMaxWidth()) {
            KpiCard(
                title = if (language == "SW") "Madeni ya Wateja" else "Total Dettes (Madeni)",
                amountFc = totalDebtFc,
                rate = rate,
                icon = Icons.Default.MoneyOff,
                color = RedDanger,
                modifier = Modifier.weight(1f)
            )
            Spacer(modifier = Modifier.width(10.dp))
            KpiCard(
                title = if (language == "SW") "Thamani ya Stock" else "Valeur du Stock",
                amountFc = stockValuationFc,
                rate = rate,
                icon = Icons.Default.Inventory2,
                color = AmberWarning,
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Low stock warning banner if any
        if (lowStockCount > 0) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(10.dp),
                color = Color(0xFFFFF3E0)
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(imageVector = Icons.Default.Inventory, contentDescription = null, tint = AmberWarning)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (language == "SW") "Kuna bidhaa $lowStockCount ziko chini ya stock!"
                        else "$lowStockCount produit(s) en alerte de stock bas (<= 5 unités)",
                        color = AmberWarning,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 13.sp
                    )
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
        }

        // Quick Actions Row
        Text(
            text = if (language == "SW") "Vitendo vya Haraka" else "Actions Rapides",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground
        )

        Spacer(modifier = Modifier.height(10.dp))

        Row(modifier = Modifier.fillMaxWidth()) {
            Button(
                onClick = onNavigateToSales,
                modifier = Modifier
                    .weight(1f)
                    .height(50.dp)
                    .testTag("quick_action_sales"),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = BluePrimary)
            ) {
                Icon(imageVector = Icons.Default.ShoppingCart, contentDescription = null)
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = if (language == "SW") "Uza Sasa" else "Nouvelle Vente",
                    fontWeight = FontWeight.Bold
                )
            }
            Spacer(modifier = Modifier.width(10.dp))
            Button(
                onClick = onNavigateToStock,
                modifier = Modifier
                    .weight(1f)
                    .height(50.dp)
                    .testTag("quick_action_stock"),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = TealGreen)
            ) {
                Icon(imageVector = Icons.Default.AddBox, contentDescription = null)
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = if (language == "SW") "Ongeza Bidhaa" else "Gérer Stock",
                    fontWeight = FontWeight.Bold
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        Button(
            onClick = onNavigateToStockMovement,
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
                .testTag("quick_action_stock_movement"),
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1565C0))
        ) {
            Icon(imageVector = Icons.Default.SwapVert, contentDescription = null)
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = if (language == "SW") "Mwendo wa Stock & Kufunga Juma" else "Mouvement de Stock & Clôture Semaine",
                fontWeight = FontWeight.Bold
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        OutlinedButton(
            onClick = onNavigateToDebts,
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .testTag("quick_action_debts"),
            shape = RoundedCornerShape(12.dp)
        ) {
            Icon(imageVector = Icons.Default.MenuBook, contentDescription = null, tint = RedDanger)
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = if (language == "SW") "Fungua Daftari ya Madeni (${activeDebts.size})"
                else "Ouvrir Carnet des Dettes (${activeDebts.size} impayées)",
                color = RedDanger,
                fontWeight = FontWeight.Bold
            )
        }

        Spacer(modifier = Modifier.height(20.dp))
    }
}

@Composable
private fun KpiCard(
    title: String,
    amountFc: Double,
    rate: Double,
    icon: ImageVector,
    color: Color,
    modifier: Modifier = Modifier
) {
    val amountUsd = if (rate > 0) amountFc / rate else 0.0

    Card(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontWeight = FontWeight.Medium
                )
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = color,
                    modifier = Modifier.size(20.dp)
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "${String.format("%,.0f", amountFc)} FC",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = color
            )
            Text(
                text = "≈ ${String.format("%.2f", amountUsd)} $",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
