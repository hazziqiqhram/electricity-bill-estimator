package com.example.electricitybillestimator;

import android.database.Cursor;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.Locale;

public class EditBillActivity extends AppCompatActivity {

    private Spinner spinnerEditMonth;
    private Spinner spinnerEditRebate;
    private EditText editTextEditUnit;
    private TextView textViewEditTotalCharge;
    private TextView textViewEditFinalCost;
    private Button buttonRecalculate;
    private Button buttonUpdateBill;

    private DatabaseHelper databaseHelper;

    private int billId;
    private double totalCharge;
    private double finalCost;
    private boolean billCalculated = false;

    private final String[] months = {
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

    private final String[] rebates = {
            "Select Rebate",
            "0%",
            "1%",
            "2%",
            "3%",
            "4%",
            "5%"
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_bill);

        spinnerEditMonth = findViewById(R.id.spinnerEditMonth);
        spinnerEditRebate = findViewById(R.id.spinnerEditRebate);
        editTextEditUnit = findViewById(R.id.editTextEditUnit);
        textViewEditTotalCharge = findViewById(R.id.textViewEditTotalCharge);
        textViewEditFinalCost = findViewById(R.id.textViewEditFinalCost);
        buttonRecalculate = findViewById(R.id.buttonRecalculate);
        buttonUpdateBill = findViewById(R.id.buttonUpdateBill);

        databaseHelper = new DatabaseHelper(this);

        setupSpinners();

        billId = getIntent().getIntExtra("BILL_ID", -1);

        if (billId == -1) {
            Toast.makeText(
                    this,
                    "Bill record not found",
                    Toast.LENGTH_SHORT
            ).show();

            finish();
            return;
        }

        loadBillData();

        buttonRecalculate.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                calculateBill();
            }
        });

        buttonUpdateBill.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                updateBill();
            }
        });
    }

    private void setupSpinners() {

        ArrayAdapter<String> monthAdapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                months
        );

        monthAdapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item
        );

        spinnerEditMonth.setAdapter(monthAdapter);

        ArrayAdapter<String> rebateAdapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                rebates
        );

        rebateAdapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item
        );

        spinnerEditRebate.setAdapter(rebateAdapter);
    }

    private void loadBillData() {

        Cursor cursor = databaseHelper.getBillById(billId);

        if (cursor != null && cursor.moveToFirst()) {

            String month = cursor.getString(
                    cursor.getColumnIndexOrThrow(
                            DatabaseHelper.COLUMN_MONTH
                    )
            );

            double unit = cursor.getDouble(
                    cursor.getColumnIndexOrThrow(
                            DatabaseHelper.COLUMN_UNIT
                    )
            );

            int rebate = cursor.getInt(
                    cursor.getColumnIndexOrThrow(
                            DatabaseHelper.COLUMN_REBATE
                    )
            );

            totalCharge = cursor.getDouble(
                    cursor.getColumnIndexOrThrow(
                            DatabaseHelper.COLUMN_TOTAL_CHARGE
                    )
            );

            finalCost = cursor.getDouble(
                    cursor.getColumnIndexOrThrow(
                            DatabaseHelper.COLUMN_FINAL_COST
                    )
            );

            spinnerEditMonth.setSelection(getMonthPosition(month));
            spinnerEditRebate.setSelection(rebate + 1);

            editTextEditUnit.setText(
                    String.format(
                            Locale.getDefault(),
                            "%.2f",
                            unit
                    )
            );

            textViewEditTotalCharge.setText(
                    String.format(
                            Locale.getDefault(),
                            "Total Charge: RM %.2f",
                            totalCharge
                    )
            );

            textViewEditFinalCost.setText(
                    String.format(
                            Locale.getDefault(),
                            "Final Cost: RM %.2f",
                            finalCost
                    )
            );

            billCalculated = true;

        } else {

            Toast.makeText(
                    this,
                    "Unable to load bill data",
                    Toast.LENGTH_SHORT
            ).show();

            finish();
        }

        if (cursor != null) {
            cursor.close();
        }
    }

    private int getMonthPosition(String month) {

        for (int i = 0; i < months.length; i++) {

            if (months[i].equals(month)) {
                return i;
            }
        }

        return 0;
    }

    private void calculateBill() {

        billCalculated = false;

        String unitInput =
                editTextEditUnit.getText().toString().trim();

        if (spinnerEditMonth.getSelectedItemPosition() == 0) {

            Toast.makeText(
                    this,
                    "Please select a month",
                    Toast.LENGTH_SHORT
            ).show();

            return;
        }

        if (unitInput.isEmpty()) {

            editTextEditUnit.setError(
                    "Please enter electricity usage"
            );

            editTextEditUnit.requestFocus();
            return;
        }

        double unit;

        try {

            unit = Double.parseDouble(unitInput);

        } catch (NumberFormatException e) {

            editTextEditUnit.setError(
                    "Please enter a valid number"
            );

            editTextEditUnit.requestFocus();
            return;
        }

        if (unit < 1 || unit > 1000) {

            editTextEditUnit.setError(
                    "Electricity usage must be between 1 and 1000 kWh"
            );

            editTextEditUnit.requestFocus();
            return;
        }

        if (spinnerEditRebate.getSelectedItemPosition() == 0) {

            Toast.makeText(
                    this,
                    "Please select a rebate percentage",
                    Toast.LENGTH_SHORT
            ).show();

            return;
        }

        int rebatePercentage =
                spinnerEditRebate.getSelectedItemPosition() - 1;

        totalCharge = calculateBlockCharge(unit);

        double rebateAmount =
                totalCharge * rebatePercentage / 100.0;

        finalCost = totalCharge - rebateAmount;

        billCalculated = true;

        textViewEditTotalCharge.setText(
                String.format(
                        Locale.getDefault(),
                        "Total Charge: RM %.2f",
                        totalCharge
                )
        );

        textViewEditFinalCost.setText(
                String.format(
                        Locale.getDefault(),
                        "Final Cost: RM %.2f",
                        finalCost
                )
        );

        Toast.makeText(
                this,
                "Bill recalculated successfully",
                Toast.LENGTH_SHORT
        ).show();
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

    private void updateBill() {

        if (!billCalculated) {

            Toast.makeText(
                    this,
                    "Please recalculate the bill first",
                    Toast.LENGTH_SHORT
            ).show();

            return;
        }

        String month =
                spinnerEditMonth.getSelectedItem().toString();

        double unit;

        try {

            unit = Double.parseDouble(
                    editTextEditUnit.getText().toString().trim()
            );

        } catch (NumberFormatException e) {

            editTextEditUnit.setError(
                    "Please enter a valid number"
            );

            return;
        }

        int rebate =
                spinnerEditRebate.getSelectedItemPosition() - 1;

        boolean updated = databaseHelper.updateBill(
                billId,
                month,
                unit,
                rebate,
                totalCharge,
                finalCost
        );

        if (updated) {

            Toast.makeText(
                    this,
                    "Bill updated successfully",
                    Toast.LENGTH_SHORT
            ).show();

            finish();

        } else {

            Toast.makeText(
                    this,
                    "Failed to update bill",
                    Toast.LENGTH_SHORT
            ).show();
        }
    }
}