package com.example.mapsgldemo.docExamples

import androidx.appcompat.app.AppCompatActivity
import com.example.mapsgldemo.DocsExamplesMenuActivity
import com.example.mapsgldemo.customize.CustomizationDemoActivity
import com.xweather.mapsgl.data.series.TimeSeriesOperation
import com.xweather.mapsgl.map.mapbox.MapboxMapController
import com.xweather.mapsgl.style.ColorScaleOptions
import com.xweather.mapsgl.types.Coordinate
import com.xweather.mapsgl.utils.inToMMRate
import com.xweather.mapsgl.weather.ColorScales
import com.xweather.mapsgl.weather.LayerCode
import com.xweather.mapsgl.weather.LegendCode
import com.xweather.mapsgl.weather.WeatherService
import com.xweather.mapsgl.controls.DataInspectorReading
import com.xweather.mapsgl.controls.inspector.InspectorContent
import com.xweather.mapsgl.controls.inspector.InspectorSwatch
import com.xweather.mapsgl.map.MeasurementUnits
import com.xweather.mapsgl.weather.common.Presentation
import java.util.Calendar
import java.util.Date
import java.util.TimeZone

/**
 * **Totals and maximums across the timeline, overall or per day.**
 *
 * Android port of the Apple example
 * [Accumulate over the timeline](https://www.xweather.com/docs/mapsgl-apple-sdk/examples/time-series-operations).
 *
 * ### An operation on the layer's source
 *
 * A [TimeSeriesOperation] on an encoded source draws each interval as the result of folding every
 * interval up to and including it, so scrubbing to a time shows the result through that time:
 *
 * ```kotlin
 * val config = WeatherService.Temperatures(controller.service)
 * config.source.operation = TimeSeriesOperation(TimeSeriesOperation.Kind.MAX, TimeSeriesOperation.Period.DAY)
 * config.layer.paint.sample.meld = false
 * controller.addWeatherLayer(config)
 * ```
 *
 * `SUM` adds the intervals together, so an hourly precipitation rate becomes a depth, and `MAX`
 * keeps each pixel's largest value. `Period.DAY` restarts the fold at each UTC midnight, and
 * `aggregate = true` shows the day's final result at every one of its intervals.
 *
 * ### Built-in operation layers
 *
 * `LayerCode.PRECIP_ACCUM` and `LayerCode.TEMPERATURES_MAX` already carry an operation, a colour
 * scale and a legend for it, so they need no configuration. Their operation is fixed: to change
 * the period, start from the hourly layer as the other choices here do.
 *
 * The fold runs once a tile holds every interval in the timeline range.
 */
class TimeSeriesOperationsActivity : CustomizationDemoActivity() {

    override fun menuActivity(): Class<out AppCompatActivity> =
        DocsExamplesMenuActivity::class.java

    override val caption =
        "Each frame shows the total or maximum so far. Daily choices restart at UTC midnight."

    override val cameraCenter = Coordinate(38.0, -97.0)
    override val cameraZoom = 3.0

    override val showDataInspector = true
    override val showLegend = true

    private var current = 0

    /** The replacement legend the current choice added, which removeWeatherLayer does not remove. */
    private var customLegendId: String? = null

    override fun customizeLayers(controller: MapboxMapController) {
        // The next five days, from the top of the current hour, so a published frame sits under
        // the playhead from the first draw.
        val start = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }.time
        controller.timeline.setStartDateUsingOffset(0L, start)
        controller.timeline.setEndDateUsingOffset(FIVE_DAYS_MS, start)
        controller.timeline.position = 0.0

        customLegendId = FOLDS[current].add(controller)
    }

    override fun buildControls() {
        addChoice("Operation", FOLDS.map { it.label }, current) { index ->
            controller.removeWeatherLayer(FOLDS[current].code)
            // removeWeatherLayer takes down the code's default legend, not one the app swapped in.
            customLegendId?.let { legendControl.removeLegend(it) }
            current = index
            customLegendId = FOLDS[current].add(controller)
        }
    }

    private class Fold(
        val label: String,
        val code: LayerCode,
        /** Adds the layer; returns the id of a legend it swapped in, if any. */
        val add: (MapboxMapController) -> String?,
    )

    private companion object {
        const val FIVE_DAYS_MS = 5L * 24 * 60 * 60 * 1000

        /** The built-in accumulation layer's ceiling: 20 inches, as a rate in the dataset's units. */
        val PRECIP_TOTAL_MAX = inToMMRate(20.0)

        val FOLDS = listOf(
            Fold("Daily precipitation", LayerCode.PRECIPITATION) { controller ->
                val config = WeatherService.Precipitation(controller.service)
                config.source.operation = TimeSeriesOperation(
                    type = TimeSeriesOperation.Kind.SUM,
                    period = TimeSeriesOperation.Period.DAY,
                    aggregate = true,
                    // A day's total outgrows the hourly range, so re-encode into a wider one...
                    remappedDataRange = 0.0..PRECIP_TOTAL_MAX,
                )
                // ...and draw it against that range with the accumulation colours.
                config.layer.paint.sample.drawRange = inToMMRate(0.01)..PRECIP_TOTAL_MAX
                config.layer.paint.sample.colorScale = ColorScaleOptions(
                    stops = ColorScales.precip_accum.stops,
                    range = 0.0..PRECIP_TOTAL_MAX,
                )
                // Step from one day's total to the next rather than blending them.
                config.layer.paint.sample.meld = false
                // A total, not a rate: the accumulation legend and inspector row.
                val legend = LegendCode.ACCUM_PRECIP.getLegend()
                config.legend = legend
                config.presentation = Presentation("Daily precipitation") { reading: DataInspectorReading ->
                    // The total is in the dataset's units (mm/sec); format it as a depth in the
                    // map's units, after the colorscale swatch.
                    val value = reading.value ?: return@Presentation null
                    val total = reading.format(value, "mm/sec", MeasurementUnits.MeasurementType.PRECIPITATION)
                    InspectorContent.Inline(listOf(InspectorSwatch(), InspectorContent.Plain(total.text)))
                }
                controller.addWeatherLayer(config)
                legend.id
            },
            Fold("Daily max temperatures", LayerCode.TEMPERATURES) { controller ->
                val config = WeatherService.Temperatures(controller.service)
                config.source.operation = TimeSeriesOperation(
                    type = TimeSeriesOperation.Kind.MAX,
                    period = TimeSeriesOperation.Period.DAY,
                )
                // A blend of two frames is not the maximum of either.
                config.layer.paint.sample.meld = false
                controller.addWeatherLayer(config)
                null
            },
            Fold("Max temperatures", LayerCode.TEMPERATURES_MAX) { controller ->
                controller.addWeatherLayer(LayerCode.TEMPERATURES_MAX)
                null
            },
            Fold("Max wind gusts", LayerCode.WIND_GUSTS) { controller ->
                val config = WeatherService.WindGusts(controller.service)
                config.source.operation = TimeSeriesOperation(TimeSeriesOperation.Kind.MAX)
                config.layer.paint.sample.meld = false
                controller.addWeatherLayer(config)
                null
            },
            Fold("Precipitation total", LayerCode.PRECIP_ACCUM) { controller ->
                controller.addWeatherLayer(LayerCode.PRECIP_ACCUM)
                null
            },
        )
    }
}
