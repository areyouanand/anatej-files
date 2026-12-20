package org.apache.commons.net.util

import java.security.KeyStore
import javax.net.ssl.TrustManagerFactory
import javax.net.ssl.X509TrustManager

/** App-specific replacement for the factory called by Apache Commons Net's FTPSClient. */
internal object TrustManagerUtils {
    @JvmStatic
    fun getValidateServerCertificateTrustManager(): X509TrustManager {
        val factory = TrustManagerFactory.getInstance(TrustManagerFactory.getDefaultAlgorithm())
        factory.init(null as KeyStore?)
        return factory.trustManagers.filterIsInstance<X509TrustManager>().first()
    }
}
