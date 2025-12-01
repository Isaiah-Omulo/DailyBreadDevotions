package com.nyandori.dailybreaddevotions

import android.content.Intent
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.nyandori.dailybreaddevotions.databinding.DevotionItemRecyclerRowBinding // IMPORTANT: Use the new binding class name
import com.nyandori.dailybreaddevotions.features.daily_devotion.DailyDevotionActivity

class DevotionAdapter(private var devotionList: List<DevotionModel>) :
    RecyclerView.Adapter<DevotionAdapter.MyViewHolder>() {

    // The ViewHolder now sets the click listener ONCE in its init block.
    // This is much more efficient than setting it repeatedly.
    inner class MyViewHolder(private val binding: DevotionItemRecyclerRowBinding) :
        RecyclerView.ViewHolder(binding.root) {

        init {
            binding.root.setOnClickListener {
                // Use bindingAdapterPosition to safely get the item's position.
                val position = bindingAdapterPosition
                if (position != RecyclerView.NO_POSITION) {
                    val clickedDevotion = devotionList[position]

                    // Pass the data and start the new activity
                    DailyDevotionActivity.dailyDevotion = clickedDevotion.daily_bread_devotion
                    val intent = Intent(binding.root.context, DailyDevotionActivity::class.java)
                    binding.root.context.startActivity(intent)
                }
            }
        }

        // The bindData function is now simpler: it only sets the text.
        fun bindData(devotion: DevotionModel) {
            binding.dateTextView.text = devotion.date
            binding.textTitle.text = devotion.daily_bread_devotion.title
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MyViewHolder {
        // Inflate the new, renamed layout file
        val binding = DevotionItemRecyclerRowBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return MyViewHolder(binding)
    }

    override fun getItemCount(): Int {
        return devotionList.size
    }

    override fun onBindViewHolder(holder: MyViewHolder, position: Int) {
        holder.bindData(devotionList[position])
    }
    fun updateList(newList: List<DevotionModel>) {
        devotionList = newList
        notifyDataSetChanged() // This tells the RecyclerView to redraw itself with the new data
    }
}