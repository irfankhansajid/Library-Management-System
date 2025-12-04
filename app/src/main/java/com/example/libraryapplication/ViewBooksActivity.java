package com.example.libraryapplication;

import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.SearchView;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.Volley;
import com.google.android.material.switchmaterial.SwitchMaterial;
import org.json.JSONArray;
import org.json.JSONObject;
import java.util.ArrayList;


public class ViewBooksActivity extends AppCompatActivity {


    private RecyclerView recyclerView;
    private ProgressBar progressBar;
    private SearchView searchView;
    private SwitchMaterial searchModeSwitch;

    private ArrayList<Book> bookList;
    private BookAdapter bookAdapter;
    private DatabaseHelper dbHelper;

    private RequestQueue requestQueue;
    private boolean isOnlineSearch = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_view_books);

        initializeUI();
        setupDatabaseAndNetworking();
        setupListeners();

        loadLocalBooks();
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (!isOnlineSearch) {
            loadLocalBooks();
            if (searchView != null && bookAdapter != null) {
                bookAdapter.filter(searchView.getQuery().toString());
            }
        }
    }

    private void initializeUI() {
        recyclerView = findViewById(R.id.rvBooks);
        progressBar = findViewById(R.id.progressBar);
        searchView = findViewById(R.id.searchView);
        searchModeSwitch = findViewById(R.id.searchModeSwitch);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
    }


    private void setupDatabaseAndNetworking() {
        dbHelper = new DatabaseHelper(this);
        requestQueue = Volley.newRequestQueue(this);
        bookList = new ArrayList<>();
    }


    private void setupListeners() {

        searchModeSwitch.setOnCheckedChangeListener((buttonView, isChecked) -> {
            isOnlineSearch = isChecked;
            if (isOnlineSearch) {
                switchToOnlineSearch();
            } else {
                switchToLocalSearch();
            }
        });


        searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextSubmit(String query) {
                if (isOnlineSearch && !query.isEmpty()) {
                    performOnlineSearch(query);
                }
                return true;
            }

            @Override
            public boolean onQueryTextChange(String newText) {
                if (!isOnlineSearch) {
                    bookAdapter.filter(newText);
                }
                return true;
            }
        });
    }


    private void switchToLocalSearch() {
        searchView.setQueryHint("Search local books...");
        searchView.setQuery("", false);
        loadLocalBooks();
    }

    private void switchToOnlineSearch() {
        searchView.setQueryHint("Search online for new books...");
        searchView.setQuery("", false);
        bookList.clear();
        bookAdapter.notifyDataSetChanged();
    }

    private void loadLocalBooks() {
        bookList = dbHelper.getAllBooks();
        bookAdapter = new BookAdapter(this, bookList, dbHelper);
        recyclerView.setAdapter(bookAdapter);
    }


    private void performOnlineSearch(String query) {
        progressBar.setVisibility(View.VISIBLE); // Show the loading spinner
        recyclerView.setVisibility(View.GONE); // Hide the book list
        bookList.clear();

        String url = "https://www.googleapis.com/books/v1/volumes?q=" + query + "&maxResults=20";

        JsonObjectRequest request = new JsonObjectRequest(Request.Method.GET, url, null,
                response -> {
                    progressBar.setVisibility(View.GONE);
                    recyclerView.setVisibility(View.VISIBLE);
                    parseOnlineBooks(response);
                },
                error -> {
                    progressBar.setVisibility(View.GONE);
                    recyclerView.setVisibility(View.VISIBLE);
                    Toast.makeText(this, "Network error, please try again.", Toast.LENGTH_SHORT).show();
                });

        requestQueue.add(request);
    }

    private void parseOnlineBooks(JSONObject response) {
        try {
            JSONArray items = response.getJSONArray("items");

            for (int i = 0; i < items.length(); i++) {
                JSONObject item = items.getJSONObject(i);
                JSONObject volumeInfo = item.getJSONObject("volumeInfo");

                String title = volumeInfo.optString("title", "No Title");
                JSONArray authorsArray = volumeInfo.optJSONArray("authors");
                String author = (authorsArray != null && authorsArray.length() > 0) ? authorsArray.getString(0) : "No Author";
                String publishedDate = volumeInfo.optString("publishedDate", "0");
                int year = 0;
                if(publishedDate.length() >= 4){
                    year = Integer.parseInt(publishedDate.substring(0, 4));
                }
                

                bookList.add(new Book(title, author, year));
            }
        } catch (Exception e) {
            Toast.makeText(this, "Error parsing search results.", Toast.LENGTH_SHORT).show();
        }
        bookAdapter = new BookAdapter(this, bookList, dbHelper);
        recyclerView.setAdapter(bookAdapter);
    }
}