package com.app.hushly.config

/**
 * Application-wide timing configuration.
 */
object Config {
    /** Minimum allowed child limit in minutes. */
    const val MIN_CHILD_LIMIT_MINUTES = 1

    /** Default child limit in minutes. */
    const val DEFAULT_CHILD_LIMIT_MINUTES = 5

    /** Default cooldown in minutes. */
    const val DEFAULT_COOLDOWN_MINUTES = 10

    /** Number of milliseconds in one minute. */
    const val MILLIS_PER_MINUTE = 60_000L

    /** Highest value of a grayscale pixel. The lowest is 0. */
    const val MAX_PIXEL_VALUE = 255

    /** Number of neighbours around a pixel, and so the number of bits in an LBP code. */
    const val LBP_NEIGHBOUR_COUNT = 8

    /** Number of distinct LBP codes: 2 to the power of [LBP_NEIGHBOUR_COUNT]. */
    const val LBP_CODE_COUNT = 256

    /** Number of histogram bins: 58 uniform patterns plus one shared bin for the rest. */
    const val LBP_BIN_COUNT = 59

    /** Bin shared by all non-uniform codes. It is the last bin. */
    const val LBP_NON_UNIFORM_BIN = LBP_BIN_COUNT - 1

    /** A code is uniform when its bits, read in a circle, switch 0/1 at most this often. */
    const val MAX_UNIFORM_TRANSITIONS = 2

    /** Pixels skipped on every image edge, because they lack 8 neighbours. */
    const val LBP_BORDER = 1

    /** Smallest image side that still has one pixel with 8 neighbours. */
    const val LBP_MIN_IMAGE_SIDE = 2 * LBP_BORDER + 1

    /** The face is split into this many cells per side (a square grid). */
    const val GRID_CELLS_PER_SIDE = 8

    /** Total number of grid cells. */
    const val GRID_CELL_COUNT = GRID_CELLS_PER_SIDE * GRID_CELLS_PER_SIDE

    /** Length of the face description: one histogram per cell. */
    const val FEATURE_VECTOR_SIZE = GRID_CELL_COUNT * LBP_BIN_COUNT

    /** Child frames in a row that must agree before the child is confirmed. */
    const val REQUIRED_MATCHING_FRAMES = 5

    /** The limit is the leave-one-out distance at [THRESHOLD_PERCENTILE] times this. */
    const val THRESHOLD_HEADROOM_RATIO = 1.1f

    /** Fewest samples per person that leave-one-out testing can work with. */
    const val MIN_CALIBRATION_SAMPLES = 2

    /** Width and height, in pixels, of the normalised face handed to feature extraction. */
    const val FACE_SIZE = 128

    /** Number of grayscale levels: every value from 0 to [MAX_PIXEL_VALUE]. */
    const val PIXEL_LEVEL_COUNT = MAX_PIXEL_VALUE + 1

    /** Distance from a pixel's top-left corner to its centre, in pixels. */
    const val PIXEL_CENTER_OFFSET = 0.5f

    /**
     * Gamma exponent. Below 1 brightens dark areas, above 1 darkens them.
     * A starting guess, to be tuned on real faces.
     */
    const val GAMMA_VALUE = 0.5f

    /** Longest time, in minutes, the camera stays on for one check before giving up. */
    const val VERIFY_WINDOW_MINUTES = 2

    /** Lowest cooldown a parent can set, in minutes. 0 means no waiting. */
    const val MIN_COOLDOWN_MINUTES = 0

    /** AES key length in bits. */
    const val AES_KEY_BITS = 256

    /** Length in bits of the GCM authentication tag. */
    const val GCM_TAG_BITS = 128

    /** Length in bytes of the GCM initialisation vector. */
    const val GCM_IV_BYTES = 12

    /** Number of bits in a byte, used to convert the tag length. */
    const val BITS_PER_BYTE = 8

    /** First byte of every sealed blob, so the format can change later. */
    const val SEALED_FORMAT_VERSION: Byte = 1

    /** Most templates stored per person. Stops corrupt data from asking for huge lists. */
    const val MAX_STORED_TEMPLATES_PER_PERSON = 50

    /** Name of the Android Keystore provider. */
    const val KEYSTORE_PROVIDER = "AndroidKeyStore"

    /** Alias of the key that protects all stored data. */
    const val KEYSTORE_KEY_ALIAS = "hushly_storage_key"

    /** Name of the AES-GCM cipher transformation. */
    const val AES_GCM_TRANSFORMATION = "AES/GCM/NoPadding"

    /** File name of the encrypted face templates. */
    const val TEMPLATES_FILE_NAME = "templates.bin"

