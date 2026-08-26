package com.example.pdftron.ui.login

import androidx.lifecycle.viewModelScope
import com.example.pdftron.core.base.BaseViewModel
import com.example.pdftron.core.network.ApiResult
import com.example.pdftron.core.state.AppStateManager
import com.example.pdftron.data.model.User
import com.example.pdftron.data.remote.FakeAuthApiService
import com.example.pdftron.data.repository.AuthRepository
import com.example.pdftron.data.repository.AuthRepositoryImpl
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * ViewModel managing Login screen business logic and state.
 */
class LoginViewModel(
    private val authRepository: AuthRepository = AuthRepositoryImpl(
        apiService = FakeAuthApiService()
    )
) : BaseViewModel() {

    private val _uiState = MutableStateFlow(LoginUiState())
    val uiState: StateFlow<LoginUiState> = _uiState.asStateFlow()

    fun onStudentIdChange(studentId: String) {
        _uiState.update { it.copy(studentId = studentId, errorMessage = null) }
    }

    fun onPasswordChange(password: String) {
        _uiState.update { it.copy(password = password, errorMessage = null) }
    }

    fun togglePasswordVisibility() {
        _uiState.update { it.copy(isPasswordVisible = !it.isPasswordVisible) }
    }

    /**
     * Quy trình xử lý khi gọi API Đăng nhập:
     * -------------------------------------------------------------------------------------
     * 1. Validate kiểm tra xem studentId và password có bị trống hay không.
     * 2. Nếu trống -> Cập nhật state errorMessage và gửi event thông báo lỗi về UI.
     * 3. Nếu hợp lệ -> Gọi authRepository.login(studentId, password).
     * 4. ApiExecutor tự động kích hoạt LoadingManager.withLoading (hiển thị Universal Spinner).
     * 5. RetrofitClient tự động đính kèm các Header bắt buộc:
     *    - X-Wisebook-Authorization: xo8hnqejpd...
     *    - User-Agent: flutter
     *    - Referer: https://ebook-beta2.abitus.co.jp/html/
     * 6. Gửi request HTTP POST tới: ${host}wiseapi/l/v1/appuserLogin.json
     *    - user_id: studentId
     *    - user_pw: password
     * 7. In chi tiết Request và Response ra Terminal / Logcat.
     * 8. Tắt Universal Loading Spinner.
     * 9. Cập nhật LoginUiState (isLoggedIn, currentUser, token) và phát ra UiEvent tương ứng.
     * -------------------------------------------------------------------------------------
     */
    fun login() {
        val currentState = _uiState.value
        val studentId = currentState.studentId.trim()
        val password = currentState.password.trim()

        // [Bước 1 & 2]: Kiểm tra dữ liệu đầu vào (Validation)
        if (studentId.isEmpty()) {
            val msg = "受講生番号を入力してください"
            _uiState.update { it.copy(errorMessage = msg) }
            sendEvent(LoginUiEvent.LoginFailed(msg))
            return
        }

        if (password.isEmpty()) {
            val msg = "パスワードを入力してください"
            _uiState.update { it.copy(errorMessage = msg) }
            sendEvent(LoginUiEvent.LoginFailed(msg))
            return
        }

        // [Bước 3 -> 9]: Thực thi coroutine gọi API qua Repository
        viewModelScope.launch {
            // authRepository.login gọi ApiExecutor để tự động quản lý Universal Loading & Logging
            when (val result = authRepository.login(studentId, password)) {
                is ApiResult.Success -> {
                    val welcomeMsg = result.data.message ?: "ログインに成功しました"
                    val user = result.data.user ?: User(studentId = result.data.userId ?: studentId)
                    _uiState.update {
                        it.copy(
                            isLoggedIn = true,
                            currentUser = user,
                            errorMessage = null
                        )
                    }
                    // Đồng bộ trạng thái toàn cục với AppStateManager
                    AppStateManager.setLoggedIn(
                        isLoggedIn = true,
                        user = user,
                        token = result.data.token
                    )
                    sendEvent(LoginUiEvent.LoginSuccess(welcomeMsg))
                }
                is ApiResult.Error -> {
                    _uiState.update { it.copy(errorMessage = result.message) }
                    sendEvent(LoginUiEvent.LoginFailed(result.message))
                }
                is ApiResult.Loading -> {
                    // Trạng thái chờ xoay đã được UniversalLoadingHost tự động hiển thị
                }
            }
        }
    }
}
