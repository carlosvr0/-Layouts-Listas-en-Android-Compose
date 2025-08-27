package com.example.myapplication.model

import kotlinx.serialization.Serializable

@Serializable
data class User(
    val id: Int,
    val firstName: String,
    val lastName: String,
    val email: String,
    val age: Int,
    val gender: String,
    val height: Double,
    val weight: Double,
    val university: String? = null,
    val company: Company,
    val image: String,
    val phone: String
)

@Serializable
data class Company(
    val name: String
)
