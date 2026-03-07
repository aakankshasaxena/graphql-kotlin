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

import com.expediagroup.graphql.plugin.gradle.parameters.GenerateSDLParameters
import com.expediagroup.graphql.plugin.schema.generateSDL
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
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class GenerateSDLActionTest {

    @BeforeEach
    fun setUp() {
        mockkStatic("com.expediagroup.graphql.plugin.schema.GenerateSDLKt")
    }

    @AfterEach
    fun tearDown() {
        unmockkStatic("com.expediagroup.graphql.plugin.schema.GenerateSDLKt")
    }

    @Test
    fun `execute should generate SDL and write to schema file`(@TempDir tempDir: Path) {
        val schemaFile = tempDir.resolve("schema.graphql").toFile()
        val expectedSDL = "type Query { hello: String }"
        val supportedPackages = listOf("com.example")

        every { generateSDL(supportedPackages = supportedPackages) } returns expectedSDL

        val parameters = createParameters(
            supportedPackages = supportedPackages,
            schemaFile = schemaFile
        )

        val action = TestableGenerateSDLAction(parameters)
        action.execute()

        assertTrue(schemaFile.exists())
        assertEquals(expectedSDL, schemaFile.readText())
        verify(exactly = 1) { generateSDL(supportedPackages = supportedPackages) }
    }

    @Test
    fun `execute should pass multiple packages to generateSDL`(@TempDir tempDir: Path) {
        val schemaFile = tempDir.resolve("schema.graphql").toFile()
        val expectedSDL = "type Query { hello: String }"
        val supportedPackages = listOf("com.example.queries", "com.example.mutations")

        every { generateSDL(supportedPackages = supportedPackages) } returns expectedSDL

        val parameters = createParameters(
            supportedPackages = supportedPackages,
            schemaFile = schemaFile
        )

        val action = TestableGenerateSDLAction(parameters)
        action.execute()

        verify(exactly = 1) { generateSDL(supportedPackages = supportedPackages) }
        assertTrue(schemaFile.exists())
        assertEquals(expectedSDL, schemaFile.readText())
    }

    private fun createParameters(
        supportedPackages: List<String>,
        schemaFile: File
    ): GenerateSDLParameters = mockk {
        every { this@mockk.supportedPackages } returns mockListProperty(supportedPackages)
        every { this@mockk.schemaFile } returns mockProperty(schemaFile)
    }

    private class TestableGenerateSDLAction(
        private val testParameters: GenerateSDLParameters
    ) : GenerateSDLAction() {
        override fun getParameters(): GenerateSDLParameters = testParameters
    }

    private inline fun <reified T : Any> mockProperty(value: T): Property<T> = mockk {
        every { get() } returns value
    }

    private inline fun <reified T : Any> mockListProperty(value: List<T>): ListProperty<T> = mockk {
        every { get() } returns value
    }
}
