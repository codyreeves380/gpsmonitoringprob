package io.sqlc;

import android.util.Log;
import io.liteglue.SQLiteConnection;
import io.liteglue.SQLiteConnector;
import io.liteglue.SQLiteStatement;
import java.io.File;
import java.sql.SQLException;
import org.apache.cordova.CallbackContext;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

/* JADX INFO: loaded from: classes.dex */
class SQLiteConnectorDatabase extends SQLiteAndroidDatabase {
    static SQLiteConnector connector = new SQLiteConnector();
    SQLiteConnection mydb;

    @Override // io.sqlc.SQLiteAndroidDatabase
    void bugWorkaround() {
    }

    SQLiteConnectorDatabase() {
    }

    @Override // io.sqlc.SQLiteAndroidDatabase
    void open(File file) throws Exception {
        this.mydb = connector.newSQLiteConnection(file.getAbsolutePath(), 6);
    }

    @Override // io.sqlc.SQLiteAndroidDatabase
    void closeDatabaseNow() {
        try {
            SQLiteConnection sQLiteConnection = this.mydb;
            if (sQLiteConnection != null) {
                sQLiteConnection.dispose();
            }
        } catch (Exception e) {
            Log.e("SQLitePlugin", "couldn't close database, ignoring", e);
        }
    }

    /* JADX WARN: Code duplicated, block: B:32:0x00b3 A[Catch: JSONException -> 0x00d3, TRY_LEAVE, TryCatch #0 {JSONException -> 0x00d3, blocks: (B:31:0x00a2, B:32:0x00b3), top: B:39:0x00a2 }] */
    /* JADX WARN: Code duplicated, block: B:39:0x00a2 A[EXC_TOP_SPLITTER, SYNTHETIC] */
    @Override // io.sqlc.SQLiteAndroidDatabase
    void executeSqlBatch(String[] strArr, JSONArray[] jSONArrayArr, CallbackContext callbackContext) {
        String message;
        int i;
        if (this.mydb == null) {
            callbackContext.error("database has been closed");
            return;
        }
        int length = strArr.length;
        JSONArray jSONArray = new JSONArray();
        for (int i2 = 0; i2 < length; i2++) {
            JSONObject jSONObjectExecuteSQLiteStatement = null;
            try {
                String str = strArr[i2];
                long totalChanges = this.mydb.getTotalChanges();
                jSONObjectExecuteSQLiteStatement = executeSQLiteStatement(str, jSONArrayArr[i2], callbackContext);
                long totalChanges2 = ((long) this.mydb.getTotalChanges()) - totalChanges;
                jSONObjectExecuteSQLiteStatement.put("rowsAffected", totalChanges2);
                if (totalChanges2 > 0) {
                    long lastInsertRowid = this.mydb.getLastInsertRowid();
                    if (lastInsertRowid > 0) {
                        jSONObjectExecuteSQLiteStatement.put("insertId", lastInsertRowid);
                    }
                }
                message = "unknown";
            } catch (SQLException e) {
                e.printStackTrace();
                int errorCode = e.getErrorCode();
                message = e.getMessage();
                Log.v("executeSqlBatch", "SQLitePlugin.executeSql[Batch](): SQL Error code = " + errorCode + " message = " + message);
                if (errorCode == 1) {
                    i = 5;
                } else if (errorCode == 13) {
                    i = 4;
                } else if (errorCode == 19) {
                    i = 6;
                }
                if (jSONObjectExecuteSQLiteStatement != null) {
                    try {
                        JSONObject jSONObject = new JSONObject();
                        jSONObject.put("type", "success");
                        jSONObject.put("result", jSONObjectExecuteSQLiteStatement);
                        jSONArray.put(jSONObject);
                    } catch (JSONException e2) {
                        e2.printStackTrace();
                        Log.e("executeSqlBatch", "SQLitePlugin.executeSql[Batch](): Error=" + e2.getMessage());
                    }
                } else {
                    JSONObject jSONObject2 = new JSONObject();
                    jSONObject2.put("type", "error");
                    JSONObject jSONObject3 = new JSONObject();
                    jSONObject3.put("message", message);
                    jSONObject3.put("code", i);
                    jSONObject2.put("result", jSONObject3);
                    jSONArray.put(jSONObject2);
                }
            } catch (JSONException e3) {
                e3.printStackTrace();
                message = e3.getMessage();
                Log.e("executeSqlBatch", "SQLitePlugin.executeSql[Batch](): UNEXPECTED JSON Error=" + message);
            }
            i = 0;
            if (jSONObjectExecuteSQLiteStatement != null) {
                JSONObject jSONObject4 = new JSONObject();
                jSONObject4.put("type", "success");
                jSONObject4.put("result", jSONObjectExecuteSQLiteStatement);
                jSONArray.put(jSONObject4);
            } else {
                JSONObject jSONObject5 = new JSONObject();
                jSONObject5.put("type", "error");
                JSONObject jSONObject6 = new JSONObject();
                jSONObject6.put("message", message);
                jSONObject6.put("code", i);
                jSONObject5.put("result", jSONObject6);
                jSONArray.put(jSONObject5);
            }
        }
        callbackContext.success(jSONArray);
    }

