package com.example.notes;

import android.content.DialogInterface;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.Button;
import android.widget.ListView;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import java.util.List;

public class TrashActivity extends AppCompatActivity {

    private ListView trashListView;
    private Button emptyTrashButton;
    private DatabaseHelper databaseHelper;
    private NoteAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_trash);

        trashListView = findViewById(R.id.trashListView);
        emptyTrashButton = findViewById(R.id.emptyTrashButton);
        databaseHelper = new DatabaseHelper(this);

        loadTrashedNotes();

        emptyTrashButton.setOnClickListener(v -> showEmptyTrashDialog());

        trashListView.setOnItemClickListener((parent, view, position, id) -> {
            Note note = adapter.getItem(position);
            showRestoreDialog(note.getId(), position);
        });
    }

    private void loadTrashedNotes() {
        List<Note> trashedNotes = databaseHelper.getTrashedNotes();
        adapter = new NoteAdapter(this, trashedNotes, null);
        trashListView.setAdapter(adapter);
    }

    private void showRestoreDialog(final long noteId, final int position) {
        new AlertDialog.Builder(this)
                .setTitle("Restore Note")
                .setMessage("Do you want to restore this note or delete it permanently?")
                .setPositiveButton("Restore", (dialog, which) -> {
                    if (databaseHelper.restoreFromTrash(noteId)) {
                        adapter.remove(adapter.getItem(position));
                        adapter.notifyDataSetChanged();
                        showToast("Note restored");
                    }
                })
                .setNegativeButton("Delete Permanently", (dialog, which) -> {
                    if (databaseHelper.permanentlyDeleteFromTrash(noteId)) {
                        adapter.remove(adapter.getItem(position));
                        adapter.notifyDataSetChanged();
                        showToast("Note deleted permanently");
                    }
                })
                .setNeutralButton("Cancel", null)
                .show();
    }

    private void showEmptyTrashDialog() {
        new AlertDialog.Builder(this)
                .setTitle("Empty Trash")
                .setMessage("Are you sure you want to permanently delete all notes in trash?")
                .setPositiveButton("Delete All", (dialog, which) -> {
                    if (databaseHelper.emptyTrash()) {
                        adapter.clear();
                        adapter.notifyDataSetChanged();
                        showToast("Trash emptied");
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void showToast(String message) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
    }
}