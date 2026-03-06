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

import com.expediagroup.graphql.plugin.gradle.config.TimeoutConfiguration
import com.expediagroup.graphql.plugin.gradle.parameters.RetrieveSchemaParameters
import com.github.tomakehurst.wiremock.WireMockServer
import com.github.tomakehurst.wiremock.client.WireMock
import com.github.tomakehurst.wiremock.core.WireMockConfiguration
import io.mockk.every
import io.mockk.mockk
import org.gradle.api.provider.MapProperty
import org.gradle.api.provider.Property
import org.junit.jupiter.api.AfterAll
import org.junit.jupiter.api.BeforeAll
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir
import java.nio.file.Path
import kotlin.test.assertContains
import kotlin.test.assertTrue

class DownloadSDLActionTest {

    @BeforeEach
    fun setUp() {
        WireMock.reset()
        WireMock.stubFor(
            WireMock.get("/sdl")
                .willReturn(
                    WireMock.aResponse()
                        .withStatus(200)
                        .withHeader("Content-Type", "text/plain")
                        .withBody(testSchema)
                )
        )
    }

    @Test
    fun `verify DownloadSDLAction downloads schema and writes to file`(@TempDir tempDir: Path) {
        val schemaFile = tempDir.resolve("schema.graphql").toFile()

        val mockParams = mockk<RetrieveSchemaParameters>()
        every { mockParams.endpoint } returns mockProperty("${wireMockServer.baseUrl()}/sdl")
        every { mockParams.headers } returns mockMapProperty(emptyMap())
        every { mockParams.timeoutConfiguration } returns mockProperty(TimeoutConfiguration())
        every { mockParams.schemaFile } returns mockProperty(schemaFile)

        val action = object : DownloadSDLAction() {
            override fun getParameters(): RetrieveSchemaParameters = mockParams
        }
        action.execute()

        assertTrue(schemaFile.exists())
        val content = schemaFile.readText()
        assertContains(content, "helloWorld")
        assertContains(content, "Query")
    }

    @Test
    fun `verify DownloadSDLAction passes custom headers`(@TempDir tempDir: Path) {
        WireMock.reset()
        WireMock.stubFor(
            WireMock.get("/sdl")
                .withHeader("X-Custom-Header", WireMock.equalTo("custom-value"))
                .willReturn(
                    WireMock.aResponse()
                        .withStatus(200)
                        .withHeader("Content-Type", "text/plain")
                        .withBody(testSchema)
                )
        )

        val schemaFile = tempDir.resolve("schema.graphql").toFile()
        val headers: Map<String, Any> = mapOf("X-Custom-Header" to "custom-value")

        val mockParams = mockk<RetrieveSchemaParameters>()
        every { mockParams.endpoint } returns mockProperty("${wireMockServer.baseUrl()}/sdl")
        every { mockParams.headers } returns mockMapProperty(headers)
        every { mockParams.timeoutConfiguration } returns mockProperty(TimeoutConfiguration())
        every { mockParams.schemaFile } returns mockProperty(schemaFile)

        val action = object : DownloadSDLAction() {
            override fun getParameters(): RetrieveSchemaParameters = mockParams
        }
        action.execute()

        assertTrue(schemaFile.exists())
        assertContains(schemaFile.readText(), "helloWorld")
    }

    @Test
    fun `verify DownloadSDLAction uses custom timeout configuration`(@TempDir tempDir: Path) {
        val schemaFile = tempDir.resolve("schema.graphql").toFile()
        val customTimeout = TimeoutConfiguration(connect = 10_000, read = 30_000)

        val mockParams = mockk<RetrieveSchemaParameters>()
        every { mockParams.endpoint } returns mockProperty("${wireMockServer.baseUrl()}/sdl")
        every { mockParams.headers } returns mockMapProperty(emptyMap())
        every { mockParams.timeoutConfiguration } returns mockProperty(customTimeout)
        every { mockParams.schemaFile } returns mockProperty(schemaFile)

        val action = object : DownloadSDLAction() {
            override fun getParameters(): RetrieveSchemaParameters = mockParams
        }
        action.execute()

        assertTrue(schemaFile.exists())
        assertContains(schemaFile.readText(), "helloWorld")
    }

    companion object {
        internal val wireMockServer: WireMockServer = WireMockServer(WireMockConfiguration.wireMockConfig().dynamicPort())

        private val testSchema: String = ClassLoader.getSystemClassLoader().getResourceAsStream("mocks/schema.graphql")?.use {
            it.bufferedReader().readText()
        } ?: throw RuntimeException("unable to load test schema")

        @BeforeAll
        @JvmStatic
        fun oneTimeSetup() {
            wireMockServer.start()
            WireMock.configureFor(wireMockServer.port())
        }

        @AfterAll
        @JvmStatic
        fun oneTimeTearDown() {
            wireMockServer.stop()
        }
    }
}

private inline fun <reified T : Any> mockProperty(value: T): Property<T> {
    val property = mockk<Property<T>>()
    every { property.get() } returns value
    return property
}

private inline fun <reified K : Any, reified V : Any> mockMapProperty(value: Map<K, V>): MapProperty<K, V> {
    val property = mockk<MapProperty<K, V>>()
    every { property.get() } returns value
    return property
}
