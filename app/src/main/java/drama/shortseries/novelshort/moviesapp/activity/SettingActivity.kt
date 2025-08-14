package drama.shortseries.novelshort.moviesapp.activity

import com.aichat.chabot.aiassistant.activity.Base_Act
import drama.shortseries.novelshort.moviesapp.databinding.ActivitySettingBinding

class SettingActivity : Base_Act<ActivitySettingBinding>() {


    override fun initView() {
    }

    override fun getViewBinding(): ActivitySettingBinding {
        return ActivitySettingBinding.inflate(layoutInflater)
    }
}