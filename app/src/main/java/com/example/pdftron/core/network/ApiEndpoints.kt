package com.example.pdftron.core.network

/**
 * Tập trung toàn bộ danh sách các đường dẫn API (Endpoints) của hệ thống.
 * Khi có API mới, chỉ cần khai báo thêm hằng số tại đây.
 */
object ApiEndpoints {

    /**
     * API Đăng nhập người dùng Wisebook
     * URL đầy đủ: ${ApiConfig.BASE_HOST}wiseapi/l/v1/appuserLogin.json
     */
    const val LOGIN = "appuserLogin.json"
    const val HOME = "abitusBookList.json"

    // Các API tiếp theo sẽ được bổ sung tại đây...
}
