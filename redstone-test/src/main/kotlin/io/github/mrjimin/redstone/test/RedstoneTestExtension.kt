package io.github.mrjimin.redstone.test

import org.junit.jupiter.api.extension.AfterEachCallback
import org.junit.jupiter.api.extension.BeforeEachCallback
import org.junit.jupiter.api.extension.ExtensionContext
import org.junit.jupiter.api.extension.ParameterContext
import org.junit.jupiter.api.extension.ParameterResolver

/** See [RedstoneTest]. The mock server is global, so these tests cannot run in parallel. */
class RedstoneTestExtension : BeforeEachCallback, AfterEachCallback, ParameterResolver {
    private var server: TestServer? = null

    override fun beforeEach(context: ExtensionContext) {
        server(context)
    }

    override fun afterEach(context: ExtensionContext) {
        server?.close()
        server = null
    }

    override fun supportsParameter(parameter: ParameterContext, context: ExtensionContext): Boolean =
        parameter.parameter.type == TestServer::class.java

    override fun resolveParameter(parameter: ParameterContext, context: ExtensionContext): Any = server(context)

    private fun server(context: ExtensionContext): TestServer = server ?: run {
        val annotation = generateSequence<Class<*>>(context.requiredTestClass) { it.enclosingClass }
            .firstNotNullOf { it.getAnnotation(RedstoneTest::class.java) }
        TestServer.start(annotation.value.java).also { server = it }
    }
}
