package com.example.dobus;

import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.example.dobus.data.SessionManager;
import com.example.dobus.model.UserAccount;

public class RegisterActivity extends AppCompatActivity {
    private SessionManager sessionManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);
        sessionManager = new SessionManager(this);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle(R.string.registration);
        }
        toolbar.setNavigationOnClickListener(v -> finish());

        EditText fullName = findViewById(R.id.registerFullName);
        EditText phone = findViewById(R.id.registerPhone);
        EditText email = findViewById(R.id.registerEmail);
        EditText password = findViewById(R.id.registerPassword);
        EditText confirmPassword = findViewById(R.id.registerConfirmPassword);
        Button registerButton = findViewById(R.id.registerButton);

        registerButton.setOnClickListener(v -> {
            String nameText = fullName.getText().toString().trim();
            String phoneText = phone.getText().toString().trim();
            String emailText = email.getText().toString().trim();
            String passwordText = password.getText().toString();
            String confirmText = confirmPassword.getText().toString();

            if (TextUtils.isEmpty(nameText) || TextUtils.isEmpty(phoneText)
                    || TextUtils.isEmpty(emailText) || TextUtils.isEmpty(passwordText)) {
                Toast.makeText(this, R.string.fill_all_fields, Toast.LENGTH_SHORT).show();
                return;
            }
            if (!passwordText.equals(confirmText)) {
                Toast.makeText(this, R.string.passwords_not_match, Toast.LENGTH_SHORT).show();
                return;
            }
            try {
                sessionManager.register(new UserAccount(nameText, phoneText, emailText, passwordText));
                Toast.makeText(this, R.string.registration_success, Toast.LENGTH_SHORT).show();
                finish();
            } catch (IllegalArgumentException e) {
                Toast.makeText(this, e.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }
}
