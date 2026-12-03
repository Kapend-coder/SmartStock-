package com.example.smartstock.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.smartstock.data.model.ClientEntity
import com.example.smartstock.data.model.ProduitEntity
import com.example.smartstock.data.model.ShopProfile
import com.example.smartstock.data.model.VenteEntity
import com.example.smartstock.ui.theme.AmberWarning
import com.example.smartstock.ui.theme.BluePrimary
import com.example.smartstock.ui.theme.RedDanger
import com.example.smartstock.ui.theme.TealGreen

@Composable
fun VenteScreen(
    produits: List<ProduitEntity>,
    clients: List<ClientEntity>,
    shopProfile: ShopProfile?,
    language: String,
    onBack: () -> Unit = {},
    onNavigateToStock: () -> Unit = {},
    onEnregistrerVente: (ProduitEntity, Int, String, Long?, Double, (VenteEntity) -> Unit) -> Unit,
    onEnregistrerVenteCreditDirect: (ProduitEntity, Int, String, String, Double, (VenteEntity) -> Unit) -> Unit = { _, _, _, _, _, _ -> },
    onAddClient: (String, String, String, Double) -> Unit
) {
    val rate = shopProfile?.tauxUsdCdf ?: 2850.0

    var searchQuery by remember { mutableStateOf("") }
    var selectedProduct by remember { mutableStateOf<ProduitEntity?>(null) }
    var quantity by remember { mutableIntStateOf(1) }

    var showCreditDialog by remember { mutableStateOf(false) }
    var selectedClientForCredit by remember { mutableStateOf<ClientEntity?>(null) }
    var acompteText by remember { mutableStateOf("0") }

    var showScannerDialog by remember { mutableStateOf(false) }
    var showReceiptDialog by remember { mutableStateOf(false) }
    var lastSavedVente by remember { mutableStateOf<VenteEntity?>(null) }
    var showNewClientDialog by remember { mutableStateOf(false) }

    // Filter products
    val filteredProducts = remember(searchQuery, produits) {
        if (searchQuery.isBlank()) produits
        else produits.filter {
            it.nom.contains(searchQuery, ignoreCase = true) ||
                    it.codeBarre.contains(searchQuery, ignoreCase = true)
        }
    }

    if (showScannerDialog) {
        BarcodeScannerDialog(
            language = language,
            onBarcodeDetected = { scannedCode ->
                searchQuery = scannedCode
                val found = produits.find { it.codeBarre.equals(scannedCode, ignoreCase = true) }
                if (found != null) {
                    selectedProduct = found
                    quantity = 1
                }
            },
            onDismiss = { showScannerDialog = false }
        )
    }

    if (showReceiptDialog && lastSavedVente != null) {
        ReceiptDialog(
            vente = lastSavedVente!!,
            produit = selectedProduct,
            clientName = selectedClientForCredit?.nom,
            shopProfile = shopProfile ?: ShopProfile(),
            language = language,
            onDismiss = {
                showReceiptDialog = false
                selectedProduct = null
                quantity = 1
                selectedClientForCredit = null
                acompteText = "0"
            }
        )
    }

    // New Client Dialog
    if (showNewClientDialog) {
        var newName by remember { mutableStateOf("") }
        var newPhone by remember { mutableStateOf("") }
        var newAddress by remember { mutableStateOf("") }
        var newCreditLimit by remember { mutableStateOf("200000") }

        AlertDialog(
            onDismissRequest = { showNewClientDialog = false },
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = { showNewClientDialog = false },
                        modifier = Modifier.size(36.dp).testTag("new_client_top_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Retour"
                        )
                    }
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (language == "SW") "Mteja Mpya (Nouveau Client)" else "Nouveau Client Débiteur",
                        fontWeight = FontWeight.Bold
                    )
                }
            },
            text = {
                Column {
                    OutlinedTextField(
                        value = newName,
                        onValueChange = { newName = it },
                        label = { Text("Nom complet du client *") },
                        modifier = Modifier.fillMaxWidth().testTag("new_client_name_input"),
                        singleLine = true
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = newPhone,
                        onValueChange = { newPhone = it },
                        label = { Text("Téléphone (Ex: +243...)") },
                        modifier = Modifier.fillMaxWidth().testTag("new_client_phone_input"),
                        singleLine = true
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = newAddress,
                        onValueChange = { newAddress = it },
                        label = { Text("Adresse / Quartier") },
                        modifier = Modifier.fillMaxWidth().testTag("new_client_address_input"),
                        singleLine = true
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = newCreditLimit,
                        onValueChange = { newCreditLimit = it },
                        label = { Text("Plafond de crédit autorisé (FC)") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (newName.isNotBlank()) {
                            val limit = newCreditLimit.toDoubleOrNull() ?: 200000.0
                            onAddClient(newName, newPhone, newAddress, limit)
                            showNewClientDialog = false
                        }
                    },
                    modifier = Modifier.testTag("submit_new_client_button")
                ) {
                    Text(if (language == "SW") "Hifadhi Mteja" else "Enregistrer Client")
                }
            },
            dismissButton = {
                OutlinedButton(
                    onClick = { showNewClientDialog = false },
                    modifier = Modifier.testTag("dismiss_new_client_button")
                ) {
                    Icon(imageVector = Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(if (language == "SW") "Rudi / Ghairi" else "Retour / Annuler")
                }
            }
        )
    }

    // Dialog for Credit Sale Validation
    if (showCreditDialog && selectedProduct != null) {
        val prod = selectedProduct!!
        val totalAmount = prod.prixVente * quantity
        val acompteVal = acompteText.toDoubleOrNull() ?: 0.0
        val resteDu = if (totalAmount > acompteVal) totalAmount - acompteVal else 0.0
        var directClientName by remember { mutableStateOf("") }
        var directClientPhone by remember { mutableStateOf("") }

        AlertDialog(
            onDismissRequest = { showCreditDialog = false },
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = { showCreditDialog = false },
                        modifier = Modifier.size(36.dp).testTag("credit_dialog_top_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Retour",
                            tint = RedDanger
                        )
                    }
                    Spacer(modifier = Modifier.width(6.dp))
                    Icon(imageVector = Icons.Default.AccountBalanceWallet, contentDescription = null, tint = RedDanger)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (language == "SW") "Mauzo kwa Mkopo (Valider à Crédit)" else "Valider la Vente à Crédit",
                        fontWeight = FontWeight.Bold,
                        color = RedDanger
                    )
                }
            },
            text = {
                Column(modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState())) {
                    // Summary Box
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(
                                text = "${prod.nom} (x$quantity)",
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = "Total Marchandise : ${String.format("%,.0f", totalAmount)} FC",
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp,
                                color = BluePrimary
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // Client Selection Row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = if (language == "SW") "Mteja Anayedaiwa * :" else "Client Débiteur * :",
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 14.sp
                        )
                        if (selectedClientForCredit != null) {
                            TextButton(onClick = { selectedClientForCredit = null }) {
                                Text("Changer", fontSize = 12.sp)
                            }
                        }
                    }

                    if (clients.isNotEmpty()) {
                        Text(
                            text = "Sélectionner un client existant :",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Row(modifier = Modifier.fillMaxWidth()) {
                            clients.take(4).forEach { cl ->
                                FilterChip(
                                    selected = selectedClientForCredit?.id == cl.id,
                                    onClick = {
                                        selectedClientForCredit = cl
                                        directClientName = ""
                                    },
                                    label = { Text(cl.nom) },
                                    modifier = Modifier.padding(end = 4.dp)
                                )
                            }
                        }
                    }

                    if (selectedClientForCredit != null) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = Color(0xFFE8F5E9),
                            modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)
                        ) {
                            Row(modifier = Modifier.padding(8.dp), verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.CheckCircle, contentDescription = null, tint = TealGreen, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "${selectedClientForCredit!!.nom} (${selectedClientForCredit!!.telephone.ifBlank { "Sans tél" }})",
                                    color = TealGreen,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    } else {
                        // Direct Client Name Input if none selected
                        Spacer(modifier = Modifier.height(4.dp))
                        OutlinedTextField(
                            value = directClientName,
                            onValueChange = { directClientName = it },
                            label = { Text("Nom du client débiteur *") },
                            placeholder = { Text("Ex: M. Jean Kabila") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth().testTag("credit_direct_client_name")
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        OutlinedTextField(
                            value = directClientPhone,
                            onValueChange = { directClientPhone = it },
                            label = { Text("Téléphone du client (optionnel)") },
                            placeholder = { Text("+243...") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth().testTag("credit_direct_client_phone")
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // Down payment field
                    OutlinedTextField(
                        value = acompteText,
                        onValueChange = { acompteText = it },
                        label = { Text("Acompte versé immédiatement (FC)") },
                        placeholder = { Text("0 si aucun versement") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("credit_acompte_input")
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = Color(0xFFFFEBEE),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(10.dp)) {
                            Text(
                                text = "Reste dû (inscrit en Dette) :",
                                style = MaterialTheme.typography.labelSmall,
                                color = RedDanger
                            )
                            Text(
                                text = "${String.format("%,.0f", resteDu)} FC",
                                color = RedDanger,
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp
                            )
                        }
                    }
                }
            },
            confirmButton = {
                val canValidate = selectedClientForCredit != null || directClientName.isNotBlank()
                Button(
                    onClick = {
                        val acompte = acompteText.toDoubleOrNull() ?: 0.0
                        if (selectedClientForCredit != null) {
                            onEnregistrerVente(prod, quantity, "CREDIT", selectedClientForCredit?.id, acompte) { saved ->
                                lastSavedVente = saved
                                showCreditDialog = false
                                showReceiptDialog = true
                            }
                        } else if (directClientName.isNotBlank()) {
                            onEnregistrerVenteCreditDirect(prod, quantity, directClientName.trim(), directClientPhone.trim(), acompte) { saved ->
                                lastSavedVente = saved
                                showCreditDialog = false
                                showReceiptDialog = true
                            }
                        }
                    },
                    enabled = canValidate,
                    colors = ButtonDefaults.buttonColors(containerColor = RedDanger),
                    modifier = Modifier.testTag("confirm_credit_sale_button")
                ) {
                    Icon(imageVector = Icons.Default.Check, contentDescription = null)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(if (language == "SW") "Valider kwa Mkopo" else "Valider à Crédit", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                OutlinedButton(
                    onClick = { showCreditDialog = false },
                    modifier = Modifier.testTag("dismiss_credit_sale_button")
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
            .testTag("vente_screen")
    ) {
        // Top Header with Return Button
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier.testTag("vente_back_button")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Retour",
                    tint = MaterialTheme.colorScheme.onBackground
                )
            }
            Text(
                text = if (language == "SW") "Mauzo ya Bidhaa (Caisse)" else "Vente des Marchandises",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Search & Barcode Scan Row
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                modifier = Modifier
                    .weight(1f)
                    .testTag("search_product_input"),
                placeholder = {
                    Text(if (language == "SW") "Tafuta bidhaa au msimbo..." else "Rechercher produit ou code-barres...")
                },
                leadingIcon = { Icon(imageVector = Icons.Default.Search, contentDescription = null) },
                singleLine = true,
                shape = RoundedCornerShape(12.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            IconButton(
                onClick = { showScannerDialog = true },
                modifier = Modifier
                    .background(BluePrimary, RoundedCornerShape(12.dp))
                    .size(52.dp)
                    .testTag("open_scanner_button")
            ) {
                Icon(
                    imageVector = Icons.Default.QrCodeScanner,
                    contentDescription = "Scanner",
                    tint = Color.White
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Selected Product Detail & Dual Validation Action Pane
        selectedProduct?.let { prod ->
            val totalCalculated = prod.prixVente * quantity

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("pos_cart_card"),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    // Header of Selected Product with Return/Close action
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = prod.nom,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = BluePrimary
                            )
                            Text(
                                text = "Prix unitaire : ${String.format("%,.0f", prod.prixVente)} FC (≈ ${String.format("%.2f", prod.prixVente / rate)} $)",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        TextButton(
                            onClick = { selectedProduct = null },
                            modifier = Modifier.testTag("unselect_product_button")
                        ) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(if (language == "SW") "Rudi" else "Retour")
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // Quantity Selector
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = if (language == "SW") "Kiasi cha Kuuza :" else "Quantité à Vendre :",
                            fontWeight = FontWeight.SemiBold
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(
                                onClick = { if (quantity > 1) quantity-- },
                                modifier = Modifier
                                    .size(36.dp)
                                    .background(MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(8.dp))
                            ) {
                                Text("-", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                            }
                            Text(
                                text = "$quantity",
                                modifier = Modifier.padding(horizontal = 16.dp),
                                fontWeight = FontWeight.Bold,
                                fontSize = 18.sp
                            )
                            IconButton(
                                onClick = { if (quantity < prod.quantiteStock) quantity++ },
                                modifier = Modifier
                                    .size(36.dp)
                                    .background(MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(8.dp))
                            ) {
                                Text("+", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Total Calculation Banner
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "TOTAL À PAYER :",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    text = "${String.format("%,.0f", totalCalculated)} FC",
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = BluePrimary
                                )
                                Text(
                                    text = "≈ ${String.format("%.2f", totalCalculated / rate)} $",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // DUAL VALIDATION BUTTONS: AU COMPTANT vs A CREDIT
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        // Button 1: Valider au Comptant
                        Button(
                            onClick = {
                                onEnregistrerVente(prod, quantity, "CASH", null, totalCalculated) { saved ->
                                    lastSavedVente = saved
                                    showReceiptDialog = true
                                }
                            },
                            modifier = Modifier
                                .weight(1f)
                                .height(52.dp)
                                .testTag("validate_cash_sale_button"),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = TealGreen)
                        ) {
                            Icon(imageVector = Icons.Default.Payments, contentDescription = null)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (language == "SW") "Valider Taslimu (Comptant)" else "Valider au Comptant",
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp
                            )
                        }

                        // Button 2: Valider à Crédit
                        Button(
                            onClick = {
                                acompteText = "0"
                                showCreditDialog = true
                            },
                            modifier = Modifier
                                .weight(1f)
                                .height(52.dp)
                                .testTag("validate_credit_sale_button"),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = AmberWarning)
                        ) {
                            Icon(imageVector = Icons.Default.AccountBalanceWallet, contentDescription = null, tint = Color.Black)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (language == "SW") "Valider kwa Mkopo (Crédit)" else "Valider à Crédit",
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                color = Color.Black
                            )
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
        }

        // Product Catalog Section
        Text(
            text = if (language == "SW") "Chagua Bidhaa ya Kuuza :" else "Catalogue des Marchandises en Stock :",
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onBackground
        )

        Spacer(modifier = Modifier.height(6.dp))

        if (produits.isEmpty()) {
            // Empty State: Stock Vierge
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 16.dp)
                    .testTag("empty_stock_notice"),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        imageVector = Icons.Default.Inventory2,
                        contentDescription = null,
                        modifier = Modifier.size(54.dp),
                        tint = BluePrimary
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = if (language == "SW") "Stoo Iko Tupu (Haina Bidhaa)" else "Stock Vierge — Aucun Produit",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = if (language == "SW") "Hakuna bidhaa ya kuuza kwa sasa. Tafadhali nenda kwenye kichupo cha 'Stock' ili uweke bidhaa zako."
                        else "Votre inventaire est vierge. Veuillez enregistrer vos marchandises dans l'onglet 'Stock' pour commencer à effectuer des ventes.",
                        style = MaterialTheme.typography.bodySmall,
                        textAlign = TextAlign.Center,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    Button(
                        onClick = onNavigateToStock,
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = BluePrimary)
                    ) {
                        Icon(imageVector = Icons.Default.Add, contentDescription = null)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(if (language == "SW") "Nenda kwenye Stock" else "Ajouter des Produits au Stock")
                    }
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                items(filteredProducts) { item ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp)
                            .clickable {
                                selectedProduct = item
                                quantity = 1
                            }
                            .testTag("product_item_${item.id}"),
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = if (selectedProduct?.id == item.id) MaterialTheme.colorScheme.primaryContainer
                            else MaterialTheme.colorScheme.surface
                        ),
                        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = item.nom,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "Code : ${item.codeBarre.ifEmpty { "N/A" }} • Cat : ${item.categorie}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }

                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    text = "${String.format("%,.0f", item.prixVente)} FC",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = BluePrimary
                                )
                                val isLow = item.quantiteStock <= 5
                                Text(
                                    text = "Stock: ${item.quantiteStock}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = if (isLow) AmberWarning else TealGreen,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
