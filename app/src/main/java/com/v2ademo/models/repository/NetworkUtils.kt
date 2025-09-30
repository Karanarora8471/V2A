package com.v2ademo.models.repository

import com.v2ademo.models.api.RetrofitClient

object NetworkUtils {
    fun getMainRepo(): AuthRepository {
        return AuthRepository(RetrofitClient.getInstance())
    }
}