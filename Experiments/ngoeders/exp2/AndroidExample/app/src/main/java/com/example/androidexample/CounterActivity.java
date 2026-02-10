package com.example.androidexample;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;

public class CounterActivity extends AppCompatActivity {

    private TextView numberTxt; // define number textview variable
    private Button increaseBtn; // define increase button variable
    private Button decreaseBtn; // define decrease button variable
    private Button backBtn;     // define back button variable
    private Button resetBtn;

    private int counter;    // counter variable

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_counter);

        /* initialize UI elements */
        numberTxt = findViewById(R.id.number);
        increaseBtn = findViewById(R.id.counter_increase_btn);
        decreaseBtn = findViewById(R.id.counter_decrease_btn);
        backBtn = findViewById(R.id.counter_back_btn);
        resetBtn = findViewById(R.id.counter_reset_btn);

        counter = getIntent().getIntExtra("COUNTER_VALUE", 0);
        numberTxt.setText(String.valueOf(counter));
        updateTextColor();

        /* when increase btn is pressed, counter++, reset number textview */
        increaseBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                numberTxt.setText(String.valueOf(++counter));
                updateTextColor();
            }
        });

        /* when decrease btn is pressed, counter--, reset number textview */
        decreaseBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (counter > 0) {
                    numberTxt.setText(String.valueOf(--counter));
                    updateTextColor();
                }
            }
        });

        /* when back btn is pressed, switch back to MainActivity */
        backBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(CounterActivity.this, MainActivity.class);
                intent.putExtra("NUM", counter);  // key-value to pass to the MainActivity
                startActivity(intent);
            }
        });

        resetBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                counter = 0;
                numberTxt.setText(String.valueOf(counter));
                updateTextColor();
            }
        });
    }

    private void updateTextColor() {
        if (counter == 0) {
            numberTxt.setTextColor(Color.RED);
        }
        else if (counter >= 10 && counter < 100) {
            numberTxt.setTextColor(Color.GREEN);
        }
        else if (counter >= 100) {
            numberTxt.setTextColor(Color.YELLOW);
        }
        else {
            numberTxt.setTextColor(Color.BLUE);
        }
    }
}