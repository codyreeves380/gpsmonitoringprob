package io.sqlc;

import android.database.Cursor;
import android.database.sqlite.SQLiteConstraintException;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteException;
import android.database.sqlite.SQLiteStatement;
import android.os.Build;
import android.util.Log;
import java.io.File;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.apache.cordova.CallbackContext;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

/* JADX INFO: loaded from: classes.dex */
class SQLiteAndroidDatabase {
    File dbFile;
    boolean isTransactionActive = false;
    SQLiteDatabase mydb;
    private static final Pattern FIRST_WORD = Pattern.compile("^[\\s;]*([^\\s;]+)", 2);
    private static final Pattern WHERE_CLAUSE = Pattern.compile("\\s+WHERE\\s+(.+)$", 2);
    private static final Pattern UPDATE_TABLE_NAME = Pattern.compile("^\\s*UPDATE\\s+(\\S+)", 2);
    private static final Pattern DELETE_TABLE_NAME = Pattern.compile("^\\s*DELETE\\s+FROM\\s+(\\S+)", 2);
    private static final boolean isPostHoneycomb = true;

    enum QueryType {
        update,
        insert,
        delete,
        select,
        begin,
        commit,
        rollback,
        other
    }

    SQLiteAndroidDatabase() {
    }

    void open(File file) throws Exception {
        if (!isPostHoneycomb) {
            Log.v("SQLiteAndroidDatabase.open", "INTERNAL PLUGIN ERROR: deprecated android.os.Build.VERSION not supported: " + Build.VERSION.SDK_INT);
            throw new RuntimeException("INTERNAL PLUGIN ERROR: deprecated android.os.Build.VERSION not supported: " + Build.VERSION.SDK_INT);
        }
        this.dbFile = file;
        this.mydb = SQLiteDatabase.openOrCreateDatabase(file, (SQLiteDatabase.CursorFactory) null);
    }

    void closeDatabaseNow() {
        SQLiteDatabase sQLiteDatabase = this.mydb;
        if (sQLiteDatabase != null) {
            if (this.isTransactionActive) {
                try {
                    sQLiteDatabase.endTransaction();
                } catch (Exception e) {
                    Log.v("closeDatabaseNow", "INTERNAL PLUGIN ERROR IGNORED: Not able to end active transaction before closing database: " + e.getMessage());
                    e.printStackTrace();
                }
                this.isTransactionActive = false;
            }
            this.mydb.close();
            this.mydb = null;
        }
    }

    void bugWorkaround() throws Exception {
        closeDatabaseNow();
        open(this.dbFile);
    }

    void executeSqlBatch(String[] strArr, JSONArray[] jSONArrayArr, CallbackContext callbackContext) throws Exception {
        if (this.mydb == null) {
            callbackContext.error("INTERNAL PLUGIN ERROR: database not open");
            return;
        }
        int length = strArr.length;
        JSONArray jSONArray = new JSONArray();
        for (int i = 0; i < length; i++) {
            executeSqlBatchStatement(strArr[i], jSONArrayArr[i], jSONArray);
        }
        callbackContext.success(jSONArray);
    }

