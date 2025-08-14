package drama.shortseries.novelshort.moviesapp.activity

import android.content.Intent
import android.os.Handler
import android.os.Looper
import android.util.Log
import android.view.View
import android.widget.Toast
import androidx.activity.viewModels
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.aichat.chabot.aiassistant.activity.Base_Act
import com.bytedance.sdk.shortplay.api.ShortPlay
import com.google.android.material.tabs.TabLayout
import dagger.hilt.android.AndroidEntryPoint
import drama.shortseries.novelshort.moviesapp.DramaViewModel
import drama.shortseries.novelshort.moviesapp.R
import drama.shortseries.novelshort.moviesapp.adapter.BannerAdapter
import drama.shortseries.novelshort.moviesapp.adapter.DramaAdapter
import drama.shortseries.novelshort.moviesapp.databinding.ActivityMainBinding
import drama.shortseries.novelshort.moviesapp.fragment.ForYouFragment
import drama.shortseries.novelshort.moviesapp.fragment.HomeFragment
import drama.shortseries.novelshort.moviesapp.fragment.LibraryFragment
import drama.shortseries.novelshort.moviesapp.fragment.SettingFragment

@AndroidEntryPoint
class MainActivity : Base_Act<ActivityMainBinding>() {

    private val viewModel: DramaViewModel by viewModels()
    private lateinit var tabLayout: TabLayout
    private var isLoading = false

    private lateinit var dramaAdapter: DramaAdapter
    private var currentPage = 1
    private val pageSize = 50
    private var currentCategoryId: Long? = null

    // Track pagination state per category id
    private val pageMap = mutableMapOf<Long, Int>()      // categoryId -> currentPage
    private val hasMoreMap = mutableMapOf<Long, Boolean>() // categoryId -> hasMore





    override fun initView() {

        loadFragment(HomeFragment())

        // Bottom navigation click listener
        binding.bottomNavigationView.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_home -> loadFragment(HomeFragment())
                R.id.nav_for_you -> loadFragment(ForYouFragment())
                R.id.nav_library -> loadFragment(LibraryFragment())
                R.id.nav_setting -> loadFragment(SettingFragment())
            }
            true
        }
        binding.btnPopuler.setOnClickListener {

            var intent = Intent(this, PopularActivity::class.java)
            startActivity(intent)
        }

        binding.btnRecent.setOnClickListener {

            var intent = Intent(this, RecentActivity::class.java)
            startActivity(intent)
        }

//        PSSDK.requestPopularDrama(1, 2, object : PSSDK.FeedListResultListener {
//            override fun onFail(errorInfo: PSSDK.ErrorInfo) {
//                // Handle failure here
//                Log.e("PSSDK", "Failed to load popular dramas: ${errorInfo.msg}")
//            }
//
//            override fun onSuccess(result: PSSDK.FeedListLoadResult<ShortPlay>) {
//                val popularDramas: List<ShortPlay> = result.dataList ?: emptyList()
//                Log.d("PSSDK", "Popular Drama : ${popularDramas.size}")
//                // Use popularDramas list here
//                popularDramas.forEachIndexed { index, drama ->
//                    Log.d("PSSDK", "Popular Drama #$index: ${drama.title}")
//                }
//            }
//        })


//        dramaAdapter = DramaAdapter()
//        binding.revData.layoutManager = LinearLayoutManager(this)
//        binding.revData.adapter = dramaAdapter
//
//        setupScrollListener()
//
//        // Show progress bar on load
//        binding.progressBar.visibility = View.GONE
//        viewModel.fetchDramas(currentPage, pageSize)


