// Rohan Trikha N01608985
package rohan.trikha.n01608985.rt;

// Importing required Android and Google libraries
import static androidx.core.content.ContextCompat.checkSelfPermission;

import android.Manifest;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.media.AudioAttributes;
import android.media.RingtoneManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextClock;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;
import androidx.fragment.app.Fragment;

import com.google.android.gms.ads.AdListener;
import com.google.android.gms.ads.AdRequest;
import com.google.android.gms.ads.AdView;
import com.google.android.gms.ads.LoadAdError;
import com.google.android.gms.ads.MobileAds;
import com.google.android.gms.ads.initialization.InitializationStatus;
import com.google.android.gms.ads.initialization.OnInitializationCompleteListener;
import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;
import com.google.android.material.snackbar.Snackbar;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import android.location.Location;

public class R4TFragment extends Fragment {
    // Constants and variables
    private static final String CHANNEL_ID = "notif"; // Notification channel ID
    private AdView adView; // Ad banner view
    View view; // Root view of the fragment
    static int count = 0; // Click count on ad
    double longitude, latitude; // Coordinates
    private boolean isFirstLocationRequest = true; // Flag for first location permission request
    private boolean isFirstNotificationRequest = true; // Flag for first notification permission request
    private FusedLocationProviderClient fusedLocationClient; // Client to access location

    // Called when fragment UI is being created
    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        createNotificationChannel(); // Set up notification channel

        view = inflater.inflate(R.layout.fragment_r4_t, container, false); // Inflate the layout

        // Initialize fused location service
        fusedLocationClient = LocationServices.getFusedLocationProviderClient(requireContext());

        // Initialize Google Mobile Ads SDK
        MobileAds.initialize(requireContext(), new OnInitializationCompleteListener() {
            @Override
            public void onInitializationComplete(@NonNull InitializationStatus initializationStatus) {}
        });

        // Setup ad view
        adView = view.findViewById(R.id.rohAdView);
        AdRequest adRequest = new AdRequest.Builder().build(); // Build ad request
        adView.loadAd(adRequest); // Load ad

        // Set up ad listener
        adView.setAdListener(new AdListener() {
            @Override
            public void onAdLoaded() {
                // Ad successfully loaded
                Toast.makeText(requireContext(), R.string.ad_successfully_loaded, Toast.LENGTH_LONG).show();
            }

            @Override
            public void onAdClicked() {
                // Increment click count and show message
                count++;
                Toast.makeText(requireContext(), getString(R.string.rohan_trikha) + count, Toast.LENGTH_LONG).show();
            }

            @Override
            public void onAdFailedToLoad(@NonNull LoadAdError loadAdError) {
                // Ad failed to load
                Toast.makeText(requireContext(), R.string.ad_failed_to_load, Toast.LENGTH_LONG).show();
            }
        });

        // Configure TextClock format
        //TextClock tclock = view.findViewById(R.id.rohTextClock);
        //tclock.setFormat12Hour(getString(R.string.hh_mm_ss));

        // Set current date in TextView
        TextView txtView = view.findViewById(R.id.rohTextView3);
        String currentDate = new SimpleDateFormat(getString(R.string.yyyy_mm_dd), Locale.getDefault()).format(new Date());
        txtView.setText(currentDate);

