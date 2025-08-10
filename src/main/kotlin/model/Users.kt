package com.sanedge.model

import org.jetbrains.exposed.dao.IntEntity
import org.jetbrains.exposed.dao.IntEntityClass
import org.jetbrains.exposed.dao.id.EntityID
import org.jetbrains.exposed.dao.id.IntIdTable
import org.jetbrains.exposed.sql.javatime.timestamp
import java.time.Instant

object Users : IntIdTable("users"){
    val firstname = varchar("firstname", 100)
    val lastname = varchar("lastname", 100)
    val email = varchar("email", 100).uniqueIndex()
    val password = varchar("password", 100)
    val nocTransfer = varchar("nocTransfer", 100)
    val createdAt = timestamp("created_at").default(Instant.now())
    val updatedAt = timestamp("updated_at").default(Instant.now()).clientDefault { Instant.now() }
}

class UsersEntity(id: EntityID<Int>) : IntEntity(id){
    companion object: IntEntityClass<UsersEntity>(Users)

    var firstname by Users.firstname
    var lastname by Users.lastname
    var email by Users.email
    var password by Users.password
    var nocTransfer by Users.nocTransfer
    var createdAt by Users.createdAt
    var updatedAt by Users.updatedAt
}