package com.example.mapsgldemo.moreExamples

import androidx.appcompat.app.AppCompatActivity
import com.mapbox.maps.Style
import com.example.mapsgldemo.MoreExamplesMenuActivity
import com.example.mapsgldemo.customize.CustomizationDemoActivity
import com.xweather.mapsgl.map.mapbox.MapboxMapController
import com.xweather.mapsgl.types.Coordinate
import com.xweather.mapsgl.weather.LayerCode

/**
 * **Dry thunderstorm outlook** - the Storm Prediction Center's isolated and scattered dry
 * thunderstorm areas, new in MapsGL 1.9.1.
 *
 * ```kotlin
 * controller.addWeatherLayer(LayerCode.FIRES_DRY_THUNDERSTORM)
 * ```
 *
 * Dry thunderstorms bring lightning with little rain, so they start wildfires; SPC issues the
 * areas as part of its fire weather outlook. The toggle adds that outlook's own layer,
 * `FIRES_OUTLOOK`, which in 1.9.1 shows only the fire-weather areas, so the two can be compared.
 *
 * The outlook covers Day 1 to Day 3 of SPC's current issuance and draws nothing for earlier times,
 * so the timeline starts now and runs three days ahead. Dry thunderstorm areas are seasonal and
 * mostly in the West; outside fire season the layer is often empty.
 */
class DryThunderstormOutlookActivity : CustomizationDemoActivity() {

    private var showFireWeather = false

    override fun menuActivity(): Class<out AppCompatActivity> = MoreExamplesMenuActivity::class.java

    override val caption =
        "New in 1.9.1: SPC's dry thunderstorm outlook. Often empty outside fire season; tap an " +
            "area to inspect it."

    // The western US, where SPC issues most dry thunderstorm areas.
    override val cameraCenter = Coordinate(40.0, -113.0)
    override val cameraZoom = 3.8
    // The outlook covers Day 1 to Day 3 from the current issuance on, so the range starts now.
    override val timelineHoursBack = 0L
    override val timelineHoursAhead = 72L
    override val mapStyleUri: String = Style.DARK
    override val showLegend = true
    override val showDataInspector = true

    override fun customizeLayers(controller: MapboxMapController) {
        controller.addWeatherLayer(LayerCode.FIRES_DRY_THUNDERSTORM)
    }

    override fun buildControls() {
        addToggle("Fire weather outlook", showFireWeather) { checked ->
            showFireWeather = checked
            if (checked) controller.addWeatherLayer(LayerCode.FIRES_OUTLOOK)
            else controller.removeWeatherLayer(LayerCode.FIRES_OUTLOOK)
            controller.mapboxMap?.triggerRepaint()
        }
    }
}
