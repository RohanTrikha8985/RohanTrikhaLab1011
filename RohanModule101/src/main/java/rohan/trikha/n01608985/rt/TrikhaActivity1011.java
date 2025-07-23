// Rohan Trikha N01608985
package rohan.trikha.n01608985.rt;

import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import androidx.core.splashscreen.SplashScreen;

public class TrikhaActivity1011 extends AppCompatActivity {

    SplashScreen splashScreen;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        splashScreen = SplashScreen.installSplashScreen(this);
        setContentView(R.layout.activity_main);

        // Keep splash screen on screen for exactly 5 seconds
        final long splashDuration = 5000;
        long startTime = System.currentTimeMillis();
        splashScreen.setKeepOnScreenCondition(() ->
                System.currentTimeMillis() - startTime < splashDuration
        );


        BottomNavigationView bottomNavigationView = findViewById(R.id.bottomNavigationView);

        Fragment firstFragment = new Ro1hanFragment();
        Fragment secondFragment = new Tr2khaFragment();
        Fragment thirdFragment = new N013608985Fragment();
        Fragment fourthFragment = new R4TFragment();
        Fragment fifthFragment = new RTNRFragment();

        //Set the default opening fragment to the homefragment
        getSupportFragmentManager()
                .beginTransaction()
                .replace(R.id.rohFragment, firstFragment)
                .commit();

        bottomNavigationView.setOnItemSelectedListener(item -> {
            Fragment selectedFrag = null;

            if (item.getItemId() == R.id.rohRoh1an) {
                selectedFrag = firstFragment;
            } else if (item.getItemId() == R.id.rohTri2kha) {
                selectedFrag = secondFragment;
            } else if (item.getItemId() == R.id.rohN01608985) {
                selectedFrag = thirdFragment;
            } else if (item.getItemId() == R.id.rohR4T) {
                selectedFrag = fourthFragment;
            } else if (item.getItemId() == R.id.rohRTNR) {
                selectedFrag = fifthFragment;
            }
            // Set the current tab to whatever the tab is switched to after the if-else block
            if (selectedFrag != null) {
                getSupportFragmentManager()
                        .beginTransaction()
                        .replace(R.id.rohFragment, selectedFrag)
                        .commit();
                        return true;
            }
            return false;
        });
    }
}
