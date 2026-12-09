# Changelog

## 1.9.1
*Dec 9, 2026*

### ✨ Features

* Add the Storm Prediction Center's probability outlooks: `convective-tornado`, `convective-hail`, `convective-wind` and `convective-severe`, each with an `-outline` variant and its own legend.

    ```kotlin
    controller.addWeatherLayer(LayerCode.CONVECTIVE_TORNADO)
    ```

* Add `LayerCode.FIRES_DRY_THUNDERSTORM`, SPC's isolated and scattered dry thunderstorm areas.
* Load alerts, storm cells, storm reports, lightning, fire observations and the convective and fire outlooks from the MapsGL API. The outlooks now start at the current SPC issuance, so run the timeline from now forward to show them.

### 🐞 Bug Fixes

* Fix memory use and the alerts legend during alerts playback.

## 1.9.0
*Dec 2, 2026*

### ✨ Features

* Weather layers stack in named bands. `MapboxMapController(mapView, account)` places radar above satellite above temperatures, particles in the middle band, and city labels with the other text, whatever order you add them. Pass `LayerSlotOptions` to change the bands. Set `MapsGLFeatures.layerSlots = false` before you build the controller to keep add-order stacking. A `beforeId` that names a basemap layer still places that one layer where you ask.

    ```kotlin
    val controller = MapboxMapController(mapView, account)
    controller.addWeatherLayer(LayerCode.RADAR)
    controller.addWeatherLayer(LayerCode.TEMPERATURES) // still draws below radar
    ```

* Add a forecast model with the same call as the blended product. `LayerCode.GFS_TEMPERATURES` is GFS temperatures, and `LayerCode.HRDPS_WIND_PARTICLES` is HRDPS wind particles. Paint, the legend, and the inspector follow the base layer. A regional model draws only inside its grid, and a tap outside that grid is empty. Ask `WeatherService` which models carry a layer. The general catalogue does not list model codes, so an existing picker stays the same size. A model that does not publish a variable has no layer for it. [Compare forecast model temperatures](/mapsgl-android-sdk/examples/forecast-model-layer) shows several of them on one map.

    ```kotlin
    controller.addWeatherLayer(LayerCode.GFS_TEMPERATURES)
    controller.service.models(LayerCode.TEMPERATURES)
    controller.service.modelLayerCodes(ModelCode.HRDPS)
    ```

