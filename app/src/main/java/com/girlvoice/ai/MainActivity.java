package com.girlvoice.ai;

import android.app.Activity;
import android.os.Bundle;
import android.Manifest;
import android.content.pm.PackageManager;
import android.media.MediaRecorder;
import android.media.MediaPlayer;
import android.graphics.Color;
import android.view.Gravity;
import android.widget.*;
import android.view.View;
import java.io.File;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class MainActivity extends Activity {

    private MediaRecorder recorder;
    private MediaPlayer player;
    private File recordingFile;
    private TextView status;
    private Button recordButton, stopButton, playButton;
    private boolean recording = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(25, 35, 25, 30);
        root.setGravity(Gravity.CENTER_HORIZONTAL);
        root.setBackgroundColor(Color.rgb(28, 12, 42));

        ScrollView scroll = new ScrollView(this);
        scroll.addView(root);

        TextView title = new TextView(this);
        title.setText("🎀 GIRL VOICE AI");
        title.setTextSize(29);
        title.setTextColor(Color.WHITE);
        title.setGravity(Gravity.CENTER);
        root.addView(title);

        TextView subtitle = new TextView(this);
        subtitle.setText("YOUR PERSONAL AI VOICE STUDIO");
        subtitle.setTextColor(Color.LTGRAY);
        subtitle.setTextSize(13);
        subtitle.setGravity(Gravity.CENTER);
        root.addView(subtitle);

        addSpace(root, 25);

        TextView heading = new TextView(this);
        heading.setText("Choose Your Voice Style");
        heading.setTextColor(Color.WHITE);
        heading.setTextSize(19);
        root.addView(heading);

        String[] voices = {
            "Cute Girl", "Young Indian Girl", "Soft Girl",
            "Sweet Girl", "Confident Girl", "Anime Girl",
            "Teen Girl", "Professional Girl"
        };

        Spinner spinner = new Spinner(this);
        spinner.setAdapter(new ArrayAdapter<String>(
            this, android.R.layout.simple_spinner_dropdown_item, voices
        ));
        root.addView(spinner);

        addSpace(root, 25);

        TextView recTitle = new TextView(this);
        recTitle.setText("🎙️ RECORDING STUDIO");
        recTitle.setTextColor(Color.WHITE);
        recTitle.setTextSize(21);
        root.addView(recTitle);

        recordButton = makeButton("🔴 START RECORDING");
        root.addView(recordButton);

        stopButton = makeButton("⏹ STOP RECORDING");
        root.addView(stopButton);

        playButton = makeButton("▶ PLAY RECORDING");
        root.addView(playButton);

        addSpace(root, 15);

        status = new TextView(this);
        status.setText("Ready to record");
        status.setTextColor(Color.YELLOW);
        status.setTextSize(16);
        status.setGravity(Gravity.CENTER);
        root.addView(status);

        addSpace(root, 20);

        TextView note = new TextView(this);
        note.setText(
            "ONLINE + OFFLINE AI VOICE STUDIO\n\n" +
            "Recording: Available\n" +
            "Playback: Available\n" +
            "AI Voice Conversion: Coming in next build\n" +
            "Live Voice Conversion: Coming in next build"
        );
        note.setTextColor(Color.LTGRAY);
        note.setTextSize(14);
        root.addView(note);

        recordButton.setOnClickListener(v -> startRecording());
        stopButton.setOnClickListener(v -> stopRecording());
        playButton.setOnClickListener(v -> playRecording());

        stopButton.setEnabled(false);
        playButton.setEnabled(false);

        setContentView(scroll);
    }

    private Button makeButton(String text) {
        Button button = new Button(this);
        button.setText(text);
        button.setTextSize(15);
        return button;
    }

    private void addSpace(LinearLayout layout, int height) {
        View space = new View(this);
        layout.addView(space, new LinearLayout.LayoutParams(
            1, height
        ));
    }

    private void startRecording() {
        if (checkSelfPermission(Manifest.permission.RECORD_AUDIO)
                != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(
                new String[]{Manifest.permission.RECORD_AUDIO}, 101
            );
            return;
        }

        try {
            File folder = new File(getExternalFilesDir(null), "Recordings");
            if (!folder.exists()) folder.mkdirs();

            String name = new SimpleDateFormat(
                "yyyyMMdd_HHmmss", Locale.US
            ).format(new Date());

            recordingFile = new File(folder, "GirlVoice_" + name + ".m4a");

            if (android.os.Build.VERSION.SDK_INT >= 31) {
                recorder = new MediaRecorder(this);
            } else {
                recorder = new MediaRecorder();
            }

            recorder.setAudioSource(MediaRecorder.AudioSource.MIC);
            recorder.setOutputFormat(MediaRecorder.OutputFormat.MPEG_4);
            recorder.setAudioEncoder(MediaRecorder.AudioEncoder.AAC);
            recorder.setAudioSamplingRate(44100);
            recorder.setAudioEncodingBitRate(128000);
            recorder.setOutputFile(recordingFile.getAbsolutePath());
            recorder.prepare();
            recorder.start();

            recording = true;
            status.setText("🔴 Recording...");
            recordButton.setEnabled(false);
            stopButton.setEnabled(true);
            playButton.setEnabled(false);

        } catch (Exception e) {
            status.setText("Recording error: " + e.getMessage());
            releaseRecorder();
        }
    }

    private void stopRecording() {
        if (!recording || recorder == null) return;

        try {
            recorder.stop();
            status.setText("Saved: " + recordingFile.getName());
            playButton.setEnabled(true);
        } catch (Exception e) {
            status.setText("Recording was too short. Try again.");
        }

        recording = false;
        releaseRecorder();
        recordButton.setEnabled(true);
        stopButton.setEnabled(false);
    }

    private void playRecording() {
        if (recordingFile == null || !recordingFile.exists()) {
            status.setText("No recording found");
            return;
        }

        try {
            if (player != null) {
                player.release();
                player = null;
            }

            player = new MediaPlayer();
            player.setDataSource(recordingFile.getAbsolutePath());
            player.setOnCompletionListener(mp -> {
                status.setText("Playback finished");
                mp.release();
                player = null;
            });
            player.prepare();
            player.start();
            status.setText("▶ Playing your recording");

        } catch (Exception e) {
            status.setText("Playback error: " + e.getMessage());
        }
    }

    private void releaseRecorder() {
        if (recorder != null) {
            try { recorder.reset(); } catch (Exception ignored) {}
            try { recorder.release(); } catch (Exception ignored) {}
            recorder = null;
        }
    }

    @Override
    public void onRequestPermissionsResult(
            int requestCode, String[] permissions, int[] results) {
        super.onRequestPermissionsResult(requestCode, permissions, results);
        if (requestCode == 101 && results.length > 0
                && results[0] == PackageManager.PERMISSION_GRANTED) {
            startRecording();
        } else {
            status.setText("Microphone permission required");
        }
    }

    @Override
    protected void onDestroy() {
        if (recording) {
            try { recorder.stop(); } catch (Exception ignored) {}
        }
        releaseRecorder();

        if (player != null) {
            player.release();
            player = null;
        }
        super.onDestroy();
    }
}
