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

import com.expediagroup.graphql.plugin.client.downloadSchema
import com.expediagroup.graphql.plugin.gradle.config.TimeoutConfiguration
import com.expediagroup.graphql.plugin.gradle.parameters.RetrieveSchemaParameters
import io.mockk.every
import io.mockk.mockk
import io.mockk.mockkStatic
import io.mockk.unmockkStatic
import io.mockk.verify
import org.gradle.api.provider.MapProperty
import org.gradle.api.provider.Property
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir
import java.io.File
import java.nio.file.Path
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class DownloadSDLActionTest {

    @BeforeEach
    fun setUp() {
        mockkStatic("com.expediagroup.graphql.plugin.client.DownloadSchemaKt")
    }

    @AfterEach
    fun tearDown() {
        unmockkStatic("com.expediagroup.graphql.plugin.client.DownloadSchemaKt")
    }

    @Test
    fun `execute should download schema and write to file`(@TempDir tempDir: Path) {
        val schemaFile = tempDir.resolve("schema.graphql").toFile()
        val expectedSchema = "type Query { hello: String }"
        val timeout = TimeoutConfiguration(connect = 5000, read = 15000)

        every {
            downloadSchema(
                endpoint = "http://localhost:8080/sdl",
                httpHeaders = emptyMap(),
                connectTimeout = 5000,
                readTimeout = 15000
            )
        } returns expectedSchema

        val parameters = createParameters(
            endpoint = "http://localhost:8080/sdl",
            headers = emptyMap(),
            timeout = timeout,
            schemaFile = schemaFile
        )

        val action = TestableDownloadSDLAction(parameters)
        action.execute()

        assertTrue(schemaFile.exists())
        assertEquals(expectedSchema, schemaFile.readText())
    }

    @Test
    fun `execute should pass custom headers to downloadSchema`(@TempDir tempDir: Path) {
        val schemaFile = tempDir.resolve("schema.graphql").toFile()
        val expectedSchema = "type Query { hello: String }"
        val timeout = TimeoutConfiguration(connect = 10000, read = 30000)
        val customHeaders = mapOf<String, Any>("Authorization" to "Bearer token123")

        every {
            downloadSchema(
                endpoint = "http://localhost:8080/sdl",
                httpHeaders = customHeaders,
                connectTimeout = 10000,
                readTimeout = 30000
            )
        } returns expectedSchema

        val parameters = createParameters(
            endpoint = "http://localhost:8080/sdl",
            headers = customHeaders,
            timeout = timeout,
            schemaFile = schemaFile
        )

        val action = TestableDownloadSDLAction(parameters)
        action.execute()

        verify(exactly = 1) {
            downloadSchema(
                endpoint = "http://localhost:8080/sdl",
                httpHeaders = customHeaders,
                connectTimeout = 10000,
                readTimeout = 30000
            )
        }
        assertTrue(schemaFile.exists())
        assertEquals(expectedSchema, schemaFile.readText())
    }

    private fun createParameters(
        endpoint: String,
        headers: Map<String, Any>,
        timeout: TimeoutConfiguration,
        schemaFile: File
    ): RetrieveSchemaParameters = mockk {
        every { this@mockk.endpoint } returns mockProperty(endpoint)
        every { this@mockk.headers } returns mockMapProperty(headers)
        every { this@mockk.timeoutConfiguration } returns mockProperty(timeout)
        every { this@mockk.schemaFile } returns mockProperty(schemaFile)
    }

    private class TestableDownloadSDLAction(
        private val testParameters: RetrieveSchemaParameters
    ) : DownloadSDLAction() {
        override fun getParameters(): RetrieveSchemaParameters = testParameters
    }

    private inline fun <reified T : Any> mockProperty(value: T): Property<T> = mockk {
        every { get() } returns value
    }

    private inline fun <reified K : Any, reified V : Any> mockMapProperty(value: Map<K, V>): MapProperty<K, V> = mockk {
        every { get() } returns value
    }
}
