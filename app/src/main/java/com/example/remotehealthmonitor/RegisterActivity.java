package com.example.remotehealthmonitor;

import android.content.Intent;
import android.os.Bundle;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import java.util.HashMap;
import java.util.Map;

public class RegisterActivity extends AppCompatActivity {
    private FirebaseAuth auth;
    private FirebaseFirestore db;
    @Override protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);
        auth = FirebaseAuth.getInstance(); db = FirebaseFirestore.getInstance();
        EditText name = findViewById(R.id.nameInput), email = findViewById(R.id.emailInput);
        EditText password = findViewById(R.id.passwordInput);
        Spinner role = findViewById(R.id.roleSpinner);
        findViewById(R.id.registerButton).setOnClickListener(v -> {
            String n=name.getText().toString().trim(), e=email.getText().toString().trim();
            String p=password.getText().toString(), r=role.getSelectedItem().toString();
            if (n.isEmpty() || e.isEmpty() || p.length()<6) {
                Toast.makeText(this,"Enter name, valid email and password (6+ characters)",Toast.LENGTH_LONG).show(); return;
            }
            auth.createUserWithEmailAndPassword(e,p).addOnCompleteListener(task -> {
                if (!task.isSuccessful()) { Toast.makeText(this, task.getException().getMessage(), Toast.LENGTH_LONG).show(); return; }
                String uid=auth.getCurrentUser().getUid();
                Map<String,Object> profile=new HashMap<>();
                profile.put("name",n); profile.put("email",e); profile.put("role",r);
                profile.put("createdAt",System.currentTimeMillis());
                db.collection("users").document(uid).set(profile).addOnSuccessListener(x -> {
                    startActivity(new Intent(this,DashboardActivity.class)); finish();
                }).addOnFailureListener(err -> Toast.makeText(this,err.getMessage(),Toast.LENGTH_LONG).show());
            });
        });
    }
}
