package com.example.mapsgldemo.docExamples

import androidx.appcompat.app.AppCompatActivity
import com.example.mapsgldemo.DocsExamplesMenuActivity
import com.example.mapsgldemo.customize.CustomizationDemoActivity
import com.xweather.mapsgl.map.mapbox.MapboxMapController
import com.xweather.mapsgl.style.SampleLayerPaint
import com.xweather.mapsgl.types.Coordinate
import com.xweather.mapsgl.weather.LayerCode
import java.util.Date

/**
 * **Several forecast models' temperatures on one map.**
 *
 * Android port of the JS example
 * [Compare forecast model temperatures](https://www.xweather.com/docs/mapsgl/examples/forecast-model-layer).
 * Five model temperature layers can be on together over the United States. GFS starts on; ECMWF
 * HRES, GEFS, NBM CONUS and NDFD CONUS are off until you switch them on. GFS, ECMWF HRES and GEFS
 * cover the globe; NBM CONUS and NDFD CONUS are clipped to their own grids.
 *
 * ### A model layer is a layer code
 *
 * Each switch is one `LayerCode`, added and removed with the same calls as the blended product:
 *
 * ```kotlin
 * controller.addWeatherLayer(LayerCode.GFS_TEMPERATURES)
 * controller.removeWeatherLayer(LayerCode.GFS_TEMPERATURES)
 * ```
 *
 * ### The timeline
 *
 * A forecast layer drawn at "now" is the start of its run, so the timeline runs from now through the
 * next two days. Move the end first: a start that would leave less than an hour of timeline is
 * pulled back to an hour before the current end.
 *
 * ### Opacity when they overlap
 *
 * With more than one model on, each fill drops to 55% so the overlap stays readable. On Android
 * that is the sample layer's own `paint.opacity`; MapsGL JS sets `paint.sample.opacity`.
 *
 * A tap reports one Temperature row with a value for each visible model, labelled by model family.
 */
class ForecastModelCompareActivity : CustomizationDemoActivity() {

    override fun menuActivity(): Class<out AppCompatActivity> =
        DocsExamplesMenuActivity::class.java

    override val caption =
        "Forecast temperatures from up to five models. Switch models on to compare them; " +
            "overlapping fills are drawn at 55%."

    // The JS example's center: [-98, 39], zoom: 4. Coordinate is (lat, lon).
    override val cameraCenter = Coordinate(39.0, -98.0)
    override val cameraZoom = 4.0

    override val showDataInspector = true

    private val enabled = MODELS.associate { it.code to it.startsOn }.toMutableMap()

    override fun customizeLayers(controller: MapboxMapController) {
        val now = Date()
        controller.timeline.setEndDateUsingOffset(TWO_DAYS_MS, now)
        controller.timeline.setStartDateUsingOffset(0L, now)
        controller.timeline.position = 0.0
        syncModels()
    }

    override fun buildControls() {
        for (model in MODELS) {
            addToggle(model.label, model.startsOn) { on ->
                enabled[model.code] = on
                syncModels()
            }
        }
    }

    /** Adds or removes each model to match its switch, then sets the shared opacity. */
    private fun syncModels() {
        val active = MODELS.count { enabled[it.code] == true }
        val opacity = if (active > 1) OVERLAP_OPACITY else 1f
        for (model in MODELS) {
            val on = enabled[model.code] == true
            val present = controller.hasWeatherLayer(model.code)
            if (on && !present) {
                controller.addWeatherLayer(model.code)
            } else if (!on && present) {
                controller.removeWeatherLayer(model.code)
            }
            val layer = controller.getWeatherLayer(model.code) ?: continue
            (layer.paint as? SampleLayerPaint)?.opacity = opacity
            layer.setNeedsUpdate()
        }
    }

    private class Model(val label: String, val code: LayerCode, val startsOn: Boolean)

    private companion object {
        const val TWO_DAYS_MS = 2L * 24 * 60 * 60 * 1000
        const val OVERLAP_OPACITY = 0.55f

        val MODELS = listOf(
            Model("GFS", LayerCode.GFS_TEMPERATURES, startsOn = true),
            Model("ECMWF HRES", LayerCode.ECMWF_HRES_TEMPERATURES, startsOn = false),
            Model("GEFS", LayerCode.GEFS_TEMPERATURES, startsOn = false),
            Model("NBM CONUS", LayerCode.NBM_CONUS_TEMPERATURES, startsOn = false),
            Model("NDFD CONUS", LayerCode.NDFD_CONUS_TEMPERATURES, startsOn = false),
        )
    }
}
