package drama.shortseries.novelshort.moviesapp.activity

import android.graphics.Color
import android.util.Log
import android.view.View
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import com.aichat.chabot.aiassistant.activity.Base_Act
import com.bytedance.sdk.shortplay.api.PSSDK
import com.bytedance.sdk.shortplay.api.ShortPlay
import com.ss.ttvideoengine.Resolution
import dagger.hilt.android.AndroidEntryPoint
import drama.shortseries.novelshort.moviesapp.DramaViewModel
import drama.shortseries.novelshort.moviesapp.R
import drama.shortseries.novelshort.moviesapp.databinding.ActivityVideoPlayerBinding
import kotlin.collections.emptyList
import kotlin.getValue
@AndroidEntryPoint
class VideoPlayerActivity : Base_Act<ActivityVideoPlayerBinding>() {
    private var detailFragment: Fragment? = null
    val TAG = "video_player"
    private val viewModel: DramaViewModel by viewModels()
    override fun initView() {
        val shortPlay: ShortPlay? = intent.getParcelableExtra("shortPlay")
        shortPlay?.let {
            setupPlayer(it)
            viewModel.loadEpisodes(it)
        } ?: run {
            Toast.makeText(this, "No video data found", Toast.LENGTH_SHORT).show()
            finish()
        }
        val episodes = shortPlay?.episodes?.size
        Log.d(TAG, "Episode index=$episodes")


        viewModel.episodes.observe(this) { list ->

            Log.d(TAG, "Episode list =${list.size}")
//            episodeAdapter.submitList(list)
        }
//        viewModel.episodes.observe(this) { episodes ->
//
//            Log.d(TAG, "Episode =$episodes")
//            // Update RecyclerView / UI
//            shortPlay?.let {
//                viewModel.loadEpisodes(it)
//
//            } ?: run {
//                Toast.makeText(this, "No video data found", Toast.LENGTH_SHORT).show()
//                finish()
//            }
//        }
    }

    override fun getViewBinding(): ActivityVideoPlayerBinding {
        return ActivityVideoPlayerBinding.inflate(layoutInflater)
    }


        fun setupPlayer(shortPlay: ShortPlay) {
            Log.d(TAG, "shortPlay 1111"+shortPlay)
            val builder = PSSDK.DetailPageConfig.Builder()
                .displayTextColor(PSSDK.DetailPageConfig.TEXT_POS_TOP_TITLE, Color.RED) // top title text color
                .displayTextSize(PSSDK.DetailPageConfig.TEXT_POS_TOP_TITLE, 24) // top title text size
                .displayTextFont(PSSDK.DetailPageConfig.TEXT_POS_TOP_TITLE, null) // top title font (null default)
                .displayTextVisibility(PSSDK.DetailPageConfig.TEXT_POS_BOTTOM_TITLE, true) // hide bottom title
                .displayTextVisibility(PSSDK.DetailPageConfig.TEXT_POS_BOTTOM_DESC, true) // hide bottom description
                .hideLeftTopCloseAndTitle(true, null) // hide left top close button and title
                .enableImmersiveMode(10000) // enter immersive mode after 10 seconds no operation
                .playSingleItem(false) // play only one episode at a time
                .startPlayIndex(1) // start from episode index 10
                .progressBarMarginToBottom(10) // progress bar bottom margin (dp)
                .enableAutoPlayNext(true)
                .displayProgressBar(true)

            detailFragment =   PSSDK.createDetailFragment(shortPlay, builder.build(), object :
                PSSDK.ShortPlayDetailPageListener {
                override fun onProgressChange(
                    p0: ShortPlay?,
                    p1: Int,
                    p2: Int,
                    p3: Int
                ) {
                    Log.d(TAG, "onProgressChange shortPlay=")
                }

                override fun onPlayFailed(errorInfo: PSSDK.ErrorInfo?): Boolean {
                    Log.d(TAG, "onPlayFailed called: errorInfo=$errorInfo")
                    if (errorInfo?.code == PSSDK.ErrorInfo.ERROR_CODE_CURRENT_COUNTRY_NOT_SUPPORT) {
                        AlertDialog.Builder(this@VideoPlayerActivity)
                            .setMessage("You can't play the drama in current country or region")
                            .create()
                            .show()
                        return true
                    }
                    return false
                }

                override fun onShortPlayPlayed(shortPlay: ShortPlay?, index: Int) {
                    Log.d(TAG, "onShortPlayPlayed called: shortPlay=$shortPlay, index=$index")
                }

                override fun onItemSelected(
                    p0: Int,
                    p1: PSSDK.ShortPlayDetailPageListener.ItemType?,
                    p2: Int
                ) {
                    Log.d(TAG, "onItemSelected shortPlay=")
                }



                override fun onVideoPlayStateChanged(shortPlay: ShortPlay?, index: Int, playbackState: Int) {
                    Log.d(TAG, "onVideoPlayStateChanged: shortPlay=$shortPlay, index=$index, playbackState=$playbackState")
                }

                override fun onVideoPlayCompleted(shortPlay: ShortPlay?, index: Int) {
                    Log.d(TAG, "onVideoPlayCompleted: shortPlay=$shortPlay, index=$index")
                }

                override fun onEnterImmersiveMode() {
                    Log.d(TAG, "onEnterImmersiveMode called")
                }

                override fun onExitImmersiveMode() {
                    Log.d(TAG, "onExitImmersiveMode called")
                }

                override fun isNeedBlock(shortPlay: ShortPlay?, index: Int): Boolean {
                    Log.d(TAG, "isNeedBlock called: shortPlay=$shortPlay, index=$index")
                    return false
                }

                override fun showAdIfNeed(shortPlay: ShortPlay?, index: Int, listener: PSSDK.ShortPlayBlockResultListener?) {
                    Log.d(TAG, "showAdIfNeed called: shortPlay=$shortPlay, index=$index, listener=$listener")
                    // Implement ad logic here if needed
                }

                override fun onVideoInfoFetched(
                    shortPlay: ShortPlay?,
                    index: Int,
                    videoPlayInfo: PSSDK.VideoPlayInfo?
                ) {
                    val resolutions: Array<Resolution>? = videoPlayInfo?.supportResolutions
                    Log.d(TAG, "onVideoInfoFetched called: resolutions=$resolutions")
                }

                override fun onObtainPlayerControlViews(): List<View>? {
                    Log.d(TAG, "onObtainPlayerControlViews   ")
                    return null
                }


            })

            detailFragment?.let {
                supportFragmentManager.beginTransaction()
                    .replace(R.id.fl_container, it)
                    .commitNow()
            }

        }

}