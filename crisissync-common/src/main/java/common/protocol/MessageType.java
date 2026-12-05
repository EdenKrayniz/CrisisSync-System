package common.protocol;

/**
 * The types of messages exchanged between the client and the server.
 */
public enum MessageType {
    GET_ALL_EQUIPMENT,   // client → server: send me all the equipment
    EQUIPMENT_LIST,      // server → client: here is all the equipment
    UPDATE_EQUIPMENT,    // client → server: update this item (with the version I saw)
    UPDATE_OK,           // server → client: your update succeeded
    CONFLICT,            // server → client: someone updated it before you
    EQUIPMENT_UPDATED    // server → ALL clients: this item changed, refresh your table
}