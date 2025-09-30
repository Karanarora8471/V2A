package com.v2ademo.models.repository

import com.google.gson.JsonObject
import com.v2ademo.models.api.RetrofitService
import okhttp3.MultipartBody
import okhttp3.RequestBody
import retrofit2.Response
import retrofit2.http.Part
import retrofit2.http.PartMap

class AuthRepository(private val retrofitService: RetrofitService) {
    suspend fun fetchUserLogin(hashMap: HashMap<String, Any>): Response<JsonObject> {

        return retrofitService.getUserLogin(hashMap)
    }

    suspend fun fetchUserSignUp(hashMap: HashMap<String, Any>): Response<JsonObject> {

        return retrofitService.getSignupUser(hashMap)
    }

    suspend fun fetchUserRole(hashMap: HashMap<String, Any>): Response<JsonObject> {

        return retrofitService.selectUserRole(hashMap)
    }

    suspend fun fetchMarketPlaceData(hashMap: HashMap<String, Any>): Response<JsonObject> {
        return retrofitService.getMarketPlaceDetail(hashMap)
    }

    suspend fun fetchAddBankAccount(hashMap: HashMap<String, Any>): Response<JsonObject> {
        return retrofitService.getAddBankAccount(hashMap)
    }
    suspend fun fetchBankAccount(): Response<JsonObject> {
        return retrofitService.getBankDetail()
    }
    suspend fun fetchSelectCategory(): Response<JsonObject> {
        return retrofitService.getSelectCategory()
    }

    suspend fun fetchAddProduct(hashMap: HashMap<String, Any>): Response<JsonObject> {
        return retrofitService.addProduct(hashMap)
    }

    suspend fun uploadProductImagesMain(
        @Part("productId") productId: RequestBody,
        @Part files: List<MultipartBody.Part>,
        @Part("uploadBy") uploadBy: RequestBody
    ): Response<JsonObject> {
        return retrofitService.uploadProductImagesMain(productId, files, uploadBy)
    }

    suspend fun fetchOrderDetailData(hashMap: String):Response<JsonObject>{
        return retrofitService.getOrderDetails(hashMap)
    }
    suspend fun fetchEditProduct(hashMap: HashMap<String, Any>): Response<JsonObject> {
        return retrofitService.editProduct(hashMap)
    }
    suspend fun fetchProfileInfo(): Response<JsonObject> {
        return retrofitService.getProfileInfo()
    }
    suspend fun fetchEditProfileInfo(hashMap: HashMap<String, Any>): Response<JsonObject> {
        return retrofitService.editProfileInfo(hashMap)
    }
    suspend fun fetchEnquiryDetail(hashMap: HashMap<String, Any>): Response<JsonObject> {
        return retrofitService.getEnquiry(hashMap)
    }
    suspend fun fetchDeleteProductData(hashMap: String):Response<JsonObject>{
        return retrofitService.deleteProduct(hashMap)
    }
    suspend fun fetchExtendBidDuration (hashMap: HashMap<String, Any>): Response<JsonObject> {
        return retrofitService.extendBidDurationDays(hashMap)
    }
    suspend fun fetchBidList(hashMap: HashMap<String, Any>): Response<JsonObject> {
        return retrofitService.getBidLst(hashMap)
    }
    suspend fun fetchStatusBidAccepted(hashMap: HashMap<String,Any>):Response<JsonObject>{
        return retrofitService.statusAcceptedBids((hashMap))
    }
    suspend fun fetchBidNowOrder(hashMap: HashMap<String, Any>):Response<JsonObject>{
        return retrofitService.bidNowOrder(hashMap)
    }

    //Validator Api

    suspend fun fetchVerifiedValidatorsContacts(hashMap: HashMap<String, Any>):Response<JsonObject>{
        return retrofitService.verifiedValidatorsContacts(hashMap)
    }
    suspend fun fetchValidationRequest(hashMap: HashMap<String, Any>): Response<JsonObject> {

        return retrofitService.sendValidationRequest(hashMap)
    }
    suspend fun fetchValidatorOrder(): Response<JsonObject> {
        return retrofitService.getValidatorOrder()
    }
    suspend fun fetchChooseValidate(orderId: String):Response<JsonObject>{
        return retrofitService.chooseToValidate(orderId)
    }
    suspend fun fetchValidateNow(hashMap: HashMap<String,Any>):Response<JsonObject>{
        return retrofitService.validateNowApi((hashMap))
    }
    suspend fun fetchCancelValidation(orderId: String):Response<JsonObject>{
        return retrofitService.cancelValidation((orderId))
    }
    suspend fun fetchAddValidatorProduct(hashMap: HashMap<String, Any>): Response<JsonObject> {
        return retrofitService.addValidatorProduct(hashMap)
    }
    suspend fun fetchValidatorWorkspace(hashMap: HashMap<String, Any>): Response<JsonObject> {
        return retrofitService.getValidatorWorkspace(hashMap)
    }
    suspend fun fetchAllTransaction(hashMap: HashMap<String, Any>):Response<JsonObject>{
        return retrofitService.getAllTransaction(hashMap)
    }
    suspend fun fetchContactUsApi(hashMap: HashMap<String, Any>):Response<JsonObject>{
        return retrofitService.contactUsApi(hashMap)
    }

}