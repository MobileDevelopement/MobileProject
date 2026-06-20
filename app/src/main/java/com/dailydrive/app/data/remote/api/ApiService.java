package com.dailydrive.app.data.remote.api;

import retrofit2.Call;
import retrofit2.http.Field;
import retrofit2.http.FormUrlEncoded;
import retrofit2.http.POST;

/**
 * Shared API interface — each teammate adds their own endpoints here.
 * Alaa owns: uploadCrashEvent
 */
public interface ApiService {

    @FormUrlEncoded
    @POST("crash/upload")
    Call<Void> uploadCrashEvent(
            @Field("crash_id")    long crashId,
            @Field("detected_at") long detectedAt,
            @Field("peak_g")      float peakG,
            @Field("latitude")    Double latitude,
            @Field("longitude")   Double longitude
    );

    // ── Other teammates add their endpoints below ──────────────────────────
    // AbdelRahman: parking upload
    // Misk:        maintenance sync
    // Ruba:        trip report upload
    // Dhoha:       fuel sync
}
