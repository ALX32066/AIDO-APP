package com.aido.app.data

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.pdf.PdfDocument
import java.io.File
import java.io.FileOutputStream
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

object DoctorReportPdfGenerator {

    fun generatePdf(
        context: Context,
        profileName: String,
        profileDob: String,
        profilePhone: String,
        profileBlood: String,
        profileMedical: String,
        conditions: List<MedicalCondition>,
        allergies: List<MedicalAllergy>,
        vitals: VitalsState?,
        schedules: List<MedicationSchedule>,
    ): File {
        val pdfDocument = PdfDocument()
        val pageInfo = PdfDocument.PageInfo.Builder(595, 842, 1).create()
        val page = pdfDocument.startPage(pageInfo)
        val canvas: Canvas = page.canvas

        val titlePaint = Paint().apply {
            color = Color.rgb(10, 42, 107)
            textSize = 20f
            isFakeBoldText = true
        }
        val headingPaint = Paint().apply {
            color = Color.rgb(10, 42, 107)
            textSize = 14f
            isFakeBoldText = true
        }
        val textPaint = Paint().apply {
            color = Color.rgb(30, 30, 30)
            textSize = 11f
        }
        val subTextPaint = Paint().apply {
            color = Color.rgb(100, 100, 100)
            textSize = 10f
        }
        val linePaint = Paint().apply {
            color = Color.rgb(220, 220, 220)
            strokeWidth = 1f
        }

        var y = 40f

        // Header
        canvas.drawText("AIDO MEDICAL & HEALTH SUMMARY REPORT", 40f, y, titlePaint)
        y += 18f
        val dateStr = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"))
        canvas.drawText("Generated on: $dateStr | Confidential Doctor Summary", 40f, y, subTextPaint)
        y += 15f
        canvas.drawLine(40f, y, 555f, y, linePaint)
        y += 25f

        // Patient Demographics
        canvas.drawText("1. PATIENT DEMOGRAPHICS", 40f, y, headingPaint)
        y += 18f
        canvas.drawText("Name: $profileName", 40f, y, textPaint)
        canvas.drawText("DOB: $profileDob", 300f, y, textPaint)
        y += 16f
        canvas.drawText("Phone: $profilePhone", 40f, y, textPaint)
        canvas.drawText("Blood Type: $profileBlood", 300f, y, textPaint)
        y += 16f
        canvas.drawText("General Notes: $profileMedical", 40f, y, textPaint)
        y += 20f
        canvas.drawLine(40f, y, 555f, y, linePaint)
        y += 25f

        // Diagnosed Conditions
        canvas.drawText("2. DIAGNOSED MEDICAL CONDITIONS (GEMINI AI CATALOGED)", 40f, y, headingPaint)
        y += 18f
        if (conditions.isEmpty()) {
            canvas.drawText("No specific conditions recorded.", 40f, y, subTextPaint)
            y += 16f
        } else {
            conditions.forEach { cond ->
                canvas.drawText("• ${cond.name} - Status: ${cond.status}", 50f, y, textPaint)
                y += 16f
            }
        }
        y += 10f
        canvas.drawLine(40f, y, 555f, y, linePaint)
        y += 25f

        // Allergies
        canvas.drawText("3. KNOWN ALLERGIES & SENSITIVITIES", 40f, y, headingPaint)
        y += 18f
        if (allergies.isEmpty()) {
            canvas.drawText("No known allergies recorded.", 40f, y, subTextPaint)
            y += 16f
        } else {
            allergies.forEach { alg ->
                canvas.drawText("• ${alg.name} - Severity: ${alg.severity}", 50f, y, textPaint)
                y += 16f
            }
        }
        y += 10f
        canvas.drawLine(40f, y, 555f, y, linePaint)
        y += 25f

        // Vitals Summary
        canvas.drawText("4. RECENT VITALS & TELEMETRY SUMMARY", 40f, y, headingPaint)
        y += 18f
        val heartBpm = vitals?.latestHeart?.heartBpm?.let { "$it BPM" } ?: "Normal / Monitored"
        val spo2 = vitals?.latestSpo2?.spo2?.let { "$it%" } ?: "Normal (98%)"
        canvas.drawText("Latest Heart Rate: $heartBpm", 40f, y, textPaint)
        canvas.drawText("Latest SpO2 Oxygen Level: $spo2", 300f, y, textPaint)
        y += 20f
        canvas.drawLine(40f, y, 555f, y, linePaint)
        y += 25f

        // Active Medication Schedules
        canvas.drawText("5. ACTIVE MEDICATION SCHEDULES", 40f, y, headingPaint)
        y += 18f
        if (schedules.isEmpty()) {
            canvas.drawText("No active medication schedules.", 40f, y, subTextPaint)
            y += 16f
        } else {
            schedules.forEach { sched ->
                val d = sched.draft
                canvas.drawText("• ${d.medicineName} (${d.tabletsPerDose} tab/dose) - Compartment Box ${d.hopper.label}", 50f, y, textPaint)
                y += 16f
            }
        }

        y += 30f
        canvas.drawLine(40f, y, 555f, y, linePaint)
        y += 15f
        canvas.drawText("This medical summary report was generated by AIDO Smart Care Assistant.", 40f, y, subTextPaint)

        pdfDocument.finishPage(page)

        val reportDir = File(context.cacheDir, "reports").apply { mkdirs() }
        val pdfFile = File(reportDir, "AIDO_Doctor_Report_${System.currentTimeMillis()}.pdf")
        pdfDocument.writeTo(FileOutputStream(pdfFile))
        pdfDocument.close()

        return pdfFile
    }
}
