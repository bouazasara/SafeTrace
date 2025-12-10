package com.safetrace.safetraceapp.ui.journal

import android.os.Bundle
import androidx.navigation.ActionOnlyNavDirections
import androidx.navigation.NavDirections
import com.safetrace.safetraceapp.R
import kotlin.Int

public class JournalFragmentDirections private constructor() {
  private data class ActionJournalFragmentToNoteDetailFragment(
    public val entryId: Int,
  ) : NavDirections {
    public override val actionId: Int = R.id.action_journalFragment_to_noteDetailFragment

    public override val arguments: Bundle
      get() {
        val result = Bundle()
        result.putInt("entryId", this.entryId)
        return result
      }
  }

  public companion object {
    public fun actionJournalFragmentToAddEntryFragment(): NavDirections =
        ActionOnlyNavDirections(R.id.action_journalFragment_to_addEntryFragment)

    public fun actionJournalFragmentToNoteDetailFragment(entryId: Int): NavDirections =
        ActionJournalFragmentToNoteDetailFragment(entryId)
  }
}
