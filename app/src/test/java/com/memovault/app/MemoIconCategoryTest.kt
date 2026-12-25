package com.memovault.app

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test

class MemoIconCategoryTest {
    @Test
    fun representativeIconsBelongToTheirIntendedCategories() {
        val expected = mapOf(
            "😃" to "Biểu cảm và khuôn mặt",
            "❤️" to "Trái tim và tình cảm",
            "🐈" to "Động vật",
            "🌳" to "Thiên nhiên và thời tiết",
            "💐" to "Thiên nhiên và thời tiết",
            "🎄" to "Thiên nhiên và thời tiết",
            "🪐" to "Thiên nhiên và thời tiết",
            "🌽" to "Trái cây, rau củ và thực phẩm",
            "🎂" to "Trái cây, rau củ và thực phẩm",
            "🌰" to "Trái cây, rau củ và thực phẩm",
            "🫐" to "Trái cây, rau củ và thực phẩm",
            "🍕" to "Trái cây, rau củ và thực phẩm",
            "🏀" to "Thể thao và trò chơi",
            "🎮" to "Thể thao và trò chơi",
            "🎨" to "Nghệ thuật và âm nhạc",
            "🎻" to "Nghệ thuật và âm nhạc",
            "🎺" to "Nghệ thuật và âm nhạc",
            "🏡" to "Du lịch, địa điểm và phương tiện",
            "🏟️" to "Du lịch, địa điểm và phương tiện",
            "🏙️" to "Du lịch, địa điểm và phương tiện",
            "🧭" to "Du lịch, địa điểm và phương tiện",
            "🧳" to "Du lịch, địa điểm và phương tiện",
            "⛵" to "Du lịch, địa điểm và phương tiện",
            "🚗" to "Du lịch, địa điểm và phương tiện",
            "📱" to "Đồ vật và công nghệ",
            "📚" to "Sách, tài liệu và văn phòng",
            "💵" to "Tiền bạc, quà tặng và phụ kiện",
            "💎" to "Tiền bạc, quà tặng và phụ kiện",
            "💍" to "Tiền bạc, quà tặng và phụ kiện",
            "🎁" to "Tiền bạc, quà tặng và phụ kiện",
            "⚠️" to "Biểu tượng và ký hiệu",
            "🃏" to "Thể thao và trò chơi",
            "🧩" to "Thể thao và trò chơi"
        )
        expected.forEach { (glyph, category) ->
            assertEquals("Wrong category for $glyph", category, memoIconCategory(glyph))
        }
    }

    @Test
    fun unicodeBlockEdgeCasesStayInTheirSemanticCategories() {
        val expected = mapOf(
            "☹️" to "Biểu cảm và khuôn mặt",
            "👿" to "Biểu cảm và khuôn mặt",
            "💀" to "Biểu cảm và khuôn mặt",
            "👻" to "Biểu cảm và khuôn mặt",
            "👽" to "Biểu cảm và khuôn mặt",
            "👾" to "Biểu cảm và khuôn mặt",
            "🎃" to "Biểu cảm và khuôn mặt",
            "🫢" to "Biểu cảm và khuôn mặt",
            "🫣" to "Biểu cảm và khuôn mặt",
            "🫡" to "Biểu cảm và khuôn mặt",
            "🫥" to "Biểu cảm và khuôn mặt",
            "🫤" to "Biểu cảm và khuôn mặt",
            "🩷" to "Trái tim và tình cảm",
            "🩵" to "Trái tim và tình cảm",
            "🩶" to "Trái tim và tình cảm",
            "🤎" to "Trái tim và tình cảm",
            "🪱" to "Động vật",
            "🪰" to "Động vật",
            "🪲" to "Động vật",
            "🪳" to "Động vật",
            "🕷️" to "Động vật",
            "🪿" to "Động vật",
            "🪽" to "Động vật",
            "🪶" to "Động vật",
            "🌭" to "Trái cây, rau củ và thực phẩm",
            "🌮" to "Trái cây, rau củ và thực phẩm",
            "🌯" to "Trái cây, rau củ và thực phẩm",
            "🫖" to "Trái cây, rau củ và thực phẩm",
            "🍵" to "Trái cây, rau củ và thực phẩm",
            "🥂" to "Trái cây, rau củ và thực phẩm",
            "🥃" to "Trái cây, rau củ và thực phẩm",
            "🫗" to "Trái cây, rau củ và thực phẩm",
            "🫙" to "Trái cây, rau củ và thực phẩm",
            "🥄" to "Trái cây, rau củ và thực phẩm",
            "🔪" to "Trái cây, rau củ và thực phẩm",
            "🫘" to "Trái cây, rau củ và thực phẩm",
            "🫓" to "Trái cây, rau củ và thực phẩm",
            "🏸" to "Thể thao và trò chơi",
            "🪃" to "Thể thao và trò chơi",
            "🥅" to "Thể thao và trò chơi",
            "🤿" to "Thể thao và trò chơi",
            "🛷" to "Thể thao và trò chơi",
            "🛹" to "Thể thao và trò chơi",
            "🛼" to "Thể thao và trò chơi",
            "🛝" to "Thể thao và trò chơi",
            "⛷️" to "Thể thao và trò chơi",
            "⛹️" to "Thể thao và trò chơi",
            "🤼" to "Thể thao và trò chơi",
            "🤸" to "Thể thao và trò chơi",
            "🤺" to "Thể thao và trò chơi",
            "🤾" to "Thể thao và trò chơi",
            "🚴" to "Thể thao và trò chơi",
            "🚵" to "Thể thao và trò chơi",
            "🧗" to "Thể thao và trò chơi",
            "🎫" to "Nghệ thuật và âm nhạc",
            "🎟️" to "Nghệ thuật và âm nhạc",
            "🎪" to "Nghệ thuật và âm nhạc",
            "⛲" to "Du lịch, địa điểm và phương tiện",
            "⛺" to "Du lịch, địa điểm và phương tiện",
            "💻" to "Đồ vật và công nghệ",
            "💽" to "Đồ vật và công nghệ",
            "💾" to "Đồ vật và công nghệ",
            "💿" to "Đồ vật và công nghệ",
            "📀" to "Đồ vật và công nghệ",
            "🎛️" to "Đồ vật và công nghệ",
            "🎚️" to "Đồ vật và công nghệ",
            "📡" to "Đồ vật và công nghệ",
            "🗒️" to "Sách, tài liệu và văn phòng",
            "🗓️" to "Sách, tài liệu và văn phòng",
            "🗞️" to "Sách, tài liệu và văn phòng",
            "📰" to "Sách, tài liệu và văn phòng",
            "🎩" to "Tiền bạc, quà tặng và phụ kiện",
            "⚜️" to "Biểu tượng và ký hiệu",
            "💠" to "Biểu tượng và ký hiệu"
        )
        expected.forEach { (glyph, category) ->
            assertEquals("Wrong Unicode edge-case category for $glyph", category, memoIconCategory(glyph))
        }
    }

