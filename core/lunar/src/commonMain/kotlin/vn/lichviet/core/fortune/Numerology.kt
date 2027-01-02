package vn.lichviet.core.fortune

import kotlin.jvm.JvmField
import kotlin.jvm.JvmStatic
import kotlin.math.abs

private val CHU_CO_DAU: List<Pair<Char, String>> = listOf(
    'A' to "ÀÁÂÃÄÅàáâãäåĀāĂăĄąǍǎǞǟǠǡǺǻȀȁȂȃȦȧḀḁẠạẢảẤấẦầẨẩẪẫẬậẮắẰằẲẳẴẵẶặ",
    'B' to "ḂḃḄḅḆḇ",
    'C' to "ÇçĆćĈĉĊċČčḈḉ",
    'D' to "ĎďḊḋḌḍḎḏḐḑḒḓ",
    'E' to "ÈÉÊËèéêëĒēĔĕĖėĘęĚěȄȅȆȇȨȩḔḕḖḗḘḙḚḛḜḝẸẹẺẻẼẽẾếỀềỂểỄễỆệ",
    'F' to "Ḟḟ",
    'G' to "ĜĝĞğĠġĢģǦǧǴǵḠḡ",
    'H' to "ĤĥȞȟḢḣḤḥḦḧḨḩḪḫẖ",
    'I' to "ÌÍÎÏìíîïĨĩĪīĬĭĮįİǏǐȈȉȊȋḬḭḮḯỈỉỊị",
    'J' to "Ĵĵǰ",
    'K' to "ĶķǨǩḰḱḲḳḴḵ",
    'L' to "ĹĺĻļĽľḶḷḸḹḺḻḼḽ",
    'M' to "ḾḿṀṁṂṃ",
    'N' to "ÑñŃńŅņŇňǸǹṄṅṆṇṈṉṊṋ",
    'O' to "ÒÓÔÕÖòóôõöŌōŎŏŐőƠơǑǒǪǫǬǭȌȍȎȏȪȫȬȭȮȯȰȱṌṍṎṏṐṑṒṓỌọỎỏỐốỒồỔổỖỗỘộỚớỜờỞởỠỡỢợ",
    'P' to "ṔṕṖṗ",
    'R' to "ŔŕŖŗŘřȐȑȒȓṘṙṚṛṜṝṞṟ",
    'S' to "ŚśŜŝŞşŠšȘșṠṡṢṣṤṥṦṧṨṩ",
    'T' to "ŢţŤťȚțṪṫṬṭṮṯṰṱẗ",
    'U' to "ÙÚÛÜùúûüŨũŪūŬŭŮůŰűŲųƯưǓǔǕǖǗǘǙǚǛǜȔȕȖȗṲṳṴṵṶṷṸṹṺṻỤụỦủỨứỪừỬửỮữỰự",
    'V' to "ṼṽṾṿ",
    'W' to "ŴŵẀẁẂẃẄẅẆẇẈẉẘ",
    'X' to "ẊẋẌẍ",
    'Y' to "ÝýÿŶŷŸȲȳẎẏẙỲỳỴỵỶỷỸỹ",
    'Z' to "ŹźŻżŽžẐẑẒẓẔẕ",
)

/** Thần số học Pythagoras: con số chủ đạo, ngày sinh, thái độ, năm cá nhân và các chỉ số tên. */
object Numerology {
    class Result internal constructor(lp: Int, bd: Int, at: Int, py: Int, so: Int, pe: Int, ex: Int) {
        @JvmField val lifePath: Int
        @JvmField val birthDay: Int
        @JvmField val attitude: Int
        @JvmField val personalYear: Int
        @JvmField val soul: Int
        @JvmField val personality: Int
        @JvmField val expression: Int // 0 nếu không có tên
        init {
            lifePath = lp; birthDay = bd; attitude = at; personalYear = py; soul = so; personality = pe; expression = ex
        }
    }

    private fun r9(n: Int): Int {
        var n = n
        while (n > 9) n = digitSum(n); return n
    }

    @JvmStatic internal fun digitSum(n: Int): Int {
        var n = n
        var s: Int = 0
        n = abs(n)
        while (n > 0) { s += n % 10; n /= 10 }
        return s
    }

