package com.v2ademo.models.utils

import android.content.SharedPreferences
import com.v2ademo.V2AApplication

object SharedPrefManager {
    private fun getPrefs(): SharedPreferences? {
        return V2AApplication.getPreferences()
    }

    val editor = getPrefs()?.edit()

    fun saveUserId(userId: String) {
        editor?.putString("UserID", userId)
        editor?.apply()
    }

    fun getUserId(): String? {
        return getPrefs()?.getString("UserID", null)
    }
    fun setUserLoggedInStatus(isLogin: Boolean) {
        editor?.putBoolean("UserLogin", isLogin)
        editor?.apply()
    }

    fun getUserLoggedInStatus(): Boolean? {
        return getPrefs()?.getBoolean("UserLogin", false)
    }
    fun setUserRole(userSide: String) {
        editor?.putString("USER_ROLE", userSide)
        editor?.apply()
    }

    fun getUserRole(): String? {
        return getPrefs()?.getString("USER_ROLE", "")
    }

    fun saveUserToken(token: String) {
        editor?.putString("UserToken", token)
        editor?.apply()
    }

    fun getUserToken(): String? {
        return getPrefs()?.getString("UserToken", null)
    }
    fun saveFullName(name: String) {
        editor?.putString("fullName", name)
        editor?.apply()
    }

    fun getFullName(): String? {
        return getPrefs()?.getString("fullName", "User")
    }
    fun saveMaskPhoneNumber(phone:String){
        editor?.putString("maskPhoneNumber",phone)
        editor?.apply()
    }
    fun getMaskPhoneNumber():String?{
        return SharedPrefManager.getPrefs()?.getString("maskPhoneNumber","phone")
    }
    fun savePhoneNumber(phoneNumber:String){
        editor?.putString("phoneNumber",phoneNumber)
        editor?.apply()
    }
    fun getPhoneNumber():String?{
        return SharedPrefManager.getPrefs()?.getString("phoneNumber","phone")
    }
    fun saveEmail(email:String){
        editor?.putString("email",email)
        editor?.apply()
    }
    fun getEmail():String?{
        return SharedPrefManager.getPrefs()?.getString("email","email")
    }
    fun saveCreatedDate(name: String) {
        editor?.putString("createdAt", name)
        editor?.apply()
    }

    fun getCreatedDate(): String? {
        return getPrefs()?.getString("createdAt", "January")
    }

    fun saveLatitude(latitude: Double?) {
        editor?.putString("Latitude", latitude.toString())
        editor?.apply()
    }

    fun getSaveLatitude(): Double? {
        return getPrefs()?.getString("Latitude", null)?.toDoubleOrNull()
    }

    fun saveLongitude(longitude: Double?) {
        editor?.putString("Longitude", longitude.toString())
        editor?.apply()
    }

    fun getSaveLongitude(): Double? {
        return getPrefs()?.getString("Longitude", null)?.toDoubleOrNull()
    }
    fun saveCategoryId(userId: String) {
      editor?.putString("_id", userId)
        editor?.apply()
    }

    fun getCategoryId(): String? {
        return getPrefs()?.getString("_id", null)
    }
    fun saveBeneficiaryName(name: String) {
        editor?.putString("FullBeneficiaryName", name)
       editor?.apply()
    }

    fun getBeneficiaryName(): String? {
        return getPrefs()?.getString("FullBeneficiaryName", "DemoUser")
    }
    fun saveIfscCode(name: String) {
        editor?.putString("ifscCode", name)
        editor?.apply()
    }

    fun getIfscCode(): String? {
        return getPrefs()?.getString("ifscCode", "IfscCode")
    }

    fun saveAccountNumber(name: String) {
        editor?.putString("accountNumber", name)
        editor?.apply()
    }

    fun getAccountNumber(): String? {
        return getPrefs()?.getString("accountNumber", "null")
    }
    fun saveOrderId(name: String?) {
        editor?.putString("OrderId", name)
        editor?.apply()
    }

    fun getOrderId(): String? {
        return getPrefs()?.getString("OrderId", "null")
    }






}