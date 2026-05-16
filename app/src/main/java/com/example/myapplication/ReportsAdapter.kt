package com.example.myapplication

import android.graphics.BitmapFactory
import android.util.Base64
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class ReportsAdapter(private val list: List<ReportModel>) :
    RecyclerView.Adapter<ReportsAdapter.ViewHolder>() {

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val img: ImageView = view.findViewById(R.id.imgWaste)
        val tv: TextView = view.findViewById(R.id.tvDetails)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_report, parent, false)
        return ViewHolder(view)
    }

    override fun getItemCount() = list.size

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = list[position]

        holder.tv.text = item.details

        // ✅ SAFE IMAGE HANDLING
        if (item.imageBase64.isNotEmpty()) {
            try {
                val bytes = Base64.decode(item.imageBase64, Base64.DEFAULT)
                val bmp = BitmapFactory.decodeByteArray(bytes, 0, bytes.size)

                if (bmp != null) {
                    holder.img.setImageBitmap(bmp)
                    holder.img.visibility = View.VISIBLE
                } else {
                    holder.img.visibility = View.GONE
                }

            } catch (e: Exception) {
                holder.img.visibility = View.GONE
            }
        } else {
            holder.img.visibility = View.GONE
        }
    }
}