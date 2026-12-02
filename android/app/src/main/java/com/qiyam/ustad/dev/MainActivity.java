package com.qiyam.ustad.dev;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.LinearLayout;
import androidx.appcompat.app.AppCompatActivity;

/** Menu utama: satu tombol untuk setiap bacaan. */
public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        LinearLayout menu = findViewById(R.id.menuLayout);
        for (ReadingSection section : ReadingSection.values()) {
            Button button = (Button) getLayoutInflater().inflate(R.layout.item_menu_button, menu, false);
            button.setText(section.titleRes);
            button.setOnClickListener(view -> openSection(section));
            menu.addView(button);
        }
    }

    private void openSection(ReadingSection section) {
        Intent intent = new Intent(this, ReaderActivity.class);
        intent.putExtra(ReaderActivity.EXTRA_SECTION, section.name());
        startActivity(intent);
    }
}
