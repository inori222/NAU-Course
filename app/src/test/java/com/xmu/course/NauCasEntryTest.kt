package com.xmu.course

import android.net.Uri
import com.xmu.course.ui.import.NauCasEntry
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class NauCasEntryTest {
    private val service = "service=http%3A%2F%2Fjwc.nau.edu.cn%2Flogin_single.aspx"
    private val entry = "http://cas.nau.edu.cn/authserver/logi"

    @Test fun bothPublishedEntrypointsUseVerifiedHttpsFormAndPreserveService() {
        for (path in listOf("logi", "login")) {
            val uri = Uri.parse("http://cas.nau.edu.cn/authserver/$path?$service")
            val result = NauCasEntry.httpsTarget(uri, true, "GET")
            assertEquals("https://cas.nau.edu.cn/authserver/login?$service", result.toString())
            assertNull(NauCasEntry.httpsTarget(requireNotNull(result), true, "GET"))
        }
    }

    @Test fun leavesFormSubmissionsFramesAndUnrelatedNavigationsToWebView() {
        val valid = Uri.parse("$entry?$service")
        assertNull(NauCasEntry.httpsTarget(valid, false, "GET"))
        assertNull(NauCasEntry.httpsTarget(valid, true, "POST"))
        for (url in listOf(
            "$entry?$service&extra=1", "$entry?$service#fragment", "$entry?service=https://example.org/",
            "http://cas.nau.edu.cn/authserver/another?$service",
            "http://cas.nau.edu.cn.example.org/authserver/logi?$service",
            "http://cas.nau.edu.cn@example.org/authserver/logi?$service",
            "http://cas.nau.edu.cn:8080/authserver/logi?$service",
        )) assertNull(NauCasEntry.httpsTarget(Uri.parse(url), true, "GET"))
    }
}
