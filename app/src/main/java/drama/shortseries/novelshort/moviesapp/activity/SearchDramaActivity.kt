package drama.shortseries.novelshort.moviesapp.activity

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.View
import android.view.inputmethod.EditorInfo
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.widget.addTextChangedListener
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.aichat.chabot.aiassistant.activity.Base_Act
import com.bytedance.sdk.shortplay.api.PSSDK
import com.bytedance.sdk.shortplay.api.ShortPlay
import dagger.hilt.android.AndroidEntryPoint
import drama.shortseries.novelshort.moviesapp.DramaViewModel
import drama.shortseries.novelshort.moviesapp.FeedListData
import drama.shortseries.novelshort.moviesapp.R
import drama.shortseries.novelshort.moviesapp.adapter.DramaAdapter
import drama.shortseries.novelshort.moviesapp.adapter.PopulerDramaAdapter
import drama.shortseries.novelshort.moviesapp.databinding.ActivitySearchDramaBinding
import kotlin.getValue
@AndroidEntryPoint
class SearchDramaActivity : Base_Act<ActivitySearchDramaBinding>() {
    private val viewModel: DramaViewModel by viewModels()
    private lateinit var dramaAdapter: DramaAdapter

    private var isLoading = false
    override fun initView() {
        binding.IvBack.setOnClickListener {

            onBackPressedDispatcher.onBackPressed()
        }

        dramaAdapter = DramaAdapter { selectedShortPlay ->
            openPlayerScreen(selectedShortPlay)
        }


        binding.etSearch.addTextChangedListener { text ->

            val keyword = text.toString()
            viewModel.loadInitialData(keyword)
        }
        binding.etSearch.requestFocus()


        viewModel.searchdramas.observe(this) { dramas ->

            dramaAdapter.setData(dramas)
        }

        viewModel.isLoading.observe(this) {
            isLoading = it
            binding.progressBar.visibility = if (it) View.VISIBLE else View.GONE
        }

        viewModel.error.observe(this) { errorMsg ->
            Toast.makeText(this, errorMsg, Toast.LENGTH_SHORT).show()
        }


        viewModel.loadInitialData()
        setupRecyclerView()

    }
    fun setupRecyclerView() {

        dramaAdapter = DramaAdapter { selectedShortPlay ->
            openPlayerScreen(selectedShortPlay)
        }

        binding.revsearchData.layoutManager = LinearLayoutManager(this)
        binding.revsearchData.adapter = dramaAdapter

        binding.revsearchData.addOnScrollListener(object : RecyclerView.OnScrollListener() {
            override fun onScrolled(rv: RecyclerView, dx: Int, dy: Int) {
                super.onScrolled(rv, dx, dy)
                val layoutManager = binding.revsearchData.layoutManager as LinearLayoutManager
                if (layoutManager.findLastCompletelyVisibleItemPosition() == dramaAdapter.itemCount - 1) {
                    viewModel.loadMoreData()
                }
            }
        })
    }




    override fun getViewBinding(): ActivitySearchDramaBinding {
        return ActivitySearchDramaBinding.inflate(layoutInflater)
    }


    private fun openPlayerScreen(shortPlay: ShortPlay) {
        val intent = Intent(this, VideoPlayerActivity::class.java)
        intent.putExtra("shortPlay", shortPlay)  // pass ShortPlay object
        startActivity(intent)
    }


    override fun onBackPressed() {
        super.onBackPressed()
    }
}