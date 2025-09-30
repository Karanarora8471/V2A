package com.v2ademo.viewModel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.MutableLiveData
import com.google.gson.JsonObject
import com.v2ademo.models.repository.NetworkUtils
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import okhttp3.MultipartBody
import okhttp3.RequestBody
import retrofit2.Response
import retrofit2.http.Part

class ValidatorViewModel(application: Application) : AndroidViewModel(application = application) {


    private val _verifiedValidatorsData =MutableLiveData<Response<JsonObject>>()
    val verifiedValidatorsData :MutableLiveData<Response<JsonObject>> =_verifiedValidatorsData
    fun loadVerifiedValidatorsData(contactsListMap:HashMap<String,Any>){
        CoroutineScope(Dispatchers.IO).launch {
            val response= com.v2ademo.models.repository.NetworkUtils.getMainRepo().fetchVerifiedValidatorsContacts(contactsListMap)
            _verifiedValidatorsData.postValue(response)
        }
    }
    private val _validationRequestData = MutableLiveData<Response<JsonObject>>()
    val validationRequestData: MutableLiveData<Response<JsonObject>> = _validationRequestData
    fun loadValidationRequestData(contactsListMap:HashMap<String,Any>) {
        CoroutineScope(Dispatchers.IO).launch {
            val response = NetworkUtils.getMainRepo().fetchValidationRequest(contactsListMap)
            _validationRequestData.postValue(response)

        }
    }

    private val _validatorMarketPlaceData =MutableLiveData<Response<JsonObject>>()
    val validatorMarketPlaceData :MutableLiveData<Response<JsonObject>> =_validatorMarketPlaceData
    fun loadValidatorMarketPlaceData(marketPlaceMap:HashMap<String,Any>){
        CoroutineScope(Dispatchers.IO).launch {
            val response= com.v2ademo.models.repository.NetworkUtils.getMainRepo().fetchMarketPlaceData(marketPlaceMap)
            _validatorMarketPlaceData.postValue(response)
        }
    }
    private val _validatorOrderDetailData =MutableLiveData<Response<JsonObject>>()
    val validatorOrderDetailData :MutableLiveData<Response<JsonObject>> =_validatorOrderDetailData
    fun loadOrderDetailsData(marketPlaceMap:String){
        CoroutineScope(Dispatchers.IO).launch {
            val response= com.v2ademo.models.repository.NetworkUtils.getMainRepo().fetchOrderDetailData(marketPlaceMap)
            _validatorOrderDetailData.postValue(response)
        }
    }
    private val _chooseValidatorData =MutableLiveData<Response<JsonObject>>()
    val chooseValidatorData :MutableLiveData<Response<JsonObject>> =_chooseValidatorData
    fun loadChooseValidate(marketPlaceMap:String){
        CoroutineScope(Dispatchers.IO).launch {
            val response= com.v2ademo.models.repository.NetworkUtils.getMainRepo().fetchChooseValidate(marketPlaceMap)
            _chooseValidatorData.postValue(response)
        }
    }
    private val _validatorAddBankData=MutableLiveData<Response<JsonObject>>()
    val validatorAddBankData:MutableLiveData<Response<JsonObject>> =_validatorAddBankData
    fun loadValidatorAddBankData(addBankMap: HashMap<String,Any>){
        CoroutineScope(Dispatchers.IO).launch {
            val response = NetworkUtils.getMainRepo().fetchAddBankAccount(addBankMap)
            _validatorAddBankData.postValue(response)
        }
    }

