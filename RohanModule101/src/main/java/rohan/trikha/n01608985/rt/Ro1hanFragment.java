package rohan.trikha.n01608985.rt;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import java.io.IOException;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.BitSet;
import java.util.List;
import java.util.concurrent.Executor;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class Ro1hanFragment extends Fragment {

    ImageView img;
    Spinner spinner;
    Button download;
    ProgressBar loadBar;
    ExecutorService executorService = null;
    String selectedImg;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        View view = inflater.inflate(R.layout.fragment_ro1han, container, false);
        download = view.findViewById(R.id.rohButton);
        img = view.findViewById(R.id.rohImageView);
        spinner = view.findViewById(R.id.rohSpinner);
        loadBar = view.findViewById(R.id.rohProgressBar);
        loadBar.setVisibility(view.GONE);
        executorService = Executors.newSingleThreadExecutor(); // Allow processes to be ran in background

        //Store labels for images in list
        List<String> labels = Arrays.asList(getString(R.string.select_image), getString(R.string.nature), getString(R.string.lizard), getString(R.string.phone), getString(R.string.house), getString(R.string.bird));

        // Store links to images in list
        List<String> URLs = Arrays.asList("", getString(R.string.Tree), /*LINK TO IMAGE*/
                getString(R.string.Reptile),/*LINK TO IMAGE*/
                getString(R.string.Device),/*LINK TO IMAGE*/
                getString(R.string.Home), /*LINK TO IMAGE*/
                getString(R.string.Animal));/*LINK TO IMAGE*/

        // Set up array adapter for spinner, with specific labels and layout
        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                requireContext(),
                R.layout.spinner_item,
                labels);
        adapter.setDropDownViewResource(R.layout.spinner_dropdown_item); // Setting layout for the dropdown
        spinner.setAdapter(adapter); // Attach the adapter to the spinner

        // What to do when click on item in spinner
        spinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> adapterView, View view, int pos, long l) {
                selectedImg = URLs.get(pos); // Use spinner selected position to grab URL from URLs list
            }

            @Override
            public void onNothingSelected(AdapterView<?> adapterView) {
                selectedImg = ""; // Fallback if nothing selected
            }
        });

        // What to do on download
        download.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (selectedImg == null || selectedImg.isEmpty()) { // Select image if haven't
                    Toast.makeText(getContext(), R.string.please_select_an_image, Toast.LENGTH_SHORT).show();
                } else {
                    img.setVisibility(view.GONE); // Make imgview disappear
                    loadBar.setVisibility(view.VISIBLE); // Show loading progress bar
                    executorService.execute(new Runnable() { // Start new thread for background processes
                        @Override
                        public void run() {
                            try {
                                Thread.sleep(5000); //Delay loading for 5 seconds
                                final Bitmap bitmap = downloadImage(selectedImg); // Attach selected image from spinner to bitmap
                                requireActivity().runOnUiThread(new Runnable() { // Start UI thread
                                    @Override
                                    public void run() {
                                        loadBar.setVisibility(view.GONE); // Make loading progress bar disappear
                                        img.setVisibility(view.VISIBLE); // Set imgview to visible
                                        img.setImageBitmap(bitmap); // Set image bitmap to the selected image
                                    }
                                });
                            } catch (Exception e) { // In the case of errors
                                e.printStackTrace();
                                String error = e.getMessage(); // Store error message from exception in string var
                                requireActivity().runOnUiThread(new Runnable() {
                                    @Override
                                    public void run() { // Create toast displaying error message
                                        Toast.makeText(getContext(), getString(R.string.error) + error, Toast.LENGTH_SHORT).show();
                                    }
                                });
                            }
                        }
                    });
                }
            }














        });
        return view;
    }
    // Method to download image from internet
    private Bitmap downloadImage(String imageUrl) throws IOException {
        URL url = new URL(imageUrl); // Initialize and declare URL
        HttpURLConnection connection = (HttpURLConnection) url.openConnection();
        connection.setDoInput(true); // Use url connection for input
        connection.connect();

        int code = connection.getResponseCode(); // Get status code from HTTP response
        if (code == HttpURLConnection.HTTP_OK) { // If the response is okay (ie: 200)
            InputStream input = connection.getInputStream(); // Read from this url connection with inputstream
            Bitmap bitmap = BitmapFactory.decodeStream(input); // Using BitFactory to decode input stream into bitmap
            input.close(); // Close input to clear system resources
            return bitmap;
        } else { // If error return HTTP response code (if not 200)
            throw new IOException(String.valueOf(code));
        }
    }
}