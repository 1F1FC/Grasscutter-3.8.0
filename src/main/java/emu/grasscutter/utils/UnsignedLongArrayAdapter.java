package emu.grasscutter.utils;

import com.google.gson.JsonParseException;
import com.google.gson.TypeAdapter;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonToken;
import com.google.gson.stream.JsonWriter;
import java.io.IOException;
import java.util.ArrayList;

/** Lossless JSON handling for uint64 resource hashes stored in Java long bit patterns. */
public final class UnsignedLongArrayAdapter extends TypeAdapter<long[]> {
    @Override
    public long[] read(JsonReader reader) throws IOException {
        if (reader.peek() == JsonToken.NULL) {
            reader.nextNull();
            return null;
        }
        var values = new ArrayList<Long>();
        reader.beginArray();
        while (reader.hasNext()) {
            String value = reader.nextString();
            try {
                values.add(value.startsWith("-") ? Long.parseLong(value) : Long.parseUnsignedLong(value));
            } catch (NumberFormatException exception) {
                throw new JsonParseException("Invalid uint64 resource hash: " + value, exception);
            }
        }
        reader.endArray();
        long[] result = new long[values.size()];
        for (int i = 0; i < result.length; i++) result[i] = values.get(i);
        return result;
    }

    @Override
    public void write(JsonWriter writer, long[] values) throws IOException {
        if (values == null) {
            writer.nullValue();
            return;
        }
        writer.beginArray();
        for (long value : values) writer.jsonValue(Long.toUnsignedString(value));
        writer.endArray();
    }
}
