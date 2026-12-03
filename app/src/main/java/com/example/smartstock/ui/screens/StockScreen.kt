package com.example.smartstock.ui.screens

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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.smartstock.data.model.ProduitEntity
import com.example.smartstock.ui.theme.AmberWarning
import com.example.smartstock.ui.theme.BluePrimary
import com.example.smartstock.ui.theme.RedDanger
import com.example.smartstock.ui.theme.TealGreen

@Composable
fun StockScreen(
    produits: List<ProduitEntity>,
    language: String,
    onBack: () -> Unit = {},
    onNavigateToStockMovement: () -> Unit = {},
    onAddProduct: (String, String, Double, Double, Int, String, String) -> Unit,
    onEditProduct: (ProduitEntity) -> Unit,
    onDeleteProduct: (ProduitEntity) -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }
    var showAddDialog by remember { mutableStateOf(false) }
    var productToEdit by remember { mutableStateOf<ProduitEntity?>(null) }
    var productToDelete by remember { mutableStateOf<ProduitEntity?>(null) }

    val filteredList = remember(searchQuery, produits) {
        if (searchQuery.isBlank()) produits
        else produits.filter {
            it.nom.contains(searchQuery, ignoreCase = true) ||
                    it.codeBarre.contains(searchQuery, ignoreCase = true) ||
                    it.categorie.contains(searchQuery, ignoreCase = true)
        }
    }

    // Add Product Dialog
    if (showAddDialog) {
        ProductFormDialog(
            title = if (language == "SW") "Ongeza Bidhaa Mpya" else "Ajouter un Produit",
            language = language,
            initialProduct = null,
            onDismiss = { showAddDialog = false },
            onConfirm = { nom, code, pAchat, pVente, qte, dev, cat ->
                onAddProduct(nom, code, pAchat, pVente, qte, dev, cat)
                showAddDialog = false
            }
        )
    }

    // Edit Product Dialog
    productToEdit?.let { prod ->
        ProductFormDialog(
            title = if (language == "SW") "Badilisha Bidhaa" else "Modifier le Produit",
            language = language,
            initialProduct = prod,
            onDismiss = { productToEdit = null },
            onConfirm = { nom, code, pAchat, pVente, qte, dev, cat ->
                onEditProduct(
                    prod.copy(
                        nom = nom,
                        codeBarre = code,
                        prixAchat = pAchat,
                        prixVente = pVente,
                        quantiteStock = qte,
                        devise = dev,
                        categorie = cat
                    )
                )
                productToEdit = null
            }
        )
    }

    // Delete Confirmation Dialog
    productToDelete?.let { prod ->
        AlertDialog(
            onDismissRequest = { productToDelete = null },
            title = {
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = { productToDelete = null },
                        modifier = Modifier.size(36.dp).testTag("delete_dialog_top_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Retour"
                        )
                    }
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (language == "SW") "Kufuta Bidhaa" else "Supprimer le Produit",
                        fontWeight = FontWeight.Bold
                    )
                }
            },
            text = {
                Text(
                    text = if (language == "SW") "Je, una uhakika unataka kufuta '${prod.nom}' kwenye duka?"
                    else "Êtes-vous sûr de vouloir supprimer définitivement '${prod.nom}' du stock ?"
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        onDeleteProduct(prod)
                        productToDelete = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = RedDanger),
                    modifier = Modifier.testTag("confirm_delete_product")
                ) {
                    Text(if (language == "SW") "Futa" else "Supprimer", color = Color.White)
                }
            },
            dismissButton = {
                OutlinedButton(
                    onClick = { productToDelete = null },
                    modifier = Modifier.testTag("dismiss_delete_product")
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
            .testTag("stock_screen")
    ) {
        // Header with Back Button & Add Button
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.testTag("stock_back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Retour",
                        tint = MaterialTheme.colorScheme.onBackground
                    )
                }
                Spacer(modifier = Modifier.width(4.dp))
                Column {
                    Text(
                        text = if (language == "SW") "Usimamizi wa Stock" else "Gestion du Stock",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = BluePrimary
                    )
                    Text(
                        text = "${produits.size} articles en inventaire",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            Button(
                onClick = { showAddDialog = true },
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = TealGreen),
                modifier = Modifier.testTag("add_product_button")
            ) {
                Icon(imageVector = Icons.Default.Add, contentDescription = null)
                Spacer(modifier = Modifier.width(4.dp))
                Text(if (language == "SW") "Ongeza" else "Ajouter")
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Quick Link to Stock Movement & Weekly Closing
        Button(
            onClick = onNavigateToStockMovement,
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .testTag("btn_go_mouvements_cloture"),
            shape = RoundedCornerShape(10.dp),
            colors = ButtonDefaults.buttonColors(containerColor = BluePrimary)
        ) {
            Icon(Icons.Default.SwapVert, contentDescription = null)
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = if (language == "SW") "Mwendo wa Stock & Kufunga Juma" else "MOUVEMENT DE STOCK & CLÔTURE HEBDOMADAIRE",
                fontWeight = FontWeight.Bold,
                fontSize = 12.sp
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Search Bar
        OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            modifier = Modifier
                .fillMaxWidth()
                .testTag("stock_search_input"),
            placeholder = { Text(if (language == "SW") "Tafuta bidhaa..." else "Rechercher un produit...") },
            leadingIcon = { Icon(imageVector = Icons.Default.Search, contentDescription = null) },
            singleLine = true,
            shape = RoundedCornerShape(12.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = MaterialTheme.colorScheme.onSurface,
                unfocusedTextColor = MaterialTheme.colorScheme.onSurface
            )
        )

        Spacer(modifier = Modifier.height(12.dp))

        if (produits.isEmpty()) {
            // Empty State: Stock Vierge
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 16.dp)
                    .testTag("stock_empty_card"),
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
                        text = if (language == "SW") "Stock Iko Tupu (Vierge)" else "Stock Vierge — Aucun Article",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = if (language == "SW") "Hujajaza bidhaa bado. Bofya kitufe cha '+ Ongeza' hapo juu ili kuingiza bidhaa zako za kwanza."
                        else "Votre inventaire est entièrement vierge. Cliquez sur le bouton vert '+ Ajouter' ci-dessus pour enregistrer vos premiers produits.",
                        style = MaterialTheme.typography.bodySmall,
                        textAlign = TextAlign.Center,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    Button(
                        onClick = { showAddDialog = true },
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = TealGreen)
                    ) {
                        Icon(imageVector = Icons.Default.Add, contentDescription = null)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(if (language == "SW") "+ Ongeza Bidhaa" else "+ Ajouter un Produit")
                    }
                }
            }
        } else {
            // Product List
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                items(filteredList) { item ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp)
                        .testTag("stock_card_${item.id}"),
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
                                    text = item.nom,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "Code: ${item.codeBarre.ifEmpty { "N/A" }} • Catégorie: ${item.categorie}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            // Low Stock Badge
                            val isLow = item.quantiteStock <= 5
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = if (isLow) Color(0xFFFFEBEE) else Color(0xFFE8F5E9)
                            ) {
                                Text(
                                    text = "Qté: ${item.quantiteStock}",
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                    fontWeight = FontWeight.Bold,
                                    color = if (isLow) RedDanger else TealGreen,
                                    fontSize = 13.sp
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = "Prix d'achat : ${String.format("%,.0f", item.prixAchat)} FC",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = "Prix de vente : ${String.format("%,.0f", item.prixVente)} FC",
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = BluePrimary
                                )
                            }

                            // Edit & Delete Action Buttons
                            Row {
                                IconButton(
                                    onClick = { productToEdit = item },
                                    modifier = Modifier.testTag("edit_product_${item.id}")
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Edit,
                                        contentDescription = "Modifier",
                                        tint = TealGreen
                                    )
                                }
                                IconButton(
                                    onClick = { productToDelete = item },
                                    modifier = Modifier.testTag("delete_product_${item.id}")
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Delete,
                                        contentDescription = "Supprimer",
                                        tint = RedDanger
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
}

