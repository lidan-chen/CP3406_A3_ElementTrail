package com.example.elementtrail.data

import com.example.elementtrail.model.Element
import com.google.gson.JsonParser
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

fun interface ElementSource {
    suspend fun fetch(): List<Element>
}

class PubChemSource : ElementSource {
    override suspend fun fetch(): List<Element> = withContext(Dispatchers.IO) {
        val url = URL("https://pubchem.ncbi.nlm.nih.gov/rest/pug/periodictable/JSON")
        val connection = url.openConnection() as HttpURLConnection
        try {
            connection.connectTimeout = 8_000
            connection.readTimeout = 12_000
            connection.setRequestProperty("Accept", "application/json")
            if (connection.responseCode != HttpURLConnection.HTTP_OK) {
                throw IOException("PubChem returned HTTP ${connection.responseCode}")
            }
            connection.inputStream.bufferedReader().use { parseDeck(it.readText()) }
        } finally {
            connection.disconnect()
        }
    }
}

internal fun parseDeck(json: String): List<Element> {
    val table = JsonParser.parseString(json).asJsonObject.getAsJsonObject("Table")
    val columns = table.getAsJsonObject("Columns").getAsJsonArray("Column").map { it.asString }
    fun column(name: String) = columns.indexOf(name).also { require(it >= 0) }
    val number = column("AtomicNumber")
    val symbol = column("Symbol")
    val name = column("Name")
    val elements = table.getAsJsonArray("Row").mapNotNull { row ->
        val cells = row.asJsonObject.getAsJsonArray("Cell")
        val n = cells[number].asString.toInt()
        if (n !in 1..36) return@mapNotNull null
        Element(n, cells[symbol].asString.trim(), cells[name].asString.trim())
    }
    // Reject a partial feed before it can replace a complete offline deck.
    require(elements.map { it.number }.sorted() == (1..36).toList())
    require(elements.all { it.name.isNotBlank() && it.symbol.isNotBlank() })
    require(elements.map { it.name }.distinct().size == elements.size)
    return elements
}
