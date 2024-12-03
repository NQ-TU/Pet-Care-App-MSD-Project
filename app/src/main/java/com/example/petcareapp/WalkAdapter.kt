package com.example.petcareapp

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.google.maps.android.PolyUtil
import java.text.SimpleDateFormat
import com.google.android.gms.maps.model.LatLng
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import java.util.*


class WalkAdapter(private var walks: List<Walk>) :
    RecyclerView.Adapter<WalkAdapter.WalkViewHolder>() {

    class WalkViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val textViewDate: TextView = view.findViewById(R.id.textViewDate)
        val textViewDistance: TextView = view.findViewById(R.id.textViewDistance)
        val textViewDuration: TextView = view.findViewById(R.id.textViewDuration)
        val textViewSteps: TextView = view.findViewById(R.id.textViewSteps)
        val textViewNotes: TextView = view.findViewById(R.id.textViewNotes)
        val imageViewMapPreview: ImageView = view.findViewById(R.id.imageViewMapPreview)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): WalkViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_walk_card, parent, false)
        return WalkViewHolder(view)
    }

    override fun onBindViewHolder(holder: WalkViewHolder, position: Int) {
        val walk = walks[position]

        // Format date
        val dateFormat = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault())
        val date = Date(walk.timestamp)

        holder.textViewDate.text = "Date: ${dateFormat.format(date)}"
        holder.textViewDistance.text = "Distance: ${"%.2f".format(walk.distance / 1000)} km"
        holder.textViewDuration.text = "Duration: ${walk.duration / 60}:${walk.duration % 60}"
        holder.textViewSteps.text = "Steps: ${walk.steps}"
        holder.textViewNotes.text = "Notes: ${walk.notes ?: "No notes"}"

        if (walk.routeJson.isNotEmpty()) {
            try {
                // Deserialize the JSON string into a list of LatLng
                val routeList: List<LatLng> = Gson().fromJson(
                    walk.routeJson,
                    object : TypeToken<List<LatLng>>() {}.type
                )
                // Encode the route to create a polyline string
                val encodedPath = PolyUtil.encode(routeList)
                // Build the static map URL
                val staticMapUrl = "https://maps.googleapis.com/maps/api/staticmap?" +
                        "size=400x400&path=enc:$encodedPath&key=AIzaSyDCDphkg8XYoT52uNMZjMUzgFWlnwCRHTc"
                Glide.with(holder.itemView.context)
                    .load(staticMapUrl)
                    .into(holder.imageViewMapPreview)
            } catch (e: Exception) {
                e.printStackTrace()
                holder.imageViewMapPreview.setImageResource(R.drawable.ic_launcher_background)
            }
        } else {
            holder.imageViewMapPreview.setImageResource(R.drawable.ic_launcher_background)
        }
    }

    override fun getItemCount() = walks.size

    val walksList: List<Walk>
        get() = walks

    fun updateWalks(newWalks: List<Walk>) {
        walks = newWalks
        notifyDataSetChanged()
    }

    fun removeWalk(position: Int) {
        val mutableWalks = walks.toMutableList()
        mutableWalks.removeAt(position)
        updateWalks(mutableWalks)
    }

//    Comment out for now, fix later.
//    fun addWalk(position: Int, walk: Walk) {
//        val mutableWalks = walks.toMutableList()
//        mutableWalks.add(position, walk)
//        updateWalks(mutableWalks)
//    }
}

