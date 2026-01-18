package com.demo.islamicprayer_finasal.HadithSearch;

import com.google.gson.Gson;
import com.google.gson.JsonIOException;
import com.google.gson.JsonSyntaxException;
import com.google.gson.TypeAdapter;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonToken;

import java.io.IOException;
import java.io.StringReader;

import okhttp3.ResponseBody;
import retrofit2.Converter;

public class SafeJsonConverter<T> implements Converter<ResponseBody, T> {
    private final Gson gson;
    private final TypeAdapter<T> adapter;

    public SafeJsonConverter(Gson gson, TypeAdapter<T> adapter) {
        this.gson = gson;
        this.adapter = adapter;
    }

    @Override
    public T convert(ResponseBody value) throws IOException {
        String responseString = value.string();

        // Clean up the response if needed
        if (responseString.startsWith("ST") || !responseString.trim().startsWith("{")) {
            // Handle non-JSON response or clean it up
            responseString = "{\"status\":400,\"message\":\"Invalid API response\",\"hadiths\":{\"current_page\":1,\"data\":[],\"first_page_url\":\"\",\"last_page\":1,\"next_page_url\":null,\"prev_page_url\":null,\"per_page\":25,\"total\":0}}";
        }

        try {
            JsonReader jsonReader = gson.newJsonReader(new StringReader(responseString));
            try {
                T result = adapter.read(jsonReader);
                if (jsonReader.peek() != JsonToken.END_DOCUMENT) {
                    throw new JsonIOException("JSON document was not fully consumed.");
                }
                return result;
            } finally {
                value.close();
            }
        } catch (JsonIOException | JsonSyntaxException e) {
            throw new IOException("Error parsing JSON response", e);
        }
    }
}