@Composable
fun ProductFormDialog(
    title: String,
    language: String,
    initialProduct: ProduitEntity?,
    onDismiss: () -> Unit,
    onConfirm: (String, String, Double, Double, Int, String, String) -> Unit
) {
    var nom by remember { mutableStateOf(initialProduct?.nom ?: "") }
    var codeBarre by remember { mutableStateOf(initialProduct?.codeBarre ?: "") }
    var prixAchatStr by remember { mutableStateOf(initialProduct?.prixAchat?.toString() ?: "") }
    var prixVenteStr by remember { mutableStateOf(initialProduct?.prixVente?.toString() ?: "") }
    var quantiteStr by remember { mutableStateOf(initialProduct?.quantiteStock?.toString() ?: "1") }
    var categorie by remember { mutableStateOf(initialProduct?.categorie ?: "Alimentation") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.size(36.dp).testTag("product_form_top_back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Retour"
                    )
                }
                Spacer(modifier = Modifier.width(6.dp))
                Text(text = title, fontWeight = FontWeight.Bold)
            }
        },
        text = {
            Column(modifier = Modifier.fillMaxWidth()) {
                OutlinedTextField(
                    value = nom,
                    onValueChange = { nom = it },
                    label = { Text("Nom du produit *") },
                    modifier = Modifier.fillMaxWidth().testTag("product_name_input"),
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = MaterialTheme.colorScheme.onSurface,
                        unfocusedTextColor = MaterialTheme.colorScheme.onSurface
                    )
                )
                Spacer(modifier = Modifier.height(6.dp))
                OutlinedTextField(
                    value = codeBarre,
                    onValueChange = { codeBarre = it },
                    label = { Text("Code-barres / Référence") },
                    modifier = Modifier.fillMaxWidth().testTag("product_barcode_input"),
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = MaterialTheme.colorScheme.onSurface,
                        unfocusedTextColor = MaterialTheme.colorScheme.onSurface
                    )
                )
                Spacer(modifier = Modifier.height(6.dp))
                Row(modifier = Modifier.fillMaxWidth()) {
                    OutlinedTextField(
                        value = prixAchatStr,
                        onValueChange = { prixAchatStr = it },
                        label = { Text("Prix Achat (FC)") },
                        modifier = Modifier.weight(1f).testTag("product_buy_price_input"),
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = MaterialTheme.colorScheme.onSurface,
                            unfocusedTextColor = MaterialTheme.colorScheme.onSurface
                        )
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    OutlinedTextField(
                        value = prixVenteStr,
                        onValueChange = { prixVenteStr = it },
                        label = { Text("Prix Vente (FC) *") },
                        modifier = Modifier.weight(1f).testTag("product_sell_price_input"),
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = MaterialTheme.colorScheme.onSurface,
                            unfocusedTextColor = MaterialTheme.colorScheme.onSurface
                        )
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                Row(modifier = Modifier.fillMaxWidth()) {
                    OutlinedTextField(
                        value = quantiteStr,
                        onValueChange = { quantiteStr = it },
                        label = { Text("Quantité en stock") },
                        modifier = Modifier.weight(1f).testTag("product_quantity_input"),
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = MaterialTheme.colorScheme.onSurface,
                            unfocusedTextColor = MaterialTheme.colorScheme.onSurface
                        )
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    OutlinedTextField(
                        value = categorie,
                        onValueChange = { categorie = it },
                        label = { Text("Catégorie") },
                        modifier = Modifier.weight(1f),
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = MaterialTheme.colorScheme.onSurface,
                            unfocusedTextColor = MaterialTheme.colorScheme.onSurface
                        )
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val pAchat = prixAchatStr.toDoubleOrNull() ?: 0.0
                    val pVente = prixVenteStr.toDoubleOrNull() ?: 0.0
                    val qte = quantiteStr.toIntOrNull() ?: 0
                    if (nom.isNotBlank() && pVente > 0) {
                        onConfirm(nom, codeBarre, pAchat, pVente, qte, "CDF", categorie)
                    }
                },
                modifier = Modifier.testTag("submit_product_form")
            ) {
                Text(if (language == "SW") "Hifadhi" else "Enregistrer")
            }
        },
        dismissButton = {
            OutlinedButton(
                onClick = onDismiss,
                modifier = Modifier.testTag("dismiss_product_form")
            ) {
                Icon(imageVector = Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text(if (language == "SW") "Rudi / Ghairi" else "Retour / Annuler")
            }
        }
    )
}
