package com.jarvis.topper.quantum.domain.validation

/**
 * Structured error codes returned by Quantum validation and geometry engines.
 */
enum class ValidationErrorCode {
    NAN_VALUE,
    INFINITE_VALUE,
    NEGATIVE_DIMENSION,
    ZERO_DIMENSION,
    INVALID_RADIUS,
    OVERFLOW_RISK,
    INSUFFICIENT_POINTS,
    DUPLICATE_CONSECUTIVE_POINTS,
    DEGENERATE_TRIANGLE,
    DEGENERATE_POLYGON,
    NON_PLANAR_POLYGON,
    SELF_INTERSECTING_POLYGON,
    INVALID_UNIT_DIMENSION,
    UNSUPPORTED_GEOMETRY,
    EMPTY_IDENTIFIER,
    INVALID_TIMESTAMP
}

/**
 * Machine-readable and human-readable validation error.
 */
data class ValidationError(
    val code: ValidationErrorCode,
    val field: String,
    val message: String
)

/**
 * Result wrapper enforcing structured error handling instead of silently returning zero
 * or crashing on invalid inputs.
 */
sealed class ValidationResult<out T> {
    data class Success<out T>(val value: T) : ValidationResult<T>()
    data class Failure(val errors: List<ValidationError>) : ValidationResult<Nothing>() {
        init {
            require(errors.isNotEmpty()) { "ValidationResult.Failure must contain at least one error" }
        }
    }

    val isSuccess: Boolean get() = this is Success
    val isFailure: Boolean get() = this is Failure

    fun getOrNull(): T? = (this as? Success)?.value

    fun errorsOrEmpty(): List<ValidationError> = (this as? Failure)?.errors.orEmpty()

    inline fun <R> map(transform: (T) -> R): ValidationResult<R> = when (this) {
        is Success -> Success(transform(value))
        is Failure -> this
    }

    companion object {
        fun failure(
            code: ValidationErrorCode,
            field: String,
            message: String
        ): Failure = Failure(listOf(ValidationError(code = code, field = field, message = message)))
    }
}
