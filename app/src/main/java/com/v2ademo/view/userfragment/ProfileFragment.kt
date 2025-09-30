package com.v2ademo.view.userfragment

import android.app.Dialog
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Color
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Environment
import android.provider.MediaStore
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.Window
import android.widget.Toast
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import androidx.core.graphics.drawable.toDrawable
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import com.google.gson.Gson
import com.v2ademo.BuildConfig
import com.v2ademo.R
import com.v2ademo.databinding.DialogDeleteAcoountBinding
import com.v2ademo.databinding.DialogLogoutBinding
import com.v2ademo.databinding.EditDialogPermissionBinding
import com.v2ademo.databinding.FragmentProfileBinding
import com.v2ademo.models.model.BankData
import com.v2ademo.models.model.BankDetailResponse
import com.v2ademo.models.utils.SharedPrefManager
import com.v2ademo.view.activity.AuthActivity
import com.v2ademo.view.activity.UserActivity
import com.v2ademo.view.useradapter.ProfileAdapter
import com.v2ademo.viewModel.AuthViewModel
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale


class ProfileFragment : Fragment() {
    private lateinit var binding: FragmentProfileBinding
    private val profileList = ArrayList<com.v2ademo.models.model.Profile>()
    private lateinit var adapter: ProfileAdapter
    private lateinit var dialog: Dialog
    private lateinit var galleryLauncher: ActivityResultLauncher<String>
    private var bankDetailViewModel: AuthViewModel? = null
    private var photoFile: File? = null
    private var photoUri: Uri? = null
    private var bankDetailData: BankData? = null

