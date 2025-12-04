package com.example.libraryapplication;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.ArrayList;

public class RequestAdapter extends RecyclerView.Adapter<RequestAdapter.RequestViewHolder> {

    private Context context;
    private ArrayList<Book> requestList;
    private DatabaseHelper dbHelper;

    public RequestAdapter(Context context, ArrayList<Book> requestList, DatabaseHelper dbHelper) {
        this.context = context;
        this.requestList = requestList;
        this.dbHelper = dbHelper;
    }

    @NonNull
    @Override
    public RequestViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_request, parent, false);
        return new RequestViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull RequestViewHolder holder, int position) {
        Book currentRequest = requestList.get(position);

        holder.tvRequestTitle.setText(currentRequest.getTitle());
        holder.tvRequestAuthor.setText("by " + currentRequest.getAuthor());

        holder.btnApprove.setOnClickListener(v -> {
            Book bookToAdd = new Book(currentRequest.getTitle(), currentRequest.getAuthor(), 0);
            dbHelper.addBook(bookToAdd);

            dbHelper.deleteRequest(currentRequest.getId());

            requestList.remove(position);
            notifyItemRemoved(position);
            notifyItemRangeChanged(position, requestList.size());

            Toast.makeText(context, "Book approved and added to library!", Toast.LENGTH_SHORT).show();
        });

        holder.btnDismiss.setOnClickListener(v -> {
            dbHelper.deleteRequest(currentRequest.getId());

            requestList.remove(position);
            notifyItemRemoved(position);
            notifyItemRangeChanged(position, requestList.size());

            Toast.makeText(context, "Request dismissed.", Toast.LENGTH_SHORT).show();
        });
    }

    @Override
    public int getItemCount() {
        return requestList.size();
    }

    static class RequestViewHolder extends RecyclerView.ViewHolder {
        TextView tvRequestTitle, tvRequestAuthor;
        Button btnApprove, btnDismiss;

        public RequestViewHolder(@NonNull View itemView) {
            super(itemView);
            tvRequestTitle = itemView.findViewById(R.id.tvRequestTitle);
            tvRequestAuthor = itemView.findViewById(R.id.tvRequestAuthor);
            btnApprove = itemView.findViewById(R.id.btnApprove);
            btnDismiss = itemView.findViewById(R.id.btnDismiss);
        }
    }
}
