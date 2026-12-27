package com.ios.safari.engine

import android.Manifest
import android.app.AlertDialog
import android.app.DownloadManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.view.View
import android.webkit.URLUtil
import android.webkit.ValueCallback
import android.webkit.WebChromeClient
import androidx.compose.runtime.mutableStateMapOf
import androidx.core.content.ContextCompat
import com.ios.safari.data.ContextMenuTarget
import com.ios.safari.data.DownloadItem
import com.ios.safari.data.JsDialogRequest
import com.ios.safari.data.ReaderArticle
import com.ios.safari.data.SafariSettings
import com.ios.safari.data.SslDetails
import com.ios.safari.util.BrowserUtils
import kotlinx.coroutines.launch
import org.mozilla.geckoview.AllowOrDeny
import org.mozilla.geckoview.GeckoResult
import org.mozilla.geckoview.GeckoRuntime
import org.mozilla.geckoview.GeckoRuntimeSettings
import org.mozilla.geckoview.GeckoSession
import org.mozilla.geckoview.GeckoSessionSettings
import org.mozilla.geckoview.GeckoView
import org.mozilla.geckoview.StorageController
import org.mozilla.geckoview.WebExtension
import org.mozilla.geckoview.WebResponse
import java.text.SimpleDateFormat
import java.util.Locale

data class TabLiveState(
    val progress: Float = 0f,
    val isLoading: Boolean = false,
    val canGoBack: Boolean = false,
    val canGoForward: Boolean = false,
    val trackersBlocked: Int = 0,
    val backHistory: List<Pair<String, String>> = emptyList(),
    val forwardHistory: List<Pair<String, String>> = emptyList()
)

interface SafariWebViewCallbacks {
    fun getUserScripts(): List<com.ios.safari.data.UserScript> = emptyList()
    fun getSettings(): SafariSettings
    fun isDarkModeEffective(): Boolean
    fun getHiddenSelectorsForHost(host: String): List<String>
    fun getZoomForHost(host: String): Int
    fun getDesktopForHost(host: String, tabDefault: Boolean): Boolean
    fun getAllowlistedAdBlockDomains(): Set<String>
    fun getCustomBlockedDomains(): Set<String>
    fun isAdaptiveDarkAllowedForHost(host: String): Boolean
    fun onPageUrlChanged(tabId: String, url: String, isPrivate: Boolean)
    fun onPageTitleChanged(tabId: String, title: String, isPrivate: Boolean)
    fun onPageFinished(tabId: String, url: String, title: String, isPrivate: Boolean)
    fun onThemeColorDetected(tabId: String, hexColor: String?)
    fun onTrackerBlocked(tabId: String, pageHost: String, trackerHost: String, category: String)
    fun onScrollChanged(tabId: String, scrollY: Int, deltaY: Int)
    fun onOpenNewTab(url: String, isPrivate: Boolean, selectImmediately: Boolean)
    /** A tab for a window the page opens itself; returns its id, and nothing is loaded into it here. */
    fun onOpenPopup(openerTabId: String, isPrivate: Boolean): String
    fun onClosePopup(tabId: String, openerTabId: String)
    fun onShowJsDialog(request: JsDialogRequest)
    fun onShowContextMenu(target: ContextMenuTarget)
    fun onDownloadStarted(item: DownloadItem)
    fun onShowFileChooser(callback: ValueCallback<Array<Uri>>, acceptTypes: Array<String>)
    fun onRequestSystemPermissions(permissions: List<String>, onResult: (granted: Set<String>) -> Unit)
    fun onShowFullscreenVideo(view: View, callback: WebChromeClient.CustomViewCallback)
    fun onHideFullscreenVideo()
    fun onFindMatchUpdated(activeMatchOrdinal: Int, numberOfMatches: Int, isDone: Boolean)
    fun onDistractionSelectorPicked(selector: String)
    fun onPasswordMessage(tabId: String, origin: Uri, message: String, isPrivate: Boolean) {}
}

/** The one Firefox engine of the process, with uBlock Origin on by default. */
object VidrioEngine {
    private const val UBO_ID = "uBlock0@raymondhill.net"
    private const val UBO_URL = "https://addons.mozilla.org/firefox/downloads/latest/ublock-origin/latest.xpi"
    private var runtime: GeckoRuntime? = null
    /** Our own built-in extension: the way into the pages for passwords and the reader. */
    var pageExtension: GeckoResult<WebExtension>? = null
        private set

