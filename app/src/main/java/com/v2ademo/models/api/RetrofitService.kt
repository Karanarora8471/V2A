package com.v2ademo.models.api

import com.google.gson.JsonObject
import okhttp3.MultipartBody
import okhttp3.RequestBody
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Multipart
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Part
import retrofit2.http.PartMap
import retrofit2.http.Path
import retrofit2.http.Query
import retrofit2.http.QueryMap

interface RetrofitService {

    @POST("/api/auth/login")
    suspend fun getUserLogin(@Body map: HashMap<String, Any>): Response<JsonObject>

    @POST("/api/auth/signup")
    suspend fun getSignupUser(@Body map: HashMap<String, Any>): Response<JsonObject>

    @POST("/api/auth/select-role")
    suspend fun selectUserRole(@Body map: HashMap<String, Any>): Response<JsonObject>

    @GET("/api/orders/filter")
    suspend fun getMarketPlaceDetail(@QueryMap params: HashMap<String, Any>): Response<JsonObject>

    @POST("/api/bank")
    suspend fun getAddBankAccount(@Body map: HashMap<String, Any>): Response<JsonObject>

    @GET("/api/bank")
    suspend fun getBankDetail(): Response<JsonObject>

    @GET("/api/category/")
    suspend fun getSelectCategory(): Response<JsonObject>

    @POST("/api/products/")
    suspend fun addProduct(@Body map: HashMap<String, Any>): Response<JsonObject>

    @Multipart
    @POST("/api/products/file")
    suspend fun uploadProductImagesMain(
        @Part("productId") productId: RequestBody,
        @Part files: List<MultipartBody.Part>,
        @Part("uploadBy") uploadBy: RequestBody
    ): Response<JsonObject>

    @GET("/api/orders/detail")
    suspend fun getOrderDetails(@Query("orderId") orderId:String): Response<JsonObject>

    @PUT("/api/orders/edit")
    suspend fun editProduct(@Body map: HashMap<String, Any>): Response<JsonObject>

    @GET("/api/users/who/am/i")
    suspend fun getProfileInfo(): Response<JsonObject>

    @PUT("/api/users/edit-profile")
    suspend fun editProfileInfo(@Body map: HashMap<String, Any>): Response<JsonObject>

    @GET("/api/enquiry")
    suspend fun getEnquiry(@QueryMap params:HashMap<String,Any>): Response<JsonObject>

    @DELETE("/api/orders/{orderId}")
    suspend fun deleteProduct(@Path("orderId") orderId:String):Response<JsonObject>

    @PUT("/api/orders/extend/bid-duration")
    suspend fun extendBidDurationDays(@Body map: HashMap<String, Any>): Response<JsonObject>

    @GET("/api/order-bid")
   suspend fun getBidLst(@QueryMap params: HashMap<String, Any>): Response<JsonObject>

    @PUT("/api/order-bid/select")
    suspend fun statusAcceptedBids(@Body params: HashMap<String, Any>): Response<JsonObject>

    @POST("/api/order-bid")
    suspend fun bidNowOrder(@Body params: HashMap<String, Any>): Response<JsonObject>

    //Validator

    @POST("/api/users/verified-validators")
    suspend fun verifiedValidatorsContacts(@Body params: HashMap<String, Any>):Response<JsonObject>

    @POST("/api/validation-request/")
    suspend fun sendValidationRequest(@Body map: HashMap<String, Any>): Response<JsonObject>

    @GET("/api/orders/pending-validation")
    suspend fun getValidatorOrder():Response<JsonObject>


    @PUT("/api/orders/validate/{orderId}")
    suspend fun chooseToValidate(@Path ("orderId") orderId: String):Response<JsonObject>

    @PUT("/api/orders/validate-otp")
    suspend fun validateNowApi(@Body map:HashMap<String,Any>):Response<JsonObject>

    @POST("/api/orders/validator-cancel/{orderId}")
    suspend fun cancelValidation(@Path ("orderId") orderId:String): Response<JsonObject>

    @PUT("/api/orders/complete-validation")
    suspend fun addValidatorProduct(@Body map:HashMap<String,Any>):Response<JsonObject>

    @GET("/api/validator-order/filter")
    suspend fun getValidatorWorkspace(@QueryMap params:HashMap<String,Any>): Response<JsonObject>

    @GET("/api/transactions")
    suspend fun getAllTransaction(@QueryMap map: HashMap<String, Any>): Response<JsonObject>

    @POST("/api/contact-us")
    suspend fun contactUsApi(@Body map: HashMap<String, Any>): Response<JsonObject>
}
