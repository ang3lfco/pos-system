package com.pos.client;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.pos.config.AppConfig;
import okhttp3.*;
import java.io.IOException;
import java.util.concurrent.TimeUnit;

public class ApiClient{
    private static ApiClient instance;

    private final OkHttpClient http;
    public final ObjectMapper mapper;
    private static final MediaType JSON = MediaType.get("application/json; charset=utf-8");

    private ApiClient(){
        long timeout = Long.parseLong(AppConfig.get("api.timeout-seconds"));
        http = new OkHttpClient.Builder()
            .connectTimeout(timeout, TimeUnit.SECONDS)
            .readTimeout(timeout, TimeUnit.SECONDS)
            .build();
        
        mapper = new ObjectMapper().registerModule(new JavaTimeModule());
    }

    public static ApiClient getInstance(){
        if(instance == null) instance = new ApiClient();
        return instance;
    }

    private Request.Builder baseRequest(String path){
        String url = AppConfig.getApiUrl() + path;
        Request.Builder builder = new Request.Builder().url(url);
        if(SessionManager.getInstance().isLoggedIn()){
            builder.header("Authorization", "Bearer " + SessionManager.getInstance().getToken());
        }
        return builder;
    }

    public <T> T get(String path, Class<T> responseType) throws IOException{
        Request request = baseRequest(path).get().build();
        try(Response response = http.newCall(request).execute()){
            assertOk(response);
            return mapper.readValue(response.body().string(), responseType);
        }
    }

    public <T> T post(String path, Object body, Class<T> responseType) throws IOException{
        String json = mapper.writeValueAsString(body);
        Request request = baseRequest(path)
            .post(RequestBody.create(json, JSON))
            .build();
        
        try(Response response = http.newCall(request).execute()){
            assertOk(response);
            return mapper.readValue(response.body().string(), responseType);
        }
    }

    public <T> T patch(String path, Class<T> responseType) throws IOException{
        Request request = baseRequest(path)
            .patch(RequestBody.create("", JSON))
            .build();
        try(Response response = http.newCall(request).execute()){
            assertOk(response);
            return mapper.readValue(response.body().string(), responseType);
        }
    }

    private void assertOk(Response response) throws IOException{
        if(!response.isSuccessful()){
            throw new IOException("Error HTTP " + response.code() + ": " + response.message());
        }
    }

    public <T> T put(String path, Object body, Class<T> responseType) throws IOException{
        String json = mapper.writeValueAsString(body);
        Request request = baseRequest(path)
            .put(RequestBody.create(json, JSON))
            .build();
        try(Response response = http.newCall(request).execute()){
            assertOk(response);
            return mapper.readValue(response.body().string(), responseType);
        }
    }

    public void delete(String path) throws IOException{
        Request request = baseRequest(path).delete().build();
        try(Response response = http.newCall(request).execute()){
            assertOk(response);
        }
    }
}