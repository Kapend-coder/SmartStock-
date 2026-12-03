package com.example.smartstock.domain.receipt

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import com.example.smartstock.data.model.ProduitEntity
import com.example.smartstock.data.model.ShopProfile
import com.example.smartstock.data.model.VenteEntity
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object ReceiptGenerator {

    /**
     * Generates a Bitmap for 58mm/80mm receipts that can be saved as PNG and shared via WhatsApp/SMS
     */
    fun createReceiptBitmap(
        shopProfile: ShopProfile,
        vente: VenteEntity,
        produit: ProduitEntity?,
        clientName: String?
    ): Bitmap {
        val width = 450
        val height = 620
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)

        canvas.drawColor(Color.WHITE)

        val paintTitle = Paint().apply {
            color = Color.BLACK
            textSize = 20f
            typeface = Typeface.DEFAULT_BOLD
            textAlign = Paint.Align.CENTER
        }

        val paintCenter = Paint().apply {
            color = Color.DKGRAY
            textSize = 13f
            textAlign = Paint.Align.CENTER
        }

        val paintLeft = Paint().apply {
            color = Color.BLACK
            textSize = 14f
        }

        val paintBold = Paint().apply {
            color = Color.BLACK
            textSize = 14f
            typeface = Typeface.DEFAULT_BOLD
        }

        val paintLine = Paint().apply {
            color = Color.LTGRAY
            strokeWidth = 1.5f
        }

        val centerX = width / 2f
        var y = 35f

        // Shop Info
        canvas.drawText(shopProfile.nomBoutique.uppercase(), centerX, y, paintTitle)
        y += 20f
        canvas.drawText(shopProfile.adresseBoutique, centerX, y, paintCenter)
        y += 18f
        canvas.drawText("Tél: ${shopProfile.telephoneBoutique}", centerX, y, paintCenter)
        y += 22f

        canvas.drawLine(20f, y, width - 20f, y, paintLine)
        y += 20f

        val dateFormat = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.FRANCE)
        val dateStr = dateFormat.format(Date(vente.timestamp))
        canvas.drawText("REÇU N°: #REC-${vente.id}", 25f, y, paintBold)
        y += 18f
        canvas.drawText("Date: $dateStr", 25f, y, paintLeft)
        y += 18f

        if (!clientName.isNullOrBlank()) {
            canvas.drawText("Client: $clientName", 25f, y, paintLeft)
            y += 18f
        }

        val typeLabel = if (vente.typeVente == "CREDIT") "VENTE À CRÉDIT (MADENI)" else "VENTE AU COMPTANT (CASH)"
        canvas.drawText("Type: $typeLabel", 25f, y, paintBold)
        y += 22f

        canvas.drawLine(20f, y, width - 20f, y, paintLine)
        y += 24f

        // Item details
        val prodName = produit?.nom ?: "Article #${vente.produitId}"
        canvas.drawText(prodName, 25f, y, paintBold)
        y += 20f

        val unitPrice = if (vente.quantite > 0) vente.totalFc / vente.quantite else 0.0
        val detailLine = "${vente.quantite} x String.format(%,.0f FC) = String.format(%,.0f FC)"
        canvas.drawText("${vente.quantite} x ${String.format("%,.0f", unitPrice)} FC", 25f, y, paintLeft)
        val totalLine = String.format("%,.0f FC", vente.totalFc)
        canvas.drawText(totalLine, width - 140f, y, paintBold)
        y += 25f

        canvas.drawLine(20f, y, width - 20f, y, paintLine)
        y += 25f

        // Totals
        canvas.drawText("TOTAL À PAYER :", 25f, y, paintBold)
        val totalUsd = if (shopProfile.tauxUsdCdf > 0) vente.totalFc / shopProfile.tauxUsdCdf else 0.0
        val totalStr = String.format("%,.0f FC  (%.2f $)", vente.totalFc, totalUsd)
        canvas.drawText(totalStr, width - 220f, y, paintBold)
        y += 22f

        if (vente.typeVente == "CREDIT") {
            canvas.drawText("Montant Payé :", 25f, y, paintLeft)
            canvas.drawText(String.format("%,.0f FC", vente.montantPaye), width - 160f, y, paintLeft)
            y += 18f
            val reste = vente.totalFc - vente.montantPaye
            canvas.drawText("RESTE DÛ :", 25f, y, paintBold)
            canvas.drawText(String.format("%,.0f FC", reste), width - 160f, y, paintBold)
            y += 22f
        }

        canvas.drawLine(20f, y, width - 20f, y, paintLine)
        y += 25f

        // Footer greeting
        canvas.drawText("Asante Sana • Merci pour votre confiance !", centerX, y, paintCenter)
        y += 18f
        canvas.drawText("Taux appliqué : 1 $ = ${shopProfile.tauxUsdCdf.toInt()} FC", centerX, y, paintCenter)
        y += 18f
        canvas.drawText("SmartStock par Arsène KAPEND (+243 977811446)", centerX, y, paintCenter)

        return bitmap
    }

    /**
     * Saves the receipt bitmap as PNG in app's cache directory and returns the File
     */
    fun saveReceiptImage(context: Context, bitmap: Bitmap, venteId: Long): File {
        val cacheDir = File(context.cacheDir, "receipts")
        if (!cacheDir.exists()) cacheDir.mkdirs()
        val file = File(cacheDir, "recu_vente_${venteId}.png")
        FileOutputStream(file).use { out ->
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
        }
        return file
    }

    /**
     * Generates standard ESC/POS bytes for 58mm / 80mm Bluetooth thermal printers
     */
    fun generateEscPosReceiptBytes(
        shopProfile: ShopProfile,
        vente: VenteEntity,
        produit: ProduitEntity?,
        clientName: String?
    ): ByteArray {
        val output = ByteArrayOutputStream()

        // ESC @ : Initialize
        output.write(byteArrayOf(0x1B, 0x40))

        // Center align
        output.write(byteArrayOf(0x1B, 0x61, 0x01))
        // Bold ON
        output.write(byteArrayOf(0x1B, 0x45, 0x01))
        output.write("${shopProfile.nomBoutique}\n".toByteArray(Charsets.UTF_8))
        // Bold OFF
        output.write(byteArrayOf(0x1B, 0x45, 0x00))
        output.write("${shopProfile.adresseBoutique}\n".toByteArray(Charsets.UTF_8))
        output.write("Tel: ${shopProfile.telephoneBoutique}\n".toByteArray(Charsets.UTF_8))
        output.write("--------------------------------\n".toByteArray(Charsets.UTF_8))

        // Left align
        output.write(byteArrayOf(0x1B, 0x61, 0x00))
        val dateFormat = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.FRANCE)
        output.write("Recu: #REC-${vente.id}\n".toByteArray(Charsets.UTF_8))
        output.write("Date: ${dateFormat.format(Date(vente.timestamp))}\n".toByteArray(Charsets.UTF_8))
        if (!clientName.isNullOrBlank()) {
            output.write("Client: $clientName\n".toByteArray(Charsets.UTF_8))
        }
        output.write("Type: ${if (vente.typeVente == "CREDIT") "CREDIT (MADENI)" else "CASH"}\n".toByteArray(Charsets.UTF_8))
        output.write("--------------------------------\n".toByteArray(Charsets.UTF_8))

        val prodName = produit?.nom ?: "Article #${vente.produitId}"
        output.write("$prodName\n".toByteArray(Charsets.UTF_8))
        output.write("${vente.quantite} x ${String.format("%,.0f", vente.totalFc / maxOf(vente.quantite, 1))} FC = ${String.format("%,.0f", vente.totalFc)} FC\n".toByteArray(Charsets.UTF_8))
        output.write("--------------------------------\n".toByteArray(Charsets.UTF_8))

        // Bold ON
        output.write(byteArrayOf(0x1B, 0x45, 0x01))
        output.write("TOTAL: ${String.format("%,.0f", vente.totalFc)} FC\n".toByteArray(Charsets.UTF_8))
        output.write(byteArrayOf(0x1B, 0x45, 0x00))

        if (vente.typeVente == "CREDIT") {
            output.write("Paye: ${String.format("%,.0f", vente.montantPaye)} FC\n".toByteArray(Charsets.UTF_8))
            val reste = vente.totalFc - vente.montantPaye
            output.write("Reste du: ${String.format("%,.0f", reste)} FC\n".toByteArray(Charsets.UTF_8))
        }

        // Center align
        output.write(byteArrayOf(0x1B, 0x61, 0x01))
        output.write("\nAsante Sana - Merci !\n".toByteArray(Charsets.UTF_8))
        output.write("SmartStock (+243 977811446)\n\n\n".toByteArray(Charsets.UTF_8))

        // Cut command (GS V 66 0)
        output.write(byteArrayOf(0x1D, 0x56, 0x42, 0x00))

        return output.toByteArray()
    }
}
