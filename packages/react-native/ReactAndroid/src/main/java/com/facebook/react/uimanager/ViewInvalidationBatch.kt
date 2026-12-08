/*
 * Copyright (c) Meta Platforms, Inc. and affiliates.
 *
 * This source code is licensed under the MIT license found in the
 * LICENSE file in the root directory of this source tree.
 */

package com.facebook.react.uimanager

import android.util.Log
import androidx.annotation.UiThread

/**
 * UI thread work that has no draw of the window in it, for example the React Native frame
 * callbacks.
 */
@UiThread
internal object ViewInvalidationBatch {
  /** The id of the open batch, or 0 when no batch is open. */
  var current: Long = 0
    private set

  private var lastId = 0L

  inline fun run(block: () -> Unit) {
    open()
    try {
      block()
    } finally {
      close()
    }
  }

  fun open() {
    current = ++lastId
  }

  fun close() {
    current = 0
    if (starts > 0) {
      batches++
      sums[0] += starts
      sums[1] += startForwards
      sums[2] += calls
      sums[3] += forwards
      sums[4] += rootArrivals
      if (batches == 120) {
        Log.i(
            "InvalidationCount",
            "avg per batch over $batches batches with walk starts: childIsTarget=${sums[0] / batches} " +
                "childIsTargetForwarded=${sums[1] / batches} groupCalls=${sums[2] / batches} " +
                "groupForwards=${sums[3] / batches} rootArrivals=${sums[4] / batches}; " +
                "outside batches: groupCalls=$outsideCalls rootArrivals=$outsideRootArrivals",
        )
        batches = 0
        sums.fill(0)
        outsideCalls = 0
        outsideRootArrivals = 0
      }
    }
    starts = 0
    startForwards = 0
    calls = 0
    forwards = 0
    rootArrivals = 0
  }

  var starts = 0
  var startForwards = 0
  var calls = 0
  var forwards = 0
  var rootArrivals = 0
  var outsideCalls = 0
  var outsideRootArrivals = 0
  private var batches = 0
  private val sums = LongArray(5)
}
