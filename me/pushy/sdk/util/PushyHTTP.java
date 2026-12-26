package me.pushy.sdk.util;

import android.content.Context;
import androidx.browser.trusted.sharing.ShareTarget;
import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.URL;
import javax.net.ssl.HttpsURLConnection;
import javax.net.ssl.SSLSocketFactory;
import me.pushy.sdk.config.PushyAPIConfig;
import me.pushy.sdk.util.exceptions.PushyNetworkException;

/* JADX INFO: loaded from: classes2.dex */
public class PushyHTTP {
    public static String get(String str, Context context) throws Throwable {
        InputStream errorStream;
        HttpsURLConnection httpsURLConnection = null;
        try {
            try {
                HttpsURLConnection httpsURLConnection2 = (HttpsURLConnection) new URL(str).openConnection();
                try {
                    if (PushyEnterprise.isConfigured(context) && PushyCertificateManager.isConfigured(context)) {
                        httpsURLConnection2.setSSLSocketFactory((SSLSocketFactory) PushyCertificateManager.getEnterpriseSslSocketFactory(context));
                    }
                    httpsURLConnection2.setUseCaches(false);
                    httpsURLConnection2.setRequestMethod(ShareTarget.METHOD_GET);
                    httpsURLConnection2.setReadTimeout(PushyAPIConfig.TIMEOUT);
                    httpsURLConnection2.setConnectTimeout(PushyAPIConfig.TIMEOUT);
                    httpsURLConnection2.connect();
                    int responseCode = httpsURLConnection2.getResponseCode();
                    if (responseCode == 200) {
                        errorStream = httpsURLConnection2.getInputStream();
                    } else {
                        PushyLogger.e("Internal API request failed with status code " + responseCode);
                        errorStream = httpsURLConnection2.getErrorStream();
                    }
                    BufferedReader bufferedReader = new BufferedReader(new InputStreamReader(errorStream));
                    StringBuffer stringBuffer = new StringBuffer();
                    while (true) {
                        String line = bufferedReader.readLine();
                        if (line == null) {
                            break;
                        }
                        stringBuffer.append(line);
                    }
                    bufferedReader.close();
                    String string = stringBuffer.toString();
                    if (httpsURLConnection2 != null) {
                        httpsURLConnection2.disconnect();
                    }
                    return string;
                } catch (Exception e) {
                    e = e;
                    throw new PushyNetworkException(e.toString() + e.getStackTrace());
                } catch (Throwable th) {
                    th = th;
                    httpsURLConnection = httpsURLConnection2;
                    if (httpsURLConnection != null) {
                        httpsURLConnection.disconnect();
                    }
                    throw th;
                }
            } catch (Throwable th2) {
                th = th2;
            }
        } catch (Exception e2) {
            e = e2;
        }
    }

    public static String post(String str, String str2, Context context) throws Throwable {
        InputStream errorStream;
        HttpsURLConnection httpsURLConnection = null;
        try {
            try {
                HttpsURLConnection httpsURLConnection2 = (HttpsURLConnection) new URL(str).openConnection();
                try {
                    if (PushyEnterprise.isConfigured(context) && PushyCertificateManager.isConfigured(context)) {
                        httpsURLConnection2.setSSLSocketFactory((SSLSocketFactory) PushyCertificateManager.getEnterpriseSslSocketFactory(context));
                    }
                    httpsURLConnection2.setRequestProperty("Accept", "application/json");
                    httpsURLConnection2.setRequestProperty("Content-Type", "application/json; charset=UTF-8");
                    httpsURLConnection2.setDoInput(true);
                    httpsURLConnection2.setDoOutput(true);
                    httpsURLConnection2.setUseCaches(false);
                    httpsURLConnection2.setRequestMethod(ShareTarget.METHOD_POST);
                    httpsURLConnection2.setReadTimeout(PushyAPIConfig.TIMEOUT);
                    httpsURLConnection2.setConnectTimeout(PushyAPIConfig.TIMEOUT);
                    OutputStream outputStream = httpsURLConnection2.getOutputStream();
                    outputStream.write(str2.getBytes("UTF-8"));
                    outputStream.close();
                    int responseCode = httpsURLConnection2.getResponseCode();
                    if (responseCode == 200) {
                        errorStream = httpsURLConnection2.getInputStream();
                    } else {
                        PushyLogger.e("Internal API request failed with status code " + responseCode);
                        errorStream = httpsURLConnection2.getErrorStream();
                    }
                    BufferedReader bufferedReader = new BufferedReader(new InputStreamReader(errorStream));
                    StringBuffer stringBuffer = new StringBuffer();
                    while (true) {
                        String line = bufferedReader.readLine();
                        if (line == null) {
                            break;
                        }
                        stringBuffer.append(line);
                    }
                    bufferedReader.close();
                    String string = stringBuffer.toString();
                    if (httpsURLConnection2 != null) {
                        httpsURLConnection2.disconnect();
                    }
                    return string;
                } catch (Exception e) {
                    e = e;
                    throw new PushyNetworkException(e.toString() + e.getStackTrace());
                } catch (Throwable th) {
                    th = th;
                    httpsURLConnection = httpsURLConnection2;
                    if (httpsURLConnection != null) {
                        httpsURLConnection.disconnect();
                    }
                    throw th;
                }
            } catch (Throwable th2) {
                th = th2;
            }
        } catch (Exception e2) {
            e = e2;
        }
    }
}
