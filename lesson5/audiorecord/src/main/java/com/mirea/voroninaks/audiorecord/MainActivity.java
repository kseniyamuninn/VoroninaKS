package com.mirea.voroninaks.audiorecord;

import android.Manifest;
import android.content.Context;
import android.content.pm.PackageManager;
import android.media.AudioAttributes;
import android.media.AudioFocusRequest;
import android.media.AudioManager;
import android.media.MediaPlayer;
import android.media.MediaRecorder;
import android.os.Bundle;
import android.os.Environment;
import android.os.Build;
import android.view.View;
import android.widget.Button;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import java.io.File;
import java.io.IOException;

import com.mirea.voroninaks.audiorecord.databinding.ActivityMainBinding;

public class MainActivity extends AppCompatActivity {

    private static final int REQUEST_CODE_PERMISSION = 200;
    private static final String ATTR_TAG = "audio_record";
    private ActivityMainBinding binding;
    private boolean isWork;
    private String recordFilePath;
    private File recordFile;
    private Button recordButton;
    private Button playButton;
    private MediaRecorder recorder;
    private MediaPlayer player;
    private boolean isStartRecording = true;
    private boolean isStartPlaying = true;
    private Context audioContext;
    private AudioManager audioManager;
    private AudioFocusRequest audioFocusRequest;
    private final AudioManager.OnAudioFocusChangeListener audioFocusChangeListener = focusChange -> {
        if (focusChange == AudioManager.AUDIOFOCUS_LOSS || focusChange == AudioManager.AUDIOFOCUS_LOSS_TRANSIENT) {
            stopPlaying();
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        recordButton = binding.recordButton;
        playButton = binding.playButton;
        playButton.setEnabled(false);

        recordFile = new File(getExternalFilesDir(Environment.DIRECTORY_MUSIC), "audiorecordtest.3gp");
        recordFile.getParentFile().mkdirs();
        recordFilePath = recordFile.getAbsolutePath();

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            audioContext = getApplicationContext().createAttributionContext(ATTR_TAG);
        } else {
            audioContext = getApplicationContext();
        }
        audioManager = (AudioManager) getSystemService(Context.AUDIO_SERVICE);

        int audioRecordPermissionStatus = ContextCompat.checkSelfPermission(this, Manifest.permission.RECORD_AUDIO);
        int storagePermissionStatus = ContextCompat.checkSelfPermission(this, Manifest.permission.WRITE_EXTERNAL_STORAGE);

        if (audioRecordPermissionStatus == PackageManager.PERMISSION_GRANTED && storagePermissionStatus == PackageManager.PERMISSION_GRANTED) {
            isWork = true;
        } else {
            ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.RECORD_AUDIO, Manifest.permission.WRITE_EXTERNAL_STORAGE}, REQUEST_CODE_PERMISSION);
        }

        recordButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (isStartRecording) {
                    recordButton.setText("Stop recording");
                    playButton.setEnabled(false);
                    startRecording();
                } else {
                    recordButton.setText("Start recording");
                    playButton.setEnabled(true);
                    stopRecording();
                }
                isStartRecording = !isStartRecording;
            }
        });

        playButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (isStartPlaying) {
                    playButton.setText("Stop playing");
                    recordButton.setEnabled(false);
                    startPlaying();
                } else {
                    playButton.setText("Start playing");
                    recordButton.setEnabled(true);
                    stopPlaying();
                }
                isStartPlaying = !isStartPlaying;
            }
        });
    }

    private void startRecording() {
        // удаляем старый файл перед новой записью, чтобы не остался битый
        if (recordFile.exists()) {
            recordFile.delete();
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            recorder = new MediaRecorder(audioContext);
        } else {
            recorder = new MediaRecorder();
        }
        recorder.setAudioSource(MediaRecorder.AudioSource.MIC);
        recorder.setOutputFormat(MediaRecorder.OutputFormat.THREE_GPP);
        recorder.setOutputFile(recordFilePath);
        recorder.setAudioEncoder(MediaRecorder.AudioEncoder.AMR_NB);
        recorder.setOnErrorListener((mr, what, extra) -> {
            Toast.makeText(this, "Ошибка записи, попробуйте ещё раз", Toast.LENGTH_SHORT).show();
            stopRecording();
        });
        try {
            recorder.prepare();
        } catch (IOException e) {
            Toast.makeText(this, "Не удалось подготовить запись", Toast.LENGTH_SHORT).show();
            return;
        }
        try {
            recorder.start();
        } catch (RuntimeException e) {
            Toast.makeText(this, "Не удалось начать запись", Toast.LENGTH_SHORT).show();
            stopRecording();
        }
    }

    private void stopRecording() {
        try {
            recorder.stop();
        } catch (RuntimeException e) {
            Toast.makeText(this, "Файл записи повреждён, повторите", Toast.LENGTH_SHORT).show();
            recordFile.delete();
        } finally {
            recorder.release();
            recorder = null;
        }
    }

    private void startPlaying() {
        if (recordFile == null || !recordFile.exists() || recordFile.length() == 0) {
            Toast.makeText(this, "Сначала запишите аудио", Toast.LENGTH_SHORT).show();
            return;
        }

        if (!requestAudioFocus()) {
            Toast.makeText(this, "Нет аудиофокуса для воспроизведения", Toast.LENGTH_SHORT).show();
            return;
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            player = new MediaPlayer(audioContext);
        } else {
            player = new MediaPlayer();
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            player.setAudioAttributes(
                    new AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_MEDIA)
                            .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                            .build()
            );
        } else {
            //noinspection deprecation
            player.setAudioStreamType(AudioManager.STREAM_MUSIC);
        }
        player.setVolume(1.0f, 1.0f);
        player.setOnCompletionListener(mp -> {
            stopPlaying();
            playButton.setText("Start playing");
            recordButton.setEnabled(true);
            isStartPlaying = true;
        });
        player.setOnErrorListener((mp, what, extra) -> {
            stopPlaying();
            Toast.makeText(this, "Ошибка воспроизведения", Toast.LENGTH_SHORT).show();
            return true;
        });
        try {
            player.setDataSource(recordFilePath);
            player.prepare();
            player.start();
        } catch (IOException e) {
            Toast.makeText(this, "Не удалось начать воспроизведение", Toast.LENGTH_SHORT).show();
        }
    }

    private void stopPlaying() {
        if (player != null) {
            player.stop();
            player.release();
            player = null;
        }
        abandonAudioFocus();
    }

    @Override
    protected void onStop() {
        super.onStop();
        if (recorder != null) {
            try {
                recorder.stop();
            } catch (RuntimeException ignored) {
            }
            recorder.release();
            recorder = null;
        }
        if (player != null) {
            stopPlaying();
            playButton.setText("Start playing");
            recordButton.setEnabled(true);
            isStartPlaying = true;
        }
        if (!isStartRecording) {
            recordButton.setText("Start recording");
            playButton.setEnabled(true);
            isStartRecording = true;
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == REQUEST_CODE_PERMISSION) {
            isWork = grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED;
        }
        if (!isWork) finish();
    }

    private boolean requestAudioFocus() {
        if (audioManager == null) return true;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            if (audioFocusRequest == null) {
                audioFocusRequest = new AudioFocusRequest.Builder(AudioManager.AUDIOFOCUS_GAIN)
                        .setAudioAttributes(new AudioAttributes.Builder()
                                .setUsage(AudioAttributes.USAGE_MEDIA)
                                .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                                .build())
                        .setOnAudioFocusChangeListener(audioFocusChangeListener)
                        .build();
            }
            int res = audioManager.requestAudioFocus(audioFocusRequest);
            return res == AudioManager.AUDIOFOCUS_REQUEST_GRANTED;
        } else {
            int res = audioManager.requestAudioFocus(audioFocusChangeListener,
                    AudioManager.STREAM_MUSIC, AudioManager.AUDIOFOCUS_GAIN);
            return res == AudioManager.AUDIOFOCUS_REQUEST_GRANTED;
        }
    }

    private void abandonAudioFocus() {
        if (audioManager == null) return;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            if (audioFocusRequest != null) {
                audioManager.abandonAudioFocusRequest(audioFocusRequest);
            }
        } else {
            audioManager.abandonAudioFocus(audioFocusChangeListener);
        }
    }
}