package com.example.perpusapp.models

import com.google.gson.JsonObject

data class UserModel(
    val id: Int,
    val name: String,
    val email: String
) {
    companion object {
        fun fromJson(json: JsonObject): UserModel {
            return UserModel(
                id = json.get("id").asInt,
                name = json.get("name").asString,
                email = json.get("email").asString
            )
        }
    }
}