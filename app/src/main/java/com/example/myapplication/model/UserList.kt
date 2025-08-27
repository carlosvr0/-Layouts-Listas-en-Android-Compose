package com.example.myapplication.model

import kotlinx.serialization.Serializable

@Serializable
data class UserList(
    val users: List<User>,
)