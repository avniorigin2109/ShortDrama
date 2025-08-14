package drama.shortseries.novelshort.moviesapp.fragment

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout.HORIZONTAL
import android.widget.Toast
import androidx.fragment.app.viewModels
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.bytedance.sdk.shortplay.api.ShortPlay
import com.google.android.material.tabs.TabLayout
import dagger.hilt.android.AndroidEntryPoint
import drama.shortseries.novelshort.moviesapp.activity.RecentActivity
import drama.shortseries.novelshort.moviesapp.activity.PopularActivity
import drama.shortseries.novelshort.moviesapp.activity.VideoPlayerActivity
import drama.shortseries.novelshort.moviesapp.DramaViewModel
import drama.shortseries.novelshort.moviesapp.activity.SearchDramaActivity
import drama.shortseries.novelshort.moviesapp.adapter.BannerAdapter
import drama.shortseries.novelshort.moviesapp.adapter.DramaAdapter
import drama.shortseries.novelshort.moviesapp.adapter.HomeDramaAdapter
import drama.shortseries.novelshort.moviesapp.adapter.HomePopulerAdapter
import drama.shortseries.novelshort.moviesapp.adapter.PopulerDramaAdapter
import drama.shortseries.novelshort.moviesapp.databinding.FragmentHomeBinding
import kotlin.collections.forEach
import kotlin.compareTo
import kotlin.getValue

@AndroidEntryPoint
class HomeFragment : Fragment() {
    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!
    private val viewModel: DramaViewModel by viewModels()
    private lateinit var dramaAdapter: HomeDramaAdapter
    private lateinit var populerDramaAdapter: HomePopulerAdapter

    private var isLoading = false
    private var currentPage = 1
    private val pageSize = 50
    private var currentCategoryId: Long? = null

    private val pageMap = mutableMapOf<Long, Int>()
    private val hasMoreMap = mutableMapOf<Long, Boolean>()

    private var autoScrollHandler: Handler? = null
    private var autoScrollRunnable: Runnable? = null

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentHomeBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        dramaAdapter = HomeDramaAdapter { selectedShortPlay ->
            openPlayerScreen(selectedShortPlay)
        }
        binding.revData.layoutManager = GridLayoutManager(requireContext(), 2)
        binding.revData.adapter = dramaAdapter

        setupScrollListener()

        binding.progressBar.visibility = View.GONE
        viewModel.fetchDramas(currentPage, pageSize)

        viewModel.dramaList.observe(viewLifecycleOwner) { dramas ->
            val categories = dramas.flatMap { it.categories }
                .distinctBy { it.id }
                .sortedBy { it.name }

            setupTabs(categories)

            if (categories.isNotEmpty()) {
                val firstCategoryId = categories[0].id
                selectCategory(firstCategoryId)
            }
        }

        viewModel.error.observe(viewLifecycleOwner) { errMsg ->
            Toast.makeText(requireContext(), "Error: $errMsg", Toast.LENGTH_SHORT).show()
            isLoading = false
        }

        binding.tabLayoutCategories.addOnTabSelectedListener(object :
            TabLayout.OnTabSelectedListener {
            override fun onTabSelected(tab: TabLayout.Tab) {
                val categoryId = tab.tag as? Long ?: return
                selectCategory(categoryId)
            }

            override fun onTabUnselected(tab: TabLayout.Tab) {}
            override fun onTabReselected(tab: TabLayout.Tab) {}
        })


        viewModel.recentDramas.observe(viewLifecycleOwner) { dramas ->
            if (dramas.isNotEmpty()) {
                val bannerList = dramas.shuffled().take(6) // Pick random 6
                val adapter = BannerAdapter(
                    onItemClick = { drama ->
                        val intent = Intent(requireActivity(), VideoPlayerActivity::class.java)
                        intent.putExtra("shortPlay", drama)
                        startActivity(intent)

                    },
                    items = bannerList
                )
                binding.bannerViewPager.adapter = adapter
                binding.dotsIndicator.attachTo(binding.bannerViewPager)
                startAutoScroll(bannerList.size)
            }
        }