    fun runtime(context: Context): GeckoRuntime = runtime ?: GeckoRuntime.create(context.applicationContext).also {
        runtime = it
        setUpBlocker(it)
        pageExtension = it.webExtensionController
            .ensureBuiltIn("resource://android/assets/vidrio-ext/", "vidrio@kuuzeeai.com")
            .also { installed ->
                installed.accept(
                    { ext -> if (ext != null) it.webExtensionController.setAllowedInPrivateBrowsing(ext, true) },
                    { error -> android.util.Log.e("Vidrio", "page extension failed", error) }
                )
            }
    }

    private fun setUpBlocker(runtime: GeckoRuntime) {
        val controller = runtime.webExtensionController
        controller.setPromptDelegate(object : org.mozilla.geckoview.WebExtensionController.PromptDelegate {
            override fun onInstallPromptRequest(
                extension: WebExtension,
                permissions: Array<out String>,
                origins: Array<out String>,
                dataCollectionPermissions: Array<out String>
            ): GeckoResult<WebExtension.PermissionPromptResponse> =
                GeckoResult.fromValue(WebExtension.PermissionPromptResponse(true, true, false))
        })
        controller.list().accept { list ->
            val ubo = list?.firstOrNull { it.id == UBO_ID }
            if (ubo == null) {
                controller.install(UBO_URL).accept(
                    { ext -> if (ext != null) controller.setAllowedInPrivateBrowsing(ext, true) },
                    { error -> android.util.Log.e("Vidrio", "uBlock install failed", error) }
                )
            } else {
                controller.update(ubo).accept({ }, { })
            }
        }
    }
}

