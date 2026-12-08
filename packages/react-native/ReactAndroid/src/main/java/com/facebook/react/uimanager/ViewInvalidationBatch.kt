/*
 * Copyright (c) Meta Platforms, Inc. and affiliates.
 *
 * This source code is licensed under the MIT license found in the
 * LICENSE file in the root directory of this source tree.
 */

package com.facebook.react.uimanager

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
  }
}
