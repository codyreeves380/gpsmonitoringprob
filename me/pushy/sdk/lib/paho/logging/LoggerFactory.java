package me.pushy.sdk.lib.paho.logging;

import java.util.ResourceBundle;

/* JADX INFO: loaded from: classes2.dex */
public class LoggerFactory {
    private static final String CLASS_NAME = "me.pushy.sdk.lib.paho.logging.LoggerFactory";
    public static final String MQTT_CLIENT_MSG_CAT = "me.pushy.sdk.lib.paho.internal.nls.logcat";
    private static String overrideloggerClassName;

    public static Logger getLogger(String str, String str2) {
        return new DummyLogger();
    }

    private static Logger getLogger(String str, ResourceBundle resourceBundle, String str2, String str3) {
        try {
            Class<?> cls = Class.forName(str);
            if (cls == null) {
                return null;
            }
            Logger logger = (Logger) cls.newInstance();
            logger.initialise(resourceBundle, str2, str3);
            return logger;
        } catch (ClassNotFoundException | ExceptionInInitializerError | IllegalAccessException | InstantiationException | NoClassDefFoundError | SecurityException unused) {
            return null;
        }
    }

    public static String getLoggingProperty(String str) {
        try {
            Class<?> cls = Class.forName("java.util.logging.LogManager");
            return (String) cls.getMethod("getProperty", String.class).invoke(cls.getMethod("getLogManager", new Class[0]).invoke(null, new Object[0]), str);
        } catch (Exception unused) {
            return null;
        }
    }

    public static void setLogger(String str) {
        overrideloggerClassName = str;
    }
}
