package com.example.pdftron

import com.example.pdftron.ui.login.LoginViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class LoginViewModelTest {

    private val testDispatcher = StandardTestDispatcher()
    private val testDispatcherProvider = object : com.example.pdftron.core.utils.DispatcherProvider {
        override val main = testDispatcher
        override val io = testDispatcher
        override val default = testDispatcher
    }

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun onStudentIdChange_updatesState() {
        val viewModel = LoginViewModel()
        viewModel.onStudentIdChange("STU001")
        assertEquals("STU001", viewModel.uiState.value.studentId)
    }

    @Test
    fun onPasswordChange_updatesState() {
        val viewModel = LoginViewModel()
        viewModel.onPasswordChange("secret123")
        assertEquals("secret123", viewModel.uiState.value.password)
    }

    @Test
    fun togglePasswordVisibility_togglesState() {
        val viewModel = LoginViewModel()
        assertFalse(viewModel.uiState.value.isPasswordVisible)
        viewModel.togglePasswordVisibility()
        assertTrue(viewModel.uiState.value.isPasswordVisible)
        viewModel.togglePasswordVisibility()
        assertFalse(viewModel.uiState.value.isPasswordVisible)
    }

    @Test
    fun login_emptyFields_setsErrorMessage() = runTest {
        val viewModel = LoginViewModel()
        viewModel.login()
        assertEquals("受講生番号を入力してください", viewModel.uiState.value.errorMessage)
    }

    @Test
    fun login_validCredentials_succeedsAfterSimulatedCall() = runTest {
        val repository = com.example.pdftron.data.repository.AuthRepositoryImpl(
            apiService = com.example.pdftron.data.remote.FakeAuthApiService(),
            dispatcherProvider = testDispatcherProvider
        )
        val viewModel = LoginViewModel(authRepository = repository)
        viewModel.onStudentIdChange("12345")
        viewModel.onPasswordChange("password123")

        viewModel.login()
        advanceUntilIdle()

        assertTrue(viewModel.uiState.value.isLoggedIn)
        assertEquals("12345", viewModel.uiState.value.currentUser?.studentId)
    }
}
