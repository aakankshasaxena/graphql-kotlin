/*
 * Copyright 2025 Expedia, Inc
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     https://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package com.expediagroup.graphql.plugin.gradle.actions

import com.expediagroup.graphql.plugin.client.generateClient
import com.expediagroup.graphql.plugin.client.generator.GraphQLScalar
import com.expediagroup.graphql.plugin.client.generator.GraphQLSerializer
import com.expediagroup.graphql.plugin.gradle.config.GraphQLParserOptions
import com.expediagroup.graphql.plugin.gradle.parameters.GenerateClientParameters
import io.mockk.every
import io.mockk.mockk
import io.mockk.mockkStatic
import io.mockk.unmockkStatic
import io.mockk.verify
import org.gradle.api.provider.ListProperty
import org.gradle.api.provider.Property
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir
import java.io.File
import java.nio.file.Path

class GenerateClientActionTest {

    @BeforeEach
    fun setUp() {
        mockkStatic("com.expediagroup.graphql.plugin.client.GenerateClientKt")
    }

    @AfterEach
    fun tearDown() {
        unmockkStatic("com.expediagroup.graphql.plugin.client.GenerateClientKt")
    }

    @Test
    fun `execute should call generateClient with correct parameters`(@TempDir tempDir: Path) {
        val outputDir = tempDir.toFile()
        val queryFile = File(tempDir.resolve("query.graphql").toString())
        queryFile.writeText("query TestQuery { hello }")

        every {
            generateClient(
                packageName = "com.example",
                allowDeprecated = false,
                customScalarsMap = emptyList(),
                serializer = GraphQLSerializer.JACKSON,
                schemaPath = any(),
                queries = listOf(queryFile),
                useOptionalInputWrapper = false,
                parserOptions = any(),
                useSharedResponseTypes = false
            )
        } returns emptyList()

        val parserOptions = GraphQLParserOptions()
        val parameters = createParameters(
            packageName = "com.example",
            allowDeprecated = false,
            customScalars = emptyList(),
            serializer = com.expediagroup.graphql.plugin.gradle.config.GraphQLSerializer.JACKSON,
            schemaPath = "schema.graphql",
            queryFiles = listOf(queryFile),
            targetDirectory = outputDir,
            useOptionalInputWrapper = false,
            parserOptions = parserOptions
        )

        val action = TestableGenerateClientAction(parameters)
        action.execute()

        verify(exactly = 1) {
            generateClient(
                packageName = "com.example",
                allowDeprecated = false,
                customScalarsMap = emptyList(),
                serializer = GraphQLSerializer.JACKSON,
                schemaPath = "schema.graphql",
                queries = listOf(queryFile),
                useOptionalInputWrapper = false,
                parserOptions = any(),
                useSharedResponseTypes = false
            )
        }
    }

    @Test
    fun `execute should pass custom scalars to generateClient`(@TempDir tempDir: Path) {
        val outputDir = tempDir.toFile()
        val queryFile = File(tempDir.resolve("query.graphql").toString())
        queryFile.writeText("query TestQuery { hello }")

        val customScalars = listOf(
            com.expediagroup.graphql.plugin.gradle.config.GraphQLScalar("UUID", "java.util.UUID", "com.example.UUIDConverter")
        )

        every {
            generateClient(
                packageName = any(),
                allowDeprecated = any(),
                customScalarsMap = listOf(GraphQLScalar("UUID", "java.util.UUID", "com.example.UUIDConverter")),
                serializer = any(),
                schemaPath = any(),
                queries = any(),
                useOptionalInputWrapper = any(),
                parserOptions = any(),
                useSharedResponseTypes = any()
            )
        } returns emptyList()

        val parserOptions = GraphQLParserOptions()
        val parameters = createParameters(
            packageName = "com.example",
            allowDeprecated = true,
            customScalars = customScalars,
            serializer = com.expediagroup.graphql.plugin.gradle.config.GraphQLSerializer.KOTLINX,
            schemaPath = "schema.graphql",
            queryFiles = listOf(queryFile),
            targetDirectory = outputDir,
            useOptionalInputWrapper = true,
            parserOptions = parserOptions
        )

        val action = TestableGenerateClientAction(parameters)
        action.execute()

        verify(exactly = 1) {
            generateClient(
                packageName = "com.example",
                allowDeprecated = true,
                customScalarsMap = listOf(GraphQLScalar("UUID", "java.util.UUID", "com.example.UUIDConverter")),
                serializer = GraphQLSerializer.KOTLINX,
                schemaPath = "schema.graphql",
                queries = listOf(queryFile),
                useOptionalInputWrapper = true,
                parserOptions = any(),
                useSharedResponseTypes = false
            )
        }
    }

    @Test
    fun `execute should pass parser options to generateClient`(@TempDir tempDir: Path) {
        val outputDir = tempDir.toFile()
        val queryFile = File(tempDir.resolve("query.graphql").toString())
        queryFile.writeText("query TestQuery { hello }")

        val parserOptions = GraphQLParserOptions(
            maxTokens = 1000,
            maxWhitespaceTokens = 500,
            maxCharacters = 2000,
            maxRuleDepth = 100,
            captureIgnoredChars = true,
            captureSourceLocation = false,
            captureLineComments = true
        )

        every {
            generateClient(
                packageName = any(),
                allowDeprecated = any(),
                customScalarsMap = any(),
                serializer = any(),
                schemaPath = any(),
                queries = any(),
                useOptionalInputWrapper = any(),
                parserOptions = any(),
                useSharedResponseTypes = any()
            )
        } returns emptyList()

        val parameters = createParameters(
            packageName = "com.example",
            allowDeprecated = false,
            customScalars = emptyList(),
            serializer = com.expediagroup.graphql.plugin.gradle.config.GraphQLSerializer.JACKSON,
            schemaPath = "schema.graphql",
            queryFiles = listOf(queryFile),
            targetDirectory = outputDir,
            useOptionalInputWrapper = false,
            parserOptions = parserOptions
        )

        val action = TestableGenerateClientAction(parameters)
        action.execute()

        verify(exactly = 1) {
            generateClient(
                packageName = "com.example",
                allowDeprecated = false,
                customScalarsMap = emptyList(),
                serializer = GraphQLSerializer.JACKSON,
                schemaPath = "schema.graphql",
                queries = listOf(queryFile),
                useOptionalInputWrapper = false,
                parserOptions = any(),
                useSharedResponseTypes = false
            )
        }
    }

    private fun createParameters(
        packageName: String,
        allowDeprecated: Boolean,
        customScalars: List<com.expediagroup.graphql.plugin.gradle.config.GraphQLScalar>,
        serializer: com.expediagroup.graphql.plugin.gradle.config.GraphQLSerializer,
        schemaPath: String,
        queryFiles: List<File>,
        targetDirectory: File,
        useOptionalInputWrapper: Boolean,
        parserOptions: GraphQLParserOptions
    ): GenerateClientParameters = mockk {
        every { this@mockk.packageName } returns mockProperty(packageName)
        every { this@mockk.allowDeprecated } returns mockProperty(allowDeprecated)
        every { this@mockk.customScalars } returns mockListProperty(customScalars)
        every { this@mockk.serializer } returns mockProperty(serializer)
        every { this@mockk.schemaPath } returns mockProperty(schemaPath)
        every { this@mockk.queryFiles } returns mockListProperty(queryFiles)
        every { this@mockk.targetDirectory } returns mockProperty(targetDirectory)
        every { this@mockk.useOptionalInputWrapper } returns mockProperty(useOptionalInputWrapper)
        every { this@mockk.parserOptions } returns mockProperty(parserOptions)
    }

    private class TestableGenerateClientAction(
        private val testParameters: GenerateClientParameters
    ) : GenerateClientAction() {
        override fun getParameters(): GenerateClientParameters = testParameters
    }

    private inline fun <reified T : Any> mockProperty(value: T): Property<T> = mockk {
        every { get() } returns value
    }

    private inline fun <reified T : Any> mockListProperty(value: List<T>): ListProperty<T> = mockk {
        every { get() } returns value
    }
}
