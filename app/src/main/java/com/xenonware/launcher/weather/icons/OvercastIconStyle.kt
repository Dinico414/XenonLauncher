package com.xenonware.launcher.weather.icons

import androidx.annotation.DrawableRes
import com.xenonware.launcher.R
import com.xenonware.launcher.weather.model.WeatherCondition

/**
 * Overcast's weather icon library, ported into the launcher.
 *
 * Every distinct picture a style has to provide. Day and night differ only for clear and
 * partly cloudy skies.
 */
enum class WeatherIconSlot {
    CLEAR_DAY,
    CLEAR_NIGHT,
    PARTLY_CLOUDY_DAY,
    PARTLY_CLOUDY_NIGHT,
    CLOUDY,
    FOG,
    DRIZZLE,
    RAIN,
    HEAVY_RAIN,
    SLEET,
    SNOW,
    HAIL,
    THUNDERSTORM,
    ;

    companion object {
        fun of(condition: WeatherCondition, isDay: Boolean): WeatherIconSlot = when (condition) {
            WeatherCondition.CLEAR -> if (isDay) CLEAR_DAY else CLEAR_NIGHT
            WeatherCondition.PARTLY_CLOUDY -> if (isDay) PARTLY_CLOUDY_DAY else PARTLY_CLOUDY_NIGHT
            WeatherCondition.CLOUDY, WeatherCondition.UNKNOWN -> CLOUDY
            WeatherCondition.FOG -> FOG
            WeatherCondition.DRIZZLE -> DRIZZLE
            WeatherCondition.RAIN -> RAIN
            WeatherCondition.HEAVY_RAIN -> HEAVY_RAIN
            WeatherCondition.SLEET -> SLEET
            WeatherCondition.SNOW -> SNOW
            WeatherCondition.HAIL -> HAIL
            WeatherCondition.THUNDERSTORM -> THUNDERSTORM
        }
    }
}

/**
 * Tintable styles are single-colour glyphs drawn in the palette accent; the rest keep their own
 * colours. Resource ids are the `oc_`-prefixed copies of Overcast's own drawables.
 */
