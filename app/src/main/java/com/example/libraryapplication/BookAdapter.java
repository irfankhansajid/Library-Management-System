package com.example.libraryapplication;

import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.recyclerview.widget.RecyclerView;
import java.util.ArrayList;
import java.util.Locale;

public class BookAdapter extends RecyclerView.Adapter<BookAdapter.BookViewHolder> {

    private Context context;
    private ArrayList<Book> bookList;
    private ArrayList<Book> bookListFull;
    private DatabaseHelper dbHelper;
    private String userRole;

    public BookAdapter(Context context, ArrayList<Book> bookList, DatabaseHelper dbHelper) {
        this.context = context;
        this.bookList = bookList;
        this.dbHelper = dbHelper;
        this.bookListFull = new ArrayList<>(bookList);


        SharedPreferences prefs = context.getSharedPreferences(LoginActivity.PREFS_NAME, Context.MODE_PRIVATE);
        this.userRole = prefs.getString(LoginActivity.KEY_USER_ROLE, "Student");
    }

    @NonNull
    @Override
    public BookViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_book, parent, false);
        return new BookViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull BookViewHolder holder, int position) {
        Book currentBook = bookList.get(position);

        holder.tvBookTitle.setText(currentBook.getTitle());
        holder.tvBookAuthor.setText("Author: " + currentBook.getAuthor());

        if ("Local".equals(currentBook.getSource())) {
            setupLocalBookView(holder, currentBook);
        } else {
            setupOnlineBookView(holder, currentBook);
        }


        holder.itemView.setOnClickListener(v -> {
            handleItemClick(currentBook, holder.getAdapterPosition());
        });
    }

    private void handleItemClick(Book book, int position) {
        if ("Local".equals(book.getSource())) {
            if ("Librarian".equals(userRole)) {
                showLibrarianLocalBookActions(book, position);
            } else {
                showStudentLocalBookActions(book, position);
            }
        } else {
            if ("Librarian".equals(userRole)) {
                showLibrarianOnlineBookActions(book);
            } else {
                showStudentOnlineBookActions(book);
            }
        }
    }


    private void showLibrarianLocalBookActions(Book book, int position) {
        final String[] options = {"Edit", "Delete", "Toggle Borrow Status"};
        new AlertDialog.Builder(context)
                .setTitle("Librarian Actions")
                .setItems(options, (dialog, which) -> {
                    if (which == 0) {
                        showEditDialog(book, position);
                    } else if (which == 1) {
                        showDeleteDialog(book, position);
                    } else if (which == 2) {
                        toggleBorrowStatus(book, position);
                    }
                })
                .show();
    }

    private void showStudentLocalBookActions(Book book, int position) {

        final String[] options = {"Toggle Borrow Status"};
        new AlertDialog.Builder(context)
                .setTitle(book.getTitle())
                .setItems(options, (dialog, which) -> {
                    if (which == 0) {
                        toggleBorrowStatus(book, position);
                    }
                })
                .show();
    }

    private void showLibrarianOnlineBookActions(Book book) {
        new AlertDialog.Builder(context)
                .setTitle("Add to Library?")
                .setMessage("Do you want to add '" + book.getTitle() + "' to your local library?")
                .setPositiveButton("Yes, Add", (dialog, which) -> {
                    dbHelper.addBook(book);
                    Toast.makeText(context, "Book added to library!", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void showStudentOnlineBookActions(Book book) {
        new AlertDialog.Builder(context)
                .setTitle("Request Book?")
                .setMessage("Do you want to request that the librarian add '" + book.getTitle() + "'?")
                .setPositiveButton("Yes, Request", (dialog, which) -> {
                    dbHelper.addRequest(book.getTitle(), book.getAuthor());
                    Toast.makeText(context, "Request sent to the librarian!", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }


    private void toggleBorrowStatus(Book book, int position) {
        int newStatus = (book.getAvailable() == 1) ? 0 : 1;
        dbHelper.updateBookStatus(book.getId(), newStatus);
        book.setAvailable(newStatus);
        notifyItemChanged(position);

        String statusText = (newStatus == 1) ? "returned" : "borrowed";
        Toast.makeText(context, "Book " + statusText, Toast.LENGTH_SHORT).show();
    }

    private void showDeleteDialog(Book book, int position) {
        new AlertDialog.Builder(context)
                .setTitle("Confirm Delete")
                .setMessage("Are you sure you want to delete '" + book.getTitle() + "'?")
                .setPositiveButton("Delete", (dialog, which) -> {
                    dbHelper.deleteBook(book.getId());
                    bookList.remove(position);
                    notifyItemRemoved(position);
                    Toast.makeText(context, "Book deleted", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void showEditDialog(Book book, int position) {
        View view = LayoutInflater.from(context).inflate(R.layout.dialog_edit_book, null);
        final EditText etEditTitle = view.findViewById(R.id.etEditTitle);
        final EditText etEditAuthor = view.findViewById(R.id.etEditAuthor);
        final EditText etEditYear = view.findViewById(R.id.etEditYear);

        // Pre-fill the fields with the book's current data
        etEditTitle.setText(book.getTitle());
        etEditAuthor.setText(book.getAuthor());
        etEditYear.setText(String.valueOf(book.getYear()));

        new AlertDialog.Builder(context)
                .setTitle("Edit Book")
                .setView(view)
                .setPositiveButton("Save", (dialog, which) -> {
                    String newTitle = etEditTitle.getText().toString().trim();
                    String newAuthor = etEditAuthor.getText().toString().trim();
                    int newYear = Integer.parseInt(etEditYear.getText().toString().trim());
                    
                    dbHelper.updateBook(book.getId(), newTitle, newAuthor, newYear);
                    
                    // Update the book object in the list
                    book.setTitle(newTitle);
                    book.setAuthor(newAuthor);
                    book.setYear(newYear);
                    
                    notifyItemChanged(position);
                    Toast.makeText(context, "Book updated", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }


    @Override
    public int getItemCount() {
        return bookList.size();
    }

    public void filter(String text) {
        bookList.clear();
        if (text.isEmpty()) {
            bookList.addAll(bookListFull);
        } else {
            text = text.toLowerCase(Locale.getDefault());
            for (Book item : bookListFull) {
                if (item.getTitle().toLowerCase(Locale.getDefault()).contains(text) || 
                    item.getAuthor().toLowerCase(Locale.getDefault()).contains(text)) {
                    bookList.add(item);
                }
            }
        }
        notifyDataSetChanged();
    }

    static class BookViewHolder extends RecyclerView.ViewHolder {
        TextView tvBookTitle, tvBookAuthor, tvBookYear, tvBookStatus, tvBookSource;

        public BookViewHolder(@NonNull View itemView) {
            super(itemView);
            tvBookTitle = itemView.findViewById(R.id.tvBookTitle);
            tvBookAuthor = itemView.findViewById(R.id.tvBookAuthor);
            tvBookYear = itemView.findViewById(R.id.tvBookYear);
            tvBookStatus = itemView.findViewById(R.id.tvBookStatus);
            tvBookSource = itemView.findViewById(R.id.tvBookSource);
        }
    }

    private void setupLocalBookView(BookViewHolder holder, Book book) {
        holder.tvBookSource.setText(book.getSource());
        holder.tvBookSource.setBackgroundColor(Color.parseColor("#808080")); // Gray for Local
        holder.tvBookStatus.setVisibility(View.VISIBLE);
        holder.tvBookYear.setVisibility(View.VISIBLE);
        holder.tvBookYear.setText("Year: " + book.getYear());

        if (book.getAvailable() == 1) {
            holder.tvBookStatus.setText("Available");
            holder.tvBookStatus.setTextColor(Color.parseColor("#008000")); // Green
        } else {
            holder.tvBookStatus.setText("Borrowed");
            holder.tvBookStatus.setTextColor(Color.RED);
        }
    }

    private void setupOnlineBookView(BookViewHolder holder, Book book) {
        holder.tvBookSource.setText(book.getSource());
        holder.tvBookSource.setBackgroundColor(Color.parseColor("#4682B4")); // Blue for Online
        holder.tvBookStatus.setVisibility(View.GONE); // Online books don't have a status
        holder.tvBookYear.setVisibility(View.VISIBLE);
        holder.tvBookYear.setText("Published: " + book.getYear());
    }
}