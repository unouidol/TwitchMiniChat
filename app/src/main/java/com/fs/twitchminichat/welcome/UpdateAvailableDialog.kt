package com.fs.twitchminichat.welcome

import android.app.Dialog
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AlertDialog
import androidx.core.view.ViewCompat
import androidx.fragment.app.DialogFragment
import androidx.fragment.app.FragmentManager
import com.fs.twitchminichat.ProjectLinks
import com.fs.twitchminichat.R
import com.fs.twitchminichat.SafetyPrivacyActivity

/**
 * The window a tap on Safety & Privacy opens while the update dot is shown: the newer
 * version, its "What's new" when the release has one, the download button, Close, and
 * Safety & Privacy itself.
 *
 * It records nothing, so closing it leaves the dot, and the next tap opens it again
 * ([WelcomePolicy.updateDot]). A dialog, like the welcome page, so that the chat underneath
 * keeps its connection while it is open.
 *
 * The "What's new" is set as a plain string on a view without links: nothing in it is
 * interpreted or opens anything.
 */
class UpdateAvailableDialogFragment : DialogFragment() {

    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        val args = requireArguments()
        val version = args.getString(ARG_VERSION).orEmpty()
        val whatsNew = args.getString(ARG_WHATS_NEW)
        val context = requireContext()
        // The activity's inflater, which carries its theme (see WelcomeDialogFragment).
        val view = requireActivity().layoutInflater.inflate(R.layout.dialog_update_available, null)

        view.findViewById<TextView>(R.id.textUpdateNotice).text =
            getString(R.string.welcome_update_notice, version)

        val whatsNewVisibility = if (whatsNew == null) View.GONE else View.VISIBLE
        view.findViewById<TextView>(R.id.textUpdateWhatsNewHeading).apply {
            visibility = whatsNewVisibility
            ViewCompat.setAccessibilityHeading(this, true)
        }
        view.findViewById<TextView>(R.id.textUpdateWhatsNew).apply {
            visibility = whatsNewVisibility
            text = whatsNew.orEmpty()
        }

        view.findViewById<Button>(R.id.btnUpdateDownload).apply {
            contentDescription = getString(R.string.welcome_download_description, version)
            setOnClickListener {
                ProjectLinkOpener.open(
                    context,
                    ProjectLinks.latestApkUrl(android.os.Process.is64Bit())
                )
            }
        }

        view.findViewById<Button>(R.id.btnUpdateClose).setOnClickListener { dismiss() }

        view.findViewById<Button>(R.id.btnUpdateSafetyPrivacy).setOnClickListener {
            dismiss()
            SafetyPrivacyActivity.start(context)
        }

        return AlertDialog.Builder(context)
            .setTitle(R.string.welcome_title_update_available)
            .setView(view)
            .create()
    }

    companion object {
        /** The fragment tag. */
        const val TAG = "update_available"

        private const val ARG_VERSION = "version"
        private const val ARG_WHATS_NEW = "whats_new"

        /**
         * Shows the window for [dot], unless one is already showing: two quick taps open
         * one window, not two.
         */
        fun show(fragmentManager: FragmentManager, dot: UpdateDot) {
            if (fragmentManager.findFragmentByTag(TAG) != null) return
            UpdateAvailableDialogFragment().apply {
                arguments = Bundle().apply {
                    putString(ARG_VERSION, dot.version)
                    putString(ARG_WHATS_NEW, dot.whatsNew)
                }
            }.show(fragmentManager, TAG)
        }
    }
}
