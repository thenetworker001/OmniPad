import json
import logging
import math
import socket
import time
from dataclasses import dataclass

from evdev import UInput, ecodes, AbsInfo


# ============================================================
# Configuration
# ============================================================

HOST = "0.0.0.0"
PORT = 5005

PROTOCOL_VERSION = 1

# Release controller inputs when no valid gamepad state arrives.
PACKET_TIMEOUT = 0.5

# Release the client reservation when no valid client message arrives.
CLIENT_TIMEOUT = 8.0

# Maximum allowed UDP payload size.
MAX_UDP_PACKET_SIZE = 2048

# One extra byte lets us detect oversized incoming datagrams.
RECEIVE_BUFFER_SIZE = MAX_UDP_PACKET_SIZE + 1

# ============================================================
# Logging
# ============================================================

logging.basicConfig(
    level=logging.INFO,
    format="%(asctime)s [%(levelname)s] %(message)s",
    datefmt="%H:%M:%S"
)

logger = logging.getLogger("OmniPad")

class WarningRateLimiter:

    def __init__(self, interval=10.0):
        self.interval = interval
        self.last_logged = {}
        self.suppressed = {}

    def warning(self, category, message, *args):

        now = time.monotonic()
        last = self.last_logged.get(category)

        if last is None or now - last >= self.interval:

            suppressed_count = self.suppressed.pop(category, 0)

            self.last_logged[category] = now

            logger.warning(message, *args)

            if suppressed_count:
                logger.warning(
                    "Suppressed %d repeated '%s' warnings.",
                    suppressed_count,
                    category
                )

        else:
            self.suppressed[category] = (
                self.suppressed.get(category, 0) + 1
            )


warning_limiter = WarningRateLimiter(interval=10.0)


# ============================================================
# Button mappings
# ============================================================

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


STICK_AXES = {
    "lx": ecodes.ABS_X,
    "ly": ecodes.ABS_Y,
    "rx": ecodes.ABS_RX,
    "ry": ecodes.ABS_RY,
}

TRIGGER_AXES = {
    "lt": ecodes.ABS_Z,
    "rt": ecodes.ABS_RZ,
}

DPAD_AXES = {
    "x": ecodes.ABS_HAT0X,
    "y": ecodes.ABS_HAT0Y,
}


# ============================================================
# Client state
# ============================================================

@dataclass
class ServerState:
    active_client: tuple | None = None

    last_client_seen: float | None = None
    last_controller_packet: float | None = None

    controls_active: bool = False
    heartbeat_logged: bool = False


# ============================================================
# Virtual gamepad creation
# ============================================================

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

    gamepad = UInput.__new__(UInput)

    try:
        UInput.__init__(
            gamepad,
            capabilities,
            name="OmniPad Virtual Gamepad",
            vendor=0x1234,
            product=0x5678
        )

    except Exception:
    device = getattr(gamepad, "device", None)

    if device is not None:
        try:
            device.close()
        except Exception:
            logger.exception(
                "Failed to close partially initialized input device."
            )

    gamepad.device = None

    try:
        gamepad.close()
    except Exception:
        logger.exception(
            "Failed to close partially initialized virtual gamepad."
        )

    raise

    return gamepad


# ============================================================
# Protocol handling
# ============================================================

def reject_json_constant(value):
    raise ValueError(f"Invalid JSON constant: {value}")


def parse_message(data):

    message = json.loads(
        data.decode("utf-8"),
        parse_constant=reject_json_constant
    )

    if not isinstance(message, dict):
        raise ValueError("Message must be a JSON object")

    message_type = message.get("type")
    version = message.get("version")

    if not isinstance(message_type, str):
        raise ValueError("Missing or invalid message type")

    if (
        isinstance(version, bool)
        or not isinstance(version, int)
        or version != PROTOCOL_VERSION
    ):
        raise ValueError("Unsupported protocol version")

    return message_type, message.get("payload")


def send_message(server, address, message_type, payload=None):

    message = {
        "type": message_type,
        "version": PROTOCOL_VERSION,
        "payload": payload
    }

    data = json.dumps(
        message,
        separators=(",", ":"),
        allow_nan=False
    ).encode("utf-8")
    
    if len(data) > MAX_UDP_PACKET_SIZE:
        raise ValueError(
            f"UDP packet exceeds maximum size of "
            f"{MAX_UDP_PACKET_SIZE} bytes."
        )

    server.sendto(data, address)


def try_send_message(server, address, message_type, payload=None):

    try:
        send_message(server, address, message_type, payload)
        return True

    except OSError as error:
        logger.warning(
            "Could not send %s to %s: %s",
            message_type,
            address,
            error
        )
        return False


# ============================================================
# Value conversion and validation
# ============================================================

def stick_value(value):

    if isinstance(value, bool) or not isinstance(value, (int, float)):
        raise ValueError("Invalid stick value")

    try:
        if not math.isfinite(value):
            raise ValueError("Stick value must be finite")

    except OverflowError:
        raise ValueError("Stick value is too large")

    if not -1.0 <= value <= 1.0:
        raise ValueError("Stick value is outside the valid range")

    return round(value * 32767)