    /** Rút gọn về 1..9, giữ số Master 11, 22 (dùng cho chỉ số tên; tracuuthansohoc.com). */
    @JvmStatic fun reduce(n: Int): Int {
        var n = n
        while (n > 9 && n != 11 && n != 22) n = digitSum(n)
        return n
    }

    /**
     * Số chủ đạo theo cách tính phổ biến ở Việt Nam: cộng tất cả chữ số ngày tháng năm sinh,
     * rút gọn đến khi được 2–11; tổng bằng 22 giữ nguyên là 22/4 (vietnamworks.com, dienmayxanh.com, hellobacsi.com).
     */
    @JvmStatic fun lifePath(d: Int, m: Int, y: Int): Int {
        var s: Int = digitSum(d) + digitSum(m) + digitSum(y)
        while (s > 11 && s != 22) s = digitSum(s)
        return s
    }

    /** Năm cá nhân: cộng chữ số ngày, tháng sinh và năm cần xem, rút gọn về 1–9 (mytour.vn). */
    @JvmStatic fun personalYear(d: Int, m: Int, currentYear: Int): Int {
        var s: Int = digitSum(d) + digitSum(m) + digitSum(currentYear)
        while (s > 9) s = digitSum(s)
        return s
    }

    /** Năng lực tự nhiên: cộng chữ số ngày sinh, rút gọn về 1–9 (tracuuthansohoc.com). */
    @JvmStatic fun naturalAbility(d: Int): Int = r9(d)

    /** Thái độ: tổng chữ số ngày + tổng chữ số tháng, rút gọn về 1–9 (tracuuthansohoc.com). */
    @JvmStatic fun attitude(d: Int, m: Int): Int = r9(digitSum(d) + digitSum(m))

    /** Trưởng thành = số chủ đạo + số sứ mệnh, rút gọn về 1–9, giữ 11, 22 (tracuuthansohoc.com). */
    @JvmStatic fun maturity(lifePath: Int, expression: Int): Int = (if (expression == 0) 0 else reduce(lifePath + expression))

    /** Chữ La-tinh có dấu theo chữ gốc (thay cho Normalizer của Java, vốn không có trên iOS). */
    private val BO_DAU: Map<Char, Char> = buildMap {
        put('đ', 'D'); put('Đ', 'D')
        for ((goc, coDau) in CHU_CO_DAU) for (c in coDau) put(c, goc)
    }

    /** Bỏ dấu tiếng Việt, chuyển chữ hoa. */
    @JvmStatic fun plain(s: String?): String {
        val b = StringBuilder()
        for (c in s ?: "") {
            if (c in '\u0300'..'\u036F') continue // dấu rời (chữ gõ kiểu tổ hợp)
            b.append(BO_DAU[c] ?: c)
        }
        return b.toString().uppercase()
    }

    @JvmStatic internal fun letter(c: Char): Int = (c - 'A') % 9 + 1

    /** Nguyên âm A, E, I, O, U (fptshop.com.vn, viettelstore.vn). */
    @JvmStatic internal fun vowel(c: Char): Boolean = "AEIOU".indexOf(c) >= 0

    /**
     * Y là nguyên âm, trừ khi đứng giữa hai nguyên âm thì là phụ âm, vd NGUYEN (tracuuthansohoc.com).
     */
    @JvmStatic internal fun vowelAt(w: String, i: Int): Boolean {
        val c: Char = w[i]
        if (c != 'Y') return vowel(c)
        val before: Boolean = i > 0 && vowel(w[i - 1])
        val after: Boolean = i + 1 < w.length && vowel(w[i + 1])
        return !(before && after)
    }

    /** Tổng chưa rút gọn của chữ cái trong tên. mode: 0 tất cả, 1 nguyên âm, 2 phụ âm. */
    @JvmStatic fun nameSum(name: String, mode: Int): Int {
        var s: Int = 0
        val w: String = plain(name)
        for (i in 0 until w.length) {
            val c: Char = w[i]
            if (c < 'A' || c > 'Z') continue
            val v: Boolean = vowelAt(w, i)
            if (mode == 0 || (mode == 1 && v) || (mode == 2 && !v)) s += letter(c)
        }
        return s
    }

    @JvmStatic fun nameNumber(name: String, mode: Int): Int {
        val s: Int = nameSum(name, mode)
        return (if (s == 0) 0 else reduce(s))
    }