    override fun onStart() {
        super.onStart()
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        binding = FragmentProfileBinding.inflate(layoutInflater)
        return binding.root

    }


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Register the launcher here — before the Fragment is "created"
        galleryLauncher =
            registerForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
                try {
                    uri?.let {
                        binding.ivProfileIcon.setImageURI(it)
                        // sharedPreferences.edit().putString("profile_image_uri", it.toString()).apply()
                    }
                } catch (e: Exception) {
                    e.printStackTrace()
                }
            }
    }

    private  fun initUi() {
        binding.apply {
            tvAppVersion.text = String.format(this@ProfileFragment.getString(R.string.App_Version),BuildConfig.VERSION_NAME)
           tvUserName.text=SharedPrefManager.getFullName()
           // tvMemberDate.text=SharedPrefManager.getCreatedDate()
        }
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        (activity as UserActivity).setBottomBarVisibility(true)
        bankDetailViewModel = ViewModelProvider(this)[AuthViewModel::class.java]
        bankDetailViewModel?.loadBankDetail()
        (activity as UserActivity).setBottomSelection(this)
        initUi()
        setAdapter()
        clickListener()
        apiObserver()
    }

    private fun populateData() {
        profileList.clear()
        profileList.add(
            com.v2ademo.models.model.Profile(
                R.drawable.profile_icon,
                "Profile Info",
                com.v2ademo.models.model.SettingOption.PROFILE.action
            )
        )
        profileList.add(
            com.v2ademo.models.model.Profile(
                R.drawable.bid_icon,
                "My Bids",
                com.v2ademo.models.model.SettingOption.MY_BID.action
            )
        )
        profileList.add(
            com.v2ademo.models.model.Profile(
                R.drawable.inventory_icon,
                "My Inventory",
                com.v2ademo.models.model.SettingOption.MY_INVENTORY.action
            )
        )
        profileList.add(
            com.v2ademo.models.model.Profile(
                R.drawable.history_icon,
                "My Order History",
                com.v2ademo.models.model.SettingOption.MY_ORDER_HISTORY.action
            )
        )
        profileList.add(
            com.v2ademo.models.model.Profile(
                R.drawable.enquiry_icon,
                "My Enquiries",
                com.v2ademo.models.model.SettingOption.ENQUIRY.action
            )
        )
        profileList.add(
            com.v2ademo.models.model.Profile(
                R.drawable.bank_detail_icon,
                "Bank Details",
                com.v2ademo.models.model.SettingOption.BANK_DETAILS.action
            )
        )
        profileList.add(
            com.v2ademo.models.model.Profile(
                R.drawable.transaction_icon,
                "Transactions",
                com.v2ademo.models.model.SettingOption.TRANSACTION.action
            )
        )
        profileList.add(
            com.v2ademo.models.model.Profile(
                R.drawable.help_support_icon,
                "Help & Support",
                com.v2ademo.models.model.SettingOption.HELP_SUPPORT.action
            )
        )

        profileList.add(
            com.v2ademo.models.model.Profile(
                R.drawable.transaction_icon,
                "Terms & Conditions",
                com.v2ademo.models.model.SettingOption.TERMS_CONDITION.action
            )
        )
        profileList.add(
            com.v2ademo.models.model.Profile(
                R.drawable.delete_accout_icon,
                "Delete Account",
                com.v2ademo.models.model.SettingOption.DELETE_ACCOUNT.action
            )
        )
        profileList.add(
            com.v2ademo.models.model.Profile(
                R.drawable.logout_icon,
                "Logout",
                com.v2ademo.models.model.SettingOption.LOGOUT.action
            )
        )
    }

    private fun apiObserver() {
        bankDetailViewModel?.bankDetailData?.observe(viewLifecycleOwner) { result ->
            Log.e("BankDetail", result.body().toString())
            if (result.isSuccessful) {
                val response = result.body()
                response?.let { responseInternal ->
                    try {
                        val responseData =
                            Gson().fromJson(responseInternal, BankDetailResponse::class.java)
                        bankDetailData = responseData.data
                        SharedPrefManager.saveBeneficiaryName(responseData.data.bank_account.name)
                        SharedPrefManager.saveIfscCode(responseData.data.bank_account.ifsc)
                        SharedPrefManager.saveAccountNumber(responseData.data.bank_account.account_number)


                    } catch (e: Exception) {
                        print(e.message)
                    }

                }
            } else {
                val errorResponse = "Error"
                Log.e("BankDetail", errorResponse)
            }
        }
    }

    private fun clickListener() {

        binding.ivProfileEdit.setOnClickListener {
            // handleCameraPermission()
            showResetPasswordDialog()
        }
    }

    private fun setAdapter() {
        populateData()
        adapter = ProfileAdapter(requireContext(), profileList) { action ->
            when (action) {
                com.v2ademo.models.model.SettingOption.PROFILE.action -> {
                    (activity as UserActivity).replaceFragment(ProfileInfoFragment(), true)
                    //  Toast.makeText(requireContext(), action, Toast.LENGTH_SHORT).show()
                }

                com.v2ademo.models.model.SettingOption.MY_BID.action -> {
                    (activity as UserActivity).replaceFragment(MyBidFragment(), true)
                }

                com.v2ademo.models.model.SettingOption.MY_INVENTORY.action -> {
                    Toast.makeText(requireContext(), action, Toast.LENGTH_SHORT).show()
                    (activity as UserActivity).replaceFragment(
                        com.v2ademo.view.userfragment.InventoryFragment(),
                        true
                    )

                }

                com.v2ademo.models.model.SettingOption.MY_ORDER_HISTORY.action -> {
                    (activity as UserActivity).replaceFragment(OrderHistoryFragment(), true)

                }

                com.v2ademo.models.model.SettingOption.BANK_DETAILS.action -> {
                    if (bankDetailData == null) {
                        (activity as UserActivity).replaceFragment(EmptyBankDetailFragment(), true)

                    } else {
                        (activity as UserActivity).replaceFragment(BankDetailFragment(), true)

                    }


                }

                com.v2ademo.models.model.SettingOption.TRANSACTION.action -> {
                    (activity as UserActivity).replaceFragment(TransactionFragment(), true)

                }

                com.v2ademo.models.model.SettingOption.HELP_SUPPORT.action -> {
                    (activity as UserActivity).replaceFragment(HelpScreenFragment(), true)

                }

                com.v2ademo.models.model.SettingOption.TERMS_CONDITION.action -> {
                    (activity as UserActivity).replaceFragment(TermsConditionFragment(), true)

                }

                com.v2ademo.models.model.SettingOption.DELETE_ACCOUNT.action -> {
                    showDeleteDialog()
                }


                com.v2ademo.models.model.SettingOption.LOGOUT.action -> {
                    showLogoutDialog()
                }

                com.v2ademo.models.model.SettingOption.ENQUIRY.action -> {
                    (activity as UserActivity).replaceFragment(MyEnquiryFragment(), true)

                }

                else -> {
                    Toast.makeText(requireContext(), action, Toast.LENGTH_SHORT).show()
                }
            }
        }
        binding.rvProfile.adapter = adapter


    }

    private fun showResetPasswordDialog() {
        val dialogBinding = EditDialogPermissionBinding.inflate(layoutInflater)
        dialog = Dialog(requireActivity())
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE)
        dialog.setCancelable(false)
        dialog.setContentView(dialogBinding.root)
        dialog.window!!.setBackgroundDrawable(Color.TRANSPARENT.toDrawable())


        dialogBinding.dialogCross.setOnClickListener {
            dialog.dismiss()
        }

        dialogBinding.btnOpenCamera.setOnClickListener {
            dialog.dismiss()
            handleCameraPermission()

        }
        dialogBinding.btnOpenGallery.setOnClickListener {
            dialog.dismiss()
            //checkAndRequestGalleryPermission()
            galleryLauncher.launch("image/*")


        }


        dialog.show()

    }

    private fun showLogoutDialog() {
        val dialogBinding = DialogLogoutBinding.inflate(layoutInflater)
        dialog = Dialog(requireActivity())
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE)
        dialog.setCancelable(false)
        dialog.setContentView(dialogBinding.root)
        dialog.window!!.setBackgroundDrawable(Color.TRANSPARENT.toDrawable())


        dialogBinding.dialogCross.setOnClickListener {
            dialog.dismiss()
        }

        dialogBinding.dialogYesButton.setOnClickListener {
            dialog.dismiss()
            com.v2ademo.models.utils.SharedPrefManager.setUserLoggedInStatus(false)
            startActivity(Intent(requireActivity(),AuthActivity::class.java))
            (activity as UserActivity).finish()
        }
        dialogBinding.dialogNoButton.setOnClickListener {
            dialog.dismiss()


        }

        dialog.show()

    }

    private fun showDeleteDialog() {
        val dialogBinding = DialogDeleteAcoountBinding.inflate(layoutInflater)
        dialog = Dialog(requireActivity())
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE)
        dialog.setCancelable(false)
        dialog.setContentView(dialogBinding.root)
        dialog.window!!.setBackgroundDrawable(Color.TRANSPARENT.toDrawable())


        dialogBinding.dialogCross.setOnClickListener {
            dialog.dismiss()
        }

        dialogBinding.dialogYesButton.setOnClickListener {
            dialog.dismiss()
            (activity as UserActivity).clearBackStack()
            (activity as UserActivity).replaceFragment(LoginFragment(), false)


        }
        dialogBinding.dialogNoButton.setOnClickListener {
            dialog.dismiss()

        }


        dialog.show()

    }

    // 1: Camera Permission Request Launcher
    private val cameraPermissionRequestLauncher: ActivityResultLauncher<String> =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { isGranted: Boolean ->
            if (isGranted) {
                // Permission granted: proceed with opening the camera
                startDefaultCamera()
            } else {
                // Permission denied: inform the user to enable it through settings
                Toast.makeText(
                    requireContext(),
                    "Go to settings and enable camera permission to use this feature",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }

    // 2: Camera Intent Launcher
    private val takePictureLauncher: ActivityResultLauncher<Intent> =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
            Log.d(result.toString(), "hello")
            binding.ivProfileIcon.setImageURI(photoUri)
            Toast.makeText(requireContext(), "Photo updated successfully", Toast.LENGTH_SHORT)
                .show()
        }

    fun handleCameraPermission() {
        when {
            ContextCompat.checkSelfPermission(
                requireContext(),
                android.Manifest.permission.CAMERA
            ) == PackageManager.PERMISSION_GRANTED -> {
                // Permission is already granted: start the camera
                startDefaultCamera()
            }

            else -> {
                cameraPermissionRequestLauncher.launch(android.Manifest.permission.CAMERA)
            }
        }
    }

    private fun startDefaultCamera() {
        photoFile = createImageFile(requireActivity())
        photoUri = FileProvider.getUriForFile(
            requireActivity(),
            "${requireContext().packageName}.fileprovider",
            photoFile!!
        )
        context?.let { ctx ->  // use 'let' to safely access non-null context
            Intent(MediaStore.ACTION_IMAGE_CAPTURE).also { takePictureIntent ->
                takePictureIntent.resolveActivity(ctx.packageManager)?.also {
                    // Camera app is available: launch it
                    takePictureIntent.putExtra(MediaStore.EXTRA_OUTPUT, photoUri)
                    takePictureLauncher.launch(takePictureIntent)
                } ?: run {
                    // No camera app available: inform the user
                    Toast.makeText(ctx, "No camera app available", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }


    // gallery
    private val requestPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted: Boolean ->
        if (isGranted) {
            // Permission granted — now access the gallery or media
        } else {
            // Show a message: permission denied
        }
    }

    private fun checkAndRequestGalleryPermission() {
        val permission = when {
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU -> {
                android.Manifest.permission.READ_MEDIA_IMAGES
            }

            else -> {
                android.Manifest.permission.READ_EXTERNAL_STORAGE
            }
        }

        if (ContextCompat.checkSelfPermission(
                requireContext(),
                permission
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            requestPermissionLauncher.launch(permission)
        } else {
            // Permission already granted — access media
        }
    }

    private fun createImageFile(context: Context): File {
        val timeStamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(Date())
        val storageDir = context.getExternalFilesDir(Environment.DIRECTORY_PICTURES)
        return File.createTempFile("JPEG_${timeStamp}_", ".jpg", storageDir)
    }

}