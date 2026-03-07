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

import com.expediagroup.graphql.plugin.graalvm.generateGraalVmMetadata
import com.expediagroup.graphql.plugin.gradle.parameters.GenerateGraalVmMetadataParameters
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

class GenerateGraalVmMetadataActionTest {

    @BeforeEach
    fun setUp() {
        mockkStatic("com.expediagroup.graphql.plugin.graalvm.GenerateGraalVmMetadataKt")
    }

    @AfterEach
    fun tearDown() {
        unmockkStatic("com.expediagroup.graphql.plugin.graalvm.GenerateGraalVmMetadataKt")
    }

    @Test
    fun `execute should generate GraalVM metadata with main class name`(@TempDir tempDir: Path) {
        val outputDir = tempDir.toFile()
        val supportedPackages = listOf("com.example")
        val mainClassName = "com.example.ApplicationKt"

        every {
            generateGraalVmMetadata(
                targetDirectory = outputDir,
                supportedPackages = supportedPackages,
                mainClassName = mainClassName
            )
        } returns Unit

        val parameters = createParameters(
            supportedPackages = supportedPackages,
            mainClassName = mainClassName,
            outputDirectory = outputDir
        )

        val action = TestableGenerateGraalVmMetadataAction(parameters)
        action.execute()

        verify(exactly = 1) {
            generateGraalVmMetadata(
                targetDirectory = outputDir,
                supportedPackages = supportedPackages,
                mainClassName = mainClassName
            )
        }
    }

    @Test
    fun `execute should generate GraalVM metadata without main class name`(@TempDir tempDir: Path) {
        val outputDir = tempDir.toFile()
        val supportedPackages = listOf("com.example")

        every {
            generateGraalVmMetadata(
                targetDirectory = outputDir,
                supportedPackages = supportedPackages,
                mainClassName = null
            )
        } returns Unit

        val parameters = createParameters(
            supportedPackages = supportedPackages,
            mainClassName = null,
            outputDirectory = outputDir
        )

        val action = TestableGenerateGraalVmMetadataAction(parameters)
        action.execute()

        verify(exactly = 1) {
            generateGraalVmMetadata(
                targetDirectory = outputDir,
                supportedPackages = supportedPackages,
                mainClassName = null
            )
        }
    }

    @Test
    fun `execute should pass multiple packages to generateGraalVmMetadata`(@TempDir tempDir: Path) {
        val outputDir = tempDir.toFile()
        val supportedPackages = listOf("com.example.queries", "com.example.mutations")

        every {
            generateGraalVmMetadata(
                targetDirectory = outputDir,
                supportedPackages = supportedPackages,
                mainClassName = null
            )
        } returns Unit

        val parameters = createParameters(
            supportedPackages = supportedPackages,
            mainClassName = null,
            outputDirectory = outputDir
        )

        val action = TestableGenerateGraalVmMetadataAction(parameters)
        action.execute()

        verify(exactly = 1) {
            generateGraalVmMetadata(
                targetDirectory = outputDir,
                supportedPackages = supportedPackages,
                mainClassName = null
            )
        }
    }

    private fun createParameters(
        supportedPackages: List<String>,
        mainClassName: String?,
        outputDirectory: File
    ): GenerateGraalVmMetadataParameters = mockk {
        every { this@mockk.supportedPackages } returns mockListProperty(supportedPackages)
        every { this@mockk.mainClassName } returns mockNullableProperty(mainClassName)
        every { this@mockk.outputDirectory } returns mockProperty(outputDirectory)
    }

    private class TestableGenerateGraalVmMetadataAction(
        private val testParameters: GenerateGraalVmMetadataParameters
    ) : GenerateGraalVmMetadataAction() {
        override fun getParameters(): GenerateGraalVmMetadataParameters = testParameters
    }

    private inline fun <reified T : Any> mockProperty(value: T): Property<T> = mockk {
        every { get() } returns value
    }

    private inline fun <reified T : Any> mockListProperty(value: List<T>): ListProperty<T> = mockk {
        every { get() } returns value
    }

    private inline fun <reified T : Any> mockNullableProperty(value: T?): Property<T> = mockk {
        every { orNull } returns value
    }
}
