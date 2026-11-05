# Archive readers/writers use reflection in places.
-keep class org.apache.commons.compress.** { *; }
-keep class com.github.junrar.** { *; }
-dontwarn org.tukaani.xz.**

# Remote protocols.
-keep class net.schmizz.sshj.** { *; }
-keep class org.bouncycastle.** { *; }
-keep class jcifs.** { *; }
-keep class org.apache.commons.net.** { *; }
-keep class okhttp3.** { *; }
-keep class okio.** { *; }
-dontwarn javax.naming.**
-dontwarn org.slf4j.**
-dontwarn org.apache.oro.**
-dontwarn org.conscrypt.**
-dontwarn org.bouncycastle.**
-dontwarn net.schmizz.sshj.**
-dontwarn jcifs.**
-dontwarn com.github.luben.zstd.**
-dontwarn org.brotli.dec.**
-dontwarn org.objectweb.asm.**
-dontwarn sun.security.x509.**
-dontwarn net.i2p.crypto.eddsa.**
