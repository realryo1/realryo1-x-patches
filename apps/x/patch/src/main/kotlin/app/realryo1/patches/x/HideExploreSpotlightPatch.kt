// SPDX-FileCopyrightText: 2026 Reseam contributors <https://reseam.app>
// SPDX-FileCopyrightText: 2026 realryo1
// SPDX-License-Identifier: AGPL-3.0-or-later
//
// Copyright (C) 2026 Reseam contributors
// The hook point is taken from timelineQueryFilter in reseam-patches; this file is modified from it.

package app.realryo1.patches.x

import app.realryo1.x.spotlight.bindings.SpotlightFilter
import app.reseam.patch.Type
import app.reseam.patch.before
import app.reseam.patch.invoke
import app.reseam.patch.method
import app.reseam.patch.methodTarget
import app.reseam.patch.patch
import app.reseam.patch.point

private const val TIMELINE_VIEW_SCHEMA_QUERY = "SELECT name, sql FROM sqlite_master WHERE type = 'view' AND name = 'TimelineView'"

// Explore entries reach the UI only through SQL on timeline_entry, so the spotlight is dropped by
// rewriting those statements in every SQLiteConnection implementation, as reseam-patches does.
val hideExploreSpotlight = patch(XPatchStrings.hideExploreSpotlight) {
    description(XPatchStrings.hideExploreSpotlightDescription)
    compatibleWith("com.twitter.android"("12.46.1-prod.01"))

    execute {
        val prepare = connectionPrepare
        val implementations = bytecode.classesImplementing(prepare.owner)
            .mapNotNull { it.method(prepare.name, prepare.proto) }
            .filter { it.instructionCount > 0 }
        require(implementations.isNotEmpty()) { "no implementation of ${prepare.descriptor} found" }
        for (implementation in implementations) {
            methodTarget("prepare:${implementation.owner}") { implementation }.before {
                param(0).assign(SpotlightFilter.rewrite(param(0)))
            }
        }
    }
}

// Room validates the view on open with this fixed statement, calling SQLiteConnection.prepare.
private val timelineViewSchemaCheck = method("timelineViewSchemaCheck") { strings(TIMELINE_VIEW_SCHEMA_QUERY) }

private val connectionPrepare = timelineViewSchemaCheck
    .point { string(TIMELINE_VIEW_SCHEMA_QUERY) }
    .next { invokeInterface { params(Type.String) } }
    .callee("connectionPrepare")