    /** Digits in a new parent PIN. */
    const val PIN_LENGTH = 4

    /** Most digits of a PIN made by an earlier version, still accepted to unlock once. */
    const val MAX_OLD_PIN_LENGTH = 12

    /** Length in bytes of the random salt mixed into every PIN hash. */
    const val PIN_SALT_BYTES = 16

    /** Length in bits of the PIN hash. */
    const val PIN_HASH_BITS = 256

    /** Length in bytes of the PIN hash. */
    const val PIN_HASH_BYTES = PIN_HASH_BITS / BITS_PER_BYTE

    /** Rounds of PBKDF2. A starting guess: tune on a real phone for about a quarter of a second. */
    const val PIN_ITERATIONS = 100_000

    /** Name of the PIN hashing algorithm. */
    const val PIN_HASH_ALGORITHM = "PBKDF2WithHmacSHA256"

    /** File name of the encrypted PIN record. */
    const val PIN_FILE_NAME = "pin.bin"

    /** First number of every serialised PIN record, so the format can change later. */
    const val PIN_RECORD_FORMAT_VERSION = 1

    /** Wrong PINs in a row that are allowed before the first lockout. */
    const val LOCKOUT_FREE_ATTEMPTS = 5

    /** Length of the first lockout, in minutes. Each further wrong PIN doubles it. */
    const val LOCKOUT_BASE_MINUTES = 1

    /** Longest lockout, in minutes. Short, so a child cannot block the parent for long. */
    const val LOCKOUT_MAX_MINUTES = 15

    /** Doubling stops after this many steps, far more than the cap needs. */
    const val LOCKOUT_MAX_DOUBLINGS = 10

    /** File name of the encrypted parent settings. */
    const val SETTINGS_FILE_NAME = "settings.bin"

    /** First number of the serialised settings, so the format can change later. */
    const val SETTINGS_FORMAT_VERSION = 1

    /** File name of the encrypted saved monitor state. */
    const val MONITOR_STATE_FILE_NAME = "monitor_state.bin"

    /** First number of the serialised monitor state, so the format can change later. */
    const val MONITOR_STATE_FORMAT_VERSION = 1

    /** Camera images the reader may hold at once. Each one is closed as soon as it is read. */
    const val CAMERA_MAX_IMAGES = 2

    /** Name of the thread that runs all camera work. */
    const val CAMERA_THREAD_NAME = "hushly-camera"

    /** How many recent face-detection results are kept to pair with images. */
    const val FACE_RESULT_HISTORY = 8

    /** Clockwise rotation of 90 degrees. */
    const val QUARTER_TURN_DEGREES = 90



    /** Largest gap, in nanoseconds, between an image and the face result paired with it. */
    const val FACE_RESULT_MAX_GAP_NANOS = 200_000_000L

    /** Requested camera frame width in pixels. */
    const val FRAME_WIDTH = 640

    /** Requested camera frame height in pixels. */
    const val FRAME_HEIGHT = 480

    /** Minimum interval in milliseconds between delivered camera frames. */
    const val CAMERA_THROTTLE_MILLIS = 1_000L

    /** Lowest score, from 1 to 100, at which a face reported by the phone is trusted. */
    const val MIN_HARDWARE_FACE_SCORE = 50

    /** Smallest face width, as a share of the upright image width. Smaller faces are ignored. */
    const val MIN_FACE_WIDTH_RATIO = 0.2f

    /** Largest relative difference between two image shapes that still counts as the same. */
    const val MAX_ASPECT_RATIO_DIFFERENCE = 0.02f

    /** Eyes closer together than this share of the face width are not trusted. */
    const val MIN_EYE_DISTANCE_RATIO = 0.2f

    /** Lowest confidence, from 0 to 1, at which a face found by the platform detector counts. */
    const val MIN_PLATFORM_CONFIDENCE = 0.4f

    /** A face box is this many times as wide as the distance between the eyes. */
    const val EYE_DISTANCE_TO_FACE_WIDTH = 2.5f

    /** The eye line sits this share of the way down a face box, measured from the top. */
    const val EYE_LINE_POSITION = 0.4f

    /** One half, used to find centres and middles. */
    const val HALF = 0.5f

    /** Most faces handled in one frame. The largest are kept. */
    const val MAX_DETECTED_FACES = 4

    /** Most faces the platform detector searches for. */
    const val PLATFORM_MAX_FACES = MAX_DETECTED_FACES

    /** The ARGB colour of opaque black. Gray pixels are built by adding their value to it. */
    const val OPAQUE_BLACK_ARGB = 0xFF000000.toInt()

