package com.example;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.Scanner;
import org.json.JSONObject;
import org.json.JSONArray;

public class WeatherApp {

    // !!! IMPORTANT: REPLACE WITH YOUR OWN API KEY !!!
    private static final String API_KEY = "376b0ff3946777cf8cab64fa6c1021ef";
    private static final String API_URL = "http://api.openweathermap.org/data/2.5/weather?q=";

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        System.out.println("Enter city name: ");
        String city = scanner.nextLine();

        if (API_KEY.equals("YOUR_API_KEY_HERE")) {
            System.err.println("Error: Please replace 'YOUR_API_KEY_HERE' with your actual OpenWeatherMap API key in WeatherApp.java");
            return;
        }

        try {
            // 1. Build the full URL
            String fullUrl = API_URL + city + "&appid=" + API_KEY + "&units=metric";

            // 2. Fetch data from the API
            String jsonResponse = getWeatherData(fullUrl);

            // 3. Parse the JSON data and display it
            parseAndDisplayWeather(jsonResponse);

        } catch (IOException e) {
            System.err.println("Error fetching weather data: " + e.getMessage());
        } catch (Exception e) {
            System.err.println("An error occurred: " + e.getMessage());
        } finally {
            scanner.close();
        }
    }

    /**
     * Connects to the API and fetches the raw JSON data.
     */
    private static String getWeatherData(String urlString) throws IOException {
        URL url = new URL(urlString);
        HttpURLConnection conn = (HttpURLConnection) url.openConnection();
        conn.setRequestMethod("GET");

        int responseCode = conn.getResponseCode();
        if (responseCode == 200) { // Success
            BufferedReader in = new BufferedReader(new InputStreamReader(conn.getInputStream()));
            String inputLine;
            StringBuilder response = new StringBuilder();

            while ((inputLine = in.readLine()) != null) {
                response.append(inputLine);
            }
            in.close();
            return response.toString();
        } else if (responseCode == 404) {
             throw new IOException("City not found. Please check the spelling.");
        } else {
            throw new IOException("API request failed with response code: " + responseCode);
        }
    }

    /**
     * Parses the JSON string and prints the weather details.
     */
    private static void parseAndDisplayWeather(String jsonResponse) {
        try {
            JSONObject weatherData = new JSONObject(jsonResponse);

            // Get the city name
            String cityName = weatherData.getString("name");

            // Get the 'main' object (contains temp, humidity)
            JSONObject main = weatherData.getJSONObject("main");
            double temp = main.getDouble("temp");
            int humidity = main.getInt("humidity");

            // Get the 'weather' array (contains description)
            JSONArray weatherArray = weatherData.getJSONArray("weather");
            JSONObject weather = weatherArray.getJSONObject(0);
            String description = weather.getString("description");

            // Display the results
            System.out.println("----------------------------------------");
            System.out.println("Weather in " + cityName + ":");
            System.out.println("Temperature: " + temp + " °C");
            System.out.println("Condition: " + capitalizeFirstLetter(description));
            System.out.println("Humidity: " + humidity + " %");
            System.out.println("----------------------------------------");

        } catch (Exception e) {
            System.err.println("Error parsing JSON data: " + e.getMessage());
        }
    }

    private static String capitalizeFirstLetter(String str) {
        if (str == null || str.isEmpty()) {
            return str;
        }
        return str.substring(0, 1).toUpperCase() + str.substring(1);
    }
}