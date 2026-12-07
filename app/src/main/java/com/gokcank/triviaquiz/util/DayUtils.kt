package com.gokcank.triviaquiz.util

import java.util.TimeZone

/** Belirtilen milisaniye ve saat dilimi sapmasına göre takvim gününü (epoch day) hesaplar. */
fun epochDayFromMillis(nowMillis: Long, offsetMillis: Int): Long =
    (nowMillis + offsetMillis) / 86_400_000L

/**
 * Cihaz-yerel takvim günü (epoch'tan bu yana gün sayısı).
 * minSdk 24'te java.time yok (desugaring eklenmedi) — aritmetik hesap.
 */
fun currentEpochDay(): Long {
    val now = System.currentTimeMillis()
    return epochDayFromMillis(now, TimeZone.getDefault().getOffset(now))
}