    /** Các chữ số 1–9 của từng chữ cái trong tên (để đưa vào biểu đồ). */
    @JvmStatic fun nameDigits(name: String): IntArray {
        val w: String = plain(name)
        val b: StringBuilder = StringBuilder()
        for (i in 0 until w.length) { val c: Char = w[i]; if (c >= 'A' && c <= 'Z') b.append(('0' + letter(c)).toChar()) }
        val r: IntArray = IntArray(b.length)
        for (i in 0 until r.size) r[i] = b[i] - '0'
        return r
    }

    @JvmStatic fun of(name: String, d: Int, m: Int, y: Int, currentYear: Int): Result = Result(lifePath(d, m, y), naturalAbility(d), attitude(d, m), personalYear(d, m, currentYear),
            nameNumber(name, 1), nameNumber(name, 2), nameNumber(name, 0))

    /** Một đỉnh cao trong kim tự tháp thần số học. */
    class Pinnacle internal constructor(n: Int, a: Int) {
        @JvmField val number: Int
        @JvmField val fromAge: Int
        init { number = n; fromAge = a }
    }

    /**
     * 4 đỉnh cao (jobsgo.vn, tracuuthansohoc.com): đáy là tháng, ngày, năm sinh rút gọn; đỉnh 1 = tháng + ngày,
     * đỉnh 2 = ngày + năm (rút gọn 1 chữ số); đỉnh 3 = đỉnh 1 + đỉnh 2, đỉnh 4 = tháng + năm (giữ 2–11).
     * Tuổi đỉnh 1 = 36 − số chủ đạo (22/4 tính là 4), mỗi đỉnh sau +9 năm.
     */
    @JvmStatic fun pinnacles(d: Int, m: Int, y: Int): Array<Pinnacle> {
        val mm: Int = r9(m); val dd: Int = r9(d); val yy: Int = r9(digitSum(y))
        val p1: Int = r9(mm + dd); val p2: Int = r9(dd + yy); val p3: Int = r11(p1 + p2); val p4: Int = r11(mm + yy)
        val lp: Int = lifePath(d, m, y)
        val a1: Int = 36 - (if (lp == 22) 4 else lp)
        return arrayOf(Pinnacle(p1, a1), Pinnacle(p2, a1 + 9), Pinnacle(p3, a1 + 18), Pinnacle(p4, a1 + 27))
    }

    private fun r11(n: Int): Int {
        var n = n
        while (n > 11) n = digitSum(n); return n
    }

    // ------------------------------------------------------------ nợ nghiệp
    /** Có số nợ nghiệp 13, 14, 16, 19 xuất hiện trong chuỗi rút gọn của tổng [sum] không. */
    @JvmStatic fun karmic(sum: Int): Int {
        var n: Int = sum
        while (true) {
            if (n == 13 || n == 14 || n == 16 || n == 19) return n
            if (n < 10) return 0
            n = digitSum(n)
        }
    }

    /** Ý nghĩa nợ nghiệp (tracuuthansohoc.com). */
    @JvmStatic fun karmicMeaning(k: Int): String {
        when (k) {
            13 -> return "13/4 – liên quan đến sự thiếu kỷ luật, né tránh trách nhiệm. Dễ gặp trở ngại, bực bội; bài học là lên kế hoạch, làm việc đều đặn và kiên trì."
            14 -> return "14/5 – liên quan đến việc dùng tự do sai cách, buông thả. Dễ thấy gò bó, bất an; bài học là tự chủ, có trách nhiệm và nguyên tắc rõ ràng."
            16 -> return "16/7 – liên quan đến cái tôi quá lớn, kiêu ngạo. Dễ gặp biến cố bất ngờ, thấy cô lập; bài học là khiêm tốn, chân thành và buông bỏ quá khứ."
            19 -> return "19/1 – liên quan đến việc lạm dụng quyền lực, đặt lợi ích bản thân lên trước. Dễ cô đơn, phải tự gánh vác; bài học là hợp tác, lắng nghe và biết nhờ giúp đỡ."
            else -> return ""
        }
    }

    /** Tổng chữ số ngày tháng năm sinh chưa rút gọn. */
    @JvmStatic fun birthSum(d: Int, m: Int, y: Int): Int = digitSum(d) + digitSum(m) + digitSum(y)

