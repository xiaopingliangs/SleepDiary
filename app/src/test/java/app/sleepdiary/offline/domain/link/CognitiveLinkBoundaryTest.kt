package app.sleepdiary.offline.domain.link

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class CognitiveLinkBoundaryTest {
    @Test
    fun domainLinkDoesNotDependOnRoomTreatmentSafetyOrAndroid() {
        val directory = File("src/main/java/app/sleepdiary/offline/domain/link")
        val files = checkNotNull(directory.listFiles { file -> file.isFile && file.extension == "kt" }) {
            "domain.link source directory missing: ${directory.absolutePath}"
        }
        assertTrue("domain.link has no Kotlin sources", files.isNotEmpty())

        val forbiddenImports = listOf(
            "import androidx.room",
            "import android.",
            "import app.sleepdiary.offline.data",
            "import app.sleepdiary.offline.domain.safety",
            "import app.sleepdiary.offline.domain.treatment"
        )

        files.forEach { file ->
            file.readLines()
                .filter { it.trimStart().startsWith("import ") }
                .forEach { line ->
                    forbiddenImports.forEach { prefix ->
                        assertFalse(
                            "${file.name} must not contain $prefix: $line",
                            line.startsWith(prefix)
                        )
                    }
                }
        }
    }
}
