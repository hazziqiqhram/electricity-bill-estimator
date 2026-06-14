package com.example.electricitybillestimator;

import android.content.Intent;
import android.database.Cursor;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;
import java.util.Locale;

public class BillListActivity extends AppCompatActivity {

    private ListView listViewBills;
    private TextView textViewEmpty;
    private DatabaseHelper databaseHelper;

    private ArrayList<String> billDisplayList;
    private ArrayList<Integer> billIdList;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_bill_list);

        listViewBills = findViewById(R.id.listViewBills);
        textViewEmpty = findViewById(R.id.textViewEmpty);

        databaseHelper = new DatabaseHelper(this);

        billDisplayList = new ArrayList<>();
        billIdList = new ArrayList<>();

        listViewBills.setOnItemClickListener(
                new AdapterView.OnItemClickListener() {
                    @Override
                    public void onItemClick(
                            AdapterView<?> parent,
                            View view,
                            int position,
                            long id
                    ) {

                        int selectedBillId =
                                billIdList.get(position);

                        Intent intent = new Intent(
                                BillListActivity.this,
                                BillDetailActivity.class
                        );

                        intent.putExtra(
                                "BILL_ID",
                                selectedBillId
                        );

                        startActivity(intent);
                    }
                }
        );

        loadBills();
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadBills();
    }

    private void loadBills() {

        billDisplayList.clear();
        billIdList.clear();

        Cursor cursor = databaseHelper.getAllBills();

        if (cursor == null) {

            Toast.makeText(
                    this,
                    "Unable to load saved bills",
                    Toast.LENGTH_SHORT
            ).show();

            return;
        }

        if (cursor.getCount() == 0) {

            textViewEmpty.setVisibility(View.VISIBLE);
            listViewBills.setVisibility(View.GONE);

        } else {

            textViewEmpty.setVisibility(View.GONE);
            listViewBills.setVisibility(View.VISIBLE);

            while (cursor.moveToNext()) {

                int id = cursor.getInt(
                        cursor.getColumnIndexOrThrow(
                                DatabaseHelper.COLUMN_ID
                        )
                );

                String month = cursor.getString(
                        cursor.getColumnIndexOrThrow(
                                DatabaseHelper.COLUMN_MONTH
                        )
                );

                double finalCost = cursor.getDouble(
                        cursor.getColumnIndexOrThrow(
                                DatabaseHelper.COLUMN_FINAL_COST
                        )
                );

                String displayText = String.format(
                        Locale.getDefault(),
                        "%s\nFinal Cost: RM %.2f",
                        month,
                        finalCost
                );

                billIdList.add(id);
                billDisplayList.add(displayText);
            }
        }

        cursor.close();

        ArrayAdapter<String> adapter =
                new ArrayAdapter<>(
                        this,
                        android.R.layout.simple_list_item_1,
                        billDisplayList
                );

        listViewBills.setAdapter(adapter);
    }
}