package com.example.pet_adoption_app;
import java.util.List;
// PetDetail.java (Formerly Pet_List_Model

import java.util.List;

// This is the complete model for the detail screen.
// It contains all possible fields for a pet.
public class PetDetail {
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
        private List<String> imageUrls;

        // Required empty constructor for Firebase
        public PetDetail() {}

        // Getters for all fields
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