package com.demo.islamicprayer_finasal.SearchVerse;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.demo.islamicprayer_finasal.R;

import java.util.List;

public class VerseAdapter extends RecyclerView.Adapter<VerseAdapter.ViewHolder> {
    private List<QuranVerse> verses;

    public VerseAdapter(List<QuranVerse> verses) {
        this.verses = verses;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_verse, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        QuranVerse v = verses.get(position);
        holder.textViewAyah.setText(v.text);
        holder.textViewRef.setText(v.surahName + " : " + v.ayahNumber);
    }

    @Override
    public int getItemCount() {
        return verses != null ? verses.size() : 0;
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView textViewAyah, textViewRef;
        ViewHolder(View v) {
            super(v);
            textViewAyah = v.findViewById(R.id.textViewAyah);
            textViewRef = v.findViewById(R.id.textViewRef);
        }
    }
}