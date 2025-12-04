package com.example.libraryapplication;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {


    private Button btnAddBook;
    private Button btnViewBooks;
    private Button btnViewRequests;
    private Button btnLogout;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        SharedPreferences prefs = getSharedPreferences(LoginActivity.PREFS_NAME, MODE_PRIVATE);
        String userRole = prefs.getString(LoginActivity.KEY_USER_ROLE, null);

        if (userRole == null) {
            Intent intent = new Intent(MainActivity.this, LoginActivity.class);
            startActivity(intent);
            finish();
            return;
        }


        setContentView(R.layout.activity_main);


        btnAddBook = findViewById(R.id.btnAddBook);
        btnViewBooks = findViewById(R.id.btnViewBooks);
        btnViewRequests = findViewById(R.id.btnViewRequests);
        btnLogout = findViewById(R.id.btnLogout);


        if ("Student".equals(userRole)) {
            btnAddBook.setVisibility(View.GONE);
            btnViewRequests.setVisibility(View.GONE);
        } else {
            btnAddBook.setVisibility(View.VISIBLE);
            btnViewRequests.setVisibility(View.VISIBLE);
        }

        setupButtonClickListeners();
    }
    private void setupButtonClickListeners() {
        btnAddBook.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(MainActivity.this, AddBookActivity.class));
            }
        });

        btnViewRequests.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(MainActivity.this, ViewRequestsActivity.class));
            }
        });

        btnViewBooks.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(MainActivity.this, ViewBooksActivity.class));
            }
        });

        btnLogout.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                logout();
            }
        });
    }

    private void logout() {

        SharedPreferences.Editor editor = getSharedPreferences(LoginActivity.PREFS_NAME, MODE_PRIVATE).edit();

        editor.remove(LoginActivity.KEY_USER_ROLE);
        editor.apply();


        Intent intent = new Intent(MainActivity.this, LoginActivity.class);
        startActivity(intent);
        finish();
    }
}
