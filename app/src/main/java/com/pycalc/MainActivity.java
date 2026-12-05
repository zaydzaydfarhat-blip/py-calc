package com.pycalc;

import android.app.Activity;
import android.os.Bundle;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.math.BigDecimal;
import java.math.MathContext;

public class MainActivity extends Activity {
    private TextView expressionView;
    private TextView displayView;
    private String current = "0";
    private String stored = "";
    private String operator = "";
    private String expression = "";
    private boolean startNewNumber = true;
    private boolean hasError = false;

    private final int background = Color.rgb(15, 20, 32);
    private final int panel = Color.rgb(25, 32, 48);
    private final int numberColor = Color.rgb(43, 54, 75);
    private final int accent = Color.rgb(91, 141, 239);
    private final int textColor = Color.rgb(245, 247, 252);
    private final int muted = Color.rgb(157, 169, 190);

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        getWindow().setStatusBarColor(background);
        getWindow().setNavigationBarColor(background);
        getWindow().getDecorView().setSystemUiVisibility(0);
        buildInterface();
        refreshDisplay();
    }

    private void buildInterface() {
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(18), dp(20), dp(18), dp(14));
        root.setBackgroundColor(background);

        TextView title = new TextView(this);
        title.setText("PY-CALC");
        title.setTextColor(muted);
        title.setTextSize(13);
        title.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        title.setLetterSpacing(0.18f);
        root.addView(title, new LinearLayout.LayoutParams(-1, dp(36)));

        LinearLayout displayPanel = new LinearLayout(this);
        displayPanel.setOrientation(LinearLayout.VERTICAL);
        displayPanel.setGravity(Gravity.BOTTOM | Gravity.END);
        displayPanel.setPadding(dp(18), dp(16), dp(18), dp(18));
        displayPanel.setBackground(roundRect(panel, 24));
        LinearLayout.LayoutParams panelParams = new LinearLayout.LayoutParams(-1, 0, 1.1f);
        panelParams.bottomMargin = dp(18);
        root.addView(displayPanel, panelParams);

        expressionView = new TextView(this);
        expressionView.setTextColor(muted);
        expressionView.setTextSize(18);
        expressionView.setGravity(Gravity.END);
        displayPanel.addView(expressionView, new LinearLayout.LayoutParams(-1, dp(38)));

        displayView = new TextView(this);
        displayView.setTextColor(textColor);
        displayView.setTextSize(48);
        displayView.setSingleLine(true);
        displayView.setGravity(Gravity.END | Gravity.CENTER_VERTICAL);
        displayView.setTypeface(Typeface.DEFAULT, Typeface.NORMAL);
        displayPanel.addView(displayView, new LinearLayout.LayoutParams(-1, dp(76)));

        String[][] keys = {
            {"AC", "DEL", "%", "÷"},
            {"7", "8", "9", "×"},
            {"4", "5", "6", "−"},
            {"1", "2", "3", "+"},
            {"±", "0", ".", "="}
        };

        LinearLayout keypad = new LinearLayout(this);
        keypad.setOrientation(LinearLayout.VERTICAL);
        root.addView(keypad, new LinearLayout.LayoutParams(-1, 0, 2.3f));

        for (String[] row : keys) {
            LinearLayout rowLayout = new LinearLayout(this);
            rowLayout.setOrientation(LinearLayout.HORIZONTAL);
            LinearLayout.LayoutParams rowParams = new LinearLayout.LayoutParams(-1, 0, 1f);
            rowParams.bottomMargin = dp(9);
            keypad.addView(rowLayout, rowParams);

            for (String key : row) {
                Button button = new Button(this);
                button.setText(key);
                button.setTextSize(21);
                button.setAllCaps(false);
                button.setTextColor(textColor);
                button.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
                button.setStateListAnimator(null);
                button.setBackground(roundRect(buttonColor(key), 18));
                button.setOnClickListener(v -> press(key));

                LinearLayout.LayoutParams buttonParams =
                    new LinearLayout.LayoutParams(0, -1, 1f);
                buttonParams.setMargins(dp(4), dp(2), dp(4), dp(2));
                rowLayout.addView(button, buttonParams);
            }
        }

        setContentView(root);
    }

    private int buttonColor(String key) {
        if (key.equals("=")) return accent;
        if (key.equals("÷") || key.equals("×") || key.equals("−") || key.equals("+"))
            return Color.rgb(48, 72, 112);
        if (key.equals("AC") || key.equals("DEL") || key.equals("%") || key.equals("±"))
            return Color.rgb(55, 65, 84);
        return numberColor;
    }

    private GradientDrawable roundRect(int color, int radius) {
        GradientDrawable shape = new GradientDrawable();
        shape.setColor(color);
        shape.setCornerRadius(dp(radius));
        return shape;
    }

    private int dp(float value) {
        return (int) (value * getResources().getDisplayMetrics().density + 0.5f);
    }

    private void press(String key) {
        if (hasError && !key.equals("AC")) clearAll();

        if (key.length() == 1 && key.charAt(0) >= '0' && key.charAt(0) <= '9') {
            if (startNewNumber || current.equals("0")) {
                current = key;
                startNewNumber = false;
            } else if (current.length() < 14) {
                current += key;
            }
        } else if (key.equals(".")) {
            if (startNewNumber) {
                current = "0.";
                startNewNumber = false;
            } else if (!current.contains(".")) {
                current += ".";
            }
        } else if (key.equals("AC")) {
            clearAll();
        } else if (key.equals("DEL")) {
            if (!startNewNumber && current.length() > 1) {
                current = current.substring(0, current.length() - 1);
            } else {
                current = "0";
                startNewNumber = true;
            }
        } else if (key.equals("±")) {
            if (!current.equals("0")) {
                current = current.startsWith("-") ? current.substring(1) : "-" + current;
            }
        } else if (key.equals("%")) {
            current = format(new BigDecimal(current).divide(BigDecimal.valueOf(100), MathContext.DECIMAL64));
            startNewNumber = true;
        } else if (isOperator(key)) {
            chooseOperator(key);
        } else if (key.equals("=")) {
            calculate();
        }
        refreshDisplay();
    }

    private boolean isOperator(String key) {
        return key.equals("+") || key.equals("−") || key.equals("×") || key.equals("÷");
    }

    private void chooseOperator(String nextOperator) {
        if (!operator.isEmpty() && !startNewNumber) calculate();
        stored = current;
        operator = nextOperator;
        expression = stored + " " + operator;
        startNewNumber = true;
    }

    private void calculate() {
        if (operator.isEmpty() || startNewNumber) return;
        try {
            BigDecimal a = new BigDecimal(stored);
            BigDecimal b = new BigDecimal(current);
            BigDecimal result;
            switch (operator) {
                case "+": result = a.add(b); break;
                case "−": result = a.subtract(b); break;
                case "×": result = a.multiply(b); break;
                case "÷":
                    if (b.compareTo(BigDecimal.ZERO) == 0) {
                        showError();
                        return;
                    }
                    result = a.divide(b, MathContext.DECIMAL64);
                    break;
                default: return;
            }
            expression = stored + " " + operator + " " + current + " =";
            current = format(result);
            stored = "";
            operator = "";
            startNewNumber = true;
        } catch (NumberFormatException ex) {
            showError();
        }
    }

    private String format(BigDecimal value) {
        BigDecimal clean = value.stripTrailingZeros();
        String result = clean.toPlainString();
        return result.length() > 16 ? clean.round(new MathContext(10)).toString() : result;
    }

    private void showError() {
        current = "Error";
        stored = "";
        operator = "";
        expression = "";
        startNewNumber = true;
        hasError = true;
    }

    private void clearAll() {
        current = "0";
        stored = "";
        operator = "";
        expression = "";
        startNewNumber = true;
        hasError = false;
    }

    private void refreshDisplay() {
        expressionView.setText(expression);
        displayView.setText(current);
        displayView.setTextSize(current.length() > 10 ? 34 : 48);
    }
}
