package exts

import java.math.BigInteger
import java.security.MessageDigest

object MD5 {
    val md = MessageDigest.getInstance("MD5")
    fun of(input:String): String =
        BigInteger(1, md.digest(input.toByteArray())).toString(16).padStart(32, '0')

    fun ofIdx(s: String, idx: Long) = of("$s$idx")
}