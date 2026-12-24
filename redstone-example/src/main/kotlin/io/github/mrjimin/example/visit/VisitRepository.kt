package io.github.mrjimin.example.visit

import io.github.mrjimin.redstone.annotation.Repository
import io.github.mrjimin.redstone.database.player.PlayerRepository
import org.jetbrains.exposed.v1.core.ResultRow
import org.jetbrains.exposed.v1.core.statements.UpdateBuilder
import java.util.UUID

@Repository
class VisitRepository : PlayerRepository<VisitData>(Visits) {
    override fun create(uuid: UUID) = VisitData()

    override fun read(row: ResultRow) = VisitData(row[Visits.count])

    override fun write(row: UpdateBuilder<*>, data: VisitData) {
        row[Visits.count] = data.count
    }
}
