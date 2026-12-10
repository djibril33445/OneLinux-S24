package com.onelinux.s24

import com.onelinux.s24.model.DeviceProfile
import com.onelinux.s24.model.ImageCatalog
import com.onelinux.s24.model.StageStatus
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class DeviceProfileTest {

    @Test
    fun galaxyS24EuropeMapsToS24Profile() {
        assertEquals("s24", DeviceProfile.fromModel("SM-S921B"))
        assertEquals("s24", DeviceProfile.fromModel(" sm-s921b "))
        assertEquals("s24", DeviceProfile.fromModel("SM-S921B/DS"))
        assertTrue(DeviceProfile.isS24("SM-S921B"))
    }

    @Test
    fun otherModelsKeepTheirOwnProfile() {
        assertEquals("s25", DeviceProfile.fromModel("SM-S931B"))
        assertEquals("", DeviceProfile.fromModel("Pixel 9"))
        assertEquals("", DeviceProfile.fromModel("SM-S921U"))
    }

    @Test
    fun statusDetectsS24BeforeProfileIsDeployed() {
        val st = StageStatus.parse("root_ok=1\nmodel=SM-S921B\n")
        assertEquals("s24", st.detectedProfile)
        assertTrue(st.knownProfileHint.startsWith("s24"))
    }

    @Test
    fun releaseCatalogIsFilteredToTheDetectedDevice() {
        val json = """
            [{"tag_name":"v0.1.0","assets":[
              {"name":"oneos-s24-stage-v0.1.0.tar.gz","browser_download_url":"https://github.com/djibril33445/OneLinux-S24/releases/download/v0.1.0/oneos-s24-stage-v0.1.0.tar.gz","size":1},
              {"name":"oneos-s24-plasma-mobile-v0.1.0.ext4.gz","browser_download_url":"https://github.com/djibril33445/OneLinux-S24/releases/download/v0.1.0/oneos-s24-plasma-mobile-v0.1.0.ext4.gz","size":2},
              {"name":"oneos-s25-stage-v0.1.0.tar.gz","browser_download_url":"https://example.com/oneos-s25-stage-v0.1.0.tar.gz","size":3}
            ]}]
        """.trimIndent()
        val all = ImageCatalog.parseGitHubReleasesCatalog(json)
        assertEquals(2, all.stages.size)
        val s24 = ImageCatalog.filterForDevice(all, "s24")
        assertEquals(1, s24.stages.size)
        assertEquals("s24", s24.stages[0].deviceId)
        assertEquals(1, s24.images.size)
        assertEquals("s24", s24.images[0].deviceId)
    }

    @Test
    fun defaultReleasesApiPointsToTheS24Repository() {
        assertEquals("https://api.github.com/repos/djibril33445/OneLinux-S24/releases", ImageCatalog.DEFAULT_RELEASES_API)
    }
}
