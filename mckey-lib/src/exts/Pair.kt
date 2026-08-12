package exts

fun <A, B> Pair<A, B>.swap(): Pair<B, A> = this.second to this.first