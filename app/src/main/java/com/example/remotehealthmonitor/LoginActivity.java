package com.example.remotehealthmonitor;

import android.content.Intent;
import android.os.Bundle;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import com.google.firebase.auth.FirebaseAuth;

public class LoginActivity extends AppCompatActivity {
    private FirebaseAuth auth;
    @Override protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        auth = FirebaseAuth.getInstance();
        if (auth.getCurrentUser() != null) {
            startActivity(new Intent(this, DashboardActivity.class)); finish(); return;
        }
        setContentView(R.layout.activity_login);
        EditText email = findViewById(R.id.emailInput), password = findViewById(R.id.passwordInput);
        findViewById(R.id.loginButton).setOnClickListener(v -> {
            String e = email.getText().toString().trim(), p = password.getText().toString();
            if (e.isEmpty() || p.isEmpty()) { toast("Enter email and password"); return; }
            auth.signInWithEmailAndPassword(e, p).addOnCompleteListener(task -> {
                if (task.isSuccessful()) { startActivity(new Intent(this, DashboardActivity.class)); finish(); }
                else toast(task.getException() != null ? task.getException().getMessage() : "Login failed");
            });
        });
        findViewById(R.id.registerButton).setOnClickListener(v ->
            startActivity(new Intent(this, RegisterActivity.class)));
    }
    private void toast(String s) { Toast.makeText(this, s, Toast.LENGTH_LONG).show(); }
}
