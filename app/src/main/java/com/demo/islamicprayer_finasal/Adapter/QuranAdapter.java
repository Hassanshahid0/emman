package com.demo.islamicprayer_finasal.Adapter;

import android.annotation.SuppressLint;
import android.content.Context;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.recyclerview.widget.RecyclerView;

import com.demo.islamicprayer_finasal.DatabaseHelper.DatabaseAccess;
import com.demo.islamicprayer_finasal.Model.AlQuranDataModel;
import com.demo.islamicprayer_finasal.OnItemClickListener.OnItemClickListener;
import com.demo.islamicprayer_finasal.R;

import java.util.List;

public class QuranAdapter extends RecyclerView.Adapter<QuranAdapter.AlbumViewHolder> {
    private Context context;
    DatabaseAccess databaseAccess;
    private List<AlQuranDataModel> list;
    OnItemClickListener onItemClickListener;
    int type;

    private int highlightedPosition = -1;
    private int currentPlayingAyahId = -1;

    public QuranAdapter(Context context, List<AlQuranDataModel> list, OnItemClickListener onItemClickListener, int i) {
        this.list = list;
        this.context = context;
        this.onItemClickListener = onItemClickListener;
        this.type = i;
        this.databaseAccess = DatabaseAccess.getInstance(context);
        this.databaseAccess.open();
    }

    @Override
    public AlbumViewHolder onCreateViewHolder(ViewGroup viewGroup, int i) {
        return new AlbumViewHolder(LayoutInflater.from(viewGroup.getContext()).inflate(R.layout.item_quran, viewGroup, false));
    }

    @Override
    public void onBindViewHolder(final AlbumViewHolder holder, @SuppressLint("RecyclerView") final int position) {
        AlQuranDataModel model = list.get(position);

        holder.tvArabicTranslation.setText(model.getAyahTranslation());
        holder.tvEnglishName.setText(model.getAyahEnglish());
        holder.tvArabicName.setText(model.getAyahArabic());

        // Favorite icon logic
        if (model.isFavorite()) {
            holder.ivFavorite.setImageResource(R.drawable.ic_favorite);
        } else {
            holder.ivFavorite.setImageResource(R.drawable.ic_favorite_border);
        }

        // Highlight the currently playing ayah
        applyHighlighting(holder, position);

        holder.ivFavorite.setOnClickListener(view -> {
            model.setFavorite(!model.isFavorite());
            holder.ivFavorite.setImageResource(model.isFavorite() ? R.drawable.ic_favorite : R.drawable.ic_favorite_border);
            databaseAccess.updateFavoriteQuran(model);
        });

        holder.itemView.setOnClickListener(view -> onItemClickListener.OnClick(view, position));
    }

    @Override
    public int getItemCount() {
        return list.size();
    }

    public void highlightPlayingAyah(int ayahId) {
        int oldPosition = highlightedPosition;
        currentPlayingAyahId = ayahId;
        highlightedPosition = -1;

        for (int i = 0; i < list.size(); i++) {
            if (list.get(i).getId() == ayahId) {
                highlightedPosition = i;
                break;
            }
        }

        if (oldPosition != -1) notifyItemChanged(oldPosition);
        if (highlightedPosition != -1) notifyItemChanged(highlightedPosition);
    }

    public void highlightPlayingAyahByPosition(int position) {
        int oldPosition = highlightedPosition;
        highlightedPosition = position;
        
        if (position >= 0 && position < list.size()) {
            currentPlayingAyahId = list.get(position).getId();
        } else {
            currentPlayingAyahId = -1;
        }

        if (oldPosition != -1) notifyItemChanged(oldPosition);
        if (highlightedPosition != -1) notifyItemChanged(highlightedPosition);
    }

    public void clearHighlight() {
        int oldPosition = highlightedPosition;
        highlightedPosition = -1;
        currentPlayingAyahId = -1;

        if (oldPosition != -1) notifyItemChanged(oldPosition);
    }

    public void testHighlightFirstItem() {
        if (list != null && !list.isEmpty()) {
            highlightPlayingAyah(list.get(0).getId());
        }
    }

    public int getHighlightedPosition() {
        return highlightedPosition;
    }

    private void applyHighlighting(AlbumViewHolder holder, int position) {
        boolean isHighlighted = (position == highlightedPosition && currentPlayingAyahId != -1);



        if (isHighlighted) {

            Toast.makeText(context, "", Toast.LENGTH_SHORT).show();

            // Light green background with dark green border for the current playing ayah
            GradientDrawable background = new GradientDrawable();
            background.setColor(Color.parseColor("#E8F5E9")); // Light green
            background.setCornerRadius(30);
            background.setStroke(4, Color.parseColor("#2E7D32")); // Dark green

            holder.itemView.setBackground(background);
            holder.itemView.setElevation(20f);
            holder.itemView.setScaleX(1.05f);
            holder.itemView.setScaleY(1.05f);
        } else {

            Toast.makeText(context, "", Toast.LENGTH_SHORT).show();

            // Default white background with light gray border
            GradientDrawable background = new GradientDrawable();
            background.setColor(Color.parseColor("#FFFFFF")); // white
            background.setCornerRadius(30);
            background.setStroke(4, Color.parseColor("#FFFFFF")); // white


            holder.itemView.setBackground(background);
            holder.itemView.setElevation(4f);
            holder.itemView.setScaleX(1.0f);
            holder.itemView.setScaleY(1.0f);
        }
    }

//    private void applyHighlighting(AlbumViewHolder holder, int position) {
//        GradientDrawable background = new GradientDrawable();
//        background.setCornerRadius(30);
//
//        // ✅ Always make position 1 green
//        if (position == 1) {
//            background.setColor(Color.parseColor("#E8F5E9")); // Light green
//            background.setStroke(4, Color.parseColor("#2E7D32")); // Dark green border
//            holder.itemView.setElevation(20f);
//            holder.itemView.setScaleX(1.05f);
//            holder.itemView.setScaleY(1.05f);
//        }
//        // Optional: Also highlight currently playing ayah (if different)
//        else if (position == highlightedPosition && currentPlayingAyahId != -1) {
//            background.setColor(Color.parseColor("#FFF3E0")); // Light orange for playback
//            background.setStroke(4, Color.parseColor("#E65100")); // Dark orange border
//            holder.itemView.setElevation(20f);
//            holder.itemView.setScaleX(1.05f);
//            holder.itemView.setScaleY(1.05f);
//        }
//        // Default style
//        else {
//            background.setColor(Color.parseColor("#FFF3E0")); // Light orange for playback
//            background.setStroke(4, Color.parseColor("#E65100"));
//            holder.itemView.setElevation(4f);
//            holder.itemView.setScaleX(1.0f);
//            holder.itemView.setScaleY(1.0f);
//        }
//
//        holder.itemView.setBackground(background);
//    }




    public class AlbumViewHolder extends RecyclerView.ViewHolder {
        ImageView ivFavorite;
        TextView tvArabicName;
        TextView tvArabicTranslation;
        TextView tvEnglishName;

        AlbumViewHolder(View view) {
            super(view);
            tvArabicTranslation = view.findViewById(R.id.tvArabicTranslation);
            tvEnglishName = view.findViewById(R.id.tvEnglishName);
            tvArabicName = view.findViewById(R.id.tvArabicName);
            ivFavorite = view.findViewById(R.id.ivFavorite);
        }
    }
}
