package dev.felicityiris.remotesysmon.protocol

data class ErrorMessage(
    val type: String,
    val code: String,
    val message: String
)