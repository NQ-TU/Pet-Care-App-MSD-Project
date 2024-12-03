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

/**
 * WalkAdapter is a RecyclerView.Adapter implementation for displaying a list of walks.
 * Each walk is displayed as a card containing details like date, distance, duration, steps,
 * notes, and a map preview of the walk's route.
 */
class WalkAdapter(private var walks: List<Walk>) :
    RecyclerView.Adapter<WalkAdapter.WalkViewHolder>() {


    //ViewHolder for the WalkAdapter.
    class WalkViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val textViewDate: TextView = view.findViewById(R.id.textViewDate)
        val textViewDistance: TextView = view.findViewById(R.id.textViewDistance)
        val textViewDuration: TextView = view.findViewById(R.id.textViewDuration)
        val textViewSteps: TextView = view.findViewById(R.id.textViewSteps)
        val textViewNotes: TextView = view.findViewById(R.id.textViewNotes)
        val imageViewMapPreview: ImageView = view.findViewById(R.id.imageViewMapPreview)
        val textViewPetName: TextView = view.findViewById(R.id.textViewPetName)
    }


    /**
     * Called to create a new ViewHolder instance for a RecyclerView item.
     * @param parent The parent ViewGroup.
     * @param viewType The type of view (not used here).
     * @return A new WalkViewHolder instance.
     */
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): WalkViewHolder {
        // Inflate the layout for a single walk item
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_walk_card, parent, false)
        return WalkViewHolder(view)
    }

    /**
     * Called to bind data to a ViewHolder for display in the RecyclerView.
     * @param holder The ViewHolder to bind data to.
     * @param position The position of the data in the list.
     */
    override fun onBindViewHolder(holder: WalkViewHolder, position: Int) {
        val walk = walks[position]

        // Format the date and set it in the TextView
        val dateFormat = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault())
        val date = Date(walk.timestamp)
        holder.textViewDate.text = "Date: ${dateFormat.format(date)}"

        // Display walk details
        holder.textViewDistance.text = "Distance: ${"%.2f".format(walk.distance / 1000)} km" // Convert meters to kilometers
        holder.textViewDuration.text = "Duration: ${walk.duration / 60}:${walk.duration % 60}" // Format as minutes:seconds
        holder.textViewPetName.text = "Pet: ${walk.petName}"


        // Display step count and notes or a default message
        holder.textViewSteps.text = "Steps: ${walk.steps}"
        holder.textViewNotes.text = "Notes: ${walk.notes ?: "No notes"}"

        // Handle map preview
        if (walk.routeJson.isNotEmpty()) {
            try {
                // Deserialize the JSON route into a list of LatLng points
                val routeList: List<LatLng> = Gson().fromJson(
                    walk.routeJson,
                    object : TypeToken<List<LatLng>>() {}.type
                )
                // Encode the route into a polyline string
                val encodedPath = PolyUtil.encode(routeList)
                // Build the static map URL
                val staticMapUrl = "https://maps.googleapis.com/maps/api/staticmap?" +
                        "size=400x400&path=enc:$encodedPath&key=AIzaSyDCDphkg8XYoT52uNMZjMUzgFWlnwCRHTc"

                // Load the map preview using Glide
                Glide.with(holder.itemView.context)
                    .load(staticMapUrl)
                    .into(holder.imageViewMapPreview)
            } catch (e: Exception) {
                e.printStackTrace() // Log the error
                // Set a placeholder image in case of failure
                holder.imageViewMapPreview.setImageResource(R.drawable.ic_launcher_background)
            }
        } else {
            // Set a placeholder image if no route is available
            holder.imageViewMapPreview.setImageResource(R.drawable.ic_launcher_background)
        }
    }


     // Returns the total number of items in the dataset.
    override fun getItemCount() = walks.size


    //Grabs the list of walks.

    val walksList: List<Walk>
        get() = walks


    //Updates the list of walks and refreshes the RecyclerView.
    fun updateWalks(newWalks: List<Walk>) {
        walks = newWalks
        notifyDataSetChanged() // Notify the adapter that the data has changed
    }


    // Removes a walk from the list at a specified position.
    fun removeWalk(position: Int) {
        val mutableWalks = walks.toMutableList()
        mutableWalks.removeAt(position) // Remove the item
        updateWalks(mutableWalks) // Update the adapter after the removal
    }

//    Comment out for now, fix later.
//    /**
//     * Adds a walk to the list at a specified position.
//     * @param position The position to insert the new walk.
//     * @param walk The walk to add.
//     */
//    fun addWalk(position: Int, walk: Walk) {
//        val mutableWalks = walks.toMutableList()
//        mutableWalks.add(position, walk)
//        updateWalks(mutableWalks)
//    }
}
