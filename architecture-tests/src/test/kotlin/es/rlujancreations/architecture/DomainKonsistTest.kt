package es.rlujancreations.architecture

import com.lemonappdev.konsist.api.Konsist
import kotlin.test.Test
import kotlin.test.assertTrue

private const val CORE_BASE_PACKAGE = "es.rlujancreations.core"

class DomainKonsistTest {
    private val domainScope = Konsist.scopeFromDirectory("core/domain/src/commonMain")

    @Test
    fun `Konsist finds the domain's source code`() {
        assertTrue(
            domainScope.files.isNotEmpty(),
            "Konsist did not find any domain files.",
        )

        assertTrue(
            domainScope.interfaces().any { it.name == "Result" },
            "Template Result interface not found",
        )
    }

    @Test
    fun `The domain does not concern itself with data or presentation`() {
        assertTrue(domainScope.files.isNotEmpty(), "Empty scope")

        val forbiddenImports =
            domainScope.files.flatMap { file ->
                file.imports
                    .filter { declaration ->
                        declaration.name.startsWith("$CORE_BASE_PACKAGE.data.") ||
                            declaration.name.startsWith("$CORE_BASE_PACKAGE.presentation.")
                    }.map { declaration -> "${file.path}: ${declaration.name}" }
            }

        assertTrue(
            forbiddenImports.isEmpty(),
            "Prohibited imports in domain:\n${forbiddenImports.joinToString("\n")}",
        )
    }
}
