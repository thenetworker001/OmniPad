package com.omnipad.data.validation

import com.omnipad.data.model.ControlMapping
import com.omnipad.data.model.ControlType
import com.omnipad.data.model.ControllerLayout
import com.omnipad.data.model.ControlShape

data class LayoutValidationResult(
    val errors: List<String>
) {
    val isValid: Boolean
        get() = errors.isEmpty()
}

object LayoutValidator {

    fun validate(layout: ControllerLayout): LayoutValidationResult {
        val errors = mutableListOf<String>()
        val controlIds = mutableSetOf<String>()

        // Layout identity and name
        if (layout.id.isBlank()) {
            errors.add("Layout ID cannot be empty.")
        }

        if (layout.name.isBlank()) {
            errors.add("Layout name cannot be empty.")
        }

        // Validate every control
        layout.controls.forEachIndexed { index, control ->

            val controlNumber = index + 1
            val definition = control.definition
            val appearance = control.appearance
            val position = control.position

            // Control ID
            if (definition.id.isBlank()) {
                errors.add("Control $controlNumber has an empty ID.")
            } else if (!controlIds.add(definition.id)) {
                errors.add(
                    "Control ID '${definition.id}' is duplicated."
                )
            }

            // Type and mapping compatibility
            val mappingIsValid = when (definition.type) {
                ControlType.BUTTON ->
                    definition.mapping is ControlMapping.ButtonMapping

                ControlType.DPAD ->
                    definition.mapping is ControlMapping.DpadMapping

                ControlType.ANALOG_STICK ->
                    definition.mapping is ControlMapping.JoystickMapping

                ControlType.ANALOG_TRIGGER ->
                    definition.mapping is ControlMapping.TriggerMapping
            }

            // Shape and control type compatibility
            val shapeIsValid = when (definition.type) {

                ControlType.BUTTON -> true

                ControlType.DPAD ->
                    appearance.shape == ControlShape.SQUARE

                ControlType.ANALOG_STICK ->
                    appearance.shape == ControlShape.CIRCLE

                ControlType.ANALOG_TRIGGER ->
                    appearance.shape == ControlShape.ROUNDED_RECTANGLE
            }

            if (!shapeIsValid) {
                errors.add(
                    "Control '${definition.id}' has a shape " +
                            "that is not compatible with its type."
                )
            }

            if (!mappingIsValid) {
                errors.add(
                    "Control '${definition.id}' has a mapping " +
                            "that does not match its type."
                )
            }

            // Appearance dimensions
            if (!appearance.width.isFinite() ||
                appearance.width !in 0f..1f
            ) {
                errors.add(
                    "Control '${definition.id}' has an invalid width."
                )
            }

            if (!appearance.height.isFinite() ||
                appearance.height !in 0f..1f
            ) {
                errors.add(
                    "Control '${definition.id}' has an invalid height."
                )
            }

            if (!appearance.cornerRadius.isFinite() ||
                appearance.cornerRadius !in 0f..0.5f
            ) {
                errors.add(
                    "Control '${definition.id}' has an invalid corner radius."
                )
            }

            if (!appearance.rotationDegrees.isFinite() ||
                appearance.rotationDegrees !in 0f..360f
            ) {
                errors.add(
                    "Control '${definition.id}' has an invalid rotation."
                )
            }

            // Appearance color
            val color = appearance.color

            if (color.red !in 0..255 ||
                color.green !in 0..255 ||
                color.blue !in 0..255
            ) {
                errors.add(
                    "Control '${definition.id}' has invalid RGB color values."
                )
            }

            if (!color.opacity.isFinite() ||
                color.opacity !in 0f..1f
            ) {
                errors.add(
                    "Control '${definition.id}' has invalid opacity."
                )
            }

            // Position
            if (!position.centerX.isFinite() ||
                position.centerX !in 0f..1f
            ) {
                errors.add(
                    "Control '${definition.id}' has an invalid horizontal position."
                )
            }

            if (!position.centerY.isFinite() ||
                position.centerY !in 0f..1f
            ) {
                errors.add(
                    "Control '${definition.id}' has an invalid vertical position."
                )
            }
        }

        return LayoutValidationResult(errors)
    }
}