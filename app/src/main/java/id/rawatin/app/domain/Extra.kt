package id.rawatin.app.domain

import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive

/**
 * Isian tambahan barang (nomor polisi, bahan bakar, dll.) disimpan sebagai teks JSON.
 * Satu tempat untuk membaca & menulisnya. Hasil baca diingat (cache kecil), jadi teks yang
 * sama tidak di-parse ulang tiap layar digambar; beberapa layar berbagi Map yang sama.
 */
private val json = Json { ignoreUnknownKeys = true }
private const val MAKS_CACHE = 64
private val cache = object : LinkedHashMap<String, Map<String, String>>(MAKS_CACHE, 0.75f, true) {
    override fun removeEldestEntry(eldest: MutableMap.MutableEntry<String, Map<String, String>>?) = size > MAKS_CACHE
}

fun bacaExtra(s: String): Map<String, String> {
    if (s.isBlank() || s == "{}") return emptyMap()
    synchronized(cache) { cache[s]?.let { return it } }
    val hasil = runCatching { json.parseToJsonElement(s).jsonObject.mapValues { it.value.jsonPrimitive.content } }
        .getOrDefault(emptyMap())
    synchronized(cache) { cache[s] = hasil }
    return hasil
}

fun tulisExtra(m: Map<String, String>): String =
    JsonObject(m.filter { it.value.isNotBlank() }.mapValues { JsonPrimitive(it.value.trim()) }).toString()
