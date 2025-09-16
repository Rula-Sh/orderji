package com.example.driver;
import android.Manifest;
import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Build;
import android.util.Log;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.core.app.ActivityCompat;

import com.google.firebase.storage.FirebaseStorage;
import com.google.firebase.storage.StorageReference;

import java.io.IOException;
import java.io.InputStream;
import java.util.Date;

public class FileUploadUtil {

    private final FirebaseStorage storage;
    private final Context context;
    private final ActivityResultLauncher<Intent> filePickerLauncher;
    private final ActivityResultLauncher<String> requestPermissionLauncher;

    public FileUploadUtil(@NonNull Context context,
                          @NonNull ActivityResultLauncher<Intent> filePickerLauncher,
                          @NonNull ActivityResultLauncher<String> requestPermissionLauncher) {
        this.context = context;
        this.storage = FirebaseStorage.getInstance();
        this.filePickerLauncher = filePickerLauncher;
        this.requestPermissionLauncher = requestPermissionLauncher;
    }

    // Method to start the file selection
    public void selectFile() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            checkPermissionsAndUpload();
        } else {
            openFilePicker();
        }
    }

    // Check for storage permissions before uploading
    private void checkPermissionsAndUpload() {
        if (ActivityCompat.checkSelfPermission(context, Manifest.permission.READ_EXTERNAL_STORAGE) == PackageManager.PERMISSION_GRANTED) {
            openFilePicker();
        } else {
            requestPermissionLauncher.launch(Manifest.permission.READ_EXTERNAL_STORAGE);
        }
    }

    // Launch the file picker to choose a file
    private void openFilePicker() {
        Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
        intent.addCategory(Intent.CATEGORY_OPENABLE);
        intent.setType("*/*");
        filePickerLauncher.launch(intent);
    }

    // Upload file to Firebase Storage
    public void uploadFile(@NonNull Uri fileUri) {
        try {
            InputStream inputStream = context.getContentResolver().openInputStream(fileUri);
            if (inputStream != null) {
                byte[] fileBytes = new byte[inputStream.available()];
                inputStream.read(fileBytes);
                inputStream.close();

                uploadFileToFirebase(fileBytes);
            } else {
                showToast("Failed to open file.");
            }
        } catch (IOException e) {
            e.printStackTrace();
            showToast("Error reading file: " + e.getMessage());
        }
    }

    // Method to handle the actual upload to Firebase
    private void uploadFileToFirebase(byte[] fileBytes) {
        StorageReference storageRef = storage.getReference();
        StorageReference fileRef = storageRef.child("images/" + new Date().getTime());

        fileRef.putBytes(fileBytes)
                .addOnSuccessListener(taskSnapshot -> {
                    showToast("File uploaded successfully.");
                    fileRef.getDownloadUrl().addOnSuccessListener(uri ->
                            Log.d("TAG", "Uploaded file URL: " + uri.toString())
                    );
                })
                .addOnFailureListener(e -> {
                    showToast("Failed to upload file.");
                    Log.e("TAG", "File upload failed: ", e);
                })
                .addOnCompleteListener(task -> showToast("Upload process complete."));
    }

    // Helper method to show a Toast message
    private void showToast(String message) {
        Toast.makeText(context, message, Toast.LENGTH_LONG).show();
    }
}
