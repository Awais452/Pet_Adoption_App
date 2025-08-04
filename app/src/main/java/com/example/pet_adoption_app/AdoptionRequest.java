// AdoptionRequest.java
package com.example.pet_adoption_app;

public class AdoptionRequest {
    private String petId;
    private String requesterId;
    private String ownerId;
    private String status;
    private long timestamp;

    // Required empty constructor for Firebase
    public AdoptionRequest() {}

    public AdoptionRequest(String petId, String requesterId, String ownerId, String status, long timestamp) {
        this.petId = petId;
        this.requesterId = requesterId;
        this.ownerId = ownerId;
        this.status = status;
        this.timestamp = timestamp;
    }

    // Getters
    public String getPetId() { return petId; }
    public String getRequesterId() { return requesterId; }
    public String getOwnerId() { return ownerId; }
    public String getStatus() { return status; }
    public long getTimestamp() { return timestamp; }
}