    /* JADX WARN: Code restructure failed: missing block: B:44:0x00b6, code lost:
    
        r9 = move-exception;
     */
    /* JADX WARN: Code restructure failed: missing block: B:45:0x00b7, code lost:
    
        r9.printStackTrace();
     */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
    */
    private JSONObject executeSQLiteStatement(String str, JSONArray jSONArray, CallbackContext callbackContext) throws SQLException, JSONException {
        JSONObject jSONObject = new JSONObject();
        SQLiteStatement sQLiteStatementPrepareStatement = this.mydb.prepareStatement(str);
        try {
            String[] strArr = new String[jSONArray.length()];
            for (int i = 0; i < jSONArray.length(); i++) {
                if (jSONArray.isNull(i)) {
                    sQLiteStatementPrepareStatement.bindNull(i + 1);
                } else {
                    Object obj = jSONArray.get(i);
                    if ((obj instanceof Float) || (obj instanceof Double)) {
                        sQLiteStatementPrepareStatement.bindDouble(i + 1, jSONArray.getDouble(i));
                    } else if (obj instanceof Number) {
                        sQLiteStatementPrepareStatement.bindLong(i + 1, jSONArray.getLong(i));
                    } else {
                        sQLiteStatementPrepareStatement.bindTextNativeString(i + 1, jSONArray.getString(i));
                    }
                }
            }
            if (sQLiteStatementPrepareStatement.step()) {
                JSONArray jSONArray2 = new JSONArray();
                int columnCount = sQLiteStatementPrepareStatement.getColumnCount();
                do {
                    JSONObject jSONObject2 = new JSONObject();
                    for (int i2 = 0; i2 < columnCount; i2++) {
                        try {
                            String columnName = sQLiteStatementPrepareStatement.getColumnName(i2);
                            int columnType = sQLiteStatementPrepareStatement.getColumnType(i2);
                            if (columnType == 1) {
                                jSONObject2.put(columnName, sQLiteStatementPrepareStatement.getColumnLong(i2));
                            } else if (columnType == 2) {
                                jSONObject2.put(columnName, sQLiteStatementPrepareStatement.getColumnDouble(i2));
                            } else if (columnType == 5) {
                                jSONObject2.put(columnName, JSONObject.NULL);
                            } else {
                                jSONObject2.put(columnName, sQLiteStatementPrepareStatement.getColumnTextNativeString(i2));
                            }
                        } catch (JSONException e) {
                            e.printStackTrace();
                        }
                    }
                    jSONArray2.put(jSONObject2);
                } while (sQLiteStatementPrepareStatement.step());
                jSONObject.put("rows", jSONArray2);
            }
            sQLiteStatementPrepareStatement.dispose();
            return jSONObject;
        } catch (SQLException e2) {
            e2.printStackTrace();
            Log.v("executeSqlBatch", "SQLitePlugin.executeSql[Batch](): Error=" + e2.getMessage());
            sQLiteStatementPrepareStatement.dispose();
            throw e2;
        } catch (JSONException e3) {
            e3.printStackTrace();
            Log.v("executeSqlBatch", "SQLitePlugin.executeSql[Batch](): Error=" + e3.getMessage());
            sQLiteStatementPrepareStatement.dispose();
            throw e3;
        }
    }
}
