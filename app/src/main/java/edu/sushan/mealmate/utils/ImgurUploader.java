package edu.sushan.mealmate.utils;

import android.content.Context;
import android.net.Uri;
import android.util.Base64;
import android.webkit.MimeTypeMap;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.concurrent.TimeUnit;

import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.MediaType;
import okhttp3.MultipartBody;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;

import org.apache.commons.io.IOUtils;
import org.json.JSONObject;
import org.json.JSONException;

public class ImgurUploader {

    // Imgur API URL and client ID for authentication
    private static final String IMGUR_UPLOAD_URL = "https://api.imgur.com/3/image";
    private static final String CLIENT_ID = "455bf158db53bfa";

    // Callback interface to handle upload results
    public interface UploadCallback {
        void onSuccess(String imageUrl);  // Called when upload is successful
        void onFailure(String error);     // Called when upload fails
    }

    // Uploads an image to Imgur
    public static void uploadImage(Context context, Uri imageUri, UploadCallback callback) {
        try {
            // Convert image URI to Base64 encoded string
            InputStream inputStream = context.getContentResolver().openInputStream(imageUri);
            byte[] bytes = IOUtils.toByteArray(inputStream);
            String base64Image = Base64.encodeToString(bytes, Base64.DEFAULT);
            inputStream.close();

            // Configure OkHttpClient with timeout settings
            OkHttpClient client = new OkHttpClient.Builder()
                    .connectTimeout(30, TimeUnit.SECONDS)
                    .writeTimeout(30, TimeUnit.SECONDS)
                    .readTimeout(30, TimeUnit.SECONDS)
                    .build();

            // Create a multipart request body containing the encoded image
            RequestBody requestBody = new MultipartBody.Builder()
                    .setType(MultipartBody.FORM)
                    .addFormDataPart("image", base64Image)
                    .build();

            // Build the Imgur upload request with authentication
            Request request = new Request.Builder()
                    .url(IMGUR_UPLOAD_URL)
                    .header("Authorization", "Client-ID " + CLIENT_ID)
                    .post(requestBody)
                    .build();

            // Execute the request asynchronously
            client.newCall(request).enqueue(new Callback() {
                @Override
                public void onFailure(Call call, IOException e) {
                    callback.onFailure(e.getMessage()); // Notify failure with error message
                }

                @Override
                public void onResponse(Call call, Response response) throws IOException {
                    try {
                        if (response.isSuccessful()) {
                            // Parse response JSON and extract image URL
                            String jsonResponse = response.body().string();
                            JSONObject jsonObject = new JSONObject(jsonResponse);
                            String imageUrl = jsonObject.getJSONObject("data").getString("link");
                            callback.onSuccess(imageUrl); // Notify success with image URL
                        } else {
                            callback.onFailure("Upload failed: " + response.message());
                        }
                    } catch (JSONException e) {
                        callback.onFailure("Failed to parse response: " + e.getMessage());
                    }
                }
            });
        } catch (Exception e) {
            callback.onFailure(e.getMessage()); // Handle general exceptions
        }
    }

    // Converts image URI to Base64 string manually (alternative method)
    private static String uriToBase64(Context context, Uri uri) throws IOException {
        InputStream inputStream = context.getContentResolver().openInputStream(uri);
        ByteArrayOutputStream byteBuffer = new ByteArrayOutputStream();

        int bufferSize = 1024;
        byte[] buffer = new byte[bufferSize];
        int len;

        // Read the image into byte array
        while ((len = inputStream.read(buffer)) != -1) {
            byteBuffer.write(buffer, 0, len);
        }

        byte[] imageBytes = byteBuffer.toByteArray();
        return Base64.encodeToString(imageBytes, Base64.DEFAULT);
    }
}
