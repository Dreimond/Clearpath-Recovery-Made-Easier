package com.example.data.model

enum class ResourceCategory(val label: String) {
    IMMEDIATE_HELP("24/7 Helplines"),
    MUTUAL_SUPPORT("Support Groups"),
    TREATMENT("Treatment Locators"),
    FAMILY_FRIENDS("Family & Friends"),
    MEDICAL_INFO("Medical & Guides")
}

data class RecoveryResource(
    val id: String,
    val title: String,
    val subtitle: String,
    val description: String,
    val category: ResourceCategory,
    val phoneDisplay: String? = null,
    val phoneDial: String? = null,
    val smsNumber: String? = null,
    val smsBody: String? = null,
    val websiteUrl: String? = null,
    val availability: String,
    val isUrgent: Boolean = false
)

data class FirstMeetingFaq(
    val id: String,
    val question: String,
    val answer: String
)

data class RecoveryStep(
    val number: Int,
    val text: String
)

data class LiteratureItem(
    val id: String,
    val title: String,
    val authorOrSource: String,
    val summary: String,
    val url: String,
    val tag: String
)

data class RecoveryArticle(
    val id: String,
    val title: String,
    val source: String,
    val readTime: String,
    val summary: String,
    val url: String,
    val topic: String
)