enum class OvercastIconStyle(
    val id: String,
    val label: String,
    val tintable: Boolean,
    private val icons: Map<WeatherIconSlot, Int>,
) {
    ROUNDED(
        "rounded",
        "Rounded",
        true,
        mapOf(
            WeatherIconSlot.CLEAR_DAY to R.drawable.oc_rounded_sunny_24,
            WeatherIconSlot.CLEAR_NIGHT to R.drawable.oc_rounded_bedtime_24,
            WeatherIconSlot.PARTLY_CLOUDY_DAY to R.drawable.oc_rounded_partly_cloudy_day_24,
            WeatherIconSlot.PARTLY_CLOUDY_NIGHT to R.drawable.oc_rounded_partly_cloudy_night_24,
            WeatherIconSlot.CLOUDY to R.drawable.oc_rounded_cloud_24,
            WeatherIconSlot.FOG to R.drawable.oc_rounded_foggy_24,
            WeatherIconSlot.DRIZZLE to R.drawable.oc_rounded_rainy_light_24,
            WeatherIconSlot.RAIN to R.drawable.oc_rounded_rainy_24,
            WeatherIconSlot.HEAVY_RAIN to R.drawable.oc_rounded_rainy_heavy_24,
            WeatherIconSlot.SLEET to R.drawable.oc_rounded_rainy_snow_24,
            WeatherIconSlot.SNOW to R.drawable.oc_rounded_weather_snowy_24,
            WeatherIconSlot.HAIL to R.drawable.oc_rounded_weather_hail_24,
            WeatherIconSlot.THUNDERSTORM to R.drawable.oc_rounded_thunderstorm_24,
        ),
    ),
    FILLED(
        "filled",
        "Filled",
        true,
        mapOf(
            WeatherIconSlot.CLEAR_DAY to R.drawable.oc_filled_sunny_24,
            WeatherIconSlot.CLEAR_NIGHT to R.drawable.oc_filled_bedtime_24,
            WeatherIconSlot.PARTLY_CLOUDY_DAY to R.drawable.oc_filled_partly_cloudy_day_24,
            WeatherIconSlot.PARTLY_CLOUDY_NIGHT to R.drawable.oc_filled_partly_cloudy_night_24,
            WeatherIconSlot.CLOUDY to R.drawable.oc_filled_cloud_24,
            WeatherIconSlot.FOG to R.drawable.oc_filled_foggy_24,
            WeatherIconSlot.DRIZZLE to R.drawable.oc_filled_rainy_light_24,
            WeatherIconSlot.RAIN to R.drawable.oc_filled_rainy_24,
            WeatherIconSlot.HEAVY_RAIN to R.drawable.oc_filled_rainy_heavy_24,
            WeatherIconSlot.SLEET to R.drawable.oc_filled_rainy_snow_24,
            WeatherIconSlot.SNOW to R.drawable.oc_filled_weather_snowy_24,
            WeatherIconSlot.HAIL to R.drawable.oc_filled_weather_hail_24,
            WeatherIconSlot.THUNDERSTORM to R.drawable.oc_filled_thunderstorm_24,
        ),
    ),
    METEOCONS(
        "meteocons",
        "Meteocons",
        false,
        mapOf(
            WeatherIconSlot.CLEAR_DAY to R.drawable.oc_meteocons_clear_day,
            WeatherIconSlot.CLEAR_NIGHT to R.drawable.oc_meteocons_clear_night,
            WeatherIconSlot.PARTLY_CLOUDY_DAY to R.drawable.oc_meteocons_partly_cloudy_day,
            WeatherIconSlot.PARTLY_CLOUDY_NIGHT to R.drawable.oc_meteocons_partly_cloudy_night,
            WeatherIconSlot.CLOUDY to R.drawable.oc_meteocons_cloudy,
            WeatherIconSlot.FOG to R.drawable.oc_meteocons_fog,
            WeatherIconSlot.DRIZZLE to R.drawable.oc_meteocons_drizzle,
            WeatherIconSlot.RAIN to R.drawable.oc_meteocons_rain,
            WeatherIconSlot.HEAVY_RAIN to R.drawable.oc_meteocons_heavy_rain,
            WeatherIconSlot.SLEET to R.drawable.oc_meteocons_sleet,
            WeatherIconSlot.SNOW to R.drawable.oc_meteocons_snow,
            WeatherIconSlot.HAIL to R.drawable.oc_meteocons_hail,
            WeatherIconSlot.THUNDERSTORM to R.drawable.oc_meteocons_thunderstorm,
        ),
    ),
    WEATHER_ICONS(
        "weather_icons",
        "Weather Icons",
        true,
        mapOf(
            WeatherIconSlot.CLEAR_DAY to R.drawable.oc_wi_day_sunny,
            WeatherIconSlot.CLEAR_NIGHT to R.drawable.oc_wi_night_clear,
            WeatherIconSlot.PARTLY_CLOUDY_DAY to R.drawable.oc_wi_day_cloudy,
            WeatherIconSlot.PARTLY_CLOUDY_NIGHT to R.drawable.oc_wi_night_alt_cloudy,
            WeatherIconSlot.CLOUDY to R.drawable.oc_wi_cloudy,
            WeatherIconSlot.FOG to R.drawable.oc_wi_fog,
            WeatherIconSlot.DRIZZLE to R.drawable.oc_wi_sprinkle,
            WeatherIconSlot.RAIN to R.drawable.oc_wi_rain,
            WeatherIconSlot.HEAVY_RAIN to R.drawable.oc_wi_rain_wind,
            WeatherIconSlot.SLEET to R.drawable.oc_wi_sleet,
            WeatherIconSlot.SNOW to R.drawable.oc_wi_snow,
            WeatherIconSlot.HAIL to R.drawable.oc_wi_hail,
            WeatherIconSlot.THUNDERSTORM to R.drawable.oc_wi_thunderstorm,
        ),
    ),
    FLUENT_3D(
        "fluent_3d",
        "Fluent 3D",
        false,
        mapOf(
            WeatherIconSlot.CLEAR_DAY to R.drawable.oc_fluent3d_clear_day,
            WeatherIconSlot.CLEAR_NIGHT to R.drawable.oc_fluent3d_clear_night,
            WeatherIconSlot.PARTLY_CLOUDY_DAY to R.drawable.oc_fluent3d_partly_cloudy_day,
            WeatherIconSlot.PARTLY_CLOUDY_NIGHT to R.drawable.oc_fluent3d_partly_cloudy_night,
            WeatherIconSlot.CLOUDY to R.drawable.oc_fluent3d_cloudy,
            WeatherIconSlot.FOG to R.drawable.oc_fluent3d_fog,
            WeatherIconSlot.DRIZZLE to R.drawable.oc_fluent3d_drizzle,
            WeatherIconSlot.RAIN to R.drawable.oc_fluent3d_rain,
            WeatherIconSlot.HEAVY_RAIN to R.drawable.oc_fluent3d_heavy_rain,
            WeatherIconSlot.SLEET to R.drawable.oc_fluent3d_sleet,
            WeatherIconSlot.SNOW to R.drawable.oc_fluent3d_snow,
            WeatherIconSlot.HAIL to R.drawable.oc_fluent3d_hail,
            WeatherIconSlot.THUNDERSTORM to R.drawable.oc_fluent3d_thunderstorm,
        ),
    ),
    NOTO_3D(
        "noto_3d",
        "Noto 3D",
        false,
        mapOf(
            WeatherIconSlot.CLEAR_DAY to R.drawable.oc_noto3d_clear_day,
            WeatherIconSlot.CLEAR_NIGHT to R.drawable.oc_noto3d_clear_night,
            WeatherIconSlot.PARTLY_CLOUDY_DAY to R.drawable.oc_noto3d_partly_cloudy_day,
            WeatherIconSlot.PARTLY_CLOUDY_NIGHT to R.drawable.oc_noto3d_partly_cloudy_night,
            WeatherIconSlot.CLOUDY to R.drawable.oc_noto3d_cloudy,
            WeatherIconSlot.FOG to R.drawable.oc_noto3d_fog,
            WeatherIconSlot.DRIZZLE to R.drawable.oc_noto3d_drizzle,
            WeatherIconSlot.RAIN to R.drawable.oc_noto3d_rain,
            WeatherIconSlot.HEAVY_RAIN to R.drawable.oc_noto3d_heavy_rain,
            WeatherIconSlot.SLEET to R.drawable.oc_noto3d_sleet,
            WeatherIconSlot.SNOW to R.drawable.oc_noto3d_snow,
            WeatherIconSlot.HAIL to R.drawable.oc_noto3d_hail,
            WeatherIconSlot.THUNDERSTORM to R.drawable.oc_noto3d_thunderstorm,
        ),
    ),
    PHOSPHOR(
        "phosphor",
        "Phosphor",
        true,
        mapOf(
            WeatherIconSlot.CLEAR_DAY to R.drawable.oc_ph_clear_day,
            WeatherIconSlot.CLEAR_NIGHT to R.drawable.oc_ph_clear_night,
            WeatherIconSlot.PARTLY_CLOUDY_DAY to R.drawable.oc_ph_partly_cloudy_day,
            WeatherIconSlot.PARTLY_CLOUDY_NIGHT to R.drawable.oc_ph_partly_cloudy_night,
            WeatherIconSlot.CLOUDY to R.drawable.oc_ph_cloudy,
            WeatherIconSlot.FOG to R.drawable.oc_ph_fog,
            WeatherIconSlot.DRIZZLE to R.drawable.oc_ph_drizzle,
            WeatherIconSlot.RAIN to R.drawable.oc_ph_rain,
            WeatherIconSlot.HEAVY_RAIN to R.drawable.oc_ph_heavy_rain,
            WeatherIconSlot.SLEET to R.drawable.oc_ph_sleet,
            WeatherIconSlot.SNOW to R.drawable.oc_ph_snow,
            WeatherIconSlot.HAIL to R.drawable.oc_ph_hail,
            WeatherIconSlot.THUNDERSTORM to R.drawable.oc_ph_thunderstorm,
        ),
    ),
    TABLER(
        "tabler",
        "Tabler",
        true,
        mapOf(
            WeatherIconSlot.CLEAR_DAY to R.drawable.oc_tb_clear_day,
            WeatherIconSlot.CLEAR_NIGHT to R.drawable.oc_tb_clear_night,
            WeatherIconSlot.PARTLY_CLOUDY_DAY to R.drawable.oc_tb_partly_cloudy_day,
            WeatherIconSlot.PARTLY_CLOUDY_NIGHT to R.drawable.oc_tb_partly_cloudy_night,
            WeatherIconSlot.CLOUDY to R.drawable.oc_tb_cloudy,
            WeatherIconSlot.FOG to R.drawable.oc_tb_fog,
            WeatherIconSlot.DRIZZLE to R.drawable.oc_tb_drizzle,
            WeatherIconSlot.RAIN to R.drawable.oc_tb_rain,
            WeatherIconSlot.HEAVY_RAIN to R.drawable.oc_tb_heavy_rain,
            WeatherIconSlot.SLEET to R.drawable.oc_tb_sleet,
            WeatherIconSlot.SNOW to R.drawable.oc_tb_snow,
            WeatherIconSlot.HAIL to R.drawable.oc_tb_hail,
            WeatherIconSlot.THUNDERSTORM to R.drawable.oc_tb_thunderstorm,
        ),
    ),
    ;

    @DrawableRes
    fun icon(slot: WeatherIconSlot): Int = icons.getValue(slot)

    @DrawableRes
    fun icon(condition: WeatherCondition, isDay: Boolean): Int = icon(WeatherIconSlot.of(condition, isDay))

    companion object {
        val Default = ROUNDED

        fun fromId(id: String?): OvercastIconStyle = entries.firstOrNull { it.id == id } ?: Default
    }
}

