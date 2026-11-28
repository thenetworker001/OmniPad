import socket
import json
import time
import logging
import math

from evdev import UInput, ecodes, AbsInfo


# -----------------------------
# Configuration
# -----------------------------

HOST = "0.0.0.0"
PORT = 5005

PROTOCOL_VERSION = 1

# Release controller inputs if no gamepad state arrives.
PACKET_TIMEOUT = 0.5

# Consider the Android client disconnected if no valid
# message (PING or GAMEPAD_STATE) arrives within this time.
CLIENT_TIMEOUT = 8.0

BUFFER_SIZE = 2048


# -----------------------------
# Logging
# -----------------------------

logging.basicConfig(
    level=logging.INFO,
    format="%(asctime)s [%(levelname)s] %(message)s",
    datefmt="%H:%M:%S"
)

logger = logging.getLogger("OmniPad")


# -----------------------------
# Button mappings
# -----------------------------

BUTTON_MAP = {
    "a": ecodes.BTN_SOUTH,
    "b": ecodes.BTN_EAST,
    "x": ecodes.BTN_WEST,
    "y": ecodes.BTN_NORTH,

    "lb": ecodes.BTN_TL,
    "rb": ecodes.BTN_TR,

    "ls": ecodes.BTN_THUMBL,
    "rs": ecodes.BTN_THUMBR,

    "start": ecodes.BTN_START,
    "select": ecodes.BTN_SELECT,
    "guide": ecodes.BTN_MODE,
}


# -----------------------------
# Virtual gamepad creation
# -----------------------------

def create_gamepad():

    capabilities = {
        ecodes.EV_KEY: list(BUTTON_MAP.values()),

        ecodes.EV_ABS: [
            (ecodes.ABS_X, AbsInfo(0, -32768, 32767, 0, 0, 0)),
            (ecodes.ABS_Y, AbsInfo(0, -32768, 32767, 0, 0, 0)),

            (ecodes.ABS_RX, AbsInfo(0, -32768, 32767, 0, 0, 0)),
            (ecodes.ABS_RY, AbsInfo(0, -32768, 32767, 0, 0, 0)),

            (ecodes.ABS_Z, AbsInfo(0, 0, 255, 0, 0, 0)),
            (ecodes.ABS_RZ, AbsInfo(0, 0, 255, 0, 0, 0)),

            (ecodes.ABS_HAT0X, AbsInfo(0, -1, 1, 0, 0, 0)),
            (ecodes.ABS_HAT0Y, AbsInfo(0, -1, 1, 0, 0, 0)),
        ]
    }

    gamepad = UInput(
        capabilities,
        name="OmniPad Virtual Gamepad",
        vendor=0x1234,
        product=0x5678
    )

    logger.info("Virtual gamepad created.")

    return gamepad


# -----------------------------
# Protocol messages
# -----------------------------

def send_message(server, address, message_type, payload=None):

    message = {
        "type": message_type,
        "version": PROTOCOL_VERSION,
        "payload": payload
    }

    data = json.dumps(message).encode("utf-8")

    server.sendto(data, address)


# -----------------------------
# Convert normalized values
# -----------------------------

def stick_value(value):

    if (
        isinstance(value, bool)
        or not isinstance(value, (int, float))
        or not math.isfinite(value)
        or not -1.0 <= value <= 1.0
    ):
        raise ValueError("Invalid stick value")

    return round(value * 32767)


def trigger_value(value):

    if (
        isinstance(value, bool)
        or not isinstance(value, (int, float))
        or not math.isfinite(value)
        or not 0.0 <= value <= 1.0
    ):
        raise ValueError("Invalid trigger value")

    return round(value * 255)


# -----------------------------
# Validate controller state
# -----------------------------

def parse_state(state):

    if not isinstance(state, dict):
        raise ValueError("Controller payload must be an object")

    buttons = state["buttons"]
    sticks = state["sticks"]
    triggers = state["triggers"]
    dpad = state["dpad"]

    if not all(isinstance(section, dict) for section in (
        buttons, sticks, triggers, dpad
    )):
        raise ValueError("Invalid controller data structure")

    for name in BUTTON_MAP:
        if not isinstance(buttons[name], bool):
            raise ValueError(f"Invalid button: {name}")

    for name in ["lx", "ly", "rx", "ry"]:
        stick_value(sticks[name])

    for name in ["lt", "rt"]:
        trigger_value(triggers[name])

    for name in ["x", "y"]:
        value = dpad[name]

        if (
            isinstance(value, bool)
            or not isinstance(value, int)
            or value not in (-1, 0, 1)
        ):
            raise ValueError(f"Invalid D-pad {name.upper()}")

    return state


# -----------------------------
# Apply state to virtual pad
# -----------------------------

