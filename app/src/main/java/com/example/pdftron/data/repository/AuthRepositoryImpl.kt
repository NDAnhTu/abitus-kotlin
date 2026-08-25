package com.example.pdftron.data.repository

import android.util.Log
import com.example.pdftron.core.network.ApiConfig
import com.example.pdftron.core.network.ApiEndpoints
import com.example.pdftron.core.network.ApiExecutor
import com.example.pdftron.core.network.ApiResult
import com.example.pdftron.core.network.RetrofitClient
import com.example.pdftron.core.utils.DefaultDispatcherProvider
import com.example.pdftron.core.utils.DispatcherProvider
import com.example.pdftron.data.model.LoginResponse
import com.example.pdftron.data.remote.AuthApiService

/**
 * Implementation của AuthRepository:
 * - Sử dụng RetrofitClient để gọi API thực tế tới máy chủ Wisebook
 * - Tự động quản lý Universal Loading và bắt lỗi thông qua ApiExecutor
 * - In toàn bộ thông tin Request & Response ra Terminal / Logcat
 */
class AuthRepositoryImpl(
    private val apiService: AuthApiService = RetrofitClient.createService(),
    private val dispatcherProvider: DispatcherProvider = DefaultDispatcherProvider()
) : AuthRepository {

    override suspend fun login(studentId: String, password: String): ApiResult<LoginResponse> {
        val fullUrl = "${RetrofitClient.currentBaseUrl}${ApiEndpoints.LOGIN}"
        println("\n==================== [BẮT ĐẦU GỌI API LOGIN] ====================")
        println("📍 URL       : $fullUrl")
        println("🔑 User ID   : $studentId")
        println("🔒 Password  : ${"*".repeat(password.length)}")
        println("📡 Base Host : ${ApiConfig.BASE_HOST}")
        println("=================================================================")
        Log.d("API_LOGIN", "Calling login at $fullUrl for user: $studentId")

        // Thực thi gọi API qua ApiExecutor với Universal Loading tự động bật
        val result = ApiExecutor.execute(showLoading = true, dispatcherProvider = dispatcherProvider) {
            apiService.login(userId = studentId, userPw = password)
        }

        println("\n==================== [KẾT QUẢ API LOGIN] ====================")
        when (result) {
            is ApiResult.Success -> {
                println("✅ ĐĂNG NHẬP THÀNH CÔNG!")
                println("📦 Dữ liệu trả về: ${result.data}")
                println("🆔 User ID       : ${result.data.userId ?: result.data.user?.studentId}")
                println("🔑 Token         : ${result.data.token}")
                Log.d("API_LOGIN", "Login Success: ${result.data}")
            }
            is ApiResult.Error -> {
                println("❌ ĐĂNG NHẬP THẤT BẠI!")
                println("⚠️ Mã lỗi (Code) : ${result.code}")
                println("⚠️ Thông báo lỗi : ${result.message}")
                result.cause?.let { println("⚠️ Nguyên nhân   : ${it.localizedMessage}") }
                Log.e("API_LOGIN", "Login Failed [Code ${result.code}]: ${result.message}", result.cause)
            }
            is ApiResult.Loading -> {
                println("⏳ Đang trong trạng thái Loading...")
            }
        }
        println("==============================================================\n")

        return result
    }
}