    /** One quarter of a full turn, in degrees. */

    /** Half of a full turn, in degrees. */
    const val HALF_TURN_DEGREES = 2 * QUARTER_TURN_DEGREES

    /** Three quarters of a full turn, in degrees. */
    const val THREE_QUARTER_TURN_DEGREES = 3 * QUARTER_TURN_DEGREES

    /** A full turn, in degrees. */
    const val FULL_TURN_DEGREES = 4 * QUARTER_TURN_DEGREES

    /** Shortest time between two processed camera frames, in milliseconds (about 1 per second). */
    const val FRAME_INTERVAL_MILLIS = 1_000L

    /** Most templates stored for the child. Stops corrupt data from asking for huge lists. */
    const val MAX_STORED_TEMPLATES = 50

    /** First number of the serialised template set. Version 2 holds only the child's samples. */
    const val TEMPLATE_FORMAT_VERSION = 2

    /** Faces whose mean brightness (0 to 255) is below this are too dark. A guess to tune. */
    const val MIN_FACE_BRIGHTNESS = 50f

    /** Faces whose mean brightness (0 to 255) is above this are too bright. A guess to tune. */
    const val MAX_FACE_BRIGHTNESS = 210f

    /** Lowest standard deviation of face pixels (gray levels). Below it the face is too flat. */
    const val MIN_FACE_CONTRAST = 25f

    /** Most face samples kept for one child. */
    const val ENROLLMENT_SAMPLE_COUNT = 15

    /** Id of the notification channel of the monitoring service. */
    const val NOTIFICATION_CHANNEL_ID = "monitoring"

    /** Id of the notification of the monitoring service. Must not be zero. */
    const val NOTIFICATION_ID = 1

    /** Share of the screen's width and height that counts as a corner for the gesture. */
    const val GESTURE_CORNER_RATIO = 0.25f

    /** Time allowed for the whole dismiss gesture, in milliseconds. */
    const val GESTURE_WINDOW_MILLIS = 5_000L

    /** Time the broken screen stays away for an emergency call, in milliseconds. */
    const val EMERGENCY_RETURN_MILLIS = 60_000L

    /** Number filled into the dialer by the emergency button. */
    const val EMERGENCY_NUMBER = "112"

    /** Variations of each broken screen style. */
    const val VARIANTS_PER_STYLE = 4

    /** Time the damage takes to spread, in milliseconds. */
    const val BREAK_GROWTH_MILLIS = 800L

    /** Length of the vibration when the screen breaks, in milliseconds. */
    const val VIBRATION_MILLIS = 350L

    /** File name of the encrypted list of children. */
    const val CHILDREN_FILE_NAME = "children-sface.bin"

    /** Most children that can be enrolled. */
    const val MAX_CHILDREN = 6

    /** Longest name of a child, in characters. */
    const val MAX_CHILD_NAME_LENGTH = 30

    /** Notification channel of the reminder shown after a restart. */
    const val RESUME_CHANNEL_ID = "resume"

    /** Id of the reminder notification. */
    const val RESUME_NOTIFICATION_ID = 2

    /** Width in pixels of each stored enrollment picture. */
    const val PICTURE_WIDTH = 240

    /** JPEG quality, 0 to 100, of each stored enrollment picture. */
    const val PICTURE_QUALITY = 80

    /** Which leave-one-out distance sets the limit, from 0 (smallest) to 1 (largest). */
    const val THRESHOLD_PERCENTILE = 0.75f

    /** Scan frames less sharp than this are refused. A guess to tune with the test screen. */
    const val MIN_SCAN_SHARPNESS = 3f

    /** Smallest face width in a scan frame, as a share of the image width. */
    const val MIN_SCAN_FACE_WIDTH_RATIO = 0.3f

    /** Space a face must keep from each edge of a scan frame, as a share of the image. */
    const val SCAN_EDGE_MARGIN_RATIO = 0.03f

    /** Fewest pictures a parent must take before a child can be saved. */
    const val MIN_SCAN_SAMPLES = 8

    /** Latest frames in which [REQUIRED_MATCHING_FRAMES] must match. */
    const val MATCH_WINDOW_FRAMES = 8

    /** File of the children scanned with the earlier method, deleted on start. */
    const val OLD_CHILDREN_FILE_NAME = "children.bin"

    /** Numbers in one SFace description. */
    const val SFACE_VECTOR_SIZE = 128

    /** Cosine similarity from which two faces are taken as the same person. */
    const val SFACE_MIN_SIMILARITY = 0.72f

    /** Most faces of one frame that are described. Each costs time. */
    const val MAX_ENCODED_FACES = 2
}
