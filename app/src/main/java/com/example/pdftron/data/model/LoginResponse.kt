package com.example.pdftron.data.model

import com.google.gson.JsonObject
import com.google.gson.annotations.SerializedName

data class LoginResponse(
    @SerializedName("status")
    val status: String? = null,

    @SerializedName("message", alternate = ["msg", "error", "error_message"])
    val message: String? = null,

    @SerializedName("token", alternate = ["auth_token", "access_token"])
    val token: String? = null,

    @SerializedName("user_id", alternate = ["username", "user_name"])
    val userId: String? = null,

    @SerializedName("result", alternate = ["data"])
    val result: JsonObject? = null,

    @SerializedName("user_info")
    val user: User? = null
)
