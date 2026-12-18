package com.youplayertube.app.domain.browser

import java.net.URI
import java.util.Locale
import java.io.*
import java.util.Base64
import kotlinx.coroutines.flow.Flow

/** Navigation metadata only. Deliberately not a NativeSource/AuthorizedRemote. */
class BrowserUrl private constructor(val value: String, val host: String) {
    val origin: String get() = URI(value).let { "https://$host" + if(it.port in 1..65535 && it.port!=443) ":${it.port}" else "" }
    companion object {
        const val PILOT = "https://appassets.androidplatform.net/assets/pilot/index.html"
        fun parse(input: String): BrowserUrl {
            val text=input.trim(); require(text.isNotEmpty() && text.length<=4096 && text.none{it.isWhitespace()||it.isISOControl()}) { "Enter an HTTPS website address without spaces." }
            val raw=if("://" in text) text else "https://$text"
            val uri=try { URI(raw) } catch(_:Exception){throw IllegalArgumentException("Enter a valid HTTPS website address.")}
            require(uri.scheme.equals("https",true) && uri.rawUserInfo==null && uri.host!=null && uri.rawAuthority?.contains('%')!=true) { "Only HTTPS websites without embedded usernames or passwords are allowed." }
            val host=uri.host.lowercase(Locale.ROOT).trimEnd('.')
            require(host.length<=253 && host.contains('.') && host.split('.').all{it.matches(Regex("[a-z0-9](?:[a-z0-9-]{0,61}[a-z0-9])?"))} && !host.matches(Regex("[0-9.]+")) && host!="localhost" && !host.endsWith(".local") && (uri.port==-1||uri.port in 1..65535)) { "Use a public HTTPS domain name (international names must use punycode)." }
            val authority=host+if(uri.port!=-1&&uri.port!=443) ":${uri.port}" else ""
            return BrowserUrl("https://$authority${uri.rawPath.orEmpty().ifEmpty{"/"}}${uri.rawQuery?.let{"?$it"}.orEmpty()}${uri.rawFragment?.let{"#$it"}.orEmpty()}",host)
        }
    }
}
object BrowserPolicy {
    val providers=linkedMapOf("Facebook" to "https://www.facebook.com/","Instagram" to "https://www.instagram.com/","YouTube" to "https://www.youtube.com/","TikTok" to "https://www.tiktok.com/")
    private val externalHosts=listOf("facebook.com","facebook.net","fbcdn.net","instagram.com","cdninstagram.com","youtube.com","youtu.be","youtube-nocookie.com","googlevideo.com","ytimg.com","tiktok.com","tiktokcdn.com","tiktokv.com","accounts.google.com","accounts.googleusercontent.com","login.microsoftonline.com","appleid.apple.com")
    fun within(host:String,domain:String)=host==domain||host.endsWith(".$domain")
    fun externalOnly(url:BrowserUrl):Boolean = externalHosts.any{within(url.host,it)} || URI(url.value).path.lowercase(Locale.ROOT).split('/').any{it in setOf("oauth","oauth2","authorize","signin","sign-in")}
    fun controlled(url:BrowserUrl)=url.host=="appassets.androidplatform.net" && URI(url.value).path.startsWith("/assets/pilot/")
    fun mayEmbed(url:BrowserUrl,androidApi:Int)=!externalOnly(url)&&(androidApi>=29||controlled(url))
}
data class WebsiteShortcut(val id:String,val title:String,val url:String)
data class BrowserSettings(val shortcuts:List<WebsiteShortcut> = emptyList(),val disabledHosts:Set<String> = emptySet())
interface BrowserRepository {
    val settings:Flow<BrowserSettings>
    suspend fun save(shortcut:WebsiteShortcut)
    suspend fun remove(id:String)
    suspend fun setFiltering(host:String,enabled:Boolean)
}
/** Small versioned independent store; unknown/corrupt formats fail without replacing bytes. */
object BrowserSettingsCodec {
    const val MAX_SHORTCUTS=256
    fun encode(items:List<WebsiteShortcut>):String {
        require(items.size<=MAX_SHORTCUTS && items.map{it.id}.distinct().size==items.size && items.map{it.url}.distinct().size==items.size)
        val bytes=ByteArrayOutputStream()
        DataOutputStream(bytes).use{out->out.writeInt(1);out.writeInt(items.size);items.forEach{x->validate(x);out.writeUTF(x.id);out.writeUTF(x.title);out.writeUTF(x.url)}}
        return Base64.getEncoder().encodeToString(bytes.toByteArray())
    }
    fun decode(value:String):List<WebsiteShortcut> {
        require(value.length<=2_000_000){"Website shortcuts could not be read."}
        val stream=DataInputStream(ByteArrayInputStream(Base64.getDecoder().decode(value)))
        return stream.use{input->require(input.readInt()==1){"Unsupported website settings version."};val size=input.readInt();require(size in 0..MAX_SHORTCUTS);val items=(0 until size).map{WebsiteShortcut(input.readUTF(),input.readUTF(),input.readUTF()).also(::validate)};require(input.available()==0);require(items.map{it.id}.distinct().size==size&&items.map{it.url}.distinct().size==size);items}
    }
    private fun validate(item:WebsiteShortcut){require(item.id.length in 1..80&&item.title.trim().length in 1..100&&item.title.none{it.isISOControl()});require(BrowserUrl.parse(item.url).value==item.url)}
}
/** Original small host rules, not a downloaded general-purpose script/complete ad blocker. */
class PilotRequestFilter {
    private val adHosts=setOf("doubleclick.net","googlesyndication.com","adservice.google.com","ads.pubmatic.com","adnxs.com","advertising.com","ads.pilot.invalid")
    fun blocks(top:BrowserUrl?,request:BrowserUrl,disabled:Set<String>):Boolean {
        if(top==null||BrowserPolicy.externalOnly(top)||top.host in disabled||BrowserPolicy.externalOnly(request))return false
        return adHosts.any{BrowserPolicy.within(request.host,it)}
    }
}
