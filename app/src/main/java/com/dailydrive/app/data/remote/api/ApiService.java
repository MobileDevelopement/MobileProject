package com.dailydrive.app.data.remote.api;

import retrofit2.Call;
import retrofit2.http.Field;
import retrofit2.http.FormUrlEncoded;
import retrofit2.http.POST;

public interface ApiService {

    @FormUrlEncoded
    @POST("crash/upload")
    Call<Void> uploadCrashEvent(
            @Field("crash_id") long crashId,
            @Field("detected_at") long detectedAt,
            @Field("peak_g") float peakG,
            @Field("latitude") Double latitude,
            @Field("longitude") Double longitude
    );

    @FormUrlEncoded
    @POST("parking/upload")
    Call<Void> uploadParkingEntry(
            @Field("parking_id") long parkingId,
            @Field("latitude") double latitude,
            @Field("longitude") double longitude,
            @Field("accuracy_meters") float accuracyMeters,
            @Field("is_approximate") boolean isApproximate,
            @Field("captured_at_millis") long capturedAtMillis,
            @Field("label") String label
    );
}
