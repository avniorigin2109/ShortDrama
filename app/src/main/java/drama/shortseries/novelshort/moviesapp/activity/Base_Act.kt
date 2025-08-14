package com.aichat.chabot.aiassistant.activity

import android.content.Context
import android.content.res.Configuration
import android.os.Bundle
import android.view.ContextThemeWrapper
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.os.LocaleListCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.viewbinding.ViewBinding
import drama.shortseries.novelshort.moviesapp.MyApplication

import java.util.*

abstract class Base_Act<VB : ViewBinding> : AppCompatActivity() {
    lateinit var binding:VB

    companion object {
         var dLocale: Locale? = null
    }

    init {
//        val defaultLanguage: String = MyApplication.prefManager!!.defaultLanguage
//        dLocale=Locale(defaultLanguage)
//        updateLanguage(MyApplication.instance!!)

    }




    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = getViewBinding()
        setContentView(binding.root)
        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        initView()

    }



    abstract fun initView()
    abstract fun getViewBinding():VB

}