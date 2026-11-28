package persistence

import kotlinx.serialization.json.Json
import persistence.dt0.AppData
import java.nio.file.AtomicMoveNotSupportedException
import java.nio.file.Files
import java.nio.file.Path
import java.nio.file.StandardCopyOption

class PersistenceManager(
    private val filePath: Path = Path.of("data", "wildlife-data.json")
) {
    private val json = Json {
        prettyPrint = true
        encodeDefaults = true
    }

    fun save(data: AppData) {
        val parent = filePath.toAbsolutePath().parent
        Files.createDirectories(parent)
        val temporaryFile = Files.createTempFile(
            parent,
            "wildlife-",
            ".tmp"
        )
        try {
            val content = json.encodeToString(data)
            Files.writeString(temporaryFile, content)
            Files.move(temporaryFile, filePath, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE)
        } catch (ex: AtomicMoveNotSupportedException) {
            Files.move(temporaryFile, filePath, StandardCopyOption.REPLACE_EXISTING)
        } finally {
            Files.deleteIfExists(temporaryFile)
        }


    }

    fun load(): AppData {
        if (!Files.exists(filePath)) {
            return AppData()
        }
        val content = Files.readString(filePath)

        if (content.isBlank()) {
            return AppData()
        }
        val data = json.decodeFromString<AppData>(content)
        require(data.schemaVersion == 1) { "The schemaVersion must be 1.1" }
        return data
    }
}