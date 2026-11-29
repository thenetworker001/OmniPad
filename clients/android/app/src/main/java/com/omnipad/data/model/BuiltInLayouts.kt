package com.omnipad.data.model

object BuiltInLayouts {

    // Shared visual defaults for every control in the built-in gamepad.
    // OmniPad theme cyan: #00D4FF, with 65% opacity.
    private val DEFAULT_CONTROL_COLOR = ControlColor(
        red = 0,
        green = 212,
        blue = 255,
        opacity = 0.65f
    )


    val DEFAULT_GAMEPAD = ControllerLayout(
        id = "builtin_default_gamepad",
        name = "Default Gamepad",
        description = "Standard gamepad controls.",
        isBuiltIn = true,
        controls = listOf(

            ControlInstance(
                definition = ControlDefinition(
                    id = "button_a",
                    type = ControlType.BUTTON,
                    mapping = ControlMapping.ButtonMapping(
                        GamepadButton.A
                    )
                ),
                appearance = ControlAppearance(
                    shape = ControlShape.CIRCLE,
                    color = DEFAULT_CONTROL_COLOR,
                    width = 0.15f,
                    height = 0.15f
                ),
                position = ControlPosition(
                    centerX = 0.75f,
                    centerY = 0.45f
                )
            ),

            ControlInstance(
                definition = ControlDefinition(
                    id = "button_b",
                    type = ControlType.BUTTON,
                    mapping = ControlMapping.ButtonMapping(
                        GamepadButton.B
                    )
                ),
                appearance = ControlAppearance(
                    shape = ControlShape.CIRCLE,
                    color = DEFAULT_CONTROL_COLOR,
                    width = 0.15f,
                    height = 0.15f
                ),
                position = ControlPosition(
                    centerX = 0.81f,
                    centerY = 0.32f
                )
            ),

            ControlInstance(
                definition = ControlDefinition(
                    id = "button_x",
                    type = ControlType.BUTTON,
                    mapping = ControlMapping.ButtonMapping(
                        GamepadButton.X
                    )
                ),
                appearance = ControlAppearance(
                    shape = ControlShape.CIRCLE,
                    color = DEFAULT_CONTROL_COLOR,
                    width = 0.15f,
                    height = 0.15f
                ),
                position = ControlPosition(
                    centerX = 0.69f,
                    centerY = 0.32f
                )
            ),

            ControlInstance(
                definition = ControlDefinition(
                    id = "button_y",
                    type = ControlType.BUTTON,
                    mapping = ControlMapping.ButtonMapping(
                        GamepadButton.Y
                    )
                ),
                appearance = ControlAppearance(
                    shape = ControlShape.CIRCLE,
                    color = DEFAULT_CONTROL_COLOR,
                    width = 0.15f,
                    height = 0.15f
                ),
                position = ControlPosition(
                    centerX = 0.75f,
                    centerY = 0.19f
                )
            ),
//
            // Dpad Buttons
            ControlInstance(
                definition = ControlDefinition(
                    id = "dpad",
                    type = ControlType.DPAD,
                    mapping = ControlMapping.DpadMapping(
                        up = GamepadButton.DPAD_UP,
                        down = GamepadButton.DPAD_DOWN,
                        left = GamepadButton.DPAD_LEFT,
                        right = GamepadButton.DPAD_RIGHT
                    )
                ),
                appearance = ControlAppearance(
                    shape = ControlShape.ROUNDED_RECTANGLE,
                    color = DEFAULT_CONTROL_COLOR,
                    width = 0.17f,
                    height = 0.17f
                ),
                position = ControlPosition(
                    centerX = 0.25f,
                    centerY = 0.32f
                )
            ),

            // Left Stick
            ControlInstance(
                definition = ControlDefinition(
                    id = "left_stick",
                    type = ControlType.ANALOG_STICK,
                    mapping = ControlMapping.JoystickMapping(
                        xAxis = GamepadAxis.LEFT_STICK_X,
                        yAxis = GamepadAxis.LEFT_STICK_Y,
                        clickButton = GamepadButton.LEFT_STICK
                    )
                ),
                appearance = ControlAppearance(
                    shape = ControlShape.CIRCLE,
                    color = DEFAULT_CONTROL_COLOR,
                    width = 0.33f,
                    height = 0.33f
                ),
                position = ControlPosition(
                    centerX = 0.30f,
                    centerY = 0.73f
                )
            ),

            // Right Stick
            ControlInstance(
                definition = ControlDefinition(
                    id = "right_stick",
                    type = ControlType.ANALOG_STICK,
                    mapping = ControlMapping.JoystickMapping(
                        xAxis = GamepadAxis.RIGHT_STICK_X,
                        yAxis = GamepadAxis.RIGHT_STICK_Y,
                        clickButton = GamepadButton.RIGHT_STICK
                    )
                ),
                appearance = ControlAppearance(
                    shape = ControlShape.CIRCLE,
                    color = DEFAULT_CONTROL_COLOR,
                    width = 0.33f,
                    height = 0.33f
                ),
                position = ControlPosition(
                    centerX = 0.70f,
                    centerY = 0.73f
                )
            ),

            // Left stick click (L3)
            ControlInstance(
                definition = ControlDefinition(
                    id = "left_stick_click",
                    type = ControlType.BUTTON,
                    mapping = ControlMapping.ButtonMapping(GamepadButton.LEFT_STICK)
                ),
                appearance = ControlAppearance(
                    shape = ControlShape.CIRCLE,
                    color = DEFAULT_CONTROL_COLOR,
                    width = 0.12f,
                    height = 0.12f
                ),
                position = ControlPosition(
                    centerX = 0.40f,
                    centerY = 0.87f
                )
            ),

            // Right stick click (R3)
            ControlInstance(
                definition = ControlDefinition(
                    id = "right_stick_click",
                    type = ControlType.BUTTON,
                    mapping = ControlMapping.ButtonMapping(GamepadButton.RIGHT_STICK)
                ),
                appearance = ControlAppearance(
                    shape = ControlShape.CIRCLE,
                    color = DEFAULT_CONTROL_COLOR,
                    width = 0.13f,
                    height = 0.13f
                ),
                position = ControlPosition(
                    centerX = 0.60f,
                    centerY = 0.87f
                )
            ),

            // Left Shoulder Button (Left Bumper)
            ControlInstance(
                definition = ControlDefinition(
                    id = "left_bumper",
                    type = ControlType.BUTTON,
                    mapping = ControlMapping.ButtonMapping(
                        GamepadButton.LEFT_BUMPER
                    )
                ),
                appearance = ControlAppearance(
                    shape = ControlShape.ROUNDED_RECTANGLE,
                    color = DEFAULT_CONTROL_COLOR,
                    width = 0.07f,
                    height = 0.14f,
                    cornerRadius = 0.08f
                ),
                position = ControlPosition(
                    centerX = 0.10f,
                    centerY = 0.12f
                )
            ),

            // Right Shoulder Button (Right Bumper)
            ControlInstance(
                definition = ControlDefinition(
                    id = "right_bumper",
                    type = ControlType.BUTTON,
                    mapping = ControlMapping.ButtonMapping(
                        GamepadButton.RIGHT_BUMPER
                    )
                ),
                appearance = ControlAppearance(
                    shape = ControlShape.ROUNDED_RECTANGLE,
                    color = DEFAULT_CONTROL_COLOR,
                    width = 0.07f,
                    height = 0.14f,
                    cornerRadius = 0.08f
                ),
                position = ControlPosition(
                    centerX = 0.90f,
                    centerY = 0.12f
                )
            ),

            // LT
            ControlInstance(
                definition = ControlDefinition(
                    id = "left_trigger",
                    type = ControlType.ANALOG_TRIGGER,
                    mapping = ControlMapping.TriggerMapping(
                        axis = GamepadAxis.LEFT_TRIGGER
                    )
                ),
                appearance = ControlAppearance(
                    shape = ControlShape.ROUNDED_RECTANGLE,
                    color = DEFAULT_CONTROL_COLOR,
                    width = 0.07f,
                    height = 0.50f,
                    cornerRadius = 0.03f,
                    rotationDegrees = 180f
                ),
                position = ControlPosition(
                    centerX = 0.10f,
                    centerY = 0.65f
                )
            ),

            // RT
            ControlInstance(
                definition = ControlDefinition(
                    id = "right_trigger",
                    type = ControlType.ANALOG_TRIGGER,
                    mapping = ControlMapping.TriggerMapping(
                        axis = GamepadAxis.RIGHT_TRIGGER
                    )
                ),
                appearance = ControlAppearance(
                    shape = ControlShape.ROUNDED_RECTANGLE,
                    color = DEFAULT_CONTROL_COLOR,
                    width = 0.07f,
                    height = 0.50f,
                    cornerRadius = 0.03f,
                    rotationDegrees = 180f
                ),
                position = ControlPosition(
                    centerX = 0.90f,
                    centerY = 0.66f
                )
            ),

            // START Button
            ControlInstance(
                definition = ControlDefinition(
                    id = "start_button",
                    type = ControlType.BUTTON,
                    mapping = ControlMapping.ButtonMapping(
                        GamepadButton.START
                    )
                ),
                appearance = ControlAppearance(
                    shape = ControlShape.ROUNDED_RECTANGLE,
                    color = DEFAULT_CONTROL_COLOR,
                    width = 0.09f,
                    height = 0.09f,
                    cornerRadius = 0.15f
                ),
                position = ControlPosition(
                    centerX = 0.50f,
                    centerY = 0.45f
                )
            ),

            // BACK Button
            ControlInstance(
                definition = ControlDefinition(
                    id = "back_button",
                    type = ControlType.BUTTON,
                    mapping = ControlMapping.ButtonMapping(
                        GamepadButton.BACK
                    )
                ),
                appearance = ControlAppearance(
                    shape = ControlShape.ROUNDED_RECTANGLE,
                    color = DEFAULT_CONTROL_COLOR,
                    width = 0.09f,
                    height = 0.09f,
                    cornerRadius = 0.15f
                ),
                position = ControlPosition(
                    centerX = 0.50f,
                    centerY = 0.55f
                )
            ),

            // GUIDE Button
            ControlInstance(
                definition = ControlDefinition(
                    id = "guide_button",
                    type = ControlType.BUTTON,
                    mapping = ControlMapping.ButtonMapping(
                        GamepadButton.GUIDE
                    )
                ),
                appearance = ControlAppearance(
                    shape = ControlShape.ROUNDED_RECTANGLE,
                    color = DEFAULT_CONTROL_COLOR,
                    width = 0.09f,
                    height = 0.09f,
                    cornerRadius = 0.15f
                ),
                position = ControlPosition(
                    centerX = 0.50f,
                    centerY = 0.65f
                )
            )

        )
    )
}