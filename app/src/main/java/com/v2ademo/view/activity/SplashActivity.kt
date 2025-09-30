package com.v2ademo.view.activity

import android.content.Intent
import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import com.v2ademo.R

class SplashActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_splash)
        android.os.Handler().postDelayed({

            val i = Intent(this,
                AuthActivity::class.java
            )
            startActivity(i)

            finish()
        }, 1000)
    }
}