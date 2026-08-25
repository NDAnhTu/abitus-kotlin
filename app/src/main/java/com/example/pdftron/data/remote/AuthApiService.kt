package com.example.pdftron.data.remote

import com.example.pdftron.core.network.ApiEndpoints
import com.example.pdftron.data.model.LoginResponse
import retrofit2.Response
import retrofit2.http.Field
import retrofit2.http.FormUrlEncoded
import retrofit2.http.POST

/**
 * Retrofit Interface defining authentication API endpoints.
 */
interface AuthApiService {

    /**
     * Wisebook Login API
     * POST ${host}wiseapi/l/v1/appuserLogin.json
     * Params:
     * - user_id: userName
     * - user_pw: passWord
     */
    @FormUrlEncoded
    @POST(ApiEndpoints.LOGIN)
    suspend fun login(
        @Field("user_id") userId: String,
        @Field("user_pw") userPw: String
    ): Response<LoginResponse>
}
