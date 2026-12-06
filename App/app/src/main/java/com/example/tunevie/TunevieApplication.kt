package com.example.tunevie

import android.app.Application
import com.example.tunevie.service.AppContainer

class TunevieApplication : Application()
{
    lateinit var container: AppContainer

    override fun onCreate() {

        super.onCreate()

        container = AppContainer(this)
    }
}