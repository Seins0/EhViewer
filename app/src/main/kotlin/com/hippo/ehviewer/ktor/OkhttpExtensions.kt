package com.hippo.ehviewer.ktor

import com.ehviewer.core.util.isAtLeastQ
import com.hippo.ehviewer.Settings
import com.hippo.ehviewer.client.EhDns
import com.hippo.ehviewer.client.EhFrontingOnlyDns
import com.hippo.ehviewer.client.EhHostsOnlyDns
import com.hippo.ehviewer.client.EhSSLSocketFactory
import com.hippo.ehviewer.client.install
import io.ktor.client.engine.okhttp.OkHttpConfig
import java.net.Proxy
import okhttp3.AsyncDns
import okhttp3.android.AndroidAsyncDns

fun OkHttpConfig.configureClient() {
    config {
        retryOnConnectionFailure(false)
        if (isAtLeastQ) {
            dns(AsyncDns.toDns(AndroidAsyncDns.IPv4, AndroidAsyncDns.IPv6))
        }
        // From the old fork, split into two independent switches. Cronet/QUIC bypasses
        // these OkHttp hooks, so fronting stays off while QUIC is enabled.
        val useHosts = Settings.enableBuiltInHosts.value
        val useFronting = Settings.enableDomainFronting.value && !Settings.enableQuic.value
        if (useHosts || useFronting) {
            dns(
                when {
                    useHosts && useFronting -> EhDns
                    useHosts -> EhHostsOnlyDns
                    else -> EhFrontingOnlyDns
                },
            )
            proxy(Proxy.NO_PROXY)
        }
        if (useFronting) {
            install(EhSSLSocketFactory)
        }
    }
}