def trigger_value(value):

    if isinstance(value, bool) or not isinstance(value, (int, float)):
        raise ValueError("Invalid trigger value")

    try:
        if not math.isfinite(value):
            raise ValueError("Trigger value must be finite")

    except OverflowError:
        raise ValueError("Trigger value is too large")

    if not 0.0 <= value <= 1.0:
        raise ValueError("Trigger value is outside the valid range")

    return round(value * 255)


# ============================================================
# Controller state validation
# ============================================================

def parse_state(state):

    if not isinstance(state, dict):
        raise ValueError("Controller payload must be an object")

    buttons = state["buttons"]
    sticks = state["sticks"]
    triggers = state["triggers"]
    dpad = state["dpad"]

    if not all(
        isinstance(section, dict)
        for section in (buttons, sticks, triggers, dpad)
    ):
        raise ValueError("Invalid controller data structure")

    parsed_buttons = {}

    for name in BUTTON_MAP:
        value = buttons[name]

        if not isinstance(value, bool):
            raise ValueError(f"Invalid button: {name}")

        parsed_buttons[name] = int(value)

    parsed_sticks = {
        name: stick_value(sticks[name])
        for name in STICK_AXES
    }

    parsed_triggers = {
        name: trigger_value(triggers[name])
        for name in TRIGGER_AXES
    }

    parsed_dpad = {}

    for name in DPAD_AXES:
        value = dpad[name]

        if (
            isinstance(value, bool)
            or not isinstance(value, int)
            or value not in (-1, 0, 1)
        ):
            raise ValueError(f"Invalid D-pad {name.upper()}")

        parsed_dpad[name] = value

    return {
        "buttons": parsed_buttons,
        "sticks": parsed_sticks,
        "triggers": parsed_triggers,
        "dpad": parsed_dpad
    }


# ============================================================
# Apply controller state
# ============================================================

def apply_state(gamepad, state):

    for name, code in BUTTON_MAP.items():
        gamepad.write(
            ecodes.EV_KEY,
            code,
            state["buttons"][name]
        )

    for name, code in STICK_AXES.items():
        gamepad.write(
            ecodes.EV_ABS,
            code,
            state["sticks"][name]
        )

    for name, code in TRIGGER_AXES.items():
        gamepad.write(
            ecodes.EV_ABS,
            code,
            state["triggers"][name]
        )

    for name, code in DPAD_AXES.items():
        gamepad.write(
            ecodes.EV_ABS,
            code,
            state["dpad"][name]
        )

    gamepad.syn()


# ============================================================
# Release controller inputs
# ============================================================

def release_all(gamepad):

    for code in BUTTON_MAP.values():
        gamepad.write(ecodes.EV_KEY, code, 0)

    for code in (
        list(STICK_AXES.values())
        + list(TRIGGER_AXES.values())
        + list(DPAD_AXES.values())
    ):
        gamepad.write(ecodes.EV_ABS, code, 0)

    gamepad.syn()


def release_controller_inputs(gamepad, state):

    if not state.controls_active:
        return

    release_all(gamepad)

    state.controls_active = False
    state.last_controller_packet = None

    logger.info("Controller inputs released.")


# ============================================================
# Client lifecycle
# ============================================================

def clear_client(gamepad, state, reason):

    address = state.active_client

    if address is None:
        return

    # Always release inputs when the client leaves.
    release_all(gamepad)

    logger.info(
        "Client %s disconnected (%s).",
        address,
        reason
    )

    state.active_client = None
    state.last_client_seen = None
    state.last_controller_packet = None

    state.controls_active = False
    state.heartbeat_logged = False


def accept_client(server, address, state):

    is_new_client = state.active_client is None

    state.active_client = address
    state.last_client_seen = time.monotonic()

    if is_new_client:
        state.last_controller_packet = None
        state.controls_active = False
        state.heartbeat_logged = False

        logger.info("Client connected: %s", address)

    try_send_message(
        server,
        address,
        "HELLO_ACK"
    )


# ============================================================
# Timeout processing
# ============================================================

def check_timeouts(gamepad, state, now):

    # Check client timeout first.
    # This allows a new HELLO to be accepted immediately after
    # the old client's reservation has expired.

    if (
        state.active_client is not None
        and state.last_client_seen is not None
        and now - state.last_client_seen >= CLIENT_TIMEOUT
    ):
        clear_client(
            gamepad,
            state,
            "heartbeat timeout"
        )

        return

    # Release controls if gamepad packets stop arriving,
    # even if heartbeat messages are still arriving.

    if (
        state.controls_active
        and state.last_controller_packet is not None
        and now - state.last_controller_packet >= PACKET_TIMEOUT
    ):
        release_controller_inputs(gamepad, state)

        logger.warning(
            "Controller data timed out."
        )


