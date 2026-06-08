<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <title>Weather App</title>
    <link rel="stylesheet" href="style.css">
</head>
<body>
    <div class="weather-container">
        <h1>Weather App</h1>
        <form action="WeatherAPP" method="post">
            <label for="userName">username:</label>
            <input type="text" id="userName" name="userName" required>
            <br>
            <label for="unit">unit(Celsius or fahrenheit):</label>
            <input type="text" id="unit" name="unit" required>
            <br>
            <br>
            <label for="city">City:</label>
            <input type="text" id="city" name="city" required>
            <br>
            <button type="submit">Get Weather</button>
        </form>
        <div class="weather-info">
            <img src="${weatherIcon}" alt="Weather Icon" id="weather-icon">
            <p id="weather-description">Weather description: ${weatherData}</p>
        </div>
    </div>
    <c:if test="${not empty error}">
        <p class="error">${error}</p>
    </c:if>
</body>
</html>