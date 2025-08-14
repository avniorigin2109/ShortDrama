package drama.shortseries.novelshort.moviesapp.adapter

import android.text.TextUtils
import android.util.TypedValue
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.bytedance.sdk.shortplay.api.ShortPlay
import drama.shortseries.novelshort.moviesapp.ListItem
import drama.shortseries.novelshort.moviesapp.R
import drama.shortseries.novelshort.moviesapp.model.Drama

class HomePopulerAdapter(
    private val onItemClick: (ShortPlay) -> Unit
) : RecyclerView.Adapter<HomePopulerAdapter.DramaViewHolder>() {
    private val dramas = mutableListOf<ShortPlay>()

    fun setData(newDramas: List<ShortPlay>) {
        dramas.clear()
        dramas.addAll(newDramas)
        notifyDataSetChanged()
    }

    fun appendData(newDramas: List<ShortPlay>) {
        val oldSize = dramas.size
        dramas.addAll(newDramas)
        notifyItemRangeInserted(oldSize, newDramas.size)
    }


    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): DramaViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_drama_populer, parent, false)
        return DramaViewHolder(view)
    }

    override fun onBindViewHolder(holder: DramaViewHolder, position: Int) {
        val drama = dramas[position]
        holder.bind(drama)

        holder.itemView.setOnClickListener {
            onItemClick(drama)
        }
    }

    override fun getItemCount() = dramas.size

    inner class DramaViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        fun bind(drama: ShortPlay) {
            itemView.findViewById<TextView>(R.id.tvDramaTitle).text = drama.title
            val imageView = itemView.findViewById<ImageView>(R.id.ivDramaImage)

            Glide.with(itemView.context)
                .load(drama.coverImage)
                .placeholder(R.drawable.ic_home)
                .error(R.drawable.ic_home)
                .centerCrop()
                .into(imageView)


            val llCategories = itemView.findViewById<LinearLayout>(R.id.llCategories)
            llCategories.removeAllViews()


            drama.categories.forEach { category ->
                val textView = TextView(itemView.context).apply {
                    text = category.name.replace("Category", "").trim()
                    setTextColor(context.resources.getColor(R.color.tag_text_color))
                    setTextSize(TypedValue.COMPLEX_UNIT_SP, 11f)
                    setPadding(4, 4, 4, 4)
                    maxLines = 1
                    ellipsize = TextUtils.TruncateAt.END

                }
                llCategories.addView(textView)

                val params = textView.layoutParams as LinearLayout.LayoutParams
                params.setMargins(0, 0, 0, 0)
                textView.layoutParams = params
            }
        }
    }
}