# ============================================================
# Message processing
# ============================================================

def process_message(
    server,
    gamepad,
    state,
    address,
    message_type,
    payload
):

    # --------------------------------------------------------
    # HELLO
    # --------------------------------------------------------

    if message_type == "HELLO":

        if (
            state.active_client is not None
            and state.active_client != address
        ):
            warning_limiter.warning(
                "rejected_connection",
                "Rejected connection from %s: "
                "another client is active (%s).",
                address,
                state.active_client
            )
            return

        accept_client(server, address, state)
        return

    # All remaining messages require an established client.
    if address != state.active_client:
        return

    # --------------------------------------------------------
    # PING
    # --------------------------------------------------------

    if message_type == "PING":

        state.last_client_seen = time.monotonic()

        try_send_message(
            server,
            address,
            "PONG"
        )

        if not state.heartbeat_logged:
            logger.info("Client heartbeat established.")
            state.heartbeat_logged = True

        return

    # --------------------------------------------------------
    # GAMEPAD_STATE
    # --------------------------------------------------------

    if message_type == "GAMEPAD_STATE":

        try:
            parsed_state = parse_state(payload)

        except (ValueError, KeyError, TypeError, OverflowError) as error:

            warning_limiter.warning(
                "invalid_controller_state",
                "Invalid controller state from %s: %s",
                address,
                error
            )

            return

        try:
            apply_state(gamepad, parsed_state)

        except Exception:

            logger.exception(
                "Failed to apply controller state from %s.",
                address
            )

            # Avoid leaving partially applied inputs held.
            release_all(gamepad)

            state.controls_active = False
            state.last_controller_packet = None

            return

        now = time.monotonic()

        # Only a successfully validated and applied state
        # counts as client activity.

        state.last_client_seen = now
        state.last_controller_packet = now

        if not state.controls_active:
            logger.info("Controller data stream active.")

        state.controls_active = True

        return

    # --------------------------------------------------------
    # DISCONNECT
    # --------------------------------------------------------

    if message_type == "DISCONNECT":

        clear_client(
            gamepad,
            state,
            "client requested disconnect"
        )

        return

    # --------------------------------------------------------
    # Unknown message
    # --------------------------------------------------------

    warning_limiter.warning(
        "unknown_message_type",
        "Unknown message type from %s: %s",
        address,
        message_type
    )


# ============================================================
# Main server
# ============================================================

def main():

    gamepad = None
    server = None

    state = ServerState()

    try:

        gamepad = create_gamepad()

        server = socket.socket(
            socket.AF_INET,
            socket.SOCK_DGRAM
        )

        server.setsockopt(
            socket.SOL_SOCKET,
            socket.SO_REUSEADDR,
            1
        )

        server.bind((HOST, PORT))
        server.settimeout(PACKET_TIMEOUT)

        logger.info(
            "OmniPad server listening on %s:%s",
            HOST,
            PORT
        )

        while True:

            try:

                data, address = server.recvfrom(RECEIVE_BUFFER_SIZE)

            except socket.timeout:

                check_timeouts(
                    gamepad,
                    state,
                    time.monotonic()
                )

                continue

            # Check timeouts before processing every received
            # packet, not just when recvfrom() times out.
            now = time.monotonic()

            check_timeouts(
                gamepad,
                state,
                now
            )

            if len(data) > MAX_UDP_PACKET_SIZE:
                warning_limiter.warning(
                    "oversized_packet",
                    "Rejected oversized UDP packet from %s (%d bytes).",
                    address,
                    len(data)
                )
                continue

            # ------------------------------------------------
            # Parse protocol envelope
            # ------------------------------------------------

            try:

                message_type, payload = parse_message(data)

            except (
                ValueError,
                TypeError,
                UnicodeDecodeError
            ) as error:

                warning_limiter.warning(
                    "invalid_protocol_packet",
                    "Invalid protocol packet from %s: %s",
                    address,
                    error
                )

                continue

            # ------------------------------------------------
            # Process message
            # ------------------------------------------------

            process_message(
                server,
                gamepad,
                state,
                address,
                message_type,
                payload
            )

    except KeyboardInterrupt:

        logger.info("Stopping server...")

    except Exception:

        logger.exception("Fatal server error.")

    finally:

        # Release any client reservation and controller inputs.
        if gamepad is not None:

            try:

                if state.active_client is not None:
                    clear_client(
                        gamepad,
                        state,
                        "server shutting down"
                    )
                else:
                    release_all(gamepad)

            except Exception:

                logger.exception(
                    "Failed to release controller inputs."
                )

        # Close the UDP socket.
        if server is not None:

            try:
                server.close()

            except Exception:
                logger.exception("Failed to close UDP socket.")

        # Close the virtual gamepad.
        if gamepad is not None:

            try:
                gamepad.close()

            except Exception:
                logger.exception("Failed to close virtual gamepad.")

        logger.info("OmniPad server stopped.")


if __name__ == "__main__":
    main()
