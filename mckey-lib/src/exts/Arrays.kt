package exts

inline fun <reified T> Array<Array<T>>.transpose(): Array<Array<T>> =
    Array(this[0].size) { i -> Array(this.size) { j -> this[j][i] } }
