package com.example.smartstock.ui.screens

import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.smartstock.data.model.*
import com.example.smartstock.ui.theme.AmberWarning
import com.example.smartstock.ui.theme.BluePrimary
import com.example.smartstock.ui.theme.TealGreen
import com.example.smartstock.ui.viewmodel.SmartStockViewModel
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MouvementStockScreen(
    viewModel: SmartStockViewModel,
    produits: List<ProduitEntity>,
    mouvements: List<MouvementStockEntity>,
    clotures: List<ClotureSemaineEntity>,
    language: String,
    onBack: () -> Unit = {}
) {
    val context = LocalContext.current
    var selectedSubTab by remember { mutableIntStateOf(0) } // 0: Entrées, 1: Ventes par Jour, 2: Clôture Semaine, 3: Historique
    var showEntreeDialog by remember { mutableStateOf(false) }
    var generatedPdfFile by remember { mutableStateOf<File?>(null) }
    var showPdfSuccessDialog by remember { mutableStateOf(false) }

    val shopProfile by viewModel.shopProfile.collectAsState()
    val rate = shopProfile?.tauxUsdCdf ?: 2850.0

    // Calculations
    val stockValuationFc = remember(produits) { produits.sumOf { it.prixVente * it.quantiteStock } }
    val stockValuationUsd = remember(stockValuationFc, rate) { viewModel.convertCdfToUsd(stockValuationFc, rate) }
    val totalStockUnits = remember(produits) { produits.sumOf { it.quantiteStock } }

    val weeklyItems = remember(produits, mouvements, viewModel.ventes.collectAsState().value) {
        viewModel.calculerMouvementsSemaine()
    }
    val totalVenduSemaineFc = remember(weeklyItems) { weeklyItems.sumOf { it.argentVenduFc } }
    val totalVenduSemaineQte = remember(weeklyItems) { weeklyItems.sumOf { it.quantiteVendue } }

    // Dialog for Stock Entry (Approvisionnement)
    if (showEntreeDialog) {
        StockEntreeDialog(
            produits = produits,
            language = language,
            onDismiss = { showEntreeDialog = false },
            onConfirm = { prodId, code, nom, qte, pVente, pAchat, motif ->
                viewModel.enregistrerEntreeStock(
                    produitId = prodId,
                    code = code,
                    nom = nom,
                    quantite = qte,
                    prixVente = pVente,
                    prixAchat = pAchat,
                    motif = motif,
                    onDone = { showEntreeDialog = false }
                )
            }
        )
    }

    // PDF Success and Sharing Dialog
    if (showPdfSuccessDialog && generatedPdfFile != null) {
        val file = generatedPdfFile!!
        AlertDialog(
            onDismissRequest = { showPdfSuccessDialog = false },
            icon = { Icon(Icons.Default.PictureAsPdf, contentDescription = null, tint = BluePrimary, modifier = Modifier.size(36.dp)) },
            title = {
                Text(
                    text = if (language == "SW") "Ripoti ya PDF Imetayarishwa!" else "Rapport PDF Généré avec Succès !",
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                )
            },
            text = {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "Le bilan hebdomadaire complet du mouvement de stock a été exporté en fichier PDF haute définition.",
                        style = MaterialTheme.typography.bodyMedium,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Fichier : ${file.name}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(16.dp))

                    Button(
                        onClick = {
                            viewModel.partagerPdfWhatsApp(context, file)
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF25D366)),
                        modifier = Modifier.fillMaxWidth().testTag("btn_share_whatsapp")
                    ) {
                        Icon(Icons.Default.Share, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Partager sur WhatsApp", color = Color.White, fontWeight = FontWeight.Bold)
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    OutlinedButton(
                        onClick = {
                            viewModel.ouvrirOuImprimerPdf(context, file)
                        },
                        modifier = Modifier.fillMaxWidth().testTag("btn_open_print_pdf")
                    ) {
                        Icon(Icons.Default.Print, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Imprimer / Ouvrir le PDF")
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showPdfSuccessDialog = false }) {
                    Text("Fermer")
                }
            }
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("stock_movement_back_btn")) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Retour", tint = Color.White)
                    }
                },
                title = {
                    Column {
                        Text(
                            text = if (language == "SW") "Mwendo wa Stock & Kufunga Juma" else "Mouvement de Stock & Clôture",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                        Text(
                            text = "Entrées • Ventes par jour • Clôture • Export PDF",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White.copy(alpha = 0.85f)
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = BluePrimary)
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(MaterialTheme.colorScheme.background)
        ) {
            // Real-Time Valuation Header Card ("PRIX EN FC")
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp)
                    .testTag("card_valuation_header"),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "VALEUR TOTALE DE LA BOUTIQUE",
                                style = MaterialTheme.typography.labelMedium,
                                color = TealGreen,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = String.format("%,.0f FC", stockValuationFc),
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.ExtraBold,
                                color = BluePrimary
                            )
                            Text(
                                text = String.format("( %.2f $ au taux de %d FC )", stockValuationUsd, rate.toInt()),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        Column(horizontalAlignment = Alignment.End) {
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = MaterialTheme.colorScheme.primaryContainer
                            ) {
                                Text(
                                    text = "$totalStockUnits pièces",
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Vendu sem : $totalVenduSemaineQte pcs",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color(0xFF2E7D32),
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            // Sub-Tabs Navigation Bar
            ScrollableTabRow(
                selectedTabIndex = selectedSubTab,
                edgePadding = 12.dp,
                containerColor = MaterialTheme.colorScheme.surface,
                modifier = Modifier.fillMaxWidth()
            ) {
                Tab(
                    selected = selectedSubTab == 0,
                    onClick = { selectedSubTab = 0 },
                    text = { Text("1. Entrée Stock", fontWeight = FontWeight.Bold) },
                    icon = { Icon(Icons.Default.AddBox, contentDescription = null, modifier = Modifier.size(18.dp)) }
                )
                Tab(
                    selected = selectedSubTab == 1,
                    onClick = { selectedSubTab = 1 },
                    text = { Text("2. Vente par Jour", fontWeight = FontWeight.Bold) },
                    icon = { Icon(Icons.Default.CalendarMonth, contentDescription = null, modifier = Modifier.size(18.dp)) }
                )
                Tab(
                    selected = selectedSubTab == 2,
                    onClick = { selectedSubTab = 2 },
                    text = { Text("3. Clôture Semaine", fontWeight = FontWeight.Bold) },
                    icon = { Icon(Icons.Default.Assessment, contentDescription = null, modifier = Modifier.size(18.dp)) }
                )
                Tab(
                    selected = selectedSubTab == 3,
                    onClick = { selectedSubTab = 3 },
                    text = { Text("4. Historique", fontWeight = FontWeight.Bold) },
                    icon = { Icon(Icons.Default.History, contentDescription = null, modifier = Modifier.size(18.dp)) }
                )
            }

            // Sub-Tab Content
            when (selectedSubTab) {
                0 -> EntreesStockSection(
                    mouvements = mouvements.filter { it.typeMouvement == "ENTREE" },
                    onOpenDialog = { showEntreeDialog = true }
                )
                1 -> VentesParJourSection(
                    items = weeklyItems,
                    totalVenduFc = totalVenduSemaineFc,
                    stockValuationFc = stockValuationFc
                )
                2 -> ClotureSemaineSection(
                    items = weeklyItems,
                    totalVenduFc = totalVenduSemaineFc,
                    rate = rate,
                    stockValuationFc = stockValuationFc,
                    onCloturer = { titre, notes ->
                        viewModel.effectuerClotureSemaine(titre = titre, notes = notes) { cloture, pdf ->
                            generatedPdfFile = pdf
                            showPdfSuccessDialog = true
                        }
                    }
                )
                3 -> HistoriqueCloturesSection(
                    clotures = clotures,
                    weeklyItems = weeklyItems,
                    onExportPdf = { cloture ->
                        val pdf = viewModel.genererPdfClotureSemaine(cloture, weeklyItems)
                        generatedPdfFile = pdf
                        showPdfSuccessDialog = true
                    }
                )
            }
        }
    }
}

// ========================================================
// 1. SECTION: ENTRÉES DE STOCK (APPROVISIONNEMENT)
// ========================================================
@Composable
private fun EntreesStockSection(
    mouvements: List<MouvementStockEntity>,
    onOpenDialog: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(12.dp)
    ) {
        Button(
            onClick = onOpenDialog,
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
                .testTag("btn_nouvelle_entree_stock"),
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(containerColor = BluePrimary)
        ) {
            Icon(Icons.Default.AddShoppingCart, contentDescription = null)
            Spacer(modifier = Modifier.width(8.dp))
            Text("NOUVELLE ENTRÉE EN STOCK (Achat Marché)", fontWeight = FontWeight.Bold, fontSize = 14.sp)
        }

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = "Historique des Achats & Entrées (${mouvements.size})",
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(modifier = Modifier.height(8.dp))

        if (mouvements.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(32.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(Icons.Default.Inventory, contentDescription = null, modifier = Modifier.size(60.dp), tint = Color.LightGray)
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "Aucune entrée de stock enregistrée.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.Gray,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = "Quand vous achetez au marché, enregistrez ici le code, la quantité et le prix de vente.",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.Gray,
                        textAlign = TextAlign.Center
                    )
                }
            }
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(mouvements) { mvt ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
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
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Surface(
                                        shape = RoundedCornerShape(6.dp),
                                        color = BluePrimary.copy(alpha = 0.12f)
                                    ) {
                                        Text(
                                            text = "Code: ${mvt.codeArticle.ifBlank { "N/A" }}",
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = BluePrimary
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = mvt.nomArticle,
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                val dateStr = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.FRANCE).format(Date(mvt.timestamp))
                                Text(
                                    text = "$dateStr • Motif: ${mvt.motif}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }

                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    text = "+${mvt.quantite} pcs",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF2E7D32)
                                )
                                Text(
                                    text = "PV: ${String.format("%,.0f FC", mvt.prixVenteUnitaireFc)}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = "Total: ${String.format("%,.0f FC", mvt.valeurTotaleFc)}",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = TealGreen
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

// ========================================================
// 2. SECTION: VENTES PAR JOUR (CALCUL AUTOMATIQUE)
// ========================================================
@Composable
private fun VentesParJourSection(
    items: List<ItemMouvementSemaine>,
    totalVenduFc: Double,
    stockValuationFc: Double
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Card(
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "TOTAL VENDU CETTE SEMAINE",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = TealGreen
                        )
                        Text(
                            text = String.format("%,.0f FC", totalVenduFc),
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF2E7D32)
                        )
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = "STOCK EN BOUTIQUE",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = BluePrimary
                        )
                        Text(
                            text = String.format("%,.0f FC", stockValuationFc),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = BluePrimary
                        )
                    }
                }
            }
        }

        if (items.isEmpty()) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(40.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Aucun article enregistré. Ajoutez des articles pour suivre le mouvement quotidien.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.Gray,
                        textAlign = TextAlign.Center
                    )
                }
            }
        } else {
            items(items) { item ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Surface(
                                    shape = RoundedCornerShape(6.dp),
                                    color = BluePrimary
                                ) {
                                    Text(
                                        text = "CODE ${item.code}",
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White
                                    )
                                }
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = item.nom,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Text(
                                text = "PV: ${String.format("%,.0f FC", item.prixVenteFc)}",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = BluePrimary
                            )
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        // Stock Initial and Current Closing
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(MaterialTheme.colorScheme.background, RoundedCornerShape(8.dp))
                                .padding(horizontal = 10.dp, vertical = 6.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "Stock Début : ${item.stockDebut}",
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Total Vendu : ${item.quantiteVendue}",
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.Bold,
                                color = if (item.quantiteVendue > 0) Color(0xFF2E7D32) else Color.Gray
                            )
                            Text(
                                text = "Clôture : ${item.quantiteRestante}",
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.Bold,
                                color = if (item.quantiteRestante <= 3) AmberWarning else BluePrimary
                            )
                        }

                        // Daily Breakdown: Lundi, Mardi, Mercredi...
                        if (item.ventesParJour.isNotEmpty()) {
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "Historique quotidien décrémenté :",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(modifier = Modifier.height(4.dp))

                            // Calculate progressive decrements
                            var progressiveRest = item.stockDebut
                            item.ventesParJour.forEach { (jour, qte) ->
                                progressiveRest -= qte
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 2.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = "• $jour : vous vendez $qte",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = Color.DarkGray
                                    )
                                    Text(
                                        text = "=> il reste $progressiveRest",
                                        style = MaterialTheme.typography.bodySmall,
                                        fontWeight = FontWeight.Bold,
                                        color = BluePrimary
                                    )
                                }
                            }
                        } else {
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "Aucune vente enregistrée pour cet article cette semaine.",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.Gray
                            )
                        }

                        HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp), color = Color.LightGray.copy(alpha = 0.5f))

                        // Financial values for this product
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Text(
                                    text = "Argent Vendu",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = String.format("%,.0f FC", item.argentVenduFc),
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF2E7D32)
                                )
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    text = "Valeur Stock Restant",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = String.format("%,.0f FC", item.valeurResteFc),
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = TealGreen
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

