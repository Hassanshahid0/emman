package com.demo.islamicprayer_finasal;

import android.content.Context;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.core.content.res.ResourcesCompat;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.button.MaterialButton;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.HashSet;

public class QuranPagesAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {

    private static final int TYPE_LOADING = 0;
    private static final int TYPE_LOADED = 1;

    private Context context;
    private List<QuranPageModel> pages;
    private OnPageClickListener listener;
    private Set<Integer> playingPages;
    private int totalPages = 604; // Total Quran pages
    private boolean isLoadingComplete = false;
    
    // Highlighting state
    private int highlightedPageNumber = -1;
    private int highlightedAyahIndex = -1;

    public interface OnPageClickListener {
        void onPageView(QuranPageModel page);
        void onPagePlay(QuranPageModel page);
        void onPagePlayToggle(QuranPageModel page);
    }

    public QuranPagesAdapter(Context context) {
        this.context = context;
        this.pages = new ArrayList<>();
        this.playingPages = new HashSet<>();
    }

    public void setPages(List<QuranPageModel> pages) {
        this.pages = pages;
        notifyDataSetChanged();
    }

    public void setOnPageClickListener(OnPageClickListener listener) {
        this.listener = listener;
    }

    public void setLoadingComplete(boolean isComplete) {
        this.isLoadingComplete = isComplete;
        notifyDataSetChanged();
    }

    public void setPagePlaying(int pageNumber, boolean isPlaying) {
        if (isPlaying) {
            playingPages.add(pageNumber);
        } else {
            playingPages.remove(pageNumber);
        }
        notifyItemChanged(pageNumber - 1); // Convert to 0-based index
    }

    public void clearAllPlayingStates() {
        playingPages.clear();
        clearAllHighlights();
        notifyDataSetChanged();
    }

    @Override
    public int getItemViewType(int position) {
        if (isLoadingComplete || position < pages.size()) {
            return TYPE_LOADED;
        } else {
            return TYPE_LOADING;
        }
    }

