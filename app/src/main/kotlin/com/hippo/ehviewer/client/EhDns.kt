package com.hippo.ehviewer.client

import com.ehviewer.core.util.isAtLeastQ
import com.hippo.ehviewer.builtInHosts
import java.net.InetAddress
import okhttp3.AsyncDns
import okhttp3.Dns
import okhttp3.android.AndroidAsyncDns

private typealias HostsMap = MutableMap<String, List<InetAddress>>

const val CFSUFFIX = ".cdn.cloudflare.net"

val cloudflaredDomains = listOf(
    "e-hentai.org",
    "api.e-hentai.org",
    "upload.e-hentai.org",
    "forums.e-hentai.org",
    "exhentai.org",
    "s.exhentai.org",
    "testingcf.jsdelivr.net",
)

val dFEnabledDomains = listOf(
    "github.com", "api.github.com",
    "ehgt.org", "gt0.ehgt.org", "gt1.ehgt.org", "gt2.ehgt.org", "gt3.ehgt.org", "ul.ehgt.org",
    "e-hentai.org", "api.e-hentai.org", "forums.e-hentai.org", "repo.e-hentai.org", "upload.e-hentai.org",
    "exhentai.org", "s.exhentai.org",
)

val dohSkipDomains = listOf(
    "www.recaptcha.net",
    "www.gstatic.cn",
    "www.gstatic.com",
)

fun hostsDsl(builder: HostsMap.() -> Unit): HostsMap = mutableMapOf<String, List<InetAddress>>().apply(builder)

fun interface HostMapBuilder {
    infix fun String.blockedInCN(boolean: Boolean)
}

fun HostsMap.hosts(vararg hosts: String, builder: HostMapBuilder.() -> Unit) = apply {
    hosts.forEach { host ->
        fun String.toInetAddress() = InetAddress.getByName(this).let { InetAddress.getByAddress(host, it.address) }
        mutableListOf<InetAddress>().apply {
            HostMapBuilder { if (!it) add(toInetAddress()) }.apply(builder)
            put(host, this)
        }
    }
}

val systemDns = if (isAtLeastQ) AsyncDns.toDns(AndroidAsyncDns.IPv4, AndroidAsyncDns.IPv6) else Dns.SYSTEM

object EhDns : Dns {
    override fun lookup(hostname: String): List<InetAddress> = when {
        (hostname in "exhentai.org") ->
            builtInHosts[hostname] ?: systemDns.lookup("s.exhentai.org$CFSUFFIX")
        (hostname in cloudflaredDomains) ->
            builtInHosts[hostname] ?: systemDns.lookup("$hostname$CFSUFFIX")
        (hostname in dohSkipDomains) ->
            systemDns.lookup(hostname)
        else ->
            builtInHosts[hostname] ?: systemDns.lookup(hostname)
    }.shuffled()
}

// Built-in Hosts only: consult the table, then system DNS. No Cloudflare rewriting.
// Added so the two old-fork features can be toggled independently.
object EhHostsOnlyDns : Dns {
    override fun lookup(hostname: String): List<InetAddress> = when {
        (hostname in dohSkipDomains) -> systemDns.lookup(hostname)
        else -> builtInHosts[hostname] ?: systemDns.lookup(hostname)
    }.shuffled()
}

// Domain fronting only: rewrite DNS to the Cloudflare edge, without the built-in table.
object EhFrontingOnlyDns : Dns {
    override fun lookup(hostname: String): List<InetAddress> = when {
        (hostname in "exhentai.org") -> systemDns.lookup("s.exhentai.org$CFSUFFIX")
        (hostname in cloudflaredDomains) -> systemDns.lookup("$hostname$CFSUFFIX")
        (hostname in dohSkipDomains) -> systemDns.lookup(hostname)
        else -> systemDns.lookup(hostname)
    }.shuffled()
}
