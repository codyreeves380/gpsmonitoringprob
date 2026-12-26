package me.pushy.sdk.lib.jackson.databind.node;

import java.io.IOException;
import java.math.BigDecimal;
import java.math.BigInteger;
import me.pushy.sdk.lib.jackson.core.JsonGenerator;
import me.pushy.sdk.lib.jackson.core.JsonParser;
import me.pushy.sdk.lib.jackson.core.JsonToken;
import me.pushy.sdk.lib.jackson.databind.SerializerProvider;

/* JADX INFO: loaded from: classes2.dex */
public class DecimalNode extends NumericNode {
    protected final BigDecimal _value;
    public static final DecimalNode ZERO = new DecimalNode(BigDecimal.ZERO);
    private static final BigDecimal MIN_INTEGER = BigDecimal.valueOf(-2147483648L);
    private static final BigDecimal MAX_INTEGER = BigDecimal.valueOf(2147483647L);
    private static final BigDecimal MIN_LONG = BigDecimal.valueOf(Long.MIN_VALUE);
    private static final BigDecimal MAX_LONG = BigDecimal.valueOf(Long.MAX_VALUE);

    @Override // me.pushy.sdk.lib.jackson.databind.JsonNode
    public boolean isBigDecimal() {
        return true;
    }

    @Override // me.pushy.sdk.lib.jackson.databind.JsonNode
    public boolean isFloatingPointNumber() {
        return true;
    }

    public DecimalNode(BigDecimal bigDecimal) {
        this._value = bigDecimal;
    }

    public static DecimalNode valueOf(BigDecimal bigDecimal) {
        return new DecimalNode(bigDecimal);
    }

    @Override // me.pushy.sdk.lib.jackson.databind.node.ValueNode, me.pushy.sdk.lib.jackson.databind.node.BaseJsonNode, me.pushy.sdk.lib.jackson.core.TreeNode
    public JsonToken asToken() {
        return JsonToken.VALUE_NUMBER_FLOAT;
    }

    @Override // me.pushy.sdk.lib.jackson.databind.node.NumericNode, me.pushy.sdk.lib.jackson.databind.node.BaseJsonNode, me.pushy.sdk.lib.jackson.core.TreeNode
    public JsonParser.NumberType numberType() {
        return JsonParser.NumberType.BIG_DECIMAL;
    }

    @Override // me.pushy.sdk.lib.jackson.databind.node.NumericNode, me.pushy.sdk.lib.jackson.databind.JsonNode
    public boolean canConvertToInt() {
        return this._value.compareTo(MIN_INTEGER) >= 0 && this._value.compareTo(MAX_INTEGER) <= 0;
    }

    @Override // me.pushy.sdk.lib.jackson.databind.node.NumericNode, me.pushy.sdk.lib.jackson.databind.JsonNode
    public boolean canConvertToLong() {
        return this._value.compareTo(MIN_LONG) >= 0 && this._value.compareTo(MAX_LONG) <= 0;
    }

    @Override // me.pushy.sdk.lib.jackson.databind.node.NumericNode, me.pushy.sdk.lib.jackson.databind.JsonNode
    public Number numberValue() {
        return this._value;
    }

    @Override // me.pushy.sdk.lib.jackson.databind.JsonNode
    public short shortValue() {
        return this._value.shortValue();
    }

    @Override // me.pushy.sdk.lib.jackson.databind.node.NumericNode, me.pushy.sdk.lib.jackson.databind.JsonNode
    public int intValue() {
        return this._value.intValue();
    }

    @Override // me.pushy.sdk.lib.jackson.databind.node.NumericNode, me.pushy.sdk.lib.jackson.databind.JsonNode
    public long longValue() {
        return this._value.longValue();
    }

    @Override // me.pushy.sdk.lib.jackson.databind.node.NumericNode, me.pushy.sdk.lib.jackson.databind.JsonNode
    public BigInteger bigIntegerValue() {
        return this._value.toBigInteger();
    }

    @Override // me.pushy.sdk.lib.jackson.databind.JsonNode
    public float floatValue() {
        return this._value.floatValue();
    }

    @Override // me.pushy.sdk.lib.jackson.databind.node.NumericNode, me.pushy.sdk.lib.jackson.databind.JsonNode
    public double doubleValue() {
        return this._value.doubleValue();
    }

    @Override // me.pushy.sdk.lib.jackson.databind.node.NumericNode, me.pushy.sdk.lib.jackson.databind.JsonNode
    public BigDecimal decimalValue() {
        return this._value;
    }

    @Override // me.pushy.sdk.lib.jackson.databind.node.NumericNode, me.pushy.sdk.lib.jackson.databind.JsonNode
    public String asText() {
        return this._value.toString();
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
        return obj != null && (obj instanceof DecimalNode) && ((DecimalNode) obj)._value.compareTo(this._value) == 0;
    }

    @Override // me.pushy.sdk.lib.jackson.databind.node.BaseJsonNode
    public int hashCode() {
        return Double.valueOf(doubleValue()).hashCode();
    }
}
