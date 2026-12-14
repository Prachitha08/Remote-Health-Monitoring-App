package com.example.remotehealthmonitor;

import android.content.Intent;
import android.os.Bundle;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.*;
import java.util.*;

public class DashboardActivity extends AppCompatActivity {
    private FirebaseAuth auth;
    private FirebaseFirestore db;
    private TextView heart, spo2, temp, bp, alert, welcome, roleView;
    private ListenerRegistration profileListener, readingListener;

    @Override protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_dashboard);
        auth=FirebaseAuth.getInstance(); db=FirebaseFirestore.getInstance();
        heart=findViewById(R.id.heartRateText); spo2=findViewById(R.id.spo2Text);
        temp=findViewById(R.id.tempText); bp=findViewById(R.id.bpText);
        alert=findViewById(R.id.alertText); welcome=findViewById(R.id.welcomeText);
        roleView=findViewById(R.id.roleText);
        if (auth.getCurrentUser()==null) { logout(); return; }
        String uid=auth.getCurrentUser().getUid();
        profileListener=db.collection("users").document(uid).addSnapshotListener((doc,error)->{
            if(error!=null || doc==null || !doc.exists()) return;
            String role=doc.getString("role"), name=doc.getString("name");
            welcome.setText("Welcome, "+(name==null?"User":name));
            roleView.setText("Account type: "+role);
            // Patients see their own readings. Doctor access should be granted through
            // an explicit patient-doctor relationship and matching Firestore rules.
            String patientId=uid;
            listenForReadings(patientId);
        });
        findViewById(R.id.addReadingButton).setOnClickListener(v -> addDemoReading(uid));
        findViewById(R.id.logoutButton).setOnClickListener(v -> logout());
    }

    private void listenForReadings(String patientId) {
        if (readingListener!=null) readingListener.remove();
        readingListener=db.collection("users").document(patientId).collection("readings")
            .orderBy("timestamp", Query.Direction.DESCENDING).limit(1)
            .addSnapshotListener((snap,error)->{
                if(error!=null || snap==null || snap.isEmpty()) return;
                DocumentSnapshot d=snap.getDocuments().get(0);
                long hr=value(d,"heartRate"), oxygen=value(d,"spo2");
                double c=d.getDouble("temperature")==null?0:d.getDouble("temperature");
                long sys=value(d,"systolic"), dia=value(d,"diastolic");
                heart.setText("Heart rate: "+hr+" bpm");
                spo2.setText("SpO2: "+oxygen+" %");
                temp.setText(String.format(Locale.getDefault(),"Temperature: %.1f °C",c));
                bp.setText("Blood pressure: "+sys+"/"+dia+" mmHg");
                List<String> warnings=new ArrayList<>();
                if(hr<50 || hr>120) warnings.add("Heart rate outside demo threshold");
                if(oxygen<92) warnings.add("Low SpO2");
                if(c<35 || c>38) warnings.add("Temperature outside demo threshold");
                if(sys>=140 || dia>=90) warnings.add("Blood pressure elevated");
                alert.setText(warnings.isEmpty()?"No threshold alerts":String.join("\n",warnings));
                alert.setTextColor(warnings.isEmpty()?0xFF2E7D32:0xFFC62828);
            });
    }
    private long value(DocumentSnapshot d,String key) {
        Long v=d.getLong(key); return v==null?0:v;
    }
    private void addDemoReading(String uid) {
        // Clearly labelled simulated values for testing; not medical measurements.
        Random random=new Random();
        Map<String,Object> reading=new HashMap<>();
        reading.put("heartRate",65+random.nextInt(65));
        reading.put("spo2",90+random.nextInt(10));
        reading.put("temperature",36.2+random.nextDouble()*2.0);
        reading.put("systolic",105+random.nextInt(45));
        reading.put("diastolic",65+random.nextInt(30));
        reading.put("source","SIMULATED_DEMO");
        reading.put("timestamp",System.currentTimeMillis());
        db.collection("users").document(uid).collection("readings").add(reading)
            .addOnSuccessListener(x -> Toast.makeText(this,"Demo reading saved",Toast.LENGTH_SHORT).show())
            .addOnFailureListener(e -> Toast.makeText(this,e.getMessage(),Toast.LENGTH_LONG).show());
    }
    private void logout() {
        if(auth!=null) auth.signOut();
        startActivity(new Intent(this,LoginActivity.class)); finish();
    }
    @Override protected void onDestroy() {
        super.onDestroy();
        if(profileListener!=null) profileListener.remove();
        if(readingListener!=null) readingListener.remove();
    }
}
