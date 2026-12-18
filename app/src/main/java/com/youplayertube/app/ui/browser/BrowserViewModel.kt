package com.youplayertube.app.ui.browser

import androidx.lifecycle.*
import com.youplayertube.app.domain.browser.*
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*
import java.util.UUID

data class BrowserUiState(val settings:BrowserSettings=BrowserSettings(),val ready:Boolean=false,val busy:Boolean=false,val error:String?=null)
class BrowserViewModel(private val saved:SavedStateHandle,private val repository:BrowserRepository):ViewModel(){
    private val mutable=MutableStateFlow(BrowserUiState());val state=mutable.asStateFlow()
    var url:String get()=saved["browser_url"]?:"";private set(value){saved["browser_url"]=value}
    private var observer:Job?=null
    init{retry()}
    fun retry(){observer?.cancel();mutable.value=mutable.value.copy(ready=false,error=null);observer=viewModelScope.launch{repository.settings.catch{mutable.value=mutable.value.copy(ready=false,error="Website settings could not be read. Existing data is kept. Retry.")}.collect{mutable.value=mutable.value.copy(settings=it,ready=true)}}}
    fun visited(value:String){url=BrowserUrl.parse(value).let{u->u.origin+java.net.URI(u.value).rawPath.orEmpty()}}
    fun home(){url=""}
    private fun edit(block:suspend()->Unit){if(!state.value.ready||state.value.busy)return;mutable.value=state.value.copy(busy=true,error=null);viewModelScope.launch{try{block()}catch(e:Exception){if(e is CancellationException)throw e;mutable.value=state.value.copy(error=if(e is IllegalArgumentException)e.message else "Website change could not be saved. Existing data is kept. Retry.")}finally{mutable.value=state.value.copy(busy=false)}}}
    fun save(id:String?,title:String,value:String){edit{val u=BrowserUrl.parse(value);require(title.trim().length in 1..100){"Use a website name of 1–100 characters."};repository.save(WebsiteShortcut(id?:UUID.randomUUID().toString(),title.trim(),u.value))}}
    fun remove(id:String)=edit{repository.remove(id)}
    fun filtering(host:String,enabled:Boolean)=edit{repository.setFiltering(host,enabled)}
}
