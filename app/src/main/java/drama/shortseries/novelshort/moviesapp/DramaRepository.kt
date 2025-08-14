package drama.shortseries.novelshort.moviesapp

import android.util.Log
import com.bytedance.sdk.shortplay.api.EpisodeData
import com.bytedance.sdk.shortplay.api.PSSDK
import com.bytedance.sdk.shortplay.api.ShortPlay
import javax.inject.Inject

class DramaRepository @Inject constructor() {

    fun getFeedList(
        page: Int,
        count: Int,
        onResult: (Result<FeedListData>) -> Unit
    ) {
        PSSDK.requestFeedList(page, count, object : PSSDK.FeedListResultListener {
            override fun onFail(errorInfo: PSSDK.ErrorInfo) {
                onResult(Result.failure(Exception(errorInfo.msg)))
            }

            override fun onSuccess(result: PSSDK.FeedListLoadResult<ShortPlay>) {
                val dataList = result.dataList ?: emptyList()

                val allCategories = dataList
                    .flatMap { it.categories }
                    .distinctBy { it.id }
                    .sortedBy { it.name }

                allCategories.forEach {
                    Log.d("Category", "ID: ${it.id}, Name: ${it.name}")
                }


                val categoryIds = dataList
                    .flatMap { it.categories }
                    .map { it.id }
                    .distinct()

                val shortPlayIds = dataList.map { it.id }

                // Call second API by category
                getFeedListByCategory(categoryIds, shortPlayIds) { categoryResult ->
                    categoryResult.onSuccess { categoryData ->
                        onResult(Result.success(categoryData))
                    }.onFailure {
                        onResult(Result.failure(it))
                    }
                }
            }
        })
    }
    fun getFeedListByCategory(
        categoryId: Long,
        page: Int,
        count: Int,
        onResult: (Result<FeedListData>) -> Unit
    ) {
        PSSDK.requestFeedListByCategoryIds(
            listOf(categoryId),
            emptyList(),
            page,
            count,
            object : PSSDK.FeedListResultListener {
                override fun onFail(errorInfo: PSSDK.ErrorInfo) {
                    onResult(Result.failure(Exception(errorInfo.msg)))
                }

                override fun onSuccess(result: PSSDK.FeedListLoadResult<ShortPlay>) {
                    val dataList = result.dataList ?: emptyList()
                    val feedData = FeedListData(dramas = dataList, hasMore = result.hasMore)
                    onResult(Result.success(feedData))
                }
            }
        )
    }
// populardata

    fun getPopularDramas(page: Int, count: Int, listener: PSSDK.FeedListResultListener) {
        PSSDK.requestPopularDrama(page, count, listener)
    }
    private fun getFeedListByCategory(
        categoryIds: List<Long>,
        shortPlayIds: List<Long>,
        onResult: (Result<FeedListData>) -> Unit
    ) {
        PSSDK.requestFeedListByCategoryIds(
            categoryIds,
            shortPlayIds,
            1,
            10,
            object : PSSDK.FeedListResultListener {
                override fun onFail(errorInfo: PSSDK.ErrorInfo) {
                    onResult(Result.failure(Exception(errorInfo.msg)))
                }

                override fun onSuccess(result: PSSDK.FeedListLoadResult<ShortPlay>) {
                    val dataList = result.dataList ?: emptyList()

                    val feedData = FeedListData(
                        dramas = dataList,
                        hasMore = result.hasMore
                    )

                    onResult(Result.success(feedData))
                }
            }
        )
    }

// recent data

    fun getRecentDramas(
        page: Int,
        count: Int,
        callback: (Result<FeedListData>) -> Unit
    ) {
        PSSDK.requestNewDrama(page, count, object : PSSDK.FeedListResultListener {
            override fun onFail(errorInfo: PSSDK.ErrorInfo) {
                callback(Result.failure(Exception(errorInfo.msg)))
            }

            override fun onSuccess(result: PSSDK.FeedListLoadResult<ShortPlay>) {
                val dramas = result.dataList ?: emptyList()
                val hasMore = result.hasMore

                val feedListData = FeedListData(dramas, hasMore)
                callback(Result.success(feedListData))
            }
        })
    }


    fun getSearchDramas(
        keyword: String,
        isFuzzy: Boolean,
        pageIndex: Int,
        pageCount: Int,
        listener: PSSDK.FeedListResultListener
    ) {

        PSSDK.searchDrama(keyword,  isFuzzy, pageIndex, pageCount, listener)

    }



    fun fetchTags(page: Int, count: Int, onTagsReceived: (List<ShortPlay.ShortPlayCategory>) -> Unit) {
        PSSDK.requestPopularDrama(page, count, object : PSSDK.FeedListResultListener {
            override fun onFail(errorInfo: PSSDK.ErrorInfo) {
                // Handle error if needed
            }

            override fun onSuccess(result: PSSDK.FeedListLoadResult<ShortPlay>) {
                val dramas = result.dataList ?: emptyList()
                val tags = dramas
                    .flatMap { it.categories }
                    .distinctBy { it.id }
                    .sortedBy { it.name }
                onTagsReceived(tags)
            }
        })
    }

    fun fetchPopularDramasByTag(tagId: Long, page: Int, count: Int, listener: PSSDK.FeedListResultListener) {
        PSSDK.requestDramaByTag(tagId, page, count, listener)
    }

    fun getEpisodes(shortPlay: ShortPlay): List<EpisodeData> {


        return shortPlay.episodes
    }

    /**
     *
     *
     * @param keyword
     * @param isFuzzy
     * @param pageIndex
     * @param pageCount
     */



//
//    fun setCollected(
//        shortPlayId: Long,
//        collected: Boolean,
//        callback: (Result<Boolean>) -> Unit
//    ) {
//
//
//        PSSDK.setCollected(shortPlayId, collected, object : PSSDK.CollectResultListener {
//            override fun onFail(errorInfo: PSSDK.ErrorInfo) {
//                callback(Result.failure(Exception(errorInfo.msg)))
//            }
//
//            override fun onSuccess() {
//                callback(Result.success(true))
//            }
//        })
//    }
//
//    // Get collected list (assuming there's a PSSDK method, adapt accordingly)
//    fun getCollectedList(callback: (Result<List<ShortPlay>>) -> Unit) {
//        // Example API call (replace with actual PSSDK API if exists)
//        PSSDK.requestCollectedList(object : PSSDK.FeedListResultListener {
//            override fun onFail(errorInfo: PSSDK.ErrorInfo) {
//                callback(Result.failure(Exception(errorInfo.msg)))
//            }
//
//            override fun onSuccess(result: PSSDK.FeedListLoadResult<ShortPlay>) {
//                callback(Result.success(result.dataList ?: emptyList()))
//            }
//        })
//    }
}

data class FeedListData(
    val dramas: List<ShortPlay>,
    val hasMore: Boolean
)