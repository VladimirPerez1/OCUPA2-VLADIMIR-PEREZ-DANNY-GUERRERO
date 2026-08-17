package edu.itla.ocupa2

import android.app.Application
import edu.itla.ocupa2.data.remote.RetrofitClient

class Ocupa2App : Application() {
    override fun onCreate() {
        super.onCreate()
        RetrofitClient.init(this)
    }
}