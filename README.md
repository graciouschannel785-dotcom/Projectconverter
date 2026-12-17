# Currency Converter Android Application

## Project Description
The Currency Converter is an Android application that allows users to convert money from one currency to another using live exchange rates retrieved from an online API.

The application provides users with accurate currency conversion results, a simple user interface, and error handling when invalid amounts are entered or there is no internet connection.

## Features
- Convert currencies using live exchange rates.
- Support multiple currencies.
- Display the entered amount.
- Display the current exchange rate.
- Display the converted amount to two decimal places.
- Show a loading ProgressBar while fetching exchange rates.
- Display success messages after conversion.
- Handle invalid inputs and network errors.
- User-friendly interface.

## Technologies Used
- Java
- XML
- Android Studio
- ExchangeRate-API
- HttpURLConnection
- Android INTERNET Permission

## API Integration
This application uses ExchangeRate-API to retrieve live currency exchange rates.

API Website: https://www.exchangerate-api.com/

The application fetches exchange-rate information from the API and uses the returned rates to calculate the converted amount.

## Example Conversion

| Description | Result |
|---|---|
| Entered Amount | 100 USD |
| Exchange Rate | 1 USD = 12 GHS |
| Converted Amount | 1,200.00 GHS |

*The exchange rate above is an illustrative example, not a guaranteed live rate.*

## Project Structure

```text
CurrencyConverter/
│
├── app/
│   └── src/
│       └── main/
│           ├── java/
│           │   └── your/package/name/
│           │       ├── MainActivity.java
│           │       └── CurrencyConversion.java
│           │
│           ├── res/
│           │   └── layout/
│           │       └── activity_main.xml
│           │
│           └── AndroidManifest.xml
│
├── screenshots/
│
└── README.md
```

## Permissions
The application requires internet access to retrieve live exchange rates.

The following permission is declared in AndroidManifest.xml:

```xml
<uses-permission android:name="android.permission.INTERNET" />
```

## How to Run the Application

1. Download or clone this repository.
2. Open Android Studio.
3. Select **Open Project**.
4. Locate and open the Currency Converter project.
5. Allow Gradle to synchronize.
6. Connect an Android device or start an emulator.
7. Click the Run button.
8. Enter an amount and select your currencies.
9. Click Convert to view the conversion result.

## Error Handling
The application handles the following situations:

- Invalid or empty amount.
- No internet connection.
- API request failure.
- Invalid currency selection.

Appropriate Toast messages are displayed to inform users about errors.

## Screenshots

Screenshots demonstrating the following features are available in the `screenshots` folder:

- Application interface.
- Currency conversion results.
- Successful conversion message.
- Invalid amount error.
- Network error handling.

## Author
**Full Name:** Your Full Name

**Student ID:** Your Student ID

**Course:** Android Application Development

## Repository
SE1_FullName_StudentID

## License
This project was developed for academic and educational purposes.
