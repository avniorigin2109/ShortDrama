package drama.shortseries.novelshort.moviesapp

import com.bytedance.sdk.shortplay.api.ShortPlay
import drama.shortseries.novelshort.moviesapp.model.Drama

sealed class ListItem {
    data class CategoryHeader(val name: String) : ListItem()
    data class DramaItem(val drama: ShortPlay) : ListItem()
}