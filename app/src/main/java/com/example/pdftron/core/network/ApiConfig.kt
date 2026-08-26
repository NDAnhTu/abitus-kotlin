package com.example.pdftron.core.network

/**
 * File cấu hình các Domain/Host cho từng môi trường (Prod, Stg, WB8_stg, New WB8_stg).
 * Khi cần đổi môi trường, bạn chỉ cần comment/uncomment môi trường tương ứng bên dưới.
 */
object ApiConfig {

    // todo: prod
    // const val BASE_HOST     = "https://ebook-beta2.abitus.co.jp/"
    // const val BASE_HOSTNAME = "ebook-beta2.abitus.co.jp"

    // todo: stg
    // const val BASE_HOST     = "https://abitus-stg.bigal.work/"
    // const val BASE_HOSTNAME = "abitus-stg.bigal.work"

    // todo: WB8_stg
    // const val BASE_HOST     = "https://wb8abitus.bigal.work/"
    // const val BASE_HOSTNAME = "wb8abitus.bigal.work"

    // todo: new WB8_stg
    const val BASE_HOST     = "https://wb8abitus-stg.bigal.work/"
    const val BASE_HOSTNAME = "wb8abitus-stg.bigal.work"
    const val API_VERSION = "wiseapi/l/v1/"
}
