package com.pocketeverything.app.search

enum class AccessMode(val code: Int, val label: String) {
    NORMAL(0, "Normal mode"),
    SHIZUKU(1, "Shizuku mode"),
    ROOT(2, "Root full-device mode");

    companion object {
        fun fromCode(code: Int): AccessMode = entries.firstOrNull { it.code == code } ?: NORMAL
    }
}

enum class Tier2Status(val code: Int, val label: String) {
    NOT_APPLICABLE(0, "No document content"),
    PENDING(1, "Waiting for extraction"),
    INDEXED(2, "Content indexed"),
    SKIPPED_SIZE(3, "Exceeds size limit"),
    SKIPPED_FILTER(4, "Path filtered"),
    SCANNED_OR_EMPTY(5, "Scanned document or no text layer"),
    ENCRYPTED(6, "Encrypted or protected"),
    UNSUPPORTED_LEGACY_DOC(7, "Full-text extraction of legacy .doc files is not supported. Convert to .docx or PDF."),
    ERROR(8, "Parsing failed");

    companion object {
        fun fromCode(code: Int): Tier2Status = entries.firstOrNull { it.code == code } ?: NOT_APPLICABLE
    }
}

enum class SortOrder(val label: String) {
    RELEVANCE("Relevance"),
    MODIFIED_DESC("Recently modified"),
    SIZE_DESC("Size: largest first"),
    NAME_ASC("File name A–Z")
}

enum class QuickScope(val label: String) {
    ALL("All"),
    FOLDERS("Folders"),
    FILES("Files"),
    DOCS("Document content"),
    NAME_ONLY("File names only"),
    CONTENT_ONLY("Content only"),
    PDF("PDF"),
    DOCX("Word"),
    TEXT("TXT/MD")
}

data class MatchSnippet(
    val text: String,
    val highlightRanges: List<IntRange>,
    val charOffsetInDoc: Int
)

data class SearchResultItem(
    val id: Long,
    val name: String,
    val path: String,
    val parentPath: String,
    val ext: String,
    val size: Long,
    val mtime: Long,
    val isDir: Boolean,
    val accessMode: AccessMode,
    val tier2Status: Tier2Status,
    val matchedNameRanges: List<IntRange>,
    val matchedPathRanges: List<IntRange>,
    val snippets: List<MatchSnippet>,
    val contentMatchCount: Int,
    val score: Double
)

data class SearchResponse(
    val items: List<SearchResultItem>,
    val totalReturned: Int,
    val elapsedMs: Long,
    val queryError: String? = null
)

data class DatabaseStats(
    val totalEntries: Long,
    val totalFiles: Long,
    val totalDirs: Long,
    val indexedDocs: Long,
    val pendingDocs: Long,
    val skippedDocs: Long,
    val dbSizeBytes: Long
)
