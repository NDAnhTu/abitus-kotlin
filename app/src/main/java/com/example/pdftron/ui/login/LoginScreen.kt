package com.example.pdftron.ui.login

import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.pdftron.R
import com.example.pdftron.core.base.UiEvent
import com.example.pdftron.ui.components.GroupedInputField
import com.example.pdftron.ui.components.PrimaryOutlineButton
import kotlinx.coroutines.flow.collectLatest

/**
 * Login Screen composable matching the Abitus Electronic Textbook 2 design.
 * Features full-screen pure white background and tap-to-unfocus functionality.
 */
@Composable
fun LoginScreen(
    modifier: Modifier = Modifier,
    viewModel: LoginViewModel = viewModel(),
    onLoginSuccess: () -> Unit = {}
) {
    val uiState by viewModel.uiState.collectAsState()
    val context = LocalContext.current
    val focusManager = LocalFocusManager.current
    val keyboardController = LocalSoftwareKeyboardController.current

    // Listen for one-time UI events (Toast notifications, etc.)
    LaunchedEffect(Unit) {
        viewModel.uiEvent.collectLatest { event ->
            when (event) {
                is LoginUiEvent.LoginSuccess -> {
                    Toast.makeText(context, event.message, Toast.LENGTH_SHORT).show()
                    onLoginSuccess()
                }
                is LoginUiEvent.LoginFailed -> {
                    Toast.makeText(context, event.error, Toast.LENGTH_SHORT).show()
                }
                is UiEvent.ShowToast -> {
                    Toast.makeText(context, event.message, Toast.LENGTH_SHORT).show()
                }
                else -> {}
            }
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color.White)
            .pointerInput(Unit) {
                detectTapGestures(onTap = {
                    focusManager.clearFocus()
                    keyboardController?.hide()
                })
            },
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .systemBarsPadding()
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 32.dp)
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null
                ) {
                    focusManager.clearFocus()
                    keyboardController?.hide()
                },
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 360.dp)
                    .fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Logo Image
                Image(
                    painter = painterResource(id = R.drawable.login_logo),
                    contentDescription = "Abitus Logo",
                    modifier = Modifier
                        .fillMaxWidth(0.85f)
                        .height(100.dp),
                    contentScale = ContentScale.Fit
                )

                Spacer(modifier = Modifier.height(28.dp))

                // Grouped Student ID & Password Input Container
                GroupedInputField(
                    studentId = uiState.studentId,
                    onStudentIdChange = viewModel::onStudentIdChange,
                    password = uiState.password,
                    onPasswordChange = viewModel::onPasswordChange,
                    isPasswordVisible = uiState.isPasswordVisible,
                    onTogglePasswordVisibility = viewModel::togglePasswordVisibility,
                    onDone = {
                        focusManager.clearFocus()
                        keyboardController?.hide()
                        viewModel.login()
                    }
                )

                Spacer(modifier = Modifier.height(16.dp))

                // =========================================================================
                // NÚT ĐĂNG NHẬP (ログイン BUTTON)
                // Tuần tự xử lý khi người dùng ấn nút:
                // Bước 1: Ẩn bàn phím và bỏ focus khỏi ô nhập liệu (focusManager.clearFocus()).
                // Bước 2: Gọi viewModel.login() để bắt đầu quy trình xác thực.
                // Bước 3: ViewModel kiểm tra dữ liệu và gọi AuthRepository.
                // Bước 4: ApiExecutor kích hoạt Universal Loading (spinner xoay tròn toàn màn hình).
                // Bước 5: Retrofit gửi HTTP POST tới Wisebook API kèm Headers và Form Params.
                // Bước 6: Nhận kết quả từ server, in log ra Terminal, tắt loading và hiển thị thông báo.
                // =========================================================================
                PrimaryOutlineButton(
                    text = "ログイン",
                    onClick = {
                        // Bước 1: Ẩn bàn phím và unfocus
                        focusManager.clearFocus()
                        keyboardController?.hide()

                        // Bước 2: Kích hoạt ViewModel xử lý đăng nhập
                        viewModel.login()
                    }
                )
            }
        }
    }
}
