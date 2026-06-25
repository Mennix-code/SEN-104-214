package com.sen204.myfirstapp;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    private TextView tvDisplay;
    private String currentInput = "";
    private String operator = "";
    private double firstNumber = 0;
    private boolean isOperatorClicked = false;
    private String activeScientificFunction = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        tvDisplay = findViewById(R.id.tvDisplay);

        // Numeric Inputs Binding
        int[] numberIds = {
                R.id.btn0, R.id.btn1, R.id.btn2, R.id.btn3, R.id.btn4,
                R.id.btn5, R.id.btn6, R.id.btn7, R.id.btn8, R.id.btn9, R.id.btnDot
        };

        View.OnClickListener numberListener = new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Button button = (Button) v;
                if (isOperatorClicked) {
                    currentInput = "";
                    isOperatorClicked = false;
                }
                if (button.getText().toString().equals(".") && currentInput.contains(".")) return;

                currentInput += button.getText().toString();
                refreshDisplay();
            }
        };

        for (int id : numberIds) {
            findViewById(id).setOnClickListener(numberListener);
        }

        // Standard Operation Bindings (+, —, ×, ÷)
        int[] operatorIds = {R.id.btnPlus, R.id.btnSubtract, R.id.btnMultiply, R.id.btnDivide};
        View.OnClickListener operatorListener = new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Button button = (Button) v;
                if (!currentInput.isEmpty()) {
                    firstNumber = Double.parseDouble(currentInput);
                    operator = button.getText().toString();
                    activeScientificFunction = "";
                    isOperatorClicked = true;
                    tvDisplay.setText(formatNumber(firstNumber) + " " + operator);
                }
            }
        };

        for (int id : operatorIds) {
            findViewById(id).setOnClickListener(operatorListener);
        }

        // Scientific Operation Bindings (sin, cos, tan, √)
        int[] scientificIds = {R.id.btnSin, R.id.btnCos, R.id.btnTan, R.id.btnRoot};
        View.OnClickListener scientificListener = new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Button button = (Button) v;
                activeScientificFunction = button.getText().toString();
                currentInput = "";
                tvDisplay.setText(activeScientificFunction + "(");
            }
        };

        for (int id : scientificIds) {
            findViewById(id).setOnClickListener(scientificListener);
        }

        // SMART BACKSPACE LOGIC
        findViewById(R.id.btnBack).setOnClickListener(v -> {
            if (!currentInput.isEmpty()) {
                // Scenario 1: Delete last character of current entry
                currentInput = currentInput.substring(0, currentInput.length() - 1);
            } else if (!operator.isEmpty()) {
                // Scenario 2: Delete standard operator, bring back the first number to edit state
                operator = "";
                currentInput = formatNumber(firstNumber);
                isOperatorClicked = false;
            } else if (!activeScientificFunction.isEmpty()) {
                // Scenario 3: Remove scientific functions completely
                activeScientificFunction = "";
            }
            refreshDisplay();
        });

        // Clear All Button
        findViewById(R.id.btnC).setOnClickListener(v -> {
            currentInput = "";
            firstNumber = 0;
            operator = "";
            activeScientificFunction = "";
            tvDisplay.setText("0");
        });

        // Calculation processing triggers on Equal press
        findViewById(R.id.btnEqual).setOnClickListener(v -> {
            double result = 0;

            if (!activeScientificFunction.isEmpty() && !currentInput.isEmpty()) {
                double val = Double.parseDouble(currentInput);

                switch (activeScientificFunction) {
                    case "sin": result = Math.sin(Math.toRadians(val)); break;
                    case "cos": result = Math.cos(Math.toRadians(val)); break;
                    case "tan": result = Math.tan(Math.toRadians(val)); break;
                    case "√":
                        if (val >= 0) {
                            result = Math.sqrt(val);
                        } else {
                            tvDisplay.setText("Error");
                            return;
                        }
                        break;
                }
                activeScientificFunction = "";
                updateDisplay(result);
            }
            else if (!currentInput.isEmpty() && !operator.isEmpty()) {
                double secondNumber = Double.parseDouble(currentInput);

                switch (operator) {
                    case "+": result = firstNumber + secondNumber; break;
                    case "—": result = firstNumber - secondNumber; break;
                    case "×": result = firstNumber * secondNumber; break;
                    case "÷":
                        if (secondNumber != 0) result = firstNumber / secondNumber;
                        else { tvDisplay.setText("Error"); return; }
                        break;
                }
                operator = "";
                updateDisplay(result);
            }
        });
    }

    private void refreshDisplay() {
        if (currentInput.isEmpty()) {
            if (!activeScientificFunction.isEmpty()) {
                tvDisplay.setText(activeScientificFunction + "(");
            } else if (!operator.isEmpty()) {
                tvDisplay.setText(formatNumber(firstNumber) + " " + operator);
            } else {
                tvDisplay.setText("0");
            }
        } else {
            if (!activeScientificFunction.isEmpty()) {
                tvDisplay.setText(activeScientificFunction + "(" + currentInput + ")");
            } else if (!operator.isEmpty()) {
                tvDisplay.setText(formatNumber(firstNumber) + " " + operator + " " + currentInput);
            } else {
                tvDisplay.setText(currentInput);
            }
        }
    }

    private String formatNumber(double num) {
        if (num % 1 == 0) return String.valueOf((int) num);
        return String.valueOf(num);
    }

    private void updateDisplay(double result) {
        if (result % 1 == 0) {
            tvDisplay.setText(String.valueOf((int) result));
        } else {
            tvDisplay.setText(String.format("%.6f", result).replaceAll("0+$", "").replaceAll("\\.$", ""));
        }
        currentInput = tvDisplay.getText().toString();
    }
}