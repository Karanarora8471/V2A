package com.v2ademo.viewModel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.MutableLiveData
import com.google.android.material.textfield.MaterialAutoCompleteTextView
import com.google.gson.JsonObject
import com.v2ademo.models.repository.NetworkUtils
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import okhttp3.MultipartBody
import okhttp3.RequestBody
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.Part
import retrofit2.http.PartMap

class AuthViewModel(application: Application) :
    AndroidViewModel(
        application = application
    ) {


    private val _loginData = MutableLiveData<Response<JsonObject>>()
    val loginData: MutableLiveData<Response<JsonObject>> = _loginData
    fun loadUserLogin(phone: Any) {
        CoroutineScope(Dispatchers.IO).launch {
            val loginMap = hashMapOf("phone" to phone)
            val response = com.v2ademo.models.repository.NetworkUtils.getMainRepo().fetchUserLogin(loginMap)
            _loginData.postValue(response)

        }
    }

    private val _loginVerifyData = MutableLiveData<Response<JsonObject>>()
    val loginVerifyData: MutableLiveData<Response<JsonObject>> = _loginVerifyData
    fun loadUserVerifyLogin(loginMap: HashMap<String,Any>) {
        CoroutineScope(Dispatchers.IO).launch {
            val response = com.v2ademo.models.repository.NetworkUtils.getMainRepo().fetchUserLogin(loginMap)
            _loginVerifyData.postValue(response)
        }
    }



    private val _signUpDataOtp = MutableLiveData<Response<JsonObject>>()
    val signUpDataOtp: MutableLiveData<Response<JsonObject>> = _signUpDataOtp
    fun loadUserSignUpOtp(signupMap: HashMap<String,Any>) {
        CoroutineScope(Dispatchers.IO).launch {
            val response = com.v2ademo.models.repository.NetworkUtils.getMainRepo().fetchUserSignUp(signupMap)
            _signUpDataOtp.postValue(response)
        }
    }
    private val _userRoleData =MutableLiveData<Response<JsonObject>>()
    val userRoleData:MutableLiveData<Response<JsonObject>> =_userRoleData
    fun loadUserRole(signupMap: HashMap<String, Any>){
        CoroutineScope(Dispatchers.IO).launch {
            val response = NetworkUtils.getMainRepo().fetchUserRole(signupMap)
            _userRoleData.postValue(response)
        }
    }
    private val _marketPlaceData =MutableLiveData<Response<JsonObject>>()
    val marketPlaceData :MutableLiveData<Response<JsonObject>> =_marketPlaceData
    fun loadMarketPlaceDetail(marketPlaceMap:HashMap<String,Any>){
        CoroutineScope(Dispatchers.IO).launch {
            val response= com.v2ademo.models.repository.NetworkUtils.getMainRepo().fetchMarketPlaceData(marketPlaceMap)
            _marketPlaceData.postValue(response)
        }
    }
    private val _inventoryData =MutableLiveData<Response<JsonObject>>()
    val inventoryData :MutableLiveData<Response<JsonObject>> =_inventoryData
    fun loadInventoryDetail(marketPlaceMap:HashMap<String,Any>){
        CoroutineScope(Dispatchers.IO).launch {
            val response= com.v2ademo.models.repository.NetworkUtils.getMainRepo().fetchMarketPlaceData(marketPlaceMap)
            _inventoryData.postValue(response)
        }
    }
    private val _addBankData=MutableLiveData<Response<JsonObject>>()
    val addBankData:MutableLiveData<Response<JsonObject>> =_addBankData
    fun loadAddBankData(addBankMap: HashMap<String,Any>){
        CoroutineScope(Dispatchers.IO).launch {
            val response =NetworkUtils.getMainRepo().fetchAddBankAccount(addBankMap)
            _addBankData.postValue(response)
        }
    }
    private val _bankDetailData=MutableLiveData<Response<JsonObject>>()
    val bankDetailData:MutableLiveData<Response<JsonObject>> =_bankDetailData
    fun loadBankDetail(){
        CoroutineScope(Dispatchers.IO).launch {
            val response =NetworkUtils.getMainRepo().fetchBankAccount()
            _bankDetailData.postValue(response)
        }
    }
    private val _selectCategoryData=MutableLiveData<Response<JsonObject>>()
    val selectCategoryData:MutableLiveData<Response<JsonObject>> =_selectCategoryData
    fun loadSelectCategory(){
        CoroutineScope(Dispatchers.IO).launch {
            val response =NetworkUtils.getMainRepo().fetchSelectCategory()
            _selectCategoryData.postValue(response)
        }
    }

    private val _addProductData = MutableLiveData<Response<JsonObject>>()
    val addProductData: MutableLiveData<Response<JsonObject>> = _addProductData
    fun loadAddProductData(addProductMap: HashMap<String,Any>) {
        CoroutineScope(Dispatchers.IO).launch {
            val response = NetworkUtils.getMainRepo().fetchAddProduct(addProductMap)
            _addProductData.postValue(response)
        }
    }
    private val _uploadProductData = MutableLiveData<Response<JsonObject>>()
    val uploadProductData: MutableLiveData<Response<JsonObject>> = _uploadProductData

    fun loadProductImagesMain(
        @Part("productId") productId: RequestBody,
        @Part files: List<MultipartBody.Part>,
        @Part("uploadBy") uploadBy: RequestBody
    ) {
        CoroutineScope(Dispatchers.IO).launch {
            val response =
                NetworkUtils.getMainRepo().uploadProductImagesMain(productId, files, uploadBy)
            _uploadProductData.postValue(response)
        }
    }
    private val _orderDetailData =MutableLiveData<Response<JsonObject>>()
    val orderDetailData :MutableLiveData<Response<JsonObject>> =_orderDetailData
    fun loadOrderDetailsData(marketPlaceMap:String){
        CoroutineScope(Dispatchers.IO).launch {
            val response= com.v2ademo.models.repository.NetworkUtils.getMainRepo().fetchOrderDetailData(marketPlaceMap)
            _orderDetailData.postValue(response)
        }
    }
    private val _editDetailData =MutableLiveData<Response<JsonObject>>()
    val editDetailData :MutableLiveData<Response<JsonObject>> =_editDetailData
    fun loadEditDetailsData(marketPlaceMap:String){
        CoroutineScope(Dispatchers.IO).launch {
            val response= com.v2ademo.models.repository.NetworkUtils.getMainRepo().fetchOrderDetailData(marketPlaceMap)
            _editDetailData.postValue(response)
        }
    }

    private val _editProductData = MutableLiveData<Response<JsonObject>>()
    val editProductData: MutableLiveData<Response<JsonObject>> = _editProductData
    fun loadEditProductData(editProductMap: HashMap<String,Any>) {
        CoroutineScope(Dispatchers.IO).launch {
            val response = NetworkUtils.getMainRepo().fetchAddProduct(editProductMap)
            _editProductData.postValue(response)
        }
    }
    private val _profileInfoData = MutableLiveData<Response<JsonObject>>()
    val profileInfoData: MutableLiveData<Response<JsonObject>> = _profileInfoData
    fun loadProfileInfoData() {
        CoroutineScope(Dispatchers.IO).launch {
            val response = NetworkUtils.getMainRepo().fetchProfileInfo()
            _profileInfoData.postValue(response)
        }
    }
    private val _editProfileInfoData = MutableLiveData<Response<JsonObject>>()
    val editProfileInfoData: MutableLiveData<Response<JsonObject>> = _editProfileInfoData
    fun loadEditProfileInfoData(editProductMap: HashMap<String,Any>) {
        CoroutineScope(Dispatchers.IO).launch {
            val response = NetworkUtils.getMainRepo().fetchEditProfileInfo(editProductMap)
            _editProfileInfoData.postValue(response)
        }
    }
    private val _enquiryData =MutableLiveData<Response<JsonObject>>()
    val enquiryData :MutableLiveData<Response<JsonObject>> =_enquiryData
    fun loadEnquiryData(marketPlaceMap:HashMap<String,Any>){
        CoroutineScope(Dispatchers.IO).launch {
            val response= com.v2ademo.models.repository.NetworkUtils.getMainRepo().fetchEnquiryDetail(marketPlaceMap)
            _enquiryData.postValue(response)
        }
    }
    private val _deleteProductData =MutableLiveData<Response<JsonObject>>()
    val deleteProductData :MutableLiveData<Response<JsonObject>> =_deleteProductData
    fun loadDeleteProductData(marketPlaceMap:String){
        CoroutineScope(Dispatchers.IO).launch {
            val response= com.v2ademo.models.repository.NetworkUtils.getMainRepo().fetchDeleteProductData(marketPlaceMap)
            _deleteProductData.postValue(response)
        }
    }
    private val _extendBidDurationData = MutableLiveData<Response<JsonObject>>()
    val extendBidDurationData: MutableLiveData<Response<JsonObject>> = _extendBidDurationData
    fun loadExtendBidDurationData(editProductMap: HashMap<String,Any>) {
        CoroutineScope(Dispatchers.IO).launch {
            val response = NetworkUtils.getMainRepo().fetchExtendBidDuration(editProductMap)
            _extendBidDurationData.postValue(response)
        }
    }
    private val _bidListData =MutableLiveData<Response<JsonObject>>()
    val bidListData :MutableLiveData<Response<JsonObject>> =_bidListData
    fun loadBidListData(bidListMap:HashMap<String,Any>){
        CoroutineScope(Dispatchers.IO).launch {
            val response= com.v2ademo.models.repository.NetworkUtils.getMainRepo().fetchBidList(bidListMap)
            _bidListData.postValue(response)
        }
    }
    private val _acceptBidListData =MutableLiveData<Response<JsonObject>>()
    val acceptBidListData :MutableLiveData<Response<JsonObject>> =_acceptBidListData
    fun loadAcceptedBidListData(bidListMap:HashMap<String,Any>){
        CoroutineScope(Dispatchers.IO).launch {
            val response= com.v2ademo.models.repository.NetworkUtils.getMainRepo().fetchStatusBidAccepted(bidListMap)
            _acceptBidListData.postValue(response)
        }
    }
    private val _rejectBidListData =MutableLiveData<Response<JsonObject>>()
    val rejectBidListData :MutableLiveData<Response<JsonObject>> =_rejectBidListData
    fun loadRejectedBidListData(bidListMap:HashMap<String,Any>){
        CoroutineScope(Dispatchers.IO).launch {
            val response= com.v2ademo.models.repository.NetworkUtils.getMainRepo().fetchStatusBidAccepted(bidListMap)
            _rejectBidListData.postValue(response)
        }
    }
    private val _bidNowOrderData =MutableLiveData<Response<JsonObject>>()
    val bidNowOrderData :MutableLiveData<Response<JsonObject>> =_bidNowOrderData
    fun loadBidNowData(bidNowMap:HashMap<String,Any>){
        CoroutineScope(Dispatchers.IO).launch {
            val response= com.v2ademo.models.repository.NetworkUtils.getMainRepo().fetchBidNowOrder(bidNowMap)
            _bidNowOrderData.postValue(response)
        }
    }

}