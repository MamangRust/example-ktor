package com.sanedge.model

import org.jetbrains.exposed.dao.IntEntity
import org.jetbrains.exposed.dao.IntEntityClass
import org.jetbrains.exposed.dao.id.EntityID
import org.jetbrains.exposed.dao.id.IntIdTable
import org.jetbrains.exposed.sql.javatime.datetime
import org.jetbrains.exposed.sql.javatime.timestamp
import java.time.Instant

object Transfers : IntIdTable("transfers"){
    val transferFrom = reference("transfer_from", Users)
    val transferTo = reference("transfer_to", Users)
    val transferAmount = integer("transfer_amount").default(0)
    val transferTime = datetime("transfer_time")
    val createdAt = timestamp("created_at").default(Instant.now())
    val updatedAt = timestamp("updated_at").default(Instant.now()).clientDefault { Instant.now() }
}

class TransferEntity(id: EntityID<Int>) : IntEntity(id) {
    companion object : IntEntityClass<TransferEntity>(Transfers)

    var transferFrom by Transfers.transferFrom
    var transferTo by Transfers.transferTo
    var transferAmount by Transfers.transferAmount
    var transferTime by Transfers.transferTime
    var createdAt by Transfers.createdAt
    var updatedAt by Transfers.updatedAt
}