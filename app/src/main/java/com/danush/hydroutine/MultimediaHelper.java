package com.danush.hydroutine;

import android.Manifest;
import android.app.Activity;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Build;
import android.os.Environment;
import android.provider.MediaStore;
import android.util.Log;

import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.core.content.FileProvider;

import java.io.File;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class MultimediaHelper {
    private static final String TAG = "MultimediaHelper";
    public static final int REQUEST_IMAGE_CAPTURE = 1001;
    public static final int REQUEST_VIDEO_CAPTURE = 1002;
    public static final int REQUEST_AUDIO_RECORD = 1003;
    public static final int REQUEST_PICK_IMAGE = 1004;
    public static final int REQUEST_PICK_VIDEO = 1005;

    private static final String[] PERMISSIONS = {
        Manifest.permission.CAMERA,
        Manifest.permission.RECORD_AUDIO,
        Manifest.permission.READ_EXTERNAL_STORAGE,
        Manifest.permission.WRITE_EXTERNAL_STORAGE
    };

    public static boolean checkPermissions(Activity activity) {
        boolean allGranted = true;
        for (String permission : PERMISSIONS) {
            if (ContextCompat.checkSelfPermission(activity, permission) != PackageManager.PERMISSION_GRANTED) {
                allGranted = false;
                break;
            }
        }
        return allGranted;
    }

    public static void requestPermissions(Activity activity, int requestCode) {
        ActivityCompat.requestPermissions(activity, PERMISSIONS, requestCode);
    }

    public static void captureImage(Activity activity) {
        if (activity == null) {
            Log.e(TAG, "Activity is null");
            return;
        }
        if (!checkPermissions(activity)) {
            requestPermissions(activity, REQUEST_IMAGE_CAPTURE);
            return;
        }

        Intent takePictureIntent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
        if (takePictureIntent.resolveActivity(activity.getPackageManager()) != null) {
            File photoFile = createImageFile(activity);
            if (photoFile != null) {
                try {
                    Uri photoURI = FileProvider.getUriForFile(activity,
                        "com.danush.hydroutine.fileprovider",
                        photoFile);
                    takePictureIntent.putExtra(MediaStore.EXTRA_OUTPUT, photoURI);
                    activity.startActivityForResult(takePictureIntent, REQUEST_IMAGE_CAPTURE);
                } catch (IllegalArgumentException e) {
                    Log.e(TAG, "Error creating FileProvider URI", e);
                }
            } else {
                Log.e(TAG, "Failed to create image file");
            }
        } else {
            Log.e(TAG, "No camera app available");
        }
    }

    public static void captureVideo(Activity activity) {
        if (activity == null) {
            Log.e(TAG, "Activity is null");
            return;
        }
        if (!checkPermissions(activity)) {
            requestPermissions(activity, REQUEST_VIDEO_CAPTURE);
            return;
        }

        Intent takeVideoIntent = new Intent(MediaStore.ACTION_VIDEO_CAPTURE);
        if (takeVideoIntent.resolveActivity(activity.getPackageManager()) != null) {
            File videoFile = createVideoFile(activity);
            if (videoFile != null) {
                try {
                    Uri videoURI = FileProvider.getUriForFile(activity,
                        "com.danush.hydroutine.fileprovider",
                        videoFile);
                    takeVideoIntent.putExtra(MediaStore.EXTRA_OUTPUT, videoURI);
                    takeVideoIntent.putExtra(MediaStore.EXTRA_VIDEO_QUALITY, 1);
                    activity.startActivityForResult(takeVideoIntent, REQUEST_VIDEO_CAPTURE);
                } catch (IllegalArgumentException e) {
                    Log.e(TAG, "Error creating FileProvider URI", e);
                }
            } else {
                Log.e(TAG, "Failed to create video file");
            }
        } else {
            Log.e(TAG, "No video camera app available");
        }
    }

    public static void recordAudio(Activity activity) {
        if (!checkPermissions(activity)) {
            requestPermissions(activity, REQUEST_AUDIO_RECORD);
            return;
        }

        Intent recordAudioIntent = new Intent(MediaStore.Audio.Media.RECORD_SOUND_ACTION);
        if (recordAudioIntent.resolveActivity(activity.getPackageManager()) != null) {
            activity.startActivityForResult(recordAudioIntent, REQUEST_AUDIO_RECORD);
        }
    }

    public static void pickImage(Activity activity) {
        Intent pickImageIntent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
        pickImageIntent.setType("image/*");
        activity.startActivityForResult(Intent.createChooser(pickImageIntent, "Select Image"), REQUEST_PICK_IMAGE);
    }

    public static void pickVideo(Activity activity) {
        Intent pickVideoIntent = new Intent(Intent.ACTION_PICK, MediaStore.Video.Media.EXTERNAL_CONTENT_URI);
        pickVideoIntent.setType("video/*");
        activity.startActivityForResult(Intent.createChooser(pickVideoIntent, "Select Video"), REQUEST_PICK_VIDEO);
    }

    private static File createImageFile(Activity activity) {
        if (activity == null) {
            Log.e(TAG, "Activity is null");
            return null;
        }
        String timeStamp = new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(new Date());
        String imageFileName = "JPEG_" + timeStamp + "_";
        File storageDir = activity.getExternalFilesDir(Environment.DIRECTORY_PICTURES);
        if (storageDir == null) {
            Log.e(TAG, "External storage directory is null");
            return null;
        }
        if (!storageDir.exists() && !storageDir.mkdirs()) {
            Log.e(TAG, "Failed to create storage directory");
            return null;
        }
        try {
            File image = File.createTempFile(imageFileName, ".jpg", storageDir);
            return image;
        } catch (IOException e) {
            Log.e(TAG, "Error creating image file", e);
            return null;
        }
    }

    private static File createVideoFile(Activity activity) {
        if (activity == null) {
            Log.e(TAG, "Activity is null");
            return null;
        }
        String timeStamp = new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(new Date());
        String videoFileName = "VIDEO_" + timeStamp + "_";
        File storageDir = activity.getExternalFilesDir(Environment.DIRECTORY_MOVIES);
        if (storageDir == null) {
            Log.e(TAG, "External storage directory is null");
            return null;
        }
        if (!storageDir.exists() && !storageDir.mkdirs()) {
            Log.e(TAG, "Failed to create storage directory");
            return null;
        }
        try {
            File video = File.createTempFile(videoFileName, ".mp4", storageDir);
            return video;
        } catch (IOException e) {
            Log.e(TAG, "Error creating video file", e);
            return null;
        }
    }

    public static String getLastMediaPath(Activity activity, int requestCode) {
        // This would be called in onActivityResult to get the path
        // Implementation depends on how you handle the result
        return null;
    }
}

