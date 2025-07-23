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



public class VidAdapter extends RecyclerView.Adapter<VidAdapter.VideoViewHolder> {
    private final List<VidItem> videos;
    private final OnVideoClickListener listener;

    public interface OnVideoClickListener {
        void onVidClick(String url);
    }
    public VidAdapter(List<VidItem> videos, OnVideoClickListener listener) {
        this.videos = videos;
        this.listener = listener;
    }

    @NonNull
    @Override
    public VideoViewHolder onCreateViewHolder(@NonNull ViewGroup viewGroup, int viewType) {
        View view  = LayoutInflater.from(viewGroup.getContext()).inflate(R.layout.vid_item,viewGroup,false);
        return new VideoViewHolder(view);
    }
    @Override
    public void onBindViewHolder(@NonNull VideoViewHolder holder, int pos) {
        VidItem video = videos.get(pos);
        holder.tv.setText(video.title);
        holder.img.setImageResource(video.imageResId);

        holder.itemView.setOnClickListener(v -> listener.onVidClick(video.videoUrl));
    }
    @Override
    public int getItemCount() {
        return videos.size();
    }
    static class VideoViewHolder extends RecyclerView.ViewHolder {
        TextView tv;
        ImageView img;

        VideoViewHolder(View itemView) {
            super(itemView);
            tv = itemView.findViewById(R.id.textView);
            img = itemView.findViewById(R.id.imageView);
        }
    }
}
