package com.v2ademo.view.activity

import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.constraintlayout.motion.widget.MotionLayout
import com.v2ademo.R
import com.v2ademo.databinding.ActivityMain2Binding

class MainActivity2() : AppCompatActivity() {
    private var binding:ActivityMain2Binding?=null
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding =ActivityMain2Binding.inflate(layoutInflater)
        setContentView(binding?.root)
        val motionLayout = findViewById<MotionLayout>(R.id.motionLayout)
        motionLayout.transitionToStart()

    }
}