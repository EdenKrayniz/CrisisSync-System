package common.protocol;

/**
 * The actions of the CrisisSync prototype. They travel inside the course MessageEnvelope
 * (braude-ocsf-plus): the answer to a request comes back with the same action and a
 * ResponseStatus (OK or CONFLICT).
 */
public enum MessageType {
    GET_ALL_EQUIPMENT,   // request  client -> server: answer OK with all the equipment
    UPDATE_EQUIPMENT,    // request  client -> server: answer OK with the updated item, or CONFLICT
    EQUIPMENT_UPDATED    // push     server -> all clients: this item changed, refresh your table
}
