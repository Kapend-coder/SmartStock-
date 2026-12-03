package com.example.smartstock.domain.pdf

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.pdf.PdfDocument
import com.example.smartstock.data.model.DepenseEntity
import com.example.smartstock.data.model.ShopProfile
import com.example.smartstock.data.model.VenteEntity
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object FinancialPdfGenerator {

    private const val PAGE_WIDTH = 595
    private const val PAGE_HEIGHT = 842

    fun generateFinancialReportPdf(
        context: Context,
        profile: ShopProfile,
        ventes: List<VenteEntity>,
        depenses: List<DepenseEntity>,
        stockValueFc: Double
    ): File {
        val pdfDocument = PdfDocument()
        val pageInfo = PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, 1).create()
        val page = pdfDocument.startPage(pageInfo)
        val canvas: Canvas = page.canvas

        canvas.drawColor(Color.WHITE)

        val paintTitle = Paint().apply {
            color = Color.rgb(11, 87, 208)
            textSize = 18f
            isFakeBoldText = true
        }

        val paintSection = Paint().apply {
            color = Color.rgb(0, 121, 107)
            textSize = 13f
            isFakeBoldText = true
        }

        val paintTextBold = Paint().apply {
            color = Color.BLACK
            textSize = 11f
            isFakeBoldText = true
        }

        val paintText = Paint().apply {
            color = Color.DKGRAY
            textSize = 10f
        }

        val paintLine = Paint().apply {
            color = Color.LTGRAY
            strokeWidth = 1f
        }

        val dateFormat = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.FRANCE)
        val reportDate = dateFormat.format(Date())

        var y = 45f

        // Shop Header
        canvas.drawText(profile.nomBoutique, 30f, y, paintTitle)
        y += 18f
        canvas.drawText("Gérant : ${profile.nomGerant} • Tél : ${profile.telephoneBoutique}", 30f, y, paintText)
        y += 15f
        canvas.drawText("Adresse : ${profile.adresseBoutique} • Taux : 1$ = ${profile.tauxUsdCdf.toInt()} FC", 30f, y, paintText)
        y += 20f

        canvas.drawLine(30f, y, PAGE_WIDTH - 30f, y, paintLine)
        y += 25f

        canvas.drawText("BILAN FINANCIER & COMPTABILITÉ (SmartStock)", 30f, y, paintSection)
        y += 15f
        canvas.drawText("Généré le : $reportDate", 30f, y, paintText)
        y += 25f

        // Calculations
        val totalVentesFc = ventes.sumOf { it.totalFc }
        val ventesCashFc = ventes.filter { it.typeVente == "CASH" }.sumOf { it.totalFc }
        val ventesCreditFc = ventes.filter { it.typeVente == "CREDIT" }.sumOf { it.totalFc }
        val totalDepensesFc = depenses.sumOf { it.montantFc }
        val beneficeBrut = totalVentesFc - totalDepensesFc
        val beneficeUsd = if (profile.tauxUsdCdf > 0) beneficeBrut / profile.tauxUsdCdf else 0.0

        // Financial KPI Cards
        fun drawSummaryRow(label: String, valueFc: Double, isHighlight: Boolean = false) {
            val p = if (isHighlight) paintTextBold else paintText
            canvas.drawText(label, 40f, y, p)
            val valStr = String.format("%,.0f FC (%.2f $)", valueFc, valueFc / profile.tauxUsdCdf)
            canvas.drawText(valStr, PAGE_WIDTH - 220f, y, p)
            y += 20f
        }

        canvas.drawRect(30f, y - 10f, PAGE_WIDTH - 30f, y + 170f, Paint().apply { color = Color.rgb(248, 249, 250) })
        y += 15f

        drawSummaryRow("1. Chiffre d'Affaires Total :", totalVentesFc, true)
        drawSummaryRow("   - Ventes Comptant (Cash) :", ventesCashFc)
        drawSummaryRow("   - Ventes à Crédit (Madeni) :", ventesCreditFc)
        drawSummaryRow("2. Total Dépenses d'Exploitation :", totalDepensesFc)
        drawSummaryRow("3. Valeur Totale du Stock en Magasin :", stockValueFc)
        y += 5f
        canvas.drawLine(40f, y, PAGE_WIDTH - 40f, y, paintLine)
        y += 18f
        drawSummaryRow("RÉSULTAT NET ESTIMÉ :", beneficeBrut, true)

        y += 35f
        canvas.drawText("Dernières Dépenses Enregistrées :", 30f, y, paintSection)
        y += 20f

        for (d in depenses.take(10)) {
            val dDate = SimpleDateFormat("dd/MM", Locale.FRANCE).format(Date(d.timestamp))
            canvas.drawText("• $dDate - ${d.titre} (${d.categorie})", 40f, y, paintText)
            val amountStr = String.format("%,.0f FC", d.montantFc)
            canvas.drawText(amountStr, PAGE_WIDTH - 150f, y, paintTextBold)
            y += 16f
        }

        // Footer
        val footY = PAGE_HEIGHT - 35f
        canvas.drawLine(30f, footY - 10f, PAGE_WIDTH - 30f, footY - 10f, paintLine)
        canvas.drawText("Logiciel SmartStock par Arsène KAPEND A KALEND (+243 977811446) • Kolwezi, RDC", 30f, footY, paintText)

        pdfDocument.finishPage(page)

        val outputDir = File(context.filesDir, "documents")
        if (!outputDir.exists()) outputDir.mkdirs()
        val outputFile = File(outputDir, "Bilan_Financier_${System.currentTimeMillis()}.pdf")

        FileOutputStream(outputFile).use { out ->
            pdfDocument.writeTo(out)
        }
        pdfDocument.close()

        return outputFile
    }
}
