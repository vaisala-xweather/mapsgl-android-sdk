package com.example.mapsgldemo.moreExamples

import androidx.appcompat.app.AppCompatActivity
import com.mapbox.maps.Style
import com.example.mapsgldemo.MoreExamplesMenuActivity
import com.example.mapsgldemo.customize.CustomizationDemoActivity
import com.xweather.mapsgl.map.mapbox.MapboxMapController
import com.xweather.mapsgl.types.Coordinate
import com.xweather.mapsgl.weather.LayerCode

/**
 * **All 1.9.1 outlooks** - the Storm Prediction Center outlooks new in MapsGL 1.9.1, read from the MapsGL
 * API's vector products.
 *
 * - `convective-tornado`, `convective-hail`, `convective-wind` and `convective-severe`: the
 *   probability outlooks, each with an `-outline` variant.
 * - `fires-dry-thunderstorm`: SPC's isolated and scattered dry thunderstorm areas.
 * - `convective` and `fires-outlook` now show only the categorical outlook and the fire-weather
 *   areas of the same products.
 *
 * Adding one takes a single line, outline included:
 * ```
 * controller.addWeatherLayer(LayerCode.CONVECTIVE_TORNADO)
 * controller.addWeatherLayer(LayerCode.CONVECTIVE_TORNADO_OUTLINE)
 * ```
 * The outlooks only draw where SPC has issued an area for the timeline's time, so a quiet day can
 * leave one empty: switch outlooks, or move the timeline into Day 2 and Day 3. The timeline runs
 * three days ahead for that reason.
 */
class Release191LayersActivity : CustomizationDemoActivity() {

    /** One choice in the outlook picker: its fill layer and, when it has one, its outline. */
    private class Outlook(val label: String, val fill: LayerCode, val outline: LayerCode?)

    private val outlooks = listOf(
        Outlook("Tornado probability", LayerCode.CONVECTIVE_TORNADO, LayerCode.CONVECTIVE_TORNADO_OUTLINE),
        Outlook("Hail probability", LayerCode.CONVECTIVE_HAIL, LayerCode.CONVECTIVE_HAIL_OUTLINE),
        Outlook("Wind probability", LayerCode.CONVECTIVE_WIND, LayerCode.CONVECTIVE_WIND_OUTLINE),
        Outlook("Any severe probability", LayerCode.CONVECTIVE_SEVERE, LayerCode.CONVECTIVE_SEVERE_OUTLINE),
        Outlook("Categorical (convective)", LayerCode.CONVECTIVE, LayerCode.CONVECTIVE_OUTLINE),
        Outlook("Dry thunderstorms", LayerCode.FIRES_DRY_THUNDERSTORM, null),
        Outlook("Fire weather", LayerCode.FIRES_OUTLOOK, null),
    )

    private var selected = outlooks.first()
    private var showOutline = true

    override fun menuActivity(): Class<out AppCompatActivity> = MoreExamplesMenuActivity::class.java

    override val caption =
        "New in 1.9.1: SPC tornado, hail, wind and any-severe probability outlooks, and dry " +
            "thunderstorms. Pick an outlook; tap the map to inspect it."

    override val cameraCenter = Coordinate(38.0, -97.0)
    override val cameraZoom = 3.2
    // The outlooks are issued for Day 1 to Day 3, so the timeline starts now and runs three days
    // ahead. The map opens at the start of the range: a range starting before today's Day 1
    // issuance opens on a time no outlook covers yet, and the screen looks empty.
    override val timelineHoursBack = 0L
    override val timelineHoursAhead = 72L
    // SPC's "general thunder" green is nearly the default light style's land colour.
    override val mapStyleUri: String = Style.DARK
    override val showLegend = true
    override val showDataInspector = true

    override fun customizeLayers(controller: MapboxMapController) {
        addOutlook(controller, selected)
    }

    override fun buildControls() {
        addChoice("Outlook", outlooks.map { it.label }) { index ->
            removeOutlook(controller, selected)
            selected = outlooks[index]
            addOutlook(controller, selected)
            controller.mapboxMap?.triggerRepaint()
        }
        addToggle("Outline", showOutline) { checked ->
            showOutline = checked
            val outline = selected.outline ?: return@addToggle
            if (checked) controller.addWeatherLayer(outline) else controller.removeWeatherLayer(outline)
            controller.mapboxMap?.triggerRepaint()
        }
    }

    private fun addOutlook(controller: MapboxMapController, outlook: Outlook) {
        controller.addWeatherLayer(outlook.fill)
        if (showOutline) outlook.outline?.let { controller.addWeatherLayer(it) }
    }

    private fun removeOutlook(controller: MapboxMapController, outlook: Outlook) {
        controller.removeWeatherLayer(outlook.fill)
        outlook.outline?.let { controller.removeWeatherLayer(it) }
    }
}
