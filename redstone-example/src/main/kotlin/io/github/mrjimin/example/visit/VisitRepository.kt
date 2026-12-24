package io.github.mrjimin.example.visit

import io.github.mrjimin.redstone.annotation.Repository
import io.github.mrjimin.redstone.exposed.ExposedTemplate
import io.github.mrjimin.redstone.exposed.player.PlayerDataRepository
import org.jetbrains.exposed.v1.core.eq
import org.jetbrains.exposed.v1.jdbc.JdbcTransaction
import org.jetbrains.exposed.v1.jdbc.insert
import org.jetbrains.exposed.v1.jdbc.selectAll
import org.jetbrains.exposed.v1.jdbc.update
import java.util.UUID

/** DSL example. */
@Repository
class VisitRepository(exposed: ExposedTemplate) : PlayerDataRepository<VisitData>(exposed) {
    override fun JdbcTransaction.load(uuid: UUID): VisitData? =
        Visits.selectAll()
            .where { Visits.player eq uuid.toString() }
            .singleOrNull()
            ?.let { VisitData(it[Visits.count]) }

    override fun create(uuid: UUID) = VisitData()

    override fun JdbcTransaction.save(uuid: UUID, data: VisitData) {
        val updated = Visits.update({ Visits.player eq uuid.toString() }) { it[count] = data.count }
        if (updated == 0) {
            Visits.insert {
                it[player] = uuid.toString()
                it[count] = data.count
            }
        }
    }
}
