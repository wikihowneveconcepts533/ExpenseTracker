package com.example.exp1;

import androidx.appcompat.app.AppCompatActivity;
import android.os.Bundle;
import android.widget.*;

public class RegisterActivity extends AppCompatActivity {

    EditText username, password;
    Button registerBtn;
    DBHelper db;

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        setContentView(R.layout.activity_register);

        username = findViewById(R.id.username);
        password = findViewById(R.id.password);
        registerBtn = findViewById(R.id.registerBtn);

        db = new DBHelper(this);

        registerBtn.setOnClickListener(v -> {

            String user = username.getText().toString().trim();
            String pass = password.getText().toString().trim();

            if (user.isEmpty()) {
                username.setError("Username required");
                return;
            }

            if (pass.isEmpty()) {
                password.setError("Password required");
                return;
            }

            if (db.userExists(user)) {
                username.setError("Username already exists");
                return;
            }

            if (db.registerUser(user, pass)) {
                Toast.makeText(this, "Registered!", Toast.LENGTH_SHORT).show();
                finish();
            }
        });
    }
}