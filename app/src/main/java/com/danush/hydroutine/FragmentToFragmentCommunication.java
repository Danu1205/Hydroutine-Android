package com.danush.hydroutine;

import android.os.Bundle;
import androidx.fragment.app.Fragment;

/**
 * Demonstration of Fragment-to-Fragment Communication Methods
 * 
 * This class shows different ways fragments can communicate with each other
 * and with activities in Android.
 */
public class FragmentToFragmentCommunication {

    /**
     * METHOD 1: Activity as Mediator (Current Implementation)
     * - Fragments communicate through the hosting Activity
     * - Activity implements FragmentCommunicationListener interface
     * - Fragments call activity methods which then notify other fragments
     * 
     * Example: DashboardFragment -> MainActivity -> HistoryFragment
     */
    public static void method1_ActivityMediator() {
        // DashboardFragment calls:
        // communicationListener.onGoalAchieved();
        // 
        // MainActivity receives and forwards to:
        // historyFragment.onGoalAchieved();
    }

    /**
     * METHOD 2: SharedPreferences (Current Implementation)
     * - Fragments read/write to SharedPreferences
     * - Other fragments listen for changes
     * - Simple but not real-time
     * 
     * Example: DashboardFragment writes streak, HistoryFragment reads it
     */
    public static void method2_SharedPreferences() {
        // DashboardFragment:
        // prefs.edit().putInt("current_streak", streak).apply();
        // 
        // HistoryFragment:
        // int streak = prefs.getInt("current_streak", 0);
    }

    /**
     * METHOD 3: Interface Callbacks (Current Implementation)
     * - Activity implements communication interface
     * - Fragments attach to activity and call interface methods
     * - Activity forwards calls to other fragments
     * 
     * Example: Fragment -> Activity -> Other Fragment
     */
    public static void method3_InterfaceCallbacks() {
        // Fragment implements onAttach() to get listener
        // Fragment calls listener.onDataChanged()
        // Activity forwards to other fragments
    }

    /**
     * METHOD 4: Fragment Manager (Alternative)
     * - Direct fragment-to-fragment communication
     * - Find fragments by tag and call methods directly
     * - More direct but tightly coupled
     */
    public static void method4_FragmentManager(Fragment currentFragment) {
        // Find other fragment by tag
        // Find other fragment by tag
        Fragment otherFragment = currentFragment.getParentFragmentManager()
            .findFragmentByTag("history_fragment");
        
        if (otherFragment instanceof HistoryFragment) {
            ((HistoryFragment) otherFragment).refreshData();
        }
    }

    /**
     * METHOD 5: Event Bus (Alternative - requires library)
     * - Use libraries like EventBus or RxJava
     * - Fragments post events, others subscribe
     * - Decoupled but requires external dependency
     */
    public static void method5_EventBus() {
        // EventBus.getDefault().post(new GoalAchievedEvent());
        // Other fragments subscribe to GoalAchievedEvent
    }

    /**
     * METHOD 6: ViewModel (Modern Approach)
     * - Use Android Architecture Components
     * - Shared ViewModel between fragments
     * - Reactive data binding
     */
    public static void method6_ViewModel() {
        // SharedViewModel sharedViewModel = new ViewModelProvider(requireActivity()).get(SharedViewModel.class);
        // sharedViewModel.getGoalAchieved().observe(this, goalAchieved -> { ... });
    }

    /**
     * METHOD 7: Bundle Arguments (Simple)
     * - Pass data through fragment arguments
     * - Set arguments when creating fragments
     * - One-time data transfer
     */
    public static void method7_BundleArguments() {
        Bundle args = new Bundle();
        args.putInt("streak", 5);
        args.putBoolean("goal_achieved", true);
        
        Fragment fragment = new HistoryFragment();
        fragment.setArguments(args);
    }
}




