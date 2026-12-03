package com.example.smartstock.domain.pdf

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.pdf.PdfDocument
import com.example.smartstock.data.model.ClotureSemaineEntity
import com.example.smartstock.data.model.ItemMouvementSemaine
import com.example.smartstock.data.model.ShopProfile
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object StockMovementPdfGenerator {

    private const val PAGE_WIDTH = 595
    private const val PAGE_HEIGHT = 842

    fun generateWeeklyStockReportPdf(
        context: Context,
        profile: ShopProfile,
        cloture: ClotureSemaineEntity,
        items: List<ItemMouvementSemaine>
    ): File {
        val pdfDocument = PdfDocument()

        val paintTitle = Paint().apply {
            color = Color.rgb(13, 71, 161) // Deep Blue
            textSize = 16f
            isFakeBoldText = true
        }

        val paintSubtitle = Paint().apply {
            color = Color.rgb(0, 121, 107) // Teal
            textSize = 12f
            isFakeBoldText = true
        }

        val paintHeaderBg = Paint().apply {
            color = Color.rgb(227, 242, 253) // Light Blue Header
        }

        val paintRowAltBg = Paint().apply {
            color = Color.rgb(248, 249, 250) // Light Zebra
        }

        val paintTotalsBg = Paint().apply {
            color = Color.rgb(232, 245, 233) // Light Green Totals
        }

        val paintTableHeader = Paint().apply {
            color = Color.rgb(13, 71, 161)
            textSize = 8.5f
            isFakeBoldText = true
        }

        val paintTextBold = Paint().apply {
            color = Color.BLACK
            textSize = 8.5f
            isFakeBoldText = true
        }

        val paintText = Paint().apply {
            color = Color.rgb(33, 33, 33)
            textSize = 8f
        }

        val paintTextSmall = Paint().apply {
            color = Color.rgb(100, 100, 100)
            textSize = 7.5f
        }

        val paintLine = Paint().apply {
            color = Color.rgb(200, 200, 200)
            strokeWidth = 0.8f
        }

        val paintLineDark = Paint().apply {
            color = Color.rgb(13, 71, 161)
            strokeWidth = 1.2f
        }

        val dateFormat = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.FRANCE)
        val generationDate = dateFormat.format(Date())

        val itemsPerPage = 24
        val totalPages = maxOf(1, ((items.size + itemsPerPage - 1) / itemsPerPage))

        for (pageIndex in 0 until totalPages) {
            val pageInfo = PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, pageIndex + 1).create()
            val page = pdfDocument.startPage(pageInfo)
            val canvas: Canvas = page.canvas

            canvas.drawColor(Color.WHITE)
            var y = 35f

            // Top Header only on first page, compact on subsequent
            if (pageIndex == 0) {
                canvas.drawText(profile.nomBoutique.ifBlank { "SmartStock Boutique" }, 25f, y, paintTitle)
                y += 15f

                val shopInfo = "Gérant : ${profile.nomGerant.ifBlank { "Gérant Principal" }} • Tél : ${profile.telephoneBoutique.ifBlank { "+243 ..." }}"
                canvas.drawText(shopInfo, 25f, y, paintTextSmall)
                y += 12f

                val addressInfo = "Adresse : ${profile.adresseBoutique.ifBlank { "Kolwezi, RDC" }} • Taux de change : 1 $ = ${profile.tauxUsdCdf.toInt()} FC"
                canvas.drawText(addressInfo, 25f, y, paintTextSmall)
                y += 16f

                canvas.drawLine(25f, y, PAGE_WIDTH - 25f, y, paintLineDark)
                y += 20f

                // Report Title Box
                canvas.drawText("CLÔTURE HEBDOMADAIRE & MOUVEMENT DE STOCK", 25f, y, paintSubtitle)
                y += 14f

                val subInfo = "${cloture.titreSemaine} • Généré le : $generationDate"
                canvas.drawText(subInfo, 25f, y, paintTextSmall)
                y += 18f
            } else {
                canvas.drawText("${profile.nomBoutique} — ${cloture.titreSemaine} (Suite page ${pageIndex + 1}/$totalPages)", 25f, y, paintSubtitle)
                y += 16f
                canvas.drawLine(25f, y, PAGE_WIDTH - 25f, y, paintLineDark)
                y += 16f
            }

            // Table Columns layout
            // Width total = 595 - 50 = 545
            // X positions:
            // CODE: 25..75 (w=50)
            // ARTICLE: 75..205 (w=130)
            // DÉBUT: 205..245 (w=40)
            // VENDU: 245..285 (w=40)
            // CLÔTURE: 285..330 (w=45)
            // PRIX VENTE: 330..395 (w=65)
            // ARGENT VENDU: 395..470 (w=75)
            // RESTE BOUTIQUE: 470..570 (w=100)

            val xCode = 28f
            val xNom = 78f
            val xDebut = 210f
            val xVendu = 250f
            val xCloture = 290f
            val xPrix = 335f
            val xArgent = 400f
            val xReste = 475f

            // Table Header Bar
            canvas.drawRect(25f, y - 10f, PAGE_WIDTH - 25f, y + 12f, paintHeaderBg)
            canvas.drawText("CODE", xCode, y + 5f, paintTableHeader)
            canvas.drawText("ARTICLE / PRODUIT", xNom, y + 5f, paintTableHeader)
            canvas.drawText("DÉBUT", xDebut, y + 5f, paintTableHeader)
            canvas.drawText("VENDU", xVendu, y + 5f, paintTableHeader)
            canvas.drawText("CLÔTURE", xCloture, y + 5f, paintTableHeader)
            canvas.drawText("PRIX VENTE", xPrix, y + 5f, paintTableHeader)
            canvas.drawText("ARGENT VENDU", xArgent, y + 5f, paintTableHeader)
            canvas.drawText("RESTE BOUTIQUE", xReste, y + 5f, paintTableHeader)
            y += 20f

            val startIndex = pageIndex * itemsPerPage
            val endIndex = minOf(items.size, startIndex + itemsPerPage)
            val pageItems = if (items.isNotEmpty()) items.subList(startIndex, endIndex) else emptyList()

            for (i in pageItems.indices) {
                val item = pageItems[i]
                if (i % 2 == 1) {
                    canvas.drawRect(25f, y - 8f, PAGE_WIDTH - 25f, y + 10f, paintRowAltBg)
                }

                val codeStr = item.code.ifBlank { "#${item.produitId}" }
                canvas.drawText(codeStr.take(10), xCode, y + 4f, paintTextBold)

                val nomStr = item.nom.take(24)
                canvas.drawText(nomStr, xNom, y + 4f, paintText)

                canvas.drawText("${item.stockDebut}", xDebut, y + 4f, paintText)
                canvas.drawText("${item.quantiteVendue}", xVendu, y + 4f, paintTextBold)
                canvas.drawText("${item.quantiteRestante}", xCloture, y + 4f, paintText)

                val prixStr = String.format("%,.0f FC", item.prixVenteFc)
                canvas.drawText(prixStr, xPrix, y + 4f, paintText)

                val argentStr = String.format("%,.0f FC", item.argentVenduFc)
                canvas.drawText(argentStr, xArgent, y + 4f, paintTextBold)

                val resteStr = String.format("%,.0f FC", item.valeurResteFc)
                canvas.drawText(resteStr, xReste, y + 4f, paintText)

                canvas.drawLine(25f, y + 10f, PAGE_WIDTH - 25f, y + 10f, paintLine)
                y += 18f
            }

            // Summary Totals on the last page
            if (pageIndex == totalPages - 1) {
                y += 10f
                canvas.drawRect(25f, y - 8f, PAGE_WIDTH - 25f, y + 78f, paintTotalsBg)

                val paintTotalLabel = Paint().apply {
                    color = Color.rgb(27, 94, 32)
                    textSize = 9.5f
                    isFakeBoldText = true
                }

                val paintTotalValue = Paint().apply {
                    color = Color.rgb(13, 71, 161)
                    textSize = 10f
                    isFakeBoldText = true
                }

                canvas.drawText("TOTAL QUANTITÉS VENDUES :", 35f, y + 12f, paintTotalLabel)
                canvas.drawText("${cloture.totalQuantiteVendue} unités (${cloture.totalArticles} articles répertoriés)", 260f, y + 12f, paintTotalValue)

                canvas.drawText("ARGENT TOTAL VENDU CETTE SEMAINE :", 35f, y + 32f, paintTotalLabel)
                val totalVenduStr = String.format("%,.0f FC  ( %.2f $ )", cloture.totalArgentVenduFc, cloture.totalArgentVenduUsd)
                canvas.drawText(totalVenduStr, 260f, y + 32f, paintTotalValue)

                canvas.drawText("VALEUR DU RESTE EN BOUTIQUE (CLÔTURE) :", 35f, y + 52f, paintTotalLabel)
                val totalResteStr = String.format("%,.0f FC  ( %.2f $ )", cloture.totalValeurResteFc, cloture.totalValeurResteUsd)
                canvas.drawText(totalResteStr, 260f, y + 52f, paintTotalValue)

                y += 95f

                // Signatures Section
                canvas.drawText("Signature & Visa du Gérant :", 40f, y, paintTextBold)
                canvas.drawText("Visa du Propriétaire :", PAGE_WIDTH - 180f, y, paintTextBold)
                y += 35f
                canvas.drawLine(40f, y, 180f, y, paintLine)
                canvas.drawLine(PAGE_WIDTH - 180f, y, PAGE_WIDTH - 40f, y, paintLine)
            }

            // Page Number & Footer
            val footY = PAGE_HEIGHT - 25f
            canvas.drawLine(25f, footY - 8f, PAGE_WIDTH - 25f, footY - 8f, paintLine)
            canvas.drawText("SmartStock • Système Professionnel de Gestion de Stock • Arsène KAPEND (+243 977811446)", 25f, footY, paintTextSmall)
            canvas.drawText("Page ${pageIndex + 1}/$totalPages", PAGE_WIDTH - 80f, footY, paintTextSmall)

            pdfDocument.finishPage(page)
        }

        val outputDir = File(context.filesDir, "documents")
        if (!outputDir.exists()) outputDir.mkdirs()
        val outputFile = File(outputDir, "Cloture_Semaine_${System.currentTimeMillis()}.pdf")

        FileOutputStream(outputFile).use { out ->
            pdfDocument.writeTo(out)
        }
        pdfDocument.close()

        return outputFile
    }
}
