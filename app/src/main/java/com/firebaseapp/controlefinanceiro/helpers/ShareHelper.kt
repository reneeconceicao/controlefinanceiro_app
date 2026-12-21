package com.firebaseapp.controlefinanceiro.helpers

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.net.Uri
import android.util.Log
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.core.content.FileProvider
import com.firebaseapp.controlefinanceiro.R
import com.firebaseapp.controlefinanceiro.data.entities.WordType
import com.firebaseapp.controlefinanceiro.helpers.CurrencyHelper.currencyFormat
import com.firebaseapp.controlefinanceiro.ui.screens.graphics.GraphicsUiState
import com.firebaseapp.controlefinanceiro.ui.screens.reports.ReportDateFilter
import com.firebaseapp.controlefinanceiro.ui.screens.reports.ReportUiState
import java.io.File
import java.io.FileOutputStream

class ShareHelper(private val context: Context) {

    fun shareReportScreenToText(
        subject: String,
        reportUiState: ReportUiState,
    ): ShareHelper? {


        val period = if (reportUiState.currentFilter == ReportDateFilter.PERIOD) "${toDateWithWeekDay(reportUiState.fromDatePeriod)}\n${toDateWithWeekDay(reportUiState.toDatePeriod)}"  else reportUiState.periodLabel

        val groupedIncome = reportUiState.list
            .filter { it.first.type == WordType.Income }
            .groupBy {
                it.first.categoryName
            }

        val groupedExpense = reportUiState.list
            .filter { it.first.type == WordType.Expense }
            .groupBy {
                it.first.categoryName
            }

        val balanceLabel = when (reportUiState.currentFilter) {
            ReportDateFilter.PERIOD -> context.getString(R.string.period_balance)
            ReportDateFilter.MONTH -> context.getString(R.string.monthly_balance)
            ReportDateFilter.YEAR -> context.getString(R.string.yearly_balance)
        }
        val totalIncome = groupedIncome.values.sumOf { it -> it.sumOf { it.first.roundedValue } }
        val totalExpense = groupedExpense.values.sumOf { it -> it.sumOf { it.first.roundedValue } }
        val totalBalance = totalIncome - totalExpense


        var body = ""
        body += context.getString(R.string.report)
        body += "\n\n"
        body += period
        body += "\n\n"

        body += context.getString(R.string.incomes_by_category)
        body += "\n\n"
        if (groupedIncome.values.isEmpty()) {
            body += context.getString(R.string.no_incomes_found)
            body += "\n\n"
        } else {
            groupedIncome.forEach { (category, pairs) ->
                val total = pairs.sumOf { it.first.roundedValue }
                body += "$category: ${CurrencyHelper.currencyFormat(total.toString())}"
                body += "\n"
            }
            body += "\n\n"
        }

        body += context.getString(R.string.expenses_by_category)
        body += "\n\n"
        if (groupedExpense.values.isEmpty()) {
            body += context.getString(R.string.no_expenses_found)
            body += "\n\n"
        } else {
            groupedExpense.forEach { (category, pairs) ->
                val total = pairs.sumOf { it.first.roundedValue }
                body += "$category: ${currencyFormat(total.toString())}"
                body += "\n"
            }
            body += "\n\n"
        }

        body += "${context.getString(R.string.total_incomes)}: ${currencyFormat(totalIncome.toString())}"
        body += "\n"


        body += "${context.getString(R.string.total_expenses)}: ${currencyFormat(totalExpense.toString())}"
        body += "\n"

        body += "${balanceLabel}: ${currencyFormat(totalBalance.toString())}"
        body += "\n\n"

        val intent = getIntentParams(subject, body)
        context.startActivity(
            Intent.createChooser(
                intent,
                context.resources.getString(R.string.share)
            )
        )
        return null
    }


    private fun getIntentParams(subject: String, body: String): Intent {
        val sharingIntent = Intent(Intent.ACTION_SEND)
        sharingIntent.type = "text/plain"
        sharingIntent.putExtra(Intent.EXTRA_SUBJECT, subject)
        sharingIntent.putExtra(Intent.EXTRA_TEXT, body)
        return sharingIntent
    }

    fun shareFile(fileName: String) {
        val currentFolder = if (File(context.filesDir, fileName).exists())
            context.filesDir else context.cacheDir

        val imageFile = File(currentFolder, fileName)

        val fileUri: Uri? = try {
            FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                imageFile)
        } catch (e: IllegalArgumentException) {
            Log.e("File Selector",
                "The selected file can't be shared: $imageFile")
            null
        }

        val intent = Intent(Intent.ACTION_SEND)
        if (fileUri != null) {
            // Grant temporary read permission to the content URI
            intent.type = "image/*"
            intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            intent.putExtra(Intent.EXTRA_STREAM, fileUri)
            context.startActivity(intent)
        }
    }

    fun sharePDF(fileName: String) {
        val currentFolder = if (File(context.filesDir, fileName).exists())
            context.filesDir else context.cacheDir

        val pdfFile = File(currentFolder, fileName)

        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            pdfFile
        )

        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "application/pdf"
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }

        context.startActivity(
            Intent.createChooser(intent, null)
        )
    }

    fun shareGraphicsScreenToText(subject: String, graphicsUiState: GraphicsUiState) {

    }

    fun shareGraphics(bitmap: ImageBitmap) {
        val file = File(context.cacheDir, "fileName.png")
        FileOutputStream(file).use { out ->
            bitmap.asAndroidBitmap().compress(
                Bitmap.CompressFormat.PNG,
                100,
                out
            )
        }

        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            file
        )

        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "image/*"
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }

        context.startActivity(
            Intent.createChooser(intent, null)
        )
    }
}