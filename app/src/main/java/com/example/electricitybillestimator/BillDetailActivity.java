package com.example.electricitybillestimator;

import android.database.Cursor;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import android.content.Intent;
import android.view.View;
import android.content.DialogInterface;
import androidx.appcompat.app.AlertDialog;

import androidx.appcompat.app.AppCompatActivity;

import java.util.Locale;

public class BillDetailActivity extends AppCompatActivity {

    private TextView textViewDetailMonth;
    private TextView textViewDetailUnit;
    private TextView textViewDetailTotalCharge;
    private TextView textViewDetailRebate;
    private TextView textViewDetailFinalCost;

    private Button buttonEditBill;
    private Button buttonDeleteBill;

    private DatabaseHelper databaseHelper;

    private int billId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_bill_detail);

        textViewDetailMonth =
                findViewById(R.id.textViewDetailMonth);

        textViewDetailUnit =
                findViewById(R.id.textViewDetailUnit);

        textViewDetailTotalCharge =
                findViewById(R.id.textViewDetailTotalCharge);

        textViewDetailRebate =
                findViewById(R.id.textViewDetailRebate);

        textViewDetailFinalCost =
                findViewById(R.id.textViewDetailFinalCost);

        buttonEditBill =
                findViewById(R.id.buttonEditBill);

        buttonDeleteBill =
                findViewById(R.id.buttonDeleteBill);

        databaseHelper = new DatabaseHelper(this);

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

        buttonEditBill.setOnClickListener(
                new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {

                        Intent intent = new Intent(
                                BillDetailActivity.this,
                                EditBillActivity.class
                        );

                        intent.putExtra(
                                "BILL_ID",
                                billId
                        );

                        startActivity(intent);
                    }
                }
        );

        buttonDeleteBill.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                showDeleteConfirmation();
            }
        });

        loadBillDetails();
    }

    @Override
    protected void onResume() {
        super.onResume();

        if (billId != -1) {
            loadBillDetails();
        }
    }

    private void loadBillDetails() {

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

            double totalCharge = cursor.getDouble(
                    cursor.getColumnIndexOrThrow(
                            DatabaseHelper.COLUMN_TOTAL_CHARGE
                    )
            );

            double finalCost = cursor.getDouble(
                    cursor.getColumnIndexOrThrow(
                            DatabaseHelper.COLUMN_FINAL_COST
                    )
            );

            textViewDetailMonth.setText(
                    "Month: " + month
            );

            textViewDetailUnit.setText(
                    String.format(
                            Locale.getDefault(),
                            "Electricity Unit: %.2f kWh",
                            unit
                    )
            );

            textViewDetailTotalCharge.setText(
                    String.format(
                            Locale.getDefault(),
                            "Total Charge: RM %.2f",
                            totalCharge
                    )
            );

            textViewDetailRebate.setText(
                    "Rebate: " + rebate + "%"
            );

            textViewDetailFinalCost.setText(
                    String.format(
                            Locale.getDefault(),
                            "Final Cost: RM %.2f",
                            finalCost
                    )
            );

        } else {

            Toast.makeText(
                    this,
                    "Unable to load bill details",
                    Toast.LENGTH_SHORT
            ).show();

            finish();
        }

        if (cursor != null) {
            cursor.close();
        }
    }

    private void showDeleteConfirmation() {

        new AlertDialog.Builder(this)
                .setTitle("Delete Bill")
                .setMessage("Are you sure you want to delete this bill?")
                .setPositiveButton(
                        "Delete",
                        new DialogInterface.OnClickListener() {
                            @Override
                            public void onClick(
                                    DialogInterface dialog,
                                    int which
                            ) {
                                deleteBill();
                            }
                        }
                )
                .setNegativeButton(
                        "Cancel",
                        new DialogInterface.OnClickListener() {
                            @Override
                            public void onClick(
                                    DialogInterface dialog,
                                    int which
                            ) {
                                dialog.dismiss();
                            }
                        }
                )
                .show();
    }

    private void deleteBill() {

        boolean deleted =
                databaseHelper.deleteBill(billId);

        if (deleted) {

            Toast.makeText(
                    this,
                    "Bill deleted successfully",
                    Toast.LENGTH_SHORT
            ).show();

            finish();

        } else {

            Toast.makeText(
                    this,
                    "Failed to delete bill",
                    Toast.LENGTH_SHORT
            ).show();
        }
    }
}