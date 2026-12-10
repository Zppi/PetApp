package com.example.api

import android.app.Application
import com.example.api.di.AppContainer

class PetApp: Application(){
    lateinit var container: AppContainer
    override fun onCreate(){
        super.onCreate()
        container = AppContainer(this)
    }
}