package com.sanedge.model

import org.jetbrains.exposed.dao.IntEntity
import org.jetbrains.exposed.dao.IntEntityClass
import org.jetbrains.exposed.dao.id.EntityID
import org.jetbrains.exposed.dao.id.IntIdTable
import org.jetbrains.exposed.sql.javatime.datetime
import org.jetbrains.exposed.sql.javatime.timestamp
import java.time.Instant

object Withdraws: IntIdTable("withdraws") {
    val userId = reference("user_id", Users)
    val withdrawAmount = integer("withdraw_amount")
    val withdrawTime = datetime("withdraw_time")
    val createdAt = timestamp("created_at").default(Instant.now())
    val updatedAt = timestamp("updated_at").default(Instant.now()).clientDefault { Instant.now() }
}

class WithdrawsEntity(id: EntityID<Int>) : IntEntity(id) {
    companion object : IntEntityClass<WithdrawsEntity>(Withdraws)

    var userId by Withdraws.userId
    var withdrawAmount by Withdraws.withdrawAmount
    var withdrawTime by Withdraws.withdrawTime
    var createdAt by Withdraws.createdAt
    var updatedAt by Withdraws.updatedAt
}