    // ------------------------------------------------------------ biểu đồ ngày sinh
    /** Số lần xuất hiện của các chữ số 1–9 (chỉ số 0 bỏ qua) trong ngày sinh, cộng thêm các chữ số tên nếu có. */
    @JvmStatic fun chart(d: Int, m: Int, y: Int, extra: IntArray?): IntArray {
        val c: IntArray = IntArray(10)
        for (ch in (d.toString() + m + y).toCharArray()) if (ch > '0') c[ch - '0']++
        if (extra != null) for (x in extra) if (x > 0 && x <= 9) c[x]++
        return c
    }

    /** Mũi tên: 3 số trên một hàng/cột/chéo. {số, tên khi đủ, ý nghĩa khi đủ, tên khi trống, ý nghĩa khi trống} (tracuuthansohoc.com). */
    @JvmField val ARROWS: Array<Array<String>> = arrayOf(
        arrayOf("123", "Mũi tên kế hoạch", "Có tổ chức, logic, cân nhắc kỹ trước khi làm.", "Mũi tên thiếu kế hoạch", "Hay làm theo cảm tính, dễ rối khi phải lo nhiều việc một lúc."),
        arrayOf("456", "Mũi tên ý chí", "Bền bỉ, đưa ra quyết định đúng khi bị áp lực.", "Mũi tên uất hận", "Dễ thất vọng khi kết quả không như ý, thiếu bền chí hoặc hay dựa vào người khác."),
        arrayOf("789", "Mũi tên hành động", "Nhiều năng lượng, linh hoạt, sẵn sàng nhận thử thách.", "Mũi tên trì hoãn", "Thiếu động lực, dễ thụ động hoặc bỏ dở mục tiêu."),
        arrayOf("147", "Mũi tên thực tế", "Thực tế, khéo tay, học tốt nhất qua trải nghiệm.", "Mũi tên thiếu thực tế", "Dễ nóng vội, hay đổi hướng, khó theo những việc thực tế kéo dài."),
        arrayOf("258", "Mũi tên cân bằng cảm xúc", "Trực giác tốt, cảm xúc cân bằng, khéo léo trong các mối quan hệ.", "Mũi tên nhạy cảm", "Cảm xúc dễ lấn át, khó cân bằng giữa cảm xúc, lý trí và hành động."),
        arrayOf("369", "Mũi tên trí tuệ", "Học nhanh, trí nhớ và khả năng phân tích tốt.", "Mũi tên trí nhớ ngắn hạn", "Khả năng tập trung và ghi nhớ yếu hơn, cần nhiều thời gian để tiếp thu."),
        arrayOf("357", "Mũi tên trực giác", "Trực giác mạnh, dễ hiểu được người khác.", "Mũi tên hoài nghi", "Dễ nghi ngờ, phân tích quá mức và hay phòng thủ."),
        arrayOf("159", "Mũi tên quyết tâm", "Quyết tâm, làm đến nơi đến chốn, có tố chất lãnh đạo.", "Mũi tên do dự", "Dễ bỏ dở giữa chừng, dao động khi không có hướng đi rõ ràng.")
    )

    /** 1 = đủ cả ba số, -1 = trống cả ba, 0 = không thành mũi tên. */
    @JvmStatic fun arrowState(chart: IntArray, digits: String): Int {
        var have: Int = 0
        for (ch in digits.toCharArray()) if (chart[ch - '0'] > 0) have++
        return (if (have == 3) 1 else (if (have == 0) -1 else 0))
    }

