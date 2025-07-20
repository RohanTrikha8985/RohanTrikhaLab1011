package rohan.trikha.n01608985.rt;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.provider.MediaStore;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.google.android.material.snackbar.Snackbar;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedInputStream;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.lang.reflect.Array;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class Tr2khaFragment extends Fragment {

    String[] cities;
    private String url;
    TextView display_temp;
    TextView display_weather;
    private View rootview;
    private ExecutorService executorService = Executors.newSingleThreadExecutor();

    // Add this flag to skip first spinner onItemSelected call
    private boolean isSpinnerInitial = true;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        rootview = inflater.inflate(R.layout.fragment_tr2kha, container, false);

        RadioButton celcius = rootview.findViewById(R.id.rohRadioCelcius);
        RadioButton fahren = rootview.findViewById(R.id.rohRadioFaren);

        RadioGroup toggleGroup = rootview.findViewById(R.id.rohRadioGrp);
        Spinner spin2 = rootview.findViewById(R.id.rohSpinner2);

        display_weather = rootview.findViewById(R.id.textView2);
        display_temp = rootview.findViewById(R.id.rohTextView);

        cities = getResources().getStringArray(R.array.cities);

        List<String> cityList = Arrays.asList(cities);
        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                requireContext(),
                R.layout.spinner_item,
                cityList);
        adapter.setDropDownViewResource(R.layout.spinner_dropdown_item);
        spin2.setAdapter(adapter);

        toggleGroup.setOnCheckedChangeListener(new RadioGroup.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(@NonNull RadioGroup radioGroup, int id) {
                RadioButton selectedRB = rootview.findViewById(id);
                SharedPreferences prefs = requireContext().getSharedPreferences("TempPref",0);
                String checked = selectedRB.getText().toString();
                SharedPreferences.Editor editor = prefs.edit();

                editor.putString("selectedButton",checked);
                editor.apply();
            }
        });

        spin2.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> adapterView, View view, int pos, long l) {
                // Skip the first automatic callback on setup
                if (isSpinnerInitial) {
                    isSpinnerInitial = false;
                    return;
                }

                String city = cities[pos];

                if (city.equals("Select City")) {
                    Log.d("Tr2khaFragment", "Select City chosen, skipping API call.");
                    display_weather.setText("");
                    display_temp.setText("");
                    return;
                }

                Toast.makeText(requireContext(), "Selected: " + city, Toast.LENGTH_SHORT).show();

                executorService.execute(new Runnable() {
                    @Override
                    public void run() {
                        try {
                            String encodedCity = URLEncoder.encode(city, StandardCharsets.UTF_8.toString());
                            url = "https://api.openweathermap.org/data/2.5/weather?q=" + encodedCity + "&appid=edc21c592053786168fc6bb2c54eedb5";
                            Log.d("Tr2khaFragment", "Fetching URL: " + url);
                            final String jsonObj = downloadJson(url);
                            requireActivity().runOnUiThread(new Runnable() {
                                @Override
                                public void run() {
                                    displayWeather(jsonObj);
                                }
                            });
                        } catch (Exception e) {
                            String msg = e.getMessage();
                            requireActivity().runOnUiThread(new Runnable() {
                                @Override
                                public void run() {
                                    Snackbar snackbar = Snackbar.make(rootview,"Error: "+msg,Snackbar.LENGTH_INDEFINITE);
                                    snackbar.setAction("Dismiss",view1 -> snackbar.dismiss()).show();
                                }
                            });
                        }
                    }
                });
            }

            @Override
            public void onNothingSelected(AdapterView<?> adapterView) {}
        });

        return rootview;
    }

    private String downloadJson(String link) {
        StringBuilder contentBuilder = null;
        HttpURLConnection httpURLConnection = null;
        String line;
        try {
            URL url1 = new URL(link);
            contentBuilder = new StringBuilder();
            httpURLConnection = (HttpURLConnection) url1.openConnection();
            httpURLConnection.setConnectTimeout(5000); // 5 sec to connect
            httpURLConnection.setReadTimeout(5000);    // 5 sec to read
            int responseCode = httpURLConnection.getResponseCode();
            if (responseCode == HttpURLConnection.HTTP_OK) {
                InputStream inputStream = new BufferedInputStream(httpURLConnection.getInputStream());
                BufferedReader bufferedReader = new BufferedReader(new InputStreamReader(inputStream));
                while ((line = bufferedReader.readLine()) != null) {
                    contentBuilder.append(line);
                }
            } else {
                Log.e("Tr2khaFragment", "Non-OK HTTP Response: " + responseCode);
            }
        } catch (Exception e) {
            e.printStackTrace();
            Log.e("Tr2khaFragment", "Error downloading JSON: " + e.getMessage());
        } finally {
            if (httpURLConnection != null) {
                httpURLConnection.disconnect();
            }
        }
        return contentBuilder.toString();
    }

    private void displayWeather(String jsonObject) {
        try {
            JSONObject jsonWeather = new JSONObject(jsonObject);
            JSONArray weatherDataArr= jsonWeather.getJSONArray("weather");
            String results = "";

            JSONObject coordObj = jsonWeather.getJSONObject("coord");
            results += "Lon: " + coordObj.getString("lon");
            results += "\n\nLat: " + coordObj.getString("lat");

            JSONObject sysObj = jsonWeather.getJSONObject("sys");
            results += "\n\nCountry: " + sysObj.getString("country");

            JSONObject dataObj = jsonWeather.getJSONObject("main");
            results += "\n\nHumidity: " + dataObj.getString("humidity");

            results += "\nCity: " + jsonWeather.getString("name");

            for (int i = 0; i < weatherDataArr.length(); i++) {
                JSONObject jsonObj = weatherDataArr.getJSONObject(i);
                results +="\n\nDesc : "+jsonObj.getString("description");
            }

            display_weather.setText(results);
        } catch (Exception e) {
            e.printStackTrace();
            Log.e("Tr2khaFragment", "Error parsing JSON: " + e.getMessage());
        }
    }
}
