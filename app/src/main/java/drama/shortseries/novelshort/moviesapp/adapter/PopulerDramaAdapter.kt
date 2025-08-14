package drama.shortseries.novelshort.moviesapp.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.bytedance.sdk.shortplay.api.ShortPlay
import drama.shortseries.novelshort.moviesapp.ListItem
import drama.shortseries.novelshort.moviesapp.R
import drama.shortseries.novelshort.moviesapp.model.Drama

class PopulerDramaAdapter(
    private val onItemClick: (ShortPlay) -> Unit
) : RecyclerView.Adapter<PopulerDramaAdapter.DramaViewHolder>() {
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
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_drama, parent, false)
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
                .placeholder(R.drawable.splash_logo)
                .error(R.drawable.splash_logo)
                .centerCrop()
                .into(imageView)
        }
    }
}