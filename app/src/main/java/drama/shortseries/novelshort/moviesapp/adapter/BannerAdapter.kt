package drama.shortseries.novelshort.moviesapp.adapter

import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.bytedance.sdk.shortplay.api.ShortPlay
import drama.shortseries.novelshort.moviesapp.R
import drama.shortseries.novelshort.moviesapp.databinding.ItemBannerBinding

class BannerAdapter(private val onItemClick: (ShortPlay) -> Unit,private val items: List<ShortPlay>) :
    RecyclerView.Adapter<BannerAdapter.BannerViewHolder>() {

    inner class BannerViewHolder(private val binding: ItemBannerBinding) :
        RecyclerView.ViewHolder(binding.root) {
        fun bind(drama: ShortPlay) {


            // Portrait poster (sharp)
            Glide.with(binding.bannerPoster)
                .load(drama.coverImage)
                .into(binding.bannerPoster)

        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): BannerViewHolder {
        val binding = ItemBannerBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return BannerViewHolder(binding)
    }

    override fun onBindViewHolder(holder: BannerViewHolder, position: Int) {
        holder.bind(items[position])
        holder.itemView.setOnClickListener {
            onItemClick(items[position]) // call the click listener
        }
    }

    override fun getItemCount() = items.size
}