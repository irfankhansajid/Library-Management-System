package com.example.libraryapplication;

import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import java.util.ArrayList;


public class ViewRequestsActivity extends AppCompatActivity {
    private RecyclerView recyclerView;

    private ArrayList<Book> requestList;
    private RequestAdapter requestAdapter;
    private DatabaseHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_view_requests);

        dbHelper = new DatabaseHelper(this);
        recyclerView = findViewById(R.id.rvRequests);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        loadBookRequests();
    }

    private void loadBookRequests() {
        requestList = dbHelper.getAllRequests();

        requestAdapter = new RequestAdapter(this, requestList, dbHelper);

        recyclerView.setAdapter(requestAdapter);
    }
}
