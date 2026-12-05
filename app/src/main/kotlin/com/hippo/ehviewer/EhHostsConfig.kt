package com.hippo.ehviewer

import com.hippo.ehviewer.client.hosts
import com.hippo.ehviewer.client.hostsDsl
import java.net.InetAddress

// Wildcard lookup for the imported rules: exact key first, then the closest "*domain"
// (that domain and all its subdomains). Kept here so EhDns.kt stays identical to the
// old fork (patches/0001-anti-dpi.patch).
private class WildcardHosts(private val exact: Map<String, List<InetAddress>>) :
    Map<String, List<InetAddress>> by exact {
    override fun get(key: String): List<InetAddress>? {
        exact[key]?.takeIf { it.isNotEmpty() }?.let { return it }
        var domain = key
        while (true) {
            exact["*$domain"]?.takeIf { it.isNotEmpty() }?.let { return it }
            if ('.' !in domain) return null
            domain = domain.substringAfter('.')
        }
    }
}

// Built-in A records, same DSL as the old fork. blockedInCN true entries are kept for
// maintenance but filtered out of the resolution result.
private val exactHosts = hostsDsl {
    hosts("exhentai.org") {
        "178.175.128.251" blockedInCN false
        "178.175.128.252" blockedInCN false
        "178.175.128.253" blockedInCN false
        "178.175.128.254" blockedInCN false
        "178.175.129.251" blockedInCN false
        "178.175.129.252" blockedInCN false
        "178.175.129.253" blockedInCN false
        "178.175.129.254" blockedInCN false
        "178.175.132.19" blockedInCN false
        "178.175.132.20" blockedInCN false
        "178.175.132.21" blockedInCN false
        "178.175.132.22" blockedInCN false
    }
    hosts("api.github.com") {
        "140.82.114.5" blockedInCN false
        "140.82.114.6" blockedInCN false
        "140.82.116.5" blockedInCN false
        "140.82.116.6" blockedInCN false
        "140.82.121.5" blockedInCN true
        "140.82.121.6" blockedInCN true
        "20.200.245.245" blockedInCN false
        "20.201.28.148" blockedInCN false
        "20.205.243.168" blockedInCN false
        "20.26.156.210" blockedInCN false
        "20.27.177.116" blockedInCN false
        "20.87.245.6" blockedInCN false
        "4.237.22.34" blockedInCN false
    }
    hosts("github.com") {
        "140.82.113.4" blockedInCN false
        "140.82.114.3" blockedInCN false
        "140.82.116.4" blockedInCN false
        "140.82.121.3" blockedInCN true
        "140.82.121.4" blockedInCN true
        "20.200.245.247" blockedInCN false
        "20.201.28.151" blockedInCN false
        "20.205.243.166" blockedInCN false
        "20.26.156.215" blockedInCN false
        "20.27.177.113" blockedInCN false
        "20.87.245.0" blockedInCN false
        "4.237.22.38" blockedInCN false
    }
    hosts("raw.githubusercontent.com") {
        "185.199.108.133" blockedInCN false
        "185.199.109.133" blockedInCN false
        "185.199.110.133" blockedInCN false
        "185.199.111.133" blockedInCN false
    }

    // Added 2026-12-06 from another client's built-in-Hosts rule export. Raw lines:
    //   [["upld.e-hentai.org"],"","85.17.247.144"],
    //   [["*e-hentai.org"],"","172.66.132.196"],
    //   [["*exhentai.org"],"","178.175.132.22"],
    //   [["*hentaiverse.org"],"","178.162.151.56"],
    // Mapping: [0] -> hosts(vararg), [1] empty remark -> ignored, [2] -> one A record.
    // The export has no blockedInCN counterpart, so every imported row is `false`.
    // "*domain" covers that domain and all subdomains; exact keys win (WildcardHosts).
    hosts("upld.e-hentai.org") {
        "85.17.247.144" blockedInCN false
    }
    hosts("*e-hentai.org") {
        "172.66.132.196" blockedInCN false
    }
    hosts("*exhentai.org") {
        "178.175.132.22" blockedInCN false
    }
    hosts("*hentaiverse.org") {
        "178.162.151.56" blockedInCN false
    }
}

val builtInHosts: Map<String, List<InetAddress>> = WildcardHosts(exactHosts)
