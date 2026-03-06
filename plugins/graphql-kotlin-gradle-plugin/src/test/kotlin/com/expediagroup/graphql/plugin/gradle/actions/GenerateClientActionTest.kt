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
import com.expediagroup.graphql.plugin.gradle.config.GraphQLParserOptions
import com.expediagroup.graphql.plugin.gradle.config.GraphQLScalar
import com.expediagroup.graphql.plugin.gradle.config.GraphQLSerializer
import com.expediagroup.graphql.plugin.gradle.parameters.GenerateClientParameters
import com.squareup.kotlinpoet.FileSpec
import io.mockk.every
import io.mockk.mockk
import io.mockk.mockkStatic
import io.mockk.unmockkStatic
import io.mockk.verify
import org.gradle.api.provider.ListProperty
import org.gradle.api.provider.Property
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir
import java.io.File
import java.nio.file.Path

class GenerateClientActionTest {

    @AfterEach
    fun tearDown() {
        unmockkStatic("com.expediagroup.graphql.plugin.client.GenerateClientKt")
    }

    @Test
    fun `verify GenerateClientAction extracts parameters and delegates to generateClient`(@TempDir tempDir: Path) {
        val targetDir = tempDir.resolve("output").toFile()
        targetDir.mkdirs()

        val mockFileSpec = mockk<FileSpec>()
        every { mockFileSpec.writeTo(any<File>()) } answers { firstArg() }

        mockkStatic("com.expediagroup.graphql.plugin.client.GenerateClientKt")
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
        } returns listOf(mockFileSpec)

        val queryFile = tempDir.resolve("TestQuery.graphql").toFile()
        queryFile.writeText("query TestQuery { helloWorld }")

        val mockParams = mockk<GenerateClientParameters>()
        every { mockParams.packageName } returns mockProperty("com.example.generated")
        every { mockParams.allowDeprecated } returns mockProperty(false)
        every { mockParams.customScalars } returns mockListProperty(emptyList())
        every { mockParams.serializer } returns mockProperty(GraphQLSerializer.JACKSON)
        every { mockParams.schemaPath } returns mockProperty("schema.graphql")
        every { mockParams.queryFiles } returns mockListProperty(listOf(queryFile))
        every { mockParams.targetDirectory } returns mockProperty(targetDir)
        every { mockParams.useOptionalInputWrapper } returns mockProperty(false)
        every { mockParams.parserOptions } returns mockProperty(GraphQLParserOptions())

        val action = object : GenerateClientAction() {
            override fun getParameters(): GenerateClientParameters = mockParams
        }
        action.execute()

        verify(exactly = 1) {
            generateClient(
                packageName = "com.example.generated",
                allowDeprecated = false,
                customScalarsMap = emptyList(),
                serializer = com.expediagroup.graphql.plugin.client.generator.GraphQLSerializer.JACKSON,
                schemaPath = "schema.graphql",
                queries = listOf(queryFile),
                useOptionalInputWrapper = false,
                parserOptions = any(),
                useSharedResponseTypes = false
            )
        }
        verify(exactly = 1) { mockFileSpec.writeTo(targetDir) }
    }

    @Test
    fun `verify GenerateClientAction with custom scalars`(@TempDir tempDir: Path) {
        val targetDir = tempDir.resolve("output").toFile()
        targetDir.mkdirs()

        val mockFileSpec = mockk<FileSpec>()
        every { mockFileSpec.writeTo(any<File>()) } answers { firstArg() }

        mockkStatic("com.expediagroup.graphql.plugin.client.GenerateClientKt")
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
        } returns listOf(mockFileSpec)

        val customScalars = listOf(
            GraphQLScalar("UUID", "java.util.UUID", "com.example.UUIDConverter")
        )

        val mockParams = mockk<GenerateClientParameters>()
        every { mockParams.packageName } returns mockProperty("com.example.generated")
        every { mockParams.allowDeprecated } returns mockProperty(true)
        every { mockParams.customScalars } returns mockListProperty(customScalars)
        every { mockParams.serializer } returns mockProperty(GraphQLSerializer.KOTLINX)
        every { mockParams.schemaPath } returns mockProperty("schema.graphql")
        every { mockParams.queryFiles } returns mockListProperty(emptyList())
        every { mockParams.targetDirectory } returns mockProperty(targetDir)
        every { mockParams.useOptionalInputWrapper } returns mockProperty(true)
        every { mockParams.parserOptions } returns mockProperty(GraphQLParserOptions())

        val action = object : GenerateClientAction() {
            override fun getParameters(): GenerateClientParameters = mockParams
        }
        action.execute()

        verify(exactly = 1) {
            generateClient(
                packageName = "com.example.generated",
                allowDeprecated = true,
                customScalarsMap = match { scalars ->
                    scalars.size == 1 &&
                        scalars[0].scalar == "UUID" &&
                        scalars[0].type == "java.util.UUID" &&
                        scalars[0].converter == "com.example.UUIDConverter"
                },
                serializer = com.expediagroup.graphql.plugin.client.generator.GraphQLSerializer.KOTLINX,
                schemaPath = "schema.graphql",
                queries = emptyList(),
                useOptionalInputWrapper = true,
                parserOptions = any(),
                useSharedResponseTypes = false
            )
        }
    }

    @Test
    fun `verify GenerateClientAction writes multiple generated files`(@TempDir tempDir: Path) {
        val targetDir = tempDir.resolve("output").toFile()
        targetDir.mkdirs()

        val mockFileSpec1 = mockk<FileSpec>()
        val mockFileSpec2 = mockk<FileSpec>()
        every { mockFileSpec1.writeTo(any<File>()) } answers { firstArg() }
        every { mockFileSpec2.writeTo(any<File>()) } answers { firstArg() }

        mockkStatic("com.expediagroup.graphql.plugin.client.GenerateClientKt")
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
        } returns listOf(mockFileSpec1, mockFileSpec2)

        val mockParams = mockk<GenerateClientParameters>()
        every { mockParams.packageName } returns mockProperty("com.example.generated")
        every { mockParams.allowDeprecated } returns mockProperty(false)
        every { mockParams.customScalars } returns mockListProperty(emptyList())
        every { mockParams.serializer } returns mockProperty(GraphQLSerializer.JACKSON)
        every { mockParams.schemaPath } returns mockProperty("schema.graphql")
        every { mockParams.queryFiles } returns mockListProperty(emptyList())
        every { mockParams.targetDirectory } returns mockProperty(targetDir)
        every { mockParams.useOptionalInputWrapper } returns mockProperty(false)
        every { mockParams.parserOptions } returns mockProperty(GraphQLParserOptions())

        val action = object : GenerateClientAction() {
            override fun getParameters(): GenerateClientParameters = mockParams
        }
        action.execute()

        verify(exactly = 1) { mockFileSpec1.writeTo(targetDir) }
        verify(exactly = 1) { mockFileSpec2.writeTo(targetDir) }
    }
}

private inline fun <reified T : Any> mockProperty(value: T): Property<T> {
    val property = mockk<Property<T>>()
    every { property.get() } returns value
    return property
}

private inline fun <reified T : Any> mockListProperty(value: List<T>): ListProperty<T> {
    val property = mockk<ListProperty<T>>()
    every { property.get() } returns value
    return property
}
