package com.example.smartstock.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.layout.*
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
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.smartstock.domain.license.CloudLicenseManager
import com.example.smartstock.domain.license.LicenseState
import com.example.smartstock.ui.theme.BluePrimary
import com.example.smartstock.ui.theme.TealGreen

@Composable
fun LicenseDialog(
    licenseState: LicenseState,
    language: String,
    onActivate: (String) -> CloudLicenseManager.ActivationResult,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    var inputCode by remember { mutableStateOf("") }
    var isPasswordVisible by remember { mutableStateOf(false) }
    var activationMessage by remember { mutableStateOf<String?>(null) }
    var isError by remember { mutableStateOf(false) }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp)
                .testTag("license_dialog"),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = onDismiss,
                            modifier = Modifier.testTag("close_license_dialog")
                        ) {
                            Icon(imageVector = Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Retour")
                        }
                        Text(
                            text = if (language == "SW") "Uwezeshaji wa SmartStock" else "Activation Licence SmartStock",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = BluePrimary
                        )
                    }
                    TextButton(onClick = onDismiss) {
                        Text(if (language == "SW") "Rudi" else "Retour", fontWeight = FontWeight.Bold)
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // License Info Badge
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    color = if (licenseState.isActivated) Color(0xFFE8F5E9) else Color(0xFFFFEBEE)
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(
                            text = if (licenseState.isActivated) {
                                if (language == "SW") "Hali: Imeamilishwa (${licenseState.remainingDays} siku zilizobaki)"
                                else "Statut : Active (${licenseState.remainingDays} jours restants)"
                            } else {
                                if (language == "SW") "Hali: Imeisha Muda! Tafadhali weka msimbo mpya."
                                else "Statut : Expirée ! Saisissez un nouveau code d'activation."
                            },
                            fontWeight = FontWeight.Bold,
                            color = if (licenseState.isActivated) Color(0xFF2E7D32) else Color(0xFFC62828),
                            fontSize = 13.sp
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Cycle Actif : ${licenseState.currentCycle} • Codes utilisés : ${licenseState.usedCodesCountInCycle} / 5 000",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Secure Input Field with Eye Toggle
                OutlinedTextField(
                    value = inputCode,
                    onValueChange = {
                        inputCode = it
                        activationMessage = null
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("license_code_input"),
                    label = {
                        Text(if (language == "SW") "Weka Msimbo wa Usalama (Code)" else "Entrez votre Clé d'Activation")
                    },
                    placeholder = { Text("Ex: STK-0001-K243") },
                    singleLine = true,
                    visualTransformation = if (isPasswordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                    trailingIcon = {
                        IconButton(
                            onClick = { isPasswordVisible = !isPasswordVisible },
                            modifier = Modifier.testTag("toggle_password_visibility")
                        ) {
                            Icon(
                                imageVector = if (isPasswordVisible) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                                contentDescription = if (isPasswordVisible) "Masquer code" else "Afficher code"
                            )
                        }
                    },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = MaterialTheme.colorScheme.onSurface,
                        unfocusedTextColor = MaterialTheme.colorScheme.onSurface,
                        focusedBorderColor = BluePrimary,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outline
                    ),
                    shape = RoundedCornerShape(12.dp)
                )

                activationMessage?.let { msg ->
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = msg,
                        color = if (isError) Color(0xFFC62828) else Color(0xFF2E7D32),
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.SemiBold,
                        textAlign = TextAlign.Center
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Validate Code Button
                Button(
                    onClick = {
                        if (inputCode.isNotBlank()) {
                            val res = onActivate(inputCode)
                            when (res) {
                                is CloudLicenseManager.ActivationResult.Success -> {
                                    activationMessage = res.message
                                    isError = false
                                    inputCode = ""
                                }
                                is CloudLicenseManager.ActivationResult.Error -> {
                                    activationMessage = res.message
                                    isError = true
                                }
                            }
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("submit_activation_code_button"),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = BluePrimary)
                ) {
                    Icon(imageVector = Icons.Default.VpnKey, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (language == "SW") "Hakiki na Wezesha" else "Valider & Prolonger (30 j)",
                        fontWeight = FontWeight.Bold
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                // WhatsApp Contact Arsène KAPEND
                OutlinedButton(
                    onClick = {
                        val url = "https://wa.me/243977811446?text=Bonjour%20Ars%C3%A8ne%20KAPEND,%20je%20souhaite%20acheter/renouveler%20ma%20cl%C3%A9%20SmartStock"
                        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
                        context.startActivity(intent)
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(46.dp)
                        .testTag("whatsapp_license_help_button"),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(imageVector = Icons.Default.Chat, contentDescription = null, tint = TealGreen)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (language == "SW") "Omba msimbo kwa Arsène (WhatsApp)" else "Obtenir une clé (Arsène KAPEND)",
                        color = TealGreen,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedButton(
                    onClick = onDismiss,
                    modifier = Modifier.fillMaxWidth().height(46.dp).testTag("license_back_button"),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(imageVector = Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (language == "SW") "Rudi / Funga" else "Retour / Fermer",
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}
