package com.sanedge.model

import org.jetbrains.exposed.dao.IntEntity
import org.jetbrains.exposed.dao.IntEntityClass
import org.jetbrains.exposed.dao.id.EntityID
import org.jetbrains.exposed.dao.id.IntIdTable
import org.jetbrains.exposed.sql.javatime.datetime
import org.jetbrains.exposed.sql.javatime.timestamp
import java.time.Instant

object Topups : IntIdTable("topups") {
    val userId = reference("user_id", Users)
    val topupNo = text("topup_no")
    val topupAmount = integer("topup_amount")
    val topupMethod = text("topup_method")
    val topupTime = datetime("topup_time")
    val createdAt = timestamp("created_at").default(Instant.now())
    val updatedAt = timestamp("updated_at").default(Instant.now()).clientDefault { Instant.now() }
}

class TopupsEntity(id: EntityID<Int>) : IntEntity(id){
    companion object: IntEntityClass<TopupsEntity>(Topups)

    var userId by Topups.userId
    var topupNo by Topups.topupNo
    var topupAmount by Topups.topupAmount
    var topupMethod by Topups.topupMethod
    var topupTime by Topups.topupTime
    var createdAt by Topups.createdAt
    var updatedAt by Topups.updatedAt
}

