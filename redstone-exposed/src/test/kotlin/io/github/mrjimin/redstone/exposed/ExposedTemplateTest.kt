package io.github.mrjimin.redstone.exposed

import io.github.mrjimin.redstone.context.RedstoneContext
import io.github.mrjimin.redstone.exposed.annotation.ExposedTable
import kotlinx.coroutines.runBlocking
import org.jetbrains.exposed.v1.core.Table
import org.jetbrains.exposed.v1.jdbc.Database
import org.jetbrains.exposed.v1.jdbc.insert
import org.jetbrains.exposed.v1.jdbc.selectAll
import java.nio.file.Files
import kotlin.test.Test
import kotlin.test.assertEquals

@ExposedTable
private object Players : Table("players") {
    val name = varchar("name", 16)
}

class ExposedTemplateTest {
    @Test
    fun createsTablesAndRunsTransactions() {
        val folder = Files.createTempDirectory("redstone").toFile()

        createDataSource(DatabaseProperties(), folder, "test").use { dataSource ->
            val context = RedstoneContext()
            context.registerSingleton(Database.connect(dataSource))
            context.register(Players::class, ExposedTemplate::class)
            context.refresh()

            val exposed = context.get<ExposedTemplate>()
            val count = runBlocking {
                exposed.execute { Players.insert { it[name] = "Steve" } }
                exposed.execute { Players.selectAll().count() }
            }
            assertEquals(1L, count)
        }
        folder.deleteRecursively()
    }
}
