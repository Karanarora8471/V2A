package com.v2ademo.view.userfragment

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
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.Window
import android.widget.ArrayAdapter
import android.widget.SeekBar
import android.widget.Toast
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import androidx.core.graphics.drawable.toDrawable
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import com.canhub.cropper.CropImageContract
import com.canhub.cropper.CropImageContractOptions
import com.canhub.cropper.CropImageOptions
import com.canhub.cropper.CropImageView
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices
import com.google.gson.Gson
import com.v2ademo.R
import com.v2ademo.databinding.DialogAddProductBinding
import com.v2ademo.databinding.FragmentAddProductBinding
import com.v2ademo.models.model.AddProductResponse
import com.v2ademo.models.model.OrderDetailResponse
import com.v2ademo.models.model.Product
import com.v2ademo.models.model.SelectCategoryData
import com.v2ademo.models.model.SelectCategoryResponse
import com.v2ademo.models.model.UploadFileResponse
import com.v2ademo.models.utils.LocationPermissionHelper
import com.v2ademo.models.utils.SharedPrefManager
import com.v2ademo.view.activity.UserActivity
import com.v2ademo.view.useradapter.AddProductAdapter
import com.v2ademo.viewModel.AuthViewModel
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.asRequestBody
import okhttp3.RequestBody.Companion.toRequestBody
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale


class AddProductFragment : Fragment() {
    private var binding: FragmentAddProductBinding? = null
    private var imageAdapter: AddProductAdapter? = null
    private var productList: ArrayList<Product> = arrayListOf()
    private var photoFile: File? = null
    private var photoUri: Uri? = null
    private lateinit var dialog: Dialog
    private var addProductViewModel: AuthViewModel? = null
    private var isFromEdit: Boolean = false
    private val categoryList = arrayListOf<String>()
    private val categoryFullList = arrayListOf<SelectCategoryData>()
    private lateinit var cropImage: ActivityResultLauncher<CropImageContractOptions>
    private lateinit var fusedLocationClient: FusedLocationProviderClient
    private var profileImagePath: String? = null
    private var latitude: Double? = null
    private var longitude: Double? = null
    var bidDurationProgress: String? = null


    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        binding = FragmentAddProductBinding.inflate(layoutInflater)
        return binding?.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        (activity as UserActivity).setBottomBarVisibility(false)
        fusedLocationClient = LocationServices.getFusedLocationProviderClient(requireContext())
        addProductViewModel = ViewModelProvider(this)[AuthViewModel::class.java]
        isFromEdit = arguments?.getBoolean("isEdit", false) ?: false
        getLocation()
        initMediaLaunchers()
        getEditDetailApi()

        if (isFromEdit) {
            binding?.tvAddProduct?.setText("Edit Product")
            binding?.tvUpload?.setText("Edit and list your product for buyers to explore.")
            binding?.btnSubmit?.setText("Save")
            binding?.imgDropdownIcon?.visibility =View.GONE
           // binding?.btnAddImages?.visibility =View.GONE

        } else {
            binding?.tvAddProduct?.setText("Add Product")
            binding?.tvUpload?.setText("Upload and list your product for buyers to explore.")
            binding?.btnSubmit?.setText("Submit")
        }
        clickListeners()
        setAdapter()
        val adapter =
            ArrayAdapter(
                requireContext(),
                R.layout.item_simple_layout,
                categoryList
            )
        binding?.edtProductCategory?.setAdapter(adapter)
        addProductViewModel?.loadSelectCategory()
        editDetailsObserver(isFromEdit)
        apiObserver(!isFromEdit)

    }

    private fun getEditDetailApi() {
        if (isFromEdit) {
            val orderId = arguments?.getString("id", "") ?: ""
            addProductViewModel?.loadEditDetailsData(orderId)
        }
    }

    private fun editDetailsObserver(shouldEditObserve: Boolean) {
        if (shouldEditObserve) {
            addProductViewModel?.editDetailData?.observe(viewLifecycleOwner) { result ->
                Log.e("EdiDetail", result.body().toString())
                if (result.isSuccessful) {
                    val response = result.body()
                    response?.let { responseInternal ->
                        try {
                            val responseData =
                                Gson().fromJson(responseInternal, OrderDetailResponse::class.java)
                            binding?.edtProductCategory?.setText(responseData.data.order.product.category.name)
                            binding?.edtProductName?.setText(responseData.data.order.name)
                            binding?.edtProductDescription?.setText(responseData.data.order.description)
                            binding?.edtSetPrice?.setText(responseData.data.order.price.toString())
                            binding?.tvTrickleIndicator?.text =
                                responseData.data.order.bidDurationDays.toString()
                            val image = responseData.data.order.product.images
                            Log.d("ImageDebug", "RawImages: $image")

//                            val images = responseData.data.order.product.images.filterNotNull()
//
//
//
//                            val productListConverted = images.mapNotNull { imageUrl ->
//                                val uri = Uri.parse(imageUrl)
//                                photoFile?.let { Product(uri, it) }
//                            }
//
//                            productList.addAll(productListConverted)


                            // productList.addAll(responseData.data.order.product.images)

                        } catch (e: Exception) {
                            print(e.message)
                        }

                    }
                } else {
                    val errorResponse = "Error"
                    Log.e("EdiDetail", errorResponse)
                }
            }

        }
    }
    //                            val baseUrl = ApiConstants.IMAGE_BASE_URL
