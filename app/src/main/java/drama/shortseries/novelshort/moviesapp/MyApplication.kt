package drama.shortseries.novelshort.moviesapp

import android.app.Application
import android.content.Context
import android.util.Log
import com.bytedance.sdk.shortplay.api.PSSDK
import dagger.hilt.android.HiltAndroidApp
import java.io.File
import java.io.FileOutputStream
@HiltAndroidApp
class MyApplication : Application() {

    companion object {
        var instance: MyApplication? = null


    }

    override fun onCreate() {
        super.onCreate()



        instance = this


        val builder = PSSDK.Config.Builder()
            .appId("215000090")
            .vodAppId("996863")
            .securityKey("23700e0b4e68f9faa34ff20eef0f1ed6")
//            .licenseAssertPath(licensePath)
            .licenseAssertPath("short_drama.lic")

        PSSDK.init(this, builder.build(), object : PSSDK.PSSDKInitListener {
            override fun onInitFinished(success: Boolean, errorInfo: PSSDK.ErrorInfo?) {
                Log.d("PSSDK", "Init finished: success=$success, error=$errorInfo")
            }
        })
        PSSDK.setEligibleAudience(true)  // or false
    }



}