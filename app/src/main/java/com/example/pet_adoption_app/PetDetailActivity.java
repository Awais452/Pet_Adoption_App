package com.example.pet_adoption_app;

import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.viewpager2.widget.ViewPager2;

import com.google.android.material.appbar.CollapsingToolbarLayout;
import com.google.android.material.floatingactionbutton.ExtendedFloatingActionButton;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

public class PetDetailActivity extends AppCompatActivity {

    // UI Views
    private ViewPager2 petImageSlider;
    private CollapsingToolbarLayout collapsingToolbar;
    private TextView petBreed, petName, petLocation, petVaccinated, petNeutered, petDescription, ownerName, ownerContact;
    private FloatingActionButton fabFavorite;
    private ExtendedFloatingActionButton fabAdopt;

    // Firebase
    private DatabaseReference petRef, ownerRef, adoptionRequestRef;
    private FirebaseUser currentUser;

    // Data variables
    private String petId;
    private String ownerId; // To store the pet owner's ID

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_pet_detail);

        // --- 1. Initialize Views & Firebase User ---
        initializeViews();
        currentUser = FirebaseAuth.getInstance().getCurrentUser();

        // Setup Toolbar
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);

        // --- 2. Get Pet ID from Intent and check for logged-in user ---
        petId = getIntent().getStringExtra("PET_ID");
        if (petId == null || currentUser == null) {
            Toast.makeText(this, "Error: Pet data or user not found.", Toast.LENGTH_LONG).show();
            finish();
            return;
        }

        // --- 3. Setup Firebase References ---
        petRef = FirebaseDatabase.getInstance().getReference("Pets").child(petId);
        adoptionRequestRef = FirebaseDatabase.getInstance().getReference("AdoptionRequests");

        // --- 4. Fetch and Display Data ---
        loadPetDetails();

        // --- 5. Setup Button Listeners ---
        setupActionButtons();
    }

    private void initializeViews() {
        petImageSlider = findViewById(R.id.pet_image_slider);
        collapsingToolbar = findViewById(R.id.collapsing_toolbar);
        petBreed = findViewById(R.id.pet_breed);
        petName = findViewById(R.id.pet_name);
        petLocation = findViewById(R.id.pet_location); // Make sure you have this ID in your XML
        petDescription = findViewById(R.id.pet_description);
        petVaccinated = findViewById(R.id.pet_vaccinated);
        petNeutered = findViewById(R.id.pet_neutered);
        ownerName = findViewById(R.id.owner_name);
        ownerContact = findViewById(R.id.owner_contact);
        fabFavorite = findViewById(R.id.fab_favorite);
        fabAdopt = findViewById(R.id.fab_adopt);
    }

    private void loadPetDetails() {
        petRef.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                if (snapshot.exists()) {
                    // Using the single, correct 'Pet' model class
                    Pet pet = snapshot.getValue(Pet.class);
                    if (pet != null) {
                        // Store ownerId for later use in adoption request
                        ownerId = pet.getOwnerId();

                        // Populate UI
                        collapsingToolbar.setTitle(pet.getName());
                        petName.setText(pet.getName());
                        petBreed.setText(pet.getBreed());
                        petLocation.setText(pet.getLocation());
                        petDescription.setText(pet.getDescription());
                        petVaccinated.setText(pet.isVaccinated() ? "✓ Vaccinated" : "✗ Not Vaccinated");
                        petNeutered.setText(pet.isNeutered() ? "✓ Neutered" : "✗ Not Neutered");

                        // Setup Image Slider
                        if (pet.getImageUrls() != null && !pet.getImageUrls().isEmpty()) {
                            ImageSliderAdapter adapter = new ImageSliderAdapter(pet.getImageUrls());
                            petImageSlider.setAdapter(adapter);
                        }

                        // Load owner details
                        if (pet.getOwnerId() != null) {
                            loadOwnerDetails(pet.getOwnerId());
                        }

                        // --- ADOPTION BUTTON LOGIC ---
                        // Prevent user from adopting their own pet
                        if (ownerId != null && ownerId.equals(currentUser.getUid())) {
                            fabAdopt.setVisibility(View.GONE); // Hide button if user is owner
                        } else {
                            fabAdopt.setVisibility(View.VISIBLE);
                            checkAdoptionStatus(); // Check if a request was already sent
                        }
                    }
                } else {
                    Toast.makeText(PetDetailActivity.this, "Pet details not found.", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(PetDetailActivity.this, "Failed to load details: " + error.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void loadOwnerDetails(String ownerIdVal) {
        ownerRef = FirebaseDatabase.getInstance().getReference("Users").child(ownerIdVal);
        ownerRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                if(snapshot.exists()){
                    String name = snapshot.child("name").getValue(String.class);
                    String contact = snapshot.child("contactInfo").getValue(String.class);
                    ownerName.setText("Posted by " + name);
                    ownerContact.setText("Contact: " + contact);
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                ownerName.setText("Owner info not available");
            }
        });
    }

    private void checkAdoptionStatus() {
        adoptionRequestRef.orderByChild("petId").equalTo(petId)
                .addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        boolean requestExists = false;
                        for (DataSnapshot requestSnapshot : snapshot.getChildren()) {
                            AdoptionRequest request = requestSnapshot.getValue(AdoptionRequest.class);
                            // Check if a request for this pet from the current user exists
                            if (request != null && request.getRequesterId().equals(currentUser.getUid())) {
                                requestExists = true;
                                break;
                            }
                        }

                        if (requestExists) {
                            fabAdopt.setEnabled(false);
                            fabAdopt.setText("Request Sent");
                        } else {
                            fabAdopt.setEnabled(true);
                            fabAdopt.setText("Adopt Me");
                        }
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {
                        // You can optionally handle this error
                    }
                });
    }


    private void setupActionButtons() {
        fabFavorite.setOnClickListener(view -> {
            // TODO: Implement "Add to Favorites" logic
            Toast.makeText(this, "Favorites logic pending", Toast.LENGTH_SHORT).show();
        });

        fabAdopt.setOnClickListener(view -> {
            sendAdoptionRequest();
        });
    }

    private void sendAdoptionRequest() {
        if (ownerId == null) {
            Toast.makeText(this, "Could not determine pet owner. Cannot send request.", Toast.LENGTH_SHORT).show();
            return;
        }

        fabAdopt.setEnabled(false); // Disable button to prevent multiple clicks

        // Create a unique key for the new request
        String requestId = adoptionRequestRef.push().getKey();
        long timestamp = System.currentTimeMillis();
        AdoptionRequest request = new AdoptionRequest(petId, currentUser.getUid(), ownerId, "pending", timestamp);

        if (requestId != null) {
            adoptionRequestRef.child(requestId).setValue(request)
                    .addOnSuccessListener(aVoid -> {
                        Toast.makeText(PetDetailActivity.this, "Adoption request sent!", Toast.LENGTH_SHORT).show();
                        fabAdopt.setText("Request Sent");
                    })
                    .addOnFailureListener(e -> {
                        Toast.makeText(PetDetailActivity.this, "Failed to send request. Please try again.", Toast.LENGTH_SHORT).show();
                        fabAdopt.setEnabled(true); // Re-enable button on failure
                    });
        }
    }


    // Handle back button press in toolbar
    @Override
    public boolean onSupportNavigateUp() {
        onBackPressed();
        return true;
    }
}