package com.example.network

import okhttp3.HttpUrl.Companion.toHttpUrl
import okhttp3.OkHttpClient
import okhttp3.dnsoverhttps.DnsOverHttps
import java.net.InetAddress
import java.util.concurrent.TimeUnit

enum class DohProvider {
    CLOUDFLARE,
    QUAD9
}

object NetworkModule {

    /**
     * Builds a bootstrap OkHttpClient used for fetching DoH queries.
     */
    private val bootstrapClient: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(10, TimeUnit.SECONDS)
            .readTimeout(10, TimeUnit.SECONDS)
            .writeTimeout(10, TimeUnit.SECONDS)
            .build()
    }

    /**
     * Constructs a DnsOverHttps resolver configured for Cloudflare (1.1.1.1).
     */
    fun createCloudflareDns(client: OkHttpClient = bootstrapClient): DnsOverHttps {
        return DnsOverHttps.Builder()
            .client(client)
            .url("https://1.1.1.1/dns-query".toHttpUrl())
            .bootstrapDnsHosts(
                InetAddress.getByName("1.1.1.1"),
                InetAddress.getByName("1.0.0.1"),
                InetAddress.getByName("2606:4700:4700::1111"),
                InetAddress.getByName("2606:4700:4700::1001")
            )
            .includeIPv6(false)
            .build()
    }

    /**
     * Constructs a DnsOverHttps resolver configured for Quad9 (9.9.9.9).
     */
    fun createQuad9Dns(client: OkHttpClient = bootstrapClient): DnsOverHttps {
        return DnsOverHttps.Builder()
            .client(client)
            .url("https://dns.quad9.net/dns-query".toHttpUrl())
            .bootstrapDnsHosts(
                InetAddress.getByName("9.9.9.9"),
                InetAddress.getByName("149.112.112.112")
            )
            .includeIPv6(false)
            .build()
    }

    /**
     * Returns an OkHttpClient with DNS-over-HTTPS configured as the custom DNS resolver.
     */
    fun provideOkHttpClient(provider: DohProvider = DohProvider.CLOUDFLARE): OkHttpClient {
        val dohResolver = when (provider) {
            DohProvider.CLOUDFLARE -> createCloudflareDns()
            DohProvider.QUAD9 -> createQuad9Dns()
        }

        return OkHttpClient.Builder()
            .dns(dohResolver)
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(15, TimeUnit.SECONDS)
            .writeTimeout(15, TimeUnit.SECONDS)
            .followRedirects(true)
            .followSslRedirects(true)
            .build()
    }
}
