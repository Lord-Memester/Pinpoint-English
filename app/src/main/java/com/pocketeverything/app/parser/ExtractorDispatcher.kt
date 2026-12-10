package com.pocketeverything.app.parser

import com.pocketeverything.app.search.Tier2Status
import java.io.File
import java.io.InputStream

class ExtractorDispatcher(
    tempDir: File? = null,
    private val txtMdExtractor: DocumentExtractor = TxtMdExtractor(),
    private val docxExtractor: DocumentExtractor = DocxExtractor(),
    private val pdfExtractor: DocumentExtractor = PdfExtractor(tempDir = tempDir)
) {
    fun extractByExtension(ext: String, inputStream: InputStream, maxBytes: Long): ExtractionResult {
        return when (ext.lowercase()) {
            "txt", "md", "markdown" -> txtMdExtractor.extract(inputStream, maxBytes)
            "docx" -> docxExtractor.extract(inputStream, maxBytes)
            "pdf" -> pdfExtractor.extract(inputStream, maxBytes)
            "doc" -> ExtractionResult.Failed(
                Tier2Status.UNSUPPORTED_LEGACY_DOC,
                "Full-text indexing of legacy .doc files is not supported. Convert the file to .docx or PDF."
            )
            else -> ExtractionResult.Failed(Tier2Status.NOT_APPLICABLE)
        }
    }
}
