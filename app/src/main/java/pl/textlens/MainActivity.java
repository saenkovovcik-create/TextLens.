package pl.textlens;

import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;
import android.graphics.Typeface;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;

import com.google.mlkit.vision.common.InputImage;
import com.google.mlkit.vision.text.Text;
import com.google.mlkit.vision.text.TextRecognition;
import com.google.mlkit.vision.text.TextRecognizer;
import com.google.mlkit.vision.text.latin.TextRecognizerOptions;

import java.io.OutputStream;
import java.nio.charset.StandardCharsets;

public class MainActivity extends Activity {
    private TextView resultView;
    private Button copyButton, saveButton;
    private String recognizedText = "";

    private final androidx.activity.result.ActivityResultLauncher<String> imagePicker =
        registerForActivityResult(new androidx.activity.result.contract.ActivityResultContracts.GetContent(), uri -> {
            if (uri != null) recognize(uri);
        });

    private final androidx.activity.result.ActivityResultLauncher<String> savePicker =
        registerForActivityResult(new androidx.activity.result.contract.ActivityResultContracts.CreateDocument("text/plain"), uri -> {
            if (uri != null) saveText(uri);
        });

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(24, 28, 24, 24);

        TextView title = new TextView(this);
        title.setText("TextLens");
        title.setTextSize(28);
        title.setTypeface(null, Typeface.BOLD);
        root.addView(title);

        TextView subtitle = new TextView(this);
        subtitle.setText("Распознавание текста на фотографиях");
        subtitle.setTextSize(16);
        root.addView(subtitle);

        Button chooseButton = new Button(this);
        chooseButton.setText("Выбрать фотографию");
        chooseButton.setOnClickListener(v -> imagePicker.launch("image/*"));
        root.addView(chooseButton);

        resultView = new TextView(this);
        resultView.setText("Выберите изображение, чтобы распознать текст.");
        resultView.setTextSize(16);
        resultView.setTextIsSelectable(true);
        ScrollView scroll = new ScrollView(this);
        scroll.addView(resultView);
        LinearLayout.LayoutParams scrollParams = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f);
        scrollParams.topMargin = 16;
        root.addView(scroll, scrollParams);

        copyButton = new Button(this);
        copyButton.setText("Копировать текст");
        copyButton.setEnabled(false);
        copyButton.setOnClickListener(v -> copyText());
        root.addView(copyButton);

        saveButton = new Button(this);
        saveButton.setText("Сохранить в файл");
        saveButton.setEnabled(false);
        saveButton.setOnClickListener(v -> savePicker.launch("textlens.txt"));
        root.addView(saveButton);
        setContentView(root);
    }

    private void recognize(Uri uri) {
        resultView.setText("Распознаю текст…");
        copyButton.setEnabled(false);
        saveButton.setEnabled(false);
        try {
            InputImage image = InputImage.fromFilePath(this, uri);
            TextRecognizer recognizer = TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS);
            recognizer.process(image)
                .addOnSuccessListener(result -> {
                    recognizedText = result.getText();
                    resultView.setText(recognizedText.isEmpty() ? "Текст на изображении не найден." : recognizedText);
                    copyButton.setEnabled(!recognizedText.isEmpty());
                    saveButton.setEnabled(!recognizedText.isEmpty());
                    recognizer.close();
                })
                .addOnFailureListener(error -> {
                    resultView.setText("Не удалось распознать изображение: " + error.getLocalizedMessage());
                    recognizer.close();
                });
        } catch (Exception error) {
            resultView.setText("Не удалось открыть изображение: " + error.getLocalizedMessage());
        }
    }

    private void copyText() {
        ClipboardManager clipboard = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
        clipboard.setPrimaryClip(ClipData.newPlainText("TextLens OCR", recognizedText));
        Toast.makeText(this, "Текст скопирован", Toast.LENGTH_SHORT).show();
    }

    private void saveText(Uri uri) {
        try (OutputStream out = getContentResolver().openOutputStream(uri)) {
            if (out == null) throw new IllegalStateException("Не удалось открыть файл");
            out.write(recognizedText.getBytes(StandardCharsets.UTF_8));
            Toast.makeText(this, "Текст сохранён", Toast.LENGTH_SHORT).show();
        } catch (Exception error) {
            Toast.makeText(this, "Ошибка сохранения: " + error.getLocalizedMessage(), Toast.LENGTH_LONG).show();
        }
    }
}
