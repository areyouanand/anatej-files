package com.anatej.filemanager

import com.anatej.filemanager.core.Location
import com.anatej.filemanager.core.normalizeRemotePath
import com.anatej.filemanager.core.remoteChildPath
import com.anatej.filemanager.core.remoteName
import com.anatej.filemanager.core.remoteParentPath
import com.anatej.filemanager.core.verifiedFtpsClient
import java.security.cert.CertificateException
import java.security.cert.CertificateFactory
import java.security.cert.X509Certificate
import javax.net.ssl.X509TrustManager
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class RemoteModelsTest {

    @Test
    fun `FTPS rejects an untrusted certificate in both directions`() {
        val certificate = checkNotNull(javaClass.getResourceAsStream("/untrusted-ftps.pem")).use {
            CertificateFactory.getInstance("X.509").generateCertificate(it) as X509Certificate
        }
        certificate.checkValidity()
        val chain = arrayOf(certificate)
        for (implicit in listOf(false, true)) {
            val manager = verifiedFtpsClient(implicit).trustManager as X509TrustManager
            assertThrows(CertificateException::class.java) { manager.checkClientTrusted(chain, "EC") }
            assertThrows(CertificateException::class.java) { manager.checkServerTrusted(chain, "ECDHE_ECDSA") }
        }
    }

    @Test
    fun `explicit and implicit FTPS verify hostnames and use trusted issuers`() {
        for (implicit in listOf(false, true)) {
            val client = verifiedFtpsClient(implicit)
            assertTrue(client.isEndpointCheckingEnabled)
            val manager = client.trustManager as X509TrustManager
            assertTrue(manager.acceptedIssuers.isNotEmpty())
        }
    }

    @Test
    fun `remote paths are normalised`() {
        assertEquals("/", normalizeRemotePath(""))
        assertEquals("/", normalizeRemotePath("/"))
        assertEquals("/home/user", normalizeRemotePath("home/user/"))
        assertEquals("/home/user", normalizeRemotePath("/home/user"))
        assertEquals("/a/b", normalizeRemotePath("//a//b//"))
    }

    @Test
    fun `child and parent helpers build predictable paths`() {
        assertEquals("/folder", remoteChildPath("/", "folder"))
        assertEquals("/a/b", remoteChildPath("/a", "b"))
        assertEquals("/a", remoteParentPath("/a/b"))
        assertEquals("/", remoteParentPath("/a"))
        assertNull(remoteParentPath("/"))
    }

    @Test
    fun `remote names handle root and nested paths`() {
        assertEquals("", remoteName("/"))
        assertEquals("file.txt", remoteName("/a/b/file.txt"))
        assertEquals("b", remoteName("/a/b/"))
    }

    @Test
    fun `remote location key round trips`() {
        val location = Location.Remote("profile-id", "/media/movies")
        val restored = Location.fromKey(location.key) as Location.Remote
        assertEquals("profile-id", restored.profileId)
        assertEquals("/media/movies", restored.path)
        assertEquals("movies", restored.label)
    }

    @Test
    fun `root remote location has a readable label`() {
        assertEquals("Remote", Location.Remote("id", "/").label)
    }
}
