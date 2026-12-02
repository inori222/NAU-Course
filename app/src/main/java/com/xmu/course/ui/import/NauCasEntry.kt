package com.xmu.course.ui.import

import android.net.Uri

/** 只识别教务首页和公开回跳发出的匿名 CAS 登录入口。 */
internal object NauCasEntry {
    fun httpsTarget(uri: Uri, mainFrame: Boolean, method: String): Uri? {
        if (!mainFrame || method != "GET" || !uri.scheme.equals("http", ignoreCase = true)) return null
        if (!uri.encodedAuthority.equals("cas.nau.edu.cn", ignoreCase = true) || uri.fragment != null) return null
        if (uri.encodedPath !in setOf("/authserver/logi", "/authserver/login")) return null
        val query = uri.encodedQuery ?: return null
        if (!query.startsWith("service=") ||
            Uri.decode(query.removePrefix("service=")) != "http://jwc.nau.edu.cn/login_single.aspx"
        ) return null
        // 保留学校登记的 service 及其编码，仅修正入口协议和路径。
        return uri.buildUpon().scheme("https").encodedPath("/authserver/login").build()
    }
}
