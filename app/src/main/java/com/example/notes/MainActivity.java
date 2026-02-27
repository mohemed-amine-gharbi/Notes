package com.example.notes;

import android.content.DialogInterface;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.Button;
import android.widget.ListView;
import android.widget.Toast;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import java.util.List;

public class MainActivity extends AppCompatActivity implements NoteAdapter.OnNoteClickListener {

    private ListView noteListView;
    private Button newNoteButton;
    private Button trashButton;

    private NoteAdapter adapter;
    private DatabaseHelper databaseHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        noteListView = findViewById(R.id.noteListView);
        newNoteButton = findViewById(R.id.newNoteButton);
        trashButton = findViewById(R.id.trashButton);

        databaseHelper = new DatabaseHelper(this);

        // Charger les notes depuis la base de données
        List<Note> notes = fetchNotesFromDatabase();
        adapter = new NoteAdapter(this, notes, this);
        noteListView.setAdapter(adapter);

        newNoteButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intent = new Intent(MainActivity.this, NoteDetailActivity.class);
                startActivity(intent);
            }
        });

        trashButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intent = new Intent(MainActivity.this, TrashActivity.class);
                startActivity(intent);
            }
        });

        noteListView.setOnItemLongClickListener(new AdapterView.OnItemLongClickListener() {
            @Override
            public boolean onItemLongClick(AdapterView<?> adapterView, View view, int position, long id) {
                showDeleteDialog(position);
                return true;
            }
        });
    }

    private List<Note> fetchNotesFromDatabase() {
        return databaseHelper.getAllNotes();
    }

    private void showDeleteDialog(final int position) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setMessage("Are you sure you want to delete this note?")
                .setPositiveButton("Move to Trash", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialogInterface, int i) {
                        Note noteToDelete = adapter.getItem(position);
                        boolean moved = databaseHelper.moveNoteToTrash(noteToDelete.getId());
                        if (moved) {
                            adapter.remove(noteToDelete);
                            adapter.notifyDataSetChanged();
                            showToast("Note moved to trash");
                        } else {
                            showToast("Error moving note to trash");
                        }
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void showToast(String message) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
    }

    @Override
    public void onNoteClick(Note note) {
        Intent intent = new Intent(MainActivity.this, NoteDetailActivity.class);
        intent.putExtra("noteId", note.getId());
        startActivity(intent);
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Refresh notes when coming back from NoteDetail or Trash
        adapter.clear();
        adapter.addAll(fetchNotesFromDatabase());
        adapter.notifyDataSetChanged();
    }
}
