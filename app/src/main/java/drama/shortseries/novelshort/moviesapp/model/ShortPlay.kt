package drama.shortseries.novelshort.moviesapp.model

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

@Parcelize
data class ShortPlay(
    val shortPlayId: String,
    val title: String,
    val url: String
) : Parcelable