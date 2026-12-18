package com.youplayertube.app.data.browser

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.*
import com.youplayertube.app.domain.browser.*
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.Dispatchers

/** Separate browser_preferences file: existing Room v1/app_preferences are never rewritten. */
class DataStoreBrowserRepository(private val store:DataStore<Preferences>):BrowserRepository {
    private val shortcuts=stringPreferencesKey("shortcuts_v1")
    private val exceptions=stringSetPreferencesKey("filter_disabled_hosts")
    override val settings=store.data.map{p->BrowserSettings(p[shortcuts]?.let(BrowserSettingsCodec::decode).orEmpty(),p[exceptions].orEmpty())}.flowOn(Dispatchers.IO)
    override suspend fun save(shortcut:WebsiteShortcut){store.edit{p->
        val items=p[shortcuts]?.let(BrowserSettingsCodec::decode).orEmpty()
        require(items.none{it.id!=shortcut.id&&it.url==shortcut.url}){"Already in website shortcuts."}
        val updated=if(items.any{it.id==shortcut.id})items.map{if(it.id==shortcut.id)shortcut else it}else items+shortcut
        p[shortcuts]=BrowserSettingsCodec.encode(updated)
    }}
    override suspend fun remove(id:String){store.edit{p->p[shortcuts]=BrowserSettingsCodec.encode(p[shortcuts]?.let(BrowserSettingsCodec::decode).orEmpty().filterNot{it.id==id})}}
    override suspend fun setFiltering(host:String,enabled:Boolean){require(BrowserUrl.parse("https://$host/").host==host);store.edit{p->val old=p[exceptions].orEmpty();p[exceptions]=if(enabled)old-host else old+host}}
}
