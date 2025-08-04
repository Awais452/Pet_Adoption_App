package com.example.pet_adoption_app;

import java.util.List;

public class Pet {
    // Variable names should match the keys in your Firebase database
    private String name;
    private String type;
    private String breed;
    private String age;
    private String gender;
    private String location;
    private String description;
    private boolean vaccinated;
    private boolean neutered;
    private String ownerId;

    // The field MUST be a List<String> to hold multiple URLs
    private List<String> imageUrls;

    // --- FIX #1: ADD THE REQUIRED EMPTY CONSTRUCTOR ---
    // A public, no-argument constructor is REQUIRED for Firebase to deserialize data.
    public Pet() {
    }

    // --- FIX #2: FILL IN THE PARAMETERIZED CONSTRUCTOR ---
    // This constructor is used by PostPetActivity to create a new Pet object before saving.
    public Pet(String name, String type, String breed, String age, String gender,
               String location, String description, boolean vaccinated, boolean neutered,
               String ownerId, List<String> imageUrls) {
        this.name = name;
        this.type = type;
        this.breed = breed;
        this.age = age;
        this.gender = gender;
        this.location = location;
        this.description = description;
        this.vaccinated = vaccinated;
        this.neutered = neutered;
        this.ownerId = ownerId;
        this.imageUrls = imageUrls;
    }


    // --- Public getters for all fields ---
    public String getName() { return name; }
    public String getType() { return type; }
    public String getBreed() { return breed; }
    public String getAge() { return age; }
    public String getGender() { return gender; }
    public String getLocation() { return location; }
    public String getDescription() { return description; }
    public boolean isVaccinated() { return vaccinated; }
    public boolean isNeutered() { return neutered; }
    public String getOwnerId() { return ownerId; }
    public List<String> getImageUrls() { return imageUrls; }
}