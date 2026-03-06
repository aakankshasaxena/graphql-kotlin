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
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir
import java.nio.file.Path

class GenerateGraalVmMetadataActionTest {

    @AfterEach
    fun tearDown() {
        unmockkStatic("com.expediagroup.graphql.plugin.graalvm.GenerateGraalVmMetadataKt")
    }

    @Test
    fun `verify GenerateGraalVmMetadataAction with mainClassName`(@TempDir tempDir: Path) {
        val outputDir = tempDir.resolve("graalvm-metadata").toFile()
        outputDir.mkdirs()
        val packages = listOf("com.example.queries")

        mockkStatic("com.expediagroup.graphql.plugin.graalvm.GenerateGraalVmMetadataKt")
        every { generateGraalVmMetadata(any(), any(), any()) } returns Unit

        val mainClassNameProp = mockk<Property<String>>()
        every { mainClassNameProp.orNull } returns "com.example.MainApp"

        val mockParams = mockk<GenerateGraalVmMetadataParameters>()
        every { mockParams.supportedPackages } returns mockListProperty(packages)
        every { mockParams.mainClassName } returns mainClassNameProp
        every { mockParams.outputDirectory } returns mockProperty(outputDir)

        val action = object : GenerateGraalVmMetadataAction() {
            override fun getParameters(): GenerateGraalVmMetadataParameters = mockParams
        }
        action.execute()

        verify(exactly = 1) {
            generateGraalVmMetadata(
                targetDirectory = outputDir,
                supportedPackages = packages,
                mainClassName = "com.example.MainApp"
            )
        }
    }

    @Test
    fun `verify GenerateGraalVmMetadataAction without mainClassName`(@TempDir tempDir: Path) {
        val outputDir = tempDir.resolve("graalvm-metadata").toFile()
        outputDir.mkdirs()
        val packages = listOf("com.example")

        mockkStatic("com.expediagroup.graphql.plugin.graalvm.GenerateGraalVmMetadataKt")
        every { generateGraalVmMetadata(any(), any(), any()) } returns Unit

        val mainClassNameProp = mockk<Property<String>>()
        every { mainClassNameProp.orNull } returns null

        val mockParams = mockk<GenerateGraalVmMetadataParameters>()
        every { mockParams.supportedPackages } returns mockListProperty(packages)
        every { mockParams.mainClassName } returns mainClassNameProp
        every { mockParams.outputDirectory } returns mockProperty(outputDir)

        val action = object : GenerateGraalVmMetadataAction() {
            override fun getParameters(): GenerateGraalVmMetadataParameters = mockParams
        }
        action.execute()

        verify(exactly = 1) {
            generateGraalVmMetadata(
                targetDirectory = outputDir,
                supportedPackages = packages,
                mainClassName = null
            )
        }
    }

    @Test
    fun `verify GenerateGraalVmMetadataAction with multiple packages`(@TempDir tempDir: Path) {
        val outputDir = tempDir.resolve("graalvm-metadata").toFile()
        outputDir.mkdirs()
        val packages = listOf("com.example.queries", "com.example.mutations", "com.example.subscriptions")

        mockkStatic("com.expediagroup.graphql.plugin.graalvm.GenerateGraalVmMetadataKt")
        every { generateGraalVmMetadata(any(), any(), any()) } returns Unit

        val mainClassNameProp = mockk<Property<String>>()
        every { mainClassNameProp.orNull } returns null

        val mockParams = mockk<GenerateGraalVmMetadataParameters>()
        every { mockParams.supportedPackages } returns mockListProperty(packages)
        every { mockParams.mainClassName } returns mainClassNameProp
        every { mockParams.outputDirectory } returns mockProperty(outputDir)

        val action = object : GenerateGraalVmMetadataAction() {
            override fun getParameters(): GenerateGraalVmMetadataParameters = mockParams
        }
        action.execute()

        verify(exactly = 1) {
            generateGraalVmMetadata(
                targetDirectory = outputDir,
                supportedPackages = packages,
                mainClassName = null
            )
        }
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
