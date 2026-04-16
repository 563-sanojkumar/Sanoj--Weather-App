package com.example.sanojweather;

import android.os.AsyncTask;
import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import org.json.JSONObject;
import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.URL;
import java.util.concurrent.ExecutionException;
import javax.net.ssl.HttpsURLConnection;

public class MainActivity extends AppCompatActivity {

    EditText cityname;
    Button search;
    TextView show;
    String url;

    class getWeather extends AsyncTask<String, Void, String> {

        @Override
        protected String doInBackground(String... urls) {
            StringBuilder result = new StringBuilder();
            try {
                URL url = new URL(urls[0]);
                HttpsURLConnection urlConnection = (HttpsURLConnection) url.openConnection();
                urlConnection.connect();
                InputStream inputStream = urlConnection.getInputStream();
                BufferedReader reader = new BufferedReader(new InputStreamReader(inputStream));
                String line;
                while ((line = reader.readLine()) != null) {
                    result.append(line);
                }
                return result.toString();
            } catch (Exception e) {
                e.printStackTrace();
                return null;
            }
        }

        @Override
        protected void onPostExecute(String result) {
            super.onPostExecute(result);
            try {
                JSONObject jsonObject = new JSONObject(result);

                // Get city name
                String cityName = jsonObject.getString("name");

                // Get country
                String country = jsonObject.getJSONObject("sys").getString("country");

                // Get temperature (convert from Kelvin to Celsius)
                double tempKelvin = jsonObject.getJSONObject("main").getDouble("temp");
                double tempCelsius = tempKelvin - 273.15;
                String temperature = String.format("%.1f", tempCelsius) + "°C";

                // Get feels like temperature
                double feelsKelvin = jsonObject.getJSONObject("main").getDouble("feels_like");
                double feelsCelsius = feelsKelvin - 273.15;
                String feelsLike = String.format("%.1f", feelsCelsius) + "°C";

                // Get humidity
                String humidity = jsonObject.getJSONObject("main").getString("humidity") + "%";

                // Get weather description
                String description = jsonObject.getJSONArray("weather")
                        .getJSONObject(0)
                        .getString("description");
                description = description.substring(0, 1).toUpperCase() + description.substring(1);

                // Get wind speed
                String windSpeed = jsonObject.getJSONObject("wind").getString("speed") + " m/s";

                // Get min and max temperature
                double minKelvin = jsonObject.getJSONObject("main").getDouble("temp_min");
                double maxKelvin = jsonObject.getJSONObject("main").getDouble("temp_max");
                String minTemp = String.format("%.1f", minKelvin - 273.15) + "°C";
                String maxTemp = String.format("%.1f", maxKelvin - 273.15) + "°C";

                // Build full display text
                String weatherInfo =
                        "📍 " + cityName + ", " + country + "\n\n" +
                                "🌤 " + description + "\n\n" +
                                "🌡 Temp: " + temperature + "\n" +
                                "🤔 Feels Like: " + feelsLike + "\n" +
                                "🔽 Min: " + minTemp + "  🔼 Max: " + maxTemp + "\n\n" +
                                "💧 Humidity: " + humidity + "\n" +
                                "💨 Wind: " + windSpeed;

                show.setText(weatherInfo);

            } catch (Exception e) {
                e.printStackTrace();
                show.setText("Error getting weather data");
            }
        }
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        cityname = findViewById(R.id.cityname);
        search = findViewById(R.id.search);
        show = findViewById(R.id.weather);
        final String[] temp = {" "};

        search.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String city = cityname.getText().toString();
                try {
                    if (city != null && !city.isEmpty()) {
                        url = "https://api.openweathermap.org/data/2.5/weather?q="
                                + city
                                + "&appid=db02d386a5fa3ab64fe09cdb4406335b";
                        getWeather task = new getWeather();
                        temp[0] = task.execute(url).get();
                    } else {
                        Toast.makeText(MainActivity.this, "Enter City", Toast.LENGTH_SHORT).show();
                    }
                } catch (ExecutionException e) {
                    e.printStackTrace();
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }
                if (temp[0] == null) {
                    show.setText("Cannot find Weather");
                }
            }
        });
    }
}