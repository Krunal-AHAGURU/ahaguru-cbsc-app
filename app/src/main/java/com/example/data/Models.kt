package com.example.data

data class VideoItem(
    val id: String,
    val subject: String,
    val displayOrder: String,
    val url: String,
    val subtitle: String,
    val chapterName: String,
    val subtitleJson: String,
    val title: String,
    val summaryJsonPath: String,
    val mindmap: String
)

data class TranscriptLine(
    val timestamp: String, // e.g. "02:15"
    val milliseconds: Long, // e.g. 135000L
    val text: String
)

data class MCQItem(
    val question: String,
    val options: List<String>,
    val correctIndex: Int,
    val explanation: String
)

data class QandAItem(
    val question: String,
    val answer: String,
    val formula: String? = null
)

data class ChapterSummary(
    val heading: String,
    val bullets: List<String>,
    val formulaBox: String? = null,
    val explanationFootnote: String? = null,
    val tags: List<String>
)

data class MindMapNode(
    val label: String,
    val items: List<String> = emptyList(),
    val subNodes: List<MindMapNode> = emptyList()
)
