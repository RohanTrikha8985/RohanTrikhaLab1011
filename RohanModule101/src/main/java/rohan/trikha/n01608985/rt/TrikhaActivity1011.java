// Rohan Trikha N01608985
package rohan.trikha.n01608985.rt;

import android.Manifest;
import android.content.ContentResolver;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.database.Cursor;
import android.net.Uri;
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

    private final int REQUEST_CONTACT_PERMS = 1; // Constant used for permission request code
    SplashScreen splashScreen;

    private boolean hasRequestedContactsPermsBefore = false; // Tracks if permission was requested before

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Install and configure splash screen
        splashScreen = SplashScreen.installSplashScreen(this);
        setContentView(R.layout.activity_main);

        // Keep splash screen visible for 5000ms
        final long splashDuration = 5000;
        long startTime = System.currentTimeMillis();
        splashScreen.setKeepOnScreenCondition(() ->
                System.currentTimeMillis() - startTime < splashDuration
        );

        // Set up custom toolbar
        Toolbar toolbar = findViewById(R.id.rohToolbar);
        setSupportActionBar(toolbar);
        toolbar.setTitle(R.string.rohanlab1011);

        // Set up bottom navigation bar
        BottomNavigationView bottomNavigationView = findViewById(R.id.rohBottomNavigationView);

        // Define fragments to switch between
        Fragment firstFragment = new Ro1hanFragment();
        Fragment secondFragment = new Tr2khaFragment();
        Fragment thirdFragment = new N013608985Fragment();
        Fragment fourthFragment = new R4TFragment();
        Fragment fifthFragment = new RTNRFragment();

        // Display the default (first) fragment
        getSupportFragmentManager()
                .beginTransaction()
                .replace(R.id.rohFragment, firstFragment)
                .commit();

        // Handle bottom navigation item selection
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

            // Replace current fragment with selected one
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
        // Inflate top toolbar menu
        getMenuInflater().inflate(R.menu.menu, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        // Handle toolbar item click
        if (item.getItemId() == R.id.rohContacts) {
            checkPermission(); // Check or request permission to read contacts
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    private void checkPermission() {
        // Check if permission is already granted
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.READ_CONTACTS)
                != PackageManager.PERMISSION_GRANTED) {
            // Request permission if not granted
            ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.READ_CONTACTS},
                    REQUEST_CONTACT_PERMS);
        } else {
            openContacts(); // Permission already granted
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);

        if (requestCode == REQUEST_CONTACT_PERMS) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                // User granted permission
                openContacts();
            } else if (!hasRequestedContactsPermsBefore) {
                // First denial: show a toast
                hasRequestedContactsPermsBefore = true;
                Toast.makeText(this, R.string.permission_denied, Toast.LENGTH_LONG).show();
            } else {
                // Second denial: direct user to app settings
                openAppSettings();
            }
        }
    }

    private void openAppSettings() {
        // Open app settings to manually enable permission
        Intent intent = new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS);

        // Create a URI like "package:your.package.name"
        Uri uri = Uri.fromParts("package", getPackageName(), null);

        // Attach the URI to the intent
        intent.setData(uri);

        startActivity(intent); // Launch settings
    }

    private void openContacts() {
        // Open the system Contacts app
        Intent intent = new Intent(Intent.ACTION_VIEW, ContactsContract.Contacts.CONTENT_URI);
        startActivity(intent);

        // Optionally show a toast with number of contacts
        getContacts();
    }

    private int getContacts() {
        // Get the ContentResolver instance which allows access to the Contacts Provider
        ContentResolver contentResolver = getContentResolver();

        Cursor cursor = null;      // Cursor will hold the query results (the contacts data)
        int contactCount = 0;      // Variable to store the total number of contacts found

        try {
            cursor = contentResolver.query(
                    ContactsContract.Contacts.CONTENT_URI,    //The URI for the contacts table
                    null,       // null means return all columns
                    null,       // null means no filter (get all contacts)
                    null,        // not used here because no filter
                    null);      // null means default sort order

            if (cursor != null) {
                // Get the number of rows (contacts) returned by the query
                contactCount = cursor.getCount();

                // Show a Toast with the number of contacts found
                // Note: Make sure your string resource supports concatenation properly
                Toast.makeText(this, getString(R.string.contacts) + contactCount, Toast.LENGTH_LONG).show();
            }
        } finally {
            // Always close the cursor to avoid memory leaks
            if (cursor != null) {
                cursor.close();
            }
        }
        // Return the total number of contacts found
        return contactCount;
    }

}
