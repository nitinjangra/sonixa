package com.pixelpushers.sonixa.util

sealed class ResourceResult<out T> {
    data class Success<out T>(val data: T) : ResourceResult<T>()
    data class Error(val exception: Throwable, val userMessage: String) : ResourceResult<Nothing>()
    object Loading : ResourceResult<Nothing>()

    val isSuccess: Boolean get() = this is Success
    val isError: Boolean get() = this is Error

    fun getOrNull(): T? = (this as? Success)?.data

    companion object {
        inline fun <T> runCatchingSafely(
            errorMessage: String = "Operation failed",
            block: () -> T
        ): ResourceResult<T> {
            return try {
                Success(block())
            } catch (t: Throwable) {
                Error(t, t.localizedMessage ?: errorMessage)
            }
        }
    }
}
