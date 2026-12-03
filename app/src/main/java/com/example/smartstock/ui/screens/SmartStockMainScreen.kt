package com.example.smartstock.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ReceiptLong
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.smartstock.R
import com.example.smartstock.data.model.ShopProfile
import com.example.smartstock.ui.theme.AmberWarning
import com.example.smartstock.ui.theme.BluePrimary
import com.example.smartstock.ui.theme.TealGreen
import com.example.smartstock.ui.viewmodel.ScreenTab
import com.example.smartstock.ui.viewmodel.SmartStockViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SmartStockMainScreen(viewModel: SmartStockViewModel) {
    val currentTab by viewModel.currentTab.collectAsStateWithLifecycle()
    val language by viewModel.language.collectAsStateWithLifecycle()
    val licenseState by viewModel.licenseState.collectAsStateWithLifecycle()
    val userFeedback by viewModel.userFeedback.collectAsStateWithLifecycle()

    val shopProfile by viewModel.shopProfile.collectAsStateWithLifecycle()
    val produits by viewModel.produits.collectAsStateWithLifecycle()
    val clients by viewModel.clients.collectAsStateWithLifecycle()
    val ventes by viewModel.ventes.collectAsStateWithLifecycle()
    val activeDebts by viewModel.activeDebts.collectAsStateWithLifecycle()
    val depenses by viewModel.depenses.collectAsStateWithLifecycle()
    val pertes by viewModel.pertes.collectAsStateWithLifecycle()
    val remboursements by viewModel.remboursements.collectAsStateWithLifecycle()
    val mouvements by viewModel.mouvements.collectAsStateWithLifecycle()
    val clotures by viewModel.clotures.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }
    var showLicenseDialog by remember { mutableStateOf(false) }

    LaunchedEffect(userFeedback) {
        userFeedback?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            viewModel.clearFeedback()
        }
    }

    // Handle back button on sub-screens
    if (currentTab == ScreenTab.ABOUT) {
        BackHandler {
            viewModel.selectTab(ScreenTab.SETTINGS)
        }
    }
    if (currentTab == ScreenTab.STOCK_MOVEMENT) {
        BackHandler {
            viewModel.selectTab(ScreenTab.STOCK)
        }
    }

    if (showLicenseDialog) {
        LicenseDialog(
            licenseState = licenseState,
            language = language,
            onActivate = { code -> viewModel.activateLicense(code) },
            onDismiss = { showLicenseDialog = false }
        )
    }

    BackHandler(enabled = currentTab != ScreenTab.DASHBOARD) {
        viewModel.selectTab(ScreenTab.DASHBOARD)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                navigationIcon = {
                    if (currentTab != ScreenTab.DASHBOARD) {
                        IconButton(
                            onClick = { viewModel.selectTab(ScreenTab.DASHBOARD) },
                            modifier = Modifier.testTag("topbar_back_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Retour au tableau de bord",
                                tint = Color.White
                            )
                        }
                    } else {
                        Image(
                            painter = painterResource(id = R.drawable.img_app_logo),
                            contentDescription = "SmartStock Logo",
                            modifier = Modifier
                                .padding(start = 12.dp, end = 4.dp)
                                .size(36.dp)
                                .clip(RoundedCornerShape(8.dp))
                        )
                    }
                },
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "SmartStock",
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Surface(
                            shape = androidx.compose.foundation.shape.RoundedCornerShape(6.dp),
                            color = if (licenseState.isActivated) TealGreen else Color(0xFFC62828)
                        ) {
                            Text(
                                text = if (licenseState.isActivated) "${licenseState.remainingDays}j" else "EXPIRÉ",
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }
                    }
                },
                actions = {
                    // Language Switch Pill
                    TextButton(
                        onClick = { viewModel.setLanguage(if (language == "FR") "SW" else "FR") },
                        modifier = Modifier.testTag("toggle_language_topbar")
                    ) {
                        Text(
                            text = if (language == "FR") "FR" else "SW",
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }

                    // Mouvement de Stock shortcut
                    IconButton(
                        onClick = { viewModel.selectTab(ScreenTab.STOCK_MOVEMENT) },
                        modifier = Modifier.testTag("topbar_stock_movement_button")
                    ) {
                        Icon(imageVector = Icons.Default.SwapVert, contentDescription = "Mouvements de Stock", tint = Color.White)
                    }

                    // Key / License button
                    IconButton(
                        onClick = { showLicenseDialog = true },
                        modifier = Modifier.testTag("topbar_license_button")
                    ) {
                        Icon(imageVector = Icons.Default.VpnKey, contentDescription = "Licence", tint = Color.White)
                    }

                    // Developer About button
                    IconButton(
                        onClick = { viewModel.selectTab(ScreenTab.ABOUT) },
                        modifier = Modifier.testTag("topbar_about_button")
                    ) {
                        Icon(imageVector = Icons.Default.Info, contentDescription = "À propos", tint = Color.White)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = BluePrimary,
                    titleContentColor = Color.White,
                    actionIconContentColor = Color.White
                )
            )
        },
        bottomBar = {
            if (currentTab != ScreenTab.ABOUT) {
                NavigationBar(containerColor = MaterialTheme.colorScheme.surface) {
                    NavigationBarItem(
                        selected = currentTab == ScreenTab.DASHBOARD,
                        onClick = { viewModel.selectTab(ScreenTab.DASHBOARD) },
                        icon = { Icon(Icons.Default.Dashboard, contentDescription = "Tableau") },
                        label = { Text(if (language == "SW") "Nyumbani" else "Tableau") },
                        modifier = Modifier.testTag("tab_dashboard")
                    )
                    NavigationBarItem(
                        selected = currentTab == ScreenTab.SALES,
                        onClick = { viewModel.selectTab(ScreenTab.SALES) },
                        icon = { Icon(Icons.Default.ShoppingCart, contentDescription = "Vente") },
                        label = { Text(if (language == "SW") "Mauzo" else "Vente") },
                        modifier = Modifier.testTag("tab_sales")
                    )
                    NavigationBarItem(
                        selected = currentTab == ScreenTab.STOCK,
                        onClick = { viewModel.selectTab(ScreenTab.STOCK) },
                        icon = { Icon(Icons.Default.Inventory2, contentDescription = "Stock") },
                        label = { Text("Stock") },
                        modifier = Modifier.testTag("tab_stock")
                    )
                    NavigationBarItem(
                        selected = currentTab == ScreenTab.DEBTS,
                        onClick = { viewModel.selectTab(ScreenTab.DEBTS) },
                        icon = {
                            BadgedBox(
                                badge = {
                                    if (activeDebts.isNotEmpty()) {
                                        Badge(containerColor = Color(0xFFC62828)) {
                                            Text("${activeDebts.size}")
                                        }
                                    }
                                }
                            ) {
                                Icon(Icons.Default.MenuBook, contentDescription = "Dettes")
                            }
                        },
                        label = { Text(if (language == "SW") "Madeni" else "Dettes") },
                        modifier = Modifier.testTag("tab_debts")
                    )
                    NavigationBarItem(
                        selected = currentTab == ScreenTab.FINANCES,
                        onClick = { viewModel.selectTab(ScreenTab.FINANCES) },
                        icon = { Icon(Icons.AutoMirrored.Filled.ReceiptLong, contentDescription = "Comptabilité") },
                        label = { Text(if (language == "SW") "Fedha" else "Bilan") },
                        modifier = Modifier.testTag("tab_finances")
                    )
                    NavigationBarItem(
                        selected = currentTab == ScreenTab.SETTINGS,
                        onClick = { viewModel.selectTab(ScreenTab.SETTINGS) },
                        icon = { Icon(Icons.Default.Settings, contentDescription = "Réglages") },
                        label = { Text(if (language == "SW") "Mipangilio" else "Réglages") },
                        modifier = Modifier.testTag("tab_settings")
                    )
                }
            }
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when (currentTab) {
                ScreenTab.DASHBOARD -> TableauDeBordScreen(
                    shopProfile = shopProfile,
                    ventes = ventes,
                    produits = produits,
                    activeDebts = activeDebts,
                    licenseState = licenseState,
                    language = language,
                    onNavigateToSales = { viewModel.selectTab(ScreenTab.SALES) },
                    onNavigateToStock = { viewModel.selectTab(ScreenTab.STOCK) },
                    onNavigateToStockMovement = { viewModel.selectTab(ScreenTab.STOCK_MOVEMENT) },
                    onNavigateToDebts = { viewModel.selectTab(ScreenTab.DEBTS) },
                    onNavigateToLicense = { showLicenseDialog = true }
                )
                ScreenTab.SALES -> VenteScreen(
                    produits = produits,
                    clients = clients,
                    shopProfile = shopProfile,
                    language = language,
                    onBack = { viewModel.selectTab(ScreenTab.DASHBOARD) },
                    onNavigateToStock = { viewModel.selectTab(ScreenTab.STOCK) },
                    onEnregistrerVente = { prod, qte, type, cId, acompte, onDone ->
                        viewModel.enregistrerVente(prod, qte, type, cId, acompte, onDone)
                    },
                    onEnregistrerVenteCreditDirect = { prod, qte, nom, tel, acompte, onDone ->
                        viewModel.enregistrerVenteCreditDirect(prod, qte, nom, tel, acompte, onDone)
                    },
                    onAddClient = { nom, tel, adr, plaf ->
                        viewModel.ajouterClient(nom, tel, adr, plaf)
                    }
                )
                ScreenTab.STOCK -> StockScreen(
                    produits = produits,
                    language = language,
                    onBack = { viewModel.selectTab(ScreenTab.DASHBOARD) },
                    onNavigateToStockMovement = { viewModel.selectTab(ScreenTab.STOCK_MOVEMENT) },
                    onAddProduct = { n, c, pa, pv, q, d, cat ->
                        viewModel.ajouterProduit(n, c, pa, pv, q, d, cat)
                    },
                    onEditProduct = { p -> viewModel.modifierProduit(p) },
                    onDeleteProduct = { p -> viewModel.supprimerProduit(p) }
                )
                ScreenTab.STOCK_MOVEMENT -> MouvementStockScreen(
                    viewModel = viewModel,
                    produits = produits,
                    mouvements = mouvements,
                    clotures = clotures,
                    language = language,
                    onBack = { viewModel.selectTab(ScreenTab.STOCK) }
                )
                ScreenTab.DEBTS -> DettesScreen(
                    activeDebts = activeDebts,
                    clients = clients,
                    produits = produits,
                    remboursements = remboursements,
                    language = language,
                    onBack = { viewModel.selectTab(ScreenTab.DASHBOARD) },
                    onRecordRepayment = { v, montant, note ->
                        viewModel.enregistrerRemboursement(v, montant, note)
                    }
                )
                ScreenTab.FINANCES -> FinancesScreen(
                    shopProfile = shopProfile,
                    ventes = ventes,
                    depenses = depenses,
                    pertes = pertes,
                    produits = produits,
                    language = language,
                    onBack = { viewModel.selectTab(ScreenTab.DASHBOARD) },
                    onAddExpense = { t, m, c, n -> viewModel.ajouterDepense(t, m, c, n) },
                    onDeleteExpense = { d -> viewModel.supprimerDepense(d) },
                    onAddPerteStock = { pId, qte, motif -> viewModel.enregistrerPerteStock(pId, qte, motif) },
                    onExportPdf = { viewModel.generateFinancialReportPdf() }
                )
                ScreenTab.SETTINGS -> SettingsScreen(
                    shopProfile = shopProfile,
                    licenseState = licenseState,
                    language = language,
                    onBack = { viewModel.selectTab(ScreenTab.DASHBOARD) },
                    onLanguageChange = { lang -> viewModel.setLanguage(lang) },
                    onUpdateProfile = { prof -> viewModel.updateShopProfile(prof) },
                    onOpenLicenseDialog = { showLicenseDialog = true },
                    onNavigateToAbout = { viewModel.selectTab(ScreenTab.ABOUT) },
                    onResetData = { viewModel.reinitialiserDonnees() }
                )
                ScreenTab.ABOUT -> AboutScreen(
                    language = language,
                    onBack = { viewModel.selectTab(ScreenTab.SETTINGS) }
                )
            }
        }
    }
}
