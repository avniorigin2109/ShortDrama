package drama.shortseries.novelshort.moviesapp.activity

import android.content.Intent
import android.util.Log
import android.view.View
import android.widget.Toast
import androidx.activity.viewModels
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.aichat.chabot.aiassistant.activity.Base_Act
import com.bytedance.sdk.shortplay.api.ShortPlay
import dagger.hilt.android.AndroidEntryPoint
import drama.shortseries.novelshort.moviesapp.DramaViewModel
import drama.shortseries.novelshort.moviesapp.adapter.DramaAdapter
import drama.shortseries.novelshort.moviesapp.databinding.ActivityRecentBinding
@AndroidEntryPoint
class RecentActivity : Base_Act<ActivityRecentBinding>() {
    private val viewModel: DramaViewModel by viewModels()
    private lateinit var dramaAdapter: DramaAdapter
    private var isLoading = false

    override fun initView() {
        dramaAdapter = DramaAdapter { selectedShortPlay ->
            openPlayerScreen(selectedShortPlay)
        }
        binding.revRecentData.apply {
            layoutManager = LinearLayoutManager(this@RecentActivity)
            adapter = dramaAdapter
            addOnScrollListener(object : RecyclerView.OnScrollListener() {
                override fun onScrolled(rv: RecyclerView, dx: Int, dy: Int) {
                    super.onScrolled(rv, dx, dy)
                    if (dy <= 0) return

                    val lm = rv.layoutManager as LinearLayoutManager
                    val visibleCount = lm.childCount
                    val totalCount = lm.itemCount
                    val firstVisible = lm.findFirstVisibleItemPosition()

                    if (!isLoading && (visibleCount + firstVisible) >= totalCount - 2 && firstVisible >= 0) {

                        Log.d("video_player", "loadNextPage: ")
                        viewModel.loadNextPage()
                    }
                }
            })
        }

        viewModel.recentDramas.observe(this) { dramas ->
            dramaAdapter.setData(dramas)
        }

        viewModel.isLoading.observe(this) {
            isLoading = it
            binding.progressBar.visibility = if (it) View.VISIBLE else View.GONE
        }

        viewModel.error.observe(this) { errorMsg ->
            Toast.makeText(this, errorMsg, Toast.LENGTH_SHORT).show()
        }

        // Initial fetch
        viewModel.fetchRecentDramas()

    }

    private fun openPlayerScreen(shortPlay: ShortPlay) {
        val intent = Intent(this, VideoPlayerActivity::class.java)
        intent.putExtra("shortPlay", shortPlay)  // pass ShortPlay object
        startActivity(intent)
    }

    override fun getViewBinding(): ActivityRecentBinding {
       return ActivityRecentBinding.inflate(layoutInflater)
    }
}