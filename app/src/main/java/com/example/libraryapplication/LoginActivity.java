package com.example.libraryapplication;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import android.view.View;
import android.widget.Button;

public class LoginActivity extends AppCompatActivity {
    public static final String PREFS_NAME = "LibraryPrefs";
    public static final String KEY_USER_ROLE = "userRole";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        Button btnLoginLibrarian = findViewById(R.id.btnLoginLibrarian);
        Button btnLoginStudent = findViewById(R.id.btnLoginStudent);


        btnLoginLibrarian.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                loginAs("Librarian");
            }
        });
        btnLoginStudent.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                loginAs("Student");
            }
        });
    }

    private void loginAs(String role) {
        SharedPreferences.Editor editor = getSharedPreferences(PREFS_NAME, MODE_PRIVATE).edit();

        editor.putString(KEY_USER_ROLE, role);
        editor.apply();


        Intent intent = new Intent(LoginActivity.this, MainActivity.class);
        startActivity(intent);

        finish();
    }
}
