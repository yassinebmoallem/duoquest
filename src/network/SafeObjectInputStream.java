package network;

import game.Player;

import java.io.IOException;
import java.io.InputStream;
import java.io.InvalidClassException;
import java.io.ObjectInputStream;
import java.io.ObjectStreamClass;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

public class SafeObjectInputStream extends ObjectInputStream {

    private static final Set<String> ALLOWED = Collections.unmodifiableSet(new HashSet<>(Arrays.asList(
            Message.class.getName(),
            Message.Type.class.getName(),
            Message.Phase.class.getName(),
            Player.class.getName(),
            Player[].class.getName(),
            boolean[].class.getName(),
            Enum.class.getName()
    )));

    public SafeObjectInputStream(InputStream in) throws IOException {
        super(in);
    }

    @Override
    protected Class<?> resolveClass(ObjectStreamClass desc) throws IOException, ClassNotFoundException {
        if (!ALLOWED.contains(desc.getName())) {
            throw new InvalidClassException(desc.getName(), "class not allowed by the DuoQuest protocol");
        }
        return super.resolveClass(desc);
    }
}