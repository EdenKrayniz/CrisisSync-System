package common.protocol;

import java.io.Serializable;

/**
 * One message between the client and the server: what it is (type) and what it carries (payload).
 * Serializable so that OCSF can send it over the network.
 */
public class Message implements Serializable {

    private static final long serialVersionUID = 1L;

    private final MessageType type;
    private final Serializable payload;

    public Message(MessageType type, Serializable payload) {
        this.type = type;
        this.payload = payload;
    }

    public MessageType getType() { return type; }
    public Serializable getPayload() { return payload; }

    @Override
    public String toString() {
        return "Message{" + type + ", " + payload + "}";
    }
}