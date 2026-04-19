package com.danush.hydroutine;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.net.Uri;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import java.util.Calendar;

public class DashboardFragment extends Fragment {

    private TextView progressText, streakText;
    private WaterLevelView waterView;
    private FragmentCommunicationListener communicationListener;

    @Override
    public void onAttach(@NonNull Context context) {
        super.onAttach(context);
        if (context instanceof FragmentCommunicationListener)
            communicationListener = (FragmentCommunicationListener) context;
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {

        View view = inflater.inflate(R.layout.fragment_dashboard, container, false);

        progressText = view.findViewById(R.id.progress_text);
        streakText = view.findViewById(R.id.streak_text);
        waterView = view.findViewById(R.id.water_view);

        Button addDrink = view.findViewById(R.id.btn_add_drink);
        Button resetBtn = view.findViewById(R.id.btn_reset);

        addDrink.setOnClickListener(v -> openAddDrinkActivity());
        resetBtn.setOnClickListener(v -> resetToday());

        refreshUI();
        return view;
    }

    // -------------------------------------------------------------
    // OPEN AddDrinkActivity
    // -------------------------------------------------------------
    private void openAddDrinkActivity() {
        if (getActivity() instanceof MainActivity) {
            ((MainActivity) getActivity()).startAddDrinkActivity();
        }
    }

    // -------------------------------------------------------------
    // RESET TODAY'S WATER INTAKE (SQLite delete for today's entries)
    // -------------------------------------------------------------
    private void resetToday() {

        long startOfDay = getStartOfDayMillis();

        String selection = WaterIntakeContract.IntakeEntry.COLUMN_TIMESTAMP + " >= ?";
        String[] args = {String.valueOf(startOfDay)};

        requireActivity().getContentResolver().delete(
                WaterIntakeContract.IntakeEntry.CONTENT_URI,
                selection, args
        );

        refreshUI();

        if (communicationListener != null)
            communicationListener.showMessage("Today’s water intake reset");
    }

    // -------------------------------------------------------------
    // REFRESH DASHBOARD UI
    // -------------------------------------------------------------
    public void refreshUI() {

        SharedPreferences prefs = requireContext()
                .getSharedPreferences("hydroutine_prefs", Context.MODE_PRIVATE);

        int target = prefs.getInt("daily_target_ml", 2000);
        int today = getTodayIntakeFromDB();

        int percent = Math.min(100, (int)((today * 100f) / Math.max(target, 1)));

        progressText.setText(percent + "% - " + today + " / " + target + " ml");
        waterView.setFillPercent(percent);

        updateStreak(prefs, percent);

        // Play water sound when the user reaches certain milestones (optional)
        if (percent >= 100 && prefs.getBoolean("sound_enabled", true)) {
            SoundHelper.playNotificationSound(requireContext());
        }
    }

    // -------------------------------------------------------------
    // READ TODAY’S WATER INTAKE FROM SQLITE
    // -------------------------------------------------------------
    private int getTodayIntakeFromDB() {

        long startOfDay = getStartOfDayMillis();

        Uri uri = WaterIntakeContract.IntakeEntry.CONTENT_URI;

        String[] projection = {WaterIntakeContract.IntakeEntry.COLUMN_AMOUNT};
        String selection = WaterIntakeContract.IntakeEntry.COLUMN_TIMESTAMP + " >= ?";
        String[] args = {String.valueOf(startOfDay)};

        Cursor cursor = null;
        int total = 0;

        try {
            cursor = requireActivity().getContentResolver()
                    .query(uri, projection, selection, args, null);

            if (cursor != null) {
                while (cursor.moveToNext()) {
                    total += cursor.getInt(0);
                }
            }
        } finally {
            if (cursor != null) cursor.close();
        }

        return total;
    }

    // -------------------------------------------------------------
    // STREAK UPDATE LOGIC (same as before but SQLite-driven)
    // -------------------------------------------------------------
    private void updateStreak(SharedPreferences prefs, int percent) {

        int streak = prefs.getInt("current_streak", 0);
        boolean achieved = prefs.getBoolean("goal_achieved_today", false);

        if (percent >= 100 && !achieved) {
            streak++;
            prefs.edit()
                    .putInt("current_streak", streak)
                    .putBoolean("goal_achieved_today", true)
                    .apply();

            if (communicationListener != null) {
                communicationListener.onGoalAchieved();
                communicationListener.onStreakUpdated(streak);
            }
        }

        streakText.setText("🔥 " + streak + " day streak");
    }

    // -------------------------------------------------------------
    // GET START OF THE DAY
    // -------------------------------------------------------------
    private long getStartOfDayMillis() {
        Calendar c = Calendar.getInstance();
        c.set(Calendar.HOUR_OF_DAY, 0);
        c.set(Calendar.MINUTE, 0);
        c.set(Calendar.SECOND, 0);
        c.set(Calendar.MILLISECOND, 0);
        return c.getTimeInMillis();
    }

}