    // ------------------------------------------------------------ ý nghĩa các chỉ số phụ (tracuuthansohoc.com)
    @JvmStatic fun attitudeMeaning(n: Int): String {
        when (n) {
            1 -> return "Quyết đoán, tự tin, độc lập, có khả năng lãnh đạo; nên khiêm tốn để không bị xem là kiêu ngạo."
            2 -> return "Tốt bụng, hợp tác, khéo léo, để ý cảm xúc người khác; trực giác tốt nhưng đôi khi quan tâm quá mức."
            3 -> return "Vui vẻ, sáng tạo, hài hước, truyền cảm hứng; dễ phân tán và bốc đồng."
            4 -> return "Điềm tĩnh, thực tế, đáng tin, làm có kế hoạch và giữ lời hứa; thích sự an toàn."
            5 -> return "Ham tự do, thích thay đổi và phiêu lưu, giao tiếp tốt, không ngại thử thách; thường muốn được chú ý."
            6 -> return "Ấm áp, chín chắn, có trách nhiệm, chăm lo người thân; hay muốn kiểm soát mọi việc."
            7 -> return "Hay phân tích, quan sát kỹ, hướng nội, thích yên tĩnh; có thể sợ sai hoặc sợ bị chỉ trích."
            8 -> return "Mạnh mẽ, có tổ chức, quyết đoán, tham vọng và kiên trì; có thể cố chấp, thích kiểm soát."
            9 -> return "Ấm áp, bao dung, nhạy cảm, có năng khiếu nghệ thuật, thích giúp đỡ; cần sống ở hiện tại và buông bỏ quá khứ."
            else -> return ""
        }
    }

    @JvmStatic fun naturalMeaning(n: Int): String {
        when (n) {
            1 -> return "Chủ động, có tố chất lãnh đạo và tinh thần tiên phong."
            2 -> return "Hợp tác, thấu cảm, tạo sự hài hòa trong các mối quan hệ."
            3 -> return "Giao tiếp, sáng tạo và truyền cảm hứng cho người khác."
            4 -> return "Tổ chức, kỷ luật, xây dựng nền tảng vững chắc."
            5 -> return "Thích nghi, linh hoạt, mở rộng trải nghiệm."
            6 -> return "Chăm sóc, nâng đỡ người khác và tạo sự ổn định."
            7 -> return "Phân tích, nghiên cứu, suy nghĩ chiều sâu."
            8 -> return "Quản lý, tổ chức nguồn lực và tạo ra kết quả thực tế."
            9 -> return "Nhân ái, bao dung, truyền cảm hứng bằng những giá trị ý nghĩa."
            else -> return ""
        }
    }

    @JvmStatic fun soulMeaning(n: Int): String {
        when (n) {
            1 -> return "Khao khát làm chủ cuộc đời, tự quyết định và được công nhận là người độc lập."
            2 -> return "Khao khát tình cảm, sự gắn kết, được thấu hiểu và thuộc về một nơi ấm áp."
            3 -> return "Cần được thể hiện bản thân, tận hưởng niềm vui, sáng tạo và lan tỏa năng lượng tích cực."
            4 -> return "Mong muốn ổn định, trật tự và một nền tảng vững chắc từ kế hoạch rõ ràng."
            5 -> return "Khát vọng tự do, trải nghiệm điều mới, không bị bó buộc."
            6 -> return "Cần yêu thương, chăm sóc, xây dựng mái ấm và gánh vác trách nhiệm với người thân."
            7 -> return "Khao khát chiều sâu, sự thật và tri thức, muốn hiểu ý nghĩa đằng sau mọi việc."
            8 -> return "Mong muốn thành tựu, quyền tự chủ và tạo ra kết quả lớn có giá trị thực tế."
            9 -> return "Khát khao sống có ý nghĩa, nhân ái và đóng góp vượt ra ngoài lợi ích cá nhân."
            11 -> return "Số Master: mong sống có ý nghĩa, truyền cảm hứng và nâng đỡ người khác bằng trực giác."
            22 -> return "Số Master: mong xây dựng những điều lớn lao, hữu ích và lâu dài cho cộng đồng."
            else -> return ""
        }
    }