    /* JADX WARN: Code duplicated, block: B:101:0x01d3 A[Catch: Exception -> 0x026f, PHI: r2 r16 r18
      0x01d3: PHI (r2v17 boolean) = (r2v12 boolean), (r2v15 boolean) binds: [B:90:0x0196, B:94:0x01af] A[DONT_GENERATE, DONT_INLINE]
      0x01d3: PHI (r16v13 ??) = (r16v23 ??), (r16v24 ??) binds: [B:90:0x0196, B:94:0x01af] A[DONT_GENERATE, DONT_INLINE]
      0x01d3: PHI (r18v8 java.lang.String) = (r18v5 java.lang.String), (r18v7 java.lang.String) binds: [B:90:0x0196, B:94:0x01af] A[DONT_GENERATE, DONT_INLINE], TRY_LEAVE, TryCatch #1 {Exception -> 0x026f, blocks: (B:46:0x00d3, B:49:0x00d9, B:50:0x00e2, B:75:0x0158, B:77:0x015c, B:89:0x0194, B:91:0x0198, B:100:0x01ba, B:101:0x01d3, B:103:0x01d7, B:105:0x01dd, B:87:0x017a), top: B:156:0x00d3 }] */
    /* JADX WARN: Code duplicated, block: B:117:0x020a  */
    /* JADX WARN: Code duplicated, block: B:14:0x0043 A[Catch: Exception -> 0x027c, TRY_ENTER, TRY_LEAVE, TryCatch #27 {Exception -> 0x027c, blocks: (B:5:0x001f, B:14:0x0043), top: B:183:0x001f }] */
    /* JADX WARN: Code duplicated, block: B:150:0x02a1 A[Catch: JSONException -> 0x02d6, TRY_ENTER, TryCatch #29 {JSONException -> 0x02d6, blocks: (B:150:0x02a1, B:151:0x02b4), top: B:188:0x029f }] */
    /* JADX WARN: Code duplicated, block: B:151:0x02b4 A[Catch: JSONException -> 0x02d6, TRY_LEAVE, TryCatch #29 {JSONException -> 0x02d6, blocks: (B:150:0x02a1, B:151:0x02b4), top: B:188:0x029f }] */
    /* JADX WARN: Code duplicated, block: B:168:0x01d7 A[EXC_TOP_SPLITTER, SYNTHETIC] */
    /* JADX WARN: Code duplicated, block: B:172:0x0198 A[EXC_TOP_SPLITTER, SYNTHETIC] */
    /* JADX WARN: Code duplicated, block: B:174:0x015c A[EXC_TOP_SPLITTER, SYNTHETIC] */
    /* JADX WARN: Code duplicated, block: B:180:0x004d A[EXC_TOP_SPLITTER, SYNTHETIC] */
    /* JADX WARN: Code duplicated, block: B:194:0x020f A[EXC_TOP_SPLITTER, SYNTHETIC] */
    /* JADX WARN: Code duplicated, block: B:39:0x00c1 A[Catch: Exception -> 0x0274, TRY_LEAVE, TryCatch #4 {Exception -> 0x0274, blocks: (B:37:0x00bc, B:39:0x00c1), top: B:160:0x00bc }] */
    /* JADX WARN: Code duplicated, block: B:44:0x00d0  */
    /* JADX WARN: Code duplicated, block: B:75:0x0158 A[Catch: Exception -> 0x026f, PHI: r0 r10 r16 r18
      0x0158: PHI (r0v20 boolean) = (r0v18 boolean), (r0v18 boolean), (r0v64 boolean) binds: [B:47:0x00d5, B:48:0x00d7, B:69:0x014b] A[DONT_GENERATE, DONT_INLINE]
      0x0158: PHI (r10v7 int) = (r10v5 int), (r10v5 int), (r10v12 int) binds: [B:47:0x00d5, B:48:0x00d7, B:69:0x014b] A[DONT_GENERATE, DONT_INLINE]
      0x0158: PHI (r16v3 ??) = (r16v19 ??), (r16v20 ??), (r16v14 ??) binds: [B:47:0x00d5, B:48:0x00d7, B:69:0x014b] A[DONT_GENERATE, DONT_INLINE]
      0x0158: PHI (r18v2 java.lang.String) = (r18v1 java.lang.String), (r18v1 java.lang.String), (r18v19 java.lang.String) binds: [B:47:0x00d5, B:48:0x00d7, B:69:0x014b] A[DONT_GENERATE, DONT_INLINE], TRY_ENTER, TRY_LEAVE, TryCatch #1 {Exception -> 0x026f, blocks: (B:46:0x00d3, B:49:0x00d9, B:50:0x00e2, B:75:0x0158, B:77:0x015c, B:89:0x0194, B:91:0x0198, B:100:0x01ba, B:101:0x01d3, B:103:0x01d7, B:105:0x01dd, B:87:0x017a), top: B:156:0x00d3 }] */
    /* JADX WARN: Code duplicated, block: B:88:0x0193  */
    /* JADX WARN: Multi-variable type inference failed */
    /* JADX WARN: Type inference failed for: r0v10, types: [java.lang.Object, org.json.JSONObject] */
    /* JADX WARN: Type inference failed for: r15v0 */
    /* JADX WARN: Type inference failed for: r15v1, types: [java.lang.Object] */
    /* JADX WARN: Type inference failed for: r15v10 */
    /* JADX WARN: Type inference failed for: r15v11 */
    /* JADX WARN: Type inference failed for: r15v12, types: [org.json.JSONObject] */
    /* JADX WARN: Type inference failed for: r15v13 */
    /* JADX WARN: Type inference failed for: r15v14 */
    /* JADX WARN: Type inference failed for: r15v15 */
    /* JADX WARN: Type inference failed for: r15v16 */
    /* JADX WARN: Type inference failed for: r15v17 */
    /* JADX WARN: Type inference failed for: r15v18 */
    /* JADX WARN: Type inference failed for: r15v19 */
    /* JADX WARN: Type inference failed for: r15v2 */
    /* JADX WARN: Type inference failed for: r15v20 */
    /* JADX WARN: Type inference failed for: r15v21 */
    /* JADX WARN: Type inference failed for: r15v22 */
    /* JADX WARN: Type inference failed for: r15v23 */
    /* JADX WARN: Type inference failed for: r15v24 */
    /* JADX WARN: Type inference failed for: r15v25 */
    /* JADX WARN: Type inference failed for: r15v26 */
    /* JADX WARN: Type inference failed for: r15v27 */
    /* JADX WARN: Type inference failed for: r15v28 */
    /* JADX WARN: Type inference failed for: r15v29 */
    /* JADX WARN: Type inference failed for: r15v3, types: [io.sqlc.SQLiteAndroidDatabase$QueryType] */
    /* JADX WARN: Type inference failed for: r15v30 */
    /* JADX WARN: Type inference failed for: r15v31 */
    /* JADX WARN: Type inference failed for: r15v32 */
    /* JADX WARN: Type inference failed for: r15v4 */
    /* JADX WARN: Type inference failed for: r15v5 */
    /* JADX WARN: Type inference failed for: r15v6 */
    /* JADX WARN: Type inference failed for: r15v7 */
    /* JADX WARN: Type inference failed for: r15v8 */
    /* JADX WARN: Type inference failed for: r15v9 */
    /* JADX WARN: Type inference failed for: r16v0 */
    /* JADX WARN: Type inference failed for: r16v1 */
    /* JADX WARN: Type inference failed for: r16v10 */
    /* JADX WARN: Type inference failed for: r16v11 */
    /* JADX WARN: Type inference failed for: r16v12 */
    /* JADX WARN: Type inference failed for: r16v13 */
    /* JADX WARN: Type inference failed for: r16v14 */
    /* JADX WARN: Type inference failed for: r16v18 */
    /* JADX WARN: Type inference failed for: r16v19 */
    /* JADX WARN: Type inference failed for: r16v2 */
    /* JADX WARN: Type inference failed for: r16v20 */
    /* JADX WARN: Type inference failed for: r16v21 */
    /* JADX WARN: Type inference failed for: r16v22 */
    /* JADX WARN: Type inference failed for: r16v23 */
    /* JADX WARN: Type inference failed for: r16v24 */
    /* JADX WARN: Type inference failed for: r16v25 */
    /* JADX WARN: Type inference failed for: r16v26 */
    /* JADX WARN: Type inference failed for: r16v3 */
    /* JADX WARN: Type inference failed for: r16v4 */
    /* JADX WARN: Type inference failed for: r16v5 */
    /* JADX WARN: Type inference failed for: r16v6 */
    /* JADX WARN: Type inference failed for: r16v7 */
    /* JADX WARN: Type inference failed for: r16v8 */
    /* JADX WARN: Type inference failed for: r16v9 */
    /* JADX WARN: Type inference failed for: r26v0, types: [org.json.JSONArray] */
    /* JADX WARN: Type inference failed for: r7v10 */
    /* JADX WARN: Type inference failed for: r7v11 */
    /* JADX WARN: Type inference failed for: r7v12 */
    /* JADX WARN: Type inference failed for: r7v13 */
    /* JADX WARN: Type inference failed for: r7v2 */
    /* JADX WARN: Type inference failed for: r7v3 */
    /* JADX WARN: Type inference failed for: r7v4 */
    /* JADX WARN: Type inference failed for: r7v5 */
    /* JADX WARN: Type inference failed for: r7v6 */
    /* JADX WARN: Type inference failed for: r7v7 */
    /* JADX WARN: Type inference failed for: r7v8 */
    /* JADX WARN: Type inference failed for: r7v9, types: [org.json.JSONObject] */
    private void executeSqlBatchStatement(String str, JSONArray jSONArray, JSONArray jSONArray2) throws Exception {
        String str2;
        int i;
        ?? r15;
        ?? r16;
        int i2;
        String str3;
        String message;
        boolean z;
        ?? r17;
        ?? jSONObject;
        ?? r18;
        ?? r19;
        boolean z2;
        JSONObject jSONObject2;
        ?? r110;
        ?? r111;
        JSONObject jSONObject3;
        ?? jSONObject4;
        ?? r112;
        boolean z3;
        ?? ExecuteSqlStatementQuery;
        SQLiteStatement sQLiteStatementCompileStatement;
        int iExecuteUpdateDelete;
        JSONObject jSONObject5;
        JSONObject jSONObject6;
        String str4 = "Raw query error=";
        if (this.mydb == null) {
            return;
        }
        try {
            ?? queryType = getQueryType(str);
            int i3 = 6;
            String str5 = "unknown";
            if (queryType == QueryType.update) {
                str2 = "SQLiteAndroidDatabase.executeSql[Batch](): Error=";
                sQLiteStatementCompileStatement = this.mydb.compileStatement(str);
                if (jSONArray != null) {
                    bindArgsToStatement(sQLiteStatementCompileStatement, jSONArray);
                }
                jSONObject = -1;
                iExecuteUpdateDelete = sQLiteStatementCompileStatement.executeUpdateDelete();
                i2 = 0;
                sQLiteStatementCompileStatement.close();
                if (iExecuteUpdateDelete != -1) {
                    jSONObject6 = new JSONObject();
                    jSONObject6.put("rowsAffected", iExecuteUpdateDelete);
                    jSONObject5 = jSONObject6;
                } else {
                    jSONObject5 = null;
                }
                z = false;
                r17 = jSONObject5;
                r18 = r17;
                r18 = r17;
                if (queryType != QueryType.insert) {
                    if (queryType == QueryType.begin) {
                        this.mydb.beginTransaction();
                        this.isTransactionActive = true;
                        jSONObject2 = new JSONObject();
                        jSONObject2.put("rowsAffected", 0);
                        r19 = jSONObject2;
                        z2 = false;
                        r110 = r19;
                    } else {
                        z2 = z;
                        r110 = r18;
                    }
                    r17 = r110;
                    if (queryType == QueryType.commit) {
                        this.mydb.setTransactionSuccessful();
                        this.mydb.endTransaction();
                        this.isTransactionActive = false;
                        jSONObject3 = new JSONObject();
                        jSONObject3.put("rowsAffected", 0);
                        r111 = jSONObject3;
                        z2 = false;
                        r17 = r111;
                        if (queryType == QueryType.rollback) {
                            this.mydb.endTransaction();
                            this.isTransactionActive = false;
                            jSONObject4 = new JSONObject();
                            jSONObject4.put("rowsAffected", 0);
                            r112 = jSONObject4;
                            z3 = false;
                            queryType = r112;
                        } else {
                            z3 = z2;
                            queryType = r17;
                        }
                        if (z3) {
                            ExecuteSqlStatementQuery = executeSqlStatementQuery(this.mydb, str, jSONArray);
                            i3 = i2;
                            queryType = ExecuteSqlStatementQuery;
                            i2 = i3;
                        }
                        message = str5;
                        str3 = str2;
                        r16 = queryType;
                    } else {
                        if (queryType == QueryType.rollback) {
                            this.mydb.endTransaction();
                            this.isTransactionActive = false;
                            jSONObject4 = new JSONObject();
                            jSONObject4.put("rowsAffected", 0);
                            r112 = jSONObject4;
                            z3 = false;
                            queryType = r112;
                        } else {
                            z3 = z2;
                            queryType = r17;
                        }
                        if (z3) {
                            ExecuteSqlStatementQuery = executeSqlStatementQuery(this.mydb, str, jSONArray);
                            i3 = i2;
                            queryType = ExecuteSqlStatementQuery;
                            i2 = i3;
                        }
                        message = str5;
                        str3 = str2;
                        r16 = queryType;
                    }
                } else {
                    if (queryType == QueryType.begin) {
                        this.mydb.beginTransaction();
                        this.isTransactionActive = true;
                        jSONObject2 = new JSONObject();
                        jSONObject2.put("rowsAffected", 0);
                        r19 = jSONObject2;
                        z2 = false;
                        r110 = r19;
                    } else {
                        z2 = z;
                        r110 = r18;
                    }
                    r17 = r110;
                    if (queryType == QueryType.commit) {
                        this.mydb.setTransactionSuccessful();
                        this.mydb.endTransaction();
                        this.isTransactionActive = false;
                        jSONObject3 = new JSONObject();
                        jSONObject3.put("rowsAffected", 0);
                        r111 = jSONObject3;
                        z2 = false;
                        r17 = r111;
                        if (queryType == QueryType.rollback) {
                            this.mydb.endTransaction();
                            this.isTransactionActive = false;
                            jSONObject4 = new JSONObject();
                            jSONObject4.put("rowsAffected", 0);
                            r112 = jSONObject4;
                            z3 = false;
                            queryType = r112;
                        } else {
                            z3 = z2;
                            queryType = r17;
                        }
                        if (z3) {
                            ExecuteSqlStatementQuery = executeSqlStatementQuery(this.mydb, str, jSONArray);
                            i3 = i2;
                            queryType = ExecuteSqlStatementQuery;
                            i2 = i3;
                        }
                        message = str5;
                        str3 = str2;
                        r16 = queryType;
                    } else {
                        if (queryType == QueryType.rollback) {
                            this.mydb.endTransaction();
                            this.isTransactionActive = false;
                            jSONObject4 = new JSONObject();
                            jSONObject4.put("rowsAffected", 0);
                            r112 = jSONObject4;
                            z3 = false;
                            queryType = r112;
                        } else {
                            z3 = z2;
                            queryType = r17;
                        }
                        if (z3) {
                            ExecuteSqlStatementQuery = executeSqlStatementQuery(this.mydb, str, jSONArray);
                            i3 = i2;
                            queryType = ExecuteSqlStatementQuery;
                            i2 = i3;
                        }
                        message = str5;
                        str3 = str2;
                        r16 = queryType;
                    }
                }
            } else {
                try {
                    if (queryType == QueryType.delete) {
                        str2 = "SQLiteAndroidDatabase.executeSql[Batch](): Error=";
                        try {
                            sQLiteStatementCompileStatement = this.mydb.compileStatement(str);
                            if (jSONArray != null) {
                                try {
                                    bindArgsToStatement(sQLiteStatementCompileStatement, jSONArray);
                                } catch (Exception e) {
                                    e = e;
                                    i = 0;
                                    r15 = 0;
                                    e.printStackTrace();
                                    message = e.getMessage();
                                    str3 = str2;
                                    Log.v("executeSqlBatch", str3 + message);
                                    i2 = i;
                                    r16 = r15;
                                    if (r16 != 0) {
                                        ?? jSONObject7 = new JSONObject();
                                        jSONObject7.put("type", "success");
                                        jSONObject7.put("result", r16);
                                        jSONArray2.put(jSONObject7);
                                    } else {
                                        JSONObject jSONObject8 = new JSONObject();
                                        jSONObject8.put("type", "error");
                                        JSONObject jSONObject9 = new JSONObject();
                                        jSONObject9.put("message", message);
                                        jSONObject9.put("code", i2);
                                        jSONObject8.put("result", jSONObject9);
                                        jSONArray2.put(jSONObject8);
                                    }
                                }
                            }
                            jSONObject = -1;
                            try {
                                try {
                                    iExecuteUpdateDelete = sQLiteStatementCompileStatement.executeUpdateDelete();
                                } catch (SQLiteConstraintException e2) {
                                    e2.printStackTrace();
                                    String str6 = "constraint failure: " + e2.getMessage();
                                    try {
                                        Log.v("executeSqlBatch", "SQLiteStatement.executeUpdateDelete(): Error=" + str6);
                                        str5 = str6;
                                        iExecuteUpdateDelete = -1;
                                        i2 = 6;
                                    } catch (Exception e3) {
                                        e = e3;
                                        i = 6;
                                        r15 = 0;
                                        e.printStackTrace();
                                        message = e.getMessage();
                                        str3 = str2;
                                        Log.v("executeSqlBatch", str3 + message);
                                        i2 = i;
                                        r16 = r15;
                                        if (r16 != 0) {
                                            ?? jSONObject10 = new JSONObject();
                                            jSONObject10.put("type", "success");
                                            jSONObject10.put("result", r16);
                                            jSONArray2.put(jSONObject10);
                                        } else {
                                            JSONObject jSONObject11 = new JSONObject();
                                            jSONObject11.put("type", "error");
                                            JSONObject jSONObject12 = new JSONObject();
                                            jSONObject12.put("message", message);
                                            jSONObject12.put("code", i2);
                                            jSONObject11.put("result", jSONObject12);
                                            jSONArray2.put(jSONObject11);
                                        }
                                    }
                                }
                            } catch (SQLiteException e4) {
                                e4.printStackTrace();
                                String message2 = e4.getMessage();
                                Log.v("executeSqlBatch", "SQLiteStatement.executeUpdateDelete(): Error=" + message2);
                                str5 = message2;
                                iExecuteUpdateDelete = -1;
                            } catch (Exception e5) {
                                e5.printStackTrace();
                                Log.v("SQLiteAndroidDatabase.executeSqlBatchStatement", "INTERNAL PLUGIN ERROR: could not do myStatement.executeUpdateDelete(): " + e5.getMessage());
                                throw e5;
                            }
                            i2 = 0;
                            try {
                                sQLiteStatementCompileStatement.close();
                                if (iExecuteUpdateDelete != -1) {
                                    jSONObject6 = new JSONObject();
                                    try {
                                        jSONObject6.put("rowsAffected", iExecuteUpdateDelete);
                                        jSONObject5 = jSONObject6;
                                    } catch (Exception e6) {
                                        e = e6;
                                        queryType = jSONObject6;
                                        i = i2;
                                        r15 = queryType;
                                        e.printStackTrace();
                                        message = e.getMessage();
                                        str3 = str2;
                                        Log.v("executeSqlBatch", str3 + message);
                                        i2 = i;
                                        r16 = r15;
                                        if (r16 != 0) {
                                            ?? jSONObject13 = new JSONObject();
                                            jSONObject13.put("type", "success");
                                            jSONObject13.put("result", r16);
                                            jSONArray2.put(jSONObject13);
                                        } else {
                                            JSONObject jSONObject14 = new JSONObject();
                                            jSONObject14.put("type", "error");
                                            JSONObject jSONObject15 = new JSONObject();
                                            jSONObject15.put("message", message);
                                            jSONObject15.put("code", i2);
                                            jSONObject14.put("result", jSONObject15);
                                            jSONArray2.put(jSONObject14);
                                        }
                                    }
                                } else {
                                    jSONObject5 = null;
                                }
                                z = false;
                                r17 = jSONObject5;
                            } catch (Exception e7) {
                                e = e7;
                                i = i2;
                                r15 = 0;
                                e.printStackTrace();
                                message = e.getMessage();
                                str3 = str2;
                                Log.v("executeSqlBatch", str3 + message);
                                i2 = i;
                                r16 = r15;
                                if (r16 != 0) {
                                    ?? jSONObject16 = new JSONObject();
                                    jSONObject16.put("type", "success");
                                    jSONObject16.put("result", r16);
                                    jSONArray2.put(jSONObject16);
                                } else {
                                    JSONObject jSONObject17 = new JSONObject();
                                    jSONObject17.put("type", "error");
                                    JSONObject jSONObject18 = new JSONObject();
                                    jSONObject18.put("message", message);
                                    jSONObject18.put("code", i2);
                                    jSONObject17.put("result", jSONObject18);
                                    jSONArray2.put(jSONObject17);
                                }
                            }
                        } catch (Exception e8) {
                            e = e8;
                            i = 0;
                            r15 = 0;
                            e.printStackTrace();
                            message = e.getMessage();
                            str3 = str2;
                            Log.v("executeSqlBatch", str3 + message);
                            i2 = i;
                            r16 = r15;
                            if (r16 != 0) {
                                ?? jSONObject19 = new JSONObject();
                                jSONObject19.put("type", "success");
                                jSONObject19.put("result", r16);
                                jSONArray2.put(jSONObject19);
                            } else {
                                JSONObject jSONObject110 = new JSONObject();
                                jSONObject110.put("type", "error");
                                JSONObject jSONObject111 = new JSONObject();
                                jSONObject111.put("message", message);
                                jSONObject111.put("code", i2);
                                jSONObject110.put("result", jSONObject111);
                                jSONArray2.put(jSONObject110);
                            }
                        }
                    } else {
                        str2 = "SQLiteAndroidDatabase.executeSql[Batch](): Error=";
                        z = true;
                        i2 = 0;
                        r17 = 0;
                        jSONObject = str4;
                    }
                    try {
                        r18 = r17;
                        r18 = r17;
                        if (queryType != QueryType.insert && jSONArray != null) {
                            try {
                                SQLiteStatement sQLiteStatementCompileStatement2 = this.mydb.compileStatement(str);
                                bindArgsToStatement(sQLiteStatementCompileStatement2, jSONArray);
                                try {
                                    long jExecuteInsert = sQLiteStatementCompileStatement2.executeInsert();
                                    jSONObject = new JSONObject();
                                    try {
                                        if (jExecuteInsert != -1) {
                                            jSONObject.put("insertId", jExecuteInsert);
                                            jSONObject.put("rowsAffected", 1);
                                        } else {
                                            jSONObject.put("rowsAffected", 0);
                                        }
                                    } catch (SQLiteConstraintException e9) {
                                        e = e9;
                                        jSONObject = jSONObject;
                                        e.printStackTrace();
                                        String str7 = "constraint failure: " + e.getMessage();
                                        try {
                                            Log.v("executeSqlBatch", "SQLiteDatabase.executeInsert(): Error=" + str7);
                                            str5 = str7;
                                            i2 = 6;
                                        } catch (Exception e10) {
                                            e = e10;
                                            queryType = jSONObject;
                                            i = 6;
                                            r15 = queryType;
                                            e.printStackTrace();
                                            message = e.getMessage();
                                            str3 = str2;
                                            Log.v("executeSqlBatch", str3 + message);
                                            i2 = i;
                                            r16 = r15;
                                            if (r16 != 0) {
                                                ?? jSONObject112 = new JSONObject();
                                                jSONObject112.put("type", "success");
                                                jSONObject112.put("result", r16);
                                                jSONArray2.put(jSONObject112);
                                            } else {
                                                JSONObject jSONObject113 = new JSONObject();
                                                jSONObject113.put("type", "error");
                                                JSONObject jSONObject114 = new JSONObject();
                                                jSONObject114.put("message", message);
                                                jSONObject114.put("code", i2);
                                                jSONObject113.put("result", jSONObject114);
                                                jSONArray2.put(jSONObject113);
                                            }
                                        }
                                    } catch (SQLiteException e11) {
                                        e = e11;
                                        jSONObject = jSONObject;
                                        e.printStackTrace();
                                        String message3 = e.getMessage();
                                        Log.v("executeSqlBatch", "SQLiteDatabase.executeInsert(): Error=" + message3);
                                        str5 = message3;
                                    }
                                } catch (SQLiteConstraintException e12) {
                                    e = e12;
                                    jSONObject = r17;
                                } catch (SQLiteException e13) {
                                    e = e13;
                                    jSONObject = r17;
                                }
                                sQLiteStatementCompileStatement2.close();
                                r18 = jSONObject;
                                z = false;
                                if (queryType == QueryType.begin) {
                                    this.mydb.beginTransaction();
                                    this.isTransactionActive = true;
                                    jSONObject2 = new JSONObject();
                                    jSONObject2.put("rowsAffected", 0);
                                    r19 = jSONObject2;
                                    z2 = false;
                                    r110 = r19;
                                } else {
                                    z2 = z;
                                    r110 = r18;
                                }
                                r17 = r110;
                                if (queryType == QueryType.commit) {
                                    this.mydb.setTransactionSuccessful();
                                    this.mydb.endTransaction();
                                    this.isTransactionActive = false;
                                    jSONObject3 = new JSONObject();
                                    jSONObject3.put("rowsAffected", 0);
                                    r111 = jSONObject3;
                                    z2 = false;
                                    r17 = r111;
                                    if (queryType == QueryType.rollback) {
                                        this.mydb.endTransaction();
                                        this.isTransactionActive = false;
                                        jSONObject4 = new JSONObject();
                                        jSONObject4.put("rowsAffected", 0);
                                        r112 = jSONObject4;
                                        z3 = false;
                                        queryType = r112;
                                    } else {
                                        z3 = z2;
                                        queryType = r17;
                                    }
                                    if (z3) {
                                        ExecuteSqlStatementQuery = executeSqlStatementQuery(this.mydb, str, jSONArray);
                                        i3 = i2;
                                        queryType = ExecuteSqlStatementQuery;
                                        i2 = i3;
                                    }
                                    message = str5;
                                    str3 = str2;
                                    r16 = queryType;
                                } else {
                                    if (queryType == QueryType.rollback) {
                                        this.mydb.endTransaction();
                                        this.isTransactionActive = false;
                                        jSONObject4 = new JSONObject();
                                        jSONObject4.put("rowsAffected", 0);
                                        r112 = jSONObject4;
                                        z3 = false;
                                        queryType = r112;
                                    } else {
                                        z3 = z2;
                                        queryType = r17;
                                    }
                                    if (z3) {
                                        ExecuteSqlStatementQuery = executeSqlStatementQuery(this.mydb, str, jSONArray);
                                        i3 = i2;
                                        queryType = ExecuteSqlStatementQuery;
                                        i2 = i3;
                                    }
                                    message = str5;
                                    str3 = str2;
                                    r16 = queryType;
                                }
                            } catch (Exception e14) {
                                e = e14;
                                queryType = jSONObject;
                                i = i2;
                                r15 = queryType;
                                e.printStackTrace();
                                message = e.getMessage();
                                str3 = str2;
                                Log.v("executeSqlBatch", str3 + message);
                                i2 = i;
                                r16 = r15;
                                if (r16 != 0) {
                                    ?? jSONObject115 = new JSONObject();
                                    jSONObject115.put("type", "success");
                                    jSONObject115.put("result", r16);
                                    jSONArray2.put(jSONObject115);
                                } else {
                                    JSONObject jSONObject116 = new JSONObject();
                                    jSONObject116.put("type", "error");
                                    JSONObject jSONObject117 = new JSONObject();
                                    jSONObject117.put("message", message);
                                    jSONObject117.put("code", i2);
                                    jSONObject116.put("result", jSONObject117);
                                    jSONArray2.put(jSONObject116);
                                }
                            }
                        } else {
                            if (queryType == QueryType.begin) {
                                try {
                                    this.mydb.beginTransaction();
                                    this.isTransactionActive = true;
                                    jSONObject2 = new JSONObject();
                                    try {
                                        jSONObject2.put("rowsAffected", 0);
                                        r19 = jSONObject2;
                                    } catch (SQLiteException e15) {
                                        e = e15;
                                        r18 = jSONObject2;
                                        e.printStackTrace();
                                        String message4 = e.getMessage();
                                        Log.v("executeSqlBatch", "SQLiteDatabase.beginTransaction(): Error=" + message4);
                                        str5 = message4;
                                        r19 = r18;
                                    } catch (Exception e16) {
                                        e = e16;
                                        queryType = jSONObject2;
                                        i = i2;
                                        r15 = queryType;
                                        e.printStackTrace();
                                        message = e.getMessage();
                                        str3 = str2;
                                        Log.v("executeSqlBatch", str3 + message);
                                        i2 = i;
                                        r16 = r15;
                                        if (r16 != 0) {
                                            ?? jSONObject118 = new JSONObject();
                                            jSONObject118.put("type", "success");
                                            jSONObject118.put("result", r16);
                                            jSONArray2.put(jSONObject118);
                                        } else {
                                            JSONObject jSONObject119 = new JSONObject();
                                            jSONObject119.put("type", "error");
                                            JSONObject jSONObject1110 = new JSONObject();
                                            jSONObject1110.put("message", message);
                                            jSONObject1110.put("code", i2);
                                            jSONObject119.put("result", jSONObject1110);
                                            jSONArray2.put(jSONObject119);
                                        }
                                    }
                                } catch (SQLiteException e17) {
                                    e = e17;
                                }
                                z2 = false;
                                r110 = r19;
                            } else {
                                z2 = z;
                                r110 = r18;
                            }
                            r17 = r110;
                            if (queryType == QueryType.commit) {
                                try {
                                    try {
                                        this.mydb.setTransactionSuccessful();
                                        this.mydb.endTransaction();
                                        this.isTransactionActive = false;
                                        jSONObject3 = new JSONObject();
                                        try {
                                            jSONObject3.put("rowsAffected", 0);
                                            r111 = jSONObject3;
                                        } catch (SQLiteException e18) {
                                            e = e18;
                                            r110 = jSONObject3;
                                            e.printStackTrace();
                                            String message5 = e.getMessage();
                                            Log.v("executeSqlBatch", "SQLiteDatabase.setTransactionSuccessful/endTransaction(): Error=" + message5);
                                            str5 = message5;
                                            r111 = r110;
                                        } catch (Exception e19) {
                                            e = e19;
                                            queryType = jSONObject3;
                                            i = i2;
                                            r15 = queryType;
                                            e.printStackTrace();
                                            message = e.getMessage();
                                            str3 = str2;
                                            Log.v("executeSqlBatch", str3 + message);
                                            i2 = i;
                                            r16 = r15;
                                            if (r16 != 0) {
                                                ?? jSONObject1111 = new JSONObject();
                                                jSONObject1111.put("type", "success");
                                                jSONObject1111.put("result", r16);
                                                jSONArray2.put(jSONObject1111);
                                            } else {
                                                JSONObject jSONObject1112 = new JSONObject();
                                                jSONObject1112.put("type", "error");
                                                JSONObject jSONObject1113 = new JSONObject();
                                                jSONObject1113.put("message", message);
                                                jSONObject1113.put("code", i2);
                                                jSONObject1112.put("result", jSONObject1113);
                                                jSONArray2.put(jSONObject1112);
                                            }
                                        }
                                    } catch (SQLiteException e20) {
                                        e = e20;
                                    }
                                    if (queryType == QueryType.rollback) {
                                        try {
                                            this.mydb.endTransaction();
                                            try {
                                                this.isTransactionActive = false;
                                                jSONObject4 = new JSONObject();
                                                try {
                                                    jSONObject4.put("rowsAffected", 0);
                                                    r112 = jSONObject4;
                                                } catch (SQLiteException e21) {
                                                    e = e21;
                                                    e.printStackTrace();
                                                    String message6 = e.getMessage();
                                                    Log.v("executeSqlBatch", "SQLiteDatabase.endTransaction(): Error=" + message6);
                                                    str5 = message6;
                                                    r112 = jSONObject4;
                                                }
                                            } catch (SQLiteException e22) {
                                                e = e22;
                                                jSONObject4 = r17;
                                                e.printStackTrace();
                                                String message7 = e.getMessage();
                                                Log.v("executeSqlBatch", "SQLiteDatabase.endTransaction(): Error=" + message7);
                                                str5 = message7;
                                                r112 = jSONObject4;
                                                z3 = false;
                                                queryType = r112;
                                                if (z3) {
                                                    try {
                                                        ExecuteSqlStatementQuery = executeSqlStatementQuery(this.mydb, str, jSONArray);
                                                    } catch (SQLiteConstraintException e23) {
                                                        e23.printStackTrace();
                                                        String str8 = "constraint failure: " + e23.getMessage();
                                                        try {
                                                            Log.v("executeSqlBatch", "Raw query error=" + str8);
                                                            str5 = str8;
                                                            queryType = queryType;
                                                        } catch (Exception e24) {
                                                            e = e24;
                                                            i = 6;
                                                            r15 = queryType;
                                                            e.printStackTrace();
                                                            message = e.getMessage();
                                                            str3 = str2;
                                                            Log.v("executeSqlBatch", str3 + message);
                                                            i2 = i;
                                                            r16 = r15;
                                                        }
                                                    } catch (SQLiteException e25) {
                                                        e25.printStackTrace();
                                                        String message8 = e25.getMessage();
                                                        Log.v("executeSqlBatch", "Raw query error=" + message8);
                                                        str5 = message8;
                                                        ExecuteSqlStatementQuery = queryType;
                                                    }
                                                    i3 = i2;
                                                    queryType = ExecuteSqlStatementQuery;
                                                    i2 = i3;
                                                }
                                                message = str5;
                                                str3 = str2;
                                                r16 = queryType;
                                                if (r16 != 0) {
                                                    ?? jSONObject1114 = new JSONObject();
                                                    jSONObject1114.put("type", "success");
                                                    jSONObject1114.put("result", r16);
                                                    jSONArray2.put(jSONObject1114);
                                                } else {
                                                    JSONObject jSONObject1115 = new JSONObject();
                                                    jSONObject1115.put("type", "error");
                                                    JSONObject jSONObject1116 = new JSONObject();
                                                    jSONObject1116.put("message", message);
                                                    jSONObject1116.put("code", i2);
                                                    jSONObject1115.put("result", jSONObject1116);
                                                    jSONArray2.put(jSONObject1115);
                                                }
                                            }
                                        } catch (SQLiteException e26) {
                                            e = e26;
                                        }
                                        z3 = false;
                                        queryType = r112;
                                    } else {
                                        z3 = z2;
                                        queryType = r17;
                                    }
                                    if (z3) {
                                        ExecuteSqlStatementQuery = executeSqlStatementQuery(this.mydb, str, jSONArray);
                                        i3 = i2;
                                        queryType = ExecuteSqlStatementQuery;
                                        i2 = i3;
                                    }
                                    message = str5;
                                    str3 = str2;
                                    r16 = queryType;
                                } catch (Exception e27) {
                                    e = e27;
                                    i = i2;
                                    r15 = queryType;
                                    e.printStackTrace();
                                    message = e.getMessage();
                                    str3 = str2;
                                    Log.v("executeSqlBatch", str3 + message);
                                    i2 = i;
                                    r16 = r15;
                                }
                                z2 = false;
                                r17 = r111;
                            } else {
                                if (queryType == QueryType.rollback) {
                                    this.mydb.endTransaction();
                                    this.isTransactionActive = false;
                                    jSONObject4 = new JSONObject();
                                    jSONObject4.put("rowsAffected", 0);
                                    r112 = jSONObject4;
                                    z3 = false;
                                    queryType = r112;
                                } else {
                                    z3 = z2;
                                    queryType = r17;
                                }
                                if (z3) {
                                    ExecuteSqlStatementQuery = executeSqlStatementQuery(this.mydb, str, jSONArray);
                                    i3 = i2;
                                    queryType = ExecuteSqlStatementQuery;
                                    i2 = i3;
                                }
                                message = str5;
                                str3 = str2;
                                r16 = queryType;
                            }
                        }
                    } catch (Exception e28) {
                        e = e28;
                        i = i2;
                        r15 = r17;
                    }
                } catch (Exception e29) {
                    e = e29;
                    str2 = "SQLiteAndroidDatabase.executeSql[Batch](): Error=";
                    i = 0;
                    r15 = 0;
                    e.printStackTrace();
                    message = e.getMessage();
                    str3 = str2;
                    Log.v("executeSqlBatch", str3 + message);
                    i2 = i;
                    r16 = r15;
                    if (r16 != 0) {
                        ?? jSONObject1117 = new JSONObject();
                        jSONObject1117.put("type", "success");
                        jSONObject1117.put("result", r16);
                        jSONArray2.put(jSONObject1117);
                    } else {
                        JSONObject jSONObject1118 = new JSONObject();
                        jSONObject1118.put("type", "error");
                        JSONObject jSONObject1119 = new JSONObject();
                        jSONObject1119.put("message", message);
                        jSONObject1119.put("code", i2);
                        jSONObject1118.put("result", jSONObject1119);
                        jSONArray2.put(jSONObject1118);
                    }
                }
            }
        } catch (Exception e30) {
            e = e30;
            str2 = "SQLiteAndroidDatabase.executeSql[Batch](): Error=";
        }
        try {
            if (r16 != 0) {
                ?? jSONObject11110 = new JSONObject();
                jSONObject11110.put("type", "success");
                jSONObject11110.put("result", r16);
                jSONArray2.put(jSONObject11110);
            } else {
                JSONObject jSONObject11111 = new JSONObject();
                jSONObject11111.put("type", "error");
                JSONObject jSONObject11112 = new JSONObject();
                jSONObject11112.put("message", message);
                jSONObject11112.put("code", i2);
                jSONObject11111.put("result", jSONObject11112);
                jSONArray2.put(jSONObject11111);
            }
        } catch (JSONException e31) {
            e31.printStackTrace();
            Log.v("executeSqlBatch", str3 + e31.getMessage());
        }
    }

