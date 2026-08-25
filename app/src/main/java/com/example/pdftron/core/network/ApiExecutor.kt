package com.example.pdftron.core.network

import com.example.pdftron.core.loading.LoadingManager
import com.example.pdftron.core.utils.DefaultDispatcherProvider
import com.example.pdftron.core.utils.DispatcherProvider
import com.google.gson.Gson
import com.google.gson.JsonObject
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.withContext
import retrofit2.HttpException
import retrofit2.Response
import java.io.IOException
import java.net.SocketTimeoutException
import java.net.UnknownHostException

/**
 * Dedicated class to execute Retrofit API calls with:
 * 1. Automatic Universal Loading state management
 * 2. Background thread execution
 * 3. Complete HTTP and Network exception parsing
 * 4. Error body JSON message extraction
 */
object ApiExecutor {

    private val gson = Gson()

    /**
     * Executes a Retrofit Call returning Response<T> with automatic Universal Loading tracking.
     *
     * @param showLoading Whether to display the global spinning loading indicator (default: true)
     * @param dispatcherProvider Dispatcher for background execution (default: IO)
     * @param apiCall Lambda executing the Retrofit suspend function
     */
    suspend fun <T> execute(
        showLoading: Boolean = true,
        dispatcherProvider: DispatcherProvider = DefaultDispatcherProvider(),
        apiCall: suspend () -> Response<T>
    ): ApiResult<T> {
        return withContext(dispatcherProvider.io) {
            val task = suspend {
                try {
                    val response = apiCall()
                    if (response.isSuccessful) {
                        val body = response.body()
                        if (body != null) {
                            ApiResult.Success(body)
                        } else {
                            @Suppress("UNCHECKED_CAST")
                            ApiResult.Success(Unit as T)
                        }
                    } else {
                        val errorMessage = parseErrorMessage(response)
                        ApiResult.Error(
                            message = errorMessage,
                            code = response.code()
                        )
                    }
                } catch (cancellationException: CancellationException) {
                    throw cancellationException
                } catch (timeout: SocketTimeoutException) {
                    ApiResult.Error(
                        message = "Hết thời gian kết nối tới máy chủ (Timeout)",
                        cause = timeout
                    )
                } catch (noHost: UnknownHostException) {
                    ApiResult.Error(
                        message = "Không có kết nối mạng hoặc không thể tìm thấy máy chủ",
                        cause = noHost
                    )
                } catch (httpException: HttpException) {
                    ApiResult.Error(
                        message = "Lỗi HTTP ${httpException.code()}: ${httpException.message()}",
                        code = httpException.code(),
                        cause = httpException
                    )
                } catch (ioException: IOException) {
                    ApiResult.Error(
                        message = "Lỗi đường truyền mạng: ${ioException.localizedMessage}",
                        cause = ioException
                    )
                } catch (throwable: Throwable) {
                    ApiResult.Error(
                        message = throwable.localizedMessage ?: "Đã xảy ra lỗi không xác định",
                        cause = throwable
                    )
                }
            }

            if (showLoading) {
                LoadingManager.withLoading {
                    task()
                }
            } else {
                task()
            }
        }
    }

    /**
     * Executes a direct API suspend function returning T (without Response<T> wrapper).
     */
    suspend fun <T> executeDirect(
        showLoading: Boolean = true,
        dispatcherProvider: DispatcherProvider = DefaultDispatcherProvider(),
        apiCall: suspend () -> T
    ): ApiResult<T> {
        return withContext(dispatcherProvider.io) {
            val task = suspend {
                try {
                    val result = apiCall()
                    ApiResult.Success(result)
                } catch (cancellationException: CancellationException) {
                    throw cancellationException
                } catch (timeout: SocketTimeoutException) {
                    ApiResult.Error(
                        message = "Hết thời gian kết nối tới máy chủ (Timeout)",
                        cause = timeout
                    )
                } catch (noHost: UnknownHostException) {
                    ApiResult.Error(
                        message = "Không có kết nối mạng hoặc không thể tìm thấy máy chủ",
                        cause = noHost
                    )
                } catch (httpException: HttpException) {
                    val errorBody = httpException.response()?.errorBody()?.string()
                    val msg = parseJsonMessage(errorBody) ?: "Lỗi HTTP ${httpException.code()}"
                    ApiResult.Error(
                        message = msg,
                        code = httpException.code(),
                        cause = httpException
                    )
                } catch (ioException: IOException) {
                    ApiResult.Error(
                        message = "Lỗi kết nối mạng: ${ioException.localizedMessage}",
                        cause = ioException
                    )
                } catch (throwable: Throwable) {
                    ApiResult.Error(
                        message = throwable.localizedMessage ?: "Đã xảy ra lỗi không xác định",
                        cause = throwable
                    )
                }
            }

            if (showLoading) {
                LoadingManager.withLoading {
                    task()
                }
            } else {
                task()
            }
        }
    }

    /**
     * Parse error body to extract backend error message
     */
    private fun <T> parseErrorMessage(response: Response<T>): String {
        return try {
            val errorBodyString = response.errorBody()?.string()
            parseJsonMessage(errorBodyString) ?: when (response.code()) {
                400 -> "Yêu cầu không hợp lệ (400)"
                401 -> "Thông tin xác thực không chính xác hoặc phiên làm việc đã hết hạn (401)"
                403 -> "Bạn không có quyền truy cập tài nguyên này (403)"
                404 -> "Không tìm thấy tài nguyên yêu cầu (404)"
                500 -> "Lỗi hệ thống máy chủ (500)"
                502, 503 -> "Dịch vụ tạm thời không khả dụng, vui lòng thử lại sau"
                else -> "Lỗi ${response.code()}: ${response.message()}"
            }
        } catch (e: Exception) {
            "Lỗi kết nối: ${response.code()} ${response.message()}"
        }
    }

    private fun parseJsonMessage(jsonString: String?): String? {
        if (jsonString.isNullOrBlank()) return null
        return try {
            val jsonObject = gson.fromJson(jsonString, JsonObject::class.java)
            when {
                jsonObject.has("message") -> jsonObject.get("message").asString
                jsonObject.has("error") -> jsonObject.get("error").asString
                jsonObject.has("msg") -> jsonObject.get("msg").asString
                jsonObject.has("detail") -> jsonObject.get("detail").asString
                else -> null
            }
        } catch (e: Exception) {
            null
        }
    }
}
