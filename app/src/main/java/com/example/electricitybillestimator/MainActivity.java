package com.example.electricitybillestimator;

import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;
import android.content.Intent;

import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    private Spinner spinnerMonth;
    private Spinner spinnerRebate;
    private EditText editTextUnit;
    private TextView textViewTotalCharge;
    private TextView textViewFinalCost;
    private Button buttonCalculate;
    private Button buttonSave;
    private Button buttonViewRecords;
    private Button buttonAbout;
    private DatabaseHelper databaseHelper;
    private boolean billCalculated = false;

    private double totalCharge;
    private double finalCost;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        spinnerMonth = findViewById(R.id.spinnerMonth);
        spinnerRebate = findViewById(R.id.spinnerRebate);
        editTextUnit = findViewById(R.id.editTextUnit);
        textViewTotalCharge = findViewById(R.id.textViewTotalCharge);
        textViewFinalCost = findViewById(R.id.textViewFinalCost);
        buttonCalculate = findViewById(R.id.buttonCalculate);
        buttonSave = findViewById(R.id.buttonSave);
        buttonViewRecords = findViewById(R.id.buttonViewRecords);
        buttonAbout = findViewById(R.id.buttonAbout);
        databaseHelper = new DatabaseHelper(this);

        setupMonthSpinner();
        setupRebateSpinner();

        buttonCalculate.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                calculateBill();
            }
        });

        buttonSave.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                saveBill();
            }
        });

        buttonViewRecords.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {

                Intent intent = new Intent(
                        MainActivity.this,
                        BillListActivity.class
                );

                startActivity(intent);
            }
        });

        buttonAbout.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {

                Intent intent = new Intent(
                        MainActivity.this,
                        AboutActivity.class
                );

                startActivity(intent);
            }
        });
    }

    private void setupMonthSpinner() {

        String[] months = {
                "Select Month",
                "January",
                "February",
                "March",
                "April",
                "May",
                "June",
                "July",
                "August",
                "September",
                "October",
                "November",
                "December"
        };

        ArrayAdapter<String> monthAdapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                months
        );

        monthAdapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item
        );

        spinnerMonth.setAdapter(monthAdapter);
    }

    private void setupRebateSpinner() {

        String[] rebates = {
                "Select Rebate",
                "0%",
                "1%",
                "2%",
                "3%",
                "4%",
                "5%"
        };

        ArrayAdapter<String> rebateAdapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                rebates
        );

        rebateAdapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item
        );

        spinnerRebate.setAdapter(rebateAdapter);
    }

    private void calculateBill() {

        billCalculated = false;

        String unitInput = editTextUnit.getText().toString().trim();

        if (spinnerMonth.getSelectedItemPosition() == 0) {
            Toast.makeText(
                    MainActivity.this,
                    "Please select a month",
                    Toast.LENGTH_SHORT
            ).show();
            return;
        }

        if (unitInput.isEmpty()) {
            editTextUnit.setError("Please enter electricity usage");
            editTextUnit.requestFocus();
            return;
        }

        double unit;

        try {
            unit = Double.parseDouble(unitInput);
        } catch (NumberFormatException e) {
            editTextUnit.setError("Please enter a valid number");
            editTextUnit.requestFocus();
            return;
        }

        if (unit < 1 || unit > 1000) {
            editTextUnit.setError(
                    "Electricity usage must be between 1 and 1000 kWh"
            );
            editTextUnit.requestFocus();
            return;
        }

        if (spinnerRebate.getSelectedItemPosition() == 0) {
            Toast.makeText(
                    MainActivity.this,
                    "Please select a rebate percentage",
                    Toast.LENGTH_SHORT
            ).show();
            return;
        }

        int rebatePercentage =
                spinnerRebate.getSelectedItemPosition() - 1;

        totalCharge = calculateBlockCharge(unit);

        double rebateAmount =
                totalCharge * rebatePercentage / 100.0;

        finalCost = totalCharge - rebateAmount;

        billCalculated = true;

        textViewTotalCharge.setText(
                String.format("Total Charge: RM %.2f", totalCharge)
        );

        textViewFinalCost.setText(
                String.format(
                        "Final Cost After Rebate: RM %.2f",
                        finalCost
                )
        );

        Toast.makeText(
                MainActivity.this,
                "Bill calculated successfully",
                Toast.LENGTH_SHORT
        ).show();
    }

    private void saveBill() {

        if (!billCalculated) {
            Toast.makeText(
                    MainActivity.this,
                    "Please calculate the bill first",
                    Toast.LENGTH_SHORT
            ).show();
            return;
        }

        String month =
                spinnerMonth.getSelectedItem().toString();

        double unit = Double.parseDouble(
                editTextUnit.getText().toString().trim()
        );

        int rebate =
                spinnerRebate.getSelectedItemPosition() - 1;

        boolean inserted = databaseHelper.insertBill(
                month,
                unit,
                rebate,
                totalCharge,
                finalCost
        );

        if (inserted) {

            Toast.makeText(
                    MainActivity.this,
                    "Bill saved successfully",
                    Toast.LENGTH_SHORT
            ).show();

            resetForm();

        } else {

            Toast.makeText(
                    MainActivity.this,
                    "Failed to save bill",
                    Toast.LENGTH_SHORT
            ).show();
        }
    }

    private void resetForm() {

        spinnerMonth.setSelection(0);
        spinnerRebate.setSelection(0);

        editTextUnit.setText("");

        textViewTotalCharge.setText(
                "Total Charge: RM 0.00"
        );

        textViewFinalCost.setText(
                "Final Cost: RM 0.00"
        );

        totalCharge = 0.0;
        finalCost = 0.0;
        billCalculated = false;
    }


    private double calculateBlockCharge(double unit) {

        if (unit <= 200) {

            return unit * 0.218;

        } else if (unit <= 300) {

            return (200 * 0.218)
                    + ((unit - 200) * 0.334);

        } else if (unit <= 600) {

            return (200 * 0.218)
                    + (100 * 0.334)
                    + ((unit - 300) * 0.516);

        } else {

            return (200 * 0.218)
                    + (100 * 0.334)
                    + (300 * 0.516)
                    + ((unit - 600) * 0.546);
        }
    }

}