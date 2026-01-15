package com.example.nanohttpdapp;

import fi.iki.elonen.NanoHTTPD;
import java.util.Map;

public class QRServer extends NanoHTTPD {

    private final QRRequestListener listener;

    public QRServer(int port, QRRequestListener listener) {
        super(port);
        this.listener = listener;
    }

    @Override
    public Response serve(IHTTPSession session) {
        String uri = session.getUri();
        Map<String, String> params = session.getParms();

        if ("/qr".equals(uri)) {
            String amount = params.get("amount");

            if (amount == null || amount.isEmpty()) {
                return newFixedLengthResponse(
                        Response.Status.BAD_REQUEST,
                        "application/json",
                        "{\"error\":\"amount is required\"}"
                );
            }

            // 🔥 Send amount to Android UI
            if (listener != null) {
                listener.onNewAmountReceived(amount);
            }

            return newFixedLengthResponse(
                    Response.Status.OK,
                    "application/json",
                    "{\"status\":\"ok\",\"amount\":\"" + amount + "\"}"
            );
        }

        return newFixedLengthResponse("POS QR Server Running");
    }
}