class SafariWebViewManager(
    private val context: Context,
    private val callbacks: SafariWebViewCallbacks
) {
    private val sessions = mutableMapOf<String, GeckoSession>()
    private val webViews = mutableMapOf<String, GeckoView>()
    private val tabUrls = mutableMapOf<String, String>()
    private val tabTitles = mutableMapOf<String, String>()
    private val security = mutableMapOf<String, GeckoSession.ProgressDelegate.SecurityInformation>()
    private val scrollDeltaFrom = mutableMapOf<String, Int>()
    /** Windows opened by pages, mapped to the tab that opened each. */
    private val popupOpeners = HashMap<String, String>()

    val liveStates = mutableStateMapOf<String, TabLiveState>()
    val thumbnails = mutableStateMapOf<String, Bitmap>()
    val faviconsByTab = mutableStateMapOf<String, Bitmap>()
    val faviconsByHost = mutableStateMapOf<String, Bitmap>()
    val scrollPositions = mutableStateMapOf<String, Int>()

    companion object {
        const val MOBILE_USER_AGENT =
            "Mozilla/5.0 (Android 14; Mobile; rv:140.0) Gecko/140.0 Firefox/140.0"
    }

    private val runtime: GeckoRuntime get() = VidrioEngine.runtime(context)

    fun getOrCreateWebView(tabId: String, isPrivate: Boolean, desktopMode: Boolean): GeckoView {
        webViews[tabId]?.let { return it }
        val session = sessions[tabId] ?: newSession(tabId, isPrivate, desktopMode).also { it.open(runtime) }
        val view = PullGeckoView(context) { (scrollPositions[tabId] ?: 0) <= 0 }
        // Without the activity, GeckoView silently ignores printing
        view.setActivityContextDelegate { context }
        view.coverUntilFirstPaint(
            if (callbacks.isDarkModeEffective()) android.graphics.Color.BLACK else android.graphics.Color.WHITE
        )
        view.setSession(session)
        webViews[tabId] = view
        return view
    }

    fun getExistingWebView(tabId: String): GeckoView? = webViews[tabId]

    /** Loads the tab's address the first time its page is shown. */
    fun ensureLoaded(tabId: String, url: String) {
        if (tabUrls[tabId] == null && url.isNotBlank() && url != "about:blank") {
            tabUrls[tabId] = url
            sessions[tabId]?.loadUri(url)
        }
    }

    private fun newSession(tabId: String, isPrivate: Boolean, desktopMode: Boolean): GeckoSession {
        applyRuntimeSettings()
        val session = GeckoSession(
            GeckoSessionSettings.Builder()
                .usePrivateMode(isPrivate)
                .userAgentMode(uaMode(desktopMode))
                .viewportMode(viewport(desktopMode))
                .build()
        )
        sessions[tabId] = session
        attach(session, tabId, isPrivate, desktopMode)
        return session
    }

    private val iconScope = kotlinx.coroutines.MainScope()
    private val iconsAsked = HashSet<String>()

    /** Private tabs only reuse icons already here: fetching one would leave the private session. */
    private fun loadFavicon(tabId: String, url: String, isPrivate: Boolean) {
        val host = BrowserUtils.extractHost(url)
        val known = faviconsByHost[host]
        if (known != null) faviconsByTab[tabId] = known else faviconsByTab.remove(tabId)
        if (known != null || isPrivate || host.isBlank() || !iconsAsked.add(host)) return
        iconScope.launch {
            val icon = com.ios.safari.data.WebAppIcon.fetch(url) ?: return@launch
            val small = Bitmap.createScaledBitmap(icon, 96, 96, true)
            faviconsByHost[host] = small
            if (BrowserUtils.extractHost(tabUrls[tabId].orEmpty()) == host) faviconsByTab[tabId] = small
        }
    }

    private fun uaMode(desktop: Boolean) =
        if (desktop) GeckoSessionSettings.USER_AGENT_MODE_DESKTOP else GeckoSessionSettings.USER_AGENT_MODE_MOBILE

    private fun viewport(desktop: Boolean) =
        if (desktop) GeckoSessionSettings.VIEWPORT_MODE_DESKTOP else GeckoSessionSettings.VIEWPORT_MODE_MOBILE

    private fun attach(session: GeckoSession, tabId: String, isPrivate: Boolean, desktopMode: Boolean) {
        session.navigationDelegate = object : GeckoSession.NavigationDelegate {
            override fun onLocationChange(
                session: GeckoSession,
                url: String?,
                perms: MutableList<GeckoSession.PermissionDelegate.ContentPermission>,
                hasUserGesture: Boolean
            ) {
                if (url == null || url == "about:blank") return
                tabUrls[tabId] = url
                callbacks.onPageUrlChanged(tabId, url, isPrivate)
            }

            override fun onCanGoBack(session: GeckoSession, canGoBack: Boolean) {
                update(tabId) { it.copy(canGoBack = canGoBack) }
            }

            override fun onCanGoForward(session: GeckoSession, canGoForward: Boolean) {
                update(tabId) { it.copy(canGoForward = canGoForward) }
            }

            override fun onLoadRequest(
                session: GeckoSession,
                request: GeckoSession.NavigationDelegate.LoadRequest
            ): GeckoResult<AllowOrDeny>? {
                val scheme = request.uri.substringBefore(':').lowercase()
                if (scheme in setOf("http", "https", "about", "data", "blob", "moz-extension")) return null
                runCatching {
                    val intent = if (scheme == "intent") Intent.parseUri(request.uri, Intent.URI_INTENT_SCHEME)
                    else Intent(Intent.ACTION_VIEW, Uri.parse(request.uri))
                    intent.addCategory(Intent.CATEGORY_BROWSABLE)
                    intent.component = null
                    intent.selector = null
                    intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    context.startActivity(intent)
                }
                return GeckoResult.fromValue(AllowOrDeny.DENY)
            }

            // The engine opens the returned session and loads the address itself
            override fun onNewSession(session: GeckoSession, uri: String): GeckoResult<GeckoSession>? {
                val popupId = callbacks.onOpenPopup(tabId, isPrivate)
                popupOpeners[popupId] = tabId
                tabUrls[popupId] = uri
                return GeckoResult.fromValue(newSession(popupId, isPrivate, desktopMode))
            }
        }

        session.progressDelegate = object : GeckoSession.ProgressDelegate {
            override fun onPageStart(session: GeckoSession, url: String) {
                update(tabId) { it.copy(isLoading = true, progress = 0.08f) }
            }

            override fun onPageStop(session: GeckoSession, success: Boolean) {
                update(tabId) { it.copy(isLoading = false, progress = 1f) }
                val url = tabUrls[tabId] ?: return
                val title = tabTitles[tabId]?.takeIf { it.isNotBlank() } ?: BrowserUtils.formatDisplayDomain(url)
                callbacks.onPageFinished(tabId, url, title, isPrivate)
                loadFavicon(tabId, url, isPrivate)
                webViews[tabId]?.postDelayed({ captureThumbnail(tabId) }, 300L)
                // Again once late images and entrance animations are drawn
                webViews[tabId]?.postDelayed({ captureThumbnail(tabId) }, 2000L)
            }

            override fun onProgressChange(session: GeckoSession, progress: Int) {
                update(tabId) { it.copy(progress = progress / 100f, isLoading = progress in 1..99) }
            }

            override fun onSecurityChange(
                session: GeckoSession,
                securityInfo: GeckoSession.ProgressDelegate.SecurityInformation
            ) {
                security[tabId] = securityInfo
            }
        }

        session.scrollDelegate = object : GeckoSession.ScrollDelegate {
            override fun onScrollChanged(session: GeckoSession, scrollX: Int, scrollY: Int) {
                val delta = scrollY - (scrollDeltaFrom[tabId] ?: 0)
                scrollDeltaFrom[tabId] = scrollY
                callbacks.onScrollChanged(tabId, scrollY, delta)
            }
        }

        session.historyDelegate = object : GeckoSession.HistoryDelegate {
            override fun onHistoryStateChange(
                session: GeckoSession,
                historyList: GeckoSession.HistoryDelegate.HistoryList
            ) {
                val entries = historyList.map {
                    it.title.ifBlank { BrowserUtils.formatDisplayDomain(it.uri) } to it.uri
                }
                val current = historyList.currentIndex
                if (current !in entries.indices) return
                update(tabId) {
                    it.copy(
                        backHistory = entries.subList(0, current).reversed(),
                        forwardHistory = entries.subList(current + 1, entries.size)
                    )
                }
            }
        }

        session.contentDelegate = object : GeckoSession.ContentDelegate {
            override fun onTitleChange(session: GeckoSession, title: String?) {
                if (title.isNullOrBlank()) return
                tabTitles[tabId] = title
                callbacks.onPageTitleChanged(tabId, title, isPrivate)
            }

            override fun onContextMenu(
                session: GeckoSession,
                screenX: Int,
                screenY: Int,
                element: GeckoSession.ContentDelegate.ContextElement
            ) {
                val link = element.linkUri
                val image = element.srcUri.takeIf {
                    element.type == GeckoSession.ContentDelegate.ContextElement.TYPE_IMAGE
                }
                val target = when {
                    link != null && image != null -> ContextMenuTarget(url = link, imageUrl = image, type = "image_link")
                    link != null -> ContextMenuTarget(url = link, type = "link")
                    image != null -> ContextMenuTarget(url = image, imageUrl = image, type = "image")
                    else -> return
                }
                callbacks.onShowContextMenu(target)
            }

            override fun onExternalResponse(session: GeckoSession, response: WebResponse) {
                fun header(name: String) =
                    response.headers.entries.firstOrNull { it.key.equals(name, true) }?.value
                val mime = header("content-type")?.substringBefore(';') ?: "application/octet-stream"
                val name = URLUtil.guessFileName(response.uri, header("content-disposition"), mime)
                runCatching { response.body?.close() }
                enqueueDownload(
                    response.uri, name, mime, MOBILE_USER_AGENT,
                    header("content-length")?.toLongOrNull() ?: 0L, isPrivate
                )
            }

            override fun onCloseRequest(session: GeckoSession) {
                val opener = popupOpeners.remove(tabId) ?: return
                callbacks.onClosePopup(tabId, opener)
            }

            override fun onFullScreen(session: GeckoSession, fullScreen: Boolean) {
                if (fullScreen) showFullscreen(tabId, session) else callbacks.onHideFullscreenVideo()
            }

            override fun onCrash(session: GeckoSession) = recover(tabId, session)
            override fun onKill(session: GeckoSession) = recover(tabId, session)
        }

        session.promptDelegate = prompts(tabId)
        session.permissionDelegate = permissions()
        VidrioEngine.pageExtension?.accept { ext ->
            if (ext != null) session.webExtensionController
                .setMessageDelegate(ext, pageMessages(tabId, isPrivate), "vidrio")
        }
    }

    private val ports = mutableMapOf<String, WebExtension.Port>()
    private val pending = mutableMapOf<Int, (String?) -> Unit>()
    private var lastRequest = 0
    private val replies = android.os.Handler(android.os.Looper.getMainLooper())

    private fun pageMessages(tabId: String, isPrivate: Boolean) = object : WebExtension.MessageDelegate {
        override fun onConnect(port: WebExtension.Port) {
            if (!port.sender.isTopLevel) return
            ports[tabId] = port
            port.setDelegate(object : WebExtension.PortDelegate {
                override fun onPortMessage(message: Any, port: WebExtension.Port) {
                    val data = message as? org.json.JSONObject ?: return
                    when (data.optString("type")) {
                        "result" -> pending.remove(data.optInt("id"))?.invoke(data.optString("value"))
                        "password" -> {
                            val origin = Uri.parse(port.sender.url)
                            if (origin.scheme == "https") callbacks.onPasswordMessage(
                                tabId, origin, data.optString("message"), isPrivate
                            )
                        }
                    }
                }

                override fun onDisconnect(port: WebExtension.Port) {
                    if (ports[tabId] === port) ports.remove(tabId)
                }
            })
            port.postMessage(org.json.JSONObject().put("once", true).put("js", PasswordScripts.WATCH_JS))
            val zoom = callbacks.getZoomForHost(BrowserUtils.extractHost(tabUrls[tabId].orEmpty()))
            if (zoom != 100) setZoom(tabId, zoom)
        }
    }

    fun currentUrl(tabId: String): String? = tabUrls[tabId]

    /** Moves the page to a view over the whole window and gives it back on the way out. */
    private fun showFullscreen(tabId: String, session: GeckoSession) {
        // The page stays where it is and the browser hides around it; the empty view is never seen
        val placeholder = View(context).apply { visibility = View.GONE }
        callbacks.onShowFullscreenVideo(placeholder, WebChromeClient.CustomViewCallback {
            if (sessions[tabId] === session) session.exitFullScreen()
        })
    }

    private fun permissions() = object : GeckoSession.PermissionDelegate {
        override fun onAndroidPermissionsRequest(
            session: GeckoSession,
            permissions: Array<out String>?,
            callback: GeckoSession.PermissionDelegate.Callback
        ) {
            val wanted = permissions?.toList().orEmpty()
            callbacks.onRequestSystemPermissions(wanted) { granted ->
                // Approximate location alone is enough; anything else needs every permission
                val location = wanted.all { it.endsWith("_LOCATION") }
                if (if (location) granted.isNotEmpty() else granted.containsAll(wanted)) callback.grant()
                else callback.reject()
            }
        }

        override fun onContentPermissionRequest(
            session: GeckoSession,
            perm: GeckoSession.PermissionDelegate.ContentPermission
        ): GeckoResult<Int>? {
            val what = when (perm.permission) {
                GeckoSession.PermissionDelegate.PERMISSION_GEOLOCATION -> "use your current location"
                GeckoSession.PermissionDelegate.PERMISSION_MEDIA_KEY_SYSTEM_ACCESS -> "play protected content"
                else -> return GeckoResult.fromValue(GeckoSession.PermissionDelegate.ContentPermission.VALUE_PROMPT)
            }
            val result = GeckoResult<Int>()
            ask(perm.uri, what) { allowed ->
                result.complete(
                    if (allowed) GeckoSession.PermissionDelegate.ContentPermission.VALUE_ALLOW
                    else GeckoSession.PermissionDelegate.ContentPermission.VALUE_DENY
                )
            }
            return result
        }

        override fun onMediaPermissionRequest(
            session: GeckoSession,
            uri: String,
            video: Array<out GeckoSession.PermissionDelegate.MediaSource>?,
            audio: Array<out GeckoSession.PermissionDelegate.MediaSource>?,
            callback: GeckoSession.PermissionDelegate.MediaCallback
        ) {
            val what = when {
                video != null && audio != null -> "camera and microphone"
                video != null -> "camera"
                else -> "microphone"
            }
            ask(uri, "use your $what") { allowed ->
                if (allowed) callback.grant(video?.firstOrNull(), audio?.firstOrNull()) else callback.reject()
            }
        }
    }

    private fun ask(uri: String, what: String, answer: (Boolean) -> Unit) {
        val host = BrowserUtils.extractHost(uri).ifBlank { uri }
        callbacks.onShowJsDialog(
            JsDialogRequest(
                type = "confirm",
                message = "\"$host\" would like to $what.",
                onConfirm = { answer(true) },
                onCancel = { answer(false) }
            )
        )
    }

    /** A dead content process leaves the session closed: open it again on the same address. */
    private fun recover(tabId: String, session: GeckoSession) {
        if (!session.isOpen) session.open(runtime)
        tabUrls[tabId]?.let { session.loadUri(it) }
    }

    private fun prompts(tabId: String) = object : GeckoSession.PromptDelegate {
        override fun onAlertPrompt(
            session: GeckoSession,
            prompt: GeckoSession.PromptDelegate.AlertPrompt
        ): GeckoResult<GeckoSession.PromptDelegate.PromptResponse> {
            val result = GeckoResult<GeckoSession.PromptDelegate.PromptResponse>()
            val done: (String?) -> Unit = { result.complete(prompt.dismiss()) }
            callbacks.onShowJsDialog(
                JsDialogRequest(type = "alert", message = prompt.message.orEmpty(), onConfirm = done, onCancel = { done(null) })
            )
            return result
        }

        override fun onButtonPrompt(
            session: GeckoSession,
            prompt: GeckoSession.PromptDelegate.ButtonPrompt
        ): GeckoResult<GeckoSession.PromptDelegate.PromptResponse> {
            val result = GeckoResult<GeckoSession.PromptDelegate.PromptResponse>()
            callbacks.onShowJsDialog(
                JsDialogRequest(
                    type = "confirm",
                    message = prompt.message.orEmpty(),
                    onConfirm = {
                        result.complete(prompt.confirm(GeckoSession.PromptDelegate.ButtonPrompt.Type.POSITIVE))
                    },
                    onCancel = {
                        result.complete(prompt.confirm(GeckoSession.PromptDelegate.ButtonPrompt.Type.NEGATIVE))
                    }
                )
            )
            return result
        }

        override fun onTextPrompt(
            session: GeckoSession,
            prompt: GeckoSession.PromptDelegate.TextPrompt
        ): GeckoResult<GeckoSession.PromptDelegate.PromptResponse> {
            val result = GeckoResult<GeckoSession.PromptDelegate.PromptResponse>()
            callbacks.onShowJsDialog(
                JsDialogRequest(
                    type = "prompt",
                    message = prompt.message.orEmpty(),
                    defaultValue = prompt.defaultValue.orEmpty(),
                    onConfirm = { value -> result.complete(prompt.confirm(value ?: "")) },
                    onCancel = { result.complete(prompt.dismiss()) }
                )
            )
            return result
        }

        // Drop-down lists of a page (<select>) are drawn by the app
        override fun onChoicePrompt(
            session: GeckoSession,
            prompt: GeckoSession.PromptDelegate.ChoicePrompt
        ): GeckoResult<GeckoSession.PromptDelegate.PromptResponse>? {
            val view = webViews[tabId] ?: return null
            val choices = prompt.choices.flatMap { it.items?.toList() ?: listOf(it) }
                .filter { !it.separator && !it.disabled }
            val result = GeckoResult<GeckoSession.PromptDelegate.PromptResponse>()
            var picked = false
            AlertDialog.Builder(view.context)
                .setItems(choices.map { it.label }.toTypedArray()) { _, index ->
                    picked = true
                    result.complete(prompt.confirm(choices[index]))
                }
                .setOnDismissListener { if (!picked) result.complete(prompt.dismiss()) }
                .show()
            return result
        }

        override fun onFilePrompt(
            session: GeckoSession,
            prompt: GeckoSession.PromptDelegate.FilePrompt
        ): GeckoResult<GeckoSession.PromptDelegate.PromptResponse> {
            val result = GeckoResult<GeckoSession.PromptDelegate.PromptResponse>()
            val callback = ValueCallback<Array<Uri>> { uris ->
                result.complete(
                    if (uris == null || uris.isEmpty()) prompt.dismiss()
                    else if (prompt.type == GeckoSession.PromptDelegate.FilePrompt.Type.MULTIPLE) prompt.confirm(context, uris)
                    else prompt.confirm(context, uris[0])
                )
            }
            val types = prompt.mimeTypes?.map { it.toString() }?.toTypedArray() ?: emptyArray()
            callbacks.onShowFileChooser(callback, types)
            return result
        }
    }

    private fun applyRuntimeSettings() {
        val settings = runtime.settings
        settings.setJavaScriptEnabled(callbacks.getSettings().javaScriptEnabled)
        settings.setPreferredColorScheme(
            if (callbacks.isDarkModeEffective()) GeckoRuntimeSettings.COLOR_SCHEME_DARK
            else GeckoRuntimeSettings.COLOR_SCHEME_LIGHT
        )
    }

    fun applyColorScheme() = applyRuntimeSettings()

    fun applyAllSettings() = applyRuntimeSettings()

    fun loadUrl(tabId: String, url: String, isPrivate: Boolean, desktopMode: Boolean) {
        getOrCreateWebView(tabId, isPrivate, desktopMode)
        tabUrls[tabId] = url
        sessions[tabId]?.loadUri(url)
    }

    fun reload(tabId: String) {
        sessions[tabId]?.reload()
    }

    fun stopLoading(tabId: String) {
        sessions[tabId]?.stop()
    }

    fun goBack(tabId: String): Boolean {
        if (liveStates[tabId]?.canGoBack != true) return false
        sessions[tabId]?.goBack()
        return true
    }

    fun goForward(tabId: String): Boolean {
        if (liveStates[tabId]?.canGoForward != true) return false
        sessions[tabId]?.goForward()
        return true
    }

    fun goToHistoryIndex(tabId: String, steps: Int) {
        val current = liveStates[tabId]?.backHistory?.size ?: return
        sessions[tabId]?.gotoHistoryIndex(current + steps)
    }

    fun setDesktopMode(tabId: String, desktop: Boolean) {
        val session = sessions[tabId] ?: return
        session.settings.setUserAgentMode(uaMode(desktop))
        session.settings.setViewportMode(viewport(desktop))
        session.reload()
    }

    fun findOnPage(tabId: String, query: String) {
        if (query.isBlank()) clearFind(tabId) else find(tabId, query, 0)
    }

    fun findNext(tabId: String, forward: Boolean) {
        find(tabId, null, if (forward) 0 else GeckoSession.FINDER_FIND_BACKWARDS)
    }

    private fun find(tabId: String, query: String?, flags: Int) {
        val finder = sessions[tabId]?.finder ?: return
        finder.setDisplayFlags(GeckoSession.FINDER_DISPLAY_HIGHLIGHT_ALL)
        finder.find(query, flags).accept { result ->
            if (result != null) callbacks.onFindMatchUpdated((result.current - 1).coerceAtLeast(0), result.total, true)
        }
    }

    fun clearFind(tabId: String) {
        sessions[tabId]?.finder?.clear()
    }

    // Not ported to the new engine yet: these need a helper extension to run code in the page
    fun setZoom(tabId: String, percent: Int) {
        evaluate(tabId, "document.documentElement.style.zoom='$percent%'") {}
    }
    fun countOnPage(tabId: String, query: String, onResult: (Int) -> Unit) = onResult(0)
    /** Like WebView's evaluateJavascript: the result arrives as JSON, or null if the page can't answer. */
    fun evaluate(tabId: String, script: String, onResult: (String?) -> Unit) {
        val port = ports[tabId] ?: return onResult(null)
        val id = ++lastRequest
        pending[id] = onResult
        port.postMessage(org.json.JSONObject().put("id", id).put("js", script))
        replies.postDelayed({ pending.remove(id)?.invoke(null) }, 5000L)
    }

    fun extractReaderArticle(tabId: String, onResult: (ReaderArticle?) -> Unit) {
        evaluate(tabId, SafariScripts.EXTRACT_READER_ARTICLE_JS) { raw ->
            onResult(runCatching { parseArticle(tabId, raw!!) }.getOrNull())
        }
    }

    private fun parseArticle(tabId: String, raw: String): ReaderArticle {
        // The result is a JSON string literal that holds the article's JSON
        val text = org.json.JSONTokener(raw).nextValue() as? String ?: raw
        val obj = org.json.JSONObject(text)
        val array = obj.optJSONArray("blocks")
        val blocks = (0 until (array?.length() ?: 0)).map { i ->
            val block = array!!.getJSONObject(i)
            com.ios.safari.data.ReaderBlock(
                type = block.optString("type", "p"),
                text = block.optString("text", ""),
                src = block.optString("src", "")
            )
        }
        return ReaderArticle(
            title = obj.optString("title", "").ifBlank { tabTitles[tabId] ?: "Article" },
            byline = obj.optString("byline", ""),
            siteName = obj.optString("siteName", ""),
            heroImage = obj.optString("heroImage", ""),
            readMinutes = obj.optInt("readMinutes", 1).coerceAtLeast(1),
            blocks = blocks
        )
    }
    fun setDistractionControl(tabId: String, enabled: Boolean) {}
    fun animateHideDistraction(tabId: String) {}
    fun clearHiddenDistractions(tabId: String) {}
    fun printCurrentPage(tabId: String, jobName: String) {
        sessions[tabId]?.printPageContent()
    }
    fun refreshPageEnhancements(tabId: String) {}

    fun getSslDetails(tabId: String, url: String): SslDetails {
        val info = security[tabId]
        val cert = info?.certificate
        val df = SimpleDateFormat("MMM d, yyyy", Locale.getDefault())
        return SslDetails(
            url = url,
            host = BrowserUtils.extractHost(url).ifBlank { url },
            isSecure = BrowserUtils.isSecureUrl(url) && info?.isSecure != false,
            issuedTo = cert?.subjectX500Principal?.name.orEmpty(),
            issuedBy = cert?.issuerX500Principal?.name.orEmpty(),
            validFrom = cert?.notBefore?.let { df.format(it) }.orEmpty(),
            validUntil = cert?.notAfter?.let { df.format(it) }.orEmpty(),
            trackersBlockedOnPage = 0
        )
    }

    fun captureThumbnail(tabId: String) {
        val view = webViews[tabId] ?: return
        if (!view.isAttachedToWindow || view.width <= 0 || view.height <= 0) return
        runCatching {
            view.capturePixels().accept({ full ->
                if (full != null) {
                    val width = (full.width * 0.55f).toInt().coerceIn(120, 720)
                    val height = (full.height * width / full.width).coerceAtLeast(1)
                    thumbnails[tabId] = Bitmap.createScaledBitmap(full, width, height, true)
                }
            }, { })
        }
    }

    fun enqueueDownload(
        url: String,
        fileName: String,
        mimeType: String = "application/octet-stream",
        userAgent: String? = null,
        contentLength: Long = 0L,
        isPrivate: Boolean = false
    ) {
        val item = DownloadItem(
            fileName = fileName,
            url = url,
            mimeType = mimeType,
            sizeBytes = contentLength.coerceAtLeast(0L),
            status = "failed"
        )
        try {
            val dm = context.getSystemService(Context.DOWNLOAD_SERVICE) as DownloadManager
            val request = DownloadManager.Request(Uri.parse(url)).apply {
                setTitle(fileName)
                setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED)
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q ||
                    ContextCompat.checkSelfPermission(context, Manifest.permission.WRITE_EXTERNAL_STORAGE) ==
                    PackageManager.PERMISSION_GRANTED
                ) {
                    setDestinationInExternalPublicDir(Environment.DIRECTORY_DOWNLOADS, fileName)
                } else {
                    setDestinationInExternalFilesDir(context, Environment.DIRECTORY_DOWNLOADS, fileName)
                }
                if (!userAgent.isNullOrBlank()) addRequestHeader("User-Agent", userAgent)
            }
            callbacks.onDownloadStarted(item.copy(systemDownloadId = dm.enqueue(request), status = "downloading"))
        } catch (_: Exception) {
            callbacks.onDownloadStarted(item)
        }
    }

    fun destroyTabWebView(tabId: String) {
        popupOpeners.remove(tabId)
        webViews.remove(tabId)?.releaseSession()
        sessions.remove(tabId)?.close()
        tabUrls.remove(tabId)
        tabTitles.remove(tabId)
        security.remove(tabId)
        scrollDeltaFrom.remove(tabId)
        liveStates.remove(tabId)
        thumbnails.remove(tabId)
        faviconsByTab.remove(tabId)
        scrollPositions.remove(tabId)
    }

    fun clearAllWebsiteData() {
        runtime.storageController.clearData(StorageController.ClearFlags.ALL)
    }

    fun destroyAll() {
        sessions.keys.toList().forEach { destroyTabWebView(it) }
    }

    private fun update(tabId: String, transform: (TabLiveState) -> TabLiveState) {
        liveStates[tabId] = transform(liveStates[tabId] ?: TabLiveState())
    }
}
