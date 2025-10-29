package com.example.myapplication;

import android.os.Bundle;
import android.text.Editable;
import android.text.InputFilter;
import android.text.TextWatcher;
import android.view.View;
import android.widget.AdapterView;
import android.widget.Button;
import android.widget.Spinner;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.textfield.TextInputEditText;

import java.util.Objects;

public class MainActivity extends AppCompatActivity {

    private TextInputEditText inputNumber;
    private Spinner fromBaseSpinner, toBaseSpinner;
    private Button convertButton;
    private TextView resultTextView;
    private boolean isHexBase = false;
    private boolean isUpdatingSpinner = false; // Флаг, чтобы избежать рекурсии

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        initViews();
        setupSpinners();
        setupButton();
        setupAutoConvert();
    }

    private void initViews() {
        inputNumber = findViewById(R.id.inputNumber);
        fromBaseSpinner = findViewById(R.id.fromBaseSpinner);
        toBaseSpinner = findViewById(R.id.toBaseSpinner);
        convertButton = findViewById(R.id.convertButton);
        resultTextView = findViewById(R.id.resultTextView);
    }

    private void setupSpinners() {
        fromBaseSpinner.setSelection(2); // 10 (десятичная)
        toBaseSpinner.setSelection(0);   // 2 (двоичная)

        fromBaseSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                updateInputFilter();
                // Проверяем совпадение систем счисления
                if (!isUpdatingSpinner) {
                    ensureDifferentBase();
                }
                performConversion();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });

        toBaseSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                // Проверяем совпадение систем счисления
                if (!isUpdatingSpinner) {
                    ensureDifferentBase();
                }
                performConversion();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });
    }

    // Метод, который проверяет совпадение и меняет "в систему", если нужно
    private void ensureDifferentBase() {
        int fromBasePos = fromBaseSpinner.getSelectedItemPosition();
        int toBasePos = toBaseSpinner.getSelectedItemPosition();

        if (fromBasePos == toBasePos) {
            // Выбираем следующую систему счисления, не равную fromBasePos
            int newToBasePos = (fromBasePos + 1) % 4;
            if (newToBasePos == fromBasePos) {
                newToBasePos = (newToBasePos + 1) % 4; // На случай, если 4 не хватит, хотя тут 4
            }

            isUpdatingSpinner = true; // Устанавливаем флаг, чтобы не вызвать снова onItemSelected
            toBaseSpinner.setSelection(newToBasePos);
            isUpdatingSpinner = false; // Сбрасываем флаг
        }
    }

    private void setupButton() {
        convertButton.setOnClickListener(v -> performConversion());
    }

    private void setupAutoConvert() {
        inputNumber.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {}

            @Override
            public void afterTextChanged(Editable s) {
                performConversion();
            }
        });
    }

    private void updateInputFilter() {
        int base = getBaseFromSpinner(fromBaseSpinner);
        String validChars = getValidCharsForBase(base);

        isHexBase = (base == 16);

        // Не добавляем недопустимый символ
        InputFilter validInputFilter = new InputFilter() {
            @Override
            public CharSequence filter(CharSequence source, int start, int end,
                                       android.text.Spanned dest, int dstart, int dend) {
                for (int i = start; i < end; i++) {
                    char c = source.charAt(i);
                    if (c == '-' && dstart == 0 && dest.length() == 0) {
                        continue;
                    }
                    if (validChars.indexOf(Character.toUpperCase(c)) == -1) {
                        return ""; // Не добавляем недопустимый символ
                    }
                }
                return null;
            }
        };

        InputFilter upperCaseFilter = new InputFilter() {
            @Override
            public CharSequence filter(CharSequence source, int start, int end,
                                       android.text.Spanned dest, int dstart, int dend) {
                if (isHexBase) {
                    return source.toString().toUpperCase();
                }
                return null;
            }
        };

        inputNumber.setFilters(new InputFilter[]{validInputFilter, upperCaseFilter});
    }

    private String getValidCharsForBase(int base) {
        switch (base) {
            case 2:
                return "01";
            case 8:
                return "01234567";
            case 10:
                return "0123456789";
            case 16:
                return "0123456789ABCDEF";
            default:
                return "0123456789ABCDEF";
        }
    }

    private void performConversion() {
        String input = Objects.requireNonNull(inputNumber.getText()).toString().trim();
        if (input.isEmpty()) {
            resultTextView.setText("Введите число");
            return;
        }

        int fromBase = getBaseFromSpinner(fromBaseSpinner);
        int toBase = getBaseFromSpinner(toBaseSpinner);

        try {
            boolean isNegative = input.startsWith("-");
            String positiveInput = isNegative ? input.substring(1) : input;

            if (positiveInput.isEmpty()) {
                resultTextView.setText("Ошибка: пустое число");
                return;
            }

            int decimalValue = Integer.parseInt(positiveInput, fromBase);
            if (isNegative) decimalValue = -decimalValue;

            String result = Integer.toString(decimalValue, toBase).toUpperCase();
            resultTextView.setText("Результат: " + result);
        } catch (NumberFormatException e) {
            resultTextView.setText("Ошибка: неверный формат");
        }
    }

    private int getBaseFromSpinner(Spinner spinner) {
        int position = spinner.getSelectedItemPosition();
        switch (position) {
            case 0: return 2;
            case 1: return 8;
            case 2: return 10;
            case 3: return 16;
            default: return 10;
        }
    }
}