package com.demo.islamicprayer_finasal.SearchVerse;

import retrofit2.Call;
import retrofit2.http.GET;
import retrofit2.http.Path;

public interface QuranApiService {
    @GET("v1/search/{keyword}/all/{edition}")
    Call<com.demo.islamicprayer_finasal.SearchVerse.SearchResponse> searchQuran(
            @Path("keyword") String keyword,
            @Path("edition") String edition
    );
}