package com.medlog.pilltracker.reminder.app.export

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.os.Environment
import android.widget.Toast
import com.medlog.pilltracker.reminder.app.data.entity.Medication
import com.medlog.pilltracker.reminder.app.data.entity.Profile
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class PdfExporter(private val context: Context) {

    fun exportMedicationReport(profile: Profile, medications: List<Medication>) {
        val pdfDocument = PdfDocument()
        val paint = Paint().apply {
            textSize = 14f
            color = android.graphics.Color.BLACK
        }
        val titlePaint = Paint().apply {
            textSize = 20f
            typeface = Typeface.DEFAULT_BOLD
            color = android.graphics.Color.parseColor("#3B2F4A")
        }

        val pageInfo = PdfDocument.PageInfo.Builder(595, 842, 1).create()
        val page = pdfDocument.startPage(pageInfo)
        val canvas: Canvas = page.canvas

        var y = 50f
        canvas.drawText("MedLog Medication Report", 50f, y, titlePaint)
        y += 30f
        canvas.drawText("Profile: ${profile.name} (${profile.avatarEmoji})", 50f, y, paint)
        y += 20f
        val dateStr = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault()).format(Date())
        canvas.drawText("Generated on: $dateStr", 50f, y, paint)
        y += 40f

        canvas.drawText("Active Medications:", 50f, y, titlePaint)
        y += 30f

        if (medications.isEmpty()) {
            canvas.drawText("No active medications found.", 50f, y, paint)
        } else {
            for (med in medications) {
                canvas.drawText("• ${med.name} - ${med.dosage} (${med.type})", 50f, y, paint)
                y += 20f
                canvas.drawText("  Schedule: ${med.scheduleType} at [${med.times}] | Inventory: ${med.inventory}", 70f, y, paint)
                y += 30f
                if (y > 750f) break
            }
        }

        pdfDocument.finishPage(page)

        val file = File(context.getExternalFilesDir(Environment.DIRECTORY_DOCUMENTS), "MedLog_Report_${profile.name}.pdf")
        try {
            pdfDocument.writeTo(FileOutputStream(file))
            Toast.makeText(context, "PDF saved to ${file.absolutePath}", Toast.LENGTH_LONG).show()
        } catch (e: Exception) {
            e.printStackTrace()
            Toast.makeText(context, "Failed to export PDF: ${e.message}", Toast.LENGTH_SHORT).show()
        } finally {
            pdfDocument.close()
        }
    }
}
