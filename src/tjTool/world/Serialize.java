package tjTool.world;

import arc.func.Cons;
import arc.util.io.Reads;
import arc.util.io.Writes;

import java.io.*;

import static tjTool.world.LazyGetter.*;

public interface Serialize {
    void serialize(Writes write);
    void deserialize(Reads read);

    default byte[] ser() {
        return apply(new ByteArrayOutputStream(), it -> {
            var write = new Writes(new DataOutputStream(it));
            serialize(write);
        }).toByteArray();
    }

    default void parseConfig(byte[] bytes) {
        parseBytes(bytes, this::deserialize);
    }

    static void parseBytes(byte[] bytes, Cons<Reads> apply) {
        var read = new Reads(new DataInputStream(new ByteArrayInputStream(bytes)));
        apply.get(read);
    }
}
