
package com.example.projectconverter;

import android.app.Activity;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class MainActivity extends Activity {


    private EditText amountEditText;
    private Spinner currencySpinner;
    private Button convertButton, clearButton;
    private ProgressBar progressBar;

    private TextView targetCurrencyText;
    private TextView exchangeRateText;
    private TextView convertedAmountText;


    private String[] currencies = {
            "GHS",
            "EUR",
            "GBP",
            "NGN",
            "CAD",
            "AUD",
            "JPY",
            "INR"
    };


    private ExecutorService executorService;


    private Handler mainHandler;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);


        executorService = Executors.newSingleThreadExecutor();

        mainHandler = new Handler(Looper.getMainLooper());


        initializeViews();


        setupCurrencySpinner();


        convertButton.setOnClickListener(v -> convertCurrency());


        clearButton.setOnClickListener(v -> clearForm());
    }


    private void initializeViews() {

        amountEditText = findViewById(R.id.amountEditText);

        currencySpinner = findViewById(R.id.currencySpinner);

        convertButton = findViewById(R.id.convertButton);

        clearButton = findViewById(R.id.clearButton);

        progressBar = findViewById(R.id.progressBar);

        targetCurrencyText = findViewById(R.id.targetCurrencyText);

        exchangeRateText = findViewById(R.id.exchangeRateText);

        convertedAmountText = findViewById(R.id.convertedAmountText);
    }


    private void setupCurrencySpinner() {

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                currencies
        );

        adapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item
        );

        currencySpinner.setAdapter(adapter);
    }


    private void convertCurrency() {

        String input = amountEditText.getText().toString().trim();

        // Validate empty input
        if (input.isEmpty()) {

            amountEditText.setError("Please enter an amount");

            Toast.makeText(
                    this,
                    "Amount cannot be empty",
                    Toast.LENGTH_SHORT
            ).show();

            return;
        }

        double amount;

        try {

            amount = Double.parseDouble(input);

        } catch (NumberFormatException e) {

            amountEditText.setError("Enter a valid number");

            return;
        }


        if (!Double.isFinite(amount) || amount <= 0) {

            amountEditText.setError("Amount must be greater than zero");

            Toast.makeText(
                    this,
                    "Enter a valid positive amount",
                    Toast.LENGTH_SHORT
            ).show();

            return;
        }


        String targetCurrency =
                currencySpinner.getSelectedItem().toString();


        progressBar.setVisibility(View.VISIBLE);

        convertButton.setEnabled(false);
        clearButton.setEnabled(false);

        convertedAmountText.setText("Converting...");


        fetchExchangeRate(amount, targetCurrency);
    }


    private void fetchExchangeRate(double amount,
                                   String targetCurrency) {

        executorService.execute(() -> {

            HttpURLConnection connection = null;

            try {


                URL url = new URL(
                        "https://open.er-api.com/v6/latest/USD"
                );

                connection = (HttpURLConnection)
                        url.openConnection();

                connection.setRequestMethod("GET");

                connection.setConnectTimeout(15000);

                connection.setReadTimeout(15000);

                connection.connect();

                int responseCode =
                        connection.getResponseCode();

                if (responseCode != HttpURLConnection.HTTP_OK) {

                    throw new Exception(
                            "Server error: " + responseCode
                    );
                }

                // Read JSON response
                InputStream inputStream =
                        connection.getInputStream();

                BufferedReader reader = new BufferedReader(
                        new InputStreamReader(inputStream)
                );

                StringBuilder response = new StringBuilder();

                String line;

                while ((line = reader.readLine()) != null) {

                    response.append(line);
                }

                reader.close();


                JSONObject jsonObject =
                        new JSONObject(response.toString());

                String result =
                        jsonObject.getString("result");

                if (!"success".equals(result)) {

                    throw new Exception(
                            "Unable to retrieve exchange rates"
                    );
                }

                JSONObject rates =
                        jsonObject.getJSONObject("rates");


                if (!rates.has(targetCurrency)) {

                    throw new Exception(
                            "Selected currency is unavailable"
                    );
                }

                double rate =
                        rates.getDouble(targetCurrency);

                if (!Double.isFinite(rate) || rate <= 0) {

                    throw new Exception(
                            "Invalid exchange rate received"
                    );
                }


                mainHandler.post(() -> {

                    displayResult(
                            amount,
                            targetCurrency,
                            rate
                    );

                });

            } catch (Exception e) {

                String errorMessage = e.getMessage();

                mainHandler.post(() -> {

                    progressBar.setVisibility(View.GONE);

                    convertButton.setEnabled(true);

                    clearButton.setEnabled(true);

                    convertedAmountText.setText(
                            "Converted Amount: --"
                    );

                    Toast.makeText(
                            MainActivity.this,
                            "Conversion failed: " + errorMessage,
                            Toast.LENGTH_LONG
                    ).show();

                });

            } finally {

                if (connection != null) {

                    connection.disconnect();
                }
            }

        });
    }


    private void displayResult(double amount,
                               String targetCurrency,
                               double rate) {


        CurrencyConversion conversion =
                new CurrencyConversion(
                        amount,
                        targetCurrency,
                        rate
                );


        double convertedAmount =
                conversion.getConvertedAmount();


        targetCurrencyText.setText(
                "Target Currency: " + targetCurrency
        );

        exchangeRateText.setText(
                String.format(
                        Locale.US,
                        "Exchange Rate: 1 USD = %.4f %s",
                        rate,
                        targetCurrency
                )
        );

        convertedAmountText.setText(
                String.format(
                        Locale.US,
                        "Converted Amount: %.2f %s",
                        convertedAmount,
                        targetCurrency
                )
        );


        progressBar.setVisibility(View.GONE);

        convertButton.setEnabled(true);

        clearButton.setEnabled(true);


        Toast.makeText(
                this,
                "Conversion completed successfully",
                Toast.LENGTH_SHORT
        ).show();
    }


    private void clearForm() {

        amountEditText.setText("");

        currencySpinner.setSelection(0);

        targetCurrencyText.setText(
                "Target Currency: --"
        );

        exchangeRateText.setText(
                "Exchange Rate: --"
        );

        convertedAmountText.setText(
                "Converted Amount: --"
        );

        amountEditText.setError(null);

        progressBar.setVisibility(View.GONE);

        Toast.makeText(
                this,
                "Form cleared",
                Toast.LENGTH_SHORT
        ).show();
    }

    @Override
    protected void onDestroy() {

        super.onDestroy();

        executorService.shutdownNow();
    }
}
