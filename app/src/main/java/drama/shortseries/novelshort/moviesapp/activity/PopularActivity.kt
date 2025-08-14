package drama.shortseries.novelshort.moviesapp.activity

import android.content.Intent
import android.os.Handler
import android.os.Looper
import android.util.Log
import android.view.View
import android.widget.Toast
import androidx.activity.viewModels
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import androidx.viewpager2.widget.CompositePageTransformer
import androidx.viewpager2.widget.MarginPageTransformer
import androidx.viewpager2.widget.ViewPager2
import com.aichat.chabot.aiassistant.activity.Base_Act
import com.bytedance.sdk.shortplay.api.PSSDK
import com.bytedance.sdk.shortplay.api.ShortPlay
import dagger.hilt.android.AndroidEntryPoint
import drama.shortseries.novelshort.moviesapp.DramaViewModel
import drama.shortseries.novelshort.moviesapp.R
import drama.shortseries.novelshort.moviesapp.adapter.PopulerDramaAdapter
import drama.shortseries.novelshort.moviesapp.adapter.ViewPagerAdapter
import drama.shortseries.novelshort.moviesapp.databinding.ActivityPopularBinding
import kotlin.math.abs

@AndroidEntryPoint
class PopularActivity : Base_Act<ActivityPopularBinding>() {
    private var currentPage = 1
    private val pageSize = 10
    private var isLoading = false
    private var hasMore = true
    private lateinit var dramaAdapter: PopulerDramaAdapter
    private val viewModel: DramaViewModel by viewModels()



    private lateinit var handler : Handler
    private lateinit var imageList:ArrayList<Int>
    private lateinit var adapter: ViewPagerAdapter

    override fun initView() {

        viewModel.dramaList.observe(this) { dramas ->

            Log.d("aaaaaaaaaaaa", "currentPage: "+currentPage)
            if (currentPage == 1) {
                // First load: Reset both adapters
                setupUI(dramas)
            } else {
                // Pagination: Append only to RecyclerView
                dramaAdapter.appendData(dramas.subList(3, dramas.size))
            }
        }

        viewModel.isLoading.observe(this) { loading ->
            binding.progressBar.visibility = if (loading) View.VISIBLE else View.GONE
            isLoading = loading
        }

        viewModel.error.observe(this) { errorMsg ->
            Toast.makeText(this, errorMsg, Toast.LENGTH_SHORT).show()
        }
        handler = Handler(Looper.myLooper()!!)


        loadMore()
        setupRecyclerView()
    }

    fun setupUI(dramas: List<ShortPlay>) {
        // Split data: First 3 for ViewPager2, rest for RecyclerView
        val viewPagerItems = if (dramas.size >= 3) dramas.subList(0, 3) else dramas
        val recyclerItems = if (dramas.size > 3) dramas.subList(3, dramas.size) else emptyList()


        Log.d("aaaaaaaaaaaa", "viewPagerItems: "+viewPagerItems)

        // Set up ViewPager2 with first 3 items
        setupViewPager(viewPagerItems)

        // Set up RecyclerView with remaining items
        setupRecyclerView(recyclerItems)
    }
    private fun setupViewPager(items: List<ShortPlay>) {
        adapter = ViewPagerAdapter(items) { selectedShortPlay ->
            openPlayerScreen(selectedShortPlay)
        }
        Log.d("aaaaaaaaaaaa", "adapter: "+adapter)
      binding.viewPager2.adapter = adapter
        binding.viewPager2.offscreenPageLimit = 3
        binding.viewPager2.clipToPadding = false
        binding.viewPager2.clipChildren = false
        binding.viewPager2.currentItem = 1
        binding.viewPager2.getChildAt(0).overScrollMode = RecyclerView.OVER_SCROLL_NEVER

        setUpTransformer() // Apply transformations (if needed)


//        binding.viewPager2.registerOnPageChangeCallback(object : ViewPager2.OnPageChangeCallback(){
//            override fun onPageSelected(position: Int) {
//                super.onPageSelected(position)
//                handler.removeCallbacks(runnable)
//                handler.postDelayed(runnable , 2000)
//            }
//        })
    }

    private val runnable = Runnable {
        binding.viewPager2.currentItem =  binding.viewPager2.currentItem + 1
    }

