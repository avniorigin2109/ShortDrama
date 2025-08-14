package drama.shortseries.novelshort.moviesapp.adapter

import android.graphics.Color
import android.util.Log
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

class HomeDramaAdapter (private val onItemClick: (ShortPlay) -> Unit
) : RecyclerView.Adapter<HomeDramaAdapter.DramaViewHolder>() {
    private val dramas = mutableListOf<ShortPlay>()
    val defaultViews = listOf("14.4K", "17K", "15.8K", "25M", "19K","10M", "12M", "15M", "8M", "20M")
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

    fun clearData() {
        dramas.clear()
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): DramaViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_drama_recent, parent, false)
        return DramaViewHolder(view)
    }

    override fun onBindViewHolder(holder: DramaViewHolder, position: Int) {
        val drama = dramas[position]
        holder.bind(drama)
        holder.itemView.setOnClickListener {
            onItemClick(drama) // call the click listener
        }
    }

    override fun getItemCount() = minOf(dramas.size, 10)

    inner class DramaViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        fun bind(drama: ShortPlay) {

            itemView.findViewById<TextView>(R.id.tvDramaTitle).text = drama.title
            itemView.findViewById<TextView>(R.id.TVDefaultview).text =  defaultViews.random()
            itemView.findViewById<TextView>(R.id.TVcountBadge).text =  (position + 1).toString()
            val imageView = itemView.findViewById<ImageView>(R.id.ivDramaImage)


            Glide.with(itemView.context)
                .load(drama.coverImage)
                .placeholder(R.drawable.splash_logo)
                .error(R.drawable.splash_logo)
                .centerCrop()
                .into(imageView)

            val llCategories = itemView.findViewById<LinearLayout>(R.id.llCategories)
            llCategories.removeAllViews()


            drama.categories.forEach { category ->
                val textView = TextView(itemView.context).apply {
                    text = category.name.replace("Category", "").trim()
                    setTextColor(context.resources.getColor(R.color.tag_text_color))
                    setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f)
                    setPadding(8, 4, 8, 4)
                    setBackgroundResource(R.drawable.bg_category_label)


                }
                llCategories.addView(textView)

                val params = textView.layoutParams as LinearLayout.LayoutParams
                params.setMargins(4, 0, 4, 0)
                textView.layoutParams = params
            }
        }
    }
}