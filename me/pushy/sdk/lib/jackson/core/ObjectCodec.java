package me.pushy.sdk.lib.jackson.core;

import java.io.IOException;
import java.util.Iterator;
import me.pushy.sdk.lib.jackson.core.type.ResolvedType;
import me.pushy.sdk.lib.jackson.core.type.TypeReference;

/* JADX INFO: loaded from: classes2.dex */
public abstract class ObjectCodec extends TreeCodec implements Versioned {
    @Override // me.pushy.sdk.lib.jackson.core.TreeCodec
    public abstract TreeNode createArrayNode();

    @Override // me.pushy.sdk.lib.jackson.core.TreeCodec
    public abstract TreeNode createObjectNode();

    @Override // me.pushy.sdk.lib.jackson.core.TreeCodec
    public abstract <T extends TreeNode> T readTree(JsonParser jsonParser) throws IOException;

    public abstract <T> T readValue(JsonParser jsonParser, Class<T> cls) throws IOException;

    public abstract <T> T readValue(JsonParser jsonParser, ResolvedType resolvedType) throws IOException;

    public abstract <T> T readValue(JsonParser jsonParser, TypeReference<?> typeReference) throws IOException;

    public abstract <T> Iterator<T> readValues(JsonParser jsonParser, Class<T> cls) throws IOException;

    public abstract <T> Iterator<T> readValues(JsonParser jsonParser, ResolvedType resolvedType) throws IOException;

    public abstract <T> Iterator<T> readValues(JsonParser jsonParser, TypeReference<?> typeReference) throws IOException;

    @Override // me.pushy.sdk.lib.jackson.core.TreeCodec
    public abstract JsonParser treeAsTokens(TreeNode treeNode);

    public abstract <T> T treeToValue(TreeNode treeNode, Class<T> cls) throws JsonProcessingException;

    @Override // me.pushy.sdk.lib.jackson.core.Versioned
    public abstract Version version();

    @Override // me.pushy.sdk.lib.jackson.core.TreeCodec
    public abstract void writeTree(JsonGenerator jsonGenerator, TreeNode treeNode) throws IOException;

    public abstract void writeValue(JsonGenerator jsonGenerator, Object obj) throws IOException;

    protected ObjectCodec() {
    }

    @Deprecated
    public JsonFactory getJsonFactory() {
        return getFactory();
    }

    public JsonFactory getFactory() {
        return getJsonFactory();
    }
}
