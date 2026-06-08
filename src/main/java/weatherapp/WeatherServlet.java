package weatherapp;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.Date;
import java.util.Scanner;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;


    @WebServlet("/WeatherAPP")
    public class WeatherServlet extends HttpServlet {

        private static final Logger logger = LogManager.getLogger(WeatherServlet.class);

        @Override
        protected void doGet(HttpServletRequest request, HttpServletResponse response)
                throws ServletException, IOException {
            response.setContentType("text/html");
            response.getWriter().append("<h1>Welcome to the Weather App!</h1>");
            doPost(request, response);
            logger.trace("doGet method called, forwarding to doPost");
        }

        @Override
        protected void doPost(HttpServletRequest request,
                              HttpServletResponse response)
                throws ServletException, IOException {


            String userName = request.getParameter("userName");
            String city = request.getParameter("city");
            String unit = request.getParameter("unit");
            logger.info("Received POST request with parameters: userName={}, city={}, unit={}", userName, city, unit);


            // Normalize the unit parameter
            if ("C".equalsIgnoreCase(unit)) {
                unit = "celsius";
            } else if ("F".equalsIgnoreCase(unit)) {
                unit = "fahrenheit";
            }



            // OpenWeatherMap API URL
            String apiKey = "ef96745b02ebafef96593c833119cd0c"; // Replace with your OpenWeatherMap API key
            String apiUrl = "https://api.openweathermap.org/data/2.5/weather?q=" + city + "&appid=" + apiKey;
            logger.info("Constructed API URL: {}", apiUrl);


            // API integration
            URL url = new URL(apiUrl);
            HttpURLConnection connection = (HttpURLConnection) url.openConnection();
            connection.setRequestMethod("GET");

            //handling error
            if (connection.getResponseCode() != 200) {
                request.setAttribute("error", "City not found or API error.");
                request.getRequestDispatcher("index.jsp").forward(request, response);
                return;
            }

            //Reading the response

            InputStream inputStream = connection.getInputStream();
            InputStreamReader reader = new InputStreamReader(inputStream);
            StringBuilder responseBuilder = new StringBuilder();
            logger.info("Reading API response for city: {}", city);

            Scanner scanner = new Scanner(reader);
            while (scanner.hasNext()) {
                responseBuilder.append(scanner.nextLine());
            }
            scanner.close();

            //parsing json to string

            Gson gson = new Gson();
            JsonObject weatherData = gson.fromJson(responseBuilder.toString(), JsonObject.class);
            logger.info("Parsed weather data for city: {}", city);

            // Extracting weather information
            long dateTimeStamp = weatherData.get("dt").getAsLong() * 1000; // Convert to milliseconds
            String date = new Date(dateTimeStamp).toString();

            //Temperature is in Kelvin, converting to Celsius
            double tempKelvin = weatherData.getAsJsonObject("main").get("temp").getAsDouble();
            double tempCelsius = tempKelvin - 273.15;
            double temperature = tempCelsius;
            if("celsius".equalsIgnoreCase(unit)) {
                request.setAttribute("unit", "°C");
            }
             else if ("fahrenheit".equalsIgnoreCase(unit)) {
                temperature = (tempCelsius * 9/5) + 32;
                request.setAttribute("unit", "°F");
            }
//             else {
//                request.setAttribute("unit", "°C");
//            }



            //Humidity
            int humidity = weatherData.getAsJsonObject("main").get("humidity").getAsInt();

            //Wind Speed
            double windSpeed = weatherData.getAsJsonObject("wind").get("speed").getAsDouble();

            //weather Description
            JsonObject weatherObject = weatherData.getAsJsonArray("weather").get(0).getAsJsonObject();
            String weatherDescription = weatherObject.get("description").getAsString();

            // Weather Icon
            String weatherIcon = weatherObject.get("icon").getAsString();
            String weatherIconUrl = "https://openweathermap.org/img/wn/" + weatherIcon + "@2x.png";

            // Building the response to send the data to the JSP page
            request.setAttribute("userName", userName);
            request.setAttribute("city", city);
            request.setAttribute("date", date);
            request.setAttribute("temperature", String.format("%.2f", temperature));
            //request.setAttribute("unit", unit != null && "fahrenheit".equalsIgnoreCase(unit) ? "°F" : "°C");
            request.setAttribute("humidity", humidity);
            request.setAttribute("windSpeed", windSpeed);
            request.setAttribute("weatherDescription", weatherDescription);
            request.setAttribute("weatherIconUrl", weatherIconUrl);

            connection.disconnect();
            logger.info("Weather data processing completed for city: {}", city);
            System.out.println("Temperature attribute: " + temperature);
            System.out.println("Unit attribute: " + request.getAttribute("unit"));
            System.out.println("Received unit parameter: " + unit);

            // Forwarding the request to the JSP page
            logger.info("Forwarding request to weatherResult.jsp with attributes: userName={}, city={}, date={}, temperature={}, unit={}, humidity={}, windSpeed={}, weatherDescription={}, weatherIconUrl={}",
                    userName, city, date, temperature, request.getAttribute("unit"), humidity, windSpeed, weatherDescription, weatherIconUrl);
            System.out.println("Unit being passed to JSP: " + request.getAttribute("unit"));
            request.getRequestDispatcher("weatherResult.jsp").forward(request, response);


        }
    }
