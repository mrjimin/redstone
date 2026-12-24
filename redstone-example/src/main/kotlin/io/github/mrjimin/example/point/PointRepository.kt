package io.github.mrjimin.example.point

import io.github.mrjimin.redstone.annotation.Repository
import io.github.mrjimin.redstone.exposed.ExposedTemplate
import io.github.mrjimin.redstone.exposed.player.PlayerDataRepository
import org.jetbrains.exposed.v1.jdbc.JdbcTransaction
import java.util.UUID

/** DAO example. */
@Repository
class PointRepository(exposed: ExposedTemplate) : PlayerDataRepository<PointData>(exposed) {
    override fun JdbcTransaction.load(uuid: UUID): PointData? =
        PointEntity.findById(uuid)?.let { PointData(it.amount) }

    override fun create(uuid: UUID) = PointData()

    override fun JdbcTransaction.save(uuid: UUID, data: PointData) {
        val entity = PointEntity.findById(uuid)
        if (entity == null) {
            PointEntity.new(uuid) { amount = data.amount }
        } else {
            entity.amount = data.amount
        }
    }
}
