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
                new VidItem("Nature",R.drawable.video,"https://www.youtube.com/watch?v=pJxeyK7it0o"),
                new VidItem("Android Tutorial",R.drawable.video,"https://www.youtube.com/watch?v=FjrKMcnKahY"),
                new VidItem("Warframe: The Old Peace",R.drawable.video,"https://www.youtube.com/watch?v=1k93eOk-0ok")
                );

        VidAdapter adapter = new VidAdapter(vidItemList, url -> {
            String embeddedUrl = url.replace("watch?v=","embed/");
            webView.loadUrl(embeddedUrl);
        });
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        recyclerView.setAdapter(adapter);

        return view;
    }
}