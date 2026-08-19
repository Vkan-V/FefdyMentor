package com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.core.network

import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.core.util.Logger
import okhttp3.Call
import okhttp3.Connection
import okhttp3.EventListener
import okhttp3.Handshake
import okhttp3.Protocol
import okhttp3.Request
import okhttp3.Response
import java.io.IOException
import java.net.InetAddress
import java.net.InetSocketAddress
import java.net.Proxy
import java.util.concurrent.ConcurrentHashMap
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Debug-only trace of every phase of an OkHttp call, with elapsed milliseconds.
 *
 * Why this exists: [okhttp3.logging.HttpLoggingInterceptor] only prints two lines — one when
 * the request is handed to the network and one when the response (or failure) comes back. If
 * a call stalls, the second line simply never appears and there is nothing to read. This
 * listener logs the intermediate steps (DNS → TCP → TLS → request → response), so a stall is
 * pinned to the exact phase that never finished:
 *
 *   dnsStart with no dnsEnd            -> DNS is not resolving on the device
 *   connectStart with no connectEnd    -> packets leave, nothing comes back (proxy/firewall/NAT)
 *   secureConnectStart with no end     -> TLS handshake (often a wrong device clock)
 *   requestHeadersEnd, no responseStart-> server accepted the connection but never replied
 *
 * Installed only in debug builds (see NetworkModule); logging itself is a no-op in release
 * because [Logger] plants no tree there.
 */
@Singleton
class CallTraceEventListener @Inject constructor(
    private val logger: Logger,
) : EventListener() {

    /**
     * Per-call start time. Concurrent because OkHttp runs calls on its own dispatcher
     * threads — several can be in flight at once, so a plain field (or HashMap) is unsafe.
     */
    private val startedAt = ConcurrentHashMap<Call, Long>()

    private fun trace(call: Call, event: String) {
        val start = startedAt[call]
        val elapsed = if (start != null) System.currentTimeMillis() - start else 0
        // Query strings can carry accesstoken=…; Logger.redact() strips it.
        logger.d("[net ${elapsed}ms] $event ${call.request().url.encodedPath}")
    }

    override fun callStart(call: Call) {
        startedAt[call] = System.currentTimeMillis()
        trace(call, "callStart")
    }

    override fun dnsStart(call: Call, domainName: String) = trace(call, "dnsStart")

    override fun dnsEnd(call: Call, domainName: String, inetAddressList: List<InetAddress>) =
        trace(call, "dnsEnd (${inetAddressList.size} addr)")

    override fun connectStart(call: Call, inetSocketAddress: InetSocketAddress, proxy: Proxy) =
        trace(call, "connectStart proxy=${proxy.type()}")

    override fun secureConnectStart(call: Call) = trace(call, "secureConnectStart")

    override fun secureConnectEnd(call: Call, handshake: Handshake?) =
        trace(call, "secureConnectEnd")

    override fun connectEnd(
        call: Call,
        inetSocketAddress: InetSocketAddress,
        proxy: Proxy,
        protocol: Protocol?,
    ) = trace(call, "connectEnd $protocol")

    override fun connectFailed(
        call: Call,
        inetSocketAddress: InetSocketAddress,
        proxy: Proxy,
        protocol: Protocol?,
        ioe: IOException,
    ) = trace(call, "connectFailed ${ioe.javaClass.simpleName}: ${ioe.message}")

    override fun connectionAcquired(call: Call, connection: Connection) =
        trace(call, "connectionAcquired")

    override fun requestHeadersEnd(call: Call, request: Request) = trace(call, "requestHeadersEnd")

    override fun requestBodyEnd(call: Call, byteCount: Long) =
        trace(call, "requestBodyEnd ($byteCount B)")

    override fun responseHeadersStart(call: Call) = trace(call, "responseHeadersStart")

    override fun responseHeadersEnd(call: Call, response: Response) =
        trace(call, "responseHeadersEnd ${response.code}")

    override fun responseBodyEnd(call: Call, byteCount: Long) =
        trace(call, "responseBodyEnd ($byteCount B)")

    override fun callEnd(call: Call) {
        trace(call, "callEnd")
        startedAt.remove(call)
    }

    override fun callFailed(call: Call, ioe: IOException) {
        trace(call, "callFailed ${ioe.javaClass.simpleName}: ${ioe.message}")
        startedAt.remove(call)
    }

    override fun canceled(call: Call) = trace(call, "canceled")
}
