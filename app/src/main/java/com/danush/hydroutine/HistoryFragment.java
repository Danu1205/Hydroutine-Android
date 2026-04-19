package com.danush.hydroutine;

import android.content.Context;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.net.Uri;
import android.graphics.Color;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import java.util.Calendar;
import java.util.HashMap;
import java.util.Map;

public class HistoryFragment extends Fragment {

    private FragmentCommunicationListener communicationListener;

    @Override
    public void onAttach(@NonNull Context context) {
        super.onAttach(context);
        if (context instanceof FragmentCommunicationListener) {
            communicationListener = (FragmentCommunicationListener) context;
        }
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {

        View view = inflater.inflate(R.layout.fragment_history, container, false);

        refreshUI(view);

        return view;
    }

    // ---------------------------------------------------------------
    // PUBLIC: Called when Dashboard updates or new drink is added
    // ---------------------------------------------------------------
    public void refreshData() {
        if (getView() != null) refreshUI(getView());
    }

    // ---------------------------------------------------------------
    // MAIN UI REFRESH FUNCTION
    // ---------------------------------------------------------------
    private void refreshUI(View view) {
        LinearLayout weeklyCompletion = view.findViewById(R.id.weekly_completion);
        LinearLayout reportSection = view.findViewById(R.id.report_section);

        weeklyCompletion.removeAllViews();
        reportSection.removeAllViews();

        SharedPreferences prefs =
                requireContext().getSharedPreferences("hydroutine_prefs", Context.MODE_PRIVATE);
        int target = prefs.getInt("daily_target_ml", 2000);

        // Fetch 7-day data
        int[] weeklyData = getLast7DaysIntake();

        // Build circles UI
        showWeeklyCircles(weeklyCompletion, weeklyData, target);

        // Generate report stats
        int weeklyAvg = calculateAverage(weeklyData);
        int completionRate = (int)((weeklyAvg * 100f) / Math.max(target, 1));
        int frequency = calculateFrequency(weeklyData);

        addReportItem(reportSection, "Weekly average",
                weeklyAvg + " ml/day", Color.parseColor("#4CAF50"));
        addReportItem(reportSection, "Monthly average",
                weeklyAvg + " ml/day", Color.parseColor("#2196F3"));
        addReportItem(reportSection, "Average completion",
                completionRate + "%", Color.parseColor("#FF9800"));
        addReportItem(reportSection, "Drink frequency",
                frequency + " times/day", Color.parseColor("#F44336"));
    }

    // ---------------------------------------------------------------
    // QUERY: FETCH REAL WATER INTAKE FROM SQLITE (LAST 7 DAYS)
    // ---------------------------------------------------------------
    private int[] getLast7DaysIntake() {

        int[] result = new int[7];

        long now = System.currentTimeMillis();
        long sevenDaysAgo = now - (7L * 24 * 60 * 60 * 1000);

        Uri uri = WaterIntakeContract.IntakeEntry.CONTENT_URI;

        String[] projection = {
                WaterIntakeContract.IntakeEntry.COLUMN_AMOUNT,
                WaterIntakeContract.IntakeEntry.COLUMN_TIMESTAMP
        };

        String selection = WaterIntakeContract.IntakeEntry.COLUMN_TIMESTAMP + " >= ?";
        String[] selectionArgs = {String.valueOf(sevenDaysAgo)};

        Cursor cursor = null;

        try {
            cursor = requireContext()
                    .getContentResolver()
                    .query(uri, projection, selection, selectionArgs,
                            WaterIntakeContract.IntakeEntry.COLUMN_TIMESTAMP + " ASC");

            if (cursor == null) return result;

            Map<Integer, Integer> dayTotals = new HashMap<>();

            Calendar c = Calendar.getInstance();

            while (cursor.moveToNext()) {

                int amt = cursor.getInt(0);
                long timestamp = cursor.getLong(1);

                c.setTimeInMillis(timestamp);
                int dayIndex = c.get(Calendar.DAY_OF_WEEK) - 1; // 0 = Sunday

                if (!dayTotals.containsKey(dayIndex))
                    dayTotals.put(dayIndex, 0);

                dayTotals.put(dayIndex, dayTotals.get(dayIndex) + amt);
            }

            for (int i = 0; i < 7; i++) {
                result[i] = dayTotals.getOrDefault(i, 0);
            }

        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            if (cursor != null) cursor.close();
        }

        return result;
    }

    // ---------------------------------------------------------------
    // UI — WEEKLY CIRCLES
    // ---------------------------------------------------------------
    private void showWeeklyCircles(LinearLayout parent, int[] data, int target) {

        String[] days = {"Sun", "Mon", "Tue", "Wed", "Thu", "Fri", "Sat"};

        for (int i = 0; i < 7; i++) {

            TextView dayCircle = new TextView(requireContext());
            dayCircle.setText(days[i]);
            dayCircle.setTextColor(Color.WHITE);
            dayCircle.setTextSize(12);
            dayCircle.setPadding(16, 16, 16, 16);

            boolean success = data[i] >= (target * 0.8);

            dayCircle.setBackgroundColor(
                    success ? Color.parseColor("#1E88E5")
                            : Color.parseColor("#666666")
            );

            LinearLayout.LayoutParams p =
                    new LinearLayout.LayoutParams(120, 120);
            p.setMargins(8, 0, 8, 0);
            dayCircle.setLayoutParams(p);

            parent.addView(dayCircle);
        }
    }

    // ---------------------------------------------------------------
    // UTILS
    // ---------------------------------------------------------------
    private int calculateAverage(int[] arr) {
        int sum = 0;
        for (int v : arr) sum += v;
        return sum / 7;
    }

    private int calculateFrequency(int[] arr) {
        int total = 0;
        for (int v : arr) total += (v / 250); // assume 250ml per drink
        return total / 7;
    }

    private void addReportItem(LinearLayout parent, String label,
                               String value, int color) {

        LinearLayout item = new LinearLayout(requireContext());
        item.setOrientation(LinearLayout.HORIZONTAL);
        item.setPadding(0, 12, 0, 12);

        View bullet = new View(requireContext());
        bullet.setBackgroundColor(color);
        bullet.setLayoutParams(new LinearLayout.LayoutParams(20, 20));
        ((LinearLayout.LayoutParams) bullet.getLayoutParams())
                .setMargins(0, 0, 16, 0);

        TextView labelText = new TextView(requireContext());
        labelText.setText(label);
        labelText.setTextColor(Color.parseColor("#333333"));
        labelText.setLayoutParams(
                new LinearLayout.LayoutParams(0,
                        LinearLayout.LayoutParams.WRAP_CONTENT, 1));

        TextView valueText = new TextView(requireContext());
        valueText.setText(value);
        valueText.setTextColor(Color.parseColor("#333333"));
        valueText.setTypeface(null, android.graphics.Typeface.BOLD);

        item.addView(bullet);
        item.addView(labelText);
        item.addView(valueText);
        parent.addView(item);
    }

    public void onGoalAchieved() {
        if (communicationListener != null) {
            communicationListener.showMessage("📊 History updated!");
        }
    }
}
