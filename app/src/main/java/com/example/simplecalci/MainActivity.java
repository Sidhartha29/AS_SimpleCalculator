package com.example.simplecalci;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import java.util.Stack;

public class MainActivity extends AppCompatActivity implements View.OnClickListener {

    TextView txtResult, txtExpression;
    String expression = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        txtResult = findViewById(R.id.txtResult);
        txtExpression = findViewById(R.id.txtExpression);

        int[] buttonIds = {
                R.id.btn0, R.id.btn1, R.id.btn2, R.id.btn3,
                R.id.btn4, R.id.btn5, R.id.btn6,
                R.id.btn7, R.id.btn8, R.id.btn9,
                R.id.btnDot,
                R.id.btnAdd, R.id.btnSub, R.id.btnMul, R.id.btnDivide,
                R.id.btnEqual, R.id.btnClear,
                R.id.btnPlusMinus, R.id.btnPercent
        };

        for (int id : buttonIds) {
            findViewById(id).setOnClickListener(this);
        }
    }

    @Override
    public void onClick(View v) {
        Button button = (Button) v;
        String text = button.getText().toString();

        switch (text) {

            case "AC":
                expression = "";
                txtExpression.setText("");
                txtResult.setText("0");
                break;

            case "=":
                calculate();
                break;

            case "+/-":
                toggleLastNumberSign();
                break;

            case "%":
                applyPercentToLastNumber();
                break;

            default:
                handleInput(text);
        }
    }

    // ---------------- CORE INPUT HANDLING ----------------

    private void handleInput(String input) {
        String op = convertOperator(input);

        if (expression.isEmpty() && isOperator(op)) return;

        if (!expression.isEmpty() && isOperator(op)
                && isOperator(String.valueOf(expression.charAt(expression.length() - 1)))) {
            expression = expression.substring(0, expression.length() - 1) + op;
        } else {
            expression += op;
        }

        txtExpression.setText(expression);
    }

    private void calculate() {
        if (expression.isEmpty()) return;

        try {
            double result = evaluateExpression(expression);
            txtResult.setText(removeTrailingZero(result));
            expression = removeTrailingZero(result);
            txtExpression.setText(expression);
        } catch (Exception e) {
            txtResult.setText("Error");
            expression = "";
            txtExpression.setText("");
        }
    }

    // ---------------- LAST NUMBER OPERATIONS ----------------

    private void toggleLastNumberSign() {
        if (expression.isEmpty()) return;

        int i = expression.length() - 1;
        while (i >= 0 && (Character.isDigit(expression.charAt(i)) || expression.charAt(i) == '.')) {
            i--;
        }

        if (i >= 0 && expression.charAt(i) == '-') {
            expression = expression.substring(0, i) + expression.substring(i + 1);
        } else {
            expression = expression.substring(0, i + 1) + "-" + expression.substring(i + 1);
        }

        txtExpression.setText(expression);
    }

    private void applyPercentToLastNumber() {
        if (expression.isEmpty()) return;

        int i = expression.length() - 1;
        while (i >= 0 && (Character.isDigit(expression.charAt(i)) || expression.charAt(i) == '.')) {
            i--;
        }

        double value = Double.parseDouble(expression.substring(i + 1));
        value /= 100;

        expression = expression.substring(0, i + 1) + removeTrailingZero(value);
        txtExpression.setText(expression);
    }

    // ---------------- EXPRESSION EVALUATION ----------------

    private double evaluateExpression(String exp) {
        Stack<Double> values = new Stack<>();
        Stack<Character> ops = new Stack<>();

        for (int i = 0; i < exp.length(); i++) {
            char c = exp.charAt(i);

            if (Character.isDigit(c) || c == '.') {
                StringBuilder sb = new StringBuilder();
                while (i < exp.length() &&
                        (Character.isDigit(exp.charAt(i)) || exp.charAt(i) == '.')) {
                    sb.append(exp.charAt(i++));
                }
                values.push(Double.parseDouble(sb.toString()));
                i--;
            } else if (isOperator(c)) {
                while (!ops.isEmpty() && precedence(c) <= precedence(ops.peek())) {
                    values.push(applyOp(ops.pop(), values.pop(), values.pop()));
                }
                ops.push(c);
            }
        }

        while (!ops.isEmpty()) {
            values.push(applyOp(ops.pop(), values.pop(), values.pop()));
        }

        return values.pop();
    }

    private int precedence(char op) {
        if (op == '+' || op == '-') return 1;
        if (op == '*' || op == '/') return 2;
        return 0;
    }

    private double applyOp(char op, double b, double a) {
        switch (op) {
            case '+': return a + b;
            case '-': return a - b;
            case '*': return a * b;
            case '/': return b == 0 ? 0 : a / b;
        }
        return 0;
    }

    // ---------------- HELPERS ----------------

    private String convertOperator(String op) {
        if (op.equals("×")) return "*";
        if (op.equals("÷")) return "/";
        if (op.equals("−")) return "-";
        return op;
    }

    private boolean isOperator(String s) {
        return s.equals("+") || s.equals("-") || s.equals("*") || s.equals("/");
    }

    private boolean isOperator(char c) {
        return c == '+' || c == '-' || c == '*' || c == '/';
    }

    private String removeTrailingZero(double value) {
        if (value == (long) value)
            return String.valueOf((long) value);
        return String.valueOf(value);
    }
}
