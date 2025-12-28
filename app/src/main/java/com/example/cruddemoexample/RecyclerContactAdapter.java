package com.example.cruddemoexample;

import android.app.AlertDialog;
import android.app.Dialog;
import android.content.Context;
import android.content.DialogInterface;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;

public class RecyclerContactAdapter extends RecyclerView.Adapter<RecyclerContactAdapter.ViewHolder> {

    Context context;
    ArrayList<ContactModel> arrContacts;
    DatabaseHelper dbHelper;

    RecyclerContactAdapter(Context context, ArrayList<ContactModel> arrContacts, DatabaseHelper dbHelper) {
        this.context = context;
        this.arrContacts = arrContacts;
        this.dbHelper = dbHelper;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.contact_raw, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(ViewHolder holder, int position) {
        ContactModel contact = arrContacts.get(position);
        holder.textName.setText(contact.name);
        holder.textNumber.setText(contact.number);

        holder.llRaw.setOnClickListener(v -> {
            Dialog dialog = new Dialog(context);
            dialog.setContentView(R.layout.add_update_layout);

            EditText edName = dialog.findViewById(R.id.edName);
            EditText edNumber = dialog.findViewById(R.id.edNumber);
            Button btnAction = dialog.findViewById(R.id.btnAction);
            TextView txtTitle = dialog.findViewById(R.id.txtTitle);

            txtTitle.setText("Update Contact");
            btnAction.setText("Update");

            edName.setText(contact.name);
            edNumber.setText(contact.number);

            btnAction.setOnClickListener(view -> {
                String name = edName.getText().toString().trim();
                String number = edNumber.getText().toString().trim();

                if (name.isEmpty() || number.isEmpty()) {
                    Toast.makeText(context, "Enter valid data", Toast.LENGTH_SHORT).show();
                    return;
                }

                boolean updated = dbHelper.updateContact(contact.id, name, number);
                if (updated) {
                    arrContacts.clear();
                    arrContacts.addAll(dbHelper.getAllContacts());
                    notifyDataSetChanged();
                    Toast.makeText(context, "Contact updated", Toast.LENGTH_SHORT).show();
                    dialog.dismiss();
                } else {
                    Toast.makeText(context, "Failed to update", Toast.LENGTH_SHORT).show();
                }
            });

            dialog.show();
        });

        holder.icDelete.setOnClickListener(v -> {
            AlertDialog.Builder builder = new AlertDialog.Builder(context)
                    .setTitle("Delete Contact")
                    .setMessage("Are you sure you want to delete this contact?")
                    .setIcon(R.drawable.outline_delete_24)
                    .setPositiveButton("Yes", (dialog, which) -> {
                        boolean deleted = dbHelper.deleteContact(contact.id);
                        if (deleted) {
                            arrContacts.remove(position);
                            notifyItemRemoved(position);
                            Toast.makeText(context, "Contact deleted", Toast.LENGTH_SHORT).show();
                        } else {
                            Toast.makeText(context, "Failed to delete", Toast.LENGTH_SHORT).show();
                        }
                    })
                    .setNegativeButton("No", null);
            builder.show();
        });
    }

    @Override
    public int getItemCount() {
        return arrContacts.size();
    }

    public class ViewHolder extends RecyclerView.ViewHolder {
        TextView textName, textNumber;
        LinearLayout llRaw;
        ImageButton icDelete;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            textName = itemView.findViewById(R.id.textName);
            textNumber = itemView.findViewById(R.id.textNumber);
            llRaw = itemView.findViewById(R.id.llRaw);
            icDelete = itemView.findViewById(R.id.icDelete);
        }
    }
}
