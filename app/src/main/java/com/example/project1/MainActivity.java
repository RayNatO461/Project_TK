package com.example.project1;

import android.content.Context;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.media.MediaPlayer;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import java.util.Random;

public class MainActivity extends AppCompatActivity implements SensorEventListener {

    private SensorManager sensorManager;
    private Sensor accelerometer;
    private TextView targetText, currentText, messageText;
    private int targetAngle = 0;
    private boolean isGameActive = false;
    private MediaPlayer mediaPlayer;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Initialize UI
        targetText = findViewById(R.id.targetText);
        currentText = findViewById(R.id.currentText);
        messageText = findViewById(R.id.messageText);
        Button startButton = findViewById(R.id.startButton);

        // Initialize Sensors
        sensorManager = (SensorManager) getSystemService(Context.SENSOR_SERVICE);
        accelerometer = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER);

        // Initialize Music (Make sure win_sound.mp3 is in res/raw/)
        mediaPlayer = MediaPlayer.create(this, R.raw.win_sound);

        startButton.setOnClickListener(v -> {
            // Generate target between -90 and 90 degrees
            targetAngle = new Random().nextInt(181) - 90;
            targetText.setText("Target: " + targetAngle + "°");
            messageText.setText("Find the angle!");
            isGameActive = true;
        });
    }

    @Override
    public void onSensorChanged(SensorEvent event) {
        if (!isGameActive) return;

        // Calculate Pitch (Tilt) using Y and Z axis
        float y = event.values[1];
        float z = event.values[2];
        int pitch = (int) Math.toDegrees(Math.atan2(y, z));

        currentText.setText("Current: " + pitch + "°");

        int difference = Math.abs(targetAngle - pitch);

        // Win Logic
        if (difference == 0) { // 2-degree margin of error
            messageText.setText("WON! 🏆");
            isGameActive = false;
            if (mediaPlayer != null) {
                mediaPlayer.start();
            }
        } else if (difference < 15) {
            messageText.setText("So Close! 🔥");
        } else if (difference < 40) {
            messageText.setText("Getting there...");
        } else {
            messageText.setText("Too far! ❄️");
        }
    }

    @Override
    public void onAccuracyChanged(Sensor sensor, int accuracy) {}

    @Override
    protected void onResume() {
        super.onResume();
        if (accelerometer != null) {
            sensorManager.registerListener(this, accelerometer, SensorManager.SENSOR_DELAY_UI);
        }
    }

    @Override
    protected void onPause() {
        super.onPause();
        sensorManager.unregisterListener(this);
    }
}