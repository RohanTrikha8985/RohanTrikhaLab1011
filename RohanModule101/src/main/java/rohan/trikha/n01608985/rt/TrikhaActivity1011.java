// Rohan Trikha N01608985
package rohan.trikha.n01608985.rt;

import android.Manifest;
import android.annotation.SuppressLint;
import android.content.ActivityNotFoundException;
import android.content.ContentResolver;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.database.Cursor;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.ContactsContract;
import android.provider.Settings;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.Toast;

import androidx.appcompat.widget.Toolbar;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import androidx.core.splashscreen.SplashScreen;

public class TrikhaActivity1011 extends AppCompatActivity {

    private final int REQUEST_CONTACT_PERMS = 1;
    SplashScreen splashScreen;

    private boolean hasRequestedContactsPermsBefore= false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        splashScreen = SplashScreen.installSplashScreen(this);
        setContentView(R.layout.activity_main);

        // Keep splash screen on screen for exactly 5 seconds
        final long splashDuration = 500;
        long startTime = System.currentTimeMillis();
        splashScreen.setKeepOnScreenCondition(() ->
                System.currentTimeMillis() - startTime < splashDuration
        );

        Toolbar toolbar = findViewById(R.id.rohToolbar);
        setSupportActionBar(toolbar);
        toolbar.setTitle("RohanLab1011");


        BottomNavigationView bottomNavigationView = findViewById(R.id.rohBottomNavigationView);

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

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu,menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == R.id.rohContacts) {
            checkPermission();
            return true;
        }
        return super.onOptionsItemSelected(item); // pass unhandled items up

    }

    private void checkPermission() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.READ_CONTACTS)
                != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.READ_CONTACTS},
                    REQUEST_CONTACT_PERMS);
        } else {
            openContacts();
        }
    }

    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        super.onRequestPermissionsResult(requestCode,permissions,grantResults);
        if (requestCode == REQUEST_CONTACT_PERMS) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                openContacts();
            } else if (!hasRequestedContactsPermsBefore){ // if First time requesting perms
                hasRequestedContactsPermsBefore = true;
                Toast.makeText(this, "Permission Denied", Toast.LENGTH_LONG).show();
            } else {
                openAppSettings();
            }
        }

    }

    private void openAppSettings() {
        Intent intent = new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS);
        Uri uri = Uri.fromParts("package",getPackageName(),null);
        intent.setData(uri);
        startActivity(intent);
    }

    private void openContacts() {
        Intent intent = new Intent(Intent.ACTION_VIEW,ContactsContract.Contacts.CONTENT_URI);
        startActivity(intent);
        getContacts();
    }

    private int getContacts() {
        ContentResolver contentResolver = getContentResolver();
        Cursor cursor = null;
        int contactCount = 0;

        try {
            cursor = contentResolver.query(
                    ContactsContract.Contacts.CONTENT_URI,
                    null,
                    null,
                    null,
                    null);

            if (cursor != null) {
                contactCount = cursor.getCount();
                Toast.makeText(this,"Contacts: " + contactCount, Toast.LENGTH_LONG).show();
            }


        } finally {
            if (cursor != null) {
                cursor.close();
            }
        }
        return contactCount;
    }
}
