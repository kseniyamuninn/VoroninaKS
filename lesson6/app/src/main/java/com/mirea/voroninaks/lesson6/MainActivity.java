package com.mirea.voroninaks.lesson6;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    private EditText editGroup;
    private EditText editNumber;
    private EditText editMovie;
    private Button buttonSave;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        editGroup = findViewById(R.id.editGroup);
        editNumber = findViewById(R.id.editNumber);
        editMovie = findViewById(R.id.editMovie);
        buttonSave = findViewById(R.id.buttonSave);

        loadData();

        buttonSave.setOnClickListener(v -> saveData());
    }

    private void saveData() {
        SharedPreferences sharedPref = getSharedPreferences("mirea_settings", Context.MODE_PRIVATE);
        SharedPreferences.Editor editor = sharedPref.edit();
        editor.putString("GROUP", editGroup.getText().toString());
        editor.putInt("NUMBER", Integer.parseInt(editNumber.getText().toString()));
        editor.putString("MOVIE", editMovie.getText().toString());
        editor.apply();
    }

    private void loadData() {
        SharedPreferences sharedPref = getSharedPreferences("mirea_settings", Context.MODE_PRIVATE);
        String group = sharedPref.getString("GROUP", "");
        int number = sharedPref.getInt("NUMBER", 0);
        String movie = sharedPref.getString("MOVIE", "");

        editGroup.setText(group);
        if (number != 0) {
            editNumber.setText(String.valueOf(number));
        }
        editMovie.setText(movie);
    }
}