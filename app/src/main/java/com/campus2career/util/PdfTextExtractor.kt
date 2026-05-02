package com.campus2career.util

import android.content.Context
import android.net.Uri
import android.util.Log
import com.tom_roush.pdfbox.android.PDFBoxResourceLoader
import com.tom_roush.pdfbox.pdmodel.PDDocument
import com.tom_roush.pdfbox.text.PDFTextStripper
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Utility to extract text from PDF files.
 * Uses PDFBox-Android for reliable text extraction.
 */
object PdfTextExtractor {

    private var initialized = false

    /**
     * Initialize PDFBox resources. Must be called once with a Context.
     */
    fun init(context: Context) {
        if (!initialized) {
            PDFBoxResourceLoader.init(context.applicationContext)
            initialized = true
        }
    }

    /**
     * Extract text from a PDF file URI.
     * @param context Android context for content resolver access.
     * @param uri The URI of the PDF file.
     * @return Extracted text content from all pages.
     */
    suspend fun extractText(context: Context, uri: Uri): Result<String> = withContext(Dispatchers.IO) {
        try {
            init(context)

            val inputStream = context.contentResolver.openInputStream(uri)
                ?: return@withContext Result.failure(Exception("Could not open PDF file"))

            val document = PDDocument.load(inputStream)
            val stripper = PDFTextStripper()
            val text = stripper.getText(document)
            document.close()
            inputStream.close()

            if (text.isBlank()) {
                Result.failure(Exception("No text found in PDF. The PDF might be image-based or scanned."))
            } else {
                Log.d("PdfExtractor", "Extracted ${text.length} characters from PDF")
                Result.success(text.trim())
            }
        } catch (e: Exception) {
            Log.e("PdfExtractor", "Failed to extract text from PDF", e)
            Result.failure(Exception("Failed to read PDF: ${e.message}"))
        }
    }

    /**
     * Get the file name from a URI.
     */
    fun getFileName(context: Context, uri: Uri): String {
        var name = "resume.pdf"
        try {
            val cursor = context.contentResolver.query(uri, null, null, null, null)
            cursor?.use {
                if (it.moveToFirst()) {
                    val nameIndex = it.getColumnIndex(android.provider.OpenableColumns.DISPLAY_NAME)
                    if (nameIndex >= 0) {
                        name = it.getString(nameIndex) ?: name
                    }
                }
            }
        } catch (e: Exception) {
            Log.e("PdfExtractor", "Could not get file name", e)
        }
        return name
    }
}