/** The small glyphs on the detail tiles. Packs without a dedicated glyph reuse a neighbouring one. */
enum class WeatherDetailSlot {
    HUMIDITY,
    WIND,
    GUSTS,
    RAIN_CHANCE,
    PRECIPITATION,
    UV,
    PRESSURE,
    VISIBILITY,
    DEW_POINT,
    CLOUD_COVER,
    TEMPERATURE,
}

@DrawableRes
fun OvercastIconStyle.detailIcon(slot: WeatherDetailSlot): Int = when (this) {
    OvercastIconStyle.ROUNDED -> when (slot) {
        WeatherDetailSlot.HUMIDITY -> R.drawable.oc_rounded_water_drop_24
        WeatherDetailSlot.WIND -> R.drawable.oc_rounded_air_24
        WeatherDetailSlot.GUSTS -> R.drawable.oc_rounded_air_24
        WeatherDetailSlot.RAIN_CHANCE -> R.drawable.oc_rounded_rainy_24
        WeatherDetailSlot.PRECIPITATION -> R.drawable.oc_rounded_rainy_24
        WeatherDetailSlot.UV -> R.drawable.oc_rounded_wb_sunny_24
        WeatherDetailSlot.TEMPERATURE -> R.drawable.oc_rounded_thermostat_24
        WeatherDetailSlot.PRESSURE -> R.drawable.oc_rounded_cloud_24
        WeatherDetailSlot.VISIBILITY -> R.drawable.oc_rounded_visibility_24
        WeatherDetailSlot.DEW_POINT -> R.drawable.oc_rounded_water_drop_24
        WeatherDetailSlot.CLOUD_COVER -> R.drawable.oc_rounded_cloud_24
    }
    OvercastIconStyle.FILLED -> when (slot) {
        WeatherDetailSlot.HUMIDITY -> R.drawable.oc_filled_water_drop_24
        WeatherDetailSlot.WIND -> R.drawable.oc_filled_air_24
        WeatherDetailSlot.GUSTS -> R.drawable.oc_filled_air_24
        WeatherDetailSlot.RAIN_CHANCE -> R.drawable.oc_filled_rainy_24
        WeatherDetailSlot.PRECIPITATION -> R.drawable.oc_filled_rainy_24
        WeatherDetailSlot.UV -> R.drawable.oc_filled_wb_sunny_24
        WeatherDetailSlot.TEMPERATURE -> R.drawable.oc_filled_wb_sunny_24
        WeatherDetailSlot.PRESSURE -> R.drawable.oc_filled_cloud_24
        WeatherDetailSlot.VISIBILITY -> R.drawable.oc_filled_visibility_24
        WeatherDetailSlot.DEW_POINT -> R.drawable.oc_filled_water_drop_24
        WeatherDetailSlot.CLOUD_COVER -> R.drawable.oc_filled_cloud_24
    }
    OvercastIconStyle.METEOCONS -> when (slot) {
        WeatherDetailSlot.HUMIDITY -> R.drawable.oc_meteocons_d_humidity
        WeatherDetailSlot.WIND -> R.drawable.oc_meteocons_d_wind
        WeatherDetailSlot.GUSTS -> R.drawable.oc_meteocons_d_gusts
        WeatherDetailSlot.RAIN_CHANCE -> R.drawable.oc_meteocons_d_rain_chance
        WeatherDetailSlot.PRECIPITATION -> R.drawable.oc_meteocons_d_precipitation
        WeatherDetailSlot.UV -> R.drawable.oc_meteocons_d_uv
        WeatherDetailSlot.TEMPERATURE -> R.drawable.oc_meteocons_d_uv
        WeatherDetailSlot.PRESSURE -> R.drawable.oc_meteocons_d_pressure
        WeatherDetailSlot.VISIBILITY -> R.drawable.oc_meteocons_d_visibility
        WeatherDetailSlot.DEW_POINT -> R.drawable.oc_meteocons_d_dew_point
        WeatherDetailSlot.CLOUD_COVER -> R.drawable.oc_meteocons_cloudy
    }
    OvercastIconStyle.WEATHER_ICONS -> when (slot) {
        WeatherDetailSlot.HUMIDITY -> R.drawable.oc_wi_d_humidity
        WeatherDetailSlot.WIND -> R.drawable.oc_wi_d_wind
        WeatherDetailSlot.GUSTS -> R.drawable.oc_wi_d_gusts
        WeatherDetailSlot.RAIN_CHANCE -> R.drawable.oc_wi_d_rain_chance
        WeatherDetailSlot.PRECIPITATION -> R.drawable.oc_wi_d_precipitation
        WeatherDetailSlot.UV -> R.drawable.oc_wi_d_uv
        WeatherDetailSlot.TEMPERATURE -> R.drawable.oc_wi_d_uv
        WeatherDetailSlot.PRESSURE -> R.drawable.oc_wi_d_pressure
        WeatherDetailSlot.VISIBILITY -> R.drawable.oc_wi_d_visibility
        WeatherDetailSlot.DEW_POINT -> R.drawable.oc_wi_d_dew_point
        WeatherDetailSlot.CLOUD_COVER -> R.drawable.oc_wi_d_cloud_cover
    }
    OvercastIconStyle.FLUENT_3D -> when (slot) {
        WeatherDetailSlot.HUMIDITY -> R.drawable.oc_fluent3d_d_humidity
        WeatherDetailSlot.WIND -> R.drawable.oc_fluent3d_d_wind
        WeatherDetailSlot.GUSTS -> R.drawable.oc_fluent3d_d_gusts
        WeatherDetailSlot.RAIN_CHANCE -> R.drawable.oc_fluent3d_heavy_rain
        WeatherDetailSlot.PRECIPITATION -> R.drawable.oc_fluent3d_rain
        WeatherDetailSlot.UV -> R.drawable.oc_fluent3d_clear_day
        WeatherDetailSlot.TEMPERATURE -> R.drawable.oc_fluent3d_clear_day
        WeatherDetailSlot.PRESSURE -> R.drawable.oc_fluent3d_d_pressure
        WeatherDetailSlot.VISIBILITY -> R.drawable.oc_fluent3d_d_visibility
        WeatherDetailSlot.DEW_POINT -> R.drawable.oc_fluent3d_d_dew_point
        WeatherDetailSlot.CLOUD_COVER -> R.drawable.oc_fluent3d_cloudy
    }
    OvercastIconStyle.NOTO_3D -> when (slot) {
        WeatherDetailSlot.HUMIDITY -> R.drawable.oc_noto3d_d_humidity
        WeatherDetailSlot.WIND -> R.drawable.oc_noto3d_d_wind
        WeatherDetailSlot.GUSTS -> R.drawable.oc_noto3d_d_gusts
        WeatherDetailSlot.RAIN_CHANCE -> R.drawable.oc_noto3d_heavy_rain
        WeatherDetailSlot.PRECIPITATION -> R.drawable.oc_noto3d_rain
        WeatherDetailSlot.UV -> R.drawable.oc_noto3d_clear_day
        WeatherDetailSlot.TEMPERATURE -> R.drawable.oc_noto3d_clear_day
        WeatherDetailSlot.PRESSURE -> R.drawable.oc_noto3d_d_pressure
        WeatherDetailSlot.VISIBILITY -> R.drawable.oc_noto3d_d_visibility
        WeatherDetailSlot.DEW_POINT -> R.drawable.oc_noto3d_d_dew_point
        WeatherDetailSlot.CLOUD_COVER -> R.drawable.oc_noto3d_cloudy
    }
    OvercastIconStyle.PHOSPHOR -> when (slot) {
        WeatherDetailSlot.HUMIDITY -> R.drawable.oc_ph_d_humidity
        WeatherDetailSlot.WIND -> R.drawable.oc_ph_d_wind
        WeatherDetailSlot.GUSTS -> R.drawable.oc_ph_d_wind
        WeatherDetailSlot.RAIN_CHANCE -> R.drawable.oc_ph_heavy_rain
        WeatherDetailSlot.PRECIPITATION -> R.drawable.oc_ph_rain
        WeatherDetailSlot.UV -> R.drawable.oc_ph_clear_day
        WeatherDetailSlot.TEMPERATURE -> R.drawable.oc_ph_clear_day
        WeatherDetailSlot.PRESSURE -> R.drawable.oc_ph_d_pressure
        WeatherDetailSlot.VISIBILITY -> R.drawable.oc_ph_d_visibility
        WeatherDetailSlot.DEW_POINT -> R.drawable.oc_ph_d_dew_point
        WeatherDetailSlot.CLOUD_COVER -> R.drawable.oc_ph_cloudy
    }
    OvercastIconStyle.TABLER -> when (slot) {
        WeatherDetailSlot.HUMIDITY -> R.drawable.oc_tb_d_humidity
        WeatherDetailSlot.WIND -> R.drawable.oc_tb_d_wind
        WeatherDetailSlot.GUSTS -> R.drawable.oc_tb_d_wind
        WeatherDetailSlot.RAIN_CHANCE -> R.drawable.oc_tb_heavy_rain
        WeatherDetailSlot.PRECIPITATION -> R.drawable.oc_tb_rain
        WeatherDetailSlot.UV -> R.drawable.oc_tb_clear_day
        WeatherDetailSlot.TEMPERATURE -> R.drawable.oc_tb_clear_day
        WeatherDetailSlot.PRESSURE -> R.drawable.oc_tb_d_pressure
        WeatherDetailSlot.VISIBILITY -> R.drawable.oc_tb_d_visibility
        WeatherDetailSlot.DEW_POINT -> R.drawable.oc_tb_d_dew_point
        WeatherDetailSlot.CLOUD_COVER -> R.drawable.oc_tb_cloudy
    }
}
