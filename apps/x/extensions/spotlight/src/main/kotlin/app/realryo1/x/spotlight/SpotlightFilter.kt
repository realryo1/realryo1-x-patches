// SPDX-FileCopyrightText: 2026 realryo1
// SPDX-License-Identifier: AGPL-3.0-or-later

@file:JvmName("SpotlightFilter")

package app.realryo1.x.spotlight

import app.reseam.runtime.Export
import java.util.Locale
import java.util.regex.Pattern

// reseam-patches anchors its own conditions on "WHERE timeline_id = ?" and puts them before it, so
// this filter goes after the comparison instead: either rewrite can run first and both still apply.
private val timelineId = Pattern.compile("(?<![\\w.])(t\\.)?timeline_id = \\?")

// The spotlight leaves promoted_metadata unset and keeps its promotion inside the entry data. It
// names its client event component, and some versions serve it under a superhero- entry id.
private fun conditions(alias: String) = listOf(
    "ifnull(instr(${alias}client_event_info, CAST('promoted_trend_spotlight' AS BLOB)), 0) = 0",
    "${alias}entry_id NOT LIKE 'superhero-%'",
)

@Export
fun rewrite(sql: String?): String? {
    if (sql == null || !readsTimeline(sql) || "promoted_trend_spotlight" in sql) return sql
    val matcher = timelineId.matcher(sql)
    if (!matcher.find()) return sql
    val alias = matcher.group(1) ?: ""
    val added = conditions(alias).joinToString("") { " AND $it" }
    return sql.substring(0, matcher.end()) + added + sql.substring(matcher.end())
}

private fun readsTimeline(sql: String): Boolean {
    val lower = sql.trim().lowercase(Locale.ROOT)
    return lower.startsWith("select") &&
        listOf("from timeline_entry", "from timelineview").any { it in lower } &&
        " where " in lower
}
