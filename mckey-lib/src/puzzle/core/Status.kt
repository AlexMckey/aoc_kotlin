package puzzle.core

enum class Status {
    VERIFIED,
    FAILED,
    UNSOLVED,
    ERROR
}

sealed interface SolError {
    data class Timeout(val ms: Long) : SolError
    data class RuntimeError(val exception: Throwable) : SolError
}