    private final int countRowsAffectedCompat(QueryType queryType, String str, JSONArray jSONArray, SQLiteDatabase sQLiteDatabase) throws JSONException {
        JSONArray jSONArray2;
        Matcher matcher = WHERE_CLAUSE.matcher(str);
        String str2 = "";
        for (int iStart = 0; matcher.find(iStart); iStart = matcher.start(1)) {
            str2 = " WHERE " + matcher.group(1);
        }
        int i = 0;
        for (int i2 = 0; i2 < str2.length(); i2++) {
            if (str2.charAt(i2) == '?') {
                i++;
            }
        }
        if (jSONArray != null) {
            jSONArray2 = new JSONArray();
            int length = jSONArray.length() - i;
            for (int i3 = length; i3 < jSONArray.length(); i3++) {
                jSONArray2.put(i3 - length, jSONArray.get(i3));
            }
        } else {
            jSONArray2 = null;
        }
        if (queryType == QueryType.update) {
            Matcher matcher2 = UPDATE_TABLE_NAME.matcher(str);
            if (matcher2.find()) {
                try {
                    SQLiteStatement sQLiteStatementCompileStatement = sQLiteDatabase.compileStatement("SELECT count(*) FROM " + matcher2.group(1) + str2);
                    if (jSONArray2 != null) {
                        bindArgsToStatement(sQLiteStatementCompileStatement, jSONArray2);
                    }
                    return (int) sQLiteStatementCompileStatement.simpleQueryForLong();
                } catch (Exception e) {
                    Log.e("SQLiteAndroidDatabase", "uncaught", e);
                }
            }
        } else {
            Matcher matcher3 = DELETE_TABLE_NAME.matcher(str);
            if (matcher3.find()) {
                try {
                    SQLiteStatement sQLiteStatementCompileStatement2 = sQLiteDatabase.compileStatement("SELECT count(*) FROM " + matcher3.group(1) + str2);
                    bindArgsToStatement(sQLiteStatementCompileStatement2, jSONArray2);
                    return (int) sQLiteStatementCompileStatement2.simpleQueryForLong();
                } catch (Exception e2) {
                    Log.e("SQLiteAndroidDatabase", "uncaught", e2);
                }
            }
        }
        return 0;
    }

