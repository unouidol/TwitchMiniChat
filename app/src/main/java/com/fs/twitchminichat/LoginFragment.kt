package com.fs.twitchminichat

import android.content.ActivityNotFoundException
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import androidx.core.net.toUri
import androidx.fragment.app.Fragment
import com.fs.twitchminichat.diagnostics.DiagnosticsExportGesture
import com.fs.twitchminichat.welcome.UpdateDotBinder
import com.fs.twitchminichat.welcome.WelcomeCoordinator
import androidx.recyclerview.widget.ItemTouchHelper
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import androidx.appcompat.app.AlertDialog
import android.widget.Toast
import android.util.Log

class LoginFragment : Fragment(R.layout.fragment_login) {

    private lateinit var editChannel: EditText
    private lateinit var recycler: RecyclerView
    private lateinit var adapter: AccountsAdapter
    private lateinit var repo: AccountRepository
    private lateinit var pendingRequestStore: OAuthPendingRequestStore
    private lateinit var itemTouchHelper: ItemTouchHelper

    /** The update dot on the Safety & Privacy button; listens only while started. */
    private var updateDotBinder: UpdateDotBinder? = null

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        repo = AccountRepository(requireContext())
        pendingRequestStore = OAuthPendingRequestStore(requireContext())

        editChannel = view.findViewById(R.id.editChannel)
        recycler = view.findViewById(R.id.recyclerAccounts)
        val btnSafetyPrivacy = view.findViewById<Button>(R.id.btnSafetyPrivacy)
        val btnPrivacyPolicy = view.findViewById<Button>(R.id.btnPrivacyPolicy)
        val btnTermsOfUse = view.findViewById<Button>(R.id.btnTermsOfUse)
        updateDotBinder = UpdateDotBinder(
            anchor = btnSafetyPrivacy,
            dot = view.findViewById(R.id.dotSafetyPrivacyUpdate),
            // The button's own text describes it.
            baseDescription = null
        )

        adapter = AccountsAdapter(
            onClick = { cfg ->
                ensureTermsAccepted {
                    (activity as? MainActivity)?.openAccount(cfg.id)
                }
            },
            showReauthorize = BuildConfig.REQUEST_EMOTE_SCOPE,
            onReauthorize = { cfg ->
                ensureTermsAccepted {
                    startTwitchReauthorization(cfg)
                }
            },
            onDelete = { cfg ->
                showRemoveAccountDialog(cfg)
            },
            onStartDragRequest = { holder ->
                itemTouchHelper.startDrag(holder)
            }
        )

        recycler.layoutManager = LinearLayoutManager(requireContext())
        recycler.adapter = adapter

        itemTouchHelper = ItemTouchHelper(object : ItemTouchHelper.SimpleCallback(
            ItemTouchHelper.UP or ItemTouchHelper.DOWN,
            0
        ) {
            override fun isLongPressDragEnabled(): Boolean = false

            override fun onMove(
                recyclerView: RecyclerView,
                viewHolder: RecyclerView.ViewHolder,
                target: RecyclerView.ViewHolder
            ): Boolean {
                val from = viewHolder.bindingAdapterPosition
                val to = target.bindingAdapterPosition

                if (from == RecyclerView.NO_POSITION || to == RecyclerView.NO_POSITION) {
                    return false
                }

                return adapter.moveItem(from, to)
            }

            override fun onSwiped(viewHolder: RecyclerView.ViewHolder, direction: Int) = Unit

            override fun clearView(recyclerView: RecyclerView, viewHolder: RecyclerView.ViewHolder) {
                super.clearView(recyclerView, viewHolder)

                if (!isAdded) return

                val orderedIds = adapter.currentAccounts().map { it.id }
                if (orderedIds.isEmpty()) return

                repo.reorderAccounts(orderedIds)

                recyclerView.post {
                    if (!isAdded) return@post

                    requireContext().sendBroadcast(
                        Intent(MainActivity.ACTION_ACCOUNTS_CHANGED)
                            .setPackage(requireContext().packageName)
                    )
                }
            }
        })

        itemTouchHelper.attachToRecyclerView(recycler)