    @JvmStatic fun personalityMeaning(n: Int): String {
        when (n) {
            1 -> return "Người khác thấy bạn độc lập, tự chủ, có tham vọng và thích dẫn dắt."
            2 -> return "Người khác thấy bạn thích làm việc nhóm, hòa hợp và coi trọng các mối quan hệ lâu dài."
            3 -> return "Toát lên vẻ vui vẻ, lạc quan, hài hước nên dễ được cảm tình."
            4 -> return "Người khác thấy bạn thực tế, cẩn thận, kỷ luật, làm việc chỉn chu."
            5 -> return "Người khác thấy bạn yêu tự do, năng động, ham trải nghiệm và sáng tạo."
            6 -> return "Người khác thấy bạn quan tâm, chăm sóc, sẵn sàng làm chỗ dựa."
            7 -> return "Người khác thấy bạn thích tìm hiểu, phân tích, có chính kiến, khó bị áp đặt."
            8 -> return "Người khác thấy bạn tự tin, độc lập, tư duy chiến lược, có năng lực kinh doanh, tài chính."
            9 -> return "Người khác thấy bạn có cái nhìn bao quát, sẵn lòng cống hiến và giúp đỡ."
            11 -> return "Hòa hợp, dễ mến, hiểu biết sâu sắc về cuộc sống nên được nhiều người quý."
            22 -> return "Tinh tế, tổ chức tốt, theo đuổi lý tưởng lớn; kỳ vọng cao đôi khi khiến khó gần."
            else -> return ""
        }
    }

    @JvmStatic fun maturityMeaning(n: Int): String {
        when (n) {
            1 -> return "Hướng tới sự độc lập, lãnh đạo, tự chịu trách nhiệm với quyết định của mình."
            2 -> return "Hướng tới sự hợp tác, nhạy cảm, hòa giải và xây dựng các mối quan hệ."
            3 -> return "Hướng tới việc thể hiện bản thân, sáng tạo, giao tiếp và lạc quan."
            4 -> return "Hướng tới kỷ luật, trật tự, sự đáng tin và nền tảng vững chắc."
            5 -> return "Hướng tới tự do, khám phá, thích nghi và đón nhận thay đổi."
            6 -> return "Hướng tới sự chăm sóc, trách nhiệm, gia đình và nâng đỡ người khác."
            7 -> return "Hướng tới nội tâm, trí tuệ, nghiên cứu và chiều sâu tinh thần."
            8 -> return "Hướng tới thành tựu, quản lý và thành công vật chất có đạo đức."
            9 -> return "Hướng tới lòng trắc ẩn, phụng sự và đóng góp cho cộng đồng."
            11 -> return "Hướng tới trực giác, truyền cảm hứng, giảng dạy và dẫn dắt tinh thần."
            22 -> return "Hướng tới việc biến ý tưởng lớn thành thành quả lâu dài, quy mô lớn."
            else -> return ""
        }
    }

    /** Từ khóa của các con số 1–9 (hellobacsi.com). */
    @JvmStatic fun keyword(n: Int): String {
        when ((if (n == 11) 2 else (if (n == 22) 4 else (if (n == 33) 6 else n)))) {
            1 -> return "Độc lập, lãnh đạo, sáng tạo"
            2 -> return "Hòa giải, nhạy cảm, hợp tác"
            3 -> return "Giao tiếp, nghệ thuật, vui vẻ"
            4 -> return "Kỷ luật, thực tế, bền vững"
            5 -> return "Tự do, phiêu lưu, linh hoạt"
            6 -> return "Trách nhiệm, gia đình, yêu thương"
            7 -> return "Trí tuệ, tâm linh, phân tích"
            8 -> return "Tham vọng, quyền lực, thành công"
            9 -> return "Nhân đạo, bao dung, lý tưởng"
            else -> return ""
        }
    }

    @JvmStatic fun label(n: Int): String = (if (n == 22) "22/4" else n.toString())

