package com.v2ademo.view.validatorFragment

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
import androidx.fragment.app.Fragment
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
import com.v2ademo.BuildConfig
import com.v2ademo.R
import com.v2ademo.databinding.DialogDeleteAcoountBinding
import com.v2ademo.databinding.DialogLogoutBinding
import com.v2ademo.databinding.EditDialogPermissionBinding
import com.v2ademo.databinding.FragmentValidatorProfileBinding
import com.v2ademo.models.model.Profile
import com.v2ademo.models.model.ValidatorProfileSettingOption
import com.v2ademo.models.utils.SharedPrefManager
import com.v2ademo.view.activity.AuthActivity
import com.v2ademo.view.activity.UserActivity
import com.v2ademo.view.activity.ValidatorActivity
import com.v2ademo.view.useradapter.ProfileAdapter
import com.v2ademo.view.userfragment.LoginFragment
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale


class ValidatorProfileFragment : Fragment() {
   private var binding:FragmentValidatorProfileBinding?=null
    private val profileList = ArrayList<com.v2ademo.models.model.Profile>()
    private lateinit var profileAdapter: ProfileAdapter
    private lateinit var galleryLauncher: ActivityResultLauncher<String>
    private var photoFile: File? = null
    private var photoUri: Uri? = null
    private lateinit var dialog: Dialog


    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        binding=FragmentValidatorProfileBinding.inflate(layoutInflater)
        return binding?.root
    }
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)


        galleryLauncher =
            registerForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
                try {
                    uri?.let {
                        binding?.ivProfileIcon?.setImageURI(it)

                    }
                } catch (e: Exception) {
                    e.printStackTrace()
                }
            }
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        (activity as ValidatorActivity).setBottomSelection(this)
        (activity as ValidatorActivity).setBottomBarVisibility(true)
        initUi()
        setValidatorProfileAdapter()
        clickListener()
    }
    private fun clickListener() {

        binding?.ivProfileEdit?.setOnClickListener {
            // handleCameraPermission()
            showResetPasswordDialog()
        }
    }
    private  fun initUi() {
        binding?.apply {
            tvAppVersion.text = String.format(this@ValidatorProfileFragment.getString(R.string.App_Version),
                BuildConfig.VERSION_NAME)

            tvUserName.text=SharedPrefManager.getFullName()


        }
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
            SharedPrefManager.setUserLoggedInStatus(false)
            (activity as ValidatorActivity).setBottomBarVisibility(false)
            startActivity(Intent(requireContext(),AuthActivity::class.java))
            (activity as ValidatorActivity).finish()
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


        }
        dialogBinding.dialogNoButton.setOnClickListener {
            dialog.dismiss()

        }


        dialog.show()

    }
     private fun setValidatorProfileAdapter(){
         populateData()
         profileAdapter = ProfileAdapter(requireContext(),profileList){
             action->
             when(action){
                 ValidatorProfileSettingOption.PROFILE.action->{
                     (activity as ValidatorActivity).replaceFragment(ValidatorProfileInfoFragment(),true)
                 }
                 ValidatorProfileSettingOption.VALIDATOR_WORKSPACE.action->{
                     (activity as ValidatorActivity).replaceFragment(ValidatorWorkspaceFragment(),true)
                 }
                 ValidatorProfileSettingOption.BANK_DETAILS.action->{
                     (activity as ValidatorActivity).replaceFragment(ValidatorBankDetailFragment(),true)
                 }
                 ValidatorProfileSettingOption.TRANSACTION.action->{
                     (activity as ValidatorActivity).replaceFragment(ValidatorTransactionFragment(),true)
                 }
                 ValidatorProfileSettingOption.HELP_SUPPORT.action->{
                     (activity as ValidatorActivity).replaceFragment(ValidatorHelpScreenFragment(),true)
                 }
                 ValidatorProfileSettingOption.RATE_APP.action->{
                     Toast.makeText(requireContext(), action, Toast.LENGTH_SHORT).show()
                 }
                 ValidatorProfileSettingOption.TERMS_CONDITION.action->{
                     (activity as ValidatorActivity).replaceFragment(WebViewFragment(),true)
                 }
                 ValidatorProfileSettingOption.DELETE_ACCOUNT.action->{
                     showDeleteDialog()
                 }
                 ValidatorProfileSettingOption.LOGOUT.action->{
                     showLogoutDialog()
                 }
             }
         }
            binding?.rvProfileValidator?.adapter=profileAdapter
     }
    private  fun populateData(){
        profileList.clear()
        profileList.add(Profile(R.drawable.profile_icon,"Personal Info",ValidatorProfileSettingOption.PROFILE.action))
        profileList.add(Profile(R.drawable.profile_icon,"Validator Workspace",ValidatorProfileSettingOption.VALIDATOR_WORKSPACE.action))
        profileList.add(Profile(R.drawable.bank_detail_icon,"Bank Details",ValidatorProfileSettingOption.BANK_DETAILS.action))
        profileList.add(Profile(R.drawable.transaction_icon,"Transactions",ValidatorProfileSettingOption.TRANSACTION.action))
        profileList.add(Profile(R.drawable.profile_icon,"Help & Support ",ValidatorProfileSettingOption.HELP_SUPPORT.action))
        profileList.add(Profile(R.drawable.rate_app_icon,"Rate the App",ValidatorProfileSettingOption.RATE_APP.action))
        profileList.add(Profile(R.drawable.transaction_icon,"Terms & Conditions",ValidatorProfileSettingOption.TERMS_CONDITION.action))
        profileList.add(Profile(R.drawable.delete_accout_icon,"Delete Account",ValidatorProfileSettingOption.DELETE_ACCOUNT.action))
        profileList.add(Profile(R.drawable.logout_icon,"Logout",ValidatorProfileSettingOption.LOGOUT.action))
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
            binding?.ivProfileIcon?.setImageURI(photoUri)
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