* The data inspector shows one unit, a color swatch, and a structured reading: a Beaufort cue on wind, an intensity badge on radar, start and end times on alerts, and the same kind of cue on the other built-in layers. Rows follow the map's stacking, top-most layer first. The callout grows with its content, up to 440 dp. Set `MapsGLFeatures.richInspector = false` for the plain string, or `MapsGLFeatures.singleUnitInspector = false` for the two-unit string (`12.00°C, 53.60°F`). A presentation your app returns as a string is unchanged.

    ```kotlin
    val inspector = controller.addDataInspectorControl(mapView)
    inspector.layout = DataInspectorLayout.STACKED // title above the value
    inspector.showCoordinates = false
    inspector.refresh()
    ```

    `showCoordinates` hides the coordinate line. `refresh()` re-reads an open callout. A query result now carries `value` (the sample, in the dataset's unit), `flag` (radar uses 1 rain, 2 snow, 3 mix), and `nodata` where the field draws nothing. Hidden layers, and layers the timeline has turned off, are left out.

* Accumulation and min/max products are ordinary layer codes. `LayerCode.PRECIP_ACCUM` shows the precipitation total through each frame, and `LayerCode.TEMPERATURES_MAX` the highest temperature so far, added with `addWeatherLayer` like any other layer. The codes include `SNOW_ACCUM`, `TEMPERATURES_MIN`, `WIND_GUSTS_MAX`, `WIND_SPEEDS_MAX`, the hail maxima, the lightning-density totals, and model versions such as `ADFD_PRECIP_ACCUM`. `addOperationLayer` still works. Set `MapsGLFeatures.operationLayers = false` to leave these codes out. See [Time-series operation layers](/mapsgl-android-sdk/getting-started/weather-data#time-series-operation-layers).

    ```kotlin
    controller.addWeatherLayer(LayerCode.PRECIP_ACCUM)
    controller.addWeatherLayer(LayerCode.TEMPERATURES_MAX)
    ```

    To fold one of your own encoded sources, set `EncodedSourceDescriptor.operation` to a `TimeSeriesOperation`: `SUM`, `MAX`, or `MIN` across its intervals, optionally restarting each hour, day, month, or year. Give that source its own id, because the fold rewrites its data.

* `MapController.addDayNightOverlay(opacity)` shades the night side of the Earth and follows the timeline. Twilight deepens through four bands, and `opacity` is how dark the deepest night is (`1` covers it). The shade stays above weather layers, including ones added later. Calling it again changes the opacity, and `removeDayNightOverlay()` takes it off. See [Adding a day/night overlay](/mapsgl-android-sdk/examples/day-night-overlay).

    ```kotlin
    controller.addDayNightOverlay(opacity = 0.85)
    ```

* Active storms move along their track with the timeline. `LayerCode.TROPICAL_CYCLONES_INTERPOLATED` draws the path already travelled and keeps the latest advisory marked. Icons, invests, and the archive catalogues have matching interpolated layers. The static tropical layers are unchanged.

* `LayerCode.WIND_PARTICLES_ARROW` draws the wind field as arrows. Disc particles stay on `LayerCode.WIND_PARTICLES`.

* New built-in layers:

    * `LIGHTNING_STRIKES_PULSE` draws a glow on each strike. A new strike is larger. There is no legend.
    * `ALERTS_SHORT_FUSE` pulses. Other line layers stay at a constant opacity.
    * `CITIES_POINTS` draws a dot for each city. `WATERWAYS_TEXT` labels oceans, seas, lakes, and rivers.
    * `FIRES_VPD` draws vapor-pressure deficit on land. The legend and the inspector reading are in hPa.
    * City labels for folded layers: `TEMPERATURES_MAX_TEXT`, `TEMPERATURES_MIN_TEXT`, `WIND_SPEEDS_MAX_TEXT`, `WIND_GUSTS_MAX_TEXT`, `PRECIP_ACCUM_TEXT`, and `SNOW_ACCUM_TEXT`.

* `MapController.setRefreshInterval(minutes)` moves a timeline that ends now forward on that cadence and reloads weather data with it. Pass `0` to turn it off. Maps that never call it are unchanged.

* `LegendCode.fromId` accepts the MapsGL JS id as well as the Android one. `LegendCode.MSLP` is `LegendCode.PRESSURE`.

* Style expressions include `regex`, `to-locale-string`, and `to-unit`. `minZoom` and `maxZoom` on a layer hide it outside that zoom range. Existing filters run as written. Set `MapsGLFeatures.jsBreakingChanges = true` before adding a layer to rewrite a pre-1.9 shorthand, such as `["==", "report.cat", "wind"]`, into a `get` expression. `Expression.time` is deprecated; use `Expression.mapTime`.

### 🐞 Bug Fixes

* The inspector callout matches the JS tooltip: padding, a line between layers, and a row wide enough for a long alert name. UV index reads Low through Extreme. A tropical row names the storm once.
* A fill or circle in one constant color draws at the opacity you set. `0.5` had been coming out as `0.25`.
* Marine values that reserve a no-data byte match the sample on the map and in the inspector. Particles, contours, and direction arrows skip no-data instead of treating it as a reading. Sea-surface temperature was reading about 0.3 °C low.
* Particles stay inside a land or water mask. Ocean-current particles no longer draw over land.
* Alerts leave the map once the timeline passes their expire time. City labels update when the timeline jumps, including when that product's fill is also on the map.
* Hail size is labeled in inches, or millimetres when the map is metric. Snow depth runs to 12 feet. Accumulated snowfall ticks spread across the bar. Surface pressure reads inHg or mb.
* Road, boundary, and coastline layers draw only the class their filter names. Two layers that share a vector source both draw.
* NDFD Hawaii and Puerto Rico play with the timeline instead of holding the first frame.
* Wind-particle arrows include the arrowhead and point along the particle's path.
* A bad client id or secret no longer closes the app when a vector layer is added. The layer stays on the map and `onLayerError` reports `MapsGLLayerError.Reason.DATA_LOAD_FAILED` once. A `when` over `Reason` with no `else` needs a case for that value. In 1.8.0 a failed metadata load was reported as `RENDER_FAILED`.
* Adding a weather fill after its city-label layer shows the fill.
* Mean sea-level pressure contours are drawn every 1 mb, with a bold line every 10 mb.
* Air-quality stations use the same category colors as the legend.
* The loading indicator no longer sticks while two layers share one source, such as temperatures and wind particles.
* Turning a weather layer off and on again keeps its data inspector reading. The inspector had come up empty for that layer.
* Text labels and icons draw on devices with OpenGL ES 3.0, where they had drawn nothing.
* Sea surface temperatures read correctly. They had come out about 15 °C too cold.
* Temperature contours use the same colors as the temperature layer. They had been one or two color bands too warm.
* Radar draws snow, then mix, ahead of rain at the edge of each area, as MapsGL JS does.
* Tropical storm icons show their category.
* Accumulation layers blend between hourly totals during playback instead of stepping. `addOperationLayer` and `addAccumLayer` add the layer's legend.
* City value labels use the MapsGL JS size and weight, so the value reads larger than the city name, and a label looks the same each time it loads.
* An animation follows the `AnimationOptions` it is built with. One built with `repeat = false` had still repeated.
* Lightning and other point layers no longer draw some points twice near tile edges.
* Alerts no longer leave an area blank after a tile fails to load. A layer added while the map is still draws without moving the camera.
* Land- and water-masked layers draw at world zoom, and a layer masked to roads or your own shapes is no longer hidden on most tiles.
* A tile that fails to load is retried after a growing delay instead of on every frame.
* The SDK's whole public API is in the published AAR. Classes that no shrinker rule named were renamed or removed, so apps could not use them — among them the generated weather configurations such as `Admin.PlaceCity`, `LegendCode.fromId`, the tile transformers, and `AuthenticationError`. The AAR is about a quarter larger.

## 1.8.0
*Nov 9, 2026*

### ✨ Features

* Add data-query text layers. A `*-text` layer prints a weather value at each city, with the city name below it. Built-in codes include `temperatures-text`, `feels-like-text`, `humidity-text`, `cloud-cover-text`, `precip-rate-text`, `snow-depth-text`, `weather-text`, and the wind and air-quality variants. Labels show the bare value in the legend's units, as in MapsGL JS; set `MapController.showTextLabelUnits = true` to add the unit, such as `14°C` instead of `14`. Use `DataQueryLayerDescriptor` to label your own points, as in the [GeoJSON places](/mapsgl-android-sdk/examples/query-layer-api-geojson) and [custom GeoJSON](/mapsgl-android-sdk/examples/query-layer-static-geojson) examples.

    ```kotlin
    mapController.addWeatherLayer(LayerCode.TEMPERATURES_TEXT)
    ```

* Add a shared display-unit system on the map controller. `MapController.units` is the metric or imperial set for legends and data-query labels. Assigning it reformats both, and `onUnitsChange` fires so your own UI can follow. A legend or text layer added after a change comes up in the current set. Tapping a legend toggles metric and imperial through the controller. See [Setting map units](/mapsgl-android-sdk/examples/map-units) and [Change map units](/mapsgl-android-sdk/examples/change-map-units).

    ```kotlin
    controller.units = MeasurementUnits.METRIC
    controller.onUnitsChange.observe(onEach = { units ->
        // Update any custom UI that displays measured values.
    })
    ```

* Add time-series operation layers with `addOperationLayer`: `precip-accum`, `temperatures-max`, `temperatures-min`, and `wind-gusts-max`. Each frame shows the total, maximum, or minimum up to that time. Import `addOperationLayer` from `com.xweather.mapsgl.weather`. See [Time-series operation layers](/mapsgl-android-sdk/getting-started/weather-data#time-series-operation-layers).

    ```kotlin
    mapController.addOperationLayer(OperationLayerCode.PRECIP_ACCUM)
    ```

* `MapController.setPaintProperty` changes sample and particle paint on a layer that is already on the map: `sample.colorscale` (or `sample.colorScale`), `particle.density`, `particle.count`, `particle.size`, `particle.speed`, `particle.trails`, and `particle.trailsFade`. The legend follows a new color scale.

    ```kotlin
    controller.setPaintProperty(layerId, "sample.colorscale", myScale)
    controller.setPaintProperty(layerId, "particle.density", ParticleDensity.LOW)
    ```

* Change a particle layer's draw range without removing it. `setPaintProperty` accepts `sample.drawRange`, `sample.drawRange.min`, or `sample.drawRange.max`. On a sample layer, set `drawRange` before adding the layer. `BoundedRange.atLeast` and `BoundedRange.atMost` leave one end open; that end comes from the layer's data range.

    ```kotlin
    controller.setPaintProperty(layerId, "sample.drawRange", mphToMs(15.0)..mphToMs(40.0))
    ```

* Add any Xweather Raster Maps product as a layer with `MapController.addRasterLayer`, including codes that have no `LayerCode` entry. To adjust the paint first, build the source and layer with `WeatherService.makeRasterLayer` and add them yourself. See the [raster layer example](/mapsgl-android-sdk/examples/add-raster-layer).

    ```kotlin
    controller.addRasterLayer("radar-hybrid")
    ```

* Add the `alerts-short-fuse`, `power-lines`, `power-plants`, `power-generators`, `power-generator-boundaries`, `power-generator-centroids`, `precip-rate`, and `weather` layer codes.
* `MapController.setLayerFilter` changes a vector layer's filter on the map. Pass `null` to draw every feature again. See the [filter alerts example](/mapsgl-android-sdk/examples/filter-alerts).
* `GeoJSONSourceDescriptor.data` takes inline GeoJSON when you create the source. Setting `data` on the source after `addSource` still works.
* `MapController.onLayerError` reports a layer that could not be added or could not draw, with a reason, the layer code, and the driver's error text when a shader fails to compile. See [When a layer fails](/mapsgl-android-sdk/getting-started/weather-data#when-a-layer-fails).
* `AnimationOptions.shouldPauseWhileLoading` holds playback while the map is loading data, and `shouldResumeAfterLoading` (default `true`) resumes it when the load finishes.
* `BarLegend.equalWidth` gives every color cell the same width (default `true` on Android). `BarLegendLabels.centered` centers each label on its color cell, and `BarLegendLabels.allowOverlap` draws labels that would otherwise be dropped.
* `DataInspectorControl.showCoordinates` hides or shows the coordinate row.
* Add `Expression` builders for `now`, `toDate`, `toTime`, `toLocaleString`, `toUnit`, `regex`, `typeOf`, and `properties`. More of the MapsGL JS operator set evaluates on Android, including `coalesce`, `in`, `index-of`, `to-boolean`, `typeof`, `downcase` / `upcase`, and rounding, trigonometry, and logarithm math. `format` is still not evaluated.

### 🛠 Improvements

* New example pages for the day/night overlay, layer masking, map units, preloading animation data, temperature and wind-speed labels, draw range, timeline controls, and wind speed categories. The [examples](/mapsgl-android-sdk/examples) page lists every example.

### 🐞 Bug Fixes

* Minified release builds no longer strip your app's own `Log`, `System.out.println`, and `System.err.println` calls.
* `WeatherSource`, `SortDirection`, the unit helpers in `com.xweather.mapsgl.utils` (`FtoC`, `mphToMs`, and others), and the legend `Point` classes can be used again. `GlCapabilities.supportsParticleLayers` no longer throws `NoSuchMethodError`.
* A layer that cannot be added or drawn is logged in release builds, including a particle layer refused on a device below OpenGL ES 3.1 ([issue #39](https://github.com/vaisala-xweather/mapsgl-android-sdk/issues/39)).
* Preloading animation data no longer throws `IndexOutOfBoundsException`, and data-query text layers no longer crash the render thread.
* Particles outside a particle layer's `drawRange` are hidden. Previously every particle was drawn and the color scale was stretched across the range.
* Particle layers and wave and swell direction arrows honor their masks, so ocean particles and arrows stay on the water.
* A color scale with `interpolate = false` keeps a hard edge between stops, a stop below the layer's data range keeps its color, and an `interval` with interpolation on draws bands of that width.
* A fill layer's `filter` decides which features draw, and the data inspector uses that same filter. Two fill layers on one source no longer share geometry. A filter that matches nothing clears the layer.
* Road, boundary, and coastline layers draw only the features their filter selects, and layers that share a vector source no longer hide each other.
* Vector fills, lines, and circles draw only inside their own tile, so storm-cell cones and alert fills no longer stack or show ghost copies along tile edges.
* Setting `FillPaint.color` overrides the `COLOR` property on features such as alerts, and `fill.opacity` is honored.
* Paint changes apply to a particle layer that is already on the map, and removing that layer or changing a color scale frees its GPU memory.
* Layers that share a source no longer re-download each other's tiles, each tile interval downloads once, and off-screen radar tiles are not downloaded.
* Image raster layers animate with the timeline. Text labels no longer blink during playback, and they follow the timeline when their product is also on the map.
* Pausing or scrubbing the timeline loads the data for the time you land on.
* Adding a product that a `*-text` layer already samples shows its color fill.
* Severe alerts disappear once the timeline passes their expiry time.
* Encoded layers draw west of the antimeridian again, and GeoJSON labels show on both sides of it.
* Heatmaps, mean sea-level pressure contours, storm cells, fire icons, and air-quality station colors match MapsGL JS. Contained fires turn gray.
* Custom icon shaders written as `#version 300 es` run on every device.
* Wind barbs and arrows keep a constant size and even spacing, and no longer pop in at tile edges.
* The surface-pressure legend shows pressure units, and the radar legend shows one bar when every bar would be the same.
* Running out of room in the text atlas no longer freezes the map.
* Maximum and minimum operation layers no longer flicker during playback.
* The [API reference](/mapsgl-android-sdk/api-reference) includes `GlCapabilities` and the tile geometry types (`LatLonBounds`, `TileCoord`, and others) again, and `MapController` has its class description.

### ⚠️ Breaking Changes

* `UnitPressure.Millibars` now converts with a factor of 1 (it was 20), and `UnitPressure.InchesOfMercury` converts by the real millibars-per-inch-of-mercury factor. Pressure values you convert through these units change.
* `Expression.time` is deprecated. Use `Expression.mapTime`.
* `TileRequestOptions.params` is deprecated. It was never read; set `params` on the source descriptor instead.

## 1.7.1
*Oct 9, 2026*

### 🐞 Bug Fixes

* An encoded weather layer whose metadata cannot load no longer closes the app. That includes a cold start in airplane mode with a layer already enabled, such as wind ([issue #40](https://github.com/vaisala-xweather/mapsgl-android-sdk/issues/40)). The layer stays on the map without data. The first failure is reported on `MapController.onLayerError` as `MapsGLLayerError.Reason.RENDER_FAILED`, and the SDK retries the fetch. A later pan or zoom tries again. `addWeatherLayer` and `addLayer` are unchanged.

## 1.7.0
*Sep 25, 2026*

### ✨ Features

* Vector weather layers — alerts, lightning, hail, tropical cyclones, fires, earthquakes, and the rest — now animate with the map timeline and draw alongside encoded and particle layers. Existing `addWeatherLayer` and `addLayer` calls stay the same.
* Filter vector features by the timeline with `Expression.mapTime`. Built-in tropical tracks and convective outlooks already do this.

    ```kotlin
    layer.filter = Expression.and(
        listOf(
            Expression.equals(Expression.get("featureType"), "trackPoint"),
            Expression.lessThanOrEqual(Expression.get("timestamp"), Expression.mapTime),
        )
    )
    ```

* Add place-name layers: `place-city`, `place-country`, `place-state`, `place-neighborhood`, and `places`.
* Custom symbol icons can use a GLSL fragment shader on `IconPaint.shader`. Declare `precision highp float`. After changing icon paint on a layer that is already on the map, call `MapController.refreshGlVectorLayerPaint`.
* More of the JavaScript paint and expression set evaluates on Android, including fill and circle sort order, heatmap blur, color interpolation, and `Expression.has`.

### 🐞 Bug Fixes

* A shader that fails to compile no longer closes the app. The layer is turned off and the driver's message is logged. Particle layers require OpenGL ES 3.1 ([issue #39](https://github.com/vaisala-xweather/mapsgl-android-sdk/issues/39)).
* The HTML API reference is no longer packaged inside the SDK, so it is no longer copied into your app ([issue #38](https://github.com/vaisala-xweather/mapsgl-android-sdk/issues/38)).
* Animated symbol shaders and icon spin stay smooth on devices that have been running for a long time.
* Tropical tracks, forecast cones, and icons wrap correctly across the dateline, and forecast-error cones are filled.
* Place labels no longer collide, flicker, drift, or disappear while panning and zooming.
* Vector animation no longer freezes, flashes, or leaves gaps while panning, zooming, or looping.
* Hail-threat polygons stay in the right category as the timeline moves.
* Circle outlines draw in the right order and no longer hide neighboring fills.
* Encoded layers cover both sides of the antimeridian, and `sample.meld` is honored during playback.
* The loading indicator tracks vector and raster loads, and playback no longer freezes while a vector layer is on the map.
* Radar colors for rain, snow, and mixed precipitation are updated.
* Tropical icons and outlines are closer to the JavaScript SDK.

### ⚠️ Breaking Changes

* `no.ecc.vectortile:java-vector-tile` is no longer required. Remove that dependency and the `https://maven.ecc.no/releases` repository if you added them. Also remove any `protobuf-java` exclusion or `-dontwarn` rules you added for it.
* If you read raw vector-tile features from `VectorData.rawFeatures` or `MapboxVectorFeature.from`, import `com.xweather.mapsgl.mvt` instead of `no.ecc.vectortile` and JTS. Property names such as `coordinates` and `exteriorRing` are unchanged. `addWeatherLayer` and `addLayer` are unaffected.

## 1.6.1
*Jul 30, 2026*

### ✨ Features

* Mask a layer to land, water, or to other layers on the map. `LayerMasks.land()` and `LayerMasks.water()` are the shorthands. The `useGlStencilMask` switch has been removed; a mask is applied whenever the layer sets one.

    ```kotlin
    val temperature = mapController.getConfigForCode(LayerCode.TEMPERATURES)
    temperature.layer.layerMask = LayerMasks.land()
    mapController.addWeatherLayer(temperature)
    ```

* On a long timeline, playback starts once about half the frames are ready, then switches to the full set at the next loop. The loading indicator covers the whole download.
* Weather layers have data ready sooner after you pan or zoom.
* The data inspector closes when its point scrolls off the map.

### 🐞 Bug Fixes

* Fix a crash when adding a weather layer ([issue #35](https://github.com/vaisala-xweather/mapsgl-android-sdk/issues/35)).
* Adding and removing layers no longer leaves the previous tiles on screen.
* Timeline playback resumes after you extend the range, holds the current frame when paused, and does not download extra tiles while paused or scrubbing.
* Wind barbs and arrows no longer jitter between timeline frames.
* Maritime water masks and marine land masks draw correctly.
* The data inspector hides zero precipitation, drops duplicate rows, and stays on screen at the top and bottom edges of the map.
* Vector wind draws again.
* Dark legends, contour spacing, and `drawRange` match the expected scale.
* Precipitation and particle layers stay stable while you pan.

## 1.6.0
*Apr 23, 2026*

### ✨ Features

* Add maritime direction layers such as `wave-dir` and `swell-dir`, with arrows that stay on the water and play smoothly on the timeline.

    ```kotlin
    mapController.addWeatherLayer(mapController.getConfigForCode(LayerCode.WAVE_DIR))
    ```

* `MapController.onLoadProgress` reports `total`, `completed`, `failed`, and `cancelled` in release builds.

    ```kotlin
    mapController.onLoadProgress.observe(this) { progress ->
        val label = "${progress.completed} / ${progress.total}"
    }
    ```

### 🐞 Bug Fixes

* Tapping empty map clears the data inspector, and repeated taps no longer pile up old results ([issue #31](https://github.com/vaisala-xweather/mapsgl-android-sdk/issues/31)).
* Precipitation values in the data inspector and legend match the JavaScript SDK.
* The loading indicator matches the JavaScript and iOS SDKs, including while textures are still binding.
* Alerts keep updating after the layer is removed and added again.
* Removing a gridded layer while it is still downloading no longer leaves the loading indicator stuck.
* Encoded tiles and the radar legend handle missing values and bar labels correctly.
* Wind barbs and arrows scale with screen density.
* The camera stays aligned at low pitch, and gridded animation stays correct across the dateline and across multiple world copies.

## 1.5.0
*Mar 27, 2026*

### ✨ Features

* Add contour layers, including mean sea level pressure, temperature, and wind speed.
* Call `MapController.preloadAnimationData()` to load the visible animation before playback starts. `animationOptions.shouldPreloadData` does this automatically.

### 🐞 Bug Fixes

* Encoded tiles meet cleanly at their edges, including at zoom level 1.
* The data inspector works on contour layers before playback has started.
* Newly active fires use the correct colors.
* Wind-speed contours and their legends use the right range.

## 1.4.0
*Mar 3, 2026*

### ✨ Features

* Add a legend control. Supported weather layers show their legend when they are on the map. See [Legends](/mapsgl-android-sdk/getting-started/legends).

### 🐞 Bug Fixes

* The loading indicator no longer stays on after loading has finished ([issue #27](https://github.com/vaisala-xweather/mapsgl-android-sdk/issues/27)).

## 1.3.1
*Jan 15, 2026*

### 🐞 Bug Fixes

* Particle layers no longer glitch after you move the timeline ([issue #24](https://github.com/vaisala-xweather/mapsgl-apple-sdk/issues/24)).
* Precipitation colors are corrected.

## 1.3.0
*Dec 10, 2025*

### ✨ Features

* Add the data inspector. Tap the map to read the weather value at that point. Supported layers include a formatted presentation. See [Data inspector](/mapsgl-android-sdk/controls/data-inspector).
* Query features with `MapController.query`.

### 🐞 Bug Fixes

* Particle layers no longer disappear at some zoom levels.
* The fires layer includes its data.

## 1.2.5
*Nov 7, 2025*

### 🐞 Bug Fixes

* Layers appear reliably when added.
* The map no longer gets stuck in a loading state.

## 1.2.4
*Sep 24, 2025*

### ✨ Features

* Maritime layers include a land mask. The mask uses the Mapbox style's background color.

### 🐞 Bug Fixes

* Timeline animation is more stable.
* Vector layers stay on the map after you change the Mapbox style.
* Radar keeps its snow colors after the layer is removed and added again.

## 1.2.3
*Jul 31, 2025*

### ✨ Features

* Wave and swell particles can be drawn as rectangles.

### 🐞 Bug Fixes

* Fix a crash from repeatedly adding and removing layers.

### ⚠️ Breaking Changes

* Particle `size` is a `Size`, not a `Double`. A square particle takes one number: `size = Size(4)`.

## 1.2.2
*Jul 11, 2025*

### 🐞 Bug Fixes

* Fix a crash when the device has no network at startup.
* Time zones with a positive offset no longer produce errors.

## 1.2.1
*Jul 10, 2025*

### 🐞 Bug Fixes

* Fix a crash when adding layers during startup.

## 1.2.0
*Jun 27, 2025*

### ✨ Features

* Add vector layers: fill, line, circle, heatmap, symbol, and text, including admin boundaries.
* Style those layers from feature properties.
* A GeoJSON source can be created from a GeoJSON string.

### 🐞 Bug Fixes

* Radar shows mixed precipitation as well as rain.

## 1.2.0-beta.1
*Jun 18, 2025*

### ✨ Features

* First support for vector-tile and GeoJSON layers, and for data-driven vector paint.
* More than 80 additional weather layers.
* Encoded layers are closer in appearance to the JavaScript SDK.

## 1.1.0
*May 23, 2025*

### ✨ Features

* Add timeline animation for the supported weather layers.

### 🐞 Bug Fixes

* Session tokens refresh when they expire during a session.
* Particle layers keep a consistent density as you zoom, and large particles are round.

## 1.1.0-beta.2
*Apr 30, 2025*

### 🐞 Bug Fixes

* Panning, zooming, and timeline playback are smoother.
* Snow depth and air quality show the correct historical intervals.
* Particle layers cover multiple world copies and keep a consistent density as you zoom.

## 1.1.0-beta.1
*Apr 16, 2025*

### ✨ Features

* First support for the map timeline. Supported weather layers can animate.

## 1.0.1
*Nov 22, 2024*

### 🐞 Bug Fixes

* Radar uses separate colors for rain, snow, and mixed precipitation.
* `WeatherService.WavePeriods`, `WeatherService.AirQualityIndexCategories`, and `WeatherService.SwellPeriods3` return the layer you asked for.

## 1.0.0
*Oct 29, 2024*

### ✨ Features

* Particle layers can be styled.
* The map handles screen rotation.

### 🐞 Bug Fixes

* Scrolling and zooming are smoother, including across the antimeridian and in landscape with several world copies.
* Use Mapbox Maps SDK 11.3.0 or newer.
* Colors for precipitation, ocean currents, and snow depth are updated.

## 1.0.0-beta.2
*Aug 20, 2024*

### ✨ Features

* Add wind particles, maritime and air-quality layers, snow depth, and wind gusts.
* The map handles screen rotation.

### 🐞 Bug Fixes

* Tiles load when the map opens past the maximum data zoom.
* Color scales are closer to the JavaScript SDK.

## 1.0.0-beta.1
*Jul 1, 2024*

* First beta. Raster and encoded weather layers on Mapbox.
