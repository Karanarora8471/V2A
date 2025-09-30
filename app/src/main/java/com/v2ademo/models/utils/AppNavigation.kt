package com.v2ademo.models.utils

import androidx.fragment.app.Fragment

interface AppNavigation {
    fun replaceFragment (fragment:Fragment,addToStack:Boolean)
}