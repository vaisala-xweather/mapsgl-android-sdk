package com.example.mapsgldemo.moreExamples

import androidx.appcompat.app.AppCompatActivity
import com.mapbox.maps.Style
import com.example.mapsgldemo.MoreExamplesMenuActivity
import com.example.mapsgldemo.customize.CustomizationDemoActivity
import com.xweather.mapsgl.map.mapbox.MapboxMapController
import com.xweather.mapsgl.types.Coordinate
import com.xweather.mapsgl.weather.LayerCode

/**
 * **Severe weather probabilities** - the Storm Prediction Center's probability outlooks, new in
 * MapsGL 1.9.1.
 *
 * Each hazard is its own layer, with an `-outline` variant that draws only the area edges:
 *
 * ```kotlin
 * controller.addWeatherLayer(LayerCode.CONVECTIVE_TORNADO)
 * controller.addWeatherLayer(LayerCode.CONVECTIVE_TORNADO_OUTLINE)
 * ```
 *
 * The same pair exists for `CONVECTIVE_HAIL`, `CONVECTIVE_WIND` and `CONVECTIVE_SEVERE` (any
 * severe weather). Each layer carries its own probability legend, and a tap on an area names its
 * probability in the data inspector.
 *
 * The outlooks cover Day 1 to Day 3 of SPC's current issuance and draw nothing for earlier times,
 * so the timeline starts now and runs three days ahead. On a quiet day an outlook can be empty:
 * pick another hazard, or move the timeline into Day 2 or Day 3.
 */
class SevereProbabilityOutlooksActivity : CustomizationDemoActivity() {

    /** One hazard in the picker: its fill layer and its outline. */
    private class Hazard(val label: String, val fill: LayerCode, val outline: LayerCode)

    private val hazards = listOf(
        Hazard("Tornado", LayerCode.CONVECTIVE_TORNADO, LayerCode.CONVECTIVE_TORNADO_OUTLINE),
        Hazard("Hail", LayerCode.CONVECTIVE_HAIL, LayerCode.CONVECTIVE_HAIL_OUTLINE),
        Hazard("Wind", LayerCode.CONVECTIVE_WIND, LayerCode.CONVECTIVE_WIND_OUTLINE),
        Hazard("Any severe", LayerCode.CONVECTIVE_SEVERE, LayerCode.CONVECTIVE_SEVERE_OUTLINE),
    )

    private var selected = hazards.first()
    private var showOutline = true

    override fun menuActivity(): Class<out AppCompatActivity> = MoreExamplesMenuActivity::class.java

    override val caption =
        "New in 1.9.1: SPC's tornado, hail, wind and any-severe probability outlooks. Pick a " +
            "hazard; tap an area to read its probability."

    override val cameraCenter = Coordinate(38.0, -97.0)
    override val cameraZoom = 3.2
    // The outlooks cover Day 1 to Day 3 from the current issuance on, so the range starts now.
    override val timelineHoursBack = 0L
    override val timelineHoursAhead = 72L
    // The low-probability greens are hard to see on the light style's land colour.
    override val mapStyleUri: String = Style.DARK
    override val showLegend = true
    override val showDataInspector = true

    override fun customizeLayers(controller: MapboxMapController) {
        addHazard(controller, selected)
    }

    override fun buildControls() {
        addChoice("Hazard", hazards.map { it.label }) { index ->
            removeHazard(controller, selected)
            selected = hazards[index]
            addHazard(controller, selected)
            controller.mapboxMap?.triggerRepaint()
        }
        addToggle("Outline", showOutline) { checked ->
            showOutline = checked
            if (checked) controller.addWeatherLayer(selected.outline)
            else controller.removeWeatherLayer(selected.outline)
            controller.mapboxMap?.triggerRepaint()
        }
    }

    private fun addHazard(controller: MapboxMapController, hazard: Hazard) {
        controller.addWeatherLayer(hazard.fill)
        if (showOutline) controller.addWeatherLayer(hazard.outline)
    }

    private fun removeHazard(controller: MapboxMapController, hazard: Hazard) {
        controller.removeWeatherLayer(hazard.fill)
        controller.removeWeatherLayer(hazard.outline)
    }
}