    /** Ý nghĩa số chủ đạo, tóm lược theo momo.vn (2–9) và vietnamworks.com (10, 11, 22/4). */
    @JvmStatic fun meaning(n: Int): String {
        when (n) {
            2 -> return "Người hòa giải: trực giác, nhạy cảm, khéo ngoại giao, giỏi cân bằng. Cần rèn sự tự tin và biết đặt ranh giới."
            3 -> return "Người sáng tạo: giỏi truyền đạt, hài hước, lạc quan, có năng khiếu nghệ thuật. Cần học tập trung và kỷ luật."
            4 -> return "Người xây dựng: thực tế, logic, có tổ chức, đáng tin cậy. Cần linh hoạt, cởi mở hơn với ý tưởng mới."
            5 -> return "Người tự do: thích phiêu lưu, thông minh, đa tài. Cần học tính kiên định, cam kết."
            6 -> return "Người nuôi dưỡng: có trách nhiệm, yêu thương, coi trọng gia đình. Dễ gánh quá nhiều trách nhiệm, cần biết cân bằng."
            7 -> return "Người nghiên cứu: trí tuệ, giỏi phân tích, quan tâm điều bí ẩn và tâm linh. Cần học chia sẻ và tin tưởng người khác."
            8 -> return "Người quyền lực: có tiềm năng về tài chính, kinh doanh, thành công vật chất. Cần dùng quyền lực một cách nhân đạo."
            9 -> return "Người phục vụ: nhân ái, có tầm nhìn lớn, giàu lòng từ bi. Cần học cách buông bỏ."
            10 -> return "Số 10 cho thấy người dễ thích nghi."
            11 -> return "Người nhạy cảm, chân thật, hướng đến cái đẹp và sự tinh tế, luôn dành tình cảm cho gia đình, bạn bè."
            22 -> return "Được gọi là \"con số vua\": thường đạt được mục đích dù khó khăn, có tiềm năng rất lớn."
            else -> return ""
        }
    }
    /**
     * Chi tiết số chủ đạo: {tính cách và điểm mạnh, điểm cần lưu ý, nghề nghiệp phù hợp, lời khuyên}.
     * Tổng hợp, diễn đạt lại từ dienmayxanh.com, careerviet.vn và momo.vn.
     */
    @JvmStatic fun profile(n: Int): Array<String> {
        when (n) {
            2 -> return arrayOf(
                "Người hòa giải giàu trực giác. Bạn nhạy cảm, khiêm tốn, biết lắng nghe và có lòng trắc ẩn, thường là người kết nối, giữ hòa khí cho tập thể.",
                "Dễ thiếu quyết đoán và dễ tổn thương trước lời nói của người khác.",
                "Tư vấn, giảng dạy, ngoại giao, đàm phán, công tác xã hội, trị liệu tâm lý; cũng hợp viết lách, thiết kế thời trang, diễn xuất, ca hát. Làm tốt khi có người dẫn dắt năng động.",
                "Rèn sự tự tin, dám nói ra mong muốn của mình và biết đặt ranh giới.")
            3 -> return arrayOf(
                "Người truyền cảm hứng sáng tạo: tư duy nhanh, linh hoạt, hài hước, lạc quan và giao tiếp lôi cuốn, có năng khiếu nghệ thuật.",
                "Dễ phân tán, thiếu kiên nhẫn, đôi khi hời hợt; nhanh chán với việc tỉ mỉ, lặp đi lặp lại.",
                "Diễn xuất, làm phim, hội họa, nhiếp ảnh, thiết kế, viết lách, báo chí, MC, marketing; ngoài ra có luật, giảng dạy, tư vấn, tâm lý học.",
                "Học cách tập trung và giữ kỷ luật để biến ý tưởng thành kết quả.")
            4 -> return arrayOf(
                "Người xây dựng thực tế: ổn định, chăm chỉ, có nguyên tắc, giỏi lập kế hoạch và tổ chức, giải quyết vấn đề một cách cụ thể, logic; là người đáng tin cậy.",
                "Có thể cứng nhắc, bảo thủ, quá sa vào chi tiết mà bỏ qua bức tranh toàn cảnh.",
                "Kỹ sư, kiến trúc sư, kế toán, lập trình viên, quản lý dự án, lập kế hoạch, quản lý tài chính hoặc doanh nghiệp, luật sư, giáo viên, nghề mộc.",
                "Linh hoạt hơn và cởi mở với ý tưởng mới.")
            5 -> return arrayOf(
                "Người yêu tự do: thích phiêu lưu và trải nghiệm, đa tài, sáng tạo, thích nghi nhanh và giao tiếp tốt.",
                "Thiếu cam kết, dễ chán, khó gắn bó lâu một chỗ; dễ đổi việc khi thấy bị gò bó.",
                "Du lịch, hướng dẫn viên, tổ chức sự kiện, báo chí, bán hàng, kinh doanh, tiếp thị, diễn xuất, nghệ thuật.",
                "Rèn tính kiên định và học cách giữ cam kết.")
            6 -> return arrayOf(
                "Người của gia đình: giàu yêu thương, có trách nhiệm, ấm áp, sáng tạo, yêu cái đẹp và đề cao sự công bằng.",
                "Dễ hy sinh quá mức, gánh quá nhiều việc; đôi khi bao bọc và muốn kiểm soát người thân.",
                "Giáo viên mầm non, bác sĩ, y tá, chăm sóc người cao tuổi, trị liệu tâm lý, thiết kế nội thất hoặc thời trang, kiến trúc, đầu bếp, nghệ thuật.",
                "Biết cân bằng giữa chăm lo cho người khác và cho chính mình.")
            7 -> return arrayOf(
                "Người tri thức: ham học hỏi, giỏi phân tích, quan sát tinh tường, hay chiêm nghiệm; kỷ luật, kiên nhẫn và sẵn sàng nghiên cứu sâu, quan tâm đến điều bí ẩn và tâm linh.",
                "Sống nội tâm, khó gần, đôi khi hoài nghi.",
                "Nhà khoa học, nhà nghiên cứu, phân tích dữ liệu, lập trình viên, giảng viên, phóng viên, diễn giả, trị liệu tâm lý, điêu khắc, thủ công mỹ nghệ.",
                "Học cách chia sẻ và tin tưởng người khác.")
            8 -> return arrayOf(
                "Người điều hành: tự tin, độc lập, có tham vọng, tư duy chiến lược và năng lực lãnh đạo; có tiềm năng về tài chính, kinh doanh và thành công vật chất.",
                "Khó cân bằng công việc với cuộc sống, có thể độc đoán, quá chú trọng tiền bạc và khó bộc lộ cảm xúc.",
                "Chủ doanh nghiệp, quản lý, tài chính, pháp luật, chính trị; ngoài ra có diễn xuất, nghệ thuật.",
                "Dùng quyền lực một cách nhân đạo và cân bằng công việc với cuộc sống.")
            9 -> return arrayOf(
                "Người cho đi: nhân ái, vị tha, có trách nhiệm với xã hội, hoài bão và tầm nhìn lớn.",
                "Dễ lý tưởng hóa, đôi khi lúng túng với chính vấn đề của bản thân; không hợp việc tính toán, quản lý tài chính.",
                "Giáo dục, công tác xã hội, tình nguyện, y tế nhân đạo, tâm lý học, quản lý hành chính, nghệ thuật, thiết kế, nhiếp ảnh.",
                "Học cách buông bỏ.")
            10 -> return arrayOf(
                "Người tiên phong dễ thích nghi: tự tin, quyết đoán, lạc quan, dám đối mặt thử thách, có tố chất lãnh đạo, sáng tạo và truyền cảm hứng.",
                "Có thể tự cao và thiếu kiên nhẫn với người chậm hơn mình.",
                "Quản lý, trưởng nhóm, khởi nghiệp, kinh doanh, bán hàng, thể thao, giải trí, đạo diễn, giảng dạy, thiết kế, kiến trúc, kỹ thuật.",
                "Rèn sự kiên nhẫn với người xung quanh.")
            11 -> return arrayOf(
                "Con số Master, phiên bản nâng cao của số 2: trực giác rất nhạy, thấu cảm sâu, chân thật, yêu cái đẹp, luôn dành tình cảm cho gia đình, bạn bè; có khả năng truyền cảm hứng, dẫn dắt và phán đoán tốt.",
                "Nhạy cảm quá mức nên dễ căng thẳng thần kinh.",
                "Tư vấn tâm lý, nghệ sĩ, nhạc sĩ, nhà văn, họa sĩ, diễn giả, ngoại giao, quan hệ quốc tế, PR, phiên dịch, chiến lược, kinh doanh.",
                "Chú ý giữ cân bằng cảm xúc để tránh căng thẳng.")
            22 -> return arrayOf(
                "Con số Master, được gọi là \"con số vua\": tầm nhìn lớn đi cùng sự kỷ luật, thực tế của số 4; thông minh, sáng tạo, giỏi giải quyết vấn đề, có khả năng biến ước mơ lớn thành hiện thực và thường đạt mục đích dù khó khăn.",
                "Đôi khi thiếu kiên nhẫn và khó hợp tác với người khác.",
                "Kiến trúc, xây dựng, kỹ thuật, thiết kế, quản trị, lãnh đạo doanh nghiệp, chiến lược, chính trị, giảng dạy.",
                "Học cách kiên nhẫn và hợp tác với người khác.")
            else -> return arrayOf("", "", "", "")
        }
    }
}