        view.findViewById<Button>(R.id.btnLogin).setOnClickListener {
            val channel = normalizeChannel(editChannel.text?.toString().orEmpty())
            if (channel.isBlank()) {
                editChannel.error = "Type a Twitch Channel"
                return@setOnClickListener
            }

            ensureTermsAccepted {
                startTwitchLogin(channel)
            }
        }

        btnSafetyPrivacy.setOnClickListener {
            WelcomeCoordinator.onSafetyPrivacyTapped(requireActivity())
        }

        btnPrivacyPolicy.setOnClickListener {
            PolicyPageActivity.open(
                context = requireContext(),
                title = "Privacy Policy",
                asset = "privacy.html",
                webUrl = WebPolicies.PRIVACY_URL
            )
        }

        btnTermsOfUse.setOnClickListener {
            PolicyPageActivity.open(
                context = requireContext(),
                title = "Terms of Use",
                asset = "terms.html",
                webUrl = WebPolicies.TERMS_URL
            )
        }

        showAppVersion(view)
        refreshList()
    }



    override fun onStart() {
        super.onStart()
        updateDotBinder?.start()
    }

    override fun onResume() {
        super.onResume()
        refreshList()
    }

    override fun onStop() {
        super.onStop()
        updateDotBinder?.stop()
    }

    override fun onDestroyView() {
        updateDotBinder = null
        super.onDestroyView()
    }

    /**
     * Shows the installed build identity at the bottom of the login screen.
     *
     * The label is selectable so a user reporting a problem can copy the exact
     * version, build number and commit. The development flavor appends its own
     * version name suffix, which keeps development installations distinguishable.
     * The commit is what tells apart two builds of the same version and build
     * number, which the first two fields cannot.
     */
    private fun showAppVersion(view: View) {
        val versionLabel = view.findViewById<TextView>(R.id.txtAppVersion) ?: return

        versionLabel.text = getString(
            R.string.app_version_label,
            BuildConfig.VERSION_NAME,
            BuildConfig.VERSION_CODE,
            BuildIdentity.shortSha
        )

        DiagnosticsExportGesture.attach(versionLabel)
    }

    private fun refreshList() {
        adapter.submitAccounts(repo.loadAccounts())
    }

    private fun showRemoveAccountDialog(account: AccountConfig) {
        Log.d(
            "LOGIN_REMOVE",
            "Account removal dialog opened"
        )
        val label = account.username
            .trim()
            .ifBlank { account.channel.trim() }
            .ifBlank { account.id }

        AlertDialog.Builder(requireContext())
            .setTitle(R.string.account_remove_dialog_title)
            .setMessage(getString(R.string.account_remove_dialog_message, label))
            .setNegativeButton(R.string.account_remove_dialog_cancel, null)
            .setPositiveButton(R.string.account_remove_dialog_positive) { _, _ ->
                removeAccount(account)
            }
            .show()
    }

    private fun removeAccount(account: AccountConfig) {
        Log.d(
            "LOGIN_REMOVE",
            "Account removal confirmed"
        )
        AccountProfileRemovalController.removeAccountFromDevice(
            context = requireContext(),
            account = account,
            onAlertDisableOwed = {
                /*
                 * Arrives later than the removal itself, because the local removal is
                 * immediate and the backend request is not. Said plainly: the account is
                 * gone, the alerts may not be yet.
                 */
                if (isAdded) {
                    showAlertsOwedDialog()
                }
            }
        ) { result ->
            if (!isAdded) return@removeAccountFromDevice

            refreshList()

            requireContext().sendBroadcast(
                Intent(MainActivity.ACTION_ACCOUNTS_CHANGED)
                    .setPackage(requireContext().packageName)
            )

            val messageRes = if (result.removedAccount) {
                R.string.account_remove_done
            } else {
                R.string.account_remove_failed
            }

            Toast.makeText(
                requireContext(),
                getString(messageRes),
                Toast.LENGTH_LONG
            ).show()
        }
    }

    /**
     * Tells the user that the removed account's alerts may still arrive, and that TMC
     * finishes switching them off by itself.
     *
     * A dialog with one OK button, not a toast, since #116. As a toast the text took
     * three lines, and Android 12 and later show at most two lines of a toast for this
     * app, so its end was cut. This page stays open after a removal, so a dialog can
     * wait until the user has read it.
     */
    private fun showAlertsOwedDialog() {
        AlertDialog.Builder(requireContext())
            .setTitle(R.string.account_remove_alerts_owed_title)
            .setMessage(R.string.account_remove_alerts_owed)
            .setPositiveButton(android.R.string.ok, null)
            .show()
    }

    private fun normalizeChannel(raw: String): String {
        return raw.trim()
            .removePrefix("#")
            .lowercase()
            .ifBlank { "" }
    }

    /** Starts OAuth for a new local account. */
    private fun startTwitchLogin(channel: String) {
        val pendingRequest = pendingRequestStore.createNewAccount(channel)
        if (pendingRequest == null) {
            Toast.makeText(
                requireContext(),
                R.string.oauth_start_failed,
                Toast.LENGTH_LONG
            ).show()
            return
        }

        openTwitchAuthorization(pendingRequest = pendingRequest, profileId = "")
    }

    /**
     * Starts an in-place OAuth refresh for an existing local account.
     *
     * The backend profile identifier keeps server data attached to the same profile,
     * while callback metadata keeps the same local account id and channel.
     */
    private fun startTwitchReauthorization(account: AccountConfig) {
        val profileId = AccountProfileIdResolver.resolve(account)

        val pendingRequest = pendingRequestStore.createReauthorization(account, profileId)
        if (pendingRequest == null) {
            Toast.makeText(
                requireContext(),
                R.string.oauth_start_failed,
                Toast.LENGTH_LONG
            ).show()
            return
        }

        openTwitchAuthorization(pendingRequest = pendingRequest, profileId = profileId)
    }

    /** Opens Twitch OAuth with an S256 proof and the scopes enabled for this flavor. */
    private fun openTwitchAuthorization(
        pendingRequest: OAuthPendingRequest,
        profileId: String
    ) {
        val codeChallenge = OAuthProofKeyPolicy.deriveS256CodeChallenge(
            pendingRequest.codeVerifier
        )
        if (codeChallenge == null) {
            pendingRequestStore.clear(pendingRequest.slot)
            Toast.makeText(
                requireContext(),
                R.string.oauth_start_failed,
                Toast.LENGTH_LONG
            ).show()
            return
        }

        val authUrlBuilder = "https://api.ircminichat.party/oauth/start".toUri()
            .buildUpon()
            .appendQueryParameter("slot", pendingRequest.slot.toString())
            .appendQueryParameter("return_scheme", "${BuildConfig.AUTH_SCHEME}://auth")
            .appendQueryParameter("code_challenge", codeChallenge)
            .appendQueryParameter(
                "code_challenge_method",
                OAuthProofKeyPolicy.CODE_CHALLENGE_METHOD
            )

        if (profileId.isNotBlank()) {
            authUrlBuilder.appendQueryParameter("profile_id", profileId)
        }

        TwitchOAuthRequestFeatures.queryParameters(
            requestEmoteScope = BuildConfig.REQUEST_EMOTE_SCOPE
        ).forEach { (name, value) ->
            authUrlBuilder.appendQueryParameter(name, value)
        }

        try {
            startActivity(Intent(Intent.ACTION_VIEW, authUrlBuilder.build()))
        } catch (_: ActivityNotFoundException) {
            pendingRequestStore.clear(pendingRequest.slot)
            Toast.makeText(
                requireContext(),
                R.string.oauth_browser_unavailable,
                Toast.LENGTH_LONG
            ).show()
        }
    }

    /**
     * Gates one gesture on the current terms being accepted.
     *
     * The dialog belongs to MainActivity, which also raises it on resume. Building a
     * second one here would put two on screen the moment the activity behind this
     * fragment resumes with the terms still unaccepted, which is what a trip to a
     * policy page from inside the gate does.
     */
    private fun ensureTermsAccepted(onAccepted: () -> Unit) {
        (activity as? MainActivity)?.requireTermsAccepted(onAccepted)
    }
}
