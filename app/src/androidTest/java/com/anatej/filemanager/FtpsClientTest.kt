package com.anatej.filemanager

import com.anatej.filemanager.core.verifiedFtpsClient
import javax.net.ssl.X509TrustManager
import org.junit.Assert.assertTrue
import org.junit.Test

class FtpsClientTest {
    @Test
    fun packagedClientUsesAndroidTrustStore() {
        for (implicit in listOf(false, true)) {
            val client = verifiedFtpsClient(implicit)
            assertTrue(client.isEndpointCheckingEnabled)
            val trust = client.trustManager as X509TrustManager
            assertTrue(trust.acceptedIssuers.isNotEmpty())
            // Exercises the Commons IO dependency used by SocketClient cleanup.
            client.disconnect()
        }
    }
}