        // Set up button listener to check location permission
        Button location_button = view.findViewById(R.id.rohButton);
        location_button.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                checkPermission(); // Request location access
            }
        });

        return view; // Return fragment layout
    }

    // Check location permission
    private void checkPermission() {
        if (checkSelfPermission(requireContext(), Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED) {
            accessLocation(); // Permission granted, get location
        } else {
            if (isFirstLocationRequest) {
                locationPermissionLauncher.launch(Manifest.permission.ACCESS_FINE_LOCATION); // First time request
                isFirstLocationRequest = false;
            } else {
                openAppSettings(); // Previously denied, send to settings
            }
        }
    }

    // Open app settings page
    private void openAppSettings() {
        Intent intent = new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS);
        Uri uri = Uri.fromParts("package", requireContext().getPackageName(), null);
        intent.setData(uri);
        startActivity(intent);
    }

    // Handle result of location permission request
    private final ActivityResultLauncher<String> locationPermissionLauncher =
            registerForActivityResult(new ActivityResultContracts.RequestPermission(), isGranted -> {
                if (isGranted) {
                    accessLocation(); // If granted, access location
                } else {
                    // Show snackbar if denied
                    Snackbar snackbar = Snackbar.make(view, R.string.location_permission_denied, Snackbar.LENGTH_INDEFINITE);
                    snackbar.setAction(getString(R.string.dismiss), new View.OnClickListener() {
                        @Override
                        public void onClick(View view) {
                            snackbar.dismiss();
                        }
                    }).show();
                }
            });

    // Handle result of notification permission request
    private final ActivityResultLauncher<String> notificationPermissionLauncher =
            registerForActivityResult(new ActivityResultContracts.RequestPermission(), isGranted -> {
                if (isGranted) {
                    showNotifications(); // If granted, show notification
                } else {
                    // Show snackbar if denied
                    Snackbar snackbar = Snackbar.make(view, R.string.notification_permission_denied, Snackbar.LENGTH_INDEFINITE);
                    snackbar.setAction(getString(R.string.dismiss), new View.OnClickListener() {
                        @Override
                        public void onClick(View view) {
                            snackbar.dismiss();
                        }
                    }).show();
                }
            });

    // Get user location and display Snackbar
    private void accessLocation() {
        if (checkSelfPermission(requireContext(), Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED) {
            fusedLocationClient.getLastLocation().addOnSuccessListener(requireActivity(), location -> {
                if (location != null) {
                    // Save coordinates
                    longitude = location.getLongitude();
                    latitude = location.getLatitude();

                    // Show location in Snackbar
                    Snackbar snackbar = Snackbar.make(view, getString(R.string.latitude) + latitude + "," + getString(R.string.longitude) + longitude, Snackbar.LENGTH_INDEFINITE);
                    snackbar.setAction(getString(R.string.dismiss), new View.OnClickListener() {
                        @Override
                        public void onClick(View view) {
                            snackbar.dismiss();
                        }
                    }).show();

                    requestNotifPermission(); // Ask for notification permission

                }
            }).addOnFailureListener(e -> {
                // Show error if location fails
                Snackbar snackbar = Snackbar.make(view, getString(R.string.error) + e.getMessage(), Snackbar.LENGTH_INDEFINITE);
                snackbar.setAction(getString(R.string.dismiss), new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {
                        snackbar.dismiss();
                    }
                }).show();
            });
        }
    }

    // Request permission to post notifications
    private void requestNotifPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) { // Android 13+
            if (checkSelfPermission(requireContext(), Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED) {
                showNotifications(); // Already granted
            } else {
                if (isFirstNotificationRequest) {
                    notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS); // First time asking
                    isFirstNotificationRequest = false;
                } else {
                    openAppSettings(); // Go to settings if denied and not first time asking for perm
                }
            }
        }
    }

    // Display a notification with the user's location
    private void showNotifications() {
        NotificationCompat.Builder builder = new NotificationCompat.Builder(requireContext(), CHANNEL_ID)
                .setSmallIcon(R.drawable.notification_icon)
                .setContentTitle(getString(R.string.rohan_trikha_location_determined))
                .setContentText(getString(R.string.latitude) + latitude + "," + getString(R.string.longitude) + longitude)
                .setPriority(NotificationCompat.PRIORITY_DEFAULT)
                .setSilent(false); // Play sound

        try {
            NotificationManagerCompat.from(requireContext()).notify(1, builder.build());
        } catch (SecurityException e) {
            e.printStackTrace(); // Handle exception if permissions are missing
        }
    }

    // Create a notification channel (Android 8.0+ requirement)
    private void createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationManager notificationManager = (NotificationManager) requireContext().getSystemService(Context.NOTIFICATION_SERVICE);

            String channelId = getString(R.string.notif); // Channel ID
            String channelName = getString(R.string.app_notifications); // Channel name
            int importance = NotificationManager.IMPORTANCE_HIGH; // High importance for alerts

            Uri soundUri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION); // Default notification sound

            AudioAttributes audioAttributes = new AudioAttributes.Builder()
                    .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                    .setUsage(AudioAttributes.USAGE_NOTIFICATION)
                    .build();

            // Create and configure channel
            NotificationChannel channel = new NotificationChannel(channelId, channelName, importance);
            channel.setDescription(getString(R.string.channel_for_app_notifications));
            channel.setSound(soundUri, audioAttributes);
            channel.enableVibration(true);
            channel.setVibrationPattern(new long[]{0, 300, 200, 300}); // Vibration pattern

            notificationManager.createNotificationChannel(channel); // Register channel
        }
    }
}
