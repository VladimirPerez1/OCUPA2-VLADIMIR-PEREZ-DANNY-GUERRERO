package edu.itla.ocupa2.data.remote.dto

data class JobType(
    val key: String,
    val name: String?,
    val customFields: List<CustomField>? = null
)

data class CustomField(
    val key: String,
    val label: String,
    val type: String, // text, number, date, select, check
    val required: Boolean,
    val options: List<String>? = null
)