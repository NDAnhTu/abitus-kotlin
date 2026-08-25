package com.example.pdftron.data.repository

import com.example.pdftron.core.network.ApiResult
import com.example.pdftron.data.model.LoginRequest
import com.example.pdftron.data.model.LoginResponse

/**
 * Authentication Repository interface.
 */
interface AuthRepository {
    suspend fun login(studentId: String, password: String): ApiResult<LoginResponse>
}