// ========================================================
// 3. SECTION: CLÔTURE DE SEMAINE & EXPORT PDF
// ========================================================
@Composable
private fun ClotureSemaineSection(
    items: List<ItemMouvementSemaine>,
    totalVenduFc: Double,
    rate: Double,
    stockValuationFc: Double,
    onCloturer: (String, String) -> Unit
) {
    var titreSemaine by remember { mutableStateOf("") }
    var notes by remember { mutableStateOf("") }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            // Big Action Card: Clôture Semaine
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.EventAvailable, contentDescription = null, tint = Color(0xFF2E7D32), modifier = Modifier.size(28.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "CLÔTURE HEBDOMADAIRE DU SAMEDI",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF2E7D32)
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Figez les résultats de la semaine, calculez automatiquement le total vendu et la valeur restante en boutique, et générez votre rapport PDF officiel prêt pour WhatsApp ou impression.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    OutlinedTextField(
                        value = titreSemaine,
                        onValueChange = { titreSemaine = it },
                        label = { Text("Titre / Période (Optionnel - auto par défaut)") },
                        placeholder = { Text("Ex: Semaine du 05/10 au 10/10/2026") },
                        modifier = Modifier.fillMaxWidth().testTag("input_titre_cloture"),
                        shape = RoundedCornerShape(10.dp)
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    OutlinedTextField(
                        value = notes,
                        onValueChange = { notes = it },
                        label = { Text("Notes ou observations (Optionnel)") },
                        modifier = Modifier.fillMaxWidth().testTag("input_notes_cloture"),
                        shape = RoundedCornerShape(10.dp)
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Button(
                        onClick = { onCloturer(titreSemaine, notes) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp)
                            .testTag("btn_valider_cloture_semaine"),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2E7D32))
                    ) {
                        Icon(Icons.Default.PictureAsPdf, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("VALIDER LA CLÔTURE & EXPORTER EN PDF", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    }
                }
            }
        }

        item {
            // Summary Totals
            Card(
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f))
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(
                        text = "RÉSUMÉ DU BILAN EN COURS",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = BluePrimary
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Argent Total Vendu :", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
                        Text(
                            text = String.format("%,.0f FC ( %.2f $ )", totalVenduFc, if (rate > 0) totalVenduFc / rate else 0.0),
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color(0xFF2E7D32)
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Reste en Boutique :", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
                        Text(
                            text = String.format("%,.0f FC ( %.2f $ )", stockValuationFc, if (rate > 0) stockValuationFc / rate else 0.0),
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = TealGreen
                        )
                    }
                }
            }
        }

        item {
            Text(
                text = "Détail par Code Article (${items.size})",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold
            )
        }

        items(items) { item ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "CODE ${item.code} — ${item.nom}",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = BluePrimary
                        )
                        Text(
                            text = "PV: ${String.format("%,.0f FC", item.prixVenteFc)}",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Stock début: ${item.stockDebut}", style = MaterialTheme.typography.bodySmall)
                        Text("Vendu: ${item.quantiteVendue}", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold, color = Color(0xFF2E7D32))
                        Text("Clôture: ${item.quantiteRestante}", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold, color = BluePrimary)
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "Argent vendu : ${String.format("%,.0f FC", item.argentVenduFc)}",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF2E7D32)
                        )
                        Text(
                            text = "Reste : ${String.format("%,.0f FC", item.valeurResteFc)}",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = TealGreen
                        )
                    }
                }
            }
        }
    }
}

