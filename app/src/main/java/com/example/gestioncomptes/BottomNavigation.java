package com.example.gestioncomptes;

import android.content.Intent;
import android.view.View;
import android.widget.Toast;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

public final class BottomNavigation {
    public static final int TAB_HOME = 0;
    public static final int TAB_SUBJECTS = 1;
    public static final int TAB_TASKS = 2;
    public static final int TAB_ARCHIVES = 3;
    public static final int TAB_CALENDAR = 4;

    private BottomNavigation() { }

    public static void configure(AppCompatActivity activity, int selectedTab) {
        int userId = activity.getIntent().getIntExtra("USER_ID", -1);
        configureItem(activity, R.id.navHome, R.id.iconNavHome, R.id.labelNavHome,
                HomeActivity.class, TAB_HOME, selectedTab, userId);
        configureItem(activity, R.id.navMatieres, R.id.iconNavMatieres, R.id.labelNavMatieres,
                SubjectsActivity.class, TAB_SUBJECTS, selectedTab, userId);
        configureItem(activity, R.id.navTaches, R.id.iconNavTaches, R.id.labelNavTaches,
                TasksActivity.class, TAB_TASKS, selectedTab, userId);
        configureItem(activity, R.id.navArchives, R.id.iconNavArchives, R.id.labelNavArchives,
                ArchivesActivity.class, TAB_ARCHIVES, selectedTab, userId);
        configureItem(activity, R.id.navCalendar, R.id.iconNavCalendar, R.id.labelNavCalendar,
                MonthlyCalendarActivity.class, TAB_CALENDAR, selectedTab, userId);
        View profile = activity.findViewById(R.id.navProfil);
        ImageView profileIcon = activity.findViewById(R.id.iconNavProfil);
        TextView profileLabel = activity.findViewById(R.id.labelNavProfil);
        int profileTint = activity.getColor(R.color.text_secondary);
        profileIcon.setColorFilter(profileTint);
        profileLabel.setTextColor(profileTint);
        profile.setContentDescription(profileLabel.getText());
        profile.setOnClickListener(view -> Toast.makeText(
                activity, R.string.profile_section, Toast.LENGTH_SHORT).show());
    }

    private static void configureItem(
            AppCompatActivity activity,
            int itemId,
            int iconId,
            int labelId,
            Class<? extends AppCompatActivity> destination,
            int tab,
            int selectedTab,
            int userId
    ) {
        View item = activity.findViewById(itemId);
        ImageView icon = activity.findViewById(iconId);
        TextView label = activity.findViewById(labelId);
        boolean selected = tab == selectedTab;
        int tint = activity.getColor(selected ? R.color.brand_primary : R.color.text_secondary);

        icon.setColorFilter(tint);
        label.setTextColor(tint);
        label.setTypeface(null, selected ? android.graphics.Typeface.BOLD : android.graphics.Typeface.NORMAL);
        item.setContentDescription(label.getText());
        item.setSelected(selected);
        item.setOnClickListener(view -> {
            if (selected || userId < 0) return;
            Intent intent = new Intent(activity, destination);
            intent.putExtra("USER_ID", userId);
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
            activity.startActivity(intent);
        });
    }
}
