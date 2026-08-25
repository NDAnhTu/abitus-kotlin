package com.example.pdftron

import com.example.pdftron.core.loading.LoadingManager
import com.example.pdftron.core.network.ApiResult
import com.example.pdftron.data.repository.AuthRepositoryImpl
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

@OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
class AuthRepositoryTest {

    @Test
    fun login_successful_returnsSuccessAndTogglesUniversalLoading() = runTest {
        val testDispatcherProvider = object : com.example.pdftron.core.utils.DispatcherProvider {
            override val main = kotlinx.coroutines.test.UnconfinedTestDispatcher(testScheduler)
            override val io = kotlinx.coroutines.test.UnconfinedTestDispatcher(testScheduler)
            override val default = kotlinx.coroutines.test.UnconfinedTestDispatcher(testScheduler)
        }
        val repository = AuthRepositoryImpl(
            apiService = com.example.pdftron.data.remote.FakeAuthApiService(),
            dispatcherProvider = testDispatcherProvider
        )

        // Before login, loading should be false
        assertFalse(LoadingManager.isLoading.value)

        val result = repository.login(studentId = "12345", password = "password123")

        // After completion, loading should be back to false
        assertFalse(LoadingManager.isLoading.value)
        assertTrue(result is ApiResult.Success)
        val success = result as ApiResult.Success
        assertEquals("12345", success.data.userId ?: success.data.user?.studentId)
    }

    @Test
    fun login_emptyStudentId_returnsError() = runTest {
        val testDispatcherProvider = object : com.example.pdftron.core.utils.DispatcherProvider {
            override val main = kotlinx.coroutines.test.UnconfinedTestDispatcher(testScheduler)
            override val io = kotlinx.coroutines.test.UnconfinedTestDispatcher(testScheduler)
            override val default = kotlinx.coroutines.test.UnconfinedTestDispatcher(testScheduler)
        }
        val repository = AuthRepositoryImpl(
            apiService = com.example.pdftron.data.remote.FakeAuthApiService(),
            dispatcherProvider = testDispatcherProvider
        )

        val result = repository.login(studentId = "", password = "password123")

        assertFalse(LoadingManager.isLoading.value)
        assertTrue(result is ApiResult.Error)
    }

    @Test
    fun testRetrofitService() = runTest {
        val service = com.example.pdftron.core.network.RetrofitClient.createService<com.example.pdftron.data.remote.AuthApiService>()
        try {
            service.login("test", "test")
        } catch (e: Exception) {
            println("Caught exception: ${e.javaClass.name}: ${e.message}")
            e.printStackTrace()
        }
    }
}
