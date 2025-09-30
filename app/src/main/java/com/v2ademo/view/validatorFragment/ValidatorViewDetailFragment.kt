package com.v2ademo.view.validatorFragment

import android.app.Activity
import android.app.Dialog
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.Color
import android.location.Geocoder
import android.location.LocationManager
import android.net.Uri
import android.os.Bundle
import android.os.Environment
import android.provider.MediaStore
import android.provider.Settings
import android.text.Spannable
import android.text.SpannableStringBuilder
import android.text.style.ForegroundColorSpan
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.Window
import android.widget.Toast
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import androidx.core.graphics.drawable.toDrawable
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import com.bumptech.glide.Glide
import com.canhub.cropper.CropImageContract
import com.canhub.cropper.CropImageContractOptions
import com.canhub.cropper.CropImageOptions
import com.canhub.cropper.CropImageView
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices
import com.google.gson.Gson
import com.v2ademo.R
import com.v2ademo.databinding.DialogAddBankPopupBinding
import com.v2ademo.databinding.DialogChooseValidatePopupBinding
import com.v2ademo.databinding.DialogProductUnderValidationPopupBinding
import com.v2ademo.databinding.DialogValidationApprovePopupBinding
import com.v2ademo.databinding.DialogVerificationPopupBinding
import com.v2ademo.databinding.FragmentValidatorViewDetailBinding
import com.v2ademo.models.model.AddProductResponse
import com.v2ademo.models.model.ChooseValidateResponse
import com.v2ademo.models.model.OrderDetail
import com.v2ademo.models.model.OrderDetailResponse
import com.v2ademo.models.model.Product
import com.v2ademo.models.model.UploadFileResponse
import com.v2ademo.models.utils.Constants
import com.v2ademo.models.utils.CustomDialog
import com.v2ademo.models.utils.LocationPermissionHelper
import com.v2ademo.models.utils.SharedPrefManager
import com.v2ademo.view.activity.ValidatorActivity
import com.v2ademo.view.useradapter.AddProductAdapter
import com.v2ademo.view.validatoradapter.ViewDetailValidatorAdapter
import com.v2ademo.viewModel.ValidatorViewModel
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.asRequestBody
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale


