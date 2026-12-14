package com.takeruf.perapplocale.data

import android.util.JsonReader
import android.util.JsonToken
import android.util.JsonWriter
import java.io.InputStream
import java.io.StringWriter
import java.nio.ByteBuffer

/** Version 1 stores Android LocaleList.toLanguageTags(), including fallback order. */
internal object BackupJson {
    private const val MAX_BYTES = 2 * 1024 * 1024
    private const val MAX_APPS = 10_000

    fun encode(entries: LocaleBackup): String {
        require(entries.size <= MAX_APPS)
        val output = StringWriter()
        JsonWriter(output).use { json ->
            json.setIndent("  ")
            json.beginObject().name("version").value(1L).name("apps").beginArray()
            for ((key, tags) in entries) {
                json.beginObject()
                    .name("package").value(key.packageName)
                    .name("clone").value(key.clone)
                    .name("locales").value(tags)
                    .endObject()
            }
            json.endArray().endObject()
        }
        return output.toString().also { require(it.toByteArray().size <= MAX_BYTES) }
    }

    fun read(input: InputStream): LocaleBackup {
        val bytes = input.readNBytes(MAX_BYTES + 1)
        require(bytes.size <= MAX_BYTES)
        return decode(Charsets.UTF_8.newDecoder().decode(ByteBuffer.wrap(bytes)).toString())
    }

    fun decode(text: String): LocaleBackup = JsonReader(text.reader()).use { json ->
        var versionSeen = false
        var appsSeen = false
        val entries = mutableMapOf<BackupTarget, String>()
        json.beginObject()
        while (json.hasNext()) {
            when (json.nextName()) {
                "version" -> {
                    require(!versionSeen && json.peek() == JsonToken.NUMBER && json.nextString() == "1")
                    versionSeen = true
                }
                "apps" -> {
                    require(!appsSeen)
                    appsSeen = true
                    json.beginArray()
                    while (json.hasNext()) {
                        require(entries.size < MAX_APPS)
                        val (key, tags) = json.readEntry()
                        require(entries.put(key, tags) == null)
                    }
                    json.endArray()
                }
                else -> error("Unknown backup field")
            }
        }
        json.endObject()
        require(versionSeen && appsSeen && json.peek() == JsonToken.END_DOCUMENT)
        entries
    }

    private fun JsonReader.readEntry(): Pair<BackupTarget, String> {
        var pkg: String? = null
        var clone: Boolean? = null
        var tags: String? = null
        beginObject()
        while (hasNext()) {
            when (nextName()) {
                "package" -> {
                    require(pkg == null && peek() == JsonToken.STRING)
                    pkg = nextString()
                    require(isBackupPackage(pkg))
                }
                "clone" -> {
                    require(clone == null && peek() == JsonToken.BOOLEAN)
                    clone = nextBoolean()
                }
                "locales" -> {
                    require(tags == null && peek() == JsonToken.STRING)
                    tags = checkedTags(nextString())
                }
                else -> error("Unknown app field")
            }
        }
        endObject()
        return BackupTarget(requireNotNull(pkg), requireNotNull(clone)) to requireNotNull(tags)
    }
}
