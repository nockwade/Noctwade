package io.nekohasekai.sagernet.ui

import android.annotation.SuppressLint
import android.app.ActivityManager
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.graphics.Rect
import android.net.Uri
import android.os.Bundle
import android.os.RemoteException
import android.view.FocusFinder
import android.view.KeyEvent
import android.view.MenuItem
import android.view.View
import android.view.ViewGroup
import androidx.activity.addCallback
import androidx.annotation.IdRes
import androidx.appcompat.widget.PopupMenu
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.updatePaddingRelative
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.updateLayoutParams
import androidx.preference.PreferenceDataStore
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.navigation.NavigationView
import com.google.android.material.snackbar.Snackbar
import com.jakewharton.processphoenix.ProcessPhoenix
import io.nekohasekai.sagernet.BuildConfig
import io.nekohasekai.sagernet.R
import io.nekohasekai.sagernet.SagerNet
import io.nekohasekai.sagernet.aidl.ISagerNetService
import io.nekohasekai.sagernet.aidl.SpeedDisplayData
import io.nekohasekai.sagernet.aidl.TrafficDataBatch
import io.nekohasekai.sagernet.bg.BaseService
import io.nekohasekai.sagernet.bg.SagerConnection
import io.nekohasekai.sagernet.bg.VpnAuthClient
import io.nekohasekai.sagernet.bg.test.TestSpec
import io.nekohasekai.sagernet.database.DataStore
import io.nekohasekai.sagernet.database.GroupRepo
import io.nekohasekai.sagernet.database.SettingsRegistry
import io.nekohasekai.sagernet.database.ProfileManager
import io.nekohasekai.sagernet.database.SagerDatabase
import io.nekohasekai.sagernet.database.preference.OnPreferenceDataStoreChangeListener
import io.nekohasekai.sagernet.database.backup.BackupEntry
import io.nekohasekai.sagernet.databinding.LayoutMainBinding
import io.nekohasekai.sagernet.ktx.alert
import io.nekohasekai.sagernet.ktx.isPreview
import io.nekohasekai.sagernet.ktx.launchCustomTab
import io.nekohasekai.sagernet.ktx.onMainDispatcher
import io.nekohasekai.sagernet.database.SettingsMapper
import io.nekohasekai.sagernet.outbound.`import`.ProfileImport
import io.nekohasekai.sagernet.ui.profiles.ProfileTests
import io.nekohasekai.sagernet.ui.route.RouteImports
import io.nekohasekai.sagernet.ui.settings.DnsSettingsFragment
import io.nekohasekai.sagernet.ui.settings.SettingsScreenActivity
import io.nekohasekai.sagernet.ui.settings.XrayGeoSettingsFragment
import io.nekohasekai.sagernet.ui.test.TestSessionClient
import io.nekohasekai.sagernet.ktx.readableMessage
import io.nekohasekai.sagernet.ktx.runOnDefaultDispatcher
import io.nekohasekai.sagernet.ktx.triggerFullRestart
import io.nekohasekai.sagernet.ui.MessageStore
import io.nekohasekai.sagernet.ktx.Logs
import io.nekohasekai.sagernet.database.RouteManager
import io.nekohasekai.sagernet.utils.AppShortcuts
import io.nekohasekai.sagernet.utils.PlatformNotifications
import io.nekohasekai.sagernet.utils.Theme
import io.nekohasekai.sagernet.utils.WifiStateAccess
import io.nekohasekai.sagernet.widget.bars
import io.nekohasekai.sagernet.ui.noctwade.HwidWelcome
import io.nekohasekai.sagernet.widget.noctwade.NoctwadeMotion
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.drawerlayout.widget.DrawerLayout
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import io.nekohasekai.sagernet.ktx.closeNavigation
import io.nekohasekai.sagernet.ktx.openNavigation

