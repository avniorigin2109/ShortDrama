package drama.shortseries.novelshort.moviesapp.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.bytedance.sdk.shortplay.api.ShortPlay
import drama.shortseries.novelshort.moviesapp.R

class ViewPagerAdapter(
    private val items: List<ShortPlay>,
    private val onClick: (ShortPlay) -> Unit
) : RecyclerView.Adapter<ViewPagerAdapter.PagerViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PagerViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.image_container, parent, false)
        return PagerViewHolder(view)
    }

    override fun onBindViewHolder(holder: PagerViewHolder, position: Int) {
        holder.bind(items[position])
        holder.itemView.setOnClickListener { onClick(items[position]) }
    }

    override fun getItemCount(): Int = items.size

    class PagerViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        fun bind(drama: ShortPlay) {

//            itemView.findViewById<TextView>(R.id.tvDramaTitle).text = drama.title
            val imageView = itemView.findViewById<ImageView>(R.id.imageView)

//            itemView.findViewById<TextView>(R.id.TVDefaultview).text =  defaultViews.random()


            Glide.with(itemView.context)
                .load(drama.coverImage)
                .placeholder(R.drawable.splash_logo)
                .error(R.drawable.splash_logo)
                .centerCrop()
                .into(imageView)

        }
    }
}