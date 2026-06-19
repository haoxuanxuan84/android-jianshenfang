package com.example.jianshenfang_client.activity;

import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentTransaction;
import com.example.jianshenfang_client.R;
import com.example.jianshenfang_client.fragment.CourseTabFragment;
import com.example.jianshenfang_client.fragment.HomeFragment;
import com.example.jianshenfang_client.fragment.ProfileTabFragment;
import com.example.jianshenfang_client.fragment.ReservationTabFragment;
import com.google.android.material.bottomnavigation.BottomNavigationView;

public class MainActivity extends AppCompatActivity {

    private BottomNavigationView bottomNav;

    private HomeFragment homeFragment;
    private CourseTabFragment courseTabFragment;
    private ReservationTabFragment reservationTabFragment;
    private ProfileTabFragment profileTabFragment;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        bottomNav = findViewById(R.id.bottom_nav);

        homeFragment = new HomeFragment();
        courseTabFragment = new CourseTabFragment();
        reservationTabFragment = new ReservationTabFragment();
        profileTabFragment = new ProfileTabFragment();

        showFragment(homeFragment);
        bottomNav.setSelectedItemId(R.id.nav_home);

        bottomNav.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.nav_home) showFragment(homeFragment);
            else if (id == R.id.nav_course) showFragment(courseTabFragment);
            else if (id == R.id.nav_reservation) showFragment(reservationTabFragment);
            else if (id == R.id.nav_profile) showFragment(profileTabFragment);
            return true;
        });
    }

    private void showFragment(Fragment fragment) {
        FragmentTransaction transaction = getSupportFragmentManager().beginTransaction();
        if (!fragment.isAdded()) {
            transaction.add(R.id.container, fragment);
        }
        transaction.hide(homeFragment);
        transaction.hide(courseTabFragment);
        transaction.hide(reservationTabFragment);
        transaction.hide(profileTabFragment);
        transaction.show(fragment);
        transaction.commitAllowingStateLoss();
    }
}
