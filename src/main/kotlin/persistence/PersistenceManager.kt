package persistence

import kotlinx.serialization.json.Json
import persistence.dt0.AppData
import java.nio.file.Files
import java.nio.file.Path

class PersistenceManager(
    private val filePath: Path = Path.of("data", "data.json")
) {
    private val json = Json {
        prettyPrint = true
        encodeDefaults = true
    }

    fun save(data: AppData) {
        Files.createDirectories(filePath.parent)

        val content = json.encodeToString(data)
        Files.writeString(filePath, content)
    }

    fun load(): AppData {
        if (!Files.exists(filePath)) {
            return AppData()
        }
        val content = Files.readString(filePath)

        if (content.isEmpty()) {
            return AppData()
        }
        val data = json.decodeFromString<AppData>(content)
        require(data.schemaVersion == 1) { "The schemaVersion must be 1.1" }
        return data
    }
}