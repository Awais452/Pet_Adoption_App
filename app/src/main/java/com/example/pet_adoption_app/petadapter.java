package com.example.pet_adoption_app;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.bumptech.glide.Glide;
import com.firebase.ui.database.FirebaseRecyclerAdapter;
import com.firebase.ui.database.FirebaseRecyclerOptions;
import java.util.List;

public class petadapter extends FirebaseRecyclerAdapter<Pet, petadapter.PetViewHolder> {

    public petadapter(@NonNull FirebaseRecyclerOptions<Pet> options) {
        super(options);
    }

    @Override
    protected void onBindViewHolder(@NonNull PetViewHolder holder, int position, @NonNull Pet model) {
        // The onBindViewHolder method is now only responsible for binding data.
        // The click listener is handled in the ViewHolder.
        holder.bind(model);
    }

    @NonNull
    @Override
    public PetViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.pet_card_item, parent, false);
        return new PetViewHolder(view);
    }

    // The ViewHolder class now handles its own clicks.
    class PetViewHolder extends RecyclerView.ViewHolder {
        private TextView petName, petBreed, petInfo;
        private ImageView petImage;

        public PetViewHolder(@NonNull View itemView) {
            super(itemView);
            petName = itemView.findViewById(R.id.pet_name);
            petBreed = itemView.findViewById(R.id.pet_breed);
            petInfo = itemView.findViewById(R.id.pet_info);
            petImage = itemView.findViewById(R.id.pet_image);

            // --- START: CORRECT ON-CLICK LISTENER IMPLEMENTATION ---
            itemView.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    // Get the position of the item that was clicked, at the time of the click.
                    int currentPosition = getBindingAdapterPosition();

                    // Make sure the position is valid, as it can be NO_POSITION
                    // if the item has been removed from the view.
                    if (currentPosition != RecyclerView.NO_POSITION) {
                        // Get the unique key for the item at this position.
                        String petId = getRef(currentPosition).getKey();

                        Context context = v.getContext();
                        Intent intent = new Intent(context, PetDetailActivity.class);
                        intent.putExtra("PET_ID", petId);
                        context.startActivity(intent);
                    }
                }
            });
            // --- END: CORRECT ON-CLICK LISTENER IMPLEMENTATION ---
        }

        void bind(Pet pet) {
            petName.setText(pet.getName());
            petBreed.setText(pet.getBreed());
            String info = pet.getAge() + " | " + pet.getGender();
            petInfo.setText(info);

            List<String> imageUrls = pet.getImageUrls();
            if (imageUrls != null && !imageUrls.isEmpty()) {
                Glide.with(itemView.getContext())
                        .load(imageUrls.get(0))
                        .placeholder(R.drawable.ic_pets_24)
                        .error(R.drawable.ic_pets_24)
                        .into(petImage);
            }
        }
    }
}