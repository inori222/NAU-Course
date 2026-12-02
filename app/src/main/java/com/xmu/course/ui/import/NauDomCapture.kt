package com.xmu.course.ui.import

/** 根据实际顶层样本读取同源课表 iframe；不注入脚本到第三方，也不触及凭据。 */
internal object NauDomCapture {
    val examScript = """
        (function() {
          if (location.hostname !== 'jwc.nau.edu.cn') return null;
          try {
            var frame = document.getElementById('FrameContent');
            var doc = frame ? frame.contentDocument : document;
            if (!doc || doc.querySelector('input[type=password]')) return null;
            var table = doc && doc.querySelector('table#content');
            var title = table && table.querySelector('.tdTitle');
            return title && title.textContent.indexOf('考试日程列表') !== -1 ? table.outerHTML : null;
          } catch (error) { return null; }
        })()
    """.trimIndent()

    val script = """
        (function() {
          if (location.hostname !== 'jwc.nau.edu.cn') return null;
          try {
            var frame = document.getElementById('FrameContent');
            var doc = frame ? frame.contentDocument : document;
            if (!doc || doc.querySelector('input[type=password]')) return null;
            var table = doc.querySelector('table#content');
            var cells = table && table.rows[0] && table.rows[0].cells;
            if (!cells || cells.length < 8 || cells[2].textContent.trim() !== '课程名称' ||
                cells[7].textContent.trim() !== '任课教师') return null;
            var title = doc.querySelector('.tdTitle');
            return title ? title.outerHTML + table.outerHTML : null;
          } catch (error) { return null; }
        })()
    """.trimIndent()
}