        // Initial fetchRecent
        dramaAdapter = HomeDramaAdapter { selectedShortPlay ->
            openPlayerScreen(selectedShortPlay)
        }
        binding.revRecentData.apply {
            layoutManager = LinearLayoutManager(requireActivity())
            adapter = dramaAdapter

        }

        viewModel.recentDramas.observe(viewLifecycleOwner) { dramas ->
            dramaAdapter.setData(dramas)
        }

        viewModel.isLoading.observe(viewLifecycleOwner) {
            isLoading = it
            binding.progressBar.visibility = if (it) View.VISIBLE else View.GONE
        }

        viewModel.error.observe(viewLifecycleOwner) { errorMsg ->
            Toast.makeText(requireActivity(), errorMsg, Toast.LENGTH_SHORT).show()
        }


        viewModel.fetchRecentDramas()

        // Initial Popular
        viewModel.dramaList.observe(viewLifecycleOwner) { dramas ->
            if (currentPage == 1) populerDramaAdapter.setData(dramas)
            else populerDramaAdapter.appendData(dramas)
        }

        viewModel.isLoading.observe(viewLifecycleOwner) { loading ->
            binding.progressBar.visibility = if (loading) View.VISIBLE else View.GONE
            isLoading = loading
        }

        viewModel.error.observe(viewLifecycleOwner) { errorMsg ->
            Toast.makeText(requireActivity(), errorMsg, Toast.LENGTH_SHORT).show()
        }



        loadMore()
        setupRecyclerView()


        binding.TvSeeall.setOnClickListener {
            startActivity(Intent(requireContext(), RecentActivity::class.java))

        }
        binding.TvSeeallpoplar.setOnClickListener {
            startActivity(Intent(requireContext(), PopularActivity::class.java))

        }

        binding.relSearch.setOnClickListener {
            startActivity(Intent(requireContext(), SearchDramaActivity::class.java))
        }

    }


    fun loadMore() {
        viewModel.fetchPopularDramas(currentPage + 1, pageSize)

    }


    fun setupRecyclerView() {

        populerDramaAdapter = HomePopulerAdapter { selectedShortPlay ->
            openPlayerScreen(selectedShortPlay)
        }

//        dramaAdapter = PopulerDramaAdapter()
        binding.revPopularData.layoutManager = LinearLayoutManager(requireActivity(), 0, false)
        binding.revPopularData.adapter = populerDramaAdapter


    }

    private fun startAutoScroll(itemCount: Int) {
        autoScrollHandler = Handler(Looper.getMainLooper())
        autoScrollRunnable = object : Runnable {
            override fun run() {
                val current = binding.bannerViewPager.currentItem
                val next = (current + 1) % itemCount
                binding.bannerViewPager.setCurrentItem(next, true)
                autoScrollHandler?.postDelayed(this, 5000) // 5 seconds
            }
        }
        autoScrollHandler?.postDelayed(autoScrollRunnable!!, 5000)
    }

    private fun openPlayerScreen(shortPlay: ShortPlay) {
        val intent = Intent(requireActivity(), VideoPlayerActivity::class.java)
        intent.putExtra("shortPlay", shortPlay)  // pass ShortPlay object
        startActivity(intent)
    }

    private fun setupTabs(categories: List<ShortPlay.ShortPlayCategory>) {
        binding.tabLayoutCategories.removeAllTabs()
        categories.forEach { category ->
            val tab = binding.tabLayoutCategories.newTab().setText(category.name)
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

        Log.d("aaaaaaaaaaaaa", "loadPage: " + page)

        // Optionally show a progress bar here if needed
        binding.progressBar.visibility = View.VISIBLE

        viewModel.fetchDramasByCategory(categoryId, page, 10) { result ->
            requireActivity().runOnUiThread {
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
                    Toast.makeText(
                        requireActivity(),
                        "Failed to load page: ${it.message}",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
        }
    }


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


}