//        viewModel.dramaList.observe(this) { dramas ->
//            val categories = dramas.flatMap { it.categories }
//                .distinctBy { it.id }
//                .sortedBy { it.name }
//
//            setupTabs(categories)
//
//            // Load first category data
//            if (categories.isNotEmpty()) {
//                val firstCategoryId = categories[0].id
//                selectCategory(firstCategoryId)
//            }
//
//            binding.tabLayoutCategories.addOnTabSelectedListener(object : TabLayout.OnTabSelectedListener {
//                override fun onTabSelected(tab: TabLayout.Tab) {
//                    val categoryId = tab.tag as? Long ?: return
//                    selectCategory(categoryId)
//                }
//
//                override fun onTabUnselected(tab: TabLayout.Tab) {}
//                override fun onTabReselected(tab: TabLayout.Tab) {}
//            })
//        }
//
//
//        viewModel.error.observe(this) { errMsg ->
//            Toast.makeText(this, "Error: $errMsg", Toast.LENGTH_SHORT).show()
//            isLoading = false
//        }
//
//        binding.tabLayoutCategories.addOnTabSelectedListener(object : TabLayout.OnTabSelectedListener {
//            override fun onTabSelected(tab: TabLayout.Tab) {
//                val categoryId = tab.tag as? Long ?: return
//                selectCategory(categoryId)
//            }
//
//            override fun onTabUnselected(tab: TabLayout.Tab) {}
//            override fun onTabReselected(tab: TabLayout.Tab) {}
//        })
//

    }



    private fun loadFragment(fragment: Fragment) {
        supportFragmentManager.beginTransaction()
            .replace(binding.fragmentContainer.id, fragment)
            .commit()
    }

    private fun setupTabs(categories: List<ShortPlay.ShortPlayCategory>) {
        binding.tabLayoutCategories.removeAllTabs()
        categories.forEach { category ->
            val tab =  binding.tabLayoutCategories.newTab().setText(category.name)
            tab.tag = category.id
            binding.tabLayoutCategories.addTab(tab)
        }
    }
    private fun selectCategory(categoryId: Long) {
        currentCategoryId = categoryId
        dramaAdapter.clearData()
        pageMap[categoryId] = 1
        hasMoreMap[categoryId] = true

        loadPage(categoryId, 1)
    }


    private fun loadPage(categoryId: Long, page: Int) {
        if (isLoading) return
        isLoading = true

        Log.d("aaaaaaaaaaaaa", "loadPage: "+page)

        // Optionally show a progress bar here if needed
        binding.progressBar.visibility = View.VISIBLE

        viewModel.fetchDramasByCategory(categoryId, page, 10) { result ->
            runOnUiThread {
                isLoading = false
                binding.progressBar.visibility = View.GONE

                result.onSuccess { feedListData ->
                    if (page == 1) {
                        // For first page, replace all data
                        dramaAdapter.setData(feedListData.dramas)
                    } else {
                        // Append data on further pages
                        dramaAdapter.appendData(feedListData.dramas)
                    }

                    hasMoreMap[categoryId] = feedListData.hasMore
                    pageMap[categoryId] = page
                }.onFailure {
                    Toast.makeText(this, "Failed to load page: ${it.message}", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }
//    private fun loadPage(categoryId: Long, page: Int) {
//        if (isLoading) return
//        isLoading = true
//
//        // Show loading UI here if needed
//
//        viewModel.fetchDramasByCategory(categoryId, page, 10) { result ->
//            runOnUiThread {
//                isLoading = false
//
//                result.onSuccess { feedListData ->
//                    // Append data
//                    dramaAdapter.appendData(feedListData.dramas)
//
//                    hasMoreMap[categoryId] = feedListData.hasMore
//                    pageMap[categoryId] = page
//                }.onFailure {
//                    Toast.makeText(this, "Failed to load page: ${it.message}", Toast.LENGTH_SHORT).show()
//                }
//            }
//        }
//    }

    private fun setupScrollListener() {
        binding.revData.addOnScrollListener(object : RecyclerView.OnScrollListener() {
            override fun onScrolled(rv: RecyclerView, dx: Int, dy: Int) {
                super.onScrolled(rv, dx, dy)
                if (dy <= 0) return // only scroll down

                val layoutManager = rv.layoutManager as LinearLayoutManager
                val visibleItemCount = layoutManager.childCount
                val totalItemCount = layoutManager.itemCount
                val firstVisibleItemPosition = layoutManager.findFirstVisibleItemPosition()

                val categoryId = currentCategoryId ?: return
                val hasMore = hasMoreMap[categoryId] ?: false
                val currentPage = pageMap[categoryId] ?: 1

                if (!isLoading && hasMore) {
                    if ((visibleItemCount + firstVisibleItemPosition) >= totalItemCount - 2 &&
                        firstVisibleItemPosition >= 0
                    ) {
                        loadPage(categoryId, currentPage + 1)
                    }
                }
            }
        })
    }
    private fun loadDramasByCategory(dramas: List<ShortPlay>, categoryId: Long) {
        val filteredDramas = dramas.filter { drama ->
            drama.categories.any { it.id == categoryId }
        }
        dramaAdapter.setData(filteredDramas)
        isLoading = false
    }
    override fun getViewBinding(): ActivityMainBinding {
       return ActivityMainBinding.inflate(layoutInflater)
    }
}