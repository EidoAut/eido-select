/*
 * Copyright (c) 2026 EIDO AUTOMATION S.L.
 * All rights reserved.
 * Purpose: Inspect actual Kotlin declarations for attached contract documentation.
 * Responsibility: Report missing KDoc using the pinned compiler parser, including private test helpers.
 */

package com.eido.tools

import com.intellij.openapi.util.Disposer
import java.nio.file.Files
import java.nio.file.Path
import org.jetbrains.kotlin.cli.jvm.compiler.EnvironmentConfigFiles
import org.jetbrains.kotlin.cli.jvm.compiler.KotlinCoreEnvironment
import org.jetbrains.kotlin.config.CompilerConfiguration
import org.jetbrains.kotlin.psi.KtClassOrObject
import org.jetbrains.kotlin.psi.KtDeclaration
import org.jetbrains.kotlin.psi.KtEnumEntry
import org.jetbrains.kotlin.psi.KtNamedDeclaration
import org.jetbrains.kotlin.psi.KtNamedFunction
import org.jetbrains.kotlin.psi.KtObjectDeclaration
import org.jetbrains.kotlin.psi.KtPsiFactory
import org.jetbrains.kotlin.psi.KtSecondaryConstructor
import org.jetbrains.kotlin.psi.KtTreeVisitorVoid

/** Missing documentation location; enum labels and anonymous object expressions inherit their owning contract. */
private data class MissingDoc(val line: Int, val name: String)

/** Parses normalized source; CRLF must be normalized before creating compiler PSI to preserve KDoc attachment. */
private fun missingDocs(factory: KtPsiFactory, source: String): List<MissingDoc> {
    val normalized = source.replace("\r\n", "\n")
    val file = factory.createFile("Audit.kt", normalized)
    val missing = mutableListOf<MissingDoc>()

    file.accept(object : KtTreeVisitorVoid() {
        /** Visits named callables/types, including members of anonymous test adapters. */
        override fun visitDeclaration(declaration: KtDeclaration) {
            val eligible = declaration is KtNamedFunction || declaration is KtClassOrObject ||
                declaration is KtSecondaryConstructor
            val anonymous = declaration is KtObjectDeclaration && declaration.isObjectLiteral()
            val name = if (declaration is KtSecondaryConstructor) {
                "<init>"
            } else {
                (declaration as? KtNamedDeclaration)?.name
            }

            if (eligible && !anonymous && declaration !is KtEnumEntry && name != null &&
                declaration.docComment == null
            ) {
                val line = normalized.take(declaration.textOffset).count { it == '\n' } + 1
                missing += MissingDoc(line, name)
            }

            super.visitDeclaration(declaration)
        }
    })

    return missing
}

/** Guards parser coverage for private functions, annotations, CRLF and named members of anonymous adapters. */
private fun verifyParser(factory: KtPsiFactory) {
    check(missingDocs(factory, "class Undocumented { private fun hidden() = Unit }").size == 2)
    check(missingDocs(factory, "/** Contract. */\r\n@Deprecated(\"fixture\")\r\nclass Documented").isEmpty())
    check(missingDocs(factory, "val fixture = object { fun hidden() = Unit }").single().name == "hidden")
    check(missingDocs(factory, "/** Stages. */ enum class Stage { READY, DONE }").isEmpty())
    check(missingDocs(factory, "/** Type. */ class Sample { constructor() }").single().name == "<init>")
}

/** Audits explicit source paths and emits tab-separated findings; parser lifetime is always disposed. */
@OptIn(org.jetbrains.kotlin.K1Deprecation::class, CompilerConfiguration.Internals::class)
fun main(args: Array<String>) {
    require(args.isNotEmpty()) { "Explicit Kotlin source paths are required" }
    val disposable = Disposer.newDisposable()

    try {
        val environment = KotlinCoreEnvironment.createForProduction(
            disposable,
            CompilerConfiguration(),
            EnvironmentConfigFiles.JVM_CONFIG_FILES
        )
        val factory = KtPsiFactory(environment.project, false)
        verifyParser(factory)

        for (name in args) {
            for (missing in missingDocs(factory, Files.readString(Path.of(name)))) {
                println("$name\t${missing.line}\t${missing.name}")
            }
        }
    } finally {
        Disposer.dispose(disposable)
    }
}
