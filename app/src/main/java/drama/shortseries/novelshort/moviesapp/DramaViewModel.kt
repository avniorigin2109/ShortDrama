package drama.shortseries.novelshort.moviesapp

import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.bytedance.sdk.shortplay.api.EpisodeData
import com.bytedance.sdk.shortplay.api.PSSDK
import com.bytedance.sdk.shortplay.api.ShortPlay
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class DramaViewModel @Inject constructor(
    private val repository: DramaRepository
) : ViewModel() {

    private val _dramaList = MutableLiveData<List<ShortPlay>>()
    val dramaList: LiveData<List<ShortPlay>> = _dramaList

    private val _error = MutableLiveData<String>()
    val error: LiveData<String> = _error

    private val _dramas = MutableLiveData<List<ShortPlay>>()
    val dramas: LiveData<List<ShortPlay>> = _dramas


    private val _searchdramas = MutableLiveData<List<ShortPlay>>()
    val searchdramas: LiveData<List<ShortPlay>> = _searchdramas

    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> = _isLoading


    private val _tags = MutableLiveData<List<ShortPlay.ShortPlayCategory>>()
    val tags: LiveData<List<ShortPlay.ShortPlayCategory>> = _tags


    fun fetchDramas(page: Int, count: Int) {
        repository.getFeedList(page, count) { result ->
            result.onSuccess {
                _dramaList.postValue(it.dramas)
            }.onFailure {
                _error.postValue(it.message ?: "Unknown error")
            }
        }
    }

    fun fetchPopularDramas(page: Int, count: Int) {
        _isLoading.postValue(true)
        repository.getPopularDramas(page, count, object : PSSDK.FeedListResultListener {
            override fun onFail(errorInfo: PSSDK.ErrorInfo) {
                _isLoading.postValue(false)
                _error.postValue(errorInfo.msg)
            }

            override fun onSuccess(result: PSSDK.FeedListLoadResult<ShortPlay>) {
                _isLoading.postValue(false)
                val dramas = result.dataList ?: emptyList()
                _dramaList.postValue(dramas)
            }
        })
    }
    fun fetchDramasByCategory(categoryId: Long, page: Int, count: Int, callback: (Result<FeedListData>) -> Unit) {
        repository.getFeedListByCategory(categoryId, page, count, callback)
    }

    private val _recentDramas = MutableLiveData<List<ShortPlay>>()
    val recentDramas: LiveData<List<ShortPlay>> = _recentDramas



    private var currentPage = 1
    private var currentPagesearch = 1
    private val pageSize = 10
    private var hasMore = true


    private val _bannerDramas = MutableLiveData<List<ShortPlay>>()
    val bannerDramas: LiveData<List<ShortPlay>> = _bannerDramas

    fun fetchRecentDramas(page: Int = 1) {
        if (_isLoading.value == true) return

        _isLoading.value = true
        repository.getRecentDramas(page, pageSize) { result ->
            _isLoading.postValue(false)
            result.onSuccess { feedListData ->
                val allDramas = feedListData.dramas
                if (page == 1) {
                    _recentDramas.postValue(feedListData.dramas)
                } else {
                    // Append data on next pages
                    val currentList = _recentDramas.value ?: emptyList()
                    _recentDramas.postValue(currentList + feedListData.dramas)
                }

                if (page == 1 && allDramas.isNotEmpty()) {
                    val randomBanner = allDramas.shuffled().take((4..6).random())
                    _bannerDramas.postValue(randomBanner)
                }
                hasMore = feedListData.hasMore
                currentPage = page
            }.onFailure {
                _error.postValue(it.message ?: "Unknown error")
            }
        }
    }


    private var currentKeyword: String? = null
    fun loadInitialData(keyword: String? = null) {
        currentPage = 1
        hasMore = true

        currentKeyword = keyword?.takeIf { it.isNotBlank() }
        // 🔑 Clear list when new search starts
        _searchdramas.postValue(emptyList())
        fetchData()
    }

    fun loadMoreData() {
        if (_isLoading.value == true || !hasMore) return
        currentPage++
        fetchData()
    }

    private fun fetchData() {
        _isLoading.postValue(true)

        if (currentKeyword.isNullOrBlank()) {

            repository.getFeedList(currentPage, pageSize) { result ->
                result.onSuccess {
                    _searchdramas.postValue(it.dramas)
                }.onFailure {
                    _error.postValue(it.message ?: "Unknown error")
                }
            }

        }


        val keywordToSend = currentKeyword ?: "" // Send empty if null

        if(keywordToSend.isEmpty()){
            repository.getFeedList(currentPage, pageSize) { result ->
                handlePageResult(result, currentPage)
            }
        }

        repository.getSearchDramas(keywordToSend, true, currentPage, pageSize,
            object : PSSDK.FeedListResultListener {
                override fun onFail(errorInfo: PSSDK.ErrorInfo) {
                    Log.d("DramaVM", "Error: ${errorInfo.msg}")
                    _isLoading.postValue(false)
                }

                override fun onSuccess(result: PSSDK.FeedListLoadResult<ShortPlay>) {
                    _isLoading.postValue(false)

                    val newData = result.dataList ?: emptyList()
                    if (newData.size < pageSize) hasMore = false

                    val currentList = _searchdramas.value ?: emptyList()
                    _searchdramas.postValue(currentList + newData)
                }
            })
    }
    fun resetAndLoad(keyword: String) {
        currentPage = 0
        hasMore = true
        _searchdramas.postValue(emptyList())
        loadMoreData(keyword)
    }
    fun loadMoreData(keyword: String) {
        if (isLoading.value == true || !hasMore) return // ✅ check value
        _isLoading.postValue(true)

        val nextPage = currentPage + 1

        val loadFunction: (Int) -> Unit = { page ->
            if (keyword.isEmpty()) {
                repository.getFeedList(page, pageSize) { result ->
                    handlePageResult(result, page)
                }
            } else {
                repository.getSearchDramas(keyword, true, page, pageSize,
                    object : PSSDK.FeedListResultListener {
                        override fun onFail(errorInfo: PSSDK.ErrorInfo) {
                            _isLoading.postValue(false)
                        }

                        override fun onSuccess(result: PSSDK.FeedListLoadResult<ShortPlay>) {
                            handlePageResult(Result.success(
                                FeedListData(result.dataList ?: emptyList(), result.hasMore)
                            ), page)
                        }
                    })
            }
        }

        loadFunction(nextPage)
    }

    private fun handlePageResult(result: Result<FeedListData>, page: Int) {
        _isLoading.postValue(false)
        result.onSuccess {
            hasMore = it.hasMore
            if (page == 1) {
                _searchdramas.postValue(it.dramas)
            } else {
                val updatedList = (_searchdramas.value ?: emptyList()) + it.dramas
                _searchdramas.postValue(updatedList) // append
            }
            currentPage = page
        }.onFailure {
            _error.postValue(it.message ?: "Unknown error")
        }
    }
    fun search(keyword: String,page: Int,pageSize: Int) {
        _isLoading.postValue(true)
        repository.getSearchDramas(keyword, true, page, pageSize, object : PSSDK.FeedListResultListener {
            override fun onFail(errorInfo: PSSDK.ErrorInfo) {
                _isLoading.postValue(false)
//                _error.postValue(errorInfo.msg)
            }

            override fun onSuccess(result: PSSDK.FeedListLoadResult<ShortPlay>) {
                _isLoading.postValue(false)
                val dramas = result.dataList ?: emptyList()

                Log.d("video_player", "dramas: "+dramas)
                _searchdramas.postValue(dramas)
            }
        })


//        repository.getSearchDramas(keyword, true, 1, 20) { result ->
//            result.onSuccess { feedListData ->
//                _searchdramas.postValue(feedListData.dramas)
//            }.onFailure { exception ->
//                _error.postValue(exception.message)
//            }
//        }
    }
    fun loadNextPage() {
        if (hasMore && _isLoading.value != true) {
            fetchRecentDramas(currentPage + 1)
            currentPage += 1
        }
    }

//    fun loadNextPageSearch(keyword: String) {
//        if (hasMore && _isLoading.value != true) {
//            search(keyword,currentPagesearch + 1)
//            currentPagesearch += 1
//        }
//    }



    private val _episodes = MutableLiveData<List<EpisodeData>>()
    val episodes: LiveData<List<EpisodeData>> = _episodes


    fun setEpisodes(episodeList: List<EpisodeData>) {
        _episodes.value = episodeList
    }

    fun loadEpisodes(shortPlay: ShortPlay) {
        _episodes.value = repository.getEpisodes(shortPlay)
    }

//    fun toggleLike(shortPlay: ShortPlay, episodeIndex: Int) {
//        val episode = shortPlay.episodes.find { it.index == episodeIndex }
//        episode?.let {
//            repository.updateEpisodeLike(shortPlay, episodeIndex, !it.isLiked)
//            _episodes.value = repository.getEpisodes(shortPlay) // refresh UI
//        }
//    }



    fun loadTags() {
        _isLoading.postValue(true)
        repository.fetchTags(1, 20) { tagsList ->
            _isLoading.postValue(false)
            _tags.postValue(tagsList)
        }
    }

    fun loadDramasByTag(tagId: Long, page: Int, count: Int) {
        _isLoading.postValue(true)
        repository.fetchPopularDramasByTag(tagId, page, count, object : PSSDK.FeedListResultListener {
            override fun onFail(errorInfo: PSSDK.ErrorInfo) {
                _isLoading.postValue(false)
                _error.postValue(errorInfo.msg)
            }

            override fun onSuccess(result: PSSDK.FeedListLoadResult<ShortPlay>) {
                _isLoading.postValue(false)
                val dramasList = result.dataList ?: emptyList()
                _dramas.postValue(dramasList)
            }
        })
    }
}