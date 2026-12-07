package com.example.zd3_1_evsyukov

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide

data class Quests(
    val imdbID: String,
    val image: String,
    val title: String,
    val text: String
)

class QuestRecycler(val context: Context, val list: ArrayList<Quests>) :
    RecyclerView.Adapter<QuestRecycler.MyVH>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MyVH {
        val root = LayoutInflater.from(context).inflate(R.layout.quests_adapter, parent, false)
        return MyVH(root)
    }

    class MyVH(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val imageView: ImageView = itemView.findViewById(R.id.image_quests)
        val title: TextView = itemView.findViewById(R.id.title_quests)
        val descr: TextView = itemView.findViewById(R.id.descr)
        val details: TextView = itemView.findViewById(R.id.bt_details)
    }

    override fun onBindViewHolder(holder: MyVH, position: Int) {
        val item = list[position]
        holder.title.text = item.title
        holder.descr.text = item.text

        // Загружаем постер фильма по ссылке через Glide
        Glide.with(context).load(item.image).into(holder.imageView)

        // При нажатии на "Details" открываем фрагмент с информацией о фильме
        holder.details.setOnClickListener {
            (context as QuestsActivity).openMovieFragment(item)
        }
    }

    override fun getItemCount(): Int {
        return list.size
    }
}