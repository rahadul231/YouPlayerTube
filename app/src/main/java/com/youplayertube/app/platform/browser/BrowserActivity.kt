package com.youplayertube.app.platform.browser

import android.os.*
import android.content.*
import android.graphics.Bitmap
import android.net.Uri
import android.net.http.SslError
import android.webkit.*
import android.view.ViewGroup
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.browser.customtabs.CustomTabsIntent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.*
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.*
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.webkit.WebViewAssetLoader
import com.youplayertube.app.YouPlayerTubeApplication
import com.youplayertube.app.domain.browser.*
import com.youplayertube.app.ui.AccessiblePalette
import com.youplayertube.app.ui.browser.*
import kotlinx.coroutines.launch
import java.io.ByteArrayInputStream
import java.util.concurrent.atomic.AtomicReference
import java.util.concurrent.atomic.AtomicInteger

/** Activity/window-owned browser; never owns a native player or converts page URLs to media. */
class BrowserActivity:ComponentActivity(){
    internal lateinit var model:BrowserViewModel;private set
    internal lateinit var web:WebView;private set
    private val pageOrigin=AtomicReference<BrowserUrl?>(null)
    private val disabled=AtomicReference<Set<String>>(emptySet())
    private val counter=AtomicInteger()
    private var count by mutableIntStateOf(0)
    private var page by mutableStateOf(false)
    private var address by mutableStateOf("")
    private var status by mutableStateOf<String?>(null)
    private var canBack by mutableStateOf(false)
    private var canForward by mutableStateOf(false)
    private var loading by mutableStateOf(false)
    private var external by mutableStateOf<BrowserUrl?>(null)
    private var clearWebsiteData by mutableStateOf(false)
    private val filter=PilotRequestFilter()
    private var rendererDestroyed=false
    override fun onCreate(savedInstanceState:Bundle?){
        super.onCreate(savedInstanceState)
        val app=(application as YouPlayerTubeApplication).container
        // Browser media is a separate owner. Pause, never close/reset, the native
        // queue before opening the pilot; returning does not create duplicate audio.
        // A buffering/preparing player can intend to play while isPlaying is false.
        // Pause that intent as well so it cannot become audible after browser entry.
        if(app.playback.player.playWhenReady)app.playback.pause()
        model=ViewModelProvider(this,viewModelFactory{initializer{BrowserViewModel(createSavedStateHandle(),app.browser)}})[BrowserViewModel::class.java]
        web=createWebView()
        page=model.url.isNotEmpty();address=model.url
        intent.getStringExtra("provider_url")?.let{raw->runCatching{BrowserUrl.parse(raw)}.getOrNull()?.takeIf{BrowserPolicy.externalOnly(it)}?.let{external=it}}
        lifecycleScope.launch{model.state.collect{disabled.set(it.settings.disabledHosts)}}
        setContent{MaterialTheme(colorScheme=AccessiblePalette.colors){BrowserContent()}}
    }
    private fun response(text:String,code:Int=403,mime:String="text/plain")=WebResourceResponse(mime,"UTF-8",code,if(code==200)"OK" else "Blocked",mapOf("Cache-Control" to "no-store"),ByteArrayInputStream(text.toByteArray()))
    @Suppress("SetJavaScriptEnabled")
    private fun createWebView():WebView {
        val assets=WebViewAssetLoader.Builder().addPathHandler("/assets/",WebViewAssetLoader.AssetsPathHandler(this)).build()
        return WebView(this).apply{
            layoutParams=ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,ViewGroup.LayoutParams.MATCH_PARENT)
            contentDescription="Website content";setBackgroundColor(android.graphics.Color.BLACK)
            settings.apply{javaScriptEnabled=true;domStorageEnabled=true;allowFileAccess=false;allowContentAccess=false;mixedContentMode=WebSettings.MIXED_CONTENT_NEVER_ALLOW;javaScriptCanOpenWindowsAutomatically=false;setSupportMultipleWindows(false);mediaPlaybackRequiresUserGesture=true;setGeolocationEnabled(false);safeBrowsingEnabled=true;textZoom=(resources.configuration.fontScale*100).toInt().coerceIn(50,300)}
            CookieManager.getInstance().setAcceptThirdPartyCookies(this,false)
            webViewClient=object:WebViewClient(){
                override fun shouldOverrideUrlLoading(view:WebView,request:WebResourceRequest):Boolean{
                    val target=runCatching{BrowserUrl.parse(request.url.toString())}.getOrNull()
                    if(target==null){status="Only public HTTPS pages are supported. Unsafe links were not opened.";return true}
                    if(BrowserPolicy.externalOnly(target)) {if(request.isForMainFrame)external=target;return true}
                    if(!BrowserPolicy.mayEmbed(target,Build.VERSION.SDK_INT)){if(request.isForMainFrame){external=target;status="This Android version no longer receives current Google WebView updates. Use a supported external browser; controlled test pages remain available."};return true}
                    if(request.isForMainFrame){pageOrigin.set(target);address=target.value;model.visited(target.value);counter.set(0);count=0}
                    return false
                }
                override fun shouldInterceptRequest(view:WebView,request:WebResourceRequest):WebResourceResponse?{
                    val target=runCatching{BrowserUrl.parse(request.url.toString())}.getOrNull()?:return null
                    // Intercept requests exposed by WebView, including provider subrequests.
                    // This callback does not expose every redirect, worker or blob request.
                    if(BrowserPolicy.externalOnly(target)){if(request.isForMainFrame)view.post{external=target};return response("Provider and account pages open externally in this pilot.")}
                    if(!BrowserPolicy.mayEmbed(target,Build.VERSION.SDK_INT) && !(pageOrigin.get()?.let(BrowserPolicy::controlled)==true && target.host=="ads.pilot.invalid"))return response("Unsupported secure browser engine. Open externally.")
                    if(filter.blocks(pageOrigin.get(),target,disabled.get())){val value=counter.incrementAndGet();view.post{count=value};return response("Blocked by pilot request filter.")}
                    if(target.host=="ads.pilot.invalid" && pageOrigin.get()?.let(BrowserPolicy::controlled)==true)return response("<svg xmlns='http://www.w3.org/2000/svg' width='300' height='60'><rect width='300' height='60' fill='#fff'/><text x='8' y='35' fill='#000'>Synthetic sponsored test image</text></svg>",200,"image/svg+xml")
                    return assets.shouldInterceptRequest(request.url)
                }
                override fun onPageStarted(view:WebView,url:String?,favicon:Bitmap?){
                    loading=true;canBack=view.canGoBack();canForward=view.canGoForward()
                    runCatching{BrowserUrl.parse(url.orEmpty())}.getOrNull()?.let{u->
                        if(!BrowserPolicy.mayEmbed(u,Build.VERSION.SDK_INT)){view.stopLoading();external=u}
                        else{pageOrigin.set(u);address=u.value;model.visited(u.value)}
                    }
                }
                override fun onPageFinished(view:WebView,url:String?){
                    if(rendererDestroyed||url!=view.url)return
                    if(url=="about:blank"){view.clearHistory();canBack=false;canForward=false;loading=false;return}
                    loading=false;canBack=view.canGoBack();canForward=view.canGoForward()
                    url?.let{runCatching{BrowserUrl.parse(it)}.getOrNull()?.let{u->address=u.value;pageOrigin.set(u);model.visited(u.value)}}
                }
                override fun doUpdateVisitedHistory(view:WebView,url:String?,isReload:Boolean){
                    canBack=view.canGoBack();canForward=view.canGoForward()
                }
                override fun onReceivedError(view:WebView,request:WebResourceRequest,error:WebResourceError){if(request.isForMainFrame){loading=false;status="Page could not load. Check the address/connection, Retry or open externally. Library data is kept."}}
                override fun onReceivedSslError(view:WebView,handler:SslErrorHandler,error:SslError){handler.cancel();status="The website certificate could not be verified. Connection stopped; no security bypass."}
                override fun onRenderProcessGone(view:WebView,detail:RenderProcessGoneDetail):Boolean{status="The web renderer stopped. Close and reopen Browser; Library and website shortcuts are kept.";(view.parent as? android.view.ViewGroup)?.removeView(view);view.destroy();rendererDestroyed=true;android.widget.Toast.makeText(this@BrowserActivity,"Web renderer stopped; reopen Browser. Your data is kept.",android.widget.Toast.LENGTH_LONG).show();finish();return true}
            }
            webChromeClient=object:WebChromeClient(){
                override fun onPermissionRequest(request:PermissionRequest){request.deny()}
                override fun onGeolocationPermissionsShowPrompt(origin:String?,callback:GeolocationPermissions.Callback){callback.invoke(origin,false,false)}
                override fun onShowCustomView(view:android.view.View?,callback:CustomViewCallback){callback.onCustomViewHidden();status="Website fullscreen/PiP is outside this pilot. Use the inline player or external browser."}
            }
            setDownloadListener{_,_,_,_,_->status="Website downloads are not implemented in this pilot. Use the service's own authorized download option externally, then import the file in Library."}
        }
    }
    internal fun navigate(value:String){
        if(rendererDestroyed||isFinishing)return
        if(!model.state.value.ready){status="Website settings must load before browsing. Retry settings.";return}
        val u=try{BrowserUrl.parse(value)}catch(e:IllegalArgumentException){status=e.message;return}
        if(!BrowserPolicy.mayEmbed(u,Build.VERSION.SDK_INT)){external=u;status=if(Build.VERSION.SDK_INT<29&&!BrowserPolicy.externalOnly(u))"Android 9 and older no longer receive current Google WebView updates. Custom pages open externally; the controlled pilot remains available." else null;return}
        pageOrigin.set(u);address=u.value;model.visited(u.value);page=true;counter.set(0);count=0;status=null;web.onResume();web.loadUrl(u.value)
    }
    private fun pausePage(){if(::web.isInitialized&&!rendererDestroyed){web.evaluateJavascript("document.querySelectorAll('video,audio').forEach(function(m){m.pause()})",null);web.onPause()}}
    private fun home(){pausePage();web.stopLoading();web.loadUrl("about:blank");page=false;pageOrigin.set(null);address="";model.home();status=null}
    private fun openExternal(u:BrowserUrl){try{CustomTabsIntent.Builder().build().launchUrl(this,Uri.parse(u.value));external=null}catch(_:ActivityNotFoundException){status="No external browser is available. Install or enable a supported browser yourself; nothing was changed.";external=null}}
    override fun onConfigurationChanged(newConfig:android.content.res.Configuration){super.onConfigurationChanged(newConfig);if(::web.isInitialized&&!rendererDestroyed)web.settings.textZoom=(newConfig.fontScale*100).toInt().coerceIn(50,300)}
    override fun onResume(){super.onResume();if(::web.isInitialized&&!rendererDestroyed)web.onResume()}
    override fun onPause(){pausePage();super.onPause()}
    override fun onDestroy(){if(::web.isInitialized&&!rendererDestroyed){(web.parent as? android.view.ViewGroup)?.removeView(web);web.stopLoading();web.destroy();rendererDestroyed=true};super.onDestroy()}

    @OptIn(ExperimentalLayoutApi::class)
    @Composable private fun BrowserContent(){
        val state by model.state.collectAsState()
        var input by rememberSaveable{mutableStateOf(address)}
        var editing by remember{mutableStateOf<WebsiteShortcut?>(null)}
        var editor by rememberSaveable{mutableStateOf(false)}
        var title by rememberSaveable{mutableStateOf("")}
        var shortcutUrl by rememberSaveable{mutableStateOf("")}
        var editorError by rememberSaveable{mutableStateOf<String?>(null)}
        LaunchedEffect(address){input=address}
        LaunchedEffect(state.ready){if(state.ready&&page&&web.url==null&&model.url.isNotEmpty())navigate(model.url)}
        LaunchedEffect(state.settings.disabledHosts){disabled.set(state.settings.disabledHosts);if(page&&!rendererDestroyed&&web.url!=null){
            // A previously denied image can remain in WebView's memory cache. Apply
            // the saved exception before retrying, without clearing cookies or media data.
            counter.set(0);count=0;web.clearCache(true);web.reload()
        }}
        BackHandler{if(page&&web.canGoBack())web.goBack()else if(page)home()else finish()}
        Surface(Modifier.fillMaxSize().safeDrawingPadding(),color=MaterialTheme.colorScheme.background){
            BoxWithConstraints(Modifier.fillMaxSize()){
              val toolbarHeight=if(page)maxHeight*0.48f else maxHeight
              val pageHeight=maxHeight-toolbarHeight
              Column(Modifier.fillMaxSize()){
                // Use the actual inset-adjusted window, including split screen/IME,
                // and give the existing native WebView an explicit nonzero viewport.
                Column(Modifier.fillMaxWidth().height(toolbarHeight).verticalScroll(rememberScrollState()).padding(12.dp),verticalArrangement=Arrangement.spacedBy(8.dp)){
                    Text("Browser pilot",style=MaterialTheme.typography.titleLarge)
                    Text("Filtering applies only inside this WebView. Provider/account pages open externally, unfiltered. Back/Close in that browser returns here; its sign-in does not sign this WebView in.")
                    FlowRow(horizontalArrangement=Arrangement.spacedBy(8.dp)){
                        Action("Close Browser"){finish()};if(page)Action("Website shortcuts"){home()}
                        Action("Filter test pages"){navigate(BrowserUrl.PILOT)}
                    }
                    OutlinedTextField(value=input,onValueChange={input=it},label={Text("HTTPS website URL")},modifier=Modifier.fillMaxWidth().semantics{contentDescription="Website URL"},singleLine=false)
                    FlowRow(horizontalArrangement=Arrangement.spacedBy(8.dp)){
                        Action("Open website",state.ready&&!state.busy){navigate(input)}
                        Action("Add website",state.ready&&!state.busy){editing=null;title="";shortcutUrl=input;editorError=null;editor=true}
                    }
                    if(!state.ready){Text(state.error?:"Loading website settings…");Action("Retry website settings"){model.retry()}}
                    state.error?.takeIf{state.ready}?.let{Text(it,Modifier.semantics{liveRegion=LiveRegionMode.Polite})}
                    status?.let{Text(it,Modifier.semantics{liveRegion=LiveRegionMode.Polite})}
                    if(page){
                        Text("Origin: ${pageOrigin.get()?.origin.orEmpty()}",Modifier.semantics{contentDescription="Website origin ${pageOrigin.get()?.origin.orEmpty()}"})
                        FlowRow(horizontalArrangement=Arrangement.spacedBy(8.dp)){
                            Action("Back page",canBack){web.goBack()};Action("Forward page",canForward){web.goForward()};Action(if(loading)"Stop loading" else "Reload page"){if(loading)web.stopLoading()else web.reload()}
                            Action("Sign in / Open externally",pageOrigin.get()?.let{!BrowserPolicy.controlled(it)}==true){runCatching{BrowserUrl.parse(address)}.getOrNull()?.let{external=it}}
                        }
                        if(pageOrigin.get()?.let(BrowserPolicy::controlled)==true)Text("Controlled pages exist only inside this app. Their account link can test external handoff.")
                        val host=pageOrigin.get()?.host
                        if(host!=null)Row{Text("Filter this site (reloads page)",Modifier.weight(1f));Switch(checked=host !in state.settings.disabledHosts,enabled=state.ready&&!state.busy,onCheckedChange={model.filtering(host,it)},modifier=Modifier.semantics{contentDescription="Filter this site"})}
                        Text("Pilot blocked requests: $count. Some ads, same-site content, cached/worker/blob media and redirects may not be filtered. Turn filtering off for a broken page.")
                    } else {
                        Text("Web engine version: ${WebView.getCurrentWebViewPackage()?.versionName?:"unavailable"}. Keep your supported engine updated.")
                        Text("Local playback is paused on Browser entry; item/queue/position are kept. Website background playback, downloads and PiP are not enabled.")
                        if(Build.VERSION.SDK_INT<29)Text("Legacy Android: current Google WebView updates are unavailable. Controlled pages work here; custom websites use an external browser whose support you must check.")
                        BrowserPolicy.providers.forEach{(name,url)->Action("$name — external, unfiltered"){external=BrowserUrl.parse(url)}}
                        Text("Provider shortcuts do not promise sign-in, downloads, background audio or PiP in YouPlayerTube.")
                        Text("Your websites · ${state.settings.shortcuts.size}/${BrowserSettingsCodec.MAX_SHORTCUTS}")
                        state.settings.shortcuts.forEach{x->
                            Text(x.title);Text(BrowserUrl.parse(x.url).origin)
                            FlowRow(horizontalArrangement=Arrangement.spacedBy(8.dp)){
                                Action("Open ${x.title}"){navigate(x.url)};Action("Edit ${x.title}"){editing=x;title=x.title;shortcutUrl=x.url;editorError=null;editor=true};Action("Remove ${x.title}",!state.busy){model.remove(x.id)}
                            }
                        }
                        Action("Clear website cookies/cache"){clearWebsiteData=true}
                    }
                }
                if(page)AndroidView(factory={web},modifier=Modifier.fillMaxWidth().height(pageHeight))
              }
            }
        }
        if(editor)AlertDialog(onDismissRequest={editor=false},title={Text("Website shortcut")},text={Column(Modifier.verticalScroll(rememberScrollState())){
            OutlinedTextField(title,{title=it},label={Text("Website name")},modifier=Modifier.semantics{contentDescription="Website name"})
            OutlinedTextField(shortcutUrl,{shortcutUrl=it},label={Text("Website shortcut URL")},modifier=Modifier.semantics{contentDescription="Website shortcut URL"})
            state.error?.let{Text(it)};editorError?.let{Text(it)}
        }},confirmButton={Action("Save website",state.ready&&!state.busy){val u=runCatching{BrowserUrl.parse(shortcutUrl)}.getOrNull();if(u==null||title.trim().length !in 1..100){editorError="Enter a name and valid public HTTPS URL."}else{model.save(editing?.id,title,u.value);editor=false}}},dismissButton={Action("Cancel website"){editor=false}})
        external?.let{u->AlertDialog(onDismissRequest={external=null},title={Text("Open outside our filter?")},text={Text("${u.origin}\nThis uses a provider app or your browser. YouPlayerTube cannot filter its ads. Sign in only on the verified provider page. Use Back/Close to return; website sessions stay in that browser. Provider downloads/background/PiP depend on that service, not this shortcut.")},confirmButton={Action("Continue externally"){openExternal(u)}},dismissButton={Action("Stay here"){external=null}})}
        if(clearWebsiteData)AlertDialog(onDismissRequest={clearWebsiteData=false},title={Text("Clear app website cookies/cache?")},text={Text("Clears app WebView cookies, HTTP cache and WebStorage; websites may sign you out. Other engine-managed data may remain. External browser sessions, Library, media files, playlists, collections, history and preferences are kept.")},confirmButton={Action("Confirm clear website cookies/cache"){home();web.clearCache(true);WebStorage.getInstance().deleteAllData();CookieManager.getInstance().removeAllCookies{status="Website cookies cleared; cache/storage clearing requested. External browser and Library data are kept."};clearWebsiteData=false}},dismissButton={Action("Keep website cookies"){clearWebsiteData=false}})
    }
    @Composable private fun Action(label:String,enabled:Boolean=true,onClick:()->Unit){OutlinedButton(onClick=onClick,enabled=enabled,modifier=Modifier.heightIn(min=48.dp),colors=ButtonDefaults.outlinedButtonColors(contentColor=AccessiblePalette.actionText)){Text(label)}}
}