class MainActivity : ThemedActivity(),
    SagerConnection.Callback,
    OnPreferenceDataStoreChangeListener,
    NavigationView.OnNavigationItemSelectedListener {

    companion object {
        /** The beta notice was shown in this process (a theme change recreates the activity). */
        private var previewHintShown = false

        /** Texts to import (the QR scanner): URLs and deep links one by one, the rest as one import. */
        const val EXTRA_IMPORT_TEXTS = "importTexts"

        /** Settings › General's "hide from recent apps", for the app's task from any of its activities. */
        fun applyHideFromRecentApps(context: Context, hide: Boolean) {
            try {
                val activityManager = context.getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
                activityManager.appTasks.firstOrNull()?.setExcludeFromRecents(hide)
            } catch (e: Exception) {
                Logs.w("Failed to set excludeFromRecents: ${e.message}")
            }
        }
    }

    lateinit var binding: LayoutMainBinding
    lateinit var navigation: NavigationView
    private var currentMainFragment: ToolbarFragment? = null
    private val connectionPingGate=io.nekohasekai.sagernet.ui.noctwade.ConnectionPingGate()
    private var automaticPing:kotlinx.coroutines.Job?=null
    var homeSpeed = SpeedDisplayData()
        private set

    private var bottomContentInset = 0
    private var waitingForHwid = false
    private var pendingImport: Intent? = null

    override fun onSaveInstanceState(outState: Bundle) {
        if (waitingForHwid) outState.putParcelable("hwid.pending", pendingImport ?: intent)
        super.onSaveInstanceState(outState)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Keeps exactly one launcher icon enabled (see AppIconSwitcher.repair).
        io.nekohasekai.sagernet.ui.noctwade.AppIconSwitcher.repair(this)
        MessageStore.setCurrentActivity(this)
        val animateInitialControls = savedInstanceState == null

        binding = LayoutMainBinding.inflate(layoutInflater)
        binding.coordinator.setBackgroundColor(io.nekohasekai.sagernet.ui.noctwade.NoctwadeTheme.background(this))
        // No bottom tab bar: Menu opens from the top bar, Servers from the Home server card.
        binding.bottomNavigation.visibility = View.GONE
        binding.navigationScrim.visibility = View.GONE
        binding.bottomNavigation.onTabSelected = { tab ->
            val target = when (tab) {
                0 -> R.id.nav_home
                1 -> R.id.nav_servers
                else -> R.id.nav_settings
            }
            val current = currentMainFragment
            val alreadyThere = when (tab) {
                0 -> current is NoctwadeHomeFragment
                1 -> current is NoctwadeServersFragment
                else -> current is SettingsFragment
            }
            if (!alreadyThere) displayFragmentWithId(target)
        }
        binding.navigationBackdrop.background=io.nekohasekai.sagernet.ui.noctwade.NoctwadeTheme.menuGradient(this)
        binding.navigationScrim.background=io.nekohasekai.sagernet.widget.noctwade.NavigationFadeDrawable(io.nekohasekai.sagernet.ui.noctwade.NoctwadeTheme.background(this))
        binding.fab.initProgress(binding.fabProgress)
        // White theme: a dark FAB with a light icon, as white on white is unreadable. Black and White at night: a
        // lighter grey, since their primary hardly shows on the night background (OLED White's is black on black).
        val fabTint = when {
            Theme.isWhiteTheme() -> R.color.color_white_theme_fab
            themeResId == R.style.Theme_SagerNet_White_Night ||
                (themeResId == R.style.Theme_SagerNet_Black && Theme.usingNightMode()) -> R.color.material_grey_700
            else -> null
        }
        if (fabTint != null) {
            binding.fab.backgroundTintList = android.content.res.ColorStateList.valueOf(
                ContextCompat.getColor(this, fabTint)
            )
        }
        if (themeResId !in intArrayOf(
                R.style.Theme_SagerNet_Black,
                // The White theme and its night fallback read ?itemShapeFillColor too, so the selection stays visible
                R.style.Theme_SagerNet_White,
                R.style.Theme_SagerNet_White_Night
            )
        ) {
            navigation = binding.navView
            binding.drawerLayout.removeView(binding.navViewBlack)
        } else {
            navigation = binding.navViewBlack
            binding.drawerLayout.removeView(binding.navView)
        }
        navigation.setNavigationItemSelectedListener(this)
        // NavigationView pads its header and menu itself (top/bottom); its side follows side bars and cutouts.
        ViewCompat.setOnApplyWindowInsetsListener(binding.drawerLayout) { _, insets ->
            val bars = insets.bars()
            val rtl = navigation.layoutDirection == View.LAYOUT_DIRECTION_RTL
            navigation.updatePaddingRelative(start = if (rtl) bars.right else bars.left)
            val safe = insets.getInsets(WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.displayCutout())
            val density = resources.displayMetrics.density
            val reserved = (16 * density).toInt() + safe.bottom
            binding.bottomNavigation.updateLayoutParams<ViewGroup.MarginLayoutParams> {
                bottomMargin = (12 * density).toInt() + safe.bottom
                leftMargin = (16 * density).toInt() + safe.left
                rightMargin = (16 * density).toInt() + safe.right
            }
            bottomContentInset = reserved
            val scene = currentMainFragment
            binding.fragmentHolder.updateLayoutParams<ViewGroup.MarginLayoutParams> {
                bottomMargin = if (scene is NoctwadeHomeFragment || scene is NoctwadeServersFragment || scene is SettingsFragment) 0 else reserved
            }
            binding.navigationScrim.updateLayoutParams<ViewGroup.LayoutParams> { height = reserved + (88 * density).toInt() }
            binding.stats.updateLayoutParams<ViewGroup.MarginLayoutParams> { bottomMargin = reserved }
            insets
        }
        // The drawer's surface runs under the status bar: the icons follow it while the drawer is mostly open.
        binding.drawerLayout.addDrawerListener(object : DrawerLayout.SimpleDrawerListener() {
            private var overDrawer = false
            override fun onDrawerSlide(drawerView: View, slideOffset: Float) {
                if ((slideOffset > 0.5f) == overDrawer) return
                overDrawer = !overDrawer
                WindowCompat.getInsetsController(window, window.decorView).isAppearanceLightStatusBars =
                    if (overDrawer) !Theme.usingNightMode() else if (currentMainFragment is NoctwadeHomeFragment || currentMainFragment is NoctwadeServersFragment) io.nekohasekai.sagernet.ui.noctwade.NoctwadeTheme.light(this@MainActivity) else lightStatusBar
            }
        })

        if (savedInstanceState == null) {
            displayFragmentWithId(R.id.nav_home)
        } else {
            currentMainFragment =
                supportFragmentManager.findFragmentById(R.id.fragment_holder) as? ToolbarFragment
        }
        onBackPressedDispatcher.addCallback {
            if (binding.drawerLayout.isOpen) {
                binding.drawerLayout.closeDrawers()
            } else if (supportFragmentManager.findFragmentById(R.id.fragment_holder) is NoctwadeHomeFragment) {
                moveTaskToBack(true)
            } else {
                displayFragmentWithId(R.id.nav_home)
            }
        }

        binding.fab.setOnClickListener { toggleService() }
        binding.stats.setOnClickListener { if (DataStore.serviceState.connected) binding.stats.testConnection() }
        binding.stats.setOnLongClickListener {
            showStatsMenu()
            true
        }

        setContentView(binding.root)
        // A theme change from the settings spreads out from the tapped control over the old look.
        io.nekohasekai.sagernet.ui.noctwade.ThemeReveal.play(this)
        // The system splash dissolves into the home screen instead of cutting away.
        if (android.os.Build.VERSION.SDK_INT >= 31 && savedInstanceState == null && NoctwadeMotion.enabled(this))
            runCatching {
                splashScreen.setOnExitAnimationListener { splash ->
                    splash
                        .animate()
                        .alpha(0f)
                        .scaleX(1.06f)
                        .scaleY(1.06f)
                        .setDuration(360L)
                        .setInterpolator(NoctwadeMotion.soft)
                        .withEndAction { splash.remove() }
                        .start()
                }
            }
        currentMainFragment =
            supportFragmentManager.findFragmentById(R.id.fragment_holder) as? ToolbarFragment
                ?: currentMainFragment
        if (!animateInitialControls) {
            syncMainControls(showWhenConnected = false, animate = false)
        }
        // Until the service tells its state, the one known before a rotation holds.
        changeState(
            if (savedInstanceState == null) BaseService.State.Idle else DataStore.serviceState,
            animate = false,
            animateControls = animateInitialControls,
        )
        connection.connect(this, this)
        DataStore.configurationStore.registerChangeListener(this)

        SagerDatabase.openFailure?.let { failure ->
            MaterialAlertDialogBuilder(this)
                .setTitle(R.string.database_open_failed)
                .setMessage(getString(R.string.database_open_failed_text, failure.readableMessage))
                .setCancelable(false)
                // A connection goes on: the :bg process has the file open already.
                .setPositiveButton(R.string.dashboard_retry) { _, _ ->
                    ProcessPhoenix.triggerRebirth(this, Intent(this, MainActivity::class.java))
                }
                .setNeutralButton(R.string.database_start_empty) { _, _ ->
                    triggerFullRestart(this) { SagerDatabase.setFileAside() }
                }
                .show()
            return
        }

        @Suppress("DEPRECATION")
        val pending = savedInstanceState?.getParcelable<Intent>("hwid.pending")
        pendingImport = pending ?: intent.takeIf { savedInstanceState == null }
        if (HwidWelcome.pending(this, DataStore.subSendHwid)) {
            waitingForHwid = true
            HwidWelcome.show(this, { allow -> DataStore.subSendHwid = allow }) {
                waitingForHwid = false
                finishStartup(first = true)
            }
        } else finishStartup(savedInstanceState == null || pending != null)
    }

    private fun finishStartup(first: Boolean) {
        val initial = pendingImport
        pendingImport = null
        initial?.let(::handleImportIntent)
        SubscriptionReportDialog.observe(this)

        refreshNavMenu(DataStore.apiDashboardEnabled)

        if (first) {
            // The app restarted itself with a connection running (restore, reset, log level): put the connection back.
            if (DataStore.resumeAfterRestart) {
                DataStore.resumeAfterRestart = false
                if (DataStore.selectedProxy > 0L && !DataStore.serviceState.canStop) binding.root.post { startFromUi() }
            }
            firstStart.start()
            if (initial?.getBooleanExtra(PlatformNotifications.EXTRA_WIFI_PERMISSION, false) == true) wifiFlow.run()
        }
        runOnDefaultDispatcher { AppShortcuts.publish(applicationContext) }

        // Once per run of the app: changing the look recreates the activity and must not ask again.
        if (isPreview && !previewHintShown && DataStore.previewHintDismissedVersion != BuildConfig.VERSION_NAME) {
            previewHintShown = true
            MaterialAlertDialogBuilder(this)
                .setTitle(BuildConfig.VERSION_NAME)
                .setMessage(R.string.preview_version_hint)
                .setPositiveButton(android.R.string.ok, null)
                .setNeutralButton(R.string.preview_hint_dont_show_again) { _, _ ->
                    DataStore.previewHintDismissedVersion = BuildConfig.VERSION_NAME
                }
                .show()
        }
    }

    override fun onResume() {
        super.onResume()
        MessageStore.setCurrentActivity(this)
        // No editor lies above this window any more; one that the launcher icon closed has not said so.
        if (DataStore.editedProfile != 0L) DataStore.editedProfile = 0L
        DataStore.serviceError.takeIf { it.isNotEmpty() }?.let(::showServiceError)

        if (DataStore.hideFromRecentApps) {
            applyHideFromRecentApps(DataStore.hideFromRecentApps)
        }
        // Core settings may have been changed over this screen (SettingsScreenActivity).
        refreshNavMenu(DataStore.apiDashboardEnabled)
        // Recreated behind an open sign-in, this screen is paused again before the posted call.
        binding.root.post(::cbVpnAuthUpdate)
    }

    override fun onPostResume() {
        super.onPostResume()
        val restoredFragment =
            supportFragmentManager.findFragmentById(R.id.fragment_holder) as? ToolbarFragment
        if (restoredFragment != null && restoredFragment !== currentMainFragment) {
            currentMainFragment = restoredFragment
            syncMainControls(
                fragment = restoredFragment,
                showWhenConnected = true,
                animate = false,
            )
        }
    }

    fun applyHideFromRecentApps(hide: Boolean) = applyHideFromRecentApps(this, hide)

    /** The dashboard item follows the sing-box API (core_box_api_port), which serves the dashboard. */
    fun refreshNavMenu(dashboard: Boolean) {
        if (::navigation.isInitialized) {
            navigation.menu.findItem(R.id.nav_traffic)?.isVisible = dashboard
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        // An import would go into the database in memory and be lost with it.
        if (SagerDatabase.openFailure != null) return
        if (waitingForHwid) {
            pendingImport = intent
            return
        }

        if (intent.getBooleanExtra(PlatformNotifications.EXTRA_WIFI_PERMISSION, false)) {
            wifiFlow.run()
            return
        }

        handleImportIntent(intent)
    }

    /** VIEW links and files, SEND / SEND_MULTIPLE streams and texts, and the texts of the QR scanner ([EXTRA_IMPORT_TEXTS]). */
    private fun handleImportIntent(intent: Intent) {
        intent.getStringArrayListExtra(EXTRA_IMPORT_TEXTS)?.let {
            SubscribeFlows.importTexts(this, it)
            return
        }
        when (intent.action) {
            Intent.ACTION_VIEW -> openLink(intent.data ?: return)
            Intent.ACTION_SEND -> {
                @Suppress("DEPRECATION")
                val stream = intent.getParcelableExtra<Uri>(Intent.EXTRA_STREAM)
                if (stream != null) {
                    openFile(stream)
                } else {
                    intent.getStringExtra(Intent.EXTRA_TEXT)?.let { SubscribeFlows.importText(this, it) }
                }
            }
            Intent.ACTION_SEND_MULTIPLE -> {
                @Suppress("DEPRECATION")
                val streams = intent.getParcelableArrayListExtra<Uri>(Intent.EXTRA_STREAM).orEmpty()
                if (streams.size == 1) openFile(streams[0]) else SubscribeFlows.importUris(this, streams)
            }
        }
    }

    /**
     * Files go to the backup restore or the text import; subscription links show the Groups screen and ask; route and
     * other throne:// commands follow the desktop's deep links; profile links are confirmed before the import.
     */
    private fun openLink(uri: Uri) {
        val scheme = uri.scheme?.lowercase()
        if (scheme == "content" || scheme == "file") return openFile(uri)
        val link = uri.toString()
        val wrapped = ProfileImport.unwrapSubscriptionLink(link)
        if (wrapped.url.isNotEmpty()) displayFragmentWithId(R.id.nav_group)
        if (!wrapped.none || scheme == "http" || scheme == "https" || scheme == "clash" ||
            scheme == "throne" && !uri.host.equals("add", ignoreCase = true)) {
            SubscribeFlows.importText(this, link)
        } else {
            lifecycleScope.launch(Dispatchers.Default) { importProfile(uri) }
        }
    }

    private fun openFile(uri: Uri) {
        // Sniffing the backup magic may read a cloud file over the network.
        runOnDefaultDispatcher {
            val gid = GroupRepo.currentId()
            if (!BackupEntry.open(this@MainActivity, uri)) SubscribeFlows.importUris(this@MainActivity, listOf(uri), gid)
        }
    }

    /** throne://route and throne://remoteroute links (deep link, QR code, clipboard); the Routes screen shows the result. */
    fun importRouteLink(text: String) {
        RouteImports.importLink(this, text) { displayFragmentWithId(R.id.nav_route) }
    }

    /** Opens one settings sub-screen, e.g. Settings › Routing, over the current screen: back returns to it. */
    fun openSettingsScreen(fragmentClass: String, title: CharSequence) {
        startActivity(SettingsScreenActivity.intent(this, fragmentClass, title))
    }

    fun urlTest(): Int {
        if (!DataStore.serviceState.connected || connection.service == null) {
            error("not started")
        }
        return connection.service!!.urlTest()
    }

    /** A profile link opened from outside: confirmed, then imported into the current group. */
    private suspend fun importProfile(uri: Uri) {
        val link = uri.toString()
        val result = try {
            ProfileImport.parse(link, SettingsMapper.xrayVlessPreference(), SettingsMapper.buildContext())
        } catch (e: Exception) {
            onMainDispatcher {
                alert(e.readableMessage).show()
            }
            return
        }
        for (message in result.messages) Logs.w(message)
        val profile = result.outbounds.firstOrNull()
        if (profile == null) {
            val report = result.report()
            onMainDispatcher {
                if (report.hasProblems()) {
                    report.offerLinkedSubscriptions()
                    SubscriptionReportDialog.show(this@MainActivity, getString(R.string.validation_import_title), report.text(), report.actions)
                } else {
                    alert(getString(R.string.no_proxies_found)).show()
                }
            }
            return
        }

        onMainDispatcher {
            MaterialAlertDialogBuilder(this@MainActivity).setTitle(R.string.profile_import)
                .setMessage(getString(R.string.profile_import_message, profile.displayName()))
                .setPositiveButton(R.string.yes) { _, _ ->
                    displayFragmentWithId(R.id.nav_configuration)
                    SubscribeFlows.importText(this@MainActivity, link)
                }
                .setNegativeButton(android.R.string.cancel, null)
                .show()
        }
    }

    override fun onNavigationItemSelected(item: MenuItem): Boolean {
        if (item.isChecked) binding.drawerLayout.closeNavigation() else {
            return displayFragmentWithId(item.itemId)
        }
        return true
    }


    @SuppressLint("CommitTransaction")
    fun displayFragment(fragment: ToolbarFragment) {
        // The menu sits to the left of Home (it opens from the left, like a drawer); lists to the right.
        fun position(value:Any?)=when(value){is NoctwadeHomeFragment->0;is NoctwadeServersFragment,is ConfigurationFragment,is GroupFragment->1;is SettingsFragment->-1;else->2}
        val previous=currentMainFragment
        val forward=position(fragment)>=position(previous)
        currentMainFragment = fragment
        val transaction = supportFragmentManager.beginTransaction()
        if (previous!=null && NoctwadeMotion.enabled(this)) {
            val homeMenu = (previous is NoctwadeHomeFragment && fragment is SettingsFragment) ||
                (previous is SettingsFragment && fragment is NoctwadeHomeFragment)
            if (homeMenu) transaction.setCustomAnimations(R.anim.nw_menu_enter, R.anim.nw_menu_exit)
            else if(forward) transaction.setCustomAnimations(NoctwadeMotion.slideInRight(this),NoctwadeMotion.slideOutLeft(this))
            else transaction.setCustomAnimations(NoctwadeMotion.slideInLeft(this),NoctwadeMotion.slideOutRight(this))
        }
        transaction
            .setReorderingAllowed(true)
            .replace(R.id.fragment_holder, fragment)
            .commitAllowingStateLoss()
        binding.drawerLayout.closeNavigation()
        syncMainControls(fragment, showWhenConnected = false, animate = true)
    }

    private fun syncMainControls(
        fragment: Any? = currentMainFragment
            ?: supportFragmentManager.findFragmentById(R.id.fragment_holder),
        showWhenConnected: Boolean,
        animate: Boolean,
    ) {
        when (fragment) {
            is NoctwadeHomeFragment -> binding.bottomNavigation.select(0, animate)
            is NoctwadeServersFragment, is ConfigurationFragment, is GroupFragment -> binding.bottomNavigation.select(1, animate)
            is SettingsFragment -> binding.bottomNavigation.select(2, animate)
        }
        WindowCompat.getInsetsController(window, window.decorView).apply {
            // Light palette: dark icons over the bright sky
            val light = io.nekohasekai.sagernet.ui.noctwade.NoctwadeTheme.light(this@MainActivity)
            isAppearanceLightStatusBars = if (fragment is NoctwadeHomeFragment || fragment is NoctwadeServersFragment) light else lightStatusBar
            isAppearanceLightNavigationBars = light
        }
        val immersive = fragment is NoctwadeHomeFragment || fragment is NoctwadeServersFragment
        binding.navigationBackdrop.visibility = if (immersive) View.GONE else View.VISIBLE
        binding.fragmentHolder.updateLayoutParams<ViewGroup.MarginLayoutParams> {
            bottomMargin = if (immersive || fragment is SettingsFragment) 0 else bottomContentInset.takeIf { it > 0 } ?: (16 * resources.displayMetrics.density).toInt()
        }
        val showControls = fragment is ConfigurationFragment
        binding.stats.visibility = if (showControls) View.VISIBLE else View.GONE
        binding.stats.useExternalScrollDriver = fragment is ConfigurationFragment
        binding.stats.syncMainControls(
            showControls,
            DataStore.serviceState,
            showWhenConnected,
            animate,
        )
        binding.fab.animate().cancel()
        if (showControls) {
            binding.fab.show()
            // a start error shown on another screen sits at the bottom, where the FAB now comes back
            errorBar?.takeIf { it.isShown }?.anchorAboveFab()
        } else {
            errorBar?.takeIf { it.isShown }?.anchorView = null
            binding.fab.hideProgress()
            binding.fabProgress.hide()
            binding.fabProgress.visibility = View.INVISIBLE
            if (animate && binding.fab.isLaidOut) {
                binding.fab.hide()
            } else {
                binding.fab.visibility = View.INVISIBLE
            }
        }
    }

    private fun refreshConfigurationProfileState() {
        val fragment = currentMainFragment
            ?: supportFragmentManager.findFragmentById(R.id.fragment_holder)
        (fragment as? ConfigurationFragment)?.refreshProfileState()
    }

    fun driveBottomBar(scrollDy: Int) {
        binding.stats.onListScrolled(scrollDy)
    }

    fun displayServers(groupId: Long = 0L) {
        displayFragment(NoctwadeServersFragment.forGroup(groupId))
        navigation.menu.findItem(R.id.nav_servers).isChecked = true
    }

    /** Swiping in the side menu is off while Home hides the interface. */
    fun lockDrawer(lock: Boolean) {
        binding.drawerLayout.setDrawerLockMode(
            if (lock) DrawerLayout.LOCK_MODE_LOCKED_CLOSED else DrawerLayout.LOCK_MODE_UNLOCKED
        )
    }

    fun displayFragmentWithId(@IdRes id: Int): Boolean {
        when (id) {
            R.id.nav_home -> displayFragment(NoctwadeHomeFragment().apply { playIntro = currentMainFragment == null })
            R.id.nav_servers -> displayFragment(NoctwadeServersFragment())
            R.id.nav_configuration -> {
                displayFragment(ConfigurationFragment())
            }

            R.id.nav_group -> displayFragment(GroupFragment())
            R.id.nav_route -> displayFragment(SettingsFragment.forScreen(io.nekohasekai.sagernet.ui.noctwade.NoctwadeRoutingFragment::class.java.name, getString(R.string.menu_route)))
            R.id.nav_settings -> displayFragment(SettingsFragment())
            R.id.nav_traffic -> displayFragment(DashboardFragment())
            R.id.nav_backup -> displayFragment(BackupHostFragment())
            R.id.nav_logcat -> displayFragment(LogcatFragment())
            R.id.nav_live_graphs -> displayFragment(LiveGraphsFragment())
            R.id.nav_faq -> {
                launchCustomTab("https://github.com/nockwade/Noctwade")
                return false
            }

            R.id.nav_about -> displayFragment(AboutFragment())

            else -> return false
        }
        navigation.menu.findItem(id).isChecked = true
        return true
    }

    private fun changeState(
        state: BaseService.State,
        msg: String? = null,
        animate: Boolean = false,
        animateControls: Boolean = animate,
    ) {
        DataStore.serviceState = state
        io.nekohasekai.sagernet.ui.noctwade.ConnectionClock.onState(this, state)
        val runningId=DataStore.currentProfile.takeIf{it>0}?:DataStore.selectedProxy
        if(connectionPingGate.update(state.connected,runningId)){
            automaticPing?.cancel()
            automaticPing=lifecycleScope.launch {
                val client=io.nekohasekai.sagernet.ui.test.TestSessionClient
                val active = client.state.value
                if (!(active.running && active.testCurrent && active.kind == io.nekohasekai.sagernet.bg.test.TestSpec.KIND_URL && runningId in active.rows)) {
                    client.state.first{!it.running}
                    if(DataStore.serviceState.connected && (DataStore.currentProfile.takeIf{it>0}?:DataStore.selectedProxy)==runningId)
                        client.startCurrent(io.nekohasekai.sagernet.bg.test.TestSpec.KIND_URL)
                }
            }
        }else if(!state.connected){automaticPing?.cancel();automaticPing=null}
        ReloadHint.serviceIs(state)
        refreshConfigurationProfileState()
        when (val fragment = currentMainFragment ?: supportFragmentManager.findFragmentById(R.id.fragment_holder)) {
            is NoctwadeHomeFragment -> fragment.renderState(state)
            is NoctwadeServersFragment -> fragment.refreshProfileState()
            is RouteFragment -> fragment.onServiceStateChanged()
            is SettingsFragment -> (fragment.childFragmentManager.findFragmentById(R.id.settings) as? RouteFragment)?.onServiceStateChanged()
            is DashboardFragment -> fragment.onServiceStateChanged()
        }

        if (!state.connected) homeSpeed = SpeedDisplayData()
        // A pause repeats Stopped, which the button already shows.
        if (state != shownState || !animate) binding.fab.changeState(state, shownState ?: state, animate)
        shownState = state
        binding.stats.changeState(state, pausedOn(state))
        syncMainControls(showWhenConnected = true, animate = animateControls)
        if (state == BaseService.State.Connecting) errorBar?.dismiss()
        if (msg == null) return
        if (msg == DataStore.serviceError) showServiceError(msg) else snackbar(getString(R.string.vpn_error, msg)).show()
    }

    private var shownState: BaseService.State? = null

    private fun pausedOn(state: BaseService.State): String = if (state != BaseService.State.Stopped) "" else try {
        connection.service?.pausedOn.orEmpty()
    } catch (_: RemoteException) {
        ""
    }

    private var errorBar: Snackbar? = null
    private var errorShown = ""

    /** A failed start stays until the next start, its action or a swipe; the service keeps it for a later visit. */
    private fun showServiceError(message: String) {
        if (errorBar?.isShownOrQueued == true && errorShown == message) return
        errorShown = message
        val bar = snackbar(message).setDuration(Snackbar.LENGTH_INDEFINITE)
        when (DataStore.serviceErrorKind) {
            BaseService.Failure.DNS.name -> bar.setAction(R.string.settings_dns) {
                openSettingsScreen(DnsSettingsFragment::class.java.name, getString(R.string.settings_dns))
            }

            BaseService.Failure.GEO.name -> bar.setAction(R.string.xray_geo_assets_action) {
                openSettingsScreen(XrayGeoSettingsFragment::class.java.name, getString(R.string.xray_geo_assets))
            }

            BaseService.Failure.RULE_SETS.name -> bar.setAction(R.string.rule_set_deferred_action) { confirmStartWithoutRuleSets() }
            else -> bar.setAction(R.string.menu_log) { displayFragmentWithId(R.id.nav_logcat) }
        }
        errorBar = bar.addCallback(object : Snackbar.Callback() {
            override fun onDismissed(transientBottomBar: Snackbar, event: Int) {
                if (event == DISMISS_EVENT_SWIPE || event == DISMISS_EVENT_ACTION) {
                    DataStore.serviceError = ""
                }
            }
        }).also { it.show() }
    }

    /** The next start, within a few minutes, goes without the rule-sets it could not download (DeferredRuleSets). */
    private fun confirmStartWithoutRuleSets() {
        MaterialAlertDialogBuilder(this)
            .setTitle(R.string.rule_set_deferred_title)
            .setMessage(R.string.rule_set_deferred_message)
            .setPositiveButton(R.string.connect) { _, _ ->
                if (DataStore.serviceState.canStop) return@setPositiveButton
                DataStore.startWithoutRuleSets = System.currentTimeMillis()
                startFromUi()
            }
            .setNegativeButton(android.R.string.cancel, null)
            .show()
    }

    /** Shows group [id] when the profiles screen is open; otherwise it opens there next, being the current group. */
    fun showGroup(id: Long) {
        (supportFragmentManager.findFragmentById(R.id.fragment_holder) as? ConfigurationFragment)?.showGroup(id)
    }

    /** The stats bar's long-press menu: the running profile, the live graphs, and tests of the running connection. */
    private fun showStatsMenu() {
        val popup = PopupMenu(this, binding.stats)
        popup.menuInflater.inflate(R.menu.stats_bar_menu, popup.menu)
        popup.menu.findItem(R.id.action_test_speed_current).isEnabled = DataStore.serviceState.connected
        popup.menu.findItem(R.id.action_test_service_current).isEnabled = DataStore.serviceState.connected
        popup.menu.findItem(R.id.action_go_to_running).isEnabled = DataStore.serviceState.started
        popup.setOnMenuItemClickListener { item ->
            when (item.itemId) {
                R.id.action_go_to_running -> (supportFragmentManager.findFragmentById(R.id.fragment_holder)
                    as? ConfigurationFragment)?.showRunningProfile()
                R.id.action_live_graphs -> displayFragmentWithId(R.id.nav_live_graphs)
                R.id.action_test_speed_current -> {
                    if (!TestSessionClient.startCurrent(TestSpec.KIND_SPEED)) {
                        snackbar(R.string.profiles_test_busy).show()
                    } else {
                        ProfileTests.showTestedColumnOfRunning(TestSpec.KIND_SPEED)
                    }
                }
                R.id.action_test_service_current -> ProfileTests.startServiceCurrent(this) {
                    snackbar(R.string.profiles_test_busy).show()
                }
            }
            true
        }
        popup.show()
    }

    override fun snackbarInternal(text: CharSequence): Snackbar {
        return Snackbar.make(binding.coordinator, text, Snackbar.LENGTH_LONG).apply {
            if (binding.fab.visibility == View.VISIBLE) anchorAboveFab()
            else anchorView = null
        }
    }

    // Visibility, not isShown: the saved start error is shown from the first onResume, before the window is attached.
    // The layout listener places the bar once the FAB has been laid out.
    private fun Snackbar.anchorAboveFab() {
        anchorView = binding.fab
        isAnchorViewLayoutListenerEnabled = true
    }

    override fun stateChanged(state: BaseService.State, profileName: String?, msg: String?) {
        changeState(state, msg, true)
    }

    val connection = SagerConnection(SagerConnection.CONNECTION_ID_MAIN_ACTIVITY_FOREGROUND, true)
    override fun onServiceConnected(service: ISagerNetService) = changeState(DataStore.serviceState)
    override fun onServiceDisconnected() = changeState(BaseService.State.Idle)
    override fun onBinderDied() {
        connection.disconnect(this)
        connection.connect(this, this)
    }

    private val connect = registerForActivityResult(VpnRequestActivity.StartService()) {
        if (it) snackbar(R.string.vpn_permission_denied).show()
    }

    private val firstStart = FirstStartPrompts(this)
    private val wifiFlow = WifiPermissionFlow(this)

    fun toggleService() {
        if (DataStore.serviceState == BaseService.State.Stopping) return
        if (DataStore.serviceState.canStop) SagerNet.stopService() else startFromUi()
    }

    /** Wi-Fi rules of the routing profile the selected profile starts with ask for location access once before a start from here. */
    private fun startFromUi() {
        if (DataStore.wifiPermissionAsked || WifiStateAccess.status(this) == WifiStateAccess.Status.OK) {
            return launchConnect()
        }
        lifecycleScope.launch {
            val usesWifi = withContext(Dispatchers.IO) {
                runCatching {
                    val groupId = ProfileManager.getProfile(DataStore.selectedProxy)?.groupId ?: -1L
                    RouteManager.routeFor(groupId).rules.any { rule ->
                        !rule.disabled && (rule.wifi_ssid.any { it.isNotBlank() } || rule.wifi_bssid.any { it.isNotBlank() })
                    }
                }.getOrDefault(false)
            }
            if (usesWifi) {
                DataStore.wifiPermissionAsked = true
                wifiFlow.run { launchConnect() }
            } else {
                launchConnect()
            }
        }
    }

    private fun launchConnect() {
        try {
            connect.launch(null)
        } catch (_: ActivityNotFoundException) {
            VpnRequestActivity.showConsentUnavailable(this)
        } catch (_: SecurityException) {
            VpnRequestActivity.showConsentUnavailable(this)
        }
    }

    // may NOT called when app is in background
    // ONLY do UI update here, write DB in bg process
    override fun cbSpeedUpdate(stats: SpeedDisplayData) {
        homeSpeed = stats
        (currentMainFragment as? NoctwadeHomeFragment)?.renderSpeed(stats)
        binding.stats.updateSpeed(stats.txRateProxy, stats.rxRateProxy)
    }

    override suspend fun cbTrafficUpdate(data: TrafficDataBatch) {
        ProfileManager.postUpdate(data.items)
    }

    /**
     * A sign-in an endpoint of the running profile waits for opens over the app by itself; the notification covers the rest.
     * An open prompt comes back as it is, and the next sign-in waits its turn.
     */
    override fun cbVpnAuthUpdate() {
        if (!lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED)) return
        val state = VpnAuthClient.state.value ?: return
        val open = VpnAuthActivity.openTag?.takeIf { state.challenge(it)?.expired() == false || state.failure(it) != null }
        val tag = open ?: VpnAuthClient.unprompted()?.tag ?: return
        startActivity(VpnAuthActivity.intent(this, tag))
    }

    override fun cbSelectorUpdate(id: Long) {
        // The service stored the selection already: a late update written here would undo a newer pick.
        DataStore.configurationStore.changedElsewhere(SettingsRegistry.PROFILE_ID.key)
    }

    override fun onPreferenceDataStoreChanged(store: PreferenceDataStore, key: String) {
        if (key == SettingsRegistry.SERVICE_MODE.key) onBinderDied()
        if (key == SettingsRegistry.PROFILE_ID.key || key == SettingsRegistry.PROFILE_CURRENT.key) {
            binding.root.post {
                refreshConfigurationProfileState()
                (currentMainFragment as? NoctwadeHomeFragment)?.refreshProfile()
                (currentMainFragment as? NoctwadeServersFragment)?.refreshProfileState()
            }
        }
    }

    override fun onStart() {
        connection.updateConnectionId(SagerConnection.CONNECTION_ID_MAIN_ACTIVITY_FOREGROUND)
        if (connection.outdated) onBinderDied()
        super.onStart()
    }

    override fun onStop() {
        connection.updateConnectionId(SagerConnection.CONNECTION_ID_MAIN_ACTIVITY_BACKGROUND)
        super.onStop()
    }

    override fun onDestroy() {
        super.onDestroy()
        DataStore.configurationStore.unregisterChangeListener(this)
        connection.disconnect(this)
    }

    override fun onKeyDown(keyCode: Int, event: KeyEvent): Boolean {
        // the drawer sits at the start edge: the right one in RTL layouts
        val rtl = binding.root.layoutDirection == View.LAYOUT_DIRECTION_RTL
        val towardsDrawer = if (rtl) KeyEvent.KEYCODE_DPAD_RIGHT else KeyEvent.KEYCODE_DPAD_LEFT
        val awayFromDrawer = if (rtl) KeyEvent.KEYCODE_DPAD_LEFT else KeyEvent.KEYCODE_DPAD_RIGHT
        when (keyCode) {
            towardsDrawer -> {
                if (super.onKeyDown(keyCode, event)) return true
                // Row buttons, grid columns, tabs and toolbar items come first; the drawer opens at the edge.
                val direction = if (rtl) View.FOCUS_RIGHT else View.FOCUS_LEFT
                if (!binding.drawerLayout.isOpen && screenFocusTarget(direction) == null) {
                    binding.drawerLayout.openNavigation()
                    navigation.requestFocus()
                    return true
                }
            }

            awayFromDrawer -> {
                if (binding.drawerLayout.isOpen) {
                    binding.drawerLayout.closeNavigation()
                    return true
                }
            }

            KeyEvent.KEYCODE_DPAD_DOWN -> if (!binding.drawerLayout.isOpen && focusMainControls()) return true

            KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE -> if (SagerNet.isTv) {
                toggleService()
                return true
            }
        }

        if (super.onKeyDown(keyCode, event)) return true
        if (binding.drawerLayout.isOpen) return false

        val fragment =
            supportFragmentManager.findFragmentById(R.id.fragment_holder) as? ToolbarFragment
        return fragment != null && fragment.onKeyDown(keyCode, event)
    }

    /** Where focus would move inside the current screen, when that view is on screen (other tabs' pages are not). */
    private fun screenFocusTarget(direction: Int): View? {
        val focused = currentFocus ?: return null
        val root = supportFragmentManager.findFragmentById(R.id.fragment_holder)?.view as? ViewGroup ?: return null
        if (!focused.isInside(root)) return null
        return FocusFinder.getInstance().findNextFocus(root, focused, direction)
            ?.takeIf { it.getGlobalVisibleRect(Rect()) }
    }

    /** D-pad down past the end of the screen's content reaches the FAB, then the stats bar (they float over it). */
    private fun focusMainControls(): Boolean {
        val focused = currentFocus ?: return false
        val root = supportFragmentManager.findFragmentById(R.id.fragment_holder)?.view ?: return false
        if (!focused.isInside(root)) return false
        var parent = focused.parent
        while (parent is View && parent !== root) {
            if (parent.canScrollVertically(1)) return false
            parent = parent.parent
        }
        // Other tabs' pages beside the pager are focusable too: go to what is visible below, if anything.
        screenFocusTarget(View.FOCUS_DOWN)?.let { return it.requestFocus() }
        return when {
            binding.fab.isShown && binding.fab.isFocusable -> binding.fab.requestFocus()
            binding.stats.isShown && binding.stats.isFocusable -> binding.stats.requestFocus()
            else -> false
        }
    }

    private fun View.isInside(root: View): Boolean {
        var view: View? = this
        while (view != null) {
            if (view === root) return true
            view = view.parent as? View
        }
        return false
    }

}
