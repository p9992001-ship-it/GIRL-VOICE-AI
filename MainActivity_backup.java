package com.girlvoice.ai;

import android.app.Activity;
import android.os.Bundle;
import android.graphics.Color;
import android.view.Gravity;
import android.widget.*;

public class MainActivity extends Activity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setGravity(Gravity.CENTER);
        layout.setPadding(24, 30, 24, 30);
        layout.setBackgroundColor(Color.rgb(25, 12, 35));

        TextView title = new TextView(this);
        title.setText("🎀 GIRL VOICE AI");
        title.setTextSize(30);
        title.setTextColor(Color.WHITE);
        title.setGravity(Gravity.CENTER);
        layout.addView(title);

        TextView subtitle = new TextView(this);
        subtitle.setText("Your AI Voice Studio");
        subtitle.setTextSize(17);
        subtitle.setTextColor(Color.LTGRAY);
        subtitle.setGravity(Gravity.CENTER);
        layout.addView(subtitle);

        TextView label = new TextView(this);
        label.setText("Choose Your Girl Voice");
        label.setTextSize(20);
        label.setTextColor(Color.WHITE);
        label.setPadding(0, 35, 0, 15);
        layout.addView(label);

        String[] voices = {
            "Cute Girl", "Young Indian Girl", "Soft Girl",
            "Sweet Girl", "Confident Girl", "Anime Girl",
            "Teen Girl", "Professional Girl"
        };

        Spinner spinner = new Spinner(this);
        ArrayAdapter<String> adapter = new ArrayAdapter<>(
            this, android.R.layout.simple_spinner_dropdown_item, voices
        );
        spinner.setAdapter(adapter);
        layout.addView(spinner);

        Button live = new Button(this);
        live.setText("🎤 LIVE VOICE CHANGER");
        layout.addView(live);

        Button recording = new Button(this);
        recording.setText("🎧 RECORDING VOICE CHANGER");
        layout.addView(recording);

        TextView status = new TextView(this);
        status.setText("AI Voice Engine: Not connected yet");
        status.setTextColor(Color.YELLOW);
        status.setGravity(Gravity.CENTER);
        status.setPadding(0, 25, 0, 0);
        layout.addView(status);

        setContentView(layout);
    }
}
