package com.v2ademo.models.api

import com.v2ademo.models.utils.SharedPrefManager
import okhttp3.Interceptor

class AuthInterceptor : Interceptor {
    override fun intercept(chain: Interceptor.Chain): okhttp3.Response {
        val request = chain.request().newBuilder()
            .addHeader("Content-Type", "application/json")
        if (SharedPrefManager.getUserId() != null) {
            request.addHeader(
                "Authorization",
                "Bearer ${SharedPrefManager.getUserToken()}"
            )
        }

        request.build()
        return chain.proceed(request.build())
    }
}