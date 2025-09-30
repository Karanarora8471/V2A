package com.v2ademo.models.utils

object Constants {


    const val ROLE_TYPE_USER ="USER"
    const val ROLE_TYPE_VALIDATOR ="VALIDATOR"


    const val NOT_COMPLETED ="VALIDATION_NOT_COMPLETED"
    const val VALIDATION_PROGRESS ="VALIDATION_IN_PROGRESS"
    const val VALIDATION_PENDING ="VALIDATION_PENDING"
    const val VALIDATED="VALIDATED"


    const val STATUS_BID_ACCEPTED ="ACCEPT"
    const val STATUS_BID_REJECTED ="REJECT"


    const val KYC_LINK_PENDING="KYC_LINK_PENDING"
    const val  KYC_LINK_GENERATED="KYC_LINK_GENERATED"
    const val KYC_COMPLETE="KYC_COMPLETE"
    const val VALIDATOR_APPROVAL_PENDING="VALIDATOR_APPROVAL_PENDING"
    const val KYC_REQUEST_ACCEPTED="KYC_REQUEST_ACCEPTED"
    const val KYC_REQUEST_REJECTED="KYC_REQUEST_REJECTED"


}
object ApiConstants{
     const val IMAGE_BASE_URL = "https://v2a-app.s3.ap-south-1.amazonaws.com"
}