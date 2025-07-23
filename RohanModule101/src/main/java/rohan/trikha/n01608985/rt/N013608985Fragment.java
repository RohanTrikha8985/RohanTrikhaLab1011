// Rohan Trikha N01608985
package rohan.trikha.n01608985.rt;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.webkit.WebView;
import android.webkit.WebViewClient;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.Arrays;
import java.util.List;

public class N013608985Fragment extends Fragment {

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        View view  = inflater.inflate(R.layout.fragment_n013608985, container, false);

        RecyclerView recyclerView = view.findViewById(R.id.rohRecyclerView);
        WebView webView = view.findViewById(R.id.rohWebView);

        webView.getSettings().setJavaScriptEnabled(true);
        webView.setWebViewClient(new WebViewClient());

        List<VidItem> vidItemList = Arrays.asList(
                new VidItem(getString(R.string.nature_vid),R.drawable.video,getString(R.string.nature_url)),
                new VidItem(getString(R.string.android_tutorial),R.drawable.video,getString(R.string.android_tutorial_url)),
                new VidItem(getString(R.string.warframe_the_old_peace),R.drawable.video,getString(R.string.warframe_url))
                );

        VidAdapter adapter = new VidAdapter(vidItemList, url -> {
            String embeddedUrl = url.replace(getString(R.string.watch_v),getString(R.string.embed));
            webView.loadUrl(embeddedUrl);
        });
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        recyclerView.setAdapter(adapter);

        return view;
    }
}