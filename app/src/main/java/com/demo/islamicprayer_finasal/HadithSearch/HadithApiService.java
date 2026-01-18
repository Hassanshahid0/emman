package com.demo.islamicprayer_finasal.HadithSearch;

import retrofit2.Call;
import retrofit2.http.GET;
import retrofit2.http.Query;
import retrofit2.http.Headers;

public interface HadithApiService {

    // Base endpoint returns paginated hadiths. We pass apiKey and optional search + page.
    @GET("public/api/hadiths")
    Call<HadithResponse> getHadiths(
            @Query("apiKey") String apiKey,
            @Query("search") String search,
            @Query("page") Integer page,
            @Query("per_page") Integer perPage
    );

    // Raw endpoint to safely handle malformed or unexpected payloads
    @Headers("Accept: application/json")
    @GET("public/api/hadiths")
    Call<String> getHadithsRaw(
            @Query("apiKey") String apiKey,
            @Query("search") String search,
            @Query("page") Integer page,
            @Query("per_page") Integer perPage
    );
}


