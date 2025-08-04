package com.example.pet_adoption_app;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.widget.EditText;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.firebase.ui.database.FirebaseRecyclerOptions;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.Query;

public class HomeActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private petadapter adapter;
    private DatabaseReference databaseReference; // This is a Realtime Database reference
    private EditText searchBar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home);

        recyclerView = findViewById(R.id.pets_recycler_view);
        searchBar = findViewById(R.id.search_bar);

        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        // Get a reference to the 'pets' node in your Firebase Realtime Database.
        databaseReference = FirebaseDatabase.getInstance().getReference().child("pets");

        // The initial query will fetch all pets, ordered by their key.
        Query initialQuery = databaseReference.orderByKey();

        // The options object configures the FirebaseRecyclerAdapter. It tells the
        // adapter to use our query and how to parse the results into 'Pet' objects.
        FirebaseRecyclerOptions<Pet> options =
                new FirebaseRecyclerOptions.Builder<Pet>()
                        .setQuery(initialQuery, Pet.class)
                        .build();

        adapter = new petadapter(options);
        recyclerView.setAdapter(adapter);

        setupSearch();
    }

    private void setupSearch() {
        searchBar.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {}

            @Override
            public void afterTextChanged(Editable s) {
                // When the user types, perform a new search in the Realtime Database
                performSearch(s.toString());
            }
        });
    }

    private void performSearch(String searchText) {
        // This query is specific to the Realtime Database. It filters the 'pets' node
        // by the 'name' child. The startAt/endAt with '\uf8ff' is the standard
        // way to perform "starts-with" or "contains" searches on string values.
        Query searchQuery = databaseReference.orderByChild("name")
                .startAt(searchText)
                .endAt(searchText + "\uf8ff");

        FirebaseRecyclerOptions<Pet> options =
                new FirebaseRecyclerOptions.Builder<Pet>()
                        .setQuery(searchQuery, Pet.class)
                        .build();

        // Tell the adapter to use the new query options. The UI will update automatically.
        adapter.updateOptions(options);
    }

    // It's crucial to tell the adapter to start and stop listening for database
    // changes when the activity starts and stops. This manages the connection
    // and conserves resources.
    @Override
    protected void onStart() {
        super.onStart();
        adapter.startListening();
    }

    @Override
    protected void onStop() {
        super.onStop();
        adapter.stopListening();
    }
}