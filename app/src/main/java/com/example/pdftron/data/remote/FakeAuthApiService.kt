package com.example.pdftron.data.remote

import com.example.pdftron.data.model.LoginRequest
import com.example.pdftron.data.model.LoginResponse
import com.example.pdftron.data.model.User
import kotlinx.coroutines.delay

import okhttp3.ResponseBody.Companion.toResponseBody
import retrofit2.Response

/**
 * Fake implementation of AuthApiService simulating 2-second network call.
 */
class FakeAuthApiService : AuthApiService {

    override suspend fun login(userId: String, userPw: String): Response<LoginResponse> {
        // Simulate network latency of 2 seconds
        delay(2000L)

        // Simple validation rule
        if (userId.isBlank()) {
            return Response.error(
                400,
                "{\"message\":\"受講生番号を入力してください (Vui lòng nhập mã học viên)\"}".toResponseBody()
            )
        }
        if (userPw.isBlank()) {
            return Response.error(
                400,
                "{\"message\":\"パスワードを入力してください (Vui lòng nhập mật khẩu)\"}".toResponseBody()
            )
        }

        return Response.success(
            LoginResponse(
                userId = userId,
                user = User(
                    studentId = userId,
                    name = "Abitus Student $userId",
                    email = "student_$userId@abitus.co.jp"
                ),
                token = "fake_jwt_token_${System.currentTimeMillis()}",
                message = "ログインに成功しました"
            )
        )
    }
}
