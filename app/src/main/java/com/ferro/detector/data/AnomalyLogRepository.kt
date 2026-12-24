package com.ferro.detector.data

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

class AnomalyLogRepository(context: Context) {
    private val prefs = context.getSharedPreferences("ferro_anomaly_logs_v1", Context.MODE_PRIVATE)
    private val key = "entries"

    fun loadLogs(): List<AnomalyLogEntry> {
        val raw = prefs.getString(key, null) ?: return defaultSampleLogs()
        return runCatching {
            val arr = JSONArray(raw)
            buildList(arr.length()) {
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    val sparkArr = o.optJSONArray("sparkline") ?: JSONArray()
                    val spark = List(sparkArr.length()) { idx -> sparkArr.optDouble(idx, 0.0).toFloat() }
                    val modeName = o.optString("mode", DetectionMode.FERROUS.name)
                    val mode = DetectionMode.entries.firstOrNull { it.name == modeName } ?: DetectionMode.FERROUS
                    add(
                        AnomalyLogEntry(
                            id = o.getString("id"),
                            label = o.optString("label", "Anomaly"),
                            note = o.optString("note", ""),
                            peakUt = o.optDouble("peakUt", 0.0).toFloat(),
                            deltaUt = o.optDouble("deltaUt", 0.0).toFloat(),
                            x = o.optDouble("x", 0.0).toFloat(),
                            y = o.optDouble("y", 0.0).toFloat(),
                            z = o.optDouble("z", 0.0).toFloat(),
                            mode = mode,
                            timestampMs = o.optLong("timestampMs", System.currentTimeMillis()),
                            sparkline = spark
                        )
                    )
                }
            }
        }.getOrElse { defaultSampleLogs() }
    }

    fun saveLogs(entries: List<AnomalyLogEntry>) {
        val arr = JSONArray()
        entries.take(50).forEach { e ->
            val o = JSONObject().apply {
                put("id", e.id)
                put("label", e.label)
                put("note", e.note)
                put("peakUt", e.peakUt.toDouble())
                put("deltaUt", e.deltaUt.toDouble())
                put("x", e.x.toDouble())
                put("y", e.y.toDouble())
                put("z", e.z.toDouble())
                put("mode", e.mode.name)
                put("timestampMs", e.timestampMs)
                put("sparkline", JSONArray().apply { e.sparkline.forEach { put(it.toDouble()) } })
            }
            arr.put(o)
        }
        prefs.edit().putString(key, arr.toString()).apply()
    }

    companion object {
        fun defaultSampleLogs(): List<AnomalyLogEntry> {
            val now = System.currentTimeMillis()
            return listOf(
                AnomalyLogEntry(
                    id = "seed-1",
                    label = "North Wall Rebar",
                    note = "Vertical reinforcement bar, 18 mm behind plaster",
                    peakUt = 148.6f,
                    deltaUt = 102.9f,
                    x = 64.2f,
                    y = -58.4f,
                    z = 119.5f,
                    mode = DetectionMode.FERROUS,
                    timestampMs = now - 3_600_000L * 2,
                    sparkline = listOf(45f, 46f, 52f, 74f, 112f, 148f, 142f, 98f, 67f, 51f, 47f, 46f)
                ),
                AnomalyLogEntry(
                    id = "seed-2",
                    label = "Drywall Fastener",
                    note = "Consistent nail head spacing at 40 cm",
                    peakUt = 72.4f,
                    deltaUt = 26.8f,
                    x = 18.0f,
                    y = -11.6f,
                    z = 69.1f,
                    mode = DetectionMode.STUD,
                    timestampMs = now - 3_600_000L * 5,
                    sparkline = listOf(45f, 45f, 46f, 49f, 58f, 72f, 65f, 52f, 47f, 45f, 46f, 45f)
                ),
                AnomalyLogEntry(
                    id = "seed-3",
                    label = "Conduit Junction",
                    note = "Active 50 Hz harmonic buzz detected",
                    peakUt = 184.2f,
                    deltaUt = 138.4f,
                    x = -92.5f,
                    y = 84.0f,
                    z = 135.2f,
                    mode = DetectionMode.EM_FIELD,
                    timestampMs = now - 3_600_000L * 19,
                    sparkline = listOf(47f, 62f, 88f, 121f, 159f, 184f, 177f, 168f, 144f, 102f, 71f, 52f)
                )
            )
        }
    }
}