    @Test
    fun secondarySemanticGroupsAreNotCapturedByBroadUnicodeRanges() {
        val expected = mapOf(
            "💦" to "Thiên nhiên và thời tiết",
            "💧" to "Thiên nhiên và thời tiết",
            "🪨" to "Thiên nhiên và thời tiết",
            "🪴" to "Thiên nhiên và thời tiết",
            "🫧" to "Thiên nhiên và thời tiết",
            "🪸" to "Động vật",
            "🪼" to "Động vật",
            "🕸️" to "Động vật",
            "✉️" to "Sách, tài liệu và văn phòng",
            "✂️" to "Sách, tài liệu và văn phòng",
            "🖼️" to "Nghệ thuật và âm nhạc",
            "🪇" to "Nghệ thuật và âm nhạc",
            "🪈" to "Nghệ thuật và âm nhạc",
            "🪩" to "Nghệ thuật và âm nhạc",
            "🪁" to "Thể thao và trò chơi",
            "🪀" to "Thể thao và trò chơi",
            "🎴" to "Thể thao và trò chơi",
            "⏰" to "Đồ vật và công nghệ",
            "⏱️" to "Đồ vật và công nghệ",
            "⌛" to "Đồ vật và công nghệ",
            "⏳" to "Đồ vật và công nghệ",
            "💈" to "Đồ vật và công nghệ",
            "🛎️" to "Đồ vật và công nghệ",
            "🔮" to "Đồ vật và công nghệ",
            "🔍" to "Đồ vật và công nghệ",
            "🔎" to "Đồ vật và công nghệ",
            "🔑" to "Đồ vật và công nghệ",
            "🔒" to "Đồ vật và công nghệ",
            "🛡️" to "Đồ vật và công nghệ",
            "⚔️" to "Đồ vật và công nghệ",
            "🪄" to "Đồ vật và công nghệ",
            "🧸" to "Đồ vật và công nghệ",
            "🪆" to "Đồ vật và công nghệ",
            "🧮" to "Đồ vật và công nghệ",
            "🦯" to "Đồ vật và công nghệ",
            "🦽" to "Đồ vật và công nghệ",
            "🦼" to "Đồ vật và công nghệ",
            "🪝" to "Đồ vật và công nghệ",
            "🪪" to "Đồ vật và công nghệ",
            "♥️" to "Trái tim và tình cảm",
            "♠️" to "Biểu tượng và ký hiệu",
            "♦️" to "Biểu tượng và ký hiệu",
            "♣️" to "Biểu tượng và ký hiệu",
            "🔱" to "Biểu tượng và ký hiệu",
            "❇️" to "Biểu tượng và ký hiệu",
            "✳️" to "Biểu tượng và ký hiệu",
            "✴️" to "Biểu tượng và ký hiệu",
            "〽️" to "Biểu tượng và ký hiệu",
            "💥" to "Biểu tượng và ký hiệu",
            "✨" to "Biểu tượng và ký hiệu"
        )
        expected.forEach { (glyph, category) ->
            assertEquals("Wrong secondary category for $glyph", category, memoIconCategory(glyph))
        }
    }

    @Test
    fun excludedBodyPartsGesturesAndSquareLabelsDoNotReturnToPicker() {
        val excluded = setOf(
            "👋", "👍", "🙏", "🦵", "🦶", "👂", "👃", "🧠", "🫀",
            "🫁", "🦷", "🦴", "👀", "👁️", "👅", "👄",
            "🆕", "🆓", "🆒", "🆗", "🆙", "🆘", "🆔", "🆚",
            "🈁", "🈂️", "🈷️", "🈶", "🈯", "🉐", "🈹", "🈚",
            "🈲", "🉑", "🈸", "🈴", "🈳", "㊗️", "㊙️"
        )
        assertFalse("An excluded glyph remains selectable", memoIconOptions.any { it in excluded })
    }

    @Test
    fun categoryListContainsAllTwelveRequestedSections() {
        assertEquals(12, memoIconCategories.size)
        assertEquals(12, memoIconCategories.map { it.first }.distinct().size)
        assertFalse(memoIconCategories.any { it.second.isEmpty() })
    }
}
