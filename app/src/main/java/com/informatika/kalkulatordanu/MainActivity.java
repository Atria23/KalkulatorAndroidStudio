package com.informatika.kalkulatordanu;

import androidx.appcompat.app.AppCompatActivity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import com.bumptech.glide.Glide;
import net.objecthunter.exp4j.Expression;
import net.objecthunter.exp4j.ExpressionBuilder;

import java.text.DecimalFormat;

public class MainActivity extends AppCompatActivity {

    // Deklarasi variabel untuk elemen UI
    private TextView tvInput, tvHasil;

    // Variabel untuk menyimpan state kalkulator
    private String currentInput = "";
    private boolean isResultShown = false;

    // Konstanta untuk SharedPreferences
    private static final String PREFS_NAME = "MyPrefsFile";
    private static final String FIRST_EQUALS_KEY = "isFirstEqualsClick";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Menghubungkan variabel dengan elemen UI di layout
        tvInput = findViewById(R.id.tvInput);
        tvHasil = findViewById(R.id.tvHasil);
    }

    /**
     * Method ini dipanggil saat tombol angka (0-9) atau titik (.) ditekan.
     * @param view Tombol yang ditekan.
     */
    public void onDigitClick(View view) {
        if (isResultShown) {
            clearInput();
        }
        Button button = (Button) view;
        currentInput += button.getText().toString();
        updateInputText();
    }

    /**
     * Method ini dipanggil saat tombol operator (+, -, *, /) ditekan.
     * @param view Tombol yang ditekan.
     */
    public void onOperatorClick(View view) {
        if (currentInput.isEmpty()) return;

        // Ganti operator terakhir jika pengguna menekan operator lain secara berurutan
        char lastChar = currentInput.charAt(currentInput.length() - 1);
        if (lastChar == '+' || lastChar == '-' || lastChar == '*' || lastChar == '/') {
            currentInput = currentInput.substring(0, currentInput.length() - 1);
        }

        Button button = (Button) view;
        currentInput += button.getText().toString();
        updateInputText();
        isResultShown = false;
    }

    /**
     * Mengeksekusi perhitungan saat tombol sama dengan (=) ditekan.
     * @param view Tombol yang ditekan.
     */
    public void onEqualsClick(View view) {
        if (currentInput.isEmpty() || isResultShown) return;

        try {
            // Menggunakan library exp4j untuk mengevaluasi string ekspresi matematika
            Expression expression = new ExpressionBuilder(currentInput).build();
            double result = expression.evaluate();

            // Format hasil agar tidak menampilkan desimal yang tidak perlu
            DecimalFormat df = new DecimalFormat("#.##########");
            tvHasil.setText(df.format(result));
            isResultShown = true;

        } catch (ArithmeticException ex) {
            tvHasil.setText("Error");
            Toast.makeText(this, "Tidak bisa dibagi dengan nol", Toast.LENGTH_SHORT).show();
        } catch (Exception e) {
            tvHasil.setText("Error");
            Toast.makeText(this, "Ekspresi matematika tidak valid", Toast.LENGTH_SHORT).show();
        }
    }

    /**
     * Membersihkan seluruh input dan hasil (fungsi tombol C).
     * @param view Tombol yang ditekan.
     */
    public void onClearClick(View view) {
        clearInput();
    }

    /**
     * Menghapus karakter terakhir dari input (fungsi tombol backspace).
     * @param view Tombol yang ditekan.
     */
    public void onBackspaceClick(View view) {
        if (isResultShown) {
            clearInput();
        } else if (!currentInput.isEmpty()) {
            currentInput = currentInput.substring(0, currentInput.length() - 1);
            updateInputText();
        }
    }

    // =====================================================================================
    // Helper Methods (Metode Pembantu)
    // =====================================================================================

    /**
     * Memperbarui teks pada TextView input.
     */
    private void updateInputText() {
        tvInput.setText(currentInput);
    }

    /**
     * Mereset semua state kalkulator ke kondisi awal.
     */
    private void clearInput() {
        currentInput = "";
        tvInput.setText("");
        tvHasil.setText("0");
        isResultShown = false;
    }
}