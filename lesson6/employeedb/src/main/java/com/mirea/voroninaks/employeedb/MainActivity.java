package com.mirea.voroninaks.employeedb;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import java.util.List;

public class MainActivity extends AppCompatActivity {

    private EditText editName;
    private EditText editSuperpower;
    private EditText editLevel;
    private TextView textView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        editName = findViewById(R.id.editName);
        editSuperpower = findViewById(R.id.editSuperpower);
        editLevel = findViewById(R.id.editLevel);
        textView = findViewById(R.id.textView);
        Button buttonAdd = findViewById(R.id.buttonAdd);
        Button buttonShow = findViewById(R.id.buttonShow);

        buttonAdd.setOnClickListener(v -> addSuperHero());
        buttonShow.setOnClickListener(v -> showAllSuperHeroes());
    }

    private void addSuperHero() {
        AppDatabase db = App.getInstance().getDatabase();
        SuperHeroDao superHeroDao = db.superHeroDao();

        SuperHero superHero = new SuperHero();
        superHero.name = editName.getText().toString();
        superHero.superpower = editSuperpower.getText().toString();
        superHero.level = Integer.parseInt(editLevel.getText().toString());

        superHeroDao.insert(superHero);

        editName.setText("");
        editSuperpower.setText("");
        editLevel.setText("");
    }

    private void showAllSuperHeroes() {
        AppDatabase db = App.getInstance().getDatabase();
        SuperHeroDao superHeroDao = db.superHeroDao();

        List<SuperHero> superHeroes = superHeroDao.getAll();

        StringBuilder result = new StringBuilder();
        for (SuperHero hero : superHeroes) {
            result.append("ID: ").append(hero.id)
                    .append(", Имя: ").append(hero.name)
                    .append(", Сила: ").append(hero.superpower)
                    .append(", Уровень: ").append(hero.level)
                    .append("\n\n");
        }

        textView.setText(result.toString());
    }
}