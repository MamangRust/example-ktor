package com.sanedge.model

import org.jetbrains.exposed.dao.IntEntity
import org.jetbrains.exposed.dao.IntEntityClass
import org.jetbrains.exposed.dao.id.EntityID
import org.jetbrains.exposed.dao.id.IntIdTable
import org.jetbrains.exposed.sql.javatime.datetime
import org.jetbrains.exposed.sql.javatime.timestamp
import java.time.Instant


object Saldo : IntIdTable("saldo"){
    val userId = reference("user_id", Users)
    val totalBalance = integer("total_balance")
    val withdrawAmount = integer("withdraw_amount").default(0)
    val withdrawTime = datetime("withdraw_time").nullable()
    val createdAt = timestamp("created_at").default(Instant.now())
    val updatedAt = timestamp("updated_at").default(Instant.now()).clientDefault { Instant.now() }
}

class SaldosEntity(id: EntityID<Int>): IntEntity(id){
    companion object: IntEntityClass<SaldosEntity>(Saldo)

    var userId by Saldo.userId
    var totalBalance by Saldo.totalBalance
    var withdrawAmount by Saldo.withdrawAmount
    var withdrawTime by Saldo.withdrawTime
    var createdAt by Saldo.createdAt
    var updatedAt by Saldo.updatedAt
}