    private fun setUpTransformer(){
        val transformer = CompositePageTransformer()
        transformer.addTransformer(MarginPageTransformer(40))
        transformer.addTransformer { page, position ->
            val r = 1 - abs(position)
            page.scaleY = 0.85f + r * 0.14f
        }

        binding.viewPager2.setPageTransformer(transformer)
    }
    fun loadMore() {
        if (!isLoading && hasMore) {
            viewModel.fetchPopularDramas(currentPage + 1, pageSize)
            currentPage += 0
        }
    }
    fun loadPopularDramas(page: Int) {
        if (isLoading) return
        isLoading = true

        // Show progress bar on UI thread
        runOnUiThread {
            binding.progressBar.visibility = View.VISIBLE
        }

        PSSDK.requestPopularDrama(page, pageSize, object : PSSDK.FeedListResultListener {
            override fun onFail(errorInfo: PSSDK.ErrorInfo) {
                runOnUiThread {
                    isLoading = false
                    binding.progressBar.visibility = View.GONE
                    Toast.makeText(this@PopularActivity, "Failed: ${errorInfo.msg}", Toast.LENGTH_SHORT).show()
                }
            }

            override fun onSuccess(result: PSSDK.FeedListLoadResult<ShortPlay>) {
                runOnUiThread {
                    isLoading = false
                    binding.progressBar.visibility = View.GONE

                    val dramas = result.dataList ?: emptyList()

                    if (page == 1) {
                        dramaAdapter.setData(dramas)
                    } else {
                        dramaAdapter.appendData(dramas)
                    }

                    currentPage = page
                    hasMore = result.hasMore
                }
            }
        })
    }

    private fun setupRecyclerView(items: List<ShortPlay>) {
        dramaAdapter = PopulerDramaAdapter { selectedShortPlay ->
            openPlayerScreen(selectedShortPlay)
        }
        binding.revPopularData.layoutManager = LinearLayoutManager(this)
        binding.revPopularData.adapter = dramaAdapter
        dramaAdapter.setData(items) // Load remaining items

        // Add scroll listener for pagination (optional)
        binding.revPopularData.addOnScrollListener(object : RecyclerView.OnScrollListener() {
            override fun onScrolled(recyclerView: RecyclerView, dx: Int, dy: Int) {
                if (dy > 0 && !isLoading && hasMore) {
                    val layoutManager = recyclerView.layoutManager as LinearLayoutManager
                    if (layoutManager.findLastVisibleItemPosition() >= dramaAdapter.itemCount - 2) {
                        loadMore()
                    }
                }
            }
        })
    }
    fun setupRecyclerView() {

        dramaAdapter = PopulerDramaAdapter { selectedShortPlay ->
            openPlayerScreen(selectedShortPlay)
        }

//        dramaAdapter = PopulerDramaAdapter()
        binding.revPopularData.layoutManager = LinearLayoutManager(this)
        binding.revPopularData.adapter = dramaAdapter

        binding.revPopularData.addOnScrollListener(object : RecyclerView.OnScrollListener() {
            override fun onScrolled(rv: RecyclerView, dx: Int, dy: Int) {
                super.onScrolled(rv, dx, dy)
                if (dy <= 0) return

                val layoutManager = rv.layoutManager as LinearLayoutManager
                val visibleItemCount = layoutManager.childCount
                val totalItemCount = layoutManager.itemCount
                val firstVisibleItemPosition = layoutManager.findFirstVisibleItemPosition()

                if (!isLoading && hasMore) {
                    if ((visibleItemCount + firstVisibleItemPosition) >= totalItemCount - 2 &&
                        firstVisibleItemPosition >= 0
                    ) {
                        loadPopularDramas(currentPage + 1)
                    }
                }
            }
        })
    }


    override fun getViewBinding(): ActivityPopularBinding {
        return ActivityPopularBinding.inflate(layoutInflater)
    }


    private fun openPlayerScreen(shortPlay: ShortPlay) {
        val intent = Intent(this, VideoPlayerActivity::class.java)
        intent.putExtra("shortPlay", shortPlay)  // pass ShortPlay object
        startActivity(intent)
    }

    override fun onPause() {
        super.onPause()

        handler.removeCallbacks(runnable)
    }

    override fun onResume() {
        super.onResume()

//        handler.postDelayed(runnable , 2000)
    }

}