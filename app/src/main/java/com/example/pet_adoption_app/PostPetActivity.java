// PostPetActivity.java
package com.example.pet_adoption_app;

import android.app.ProgressDialog;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Toast;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.storage.FirebaseStorage;
import com.google.firebase.storage.StorageReference;
import com.google.firebase.storage.UploadTask;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;

public class PostPetActivity extends AppCompatActivity {

    // UI elements
    private TextInputEditText etPetName, etPetType, etPetBreed, etPetAge, etLocation, etDescription;
    private RadioGroup rgGender;
    private CheckBox cbVaccinated, cbNeutered;
    private RecyclerView rvImagePreview;
    private Button btnSelectImages, btnPostPet;

    // ActivityResultLauncher for picking multiple images
    private ActivityResultLauncher<Intent> imagePickerLauncher;
    private final ArrayList<Uri> selectedImageUris = new ArrayList<>();
    private ImagePreviewAdapter imagePreviewAdapter;

    // Firebase
    private FirebaseUser currentUser;
    private DatabaseReference databasePets;
    private StorageReference storageReference;

    private ProgressDialog progressDialog;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_post_pet);

        // Check if user is logged in
        currentUser = FirebaseAuth.getInstance().getCurrentUser();
        if (currentUser == null) {
            Toast.makeText(this, "You must be logged in to post a pet.", Toast.LENGTH_SHORT).show();
            finish(); // Close activity if not logged in
            return;
        }

        initializeViews();
        initializeFirebase();
        setupImagePicker();
        setupListeners();
    }

    private void initializeViews() {
        etPetName = findViewById(R.id.edit_text_pet_name);
        etPetType = findViewById(R.id.edit_text_pet_type);
        etPetBreed = findViewById(R.id.edit_text_pet_breed);
        etPetAge = findViewById(R.id.edit_text_pet_age);
        etLocation = findViewById(R.id.edit_text_location);
        etDescription = findViewById(R.id.edit_text_description);
        rgGender = findViewById(R.id.radio_group_gender);
        cbVaccinated = findViewById(R.id.checkbox_vaccinated);
        cbNeutered = findViewById(R.id.checkbox_neutered);
        rvImagePreview = findViewById(R.id.recycler_view_image_preview);
        btnSelectImages = findViewById(R.id.button_select_images);
        btnPostPet = findViewById(R.id.button_post_pet);

        // Setup RecyclerView for image previews
        imagePreviewAdapter = new ImagePreviewAdapter(selectedImageUris);
        rvImagePreview.setAdapter(imagePreviewAdapter);

        progressDialog = new ProgressDialog(this);
        progressDialog.setMessage("Posting your pet...");
        progressDialog.setCancelable(false);
    }

    private void initializeFirebase() {
        databasePets = FirebaseDatabase.getInstance().getReference("Pets");
        storageReference = FirebaseStorage.getInstance().getReference("pet_images");
    }

    private void setupImagePicker() {
        imagePickerLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                        if (result.getData().getClipData() != null) {
                            // Multiple images selected
                            int count = result.getData().getClipData().getItemCount();
                            for (int i = 0; i < count; i++) {
                                Uri imageUri = result.getData().getClipData().getItemAt(i).getUri();
                                selectedImageUris.add(imageUri);
                            }
                        } else if (result.getData().getData() != null) {
                            // Single image selected
                            Uri imageUri = result.getData().getData();
                            selectedImageUris.add(imageUri);
                        }
                        imagePreviewAdapter.notifyDataSetChanged();
                    }
                });
    }

    private void setupListeners() {
        btnSelectImages.setOnClickListener(v -> {
            Intent intent = new Intent(Intent.ACTION_GET_CONTENT);
            intent.setType("image/*");
            intent.putExtra(Intent.EXTRA_ALLOW_MULTIPLE, true);
            imagePickerLauncher.launch(Intent.createChooser(intent, "Select Pictures"));
        });

        btnPostPet.setOnClickListener(v -> validateAndPost());
    }

    private void validateAndPost() {
        // Simple validation
        String name = etPetName.getText().toString().trim();
        if (TextUtils.isEmpty(name)) {
            etPetName.setError("Name is required.");
            return;
        }
        if (selectedImageUris.isEmpty()) {
            Toast.makeText(this, "Please select at least one image.", Toast.LENGTH_SHORT).show();
            return;
        }

        // If validation passes, start the upload process
        uploadImagesAndSaveData();
    }

    private void uploadImagesAndSaveData() {
        progressDialog.show();
        btnPostPet.setEnabled(false);

        final List<String> downloadUrls = new ArrayList<>();
        final int totalImages = selectedImageUris.size();
        final AtomicInteger uploadCounter = new AtomicInteger(0);

        // Generate a unique ID for the pet *before* uploading images
        final String petId = databasePets.push().getKey();
        if (petId == null) {
            Toast.makeText(this, "Could not create pet entry.", Toast.LENGTH_SHORT).show();
            progressDialog.dismiss();
            btnPostPet.setEnabled(true);
            return;
        }

        for (Uri imageUri : selectedImageUris) {
            // Create a unique file name for each image
            final StorageReference imageRef = storageReference.child(petId + "/" + UUID.randomUUID().toString());
            UploadTask uploadTask = imageRef.putFile(imageUri);

            uploadTask.continueWithTask(task -> {
                if (!task.isSuccessful()) {
                    throw task.getException();
                }
                return imageRef.getDownloadUrl();
            }).addOnCompleteListener(task -> {
                if (task.isSuccessful()) {
                    Uri downloadUri = task.getResult();
                    downloadUrls.add(downloadUri.toString());

                    // Check if all images have been uploaded
                    if (uploadCounter.incrementAndGet() == totalImages) {
                        savePetDataToDatabase(petId, downloadUrls);
                    }
                } else {
                    Toast.makeText(this, "Failed to upload image: " + task.getException().getMessage(), Toast.LENGTH_SHORT).show();
                    progressDialog.dismiss();
                    btnPostPet.setEnabled(true);
                }
            });
        }
    }

    private void savePetDataToDatabase(String petId, List<String> imageUrls) {
        String name = etPetName.getText().toString().trim();
        String type = etPetType.getText().toString().trim();
        String breed = etPetBreed.getText().toString().trim();
        String age = etPetAge.getText().toString().trim();
        String location = etLocation.getText().toString().trim();
        String description = etDescription.getText().toString().trim();

        int selectedGenderId = rgGender.getCheckedRadioButtonId();
        RadioButton selectedGenderRadioButton = findViewById(selectedGenderId);
        String gender = selectedGenderRadioButton != null ? selectedGenderRadioButton.getText().toString() : "Not specified";

        boolean isVaccinated = cbVaccinated.isChecked();
        boolean isNeutered = cbNeutered.isChecked();
        String ownerId = currentUser.getUid();

        // Using the single Pet model
        Pet pet = new Pet(name, type, breed, age, gender, location, description,
                isVaccinated, isNeutered, ownerId, imageUrls);

        databasePets.child(petId).setValue(pet).addOnCompleteListener(task -> {
            progressDialog.dismiss();
            btnPostPet.setEnabled(true);
            if (task.isSuccessful()) {
                Toast.makeText(PostPetActivity.this, "Pet posted successfully!", Toast.LENGTH_LONG).show();
                finish(); // Close the activity and go back
            } else {
                Toast.makeText(PostPetActivity.this, "Failed to post pet data.", Toast.LENGTH_SHORT).show();
            }
        });
    }
}