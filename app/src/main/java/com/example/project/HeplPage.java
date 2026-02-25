package com.example.project;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.text.Html;
import android.text.method.LinkMovementMethod;
import android.view.View;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class HeplPage extends AppCompatActivity {

    ImageButton btnBa;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_hepl_page);

        btnBa = findViewById(R.id.btnBa);
        TextView helpInfoText = findViewById(R.id.helpInfoTextView);
        helpInfoText.setOnClickListener(v -> {
            Intent emailIntent = new Intent(Intent.ACTION_SENDTO);
            emailIntent.setData(Uri.parse("mailto:stagaiibek@gmail.com"));
            emailIntent.putExtra(Intent.EXTRA_SUBJECT, "Қолдау сұрауы");
            emailIntent.putExtra(Intent.EXTRA_TEXT, "Сәлеметсіз бе, маған көмек керек...");

            try {
                startActivity(Intent.createChooser(emailIntent, "Электрондық пошта таңдаңыз"));
            } catch (android.content.ActivityNotFoundException ex) {
                Toast.makeText(HeplPage.this, "Email қолданбасы табылмады", Toast.LENGTH_SHORT).show();
            }
        });

        btnBa.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });

    }
}