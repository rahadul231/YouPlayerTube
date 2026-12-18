package com.youplayertube.app

import com.youplayertube.app.domain.browser.*
import org.junit.Test
import org.junit.Assert.*
import java.io.*
import java.util.Base64

class BrowserPolicyTest {
    @Test fun normalizesHttpsWithoutChangingPathQueryFragment(){
        val u=BrowserUrl.parse(" Example.COM:443/video?q=one#part ")
        assertEquals("https://example.com/video?q=one#part",u.value);assertEquals("https://example.com",u.origin)
        assertEquals("https://example.com:8443",BrowserUrl.parse("https://example.com:8443").origin)
        assertEquals("https://xn--bcher-kva.example/",BrowserUrl.parse("xn--bcher-kva.example").value)
    }
    @Test fun unsafeSchemesCredentialsPrivateAddressesAndMalformedHostsAreRejected(){
        for(x in listOf("http://example.com","javascript:alert(1)","intent://example.com","file:///data/data/app","content://files/a","https://user:password@example.com","https://127.0.0.1/","https://[::1]/","https://localhost/","https://a.local/","https://example.com:99999/","https://example.com/a b","https://evil%40example.com/","https://-bad.example/","https://a..example/")){
            assertTrue(x,runCatching{BrowserUrl.parse(x)}.isFailure)
        }
    }
    @Test fun providerBoundaryUsesHostLabelsAndRoutesOAuthExternally(){
        for(x in listOf("youtube.com","m.youtube.com","youtube-nocookie.com","instagram.com","www.facebook.com","www.tiktok.com","accounts.google.com","cdn.googlevideo.com"))assertTrue(x,BrowserPolicy.externalOnly(BrowserUrl.parse(x)))
        assertFalse(BrowserPolicy.externalOnly(BrowserUrl.parse("youtube.com.example.org")))
        assertTrue(BrowserPolicy.externalOnly(BrowserUrl.parse("https://example.org/oauth/authorize")))
        assertEquals(listOf("Facebook","Instagram","YouTube","TikTok"),BrowserPolicy.providers.keys.toList())
    }
    @Test fun filterHasRealHostBoundariesAndExactPerSiteExceptions(){
        val f=PilotRequestFilter();val top=BrowserUrl.parse("news.example.org");val ad=BrowserUrl.parse("https://secure.doubleclick.net/ad")
        assertTrue(f.blocks(top,ad,emptySet()))
        assertFalse(f.blocks(top,ad,setOf("news.example.org")))
        assertTrue(f.blocks(top,ad,setOf("example.org")))
        assertFalse(f.blocks(top,BrowserUrl.parse("doubleclick.net.example.org"),emptySet()))
        assertFalse(f.blocks(top,BrowserUrl.parse("news.example.org/content.mp4"),emptySet()))
    }
    @Test fun unknownAndProviderContextsNeverBecomeFilteredNativeSources(){
        val f=PilotRequestFilter();val ad=BrowserUrl.parse("doubleclick.net")
        assertFalse(f.blocks(null,ad,emptySet()))
        assertFalse(f.blocks(BrowserUrl.parse("youtube.com"),ad,emptySet()))
        assertFalse(f.blocks(BrowserUrl.parse("example.org"),BrowserUrl.parse("accounts.google.com"),emptySet()))
        assertFalse(BrowserPolicy.mayEmbed(BrowserUrl.parse("youtube.com"),37))
    }
    @Test fun oldAndroidCanUseControlledPagesButNotUnpatchedRemoteWebView(){
        assertTrue(BrowserPolicy.mayEmbed(BrowserUrl.parse(BrowserUrl.PILOT),28))
        assertFalse(BrowserPolicy.mayEmbed(BrowserUrl.parse("example.org"),28))
        assertTrue(BrowserPolicy.mayEmbed(BrowserUrl.parse("example.org"),36))
        assertFalse(BrowserPolicy.controlled(BrowserUrl.parse("https://appassets.androidplatform.net.evil.org/assets/pilot/index.html")))
    }
    @Test fun shortcutRoundTripPreservesIdentityUnicodeNameOrderAndUrls(){
        val items=listOf(WebsiteShortcut("a","ভিডিও","https://example.org/video?a=1"),WebsiteShortcut("b","Second","https://second.example/"))
        assertEquals(items,BrowserSettingsCodec.decode(BrowserSettingsCodec.encode(items)))
    }
    @Test fun duplicateInvalidAndOversizeSettingsAreRejectedInsteadOfTruncated(){
        val a=WebsiteShortcut("a","A","https://example.org/")
        assertTrue(runCatching{BrowserSettingsCodec.encode(listOf(a,a.copy(id="b")))}.isFailure)
        assertTrue(runCatching{BrowserSettingsCodec.encode(listOf(a.copy(url="file:///tmp/a")))}.isFailure)
        assertTrue(runCatching{BrowserSettingsCodec.encode((0..BrowserSettingsCodec.MAX_SHORTCUTS).map{a.copy(id="$it",url="https://x$it.example/")})}.isFailure)
    }
    @Test fun unsupportedCorruptAndTrailingSettingsFailWithoutInventedEmptySuccess(){
        val bytes=ByteArrayOutputStream();DataOutputStream(bytes).use{it.writeInt(2);it.writeInt(0)}
        for(x in listOf("invalid",Base64.getEncoder().encodeToString(bytes.toByteArray()),BrowserSettingsCodec.encode(emptyList())+"AA=="))assertTrue(runCatching{BrowserSettingsCodec.decode(x)}.isFailure)
    }
}