//                            val imagePaths = responseData.data.order.product.images.filterIsInstance<String>()
//
//                            val products = imagePaths.map { imagePath ->
//                                val fullUrl = baseUrl + imagePath
//                                Product(fullUrl)
//                            }
//
//                            productList.clear()
//                            productList.addAll(products)
//                            imageAdapter?.notifyDataSetChanged()
    private fun callAddProductApi() {
        val addProductData = HashMap<String, Any>().apply {
            put("categoryId", SharedPrefManager.getCategoryId().toString())
            put("name", binding?.edtProductName?.text.toString())
            put("description", binding?.edtProductDescription?.text.toString())
            put("price", binding?.edtSetPrice?.text.toString())
            put("latitude", latitude.toString())
            put("longitude", longitude.toString())
            put("bidDurationDays", 10)
        }
        addProductViewModel?.loadAddProductData(addProductData)
    }

//    private fun callEditProductApi() {
//        val addProductData = HashMap<String, Any>().apply {
//            put("orderId",  SharedPrefManager.getOrderId().toString())
//            put("categoryId", SharedPrefManager.getCategoryId().toString())
//            put("name", binding?.edtProductName?.text.toString())
//            put("description", binding?.edtProductDescription?.text.toString())
//            put("price", binding?.edtSetPrice?.text.toString())
//            put("excludedImagePath", )
//            put("files",)
//        }
//        addProductViewModel?.loadEditProductData(addProductData)
//    }
//    addProductViewModel?.editProductData?.observe(viewLifecycleOwner) { result ->
//        Log.e("EditProduct", result.body().toString())
//        if (result.isSuccessful) {
//            val response = result.body()
//            response?.let { responseInternal ->
//                try {
//
//                } catch (e: Exception) {
//                    print(e.message)
//                }
//
//            }
//        } else {
//            val errorResponse = "Error"
//            Log.e("AddProduct", errorResponse)
//        }
//    }

    private fun getLocation() {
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
            LocationPermissionHelper.requestFineLocationPermission(this@AddProductFragment)
            return
        }

        fusedLocationClient.lastLocation
            .addOnSuccessListener { location ->
                if (location != null) {
                    latitude = location.latitude
                    longitude = location.longitude

                    if (latitude != null && longitude != null) {
                        val geocoder = Geocoder(requireContext(), Locale.getDefault())
                        val addresses = geocoder.getFromLocation(latitude!!, longitude!!, 1)
                        if (!addresses.isNullOrEmpty()) {
                            val address = addresses[0].getAddressLine(0)
                            binding?.edtLocation?.setText(address)
                        } else {
                            binding?.edtLocation?.setText("Address Not Found")
                        }
                    }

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
        addProductViewModel?.loadProductImagesMain(productIdBody, imageUploads, uploadByBody)
    }


    private fun apiObserver(shouldObserve: Boolean) {
        if (shouldObserve) {
            addProductViewModel?.selectCategoryData?.observe(viewLifecycleOwner) { result ->
                Log.e("SelectCategory", result.body().toString())
                if (result.isSuccessful) {
                    val response = result.body()
                    response?.let { responseInternal ->
                        try {
                            val responseData =
                                Gson().fromJson(
                                    responseInternal,
                                    SelectCategoryResponse::class.java
                                )
                            categoryFullList.clear()
                            categoryFullList.addAll(responseData.data)

                            categoryList.clear()
                            categoryList.addAll(responseData.data.map { it.name })

                        } catch (e: Exception) {
                            print(e.message)
                        }

                    }
                } else {
                    val errorResponse = "Error"
                    Log.e("SelectCategory", errorResponse)
                }
            }
            addProductViewModel?.addProductData?.observe(viewLifecycleOwner) { result ->
                Log.e("AddProduct", result.body().toString())
                if (result.isSuccessful) {
                    val response = result.body()
                    response?.let { responseInternal ->
                        try {
                            val responseData =
                                Gson().fromJson(responseInternal, AddProductResponse::class.java)
                            uploadProductImages(
                                productId = responseData.data._id,
                                productList.map { it.imageFile },
                                "abc"
                            )
                            showResetPasswordDialog()
                        } catch (e: Exception) {
                            print(e.message)
                        }

                    }
                } else {
                    val errorResponse = "Error"
                    Log.e("AddProduct", errorResponse)
                }
            }
            addProductViewModel?.uploadProductData?.observe(viewLifecycleOwner) { result ->
                Log.e("UploadProduct", result.body().toString())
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
                        } catch (e: Exception) {
                            print(e.message)
                        }

                    }
                } else {
                    val errorResponse = "Error"
                    Log.e("UploadProduct", errorResponse)
                }
            }
        }
    }

    private fun clickListeners() {
        binding?.btnSubmit?.setOnClickListener {
            if (isFromEdit) {
                binding?.btnSubmit?.setOnClickListener() {
                    // callEditProductApi()
                    Toast.makeText(requireContext(), "Product Edit Successfully", Toast.LENGTH_LONG)
                        .show()
                    (activity as UserActivity).replaceFragment(HomeFragment(), false)
                }
            } else {
                binding?.btnSubmit?.setOnClickListener() {
                    callAddProductApi()

                }
            }
        }

        binding?.edtProductCategory?.threshold = 0
        val icon = binding?.imgDropdownIcon
        val dropdown = binding?.edtProductCategory

        dropdown?.setOnClickListener {
            dropdown.showDropDown()
            icon?.animate()?.rotation(180f)?.setDuration(200)?.start()
        }
        dropdown?.setOnDismissListener {
            icon?.animate()?.rotation(0f)?.setDuration(200)?.start()
        }

        dropdown?.setOnItemClickListener { _, _, position, _ ->
            val selectedCategory = categoryFullList[position]
            var selected_Id = selectedCategory._id
            SharedPrefManager.saveCategoryId(selected_Id)
            val user = SharedPrefManager.getCategoryId()
            Log.e("CategoryId", SharedPrefManager.getCategoryId() ?: "")

            icon?.animate()?.rotation(0f)?.setDuration(200)?.start()
        }

        binding?.ivBack?.setOnClickListener() {
            activity?.onBackPressed()
        }
        binding?.btnAddImages?.setOnClickListener() {
            handleCameraPermission()
        }

        //sekkbar code
        binding?.seekbar?.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(seekBar: SeekBar, progress: Int, fromUser: Boolean) {
                binding?.tvTrickleIndicator?.text = "$progress "
                bidDurationProgress = progress.toString()


                seekBar.post {
                    val seekBarWidth = seekBar.width - seekBar.paddingLeft - seekBar.paddingRight
                    val progressRatio = progress.toFloat() / seekBar.max
                    val thumbPosX = seekBar.paddingLeft + (seekBarWidth * progressRatio).toInt()
                    val indicatorWidth = binding?.tvTrickleIndicator?.width
                    if (indicatorWidth != null) {
                        binding?.tvTrickleIndicator?.translationX = thumbPosX - indicatorWidth / 2f
                    }
                }
            }

            override fun onStartTrackingTouch(seekBar: SeekBar) {}
            override fun onStopTrackingTouch(seekBar: SeekBar) {}
        })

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
                file?.let { Product(croppedImageUri, it) }?.let { productList.add(it) }
                imageAdapter?.notifyDataSetChanged()

                Toast.makeText(requireContext(), "Image Cropped & Uploaded", Toast.LENGTH_SHORT)
                    .show()
            }
        }
    }

    fun copyUriToFile(context: Context, uri: Uri): File? {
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


    private fun showResetPasswordDialog() {
        val dialogBinding = DialogAddProductBinding.inflate(layoutInflater)
        dialog = Dialog(requireActivity())
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE)
        dialog.setCancelable(false)
        dialog.setContentView(dialogBinding.root)
        dialog.window!!.setBackgroundDrawable(Color.TRANSPARENT.toDrawable())

        dialogBinding.dialogCross.setOnClickListener {
            dialog.dismiss()
        }
        dialogBinding.dialogOkButton.setOnClickListener {
            dialog.dismiss()
            (activity as UserActivity).replaceFragment(HomeFragment(), false)
        }
        dialog.show()
    }

    fun setAdapter() {
        imageAdapter = AddProductAdapter(requireContext(), productList) { product ->
            productList.remove(product)
            imageAdapter?.notifyDataSetChanged()
        }
        binding?.rvProductImages?.adapter = imageAdapter
    }

}