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

        celcius = rootview.findViewById(R.id.rohRadioCelcius);
        fahren = rootview.findViewById(R.id.rohRadioFaren);

        SharedPreferences prefs = requireContext().getSharedPreferences(getString(R.string.temppref),0);
        String selected = prefs.getString(getString(R.string.selectedbutton),getString(R.string.celsius));

        if (selected.equals(getString(R.string.celsius_rb))) {
            celcius.setChecked(true);
        } else if (selected.equals(getString(R.string.fahrenheit))) {
            fahren.setChecked(true);
        }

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
                SharedPreferences prefs = requireContext().getSharedPreferences(getString(R.string.temppref),0);
                String checked = selectedRB.getText().toString();
                SharedPreferences.Editor editor = prefs.edit();

                editor.putString(getString(R.string.selectedbutton),checked);
                editor.apply();
            }
        });

        spin2.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> adapterView, View view, int pos, long l) {
//
                String city = cities[pos];
                String selectedCity = adapterView.getItemAtPosition(pos).toString();

                if (selectedCity.equals(getString(R.string.select_city_item))) {
                    Log.d(getString(R.string.tr2khafragment), getString(R.string.select_city_chosen_skipping_api_call));
                    display_weather.setText("");
                    display_temp.setText("");
                    return;
                }

                executorService.execute(new Runnable() {
                    @Override
                    public void run() {
                        try {
                            requireActivity().runOnUiThread(new Runnable() {
                                @Override
                                public void run() {
                                    display_weather.setText(R.string.fetching_weather_data);
                                    display_temp.setText(R.string.fetching_temperature);
                                }
                            });
                            String encodedCity = URLEncoder.encode(city, StandardCharsets.UTF_8.toString());
                            url = getString(R.string.weather_api_base_url) + encodedCity + getString(R.string.apiKey);
                            Log.d(getString(R.string.tr2khafragment), getString(R.string.fetching_url) + url);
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

    private String downloadJson(String link) {
        StringBuilder contentBuilder = null;
        HttpURLConnection httpURLConnection = null;
        String line;
        try {
            URL url1 = new URL(link);
            contentBuilder = new StringBuilder();
            httpURLConnection = (HttpURLConnection) url1.openConnection();
            int responseCode = httpURLConnection.getResponseCode();
            if (responseCode == HttpURLConnection.HTTP_OK) {
                InputStream inputStream = new BufferedInputStream(httpURLConnection.getInputStream());
                BufferedReader bufferedReader = new BufferedReader(new InputStreamReader(inputStream));
                while ((line = bufferedReader.readLine()) != null) {
                    contentBuilder.append(line);
                }
            } else {
                Log.e(getString(R.string.tr2khafragment), getString(R.string.non_ok_http_response) + responseCode);
            }
        } catch (Exception e) {
            e.printStackTrace();
            Log.e(getString(R.string.tr2khafragment), getString(R.string.error_downloading_json) + e.getMessage());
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
            JSONArray weatherDataArr= jsonWeather.getJSONArray(getString(R.string.weather));
            String results = "";

            JSONObject coordObj = jsonWeather.getJSONObject(getString(R.string.coord));
            results += getString(R.string.lon) + coordObj.getString(getString(R.string.lon_weather));
            results += getString(R.string.lat) + coordObj.getString(getString(R.string.lat_weather));

            JSONObject sysObj = jsonWeather.getJSONObject(getString(R.string.sys_weather));
            results += getString(R.string.country) + sysObj.getString(getString(R.string.country_weather));

            JSONObject dataObj = jsonWeather.getJSONObject(getString(R.string.main));
            results += getString(R.string.humidity) + dataObj.getString(getString(R.string.humidity_weather)) + getString(R.string.humidity_percent);
            double kelvinTemp = dataObj.getDouble(getString(R.string.temp));

            results += getString(R.string.city) + jsonWeather.getString(getString(R.string.name));

            if (fahren.isChecked()) {
                double FTemp = (kelvinTemp - 273.15) * 9 / 5 + 32;
                display_temp.setText(String.format(getString(R.string.temperature_1f_f), FTemp));
            } else {
                double CTemp = kelvinTemp - 273.15;
                display_temp.setText(String.format(getString(R.string.temperature_1f_c), CTemp));
            }


            for (int i = 0; i < weatherDataArr.length(); i++) {
                JSONObject jsonObj = weatherDataArr.getJSONObject(i);
                results +=getString(R.string.desc)+jsonObj.getString(getString(R.string.description));
            }

            display_weather.setText(results);

        } catch (Exception e) {
            e.printStackTrace();
            Log.e(getString(R.string.tr2khafragment), getString(R.string.error_parsing_json) + e.getMessage());
        }
    }
}