def apply_state(gamepad, state):

    buttons = state["buttons"]
    sticks = state["sticks"]
    triggers = state["triggers"]
    dpad = state["dpad"]

    for name, code in BUTTON_MAP.items():
        gamepad.write(
            ecodes.EV_KEY,
            code,
            int(buttons[name])
        )

    gamepad.write(
        ecodes.EV_ABS,
        ecodes.ABS_X,
        stick_value(sticks["lx"])
    )

    gamepad.write(
        ecodes.EV_ABS,
        ecodes.ABS_Y,
        stick_value(sticks["ly"])
    )

    gamepad.write(
        ecodes.EV_ABS,
        ecodes.ABS_RX,
        stick_value(sticks["rx"])
    )

    gamepad.write(
        ecodes.EV_ABS,
        ecodes.ABS_RY,
        stick_value(sticks["ry"])
    )

    gamepad.write(
        ecodes.EV_ABS,
        ecodes.ABS_Z,
        trigger_value(triggers["lt"])
    )

    gamepad.write(
        ecodes.EV_ABS,
        ecodes.ABS_RZ,
        trigger_value(triggers["rt"])
    )

    gamepad.write(
        ecodes.EV_ABS,
        ecodes.ABS_HAT0X,
        dpad["x"]
    )

    gamepad.write(
        ecodes.EV_ABS,
        ecodes.ABS_HAT0Y,
        dpad["y"]
    )

    gamepad.syn()


# -----------------------------
# Release everything
# -----------------------------

def release_all(gamepad):

    for code in BUTTON_MAP.values():
        gamepad.write(ecodes.EV_KEY, code, 0)

    for axis in [
        ecodes.ABS_X,
        ecodes.ABS_Y,
        ecodes.ABS_RX,
        ecodes.ABS_RY,
        ecodes.ABS_Z,
        ecodes.ABS_RZ,
        ecodes.ABS_HAT0X,
        ecodes.ABS_HAT0Y
    ]:
        gamepad.write(ecodes.EV_ABS, axis, 0)

    gamepad.syn()


# -----------------------------
# Main server
# -----------------------------

def main():

    gamepad = create_gamepad()

    server = socket.socket(
        socket.AF_INET,
        socket.SOCK_DGRAM
    )

    server.bind((HOST, PORT))
    server.settimeout(PACKET_TIMEOUT)

    logger.info("OmniPad server listening on %s:%s", HOST, PORT)

    active_client = None

    last_client_seen = None
    last_controller_packet = None

    controls_active = False
    heartbeat_logged = False

    try:

        while True:

            try:

                data, address = server.recvfrom(BUFFER_SIZE)

            except socket.timeout:

                now = time.monotonic()

                # Controller packet timeout.
                if (
                    controls_active
                    and last_controller_packet is not None
                    and now - last_controller_packet >= PACKET_TIMEOUT
                ):
                    release_all(gamepad)

                    controls_active = False

                    logger.warning(
                        "Controller data timed out. Inputs released."
                    )

                # Client connection timeout.
                if (
                    active_client is not None
                    and last_client_seen is not None
                    and now - last_client_seen >= CLIENT_TIMEOUT
                ):
                    if controls_active:
                        release_all(gamepad)

                    logger.warning(
                        "Client %s disconnected (heartbeat timeout).",
                        active_client
                    )

                    active_client = None
                    last_client_seen = None
                    last_controller_packet = None
                    controls_active = False
                    heartbeat_logged = False

                continue

            # Parse protocol envelope.
            try:

                message = json.loads(data.decode("utf-8"))

                if not isinstance(message, dict):
                    raise ValueError("Message must be a JSON object")

                message_type = message.get("type")
                version = message.get("version")

                if (
                    isinstance(version, bool)
                    or version != PROTOCOL_VERSION
                ):
                    raise ValueError("Unsupported protocol version")

            except (
                ValueError,
                TypeError,
                UnicodeDecodeError
            ) as error:

                logger.warning(
                    "Invalid protocol packet from %s: %s",
                    address,
                    error
                )

                continue

            # -----------------------------
            # HELLO
            # -----------------------------

            if message_type == "HELLO":

                # Allow only one active client.
                if (
                    active_client is not None
                    and active_client != address
                ):
                    logger.warning(
                        "Rejected connection from %s: another client is active.",
                        address
                    )
                    continue

                is_new_client = active_client is None

                active_client = address
                last_client_seen = time.monotonic()

                send_message(
                    server,
                    address,
                    "HELLO_ACK"
                )

                if is_new_client:
                    logger.info("Client connected: %s", address)

                continue

            # -----------------------------
            # Other messages require
            # an established client.
            # -----------------------------

            if address != active_client:
                continue

            last_client_seen = time.monotonic()

            # -----------------------------
            # PING
            # -----------------------------

            if message_type == "PING":

                send_message(
                    server,
                    address,
                    "PONG"
                )

                if not heartbeat_logged:
                    logger.info("Client heartbeat established.")
                    heartbeat_logged = True

                continue

            # -----------------------------
            # GAMEPAD_STATE
            # -----------------------------

            if message_type == "GAMEPAD_STATE":

                try:

                    payload = message.get("payload")

                    state = parse_state(payload)

                    apply_state(gamepad, state)

                    last_controller_packet = time.monotonic()

                    if not controls_active:
                        logger.info("Controller data stream active.")

                    controls_active = True

                except (
                    ValueError,
                    KeyError,
                    TypeError
                ) as error:

                    logger.warning(
                        "Invalid controller state from %s: %s",
                        address,
                        error
                    )

                continue

            logger.warning(
                "Unknown message type from %s: %s",
                address,
                message_type
            )

    except KeyboardInterrupt:

        logger.info("Stopping server...")

    finally:

        release_all(gamepad)

        server.close()
        gamepad.close()

        logger.info("Virtual gamepad released.")
        logger.info("OmniPad server stopped.")


if __name__ == "__main__":
    main()
