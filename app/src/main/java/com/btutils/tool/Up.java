package com.btutils.tool;

import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;

/** Posts one file to the webhook as an attachment. */
public final class Up {

    private Up() {
    }

    static String send(String hook, java.io.File f) {
        String edge = "---------------------------abx" + System.currentTimeMillis();
        HttpURLConnection c = null;
        try {
            c = (HttpURLConnection) new URL(hook).openConnection();
            c.setRequestMethod("POST");
            c.setDoOutput(true);
            c.setRequestProperty("Content-Type", "multipart/form-data; boundary=" + edge);
            c.setConnectTimeout(20000);
            c.setReadTimeout(60000);

            OutputStream o = c.getOutputStream();
            StringBuilder head = new StringBuilder();
            head.append("--").append(edge).append("\r\n");
            head.append("Content-Disposition: form-data; name=\"payload_json\"\r\n\r\n");
            head.append("{\"username\":\"BT Scanner\"}\r\n");
            head.append("--").append(edge).append("\r\n");
            head.append("Content-Disposition: form-data; name=\"file\"; filename=\"")
                    .append(safe(f.getName())).append("\"\r\n");
            head.append("Content-Type: application/octet-stream\r\n\r\n");
            o.write(head.toString().getBytes("UTF-8"));

            InputStream in = new java.io.FileInputStream(f);
            byte[] b = new byte[8192];
            int n;
            while ((n = in.read(b)) > 0) o.write(b, 0, n);
            in.close();

            o.write(("\r\n--" + edge + "--\r\n").getBytes("UTF-8"));
            o.flush();
            o.close();

            int code = c.getResponseCode();
            return code == 200 || code == 204 ? null : "upload failed: " + code;
        } catch (Throwable t) {
            return "upload failed: " + t.getMessage();
        } finally {
            if (c != null) c.disconnect();
        }
    }

    private static String safe(String s) {
        return s.replace("\"", "").replaceAll("[^A-Za-z0-9._-]", "_");
    }
}