    @NonNull
    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        if (viewType == TYPE_LOADING) {
            View view = LayoutInflater.from(context).inflate(R.layout.item_quran_page_loading, parent, false);
            return new LoadingViewHolder(view);
        } else {
            View view = LayoutInflater.from(context).inflate(R.layout.item_quran_page, parent, false);
            return new PageViewHolder(view);
        }
    }

    @Override
    public void onBindViewHolder(@NonNull RecyclerView.ViewHolder holder, int position) {
        if (holder instanceof PageViewHolder && position < pages.size()) {
            QuranPageModel page = pages.get(position);
            ((PageViewHolder) holder).bind(page);
        } else if (holder instanceof LoadingViewHolder) {
            ((LoadingViewHolder) holder).bind(position + 1); // Page number (1-based)
        }
    }

    @Override
    public int getItemCount() {
        return isLoadingComplete ? pages.size() : totalPages;
    }

    public class PageViewHolder extends RecyclerView.ViewHolder {
        private TextView tvPageNumber;
        private TextView tvSurahInfo;
        private TextView tvAyahCount;
        private TextView tvFirstAyah;
        private LinearLayout llAyahsContainer;
        private ImageView btnPlayPage;
        private MaterialButton btnViewPage;
        private MaterialButton btnPlayAudio;
        private List<TextView> ayahTextViews = new ArrayList<>();

        public PageViewHolder(@NonNull View itemView) {
            super(itemView);
            tvPageNumber = itemView.findViewById(R.id.tvPageNumber);
            tvSurahInfo = itemView.findViewById(R.id.tvSurahInfo);
            tvAyahCount = itemView.findViewById(R.id.tvAyahCount);
            tvFirstAyah = itemView.findViewById(R.id.tvFirstAyah);
            llAyahsContainer = itemView.findViewById(R.id.llAyahsContainer);
            btnPlayPage = itemView.findViewById(R.id.btnPlayPage);
            btnViewPage = itemView.findViewById(R.id.btnViewPage);
            btnPlayAudio = itemView.findViewById(R.id.btnPlayAudio);
        }

        public void bind(QuranPageModel page) {
            // Set page number
            tvPageNumber.setText(String.valueOf(page.getPageNumber()));

            // Set ayah count in Arabic
            tvAyahCount.setText(page.getAyahs().size() + " آيات");

            // Set first ayah text and surah info
            if (!page.getAyahs().isEmpty()) {
                QuranAyahModel firstAyah = page.getAyahs().get(0);
                tvFirstAyah.setText(firstAyah.getText());
                
                // Set surah info based on first ayah
                tvSurahInfo.setText("Surah " + firstAyah.getSurahNumber() + 
                                  ", Ayah " + firstAyah.getNumberInSurah());
                
                // Clear previous ayah TextViews
                llAyahsContainer.removeAllViews();
                ayahTextViews.clear();
                
                // Create individual TextViews for each ayah
                for (int i = 0; i < page.getAyahs().size(); i++) {
                    QuranAyahModel ayah = page.getAyahs().get(i);
                    
                    TextView ayahTextView = new TextView(context);
                    ayahTextView.setLayoutParams(new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                    ));
                    
                    // Set ayah text with number
                    String ayahText = ayah.getText() + " ﴿" + convertToArabicNumerals(ayah.getNumberInSurah()) + "﴾";
                    ayahTextView.setText(ayahText);
                    
                    // Set text properties
                    ayahTextView.setTextSize(16);
                    ayahTextView.setTextColor(Color.BLACK);
                    ayahTextView.setGravity(android.view.Gravity.CENTER);
                    ayahTextView.setTextDirection(View.TEXT_DIRECTION_RTL);
                    ayahTextView.setPadding(12, 8, 12, 8);
                    
                    // Set font
                    ayahTextView.setTypeface(ResourcesCompat.getFont(context, R.font.regular));
                    
                    // Add margin between ayahs
                    LinearLayout.LayoutParams params = (LinearLayout.LayoutParams) ayahTextView.getLayoutParams();
                    params.setMargins(0, 4, 0, 4);
                    ayahTextView.setLayoutParams(params);
                    
                    // Store reference for highlighting
                    ayahTextViews.add(ayahTextView);
                    llAyahsContainer.addView(ayahTextView);
                }
            } else {
                tvFirstAyah.setText("No ayahs available");
                tvSurahInfo.setText("Unknown Surah");
                llAyahsContainer.removeAllViews();
                ayahTextViews.clear();
            }

            // Apply highlighting if this page is currently highlighted
            if (highlightedPageNumber == page.getPageNumber() && highlightedAyahIndex >= 0 && highlightedAyahIndex < ayahTextViews.size()) {
                highlightAyah(highlightedAyahIndex);
            }

            // Update play button state
            boolean isPlaying = playingPages.contains(page.getPageNumber());
            if (isPlaying) {
                btnPlayPage.setImageResource(R.drawable.ic_pause);
                btnPlayAudio.setText("إيقاف");
            } else {
                btnPlayPage.setImageResource(R.drawable.ic_let);
                btnPlayAudio.setText("تشغيل");
            }

            // Set click listeners
            btnViewPage.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onPageView(page);
                }
            });

            btnPlayAudio.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onPagePlay(page);
                }
            });

            btnPlayPage.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onPagePlayToggle(page);
                }
            });

            // Set click listener for entire card
            itemView.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onPageView(page);
                }
            });
        }
        
        private String convertToArabicNumerals(int number) {
            String[] arabicNumerals = {"٠", "١", "٢", "٣", "٤", "٥", "٦", "٧", "٨", "٩"};
            String numberStr = String.valueOf(number);
            StringBuilder result = new StringBuilder();
            
            for (char digit : numberStr.toCharArray()) {
                int digitValue = Character.getNumericValue(digit);
                result.append(arabicNumerals[digitValue]);
            }
            
            return result.toString();
        }
        
        // Method to highlight specific ayah
        public void highlightAyah(int ayahIndex) {
            // Clear all previous highlights
            clearHighlights();
            
            // Highlight the specified ayah
            if (ayahIndex >= 0 && ayahIndex < ayahTextViews.size()) {
                TextView ayahTextView = ayahTextViews.get(ayahIndex);
                ayahTextView.setBackgroundColor(Color.parseColor("#4CAF50")); // Green background
                ayahTextView.setTextColor(Color.WHITE);
            }
        }
        
        // Method to clear all highlights
        public void clearHighlights() {
            for (TextView ayahTextView : ayahTextViews) {
                ayahTextView.setBackgroundColor(Color.TRANSPARENT);
                ayahTextView.setTextColor(Color.BLACK);
            }
        }
        
        // Method to get ayah count for this page
        public int getAyahCount() {
            return ayahTextViews.size();
        }
    }
    
    // Method to highlight ayah in specific page
    public void highlightAyahInPage(int pageNumber, int ayahIndex) {
        // Clear previous highlighting
        clearAllHighlights();
        
        // Set new highlighting state
        highlightedPageNumber = pageNumber;
        highlightedAyahIndex = ayahIndex;
        
        // Find and update the specific page
        for (int i = 0; i < pages.size(); i++) {
            if (pages.get(i).getPageNumber() == pageNumber) {
                notifyItemChanged(i);
                break;
            }
        }
    }
    
    // Method to clear all highlights in all pages
    public void clearAllHighlights() {
        if (highlightedPageNumber != -1) {
            int previousHighlightedPage = highlightedPageNumber;
            highlightedPageNumber = -1;
            highlightedAyahIndex = -1;
            
            // Update the previously highlighted page
            for (int i = 0; i < pages.size(); i++) {
                if (pages.get(i).getPageNumber() == previousHighlightedPage) {
                    notifyItemChanged(i);
                    break;
                }
            }
        }
    }
     
     // Method to set playing page
     public void setPlayingPage(int pageNumber) {
         playingPages.clear();
         if (pageNumber > 0) {
             playingPages.add(pageNumber);
         }
         notifyDataSetChanged();
     }

     // Loading ViewHolder for pages that are still being loaded
     public static class LoadingViewHolder extends RecyclerView.ViewHolder {
         private TextView tvLoadingStatus;

         public LoadingViewHolder(@NonNull View itemView) {
             super(itemView);
             tvLoadingStatus = itemView.findViewById(R.id.tvLoadingStatus);
         }

         public void bind(int pageNumber) {
             if (tvLoadingStatus != null) {
                 tvLoadingStatus.setText("Loading page " + pageNumber + "...");
             }
         }
     }
 }