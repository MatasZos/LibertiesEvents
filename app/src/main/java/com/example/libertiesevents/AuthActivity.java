package com.example.libertiesevents;

import android.os.Bundle;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import android.content.Intent;
import android.view.View;
import android.widget.EditText;
import android.widget.Toast;

import com.google.firebase.auth.FirebaseAuth;

public class AuthActivity extends AppCompatActivity {
    private FirebaseAuth mAuth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_auth);
        mAuth = FirebaseAuth.getInstance();

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
    }

    public void loginClick(View button){
        String email = ((EditText) findViewById(R.id.editText1)).getText().toString().trim();
        String password = ((EditText) findViewById(R.id.editText2)).getText().toString();

        if(!validateForm(email,password)){
            return;
        }

        mAuth.signInWithEmailAndPassword(email,password).addOnCompleteListener(this,task -> {
            if(task.isSuccessful()){
                goToMainActivity();
            }else{
                Toast.makeText(this, "Login failed. Check your details and try again.",Toast.LENGTH_SHORT).show();
            }
        });
    }

    public void registerClick(View button){
        String email = ((EditText) findViewById(R.id.editText1)).getText().toString().trim();
        String password = ((EditText) findViewById(R.id.editText2)).getText().toString();

        if(!validateForm(email,password)){
            return;
        }

        mAuth.createUserWithEmailAndPassword(email, password).addOnCompleteListener(this, task -> {
            if (task.isSuccessful()) {
                goToMainActivity();
            }else{
                Toast.makeText(this, "Registration failed. Check your details and try again.",Toast.LENGTH_SHORT).show();
            }
        });
    }

    private boolean validateForm(String email, String password){
        if(email.isEmpty()){
            Toast.makeText(this, "Email is required.", Toast.LENGTH_SHORT).show();
            return false;
        }

        if(password.length() <6){
            Toast.makeText(this, "Password must be at least 6 characters.",Toast.LENGTH_SHORT).show();
            return false;
        }
        return true;
    }

    private void goToMainActivity(){
        Intent intent = new Intent(this, MainActivity.class);
        startActivity(intent);
        finish();
    }
}