    private void bindArgsToStatement(SQLiteStatement sQLiteStatement, JSONArray jSONArray) throws JSONException {
        for (int i = 0; i < jSONArray.length(); i++) {
            if ((jSONArray.get(i) instanceof Float) || (jSONArray.get(i) instanceof Double)) {
                sQLiteStatement.bindDouble(i + 1, jSONArray.getDouble(i));
            } else if (jSONArray.get(i) instanceof Number) {
                sQLiteStatement.bindLong(i + 1, jSONArray.getLong(i));
            } else if (jSONArray.isNull(i)) {
                sQLiteStatement.bindNull(i + 1);
            } else {
                sQLiteStatement.bindString(i + 1, jSONArray.getString(i));
            }
        }
    }

    /* JADX WARN: Code restructure failed: missing block: B:36:0x00af, code lost:
    
        r10 = move-exception;
     */
    /* JADX WARN: Code restructure failed: missing block: B:37:0x00b0, code lost:
    
        r10.printStackTrace();
     */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
    */
    private JSONObject executeSqlStatementQuery(SQLiteDatabase sQLiteDatabase, String str, JSONArray jSONArray) throws Exception {
        JSONObject jSONObject = new JSONObject();
        try {
            String[] strArr = new String[jSONArray.length()];
            for (int i = 0; i < jSONArray.length(); i++) {
                if (jSONArray.isNull(i)) {
                    strArr[i] = "";
                } else {
                    strArr[i] = jSONArray.getString(i);
                }
            }
            Cursor cursorRawQuery = sQLiteDatabase.rawQuery(str, strArr);
            if (cursorRawQuery != null && cursorRawQuery.moveToFirst()) {
                JSONArray jSONArray2 = new JSONArray();
                int columnCount = cursorRawQuery.getColumnCount();
                do {
                    JSONObject jSONObject2 = new JSONObject();
                    for (int i2 = 0; i2 < columnCount; i2++) {
                        try {
                            String columnName = cursorRawQuery.getColumnName(i2);
                            if (isPostHoneycomb) {
                                try {
                                    bindPostHoneycomb(jSONObject2, columnName, cursorRawQuery, i2);
                                } catch (Exception e) {
                                    Log.v("SQLiteAndroidDatabase.executeSqlStatementQuery", "INTERNAL PLUGIN ERROR: could not bindPostHoneycomb: " + e.getMessage());
                                    throw e;
                                }
                            } else {
                                Log.v("SQLiteAndroidDatabase.executeSqlStatementQuery", "INTERNAL PLUGIN ERROR: deprecated android.os.Build.VERSION not supported: " + Build.VERSION.SDK_INT);
                                throw new RuntimeException("INTERNAL PLUGIN ERROR: deprecated android.os.Build.VERSION not supported: " + Build.VERSION.SDK_INT);
                            }
                        } catch (JSONException e2) {
                            e2.printStackTrace();
                        }
                    }
                    jSONArray2.put(jSONObject2);
                } while (cursorRawQuery.moveToNext());
                jSONObject.put("rows", jSONArray2);
            }
            if (cursorRawQuery != null) {
                cursorRawQuery.close();
            }
            return jSONObject;
        } catch (Exception e3) {
            e3.printStackTrace();
            Log.v("executeSqlBatch", "SQLiteAndroidDatabase.executeSql[Batch](): Error=" + e3.getMessage());
            throw e3;
        }
    }

    private void bindPostHoneycomb(JSONObject jSONObject, String str, Cursor cursor, int i) throws JSONException {
        int type = cursor.getType(i);
        if (type == 0) {
            jSONObject.put(str, JSONObject.NULL);
            return;
        }
        if (type == 1) {
            jSONObject.put(str, cursor.getLong(i));
        } else if (type == 2) {
            jSONObject.put(str, cursor.getDouble(i));
        } else {
            jSONObject.put(str, cursor.getString(i));
        }
    }

    static QueryType getQueryType(String str) {
        Matcher matcher = FIRST_WORD.matcher(str);
        if (matcher.find()) {
            try {
                String strGroup = matcher.group(1);
                if (strGroup.length() == 0) {
                    throw new RuntimeException("query not found");
                }
                return QueryType.valueOf(strGroup.toLowerCase(Locale.ENGLISH));
            } catch (IllegalArgumentException unused) {
                return QueryType.other;
            }
        }
        throw new RuntimeException("query not found");
    }
}
