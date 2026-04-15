package com.example.exp1;

import androidx.appcompat.app.AppCompatActivity;
import android.os.Bundle;
import android.widget.*;
import android.database.Cursor;
import android.view.*;
import android.content.Intent;
import java.util.*;

public class MainActivity extends AppCompatActivity {

    int userId;

    EditText incomeInput, expenseInput, incomeTitle, expenseTitle;
    Button addIncomeBtn, addExpenseBtn, logoutBtn;
    TextView incomeTxt, expenseTxt, savingsTxt;
    ListView incomeList, expenseList;
    DBHelper db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        userId = getIntent().getIntExtra("userId", -1);

        db = new DBHelper(this);

        incomeInput = findViewById(R.id.incomeInput);
        expenseInput = findViewById(R.id.expenseInput);
        incomeTitle = findViewById(R.id.incomeTitle);
        expenseTitle = findViewById(R.id.expenseTitle);

        addIncomeBtn = findViewById(R.id.addIncomeBtn);
        addExpenseBtn = findViewById(R.id.addExpenseBtn);
        logoutBtn = findViewById(R.id.logoutBtn);

        incomeTxt = findViewById(R.id.incomeTxt);
        expenseTxt = findViewById(R.id.expenseTxt);
        savingsTxt = findViewById(R.id.savingsTxt);

        incomeList = findViewById(R.id.incomeList);
        expenseList = findViewById(R.id.expenseList);

        displayData();

        addIncomeBtn.setOnClickListener(v -> {
            String amt = incomeInput.getText().toString();
            String title = incomeTitle.getText().toString();
            if (amt.isEmpty() || title.isEmpty()) return;

            db.insertData(userId, Integer.parseInt(amt), "Income", title);
            displayData();
        });

        addExpenseBtn.setOnClickListener(v -> {
            String amt = expenseInput.getText().toString();
            String title = expenseTitle.getText().toString();
            if (amt.isEmpty() || title.isEmpty()) return;

            db.insertData(userId, Integer.parseInt(amt), "Expense", title);
            displayData();
        });

        logoutBtn.setOnClickListener(v -> {
            startActivity(new Intent(this, LoginActivity.class));
            finish();
        });
    }

    private void displayData() {
        Cursor cursor = db.getData(userId);

        ArrayList<String> incomeItems = new ArrayList<>();
        ArrayList<Integer> incomeIds = new ArrayList<>();
        ArrayList<String> expenseItems = new ArrayList<>();
        ArrayList<Integer> expenseIds = new ArrayList<>();

        int totalIncome = 0, totalExpense = 0;

        while (cursor.moveToNext()) {
            int id = cursor.getInt(0);
            int amt = cursor.getInt(2);
            String cat = cursor.getString(3);
            String title = cursor.getString(4);

            if (cat.equals("Income")) {
                totalIncome += amt;
                incomeItems.add(title + ": ₹" + amt);
                incomeIds.add(id);
            } else {
                totalExpense += amt;
                expenseItems.add(title + ": ₹" + amt);
                expenseIds.add(id);
            }
        }

        incomeTxt.setText("Income ₹" + totalIncome);
        expenseTxt.setText("Expense ₹" + totalExpense);
        savingsTxt.setText("Savings ₹" + (totalIncome - totalExpense));

        incomeList.setAdapter(new CustomAdapter(incomeItems, incomeIds));
        expenseList.setAdapter(new CustomAdapter(expenseItems, expenseIds));

        cursor.close();
    }

    class CustomAdapter extends BaseAdapter {
        ArrayList<String> items;
        ArrayList<Integer> ids;

        CustomAdapter(ArrayList<String> items, ArrayList<Integer> ids) {
            this.items = items;
            this.ids = ids;
        }

        public int getCount() { return items.size(); }
        public Object getItem(int i) { return items.get(i); }
        public long getItemId(int i) { return ids.get(i); }

        public View getView(int i, View view, ViewGroup parent) {
            if (view == null) {
                view = getLayoutInflater().inflate(R.layout.list_item, parent, false);
            }

            TextView txt = view.findViewById(R.id.itemText);
            Button btn = view.findViewById(R.id.deleteItemBtn);

            txt.setText(items.get(i));

            btn.setOnClickListener(v -> {
                db.deleteData(ids.get(i));
                displayData();
            });

            return view;
        }
    }
}