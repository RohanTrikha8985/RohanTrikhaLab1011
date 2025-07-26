// Rohan Trikha N01608985
package rohan.trikha.n01608985.rt;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.TextClock;
import android.widget.TextView;
import android.widget.Toast;
import android.widget.Toolbar;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.webkit.internal.ApiFeature;

import com.google.android.gms.ads.AdListener;
import com.google.android.gms.ads.AdRequest;
import com.google.android.gms.ads.AdView;
import com.google.android.gms.ads.LoadAdError;
import com.google.android.gms.ads.MobileAds;
import com.google.android.gms.ads.initialization.InitializationStatus;
import com.google.android.gms.ads.initialization.OnInitializationCompleteListener;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class R4TFragment extends Fragment {
    private AdView adView;
    static int count = 0;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        View view =  inflater.inflate(R.layout.fragment_r4_t, container, false);

//        MobileAds.initialize(requireContext(), new OnInitializationCompleteListener() {
//            @Override
//            public void onInitializationComplete(@NonNull InitializationStatus initializationStatus) {
//            }
//        });
//        adView = view.findViewById(R.id.adView);
//        AdRequest adRequest = new AdRequest.Builder().build();
//        adView.loadAd(adRequest);
//
//        adView.setAdListener(new AdListener() {
//            @Override
//            public void onAdLoaded() {
//                super.onAdLoaded();
//                Toast.makeText(requireContext(),"Ad successfully loaded!", Toast.LENGTH_LONG).show();
//            }
//
//            @Override
//            public void onAdClicked() {
//                super.onAdClicked();
//                count ++;
//                Toast.makeText(requireContext(),"Rohan Trikha + " +count,Toast.LENGTH_LONG).show();
//            }
//
//            @Override
//            public void onAdFailedToLoad(@NonNull LoadAdError loadAdError) {
//                super.onAdFailedToLoad(loadAdError);
//                Toast.makeText(requireContext(),"Ad failed to load", Toast.LENGTH_LONG).show();
//            }
//        });

        TextClock tclock = view.findViewById(R.id.textClock);
        tclock.setFormat12Hour("hh:mm:ss");

        TextView txtView = view.findViewById(R.id.textView3);

        String currentDate = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
                .format(new Date());
        txtView.setText(currentDate);














        return view;
    }
}