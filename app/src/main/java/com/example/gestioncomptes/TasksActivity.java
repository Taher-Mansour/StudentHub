package com.example.gestioncomptes;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.gestioncomptes.models.Task;

import java.util.ArrayList;

public class TasksActivity extends AppCompatActivity {

    private RecyclerView rvTasks;
    private TextView tvEmptyTasks;
    private Button btnAddTask;

    private DatabaseHelper databaseHelper;
    private TaskAdapter taskAdapter;

    private int userId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_tasks);

        userId = getIntent().getIntExtra("USER_ID", -1);

        databaseHelper = new DatabaseHelper(this);

        rvTasks = findViewById(R.id.rvTasks);
        tvEmptyTasks = findViewById(R.id.tvEmptyTasks);
        btnAddTask = findViewById(R.id.btnAddTask);

        rvTasks.setLayoutManager(new LinearLayoutManager(this));

        btnAddTask.setOnClickListener(v -> {
            Intent intent = new Intent(TasksActivity.this, AddTaskActivity.class);
            intent.putExtra("USER_ID", userId);
            startActivity(intent);
        });

        afficherTaches();
    }

    @Override
    protected void onResume() {
        super.onResume();

        if (databaseHelper != null && rvTasks != null) {
            afficherTaches();
        }
    }

    private void afficherTaches() {

        if (userId == -1) {
            rvTasks.setVisibility(View.GONE);
            tvEmptyTasks.setVisibility(View.VISIBLE);
            tvEmptyTasks.setText(R.string.user_not_found);
            return;
        }

        ArrayList<Task> tasks =
                databaseHelper.getTasksByUserId(userId);

        if (tasks.isEmpty()) {

            rvTasks.setVisibility(View.GONE);
            tvEmptyTasks.setVisibility(View.VISIBLE);
            tvEmptyTasks.setText(R.string.no_tasks_registered);

        } else {

            rvTasks.setVisibility(View.VISIBLE);
            tvEmptyTasks.setVisibility(View.GONE);

            taskAdapter = new TaskAdapter(tasks, userId);
            rvTasks.setAdapter(taskAdapter);
        }
    }
}