package com.example.nanohttpdapp;

import android.graphics.Bitmap;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.io.IOException;
import java.net.Inet4Address;
import java.net.NetworkInterface;
import java.util.Enumeration;

import fi.iki.elonen.NanoHTTPD;

public class MainActivity extends AppCompatActivity implements QRRequestListener {

    private static final int PORT = 2222;

    private QRServer server;
    private TextView statusText;
    private TextView qrAmountText;
    private ImageView qrImageView;
    private Button startButton;
    private Button stopButton;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        statusText = findViewById(R.id.statusText);
        qrAmountText = findViewById(R.id.qrAmountText);
        qrImageView = findViewById(R.id.qrImageView);
        startButton = findViewById(R.id.startButton);
        stopButton = findViewById(R.id.stopButton);

        startButton.setOnClickListener(v -> startServer());
        stopButton.setOnClickListener(v -> stopServer());

        updateUI();
    }

    private void startServer() {
        try {
            server = new QRServer(PORT, this);
            server.start(NanoHTTPD.SOCKET_READ_TIMEOUT, false);
            updateUI();
            Toast.makeText(this, "Server started", Toast.LENGTH_SHORT).show();
        } catch (IOException e) {
            Toast.makeText(this, "Server error", Toast.LENGTH_SHORT).show();
        }
    }

    private void stopServer() {
        if (server != null) {
            server.stop();
            server = null;
            updateUI();
        }
    }

    private void updateUI() {
        if (server != null && server.isAlive()) {
            statusText.setText("ONLINE\nhttp://" + getIpAddress() + ":" + PORT);
            startButton.setEnabled(false);
            stopButton.setEnabled(true);
        } else {
            statusText.setText("OFFLINE");
            startButton.setEnabled(true);
            stopButton.setEnabled(false);
        }
    }

    @Override
    public void onNewAmountReceived(String amount) {
        runOnUiThread(() -> {
            try {
                QRCodeGenerator generator = new QRCodeGenerator();
                Bitmap bitmap = generator.generateQRCode(amount, 512, 512);

                qrImageView.setImageBitmap(bitmap);
                qrImageView.setVisibility(View.VISIBLE);
                qrAmountText.setText("Amount: $" + amount);
                qrAmountText.setVisibility(View.VISIBLE);

            } catch (Exception e) {
                Toast.makeText(this, "QR generation failed", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private String getIpAddress() {
        try {
            Enumeration<NetworkInterface> interfaces = NetworkInterface.getNetworkInterfaces();
            while (interfaces.hasMoreElements()) {
                NetworkInterface iface = interfaces.nextElement();
                if (!iface.isUp() || iface.isLoopback()) continue;

                Enumeration<java.net.InetAddress> addresses = iface.getInetAddresses();
                while (addresses.hasMoreElements()) {
                    java.net.InetAddress addr = addresses.nextElement();
                    if (addr instanceof Inet4Address) {
                        return addr.getHostAddress();
                    }
                }
            }
        } catch (Exception ignored) {}
        return "localhost";
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        stopServer();
    }
}
