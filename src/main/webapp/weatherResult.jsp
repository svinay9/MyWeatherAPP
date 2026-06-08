<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <title>Weather Result</title>
    <link rel="stylesheet" href="style.css">
</head>
<body>
    <div class="weather-container">
        <h1>Weather Information</h1>
        <p>Hello, ${userName}! Here is the weather information for <strong>${city}</strong>:</p>
        <p>Temperature: ${temperature}${unit}</p>
        <a href="WeatherAPP?userName=${userName}&city=${city}&unit=${unit == '°C' ? 'fahrenheit' : 'celsius'}">
            Convert to ${unit == '°C' ? '°F' : '°C'}
        </a>
        <p>Debug: Current Unit - ${unit}</p>
        <ul>
            <li><strong>Date:</strong> ${date}</li>
            <li><strong>Temperature:</strong>${temperature}${unit}</li>
            <li><strong>Humidity:</strong> ${humidity}%</li>
            <li><strong>Wind Speed:</strong> ${windSpeed} m/s</li>
            <li><strong>Description:</strong> ${weatherDescription}</li>
        </ul>

        <div class="weather-info">
            <img src="${weatherIconUrl}" alt="Weather Icon">
        </div>
        <a href="index.jsp" class="back-button">Go Back</a>
    </div>
</body>
</html>