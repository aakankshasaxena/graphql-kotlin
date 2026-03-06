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
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir
import java.nio.file.Path
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class GenerateSDLActionTest {

    @AfterEach
    fun tearDown() {
        unmockkStatic("com.expediagroup.graphql.plugin.schema.GenerateSDLKt")
    }

    @Test
    fun `verify GenerateSDLAction generates SDL and writes to file`(@TempDir tempDir: Path) {
        val schemaFile = tempDir.resolve("schema.graphql").toFile()
        val expectedSDL = "type Query {\n  hello: String!\n}\n"

        mockkStatic("com.expediagroup.graphql.plugin.schema.GenerateSDLKt")
        every { generateSDL(supportedPackages = listOf("com.example")) } returns expectedSDL

        val mockParams = mockk<GenerateSDLParameters>()
        every { mockParams.supportedPackages } returns mockListProperty(listOf("com.example"))
        every { mockParams.schemaFile } returns mockProperty(schemaFile)

        val action = object : GenerateSDLAction() {
            override fun getParameters(): GenerateSDLParameters = mockParams
        }
        action.execute()

        assertTrue(schemaFile.exists())
        assertEquals(expectedSDL, schemaFile.readText())
    }

    @Test
    fun `verify GenerateSDLAction passes multiple supported packages`(@TempDir tempDir: Path) {
        val schemaFile = tempDir.resolve("schema.graphql").toFile()
        val packages = listOf("com.example.queries", "com.example.mutations")
        val expectedSDL = "type Query {\n  hello: String!\n}\ntype Mutation {\n  update: String!\n}\n"

        mockkStatic("com.expediagroup.graphql.plugin.schema.GenerateSDLKt")
        every { generateSDL(supportedPackages = packages) } returns expectedSDL

        val mockParams = mockk<GenerateSDLParameters>()
        every { mockParams.supportedPackages } returns mockListProperty(packages)
        every { mockParams.schemaFile } returns mockProperty(schemaFile)

        val action = object : GenerateSDLAction() {
            override fun getParameters(): GenerateSDLParameters = mockParams
        }
        action.execute()

        assertTrue(schemaFile.exists())
        assertEquals(expectedSDL, schemaFile.readText())
        verify(exactly = 1) { generateSDL(supportedPackages = packages) }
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
