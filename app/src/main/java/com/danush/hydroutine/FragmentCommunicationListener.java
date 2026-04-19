package com.danush.hydroutine;

public interface FragmentCommunicationListener {
    void onDataChanged();
    void showMessage(String message);
    void onGoalAchieved();
    void onStreakUpdated(int newStreak);
}