class ValidatorViewDetailFragment(private val distance: Double, private val orderId: String) :
    Fragment() {
    private var binding: FragmentValidatorViewDetailBinding? = null
    private var orderDetails: OrderDetail? = null
    private var imageList: List<String> = arrayListOf()
    private var imageAdapter: ViewDetailValidatorAdapter? = null
    private var photoFile: File? = null
    private var profileImagePath: String? = null
    private var photoUri: Uri? = null
    private var validatorAdapter: AddProductAdapter? = null
    private var validatorList: ArrayList<Product> = arrayListOf()
    private var validatorOrderDetailViewModel: ValidatorViewModel? = null
    private var dialog: Dialog? = null
    private lateinit var cropImage: ActivityResultLauncher<CropImageContractOptions>
    private var validateMessage: String? = null
    var status: String? = null
    private var productOrderId: String? = null
    private var productId: String? = null
    private lateinit var fusedLocationClient: FusedLocationProviderClient
    private var latitude:Double?=null
    private var longitude:Double?=null
    private var selectedPriceValidation: String ?=null


    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        binding = FragmentValidatorViewDetailBinding.inflate(layoutInflater)
        return binding?.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        (activity as ValidatorActivity).setBottomBarVisibility(false)
        fusedLocationClient = LocationServices.getFusedLocationProviderClient(requireContext())
        validatorOrderDetailViewModel = ViewModelProvider(this)[ValidatorViewModel::class.java]
        clickListener()
        initMediaLaunchers()
        callValidatorOrderDetailApi()
        apiValidatorObserverApi()
        getLocation()
        setValidatorAdapter()
        val selectedBackground = R.drawable.dr_btn_login
        val defaultBackground = R.drawable.dr_btn_bg_color

        val selectedTextColor = ContextCompat.getColor(requireContext(), R.color.white)
        val defaultTextColor = ContextCompat.getColor(requireContext(), R.color.subheading_color)
        val buttons = listOf(binding?.btnFairlyPriced, binding?.btnOverPriced, binding?.btnUnderPriced)
        buttons.forEach { button ->
            button?.setOnClickListener {
                buttons.forEach {
                    it?.background = ContextCompat.getDrawable(requireContext(), defaultBackground)
                    it?.setTextColor(defaultTextColor)
                }
                button.background = ContextCompat.getDrawable(requireContext(), selectedBackground)
                button.setTextColor(selectedTextColor)
                selectedPriceValidation= button.text.toString()
            }
        }


    }
    private fun setAdapter() {
        imageAdapter =
            ViewDetailValidatorAdapter(requireContext(), imageList, onSelectItem = { position ->
                val imageUrl = orderDetails?.product?.images!![position]
                Glide.with(requireContext())
                    .load("${com.v2ademo.models.utils.ApiConstants.IMAGE_BASE_URL}$imageUrl")
                    .into(binding?.ivMainImage!!)

            })
        binding?.rvDetail?.adapter = imageAdapter
    }
    private fun setValidatorAdapter() {
        validatorAdapter = AddProductAdapter(requireContext(), validatorList) { product ->
            validatorList.remove(product)
            imageAdapter?.notifyDataSetChanged()
        }
        binding?.rvProductImages?.adapter = validatorAdapter
    }
    private fun uploadProductImages(
        productId: String,
        imageFiles: List<File?>,
        uploadBy: String
    ) {
        val maxFileSize = 10 * 1024 * 1024 // 10 MB
        val imageUploads = mutableListOf<MultipartBody.Part>()

        for (image in imageFiles) {
            val fileSize = image?.length()

            if (fileSize != null) {
                if (fileSize > maxFileSize) {
                    continue
                }
            }
            val requestFile = image?.asRequestBody("image/*".toMediaTypeOrNull())
            val body =
                requestFile?.let { MultipartBody.Part.createFormData("files", image?.name, it) }
            imageUploads.add(body!!)
        }
        val productIdBody = productId.toRequestBody("text/plain".toMediaTypeOrNull())
        val uploadByBody = uploadBy.toRequestBody("text/plain".toMediaTypeOrNull())
        validatorOrderDetailViewModel?.loadValidatorProductImages(productIdBody, imageUploads, uploadByBody)
    }


    private fun callValidationProductApi() {
        val addProductData = HashMap<String, Any>().apply {
            put("orderId", productOrderId.toString())
            put("priceValidation", selectedPriceValidation.toString())
            put("validatorComments", binding?.etComments?.text.toString())
            put("latitude",latitude.toString())
            put("longitude", longitude.toString())
        }
        validatorOrderDetailViewModel?.loadValidatorProductData(addProductData)
    }

    private fun apiValidatorObserverApi() {
        validatorOrderDetailViewModel?.validatorOrderDetailData?.observe(viewLifecycleOwner) { result ->
            if (result.isSuccessful) {
                val response = result.body()
                response?.let { responseInternal ->
                    try {
                        val responseData =
                            Gson().fromJson(responseInternal, OrderDetailResponse::class.java)
                        orderDetails = responseData.data.order
                        imageList = orderDetails?.product?.images ?: arrayListOf()
                        setAdapter()
                        // View Detail Data
                        if (responseData.data.order.product.images?.isNotEmpty() == true) {
                            Glide.with(requireContext())
                                .load(
                                    "${com.v2ademo.models.utils.ApiConstants.IMAGE_BASE_URL}${
                                        responseData.data.order.product.images?.get(0)
                                    }"
                                )
                                .into(binding?.ivMainImage!!)
                        }

                        binding?.tvDescription?.text = responseData.data.order.name

                        binding?.tvPrice?.text = String.format(
                            getString(R.string.text_Price),
                            responseData.data.order.price.toString()
                        )
                        binding?.tvProductDescription?.text = responseData.data.order.description
                        binding?.tvDistanceRange?.text =
                            String.format(getString(R.string.text_km), distance.toInt().toString())

                        status = responseData.data.order.status
                        handleUiBasedOnStatus()
                        productOrderId = responseData.data.order._id
                        productId = responseData.data.order.product._id

                        // Seller Data
                        binding?.ivSellerProfilePicture?.let {
                            Glide.with(requireContext()).load(
                                "${com.v2ademo.models.utils.ApiConstants.IMAGE_BASE_URL}${
                                    responseData.data.order.sellerId.profileImage
                                }"
                            ).error(R.drawable.profile_image).into(it)
                        }
                        binding?.tvSellerName?.text = responseData.data.order.sellerId.fullName
                        binding?.tvSellerNumber?.text = responseData.data.order.sellerId.phone
                        binding?.tvSellerEmail?.text = responseData.data.order.sellerId.email
                        binding?.tvSellerLLocation?.text = responseData.data.order.sellerId.address

                    } catch (e: Exception) {
                        print(e.message)
                    }
                }

            } else {
                val errorResponse = "Error"
                Log.e("validatorOrderDetailData", errorResponse)
            }
        }
        validatorOrderDetailViewModel?.chooseValidatorData?.observe(viewLifecycleOwner) { result ->

            if (result.isSuccessful) {
                val response = result.body()

                response?.let { responseInternal ->
                    try {
                        val responseData =
                            Gson().fromJson(responseInternal, ChooseValidateResponse::class.java)



                    } catch (e: Exception) {
                        print(e.message)
                    }
                }
                showValidationApprovePopup()

            } else {
                validateMessage =
                    JSONObject(result.errorBody()!!.charStream().readText()).getString("message")
                        .toString()
                Log.e("chooseValidatorDataApi", validateMessage.toString())

                showBankAccountDialog()
                //showAlreadyUnderProductValidationPopup()
            }
        }
        validatorOrderDetailViewModel?.validateNowData?.observe(viewLifecycleOwner) { result ->

            if (result.isSuccessful) {
                val response = result.body().toString()
                Log.e("ValidateNowApi", response)
                response?.let { responseInternal ->
                    try {

                    } catch (e: Exception) {
                        print(e.message)
                    }
                }
                binding?.layoutPriceValidation?.visibility = View.VISIBLE
                binding?.tvProductDetails?.visibility = View.VISIBLE
                binding?.layoutViewMoreDetail?.visibility = View.GONE
                binding?.btnCancelValidation?.visibility = View.GONE
                binding?.btnSubmit?.visibility = View.VISIBLE

                binding?.tvAboutSeller?.visibility = View.VISIBLE
                binding?.layoutViewMoreAboutSeller?.visibility = View.GONE


            } else {
                val error = "Error"
                Log.e("ValidateNowApi", error)


            }
        }
        validatorOrderDetailViewModel?.cancelValidationData?.observe(viewLifecycleOwner) { result ->

            if (result.isSuccessful) {
                val response = result.body().toString()
                Log.e("cancelValidationData", response)
                response.let { responseInternal ->
                    try {

                    } catch (e: Exception) {
                        print(e.message)
                    }
                }

            } else {
                val error = "Error"
                Log.e("cancelValidationData", error)
            }
        }
        validatorOrderDetailViewModel?.uploadValidatorProductImages?.observe(viewLifecycleOwner) { result ->
            Log.e("UploadProductImages", result.body().toString())
            if (result.isSuccessful) {
                val response = result.body()
                response?.let { responseInternal ->
                    try {
                        val responseData =
                            Gson().fromJson(responseInternal, UploadFileResponse::class.java)
                        val message = responseData.message
                        Toast.makeText(
                            requireContext(),
                            message,
                            Toast.LENGTH_SHORT
                        ).show()
                        callValidationProductApi()


                    } catch (e: Exception) {
                        print(e.message)
                    }

                }
                CustomDialog.showCustomKycDialog(
                    context = requireContext(),
                    title = "Validation Completed",
                    message = "The product has been successfully verified.",
                    onConfirm = {

                    },
                    onDismiss = {

                    }
                )
            } else {
                val errorResponse = "Error"
                Log.e("UploadProductImages", errorResponse)
            }
        }
        validatorOrderDetailViewModel?.validationProductData?.observe(viewLifecycleOwner) { result ->
            Log.e("Complete Validation", result.body().toString())
            if (result.isSuccessful) {
                val response = result.body()

                response?.let { responseInternal ->
                    try {


                    } catch (e: Exception) {
                        print(e.message)
                    }

                }

            } else {
                val errorResponse = "Error"
                Log.e("Complete Validation", errorResponse)
            }
        }
    }

    private fun handleUiBasedOnStatus() {
        when (status) {
            Constants.VALIDATION_PROGRESS -> {
                binding?.btnChooseToValidate?.text = "Validate now "
                binding?.btnChooseToValidate?.setOnClickListener {
                    dialogValidateNowVerificationPopup()
                }
                binding?.layoutProductDetail?.visibility = View.VISIBLE
                binding?.layoutAboutSeller?.visibility = View.VISIBLE
                binding?.btnCancelValidation?.visibility = View.VISIBLE

            }

            Constants.VALIDATED -> {
                binding?.btnChooseToValidate?.visibility = View.GONE
                binding?.layoutProductDetail?.visibility = View.VISIBLE
                binding?.layoutAboutSeller?.visibility = View.VISIBLE
                binding?.layoutAboutValidator?.visibility = View.VISIBLE
                binding?.layoutAboutBuyer?.visibility = View.VISIBLE

            }

            Constants.VALIDATION_PENDING -> {
                binding?.layoutProductDetail?.visibility = View.VISIBLE
                binding?.layoutVerificationSite?.visibility = View.VISIBLE
            }
        }

    }

    private fun clickListener() {
        binding?.ivBack?.setOnClickListener {
            activity?.onBackPressedDispatcher?.onBackPressed()
        }

        binding?.btnChooseToValidate?.setOnClickListener {
            showChooseValidateDialog()
        }
        binding?.btnAddImages?.setOnClickListener() {
            handleCameraPermission()
        }
        binding?.btnSubmit?.setOnClickListener{
            val comment = binding?.etComments?.text?.toString()?.trim()

            if (selectedPriceValidation.isNullOrEmpty()) {
                Toast.makeText(requireContext(), "Please select a price validation range.", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (comment.isNullOrEmpty()) {
                Toast.makeText(requireContext(), "Please enter a comment.", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            uploadProductImages(
                productId = productId.toString(),
                validatorList.map { it.imageFile },
                "abc"
            )

        }
        binding?.btnCancelValidation?.setOnClickListener {
            cancelValidationOrderApi()
        }

        binding?.layoutProductDetail?.setOnClickListener {
            if (binding?.layoutViewMoreDetail?.isVisible == true) {
                binding?.layoutViewMoreDetail?.visibility = View.GONE
                binding?.tvProductDetails?.setCompoundDrawablesRelativeWithIntrinsicBounds(
                    null,
                    null,
                    ContextCompat.getDrawable(requireContext(), R.drawable.view_detail_icon),
                    null
                )
            } else {
                binding?.layoutViewMoreDetail?.visibility = View.VISIBLE
                binding?.tvProductDetails?.setCompoundDrawablesRelativeWithIntrinsicBounds(
                    null,
                    null,
                    ContextCompat.getDrawable(requireContext(), R.drawable.ic_upward_arrow),
                    null
                )
            }
        }
        binding?.layoutVerificationSite?.setOnClickListener {
            if (binding?.layoutViewMoreVerificationDetail?.isVisible == true) {
                binding?.layoutViewMoreVerificationDetail?.visibility = View.GONE
                binding?.tvVerificationSite?.setCompoundDrawablesRelativeWithIntrinsicBounds(
                    null,
                    null,
                    ContextCompat.getDrawable(requireContext(), R.drawable.view_detail_icon),
                    null
                )
            } else {
                binding?.layoutViewMoreVerificationDetail?.visibility = View.VISIBLE
                binding?.tvVerificationSite?.setCompoundDrawablesRelativeWithIntrinsicBounds(
                    null,
                    null,
                    ContextCompat.getDrawable(requireContext(), R.drawable.ic_upward_arrow),
                    null
                )
            }
        }

    }

    private fun callValidatorOrderDetailApi() {
        validatorOrderDetailViewModel?.loadOrderDetailsData(orderId)
    }
    private fun chooseValidateApi() {
        validatorOrderDetailViewModel?.loadChooseValidate(orderId)
    }
    private fun cancelValidationOrderApi() {
        validatorOrderDetailViewModel?.loadCancelValidationData(productOrderId!!)
    }
    private fun showBankAccountDialog() {
        val dialogBinding = DialogAddBankPopupBinding.inflate(layoutInflater)
        dialog = Dialog(requireActivity())
        dialog?.requestWindowFeature(Window.FEATURE_NO_TITLE)
        dialog?.setCancelable(false)
        dialog?.setContentView(dialogBinding.root)
        dialog?.window!!.setBackgroundDrawable(Color.TRANSPARENT.toDrawable())


        dialogBinding.dialogCross.setOnClickListener {
            dialog?.dismiss()
        }

        dialogBinding.dialogYesButton.setOnClickListener {
            dialog?.dismiss()
            (activity as ValidatorActivity).replaceFragment(ValidatorAddBankFragment(), false)

        }
        dialogBinding.dialogNoButton.setOnClickListener {
            dialog?.dismiss()
        }
        dialogBinding.tvMessage.text = validateMessage

        dialog?.show()

    }
    private fun showChooseValidateDialog() {
        val dialogBinding = DialogChooseValidatePopupBinding.inflate(layoutInflater)
        dialog = Dialog(requireActivity())
        dialog?.requestWindowFeature(Window.FEATURE_NO_TITLE)
        dialog?.setCancelable(false)
        dialog?.setContentView(dialogBinding.root)
        dialog?.window!!.setBackgroundDrawable(Color.TRANSPARENT.toDrawable())


        dialogBinding.dialogCross.setOnClickListener {
            dialog?.dismiss()
        }

        dialogBinding.dialogYesButton.setOnClickListener {
            dialog?.dismiss()
            chooseValidateApi()

        }
        dialogBinding.dialogNoButton.setOnClickListener {
            dialog?.dismiss()
        }

        dialog?.show()

    }
    private fun showAlreadyUnderProductValidationPopup() {
        val dialogBinding = DialogProductUnderValidationPopupBinding.inflate(layoutInflater)
        dialog = Dialog(requireActivity())
        dialog?.requestWindowFeature(Window.FEATURE_NO_TITLE)
        dialog?.setCancelable(false)
        dialog?.setContentView(dialogBinding.root)
        dialog?.window!!.setBackgroundDrawable(Color.TRANSPARENT.toDrawable())


        dialogBinding.dialogCross.setOnClickListener {
            dialog?.dismiss()
        }

        dialogBinding.dialogOkButton.setOnClickListener {
            dialog?.dismiss()

        }
        dialog?.show()

    }

    private fun dialogValidateNowVerificationPopup() {
        val dialogBinding = DialogVerificationPopupBinding.inflate(layoutInflater)
        dialog = Dialog(requireActivity())
        dialog?.requestWindowFeature(Window.FEATURE_NO_TITLE)
        dialog?.setCancelable(false)
        dialog?.setContentView(dialogBinding.root)
        dialog?.window!!.setBackgroundDrawable(Color.TRANSPARENT.toDrawable())


        dialogBinding.dialogCross.setOnClickListener {
            dialog?.dismiss()
        }
        dialogBinding.btnVerify.setOnClickListener {
            dialog?.dismiss()
            val validateNowMap = HashMap<String, Any>().apply {
                put("orderId", productOrderId.toString())
                put("otp", dialogBinding.pinview.text.toString())
            }
            validatorOrderDetailViewModel?.loadValidateNowOrderData(validateNowMap)
        }
        dialog?.show()
    }

    private fun showValidationApprovePopup() {
        val dialogBinding = DialogValidationApprovePopupBinding.inflate(layoutInflater)
        dialog = Dialog(requireActivity())
        dialog?.requestWindowFeature(Window.FEATURE_NO_TITLE)
        dialog?.setCancelable(false)
        dialog?.setContentView(dialogBinding.root)
        dialog?.window!!.setBackgroundDrawable(Color.TRANSPARENT.toDrawable())


        dialogBinding.dialogCross.setOnClickListener {
            dialog?.dismiss()
        }

        dialogBinding.dialogOkButton.setOnClickListener {
            dialog?.dismiss()
        }


        val text = "You have 24 hours to validate the\n" +
                "product."
        val spannable = SpannableStringBuilder(text)

        val targetText = "24 hours"
        val startIndex = text.indexOf(targetText)
        val endIndex = startIndex + targetText.length
        spannable.setSpan(
            ForegroundColorSpan(ContextCompat.getColor(requireContext(), R.color.heading_color)),
            startIndex,
            endIndex,
            Spannable.SPAN_EXCLUSIVE_EXCLUSIVE
        )
        dialogBinding.tv24Hours.text = spannable

        dialog?.show()

    }

    private val takePictureLauncher: ActivityResultLauncher<Intent> =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
            if (result.resultCode == Activity.RESULT_OK) {
                photoUri?.let { uri ->
                    launchCropper(uri)
                }
            } else {
                photoFile?.delete()
            }
        }

    private val cameraPermissionRequestLauncher: ActivityResultLauncher<String> =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { isGranted ->
            if (isGranted) {
                startDefaultCamera()
            } else {
                Toast.makeText(
                    requireContext(),
                    "Go to settings and enable camera permission to use this feature",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }


    private fun initMediaLaunchers() {
        cropImage = registerForActivityResult(CropImageContract()) { result ->
            val croppedImageUri = result.uriContent
            profileImagePath = result.getUriFilePath(requireContext(), false)
            if (croppedImageUri != null) {
                val file = copyUriToFile(requireContext(), croppedImageUri)
                file?.let { Product(croppedImageUri, it) }?.let { validatorList.add(it) }
                validatorAdapter?.notifyDataSetChanged()

                Toast.makeText(requireContext(), "Image Cropped & Uploaded", Toast.LENGTH_SHORT)
                    .show()
            }
        }
    }

    private fun copyUriToFile(context: Context, uri: Uri): File? {
        return try {
            val inputStream = context.contentResolver.openInputStream(uri) ?: return null
            val file = File(context.cacheDir, "cropped_${System.currentTimeMillis()}.jpg")
            val outputStream = FileOutputStream(file)
            inputStream.copyTo(outputStream)
            inputStream.close()
            outputStream.close()
            file
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    fun handleCameraPermission() {
        when {
            ContextCompat.checkSelfPermission(
                requireContext(),
                android.Manifest.permission.CAMERA
            ) == PackageManager.PERMISSION_GRANTED -> {
                startDefaultCamera()
            }

            else -> {
                cameraPermissionRequestLauncher.launch(android.Manifest.permission.CAMERA)
            }
        }
    }

    private fun startDefaultCamera() {
        photoFile = createImageFile(requireContext())
        photoUri = FileProvider.getUriForFile(
            requireContext(),
            "${requireContext().packageName}.fileprovider",
            photoFile!!
        )

        val cameraIntent = Intent(MediaStore.ACTION_IMAGE_CAPTURE).apply {
            putExtra(MediaStore.EXTRA_OUTPUT, photoUri)
        }

        if (cameraIntent.resolveActivity(requireContext().packageManager) != null) {
            takePictureLauncher.launch(cameraIntent)
        } else {
            Toast.makeText(requireContext(), "No camera app available", Toast.LENGTH_SHORT).show()
        }
    }

    private fun createImageFile(context: Context): File {
        val timeStamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(Date())
        val storageDir = context.getExternalFilesDir(Environment.DIRECTORY_PICTURES)
        return File.createTempFile("JPEG_${timeStamp}_", ".jpg", storageDir)
    }

    private fun launchCropper(uri: Uri) {
        cropImage.launch(
            CropImageContractOptions(
                uri,
                CropImageOptions().apply {
                    guidelines = CropImageView.Guidelines.ON
                    cropShape = CropImageView.CropShape.RECTANGLE
                    fixAspectRatio = true
                    aspectRatioX = 1
                    aspectRatioY = 1
                    showCropOverlay = true
                    activityTitle = "Crop Image"
                    outputCompressFormat = Bitmap.CompressFormat.PNG
                    outputRequestSizeOptions = CropImageView.RequestSizeOptions.RESIZE_EXACT
                    outputRequestWidth = 800
                    outputRequestHeight = 800

                    cropMenuCropButtonTitle = "Crop"
                    activityMenuIconColor = Color.WHITE
                    toolbarColor = Color.BLACK
                    toolbarBackButtonColor = Color.WHITE
                }
            )
        )
    }
    // Location
    private fun getLocation(){
        when {
            !isLocationEnabled() -> {
                startActivity(Intent(Settings.ACTION_LOCATION_SOURCE_SETTINGS))
            }
            !LocationPermissionHelper.hasAccessFinePermission(requireContext()) -> {
                LocationPermissionHelper.requestFineLocationPermission(this)
            }
            else -> {
                fetchCurrentLocation()
            }
        }
    }
    private fun fetchCurrentLocation() {
        if (ActivityCompat.checkSelfPermission(
                requireContext(),
                android.Manifest.permission.ACCESS_FINE_LOCATION
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            LocationPermissionHelper.requestFineLocationPermission(this@ValidatorViewDetailFragment)
            return
        }

        fusedLocationClient.lastLocation
            .addOnSuccessListener { location ->
                if (location != null) {
                    latitude = location.latitude
                    longitude = location.longitude
                }
            }
            .addOnFailureListener {
                Toast.makeText(requireContext(), "Failed to get location", Toast.LENGTH_SHORT)
                    .show()
            }
    }

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)

        if (requestCode == LocationPermissionHelper.BASIC_PERMISSION_REQUESTCODE) {
            if (grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                fetchCurrentLocation()
            } else {

            }
        }
    }

    private fun isLocationEnabled(): Boolean {
        val locationManager =
            requireContext().getSystemService(Context.LOCATION_SERVICE) as LocationManager
        return locationManager.isProviderEnabled(LocationManager.GPS_PROVIDER) || locationManager.isProviderEnabled(
            LocationManager.NETWORK_PROVIDER
        )
    }
}