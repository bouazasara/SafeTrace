package com.safetrace.safetraceapp.ui.journal

import android.os.Bundle
import androidx.lifecycle.SavedStateHandle
import androidx.navigation.NavArgs
import java.lang.IllegalArgumentException
import kotlin.Int
import kotlin.jvm.JvmStatic

public data class NoteDetailFragmentArgs(
  public val entryId: Int,
) : NavArgs {
  public fun toBundle(): Bundle {
    val result = Bundle()
    result.putInt("entryId", this.entryId)
    return result
  }

  public fun toSavedStateHandle(): SavedStateHandle {
    val result = SavedStateHandle()
    result.set("entryId", this.entryId)
    return result
  }

  public companion object {
    @JvmStatic
    public fun fromBundle(bundle: Bundle): NoteDetailFragmentArgs {
      bundle.setClassLoader(NoteDetailFragmentArgs::class.java.classLoader)
      val __entryId : Int
      if (bundle.containsKey("entryId")) {
        __entryId = bundle.getInt("entryId")
      } else {
        throw IllegalArgumentException("Required argument \"entryId\" is missing and does not have an android:defaultValue")
      }
      return NoteDetailFragmentArgs(__entryId)
    }

    @JvmStatic
    public fun fromSavedStateHandle(savedStateHandle: SavedStateHandle): NoteDetailFragmentArgs {
      val __entryId : Int?
      if (savedStateHandle.contains("entryId")) {
        __entryId = savedStateHandle["entryId"]
        if (__entryId == null) {
          throw IllegalArgumentException("Argument \"entryId\" of type integer does not support null values")
        }
      } else {
        throw IllegalArgumentException("Required argument \"entryId\" is missing and does not have an android:defaultValue")
      }
      return NoteDetailFragmentArgs(__entryId)
    }
  }
}
