package io.github.mrjimin.redstone

import io.github.mrjimin.redstone.annotations.Service
import kotlin.test.Test
import kotlin.test.assertContains

class ComponentScannerTest {

    @Service
    class HomeService

    @Test
    fun `Service도 컴포넌트로 찾는다`() {
        val found = ComponentScanner.scan(ComponentScannerTest::class.java)

        assertContains(found, HomeService::class)
    }
}