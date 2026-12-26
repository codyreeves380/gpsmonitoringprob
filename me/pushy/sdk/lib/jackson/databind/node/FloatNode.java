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
public class FloatNode extends NumericNode {
    protected final float _value;

    @Override // me.pushy.sdk.lib.jackson.databind.JsonNode
    public boolean isFloat() {
        return true;
    }

    @Override // me.pushy.sdk.lib.jackson.databind.JsonNode
    public boolean isFloatingPointNumber() {
        return true;
    }

    public FloatNode(float f) {
        this._value = f;
    }

    public static FloatNode valueOf(float f) {
        return new FloatNode(f);
    }

    @Override // me.pushy.sdk.lib.jackson.databind.node.ValueNode, me.pushy.sdk.lib.jackson.databind.node.BaseJsonNode, me.pushy.sdk.lib.jackson.core.TreeNode
    public JsonToken asToken() {
        return JsonToken.VALUE_NUMBER_FLOAT;
    }

    @Override // me.pushy.sdk.lib.jackson.databind.node.NumericNode, me.pushy.sdk.lib.jackson.databind.node.BaseJsonNode, me.pushy.sdk.lib.jackson.core.TreeNode
    public JsonParser.NumberType numberType() {
        return JsonParser.NumberType.FLOAT;
    }

    @Override // me.pushy.sdk.lib.jackson.databind.node.NumericNode, me.pushy.sdk.lib.jackson.databind.JsonNode
    public boolean canConvertToInt() {
        float f = this._value;
        return f >= -2.1474836E9f && f <= 2.1474836E9f;
    }

    @Override // me.pushy.sdk.lib.jackson.databind.node.NumericNode, me.pushy.sdk.lib.jackson.databind.JsonNode
    public boolean canConvertToLong() {
        float f = this._value;
        return f >= -9.223372E18f && f <= 9.223372E18f;
    }

    @Override // me.pushy.sdk.lib.jackson.databind.node.NumericNode, me.pushy.sdk.lib.jackson.databind.JsonNode
    public Number numberValue() {
        return Float.valueOf(this._value);
    }

    @Override // me.pushy.sdk.lib.jackson.databind.JsonNode
    public short shortValue() {
        return (short) this._value;
    }

    @Override // me.pushy.sdk.lib.jackson.databind.node.NumericNode, me.pushy.sdk.lib.jackson.databind.JsonNode
    public int intValue() {
        return (int) this._value;
    }

    @Override // me.pushy.sdk.lib.jackson.databind.node.NumericNode, me.pushy.sdk.lib.jackson.databind.JsonNode
    public long longValue() {
        return (long) this._value;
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
        return decimalValue().toBigInteger();
    }

    @Override // me.pushy.sdk.lib.jackson.databind.node.NumericNode, me.pushy.sdk.lib.jackson.databind.JsonNode
    public String asText() {
        return NumberOutput.toString(this._value);
    }

    @Override // me.pushy.sdk.lib.jackson.databind.node.NumericNode
    public boolean isNaN() {
        return Float.isNaN(this._value) || Float.isInfinite(this._value);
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
        if (obj != null && (obj instanceof FloatNode)) {
            return Float.compare(this._value, ((FloatNode) obj)._value) == 0;
        }
        return false;
    }

    @Override // me.pushy.sdk.lib.jackson.databind.node.BaseJsonNode
    public int hashCode() {
        return Float.floatToIntBits(this._value);
    }
}
