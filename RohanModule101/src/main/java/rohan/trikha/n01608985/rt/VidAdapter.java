// Rohan Trikha N01608985
package rohan.trikha.n01608985.rt;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

/* Recycler View Adapter
----- methods for creating view, adding data to the view, and clicking the vid
----- onCreateViewHolder inflates item layout and creates viewholder ->
----- VideoViewHolder constructor uses the itemView to find views for textview and imageview ->
----- onBindViewHolder uses the referenced view from VideoViewHolder and updates them with specific text and img
 */

public class VidAdapter extends RecyclerView.Adapter<VidAdapter.VideoViewHolder> {
    private final List<VidItem> videos; // Initialize videos list with viditem attributes
    private final OnVideoClickListener listener; // Declare a listener to listen for video clicks

    public interface OnVideoClickListener { // Interface to be implemented by the method
        void onVidClick(String url); // Interface takes url as param
    }
    // Constructor that initializes specific videos list and onVideoClickListener
    public VidAdapter(List<VidItem> videos, OnVideoClickListener listener) {
        this.videos = videos;
        this.listener = listener;
    }

    @NonNull
    @Override
    // Called whenever recyclerView needs a new view, creates the view and inflates layout with vid_item.xml
    public VideoViewHolder onCreateViewHolder(@NonNull ViewGroup viewGroup, int viewType) {
        View view  = LayoutInflater.from(viewGroup.getContext()).inflate(R.layout.vid_item,viewGroup,false);
        return new VideoViewHolder(view);
    }
    @Override
    // Binds data to the created view, adds the textview and image, as well as a onVidClick listener to
    // listen for a video click. This is done for each video item in the videos list
    public void onBindViewHolder(@NonNull VideoViewHolder holder, int pos) {
        VidItem video = videos.get(pos);
        holder.tv.setText(video.title);
        holder.img.setImageResource(video.imageResId);

        holder.itemView.setOnClickListener(v -> listener.onVidClick(video.videoUrl));
    }
    @Override
    // Get the item count in the video list
    public int getItemCount() {
        return videos.size();
    }
    // Static class for holding references to textview and imageview
    static class VideoViewHolder extends RecyclerView.ViewHolder {
        TextView tv; // Hold reference for textview in the item layout
        ImageView img; // Hold reference for the imageview in the item layout

        // Constructor for VideoViewHolder, called for each item view created
        VideoViewHolder(View itemView) {
            super(itemView); // Pass the item view to the parent viewHolder class
            tv = itemView.findViewById(R.id.rohTextView); // Find and store the textView inside this item layout
            img = itemView.findViewById(R.id.rohImageView); // Find and store the imageview inside this item layout
        }
    }
}
