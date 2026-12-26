package me.pushy.sdk.lib.jackson.databind.node;

import java.io.IOException;
import java.util.List;
import me.pushy.sdk.lib.jackson.core.JsonGenerator;
import me.pushy.sdk.lib.jackson.core.JsonPointer;
import me.pushy.sdk.lib.jackson.core.JsonToken;
import me.pushy.sdk.lib.jackson.databind.JsonNode;
import me.pushy.sdk.lib.jackson.databind.SerializerProvider;
import me.pushy.sdk.lib.jackson.databind.jsontype.TypeSerializer;

/* JADX INFO: loaded from: classes2.dex */
public abstract class ValueNode extends BaseJsonNode {
    @Override // me.pushy.sdk.lib.jackson.databind.node.BaseJsonNode, me.pushy.sdk.lib.jackson.core.TreeNode
    public abstract JsonToken asToken();

    @Override // me.pushy.sdk.lib.jackson.databind.JsonNode
    public <T extends JsonNode> T deepCopy() {
        return this;
    }

    @Override // me.pushy.sdk.lib.jackson.databind.JsonNode
    public final ObjectNode findParent(String str) {
        return null;
    }

    @Override // me.pushy.sdk.lib.jackson.databind.JsonNode
    public final List<JsonNode> findParents(String str, List<JsonNode> list) {
        return list;
    }

    @Override // me.pushy.sdk.lib.jackson.databind.JsonNode
    public final JsonNode findValue(String str) {
        return null;
    }

    @Override // me.pushy.sdk.lib.jackson.databind.JsonNode
    public final List<JsonNode> findValues(String str, List<JsonNode> list) {
        return list;
    }

    @Override // me.pushy.sdk.lib.jackson.databind.JsonNode
    public final List<String> findValuesAsText(String str, List<String> list) {
        return list;
    }

    @Override // me.pushy.sdk.lib.jackson.databind.JsonNode, me.pushy.sdk.lib.jackson.core.TreeNode
    public final JsonNode get(int i) {
        return null;
    }

    @Override // me.pushy.sdk.lib.jackson.databind.JsonNode, me.pushy.sdk.lib.jackson.core.TreeNode
    public final JsonNode get(String str) {
        return null;
    }

    @Override // me.pushy.sdk.lib.jackson.databind.JsonNode
    public final boolean has(int i) {
        return false;
    }

    @Override // me.pushy.sdk.lib.jackson.databind.JsonNode
    public final boolean has(String str) {
        return false;
    }

    @Override // me.pushy.sdk.lib.jackson.databind.JsonNode
    public final boolean hasNonNull(int i) {
        return false;
    }

    @Override // me.pushy.sdk.lib.jackson.databind.JsonNode
    public final boolean hasNonNull(String str) {
        return false;
    }

    protected ValueNode() {
    }

    @Override // me.pushy.sdk.lib.jackson.databind.JsonNode
    protected JsonNode _at(JsonPointer jsonPointer) {
        return MissingNode.getInstance();
    }

    @Override // me.pushy.sdk.lib.jackson.databind.node.BaseJsonNode, me.pushy.sdk.lib.jackson.databind.JsonSerializable
    public void serializeWithType(JsonGenerator jsonGenerator, SerializerProvider serializerProvider, TypeSerializer typeSerializer) throws IOException {
        typeSerializer.writeTypePrefixForScalar(this, jsonGenerator);
        serialize(jsonGenerator, serializerProvider);
        typeSerializer.writeTypeSuffixForScalar(this, jsonGenerator);
    }

    @Override // me.pushy.sdk.lib.jackson.databind.JsonNode
    public String toString() {
        return asText();
    }

    @Override // me.pushy.sdk.lib.jackson.databind.JsonNode, me.pushy.sdk.lib.jackson.core.TreeNode
    public final JsonNode path(int i) {
        return MissingNode.getInstance();
    }

    @Override // me.pushy.sdk.lib.jackson.databind.JsonNode, me.pushy.sdk.lib.jackson.core.TreeNode
    public final JsonNode path(String str) {
        return MissingNode.getInstance();
    }
}