    private val _getValidatorData =MutableLiveData<Response<JsonObject>>()
    val getValidatorData :MutableLiveData<Response<JsonObject>> =_getValidatorData
    fun loadValidatorData(){
        CoroutineScope(Dispatchers.IO).launch {
            val response= NetworkUtils.getMainRepo().fetchValidatorOrder()
            _getValidatorData.postValue(response)
        }
    }
    private val _validateNowData =MutableLiveData<Response<JsonObject>>()
    val validateNowData :MutableLiveData<Response<JsonObject>> =_validateNowData
    fun loadValidateNowOrderData(map:HashMap<String,Any>){
        CoroutineScope(Dispatchers.IO).launch {
            val response= NetworkUtils.getMainRepo().fetchValidateNow(map)
            _validateNowData.postValue(response)
        }
    }
    private val _cancelValidationData =MutableLiveData<Response<JsonObject>>()
    val cancelValidationData :MutableLiveData<Response<JsonObject>> =_cancelValidationData
    fun loadCancelValidationData(marketPlaceMap:String){
        CoroutineScope(Dispatchers.IO).launch {
            val response= NetworkUtils.getMainRepo().fetchCancelValidation(marketPlaceMap)
            _cancelValidationData.postValue(response)
        }
    }
    private val _validatorBankDetailData=MutableLiveData<Response<JsonObject>>()
    val validatorBankDetailData:MutableLiveData<Response<JsonObject>> =_validatorBankDetailData
    fun loadValidatorBankDetailData(){
        CoroutineScope(Dispatchers.IO).launch {
            val response =NetworkUtils.getMainRepo().fetchBankAccount()
            _validatorBankDetailData.postValue(response)
        }
    }

    private val _validationProductData =MutableLiveData<Response<JsonObject>>()
    val validationProductData :MutableLiveData<Response<JsonObject>> =_validationProductData
    fun loadValidatorProductData(map:HashMap<String,Any>){
        CoroutineScope(Dispatchers.IO).launch {
            val response= NetworkUtils.getMainRepo().fetchAddValidatorProduct(map)
            _validationProductData.postValue(response)
        }
    }

    private val _uploadValidatorProductImages = MutableLiveData<Response<JsonObject>>()
    val uploadValidatorProductImages: MutableLiveData<Response<JsonObject>> = _uploadValidatorProductImages
    fun loadValidatorProductImages(
        @Part("productId") productId: RequestBody,
        @Part files: List<MultipartBody.Part>,
        @Part("uploadBy") uploadBy: RequestBody
    ) {
        CoroutineScope(Dispatchers.IO).launch {
            val response =
                NetworkUtils.getMainRepo().uploadProductImagesMain(productId, files, uploadBy)
            _uploadValidatorProductImages.postValue(response)
        }
    }
    private val _validatorProfileInfoData = MutableLiveData<Response<JsonObject>>()
    val validatorProfileInfoData: MutableLiveData<Response<JsonObject>> = _validatorProfileInfoData
    fun loadValidatorProfileInfoData() {
        CoroutineScope(Dispatchers.IO).launch {
            val response = NetworkUtils.getMainRepo().fetchProfileInfo()
            _validatorProfileInfoData.postValue(response)
        }
    }
    private val _validatorEditProfileInfoData = MutableLiveData<Response<JsonObject>>()
    val validatorEditProfileInfoData: MutableLiveData<Response<JsonObject>> = _validatorEditProfileInfoData
    fun loadValidatorEditProfileInfoData(editProductMap: HashMap<String,Any>) {
        CoroutineScope(Dispatchers.IO).launch {
            val response = NetworkUtils.getMainRepo().fetchEditProfileInfo(editProductMap)
            _validatorEditProfileInfoData.postValue(response)
        }
    }
    private val _validatorWorkspaceData =MutableLiveData<Response<JsonObject>>()
    val validatorWorkspaceData :MutableLiveData<Response<JsonObject>> =_validatorWorkspaceData
    fun loadValidatorWorkspaceData(validatorListMap:HashMap<String,Any>){
        CoroutineScope(Dispatchers.IO).launch {
            val response= NetworkUtils.getMainRepo().fetchValidatorWorkspace(validatorListMap)
            _validatorWorkspaceData.postValue(response)
        }
    }
    private val _transactionData =MutableLiveData<Response<JsonObject>>()
    val transactionData :MutableLiveData<Response<JsonObject>> =_transactionData
    fun loadTransactionData(validatorListMap:HashMap<String,Any>){
        CoroutineScope(Dispatchers.IO).launch {
            val response= NetworkUtils.getMainRepo().fetchAllTransaction(validatorListMap)
            _transactionData.postValue(response)
        }
    }
    private val _contactUsData =MutableLiveData<Response<JsonObject>>()
    val contactUsData :MutableLiveData<Response<JsonObject>> =_contactUsData
    fun loadContactUsData(validatorListMap:HashMap<String,Any>){
        CoroutineScope(Dispatchers.IO).launch {
            val response= NetworkUtils.getMainRepo().fetchContactUsApi(validatorListMap)
            _contactUsData.postValue(response)
        }
    }
}