// ========================================================
// 4. SECTION: HISTORIQUE DES CLÔTURES
// ========================================================
@Composable
private fun HistoriqueCloturesSection(
    clotures: List<ClotureSemaineEntity>,
    weeklyItems: List<ItemMouvementSemaine>,
    onExportPdf: (ClotureSemaineEntity) -> Unit
) {
    if (clotures.isEmpty()) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(32.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(Icons.Default.History, contentDescription = null, modifier = Modifier.size(60.dp), tint = Color.LightGray)
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = "Aucune clôture archivée pour le moment.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.Gray,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = "Validez une clôture de semaine pour conserver l'historique et réexporter le PDF à tout moment.",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.Gray,
                    textAlign = TextAlign.Center
                )
            }
        }
    } else {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(clotures) { cloture ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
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
                                text = cloture.titreSemaine,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = BluePrimary
                            )
                            val dStr = SimpleDateFormat("dd/MM/yyyy", Locale.FRANCE).format(Date(cloture.dateClotureTimestamp))
                            Text(text = dStr, style = MaterialTheme.typography.labelSmall, color = Color.Gray)
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Text("Total Vendu :", style = MaterialTheme.typography.labelSmall, color = Color.Gray)
                                Text(
                                    text = String.format("%,.0f FC (%.1f $)", cloture.totalArgentVenduFc, cloture.totalArgentVenduUsd),
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF2E7D32)
                                )
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text("Reste Boutique :", style = MaterialTheme.typography.labelSmall, color = Color.Gray)
                                Text(
                                    text = String.format("%,.0f FC (%.1f $)", cloture.totalValeurResteFc, cloture.totalValeurResteUsd),
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = TealGreen
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        Button(
                            onClick = { onExportPdf(cloture) },
                            modifier = Modifier.fillMaxWidth(),
                            colors = ButtonDefaults.buttonColors(containerColor = BluePrimary)
                        ) {
                            Icon(Icons.Default.PictureAsPdf, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("RÉ-EXPORTER LE PDF & PARTAGER", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

// ========================================================
// DIALOGUE D'ENTRÉE EN STOCK (ACHAT MARCHÉ)
// ========================================================
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StockEntreeDialog(
    produits: List<ProduitEntity>,
    language: String,
    onDismiss: () -> Unit,
    onConfirm: (Long, String, String, Int, Double, Double, String) -> Unit
) {
    var codeArticle by remember { mutableStateOf("") }
    var nomArticle by remember { mutableStateOf("") }
    var quantiteStr by remember { mutableStateOf("") }
    var prixVenteStr by remember { mutableStateOf("") }
    var prixAchatStr by remember { mutableStateOf("") }
    var motif by remember { mutableStateOf("Achat Marché") }
    var selectedProdId by remember { mutableLongStateOf(0L) }
    var showProductDropdown by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onDismiss, modifier = Modifier.size(36.dp)) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Retour")
                }
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "Enregistrer une Entrée en Stock",
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.titleMedium
                )
            }
        },
        text = {
            Column(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = "Quand vous achetez au marché, enregistrez le code, la quantité et le prix de vente.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(10.dp))

                // Quick select from existing product if available
                if (produits.isNotEmpty()) {
                    Box(modifier = Modifier.fillMaxWidth()) {
                        OutlinedButton(
                            onClick = { showProductDropdown = true },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Default.Search, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (selectedProdId > 0L) nomArticle else "Choisir un article existant (ou saisir ci-dessous)"
                            )
                        }
                        DropdownMenu(
                            expanded = showProductDropdown,
                            onDismissRequest = { showProductDropdown = false },
                            modifier = Modifier.fillMaxWidth(0.85f)
                        ) {
                            produits.forEach { p ->
                                DropdownMenuItem(
                                    text = { Text("${p.nom} (Code: ${p.codeBarre.ifBlank { "${p.id}" }})") },
                                    onClick = {
                                        selectedProdId = p.id
                                        nomArticle = p.nom
                                        codeArticle = p.codeBarre
                                        prixVenteStr = "${p.prixVente.toInt()}"
                                        prixAchatStr = "${p.prixAchat.toInt()}"
                                        showProductDropdown = false
                                    }
                                )
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                }

                OutlinedTextField(
                    value = codeArticle,
                    onValueChange = { codeArticle = it },
                    label = { Text("Code de l'article (ex: 2530)") },
                    placeholder = { Text("2530") },
                    modifier = Modifier.fillMaxWidth().testTag("input_code_entree"),
                    singleLine = true,
                    shape = RoundedCornerShape(10.dp)
                )

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = nomArticle,
                    onValueChange = { nomArticle = it },
                    label = { Text("Nom de l'article") },
                    placeholder = { Text("Ex: Huile Simba 5L, Savon...") },
                    modifier = Modifier.fillMaxWidth().testTag("input_nom_entree"),
                    singleLine = true,
                    shape = RoundedCornerShape(10.dp)
                )

                Spacer(modifier = Modifier.height(8.dp))

                Row(modifier = Modifier.fillMaxWidth()) {
                    OutlinedTextField(
                        value = quantiteStr,
                        onValueChange = { quantiteStr = it.filter { c -> c.isDigit() } },
                        label = { Text("Quantité (ex: 12)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f).testTag("input_qte_entree"),
                        singleLine = true,
                        shape = RoundedCornerShape(10.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    OutlinedTextField(
                        value = prixVenteStr,
                        onValueChange = { prixVenteStr = it.filter { c -> c.isDigit() } },
                        label = { Text("Prix Vente FC (ex: 25000)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1.2f).testTag("input_pvente_entree"),
                        singleLine = true,
                        shape = RoundedCornerShape(10.dp)
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = motif,
                    onValueChange = { motif = it },
                    label = { Text("Motif (ex: Achat Marché, Réapprovisionnement)") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    shape = RoundedCornerShape(10.dp)
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val qte = quantiteStr.toIntOrNull() ?: 0
                    val pVente = prixVenteStr.toDoubleOrNull() ?: 0.0
                    val pAchat = prixAchatStr.toDoubleOrNull() ?: 0.0
                    if (nomArticle.isNotBlank() && qte > 0 && pVente > 0) {
                        onConfirm(selectedProdId, codeArticle, nomArticle, qte, pVente, pAchat, motif)
                    }
                },
                enabled = nomArticle.isNotBlank() && (quantiteStr.toIntOrNull() ?: 0) > 0 && (prixVenteStr.toDoubleOrNull() ?: 0.0) > 0,
                colors = ButtonDefaults.buttonColors(containerColor = BluePrimary)
            ) {
                Text("Enregistrer l'Entrée", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            OutlinedButton(onClick = onDismiss) {
                Text("Annuler")
            }
        }
    )
}
