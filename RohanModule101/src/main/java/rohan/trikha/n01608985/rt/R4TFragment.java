// Rohan Trikha N01608985
package rohan.trikha.n01608985.rt;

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
    private static final String CHANNEL_ID = "notif";
    private AdView adView;
    View view;
    static int count = 0;
    double longitude,latitude;
    private boolean isFirstLocationRequest = true;
    private boolean isFirstNotificationRequest = true;

    private FusedLocationProviderClient fusedLocationClient;


    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        createNotificationChannel();
        // Inflate the layout for this fragment
        view =  inflater.inflate(R.layout.fragment_r4_t, container, false);

        fusedLocationClient = LocationServices.getFusedLocationProviderClient(requireContext());

        MobileAds.initialize(requireContext(), new OnInitializationCompleteListener() {
            @Override
            public void onInitializationComplete(@NonNull InitializationStatus initializationStatus) {
            }
        });
        adView = view.findViewById(R.id.rohAdView);
        AdRequest adRequest = new AdRequest.Builder().build();
        adView.loadAd(adRequest);

        adView.setAdListener(new AdListener() {
            @Override
            public void onAdLoaded() {
                super.onAdLoaded();
                Toast.makeText(requireContext(), R.string.ad_successfully_loaded, Toast.LENGTH_LONG).show();
            }

            @Override
            public void onAdClicked() {
                super.onAdClicked();
                count ++;
                Toast.makeText(requireContext(),getString(R.string.rohan_trikha) +count,Toast.LENGTH_LONG).show();
            }

            @Override
            public void onAdFailedToLoad(@NonNull LoadAdError loadAdError) {
                super.onAdFailedToLoad(loadAdError);
                Toast.makeText(requireContext(), R.string.ad_failed_to_load, Toast.LENGTH_LONG).show();
            }
        });

        TextClock tclock = view.findViewById(R.id.rohTextClock);
        tclock.setFormat12Hour(getString(R.string.hh_mm_ss));

        TextView txtView = view.findViewById(R.id.rohTextView3);

        String currentDate = new SimpleDateFormat(getString(R.string.yyyy_mm_dd), Locale.getDefault())
                .format(new Date());
        txtView.setText(currentDate);

        Button location_button = view.findViewById(R.id.rohButton);

        location_button.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                checkPermission();
            }
        });
        return view;
    }


    private void checkPermission() {
        if (checkSelfPermission(requireContext(), Manifest.permission.ACCESS_FINE_LOCATION)
                == PackageManager.PERMISSION_GRANTED) {
            // Permission already granted
            accessLocation();
        } else {
            if (isFirstLocationRequest) {
                // First time asking — just launch permission request
                locationPermissionLauncher.launch(Manifest.permission.ACCESS_FINE_LOCATION);
                isFirstLocationRequest = false;  // Don't do this again automatically
            } else {
                // Permission was denied previously — send user to app settings
                openAppSettings();
            }
        }
    }



    private void openAppSettings() {
        Intent intent = new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS);
        Uri uri = Uri.fromParts("package",requireContext().getPackageName(),null);
        intent.setData(uri);
        startActivity(intent);
    }

    private final ActivityResultLauncher<String> locationPermissionLauncher =
            registerForActivityResult(new ActivityResultContracts.RequestPermission(), isGranted -> {
                if (isGranted) {
                    accessLocation();
                } else {
                    Snackbar snackbar = Snackbar.make(view, R.string.location_permission_denied,Snackbar.LENGTH_INDEFINITE);
                    snackbar.setAction(getString(R.string.dismiss), new View.OnClickListener() {
                        @Override
                        public void onClick(View view) {
                            snackbar.dismiss();
                        }
                    }).show();
                }
            });

    private final ActivityResultLauncher<String> notificationPermissionLauncher =
            registerForActivityResult(new ActivityResultContracts.RequestPermission(), isGranted -> {
                if (isGranted) {
                    showNotifications();
                } else {
                    Snackbar snackbar = Snackbar.make(view, R.string.notification_permission_denied, Snackbar.LENGTH_INDEFINITE);
                    snackbar.setAction((getString(R.string.dismiss)), new View.OnClickListener() {
                        @Override
                        public void onClick(View view) {
                            snackbar.dismiss();
                        }
                    }).show();

                }
            });

    private void accessLocation() {
        if (checkSelfPermission(requireContext(),Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED) {
            fusedLocationClient.getLastLocation().addOnSuccessListener(requireActivity(),location -> {
                if (location != null) {
                    longitude = location.getLongitude();
                    latitude = location.getLatitude();


                    Snackbar snackbar = Snackbar.make(view,getString(R.string.latitude)+latitude+","+getString(R.string.longitude)+longitude,Snackbar.LENGTH_INDEFINITE);
                    snackbar.setAction(getString(R.string.dismiss), new View.OnClickListener() {
                        @Override
                        public void onClick(View view) {
                            snackbar.dismiss();
                        }
                    }).show();
                    requestNotifPermission();


                }
                }).addOnFailureListener(e ->  {
                    Snackbar snackbar = Snackbar.make(view,getString(R.string.error) + e.getMessage(), Snackbar.LENGTH_INDEFINITE);
                    snackbar.setAction(getString(R.string.dismiss), new View.OnClickListener() {
                        @Override
                        public void onClick(View view) {
                            snackbar.dismiss();
                        }
                    }).show();
            });
        }
    }

    private void requestNotifPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (checkSelfPermission(requireContext(), Manifest.permission.POST_NOTIFICATIONS)
                    == PackageManager.PERMISSION_GRANTED) {
                // Permission already granted
                showNotifications();
            } else {
                if (isFirstNotificationRequest) {
                    // First time asking — just launch permission request
                    notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS);
                    isFirstNotificationRequest = false;  // Don't do this again automatically
                } else {
                    // Permission was denied previously — send user to app settings
                    openAppSettings();
                }
            }
        }
    }


    private void showNotifications(){

        Uri soundUri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION);

        NotificationCompat.Builder builder = new NotificationCompat.Builder(requireContext(),CHANNEL_ID)
                .setSmallIcon(R.drawable.notification_icon)
                .setContentTitle(getString(R.string.rohan_trikha_location_determined))
                .setContentText(getString(R.string.latitude)+latitude+","+getString(R.string.longitude)+longitude)
                .setPriority(NotificationCompat.PRIORITY_DEFAULT)
                .setSilent(false)
                .setSound(soundUri)
                .setVibrate(new long[]{0,500,200});
        try {
            NotificationManagerCompat.from(requireContext()).notify(1, builder.build());
        } catch (SecurityException e) {
            e.printStackTrace();
        }
    }

    private void createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationManager notificationManager = (NotificationManager)
                    requireContext().getSystemService(Context.NOTIFICATION_SERVICE);

            String channelId = getString(R.string.notif); // Your channel ID
            String channelName = getString(R.string.app_notifications);
            int importance = NotificationManager.IMPORTANCE_HIGH; // High importance for sound + vibration + popdown!!!

            Uri soundUri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION);

            AudioAttributes audioAttributes = new AudioAttributes.Builder()
                    .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                    .setUsage(AudioAttributes.USAGE_NOTIFICATION)
                    .build();

            NotificationChannel channel = new NotificationChannel(channelId, channelName, importance);
            channel.setDescription(getString(R.string.channel_for_app_notifications));
            channel.setSound(soundUri, audioAttributes);
            channel.enableVibration(true);
            channel.setVibrationPattern(new long[]{0, 300, 200, 300});

            notificationManager.createNotificationChannel(channel);
        }
    }
}