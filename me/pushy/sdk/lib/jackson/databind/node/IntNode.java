package me.pushy.sdk.lib.jackson.databind.node;

import java.io.IOException;
import java.math.BigDecimal;
import java.math.BigInteger;
import me.pushy.sdk.lib.jackson.core.JsonGenerator;
import me.pushy.sdk.lib.jackson.core.JsonParser;
import me.pushy.sdk.lib.jackson.core.JsonToken;
import me.pushy.sdk.lib.jackson.core.io.NumberOutput;
import me.pushy.sdk.lib.jackson.databind.SerializerProvider;

/* JADX INFO: loaded from: classes2.dex */
public class IntNode extends NumericNode {
    private static final IntNode[] CANONICALS = new IntNode[12];
    static final int MAX_CANONICAL = 10;
    static final int MIN_CANONICAL = -1;
    protected final int _value;

    @Override // me.pushy.sdk.lib.jackson.databind.node.NumericNode, me.pushy.sdk.lib.jackson.databind.JsonNode
    public boolean canConvertToInt() {
        return true;
    }

    @Override // me.pushy.sdk.lib.jackson.databind.node.NumericNode, me.pushy.sdk.lib.jackson.databind.JsonNode
    public boolean canConvertToLong() {
        return true;
    }

    @Override // me.pushy.sdk.lib.jackson.databind.JsonNode
    public boolean isInt() {
        return true;
    }

    @Override // me.pushy.sdk.lib.jackson.databind.JsonNode
    public boolean isIntegralNumber() {
        return true;
    }

    static {
        for (int i = 0; i < 12; i++) {
            CANONICALS[i] = new IntNode(i - 1);
        }
    }

    public IntNode(int i) {
        this._value = i;
    }

    public static IntNode valueOf(int i) {
        if (i > 10 || i < -1) {
            return new IntNode(i);
        }
        return CANONICALS[i - (-1)];
    }

    @Override // me.pushy.sdk.lib.jackson.databind.node.ValueNode, me.pushy.sdk.lib.jackson.databind.node.BaseJsonNode, me.pushy.sdk.lib.jackson.core.TreeNode
    public JsonToken asToken() {
        return JsonToken.VALUE_NUMBER_INT;
    }

    @Override // me.pushy.sdk.lib.jackson.databind.node.NumericNode, me.pushy.sdk.lib.jackson.databind.node.BaseJsonNode, me.pushy.sdk.lib.jackson.core.TreeNode
    public JsonParser.NumberType numberType() {
        return JsonParser.NumberType.INT;
    }

    @Override // me.pushy.sdk.lib.jackson.databind.node.NumericNode, me.pushy.sdk.lib.jackson.databind.JsonNode
    public Number numberValue() {
        return Integer.valueOf(this._value);
    }

    @Override // me.pushy.sdk.lib.jackson.databind.JsonNode
    public short shortValue() {
        return (short) this._value;
    }

    @Override // me.pushy.sdk.lib.jackson.databind.node.NumericNode, me.pushy.sdk.lib.jackson.databind.JsonNode
    public int intValue() {
        return this._value;
    }

    @Override // me.pushy.sdk.lib.jackson.databind.node.NumericNode, me.pushy.sdk.lib.jackson.databind.JsonNode
    public long longValue() {
        return this._value;
    }

    @Override // me.pushy.sdk.lib.jackson.databind.JsonNode
    public float floatValue() {
        return this._value;
    }

    @Override // me.pushy.sdk.lib.jackson.databind.node.NumericNode, me.pushy.sdk.lib.jackson.databind.JsonNode
    public double doubleValue() {
        return this._value;
    }

    @Override // me.pushy.sdk.lib.jackson.databind.node.NumericNode, me.pushy.sdk.lib.jackson.databind.JsonNode
    public BigDecimal decimalValue() {
        return BigDecimal.valueOf(this._value);
    }

    @Override // me.pushy.sdk.lib.jackson.databind.node.NumericNode, me.pushy.sdk.lib.jackson.databind.JsonNode
    public BigInteger bigIntegerValue() {
        return BigInteger.valueOf(this._value);
    }

    @Override // me.pushy.sdk.lib.jackson.databind.node.NumericNode, me.pushy.sdk.lib.jackson.databind.JsonNode
    public String asText() {
        return NumberOutput.toString(this._value);
    }

    @Override // me.pushy.sdk.lib.jackson.databind.JsonNode
    public boolean asBoolean(boolean z) {
        return this._value != 0;
    }

    @Override // me.pushy.sdk.lib.jackson.databind.node.BaseJsonNode, me.pushy.sdk.lib.jackson.databind.JsonSerializable
    public final void serialize(JsonGenerator jsonGenerator, SerializerProvider serializerProvider) throws IOException {
        jsonGenerator.writeNumber(this._value);
    }

    @Override // me.pushy.sdk.lib.jackson.databind.JsonNode
    public boolean equals(Object obj) {
        if (obj == this) {
            return true;
        }
        return obj != null && (obj instanceof IntNode) && ((IntNode) obj)._value == this._value;
    }

    @Override // me.pushy.sdk.lib.jackson.databind.node.BaseJsonNode
    public int hashCode() {
        return this._value;
    }
}
