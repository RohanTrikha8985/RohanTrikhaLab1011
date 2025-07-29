// Rohan Trikha N01608985
package rohan.trikha.n01608985.rt;

import android.content.SharedPreferences;
import android.os.Bundle;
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
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.google.android.material.snackbar.Snackbar;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedInputStream;
import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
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
    RadioButton celcius,fahren;
    private String url;
    TextView display_temp;
    TextView display_weather;
    private View rootview;
    private ExecutorService executorService = Executors.newSingleThreadExecutor();

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        rootview = inflater.inflate(R.layout.fragment_tr2kha, container, false);

        celcius = rootview.findViewById(R.id.rohRadioCelcius); // Initialize radioButton id to celsius
        fahren = rootview.findViewById(R.id.rohRadioFaren); // Initialize radioButton id to fahrenheit

        // Load sharedprefs for selected radioButton
        SharedPreferences prefs = requireContext().getSharedPreferences(getString(R.string.temppref),0);
        String selected = prefs.getString(getString(R.string.selectedbutton),getString(R.string.celsius));

        if (selected.equals(getString(R.string.celsius_rb))) {
            celcius.setChecked(true);
        } else if (selected.equals(getString(R.string.fahrenheit))) {
            fahren.setChecked(true);
        }

        RadioGroup toggleGroup = rootview.findViewById(R.id.rohRadioGrp); // Initialze toggleGroup for RBs
        Spinner spin2 = rootview.findViewById(R.id.rohSpinner2); // Initialize spinner for cities

        display_weather = rootview.findViewById(R.id.rohTextView2); // Initialize textViews for weather
        display_temp = rootview.findViewById(R.id.rohTextView); // Initialize textview for temperature

        cities = getResources().getStringArray(R.array.cities); /*Store the cities array defined in string xml
                                                                to cities var*/
        List<String> cityList = Arrays.asList(cities); // Define a list containing the cities array as a list
        ArrayAdapter<String> adapter = new ArrayAdapter<>( // Declare an adapter for the spinner
                requireContext(), // Non null frag
                R.layout.spinner_item, // Layout for the spinner
                cityList); // Content of spinner
        adapter.setDropDownViewResource(R.layout.spinner_dropdown_item); // Define layout for the dropdown
        spin2.setAdapter(adapter); // Set the adapter to spinner

        // When clicking on an RB, store that click as preference to sharedPrefs
        toggleGroup.setOnCheckedChangeListener(new RadioGroup.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(@NonNull RadioGroup radioGroup, int id) {
                RadioButton selectedRB = rootview.findViewById(id); // ID of selected rb

                // Create shared prefs called tempPrefs
                SharedPreferences prefs = requireContext().getSharedPreferences(getString(R.string.temppref),0);
                String checked = selectedRB.getText().toString(); // Store value of selected button as checked
                SharedPreferences.Editor editor = prefs.edit();

                editor.putString(getString(R.string.selectedbutton),checked); // Store "checked" string in selectedButton key
                editor.apply();
            }
        });

        // When clicking on an item in the spinner, display the weather info for that city
        spin2.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> adapterView, View view, int pos, long l) {

                String city = cities[pos]; // Assign each city in cities array to the "city" var
                String selectedCity = adapterView.getItemAtPosition(pos).toString(); // Get the specific item in the spinner

                if (selectedCity.equals(getString(R.string.select_city_item))) { // If the spinner item is "Select City"
                    Log.d(getString(R.string.tr2khafragment), getString(R.string.select_city_chosen_skipping_api_call));
                    display_weather.setText("");
                    display_temp.setText("");
                    return;
                }
                // Run background task
                executorService.execute(new Runnable() {
                    @Override
                    public void run() {
                        try { // Run on UI, fetching weather data and temperature, for better UX
                            requireActivity().runOnUiThread(new Runnable() {
                                @Override
                                public void run() {
                                    display_weather.setText(R.string.fetching_weather_data);
                                    display_temp.setText(R.string.fetching_temperature);
                                }
                            });
                            // Encode each city in proper format so URL can understand it
                            String encodedCity = URLEncoder.encode(city, StandardCharsets.UTF_8.toString());
                            // Set the url with a given city plus the api key
                            url = getString(R.string.weather_api_base_url) + encodedCity + getString(R.string.apiKey);
                            Log.d(getString(R.string.tr2khafragment), getString(R.string.fetching_url) + url);

                            final String jsonObj = downloadJson(url); // Execute internet call and download data in jsonObj

                            requireActivity().runOnUiThread(new Runnable() {
                                @Override
                                public void run() {
                                    displayWeather(jsonObj); // in UI thread, display the jsonObj weather data
                                }
                            });
                        } catch (Exception e) { // In case of error, display in snackbar
                            String msg = e.getMessage();
                            requireActivity().runOnUiThread(new Runnable() {
                                @Override
                                public void run() {
                                    Snackbar snackbar = Snackbar.make(rootview,getString(R.string.snackError)+msg,Snackbar.LENGTH_INDEFINITE);
                                    snackbar.setAction(R.string.dismiss, view1 -> snackbar.dismiss()).show();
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

    private String downloadJson(String link) { // Function for taking url and parsing it line by line
        StringBuilder contentBuilder = null; // Initialize stringBuilder
        HttpURLConnection httpURLConnection = null; // Initialize urlConnection
        String line; // Initialize string Line
        try {
            URL url1 = new URL(link); // Create a new URL called url1
            contentBuilder = new StringBuilder();
            httpURLConnection = (HttpURLConnection) url1.openConnection(); // Open the connection
            int responseCode = httpURLConnection.getResponseCode(); // Check if HTTP response code is okay (200)
            if (responseCode == HttpURLConnection.HTTP_OK) {
                InputStream inputStream = new BufferedInputStream(httpURLConnection.getInputStream()); // Gives raw bytes from page
                BufferedReader bufferedReader = new BufferedReader(new InputStreamReader(inputStream)); /* Wrap raw bytes in BufferedReader and InputStreamReader
                                                                                                        to read in chunks and convert bytes to chars*/
                while ((line = bufferedReader.readLine()) != null) { // While there lines to be read
                    contentBuilder.append(line); // Append the line to the string builder
                }
            } else {
                Log.e(getString(R.string.tr2khafragment), getString(R.string.non_ok_http_response) + responseCode);
            }
        } catch (Exception e) {
            e.printStackTrace();
            Log.e(getString(R.string.tr2khafragment), getString(R.string.error_downloading_json) + e.getMessage());
        } finally {
            if (httpURLConnection != null) { // In the end, close the connection
                httpURLConnection.disconnect();
            }
        }
        return contentBuilder.toString(); // Return the string builder with the lines
    }

    private void displayWeather(String jsonObject) { // Display specific info for weather
        try {
            JSONObject jsonWeather = new JSONObject(jsonObject); // Declare JSONObject jsonWeather
            JSONArray weatherDataArr= jsonWeather.getJSONArray(getString(R.string.weather)); // Declare JSONArray weatherDataArr
            String results = ""; // Initialize a string "results" to which weather data will be added

            JSONObject coordObj = jsonWeather.getJSONObject(getString(R.string.coord)); // Access the "coord" JSONobj
            results += getString(R.string.lon) + coordObj.getString(getString(R.string.lon_weather)); // Add the lon to the results string
            results += getString(R.string.lat) + coordObj.getString(getString(R.string.lat_weather)); // Add the lat to the results string

            JSONObject sysObj = jsonWeather.getJSONObject(getString(R.string.sys_weather)); // Access the "sysObj" JSONobj
            results += getString(R.string.country) + sysObj.getString(getString(R.string.country_weather)); // Add the country to the results string

            JSONObject dataObj = jsonWeather.getJSONObject(getString(R.string.main)); // Access the "main" JSONObj
            results += getString(R.string.humidity) + dataObj.getString(getString(R.string.humidity_weather)) + getString(R.string.humidity_percent); // Add the humidity% to the result string
            double kelvinTemp = dataObj.getDouble(getString(R.string.temp)); // Store the kelvin temp in a double var

            results += getString(R.string.city) + jsonWeather.getString(getString(R.string.name)); // Add the city name to the results string

            if (fahren.isChecked()) { // If fahrenheit is checked, convert kelvin to fahren and display temp
                double FTemp = (kelvinTemp - 273.15) * 9 / 5 + 32;
                display_temp.setText(String.format(getString(R.string.temperature_1f_f), FTemp));
            } else { // If celsius is checked, convert kelvin to celsius and display temp
                double CTemp = kelvinTemp - 273.15;
                display_temp.setText(String.format(getString(R.string.temperature_1f_c), CTemp));
            }


            for (int i = 0; i < weatherDataArr.length(); i++) { // Access the weather array to add description to the results string
                JSONObject jsonObj = weatherDataArr.getJSONObject(i);
                results +=getString(R.string.desc)+jsonObj.getString(getString(R.string.description));
            }

            display_weather.setText(results); // Display the weather in results string

        } catch (Exception e) {
            e.printStackTrace();
            Log.e(getString(R.string.tr2khafragment), getString(R.string.error_parsing_json) + e.getMessage());
        }
    }
}
