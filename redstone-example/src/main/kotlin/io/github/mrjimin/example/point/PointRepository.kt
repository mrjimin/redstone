package io.github.mrjimin.example.point

import io.github.mrjimin.redstone.annotation.Repository
import io.github.mrjimin.redstone.database.player.PlayerRepository
import org.jetbrains.exposed.v1.core.ResultRow
import org.jetbrains.exposed.v1.core.statements.UpdateBuilder
import java.util.UUID

@Repository
class PointRepository : PlayerRepository<PointData>(Points) {
    override fun create(uuid: UUID) = PointData()

    override fun read(row: ResultRow) = PointData(row[Points.amount])

    override fun write(row: UpdateBuilder<*>, data: PointData) {
        row[Points.amount] = data.amount
    }
}
