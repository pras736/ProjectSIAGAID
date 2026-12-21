package com.example.project_prasetio

import android.content.Context
import android.content.res.Configuration
import androidx.appcompat.app.AppCompatActivity

open class BaseActivity : AppCompatActivity() {

    override fun attachBaseContext(newBase: Context) {
        val scale = SharedPrefManager(newBase).getTextSizeScale()
        val config = Configuration(newBase.resources.configuration).apply {
            fontScale = scale
        }
        super.attachBaseContext(newBase.createConfigurationContext(config))
    }
}
