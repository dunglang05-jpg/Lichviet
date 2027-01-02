package vn.lichviet.core.fortune

import kotlin.jvm.JvmField
import kotlin.jvm.JvmStatic
import kotlin.math.max
import vn.lichviet.core.LunarCalendar

/**
 * Lá số Tử Vi Đẩu Số: cục, cung Mệnh, Thân, an sao, miếu hãm, Tứ Hóa, Tuần Triệt, đại vận,
 * hạn năm, sao lưu, cách cục. Chuyển từ thư viện mã nguồn mở Nhật Nguyệt
 * (github.com/Nhat-Nguyet/nhatnguyet-lunar-ziwei-bazi-numerology, giấy phép MIT), cách an
 * mặc định theo lối phổ biến ở Việt Nam (Tử Vi Đẩu Số Tân Biên). Kiểm bằng bộ ca kiểm của
 * thư viện ấy (CC BY 4.0).
 *
 * Quy ước: vị trí 0 là Tý … 11 là Hợi; can 0 là Giáp; giờ là chỉ số chi giờ sinh.
 */
object TuVi {
    @JvmField val CAN: Array<String> = arrayOf("Giáp", "Ất", "Bính", "Đinh", "Mậu", "Kỷ", "Canh", "Tân", "Nhâm", "Quý")
    @JvmField val CHI: Array<String> = arrayOf("Tý", "Sửu", "Dần", "Mão", "Thìn", "Tỵ", "Ngọ", "Mùi", "Thân", "Dậu", "Tuất", "Hợi")

    @JvmStatic internal fun mod(a: Int, b: Int): Int { val m: Int = a % b; return (if (m < 0) m + b else m) }

    // ------------------------------------------------------------------ bảng tra
    /** Tên 12 cung, offset nghịch từ Mệnh. */
    @JvmField val TEN_CUNG: Array<String> = arrayOf("Mệnh", "Huynh Đệ", "Phu Thê", "Tử Tức", "Tài Bạch", "Tật Ách",
        "Thiên Di", "Nô Bộc", "Quan Lộc", "Điền Trạch", "Phúc Đức", "Phụ Mẫu")

    @JvmField internal val LOC_TON: IntArray = intArrayOf(2, 3, 5, 6, 5, 6, 8, 9, 11, 0)
    @JvmField internal val THIEN_KHOI: IntArray = intArrayOf(1, 0, 11, 11, 1, 0, 6, 6, 3, 3)
    @JvmField internal val TRIET: Array<IntArray> = arrayOf(intArrayOf(8, 9), intArrayOf(6, 7), intArrayOf(4, 5), intArrayOf(2, 3), intArrayOf(0, 1), intArrayOf(8, 9), intArrayOf(6, 7), intArrayOf(4, 5), intArrayOf(2, 3), intArrayOf(0, 1))
    @JvmField internal val VONG_TRUONG_SINH: Array<String> = arrayOf("Tràng Sinh", "Mộc Dục", "Quan Đới", "Lâm Quan", "Đế Vượng", "Suy",
        "Bệnh", "Tử", "Mộ", "Tuyệt", "Thai", "Dưỡng")
    @JvmField internal val VONG_THAI_TUE: Array<String> = arrayOf("Thái Tuế", "Thiếu Dương", "Tang Môn", "Thiếu Âm", "Quan Phù", "Tử Phù",
        "Tuế Phá", "Long Đức", "Bạch Hổ", "Phúc Đức", "Điếu Khách", "Trực Phù")
    @JvmField internal val VONG_BAC_SY: Array<String> = arrayOf("Bác Sỹ", "Lực Sĩ", "Thanh Long", "Tiểu Hao", "Tướng Quân", "Tấu Thư",
        "Phi Liêm", "Hỷ Thần", "Bệnh Phù", "Đại Hao", "Phục Binh", "Quan Phủ")

    /** Tứ Hóa theo can: Lộc, Quyền, Khoa, Kỵ. */
    @JvmField val TU_HOA: Array<Array<String>> = arrayOf(
        arrayOf("Liêm Trinh", "Phá Quân", "Vũ Khúc", "Thái Dương"),
        arrayOf("Thiên Cơ", "Thiên Lương", "Tử Vi", "Thái Âm"),
        arrayOf("Thiên Đồng", "Thiên Cơ", "Văn Xương", "Liêm Trinh"),
        arrayOf("Thái Âm", "Thiên Đồng", "Thiên Cơ", "Cự Môn"),
        arrayOf("Tham Lang", "Thái Âm", "Hữu Bật", "Thiên Cơ"),
        arrayOf("Vũ Khúc", "Tham Lang", "Thiên Lương", "Văn Khúc"),
        arrayOf("Thái Dương", "Vũ Khúc", "Thiên Đồng", "Thái Âm"),
        arrayOf("Cự Môn", "Thái Dương", "Văn Khúc", "Văn Xương"),
        arrayOf("Thiên Lương", "Tử Vi", "Tả Phù", "Vũ Khúc"),
        arrayOf("Phá Quân", "Cự Môn", "Thái Âm", "Tham Lang")
    )
    @JvmField val HOA: Array<String> = arrayOf("Hóa Lộc", "Hóa Quyền", "Hóa Khoa", "Hóa Kỵ")

    @JvmField val CHINH_TINH: Array<String> = arrayOf("Tử Vi", "Thiên Cơ", "Thái Dương", "Vũ Khúc", "Thiên Đồng", "Liêm Trinh",
        "Thiên Phủ", "Thái Âm", "Tham Lang", "Cự Môn", "Thiên Tướng", "Thiên Lương", "Thất Sát", "Phá Quân")
    @JvmField internal val PHU_TINH_GOC: Array<String> = arrayOf("Lộc Tồn", "Kình Dương", "Đà La", "Thiên Khôi", "Thiên Việt",
        "Tả Phù", "Hữu Bật", "Văn Xương", "Văn Khúc", "Địa Không", "Địa Kiếp", "Thiên Mã", "Đào Hoa")
    @JvmField internal val PHU_TINH_MOI: Array<String> = arrayOf("Tam Thai", "Bát Tọa", "Ân Quang", "Thiên Quý", "Thiên Quan", "Thiên Phúc",
        "Thiên Tài", "Thiên Thọ", "Thiên Khốc", "Thiên Hư", "Đẩu Quân")
    @JvmField internal val PHU_TINH_THEM: Array<String> = arrayOf("Hỏa Tinh", "Linh Tinh", "Long Trì", "Phượng Các", "Thiên Đức", "Nguyệt Đức",
        "Thiên Hình", "Thiên Diêu", "Thiên Y", "Hồng Loan", "Thiên Hỷ", "Quốc Ấn", "Đường Phù", "Thiên Giải", "Địa Giải",
        "Giải Thần", "Thai Phụ", "Phong Cáo", "Thiên Thương", "Thiên Sứ", "Thiên La", "Địa Võng", "Cô Thần", "Quả Tú",
        "Kiếp Sát", "Phá Toái", "Hoa Cái", "Lưu Hà", "Thiên Trù", "Lưu Niên Văn Tinh", "Thiên Không")
    @JvmField internal val SAT_TINH: MutableSet<String> = HashSet(listOf("Kình Dương", "Đà La", "Địa Không", "Địa Kiếp", "Hỏa Tinh", "Linh Tinh"))
    @JvmField internal val CAT_TINH: MutableSet<String> = HashSet(listOf("Tả Phù", "Hữu Bật", "Văn Xương", "Văn Khúc",
        "Thiên Khôi", "Thiên Việt", "Lộc Tồn", "Thiên Mã"))

    @JvmField internal val DIGNITY: MutableMap<String, String> = LinkedHashMap()
    @JvmField internal val DIG_LABEL: MutableMap<String, String> = LinkedHashMap()
    init {
        val d: Array<Array<String>> = arrayOf(
            arrayOf("Tử Vi", "B Đ M B V M M Đ M B V B"), arrayOf("Liêm Trinh", "V Đ V H M H V Đ V H M H"),
            arrayOf("Thiên Đồng", "V H M Đ H Đ H H M H H Đ"), arrayOf("Vũ Khúc", "V M V Đ M H V M V Đ M H"),
            arrayOf("Thái Dương", "H Đ V V V M M Đ H H H H"), arrayOf("Thiên Cơ", "Đ Đ H M M V Đ Đ V M M H"),
            arrayOf("Thiên Phủ", "M B M B V Đ M Đ M B V Đ"), arrayOf("Thái Âm", "V Đ H H H H H Đ V M M M"),
            arrayOf("Tham Lang", "H M Đ H V H H M Đ H V H"), arrayOf("Cự Môn", "V H V M H H V H Đ M H Đ"),
            arrayOf("Thiên Tướng", "V Đ M H V Đ V Đ M H V Đ"), arrayOf("Thiên Lương", "V Đ V V M H M Đ V H M H"),
            arrayOf("Thất Sát", "M Đ M H H V M Đ M H H V"), arrayOf("Phá Quân", "M V H H Đ H M V H H Đ H")
        )
        for (r in d) DIGNITY.put(r[0], r[1].replace(" ", ""))
        DIG_LABEL.put("M", "Miếu"); DIG_LABEL.put("V", "Vượng"); DIG_LABEL.put("Đ", "Đắc"); DIG_LABEL.put("B", "Bình"); DIG_LABEL.put("H", "Hãm")
    }

    /** Ký hiệu miếu hãm (M V Đ B H) của chính tinh tại vị trí; null nếu không phải chính tinh. */
    @JvmStatic internal fun dig(ten: String, pos: Int): String? {
        val s: String? = DIGNITY[ten]
        return s?.get(mod(pos, 12))?.toString()
    }

    // nạp âm 30 cặp
    @JvmField internal val NAP_AM: Array<Array<Any>> = arrayOf(
        arrayOf<Any>(0, 0, "Kim", "Hải Trung Kim"), arrayOf<Any>(2, 2, "Hỏa", "Lư Trung Hỏa"), arrayOf<Any>(4, 4, "Mộc", "Đại Lâm Mộc"), arrayOf<Any>(6, 6, "Thổ", "Lộ Bàng Thổ"),
        arrayOf<Any>(8, 8, "Kim", "Kiếm Phong Kim"), arrayOf<Any>(0, 10, "Hỏa", "Sơn Đầu Hỏa"), arrayOf<Any>(2, 0, "Thủy", "Giản Hạ Thủy"), arrayOf<Any>(4, 2, "Thổ", "Thành Đầu Thổ"),
        arrayOf<Any>(6, 4, "Kim", "Bạch Lạp Kim"), arrayOf<Any>(8, 6, "Mộc", "Dương Liễu Mộc"), arrayOf<Any>(0, 8, "Thủy", "Tuyền Trung Thủy"), arrayOf<Any>(2, 10, "Thổ", "Ốc Thượng Thổ"),
        arrayOf<Any>(4, 0, "Hỏa", "Tích Lịch Hỏa"), arrayOf<Any>(6, 2, "Mộc", "Tùng Bách Mộc"), arrayOf<Any>(8, 4, "Thủy", "Trường Lưu Thủy"), arrayOf<Any>(0, 6, "Kim", "Sa Trung Kim"),
        arrayOf<Any>(2, 8, "Hỏa", "Sơn Hạ Hỏa"), arrayOf<Any>(4, 10, "Mộc", "Bình Địa Mộc"), arrayOf<Any>(6, 0, "Thổ", "Bích Thượng Thổ"), arrayOf<Any>(8, 2, "Kim", "Kim Bạc Kim"),
        arrayOf<Any>(0, 4, "Hỏa", "Phú Đăng Hỏa"), arrayOf<Any>(2, 6, "Thủy", "Thiên Hà Thủy"), arrayOf<Any>(4, 8, "Thổ", "Đại Trạch Thổ"), arrayOf<Any>(6, 10, "Kim", "Thoa Xuyến Kim"),
        arrayOf<Any>(8, 0, "Mộc", "Tang Đố Mộc"), arrayOf<Any>(0, 2, "Thủy", "Đại Khê Thủy"), arrayOf<Any>(2, 4, "Thổ", "Sa Trung Thổ"), arrayOf<Any>(4, 6, "Hỏa", "Thiên Thượng Hỏa"),
        arrayOf<Any>(6, 8, "Mộc", "Thạch Lựu Mộc"), arrayOf<Any>(8, 10, "Thủy", "Đại Hải Thủy")
    )

    /** [hành, tên nạp âm] của can chi. */
    @JvmStatic fun napAm(can: Int, chi: Int): Array<String> {
        var can = can
        var chi = chi
        can = mod(can, 10); chi = mod(chi, 12)
        for (r in NAP_AM) {
            val c: Int = (r[0] as Int); val h: Int = (r[1] as Int)
            if ((c == can && h == chi) || (mod(c + 1, 10) == can && mod(h + 1, 12) == chi)) return arrayOf((r[2] as String), (r[3] as String))
        }
        return arrayOf("", "")
    }

    @JvmStatic internal fun cucSo(hanh: String): Int {
        when (hanh) {
            "Thủy" -> return 2
            "Mộc" -> return 3
            "Kim" -> return 4
            "Thổ" -> return 5
            "Hỏa" -> return 6
            else -> return 0
        }
    }
    @JvmStatic internal fun tenCuc(so: Int): String {
        when (so) {
            2 -> return "Thủy Nhị Cục"
            3 -> return "Mộc Tam Cục"
            4 -> return "Kim Tứ Cục"
            5 -> return "Thổ Ngũ Cục"
            else -> return "Hỏa Lục Cục"
        }
    }
    @JvmStatic internal fun trangSinh(cuc: Int): Int {
        when (cuc) {
            6 -> return 2
            4 -> return 5
            3 -> return 11
            else -> return 8
        }
    }

    // ------------------------------------------------------------------ kiểu kết quả
    class Sao internal constructor(ten: String, loai: String, nhom: String?, mieuVuong: String?, tuHoa: String?) {
        @JvmField val ten: String
        @JvmField val loai: String
        @JvmField val nhom: String?
        @JvmField val mieuVuong: String?
        @JvmField val tuHoa: String?
        init {
            this.ten = ten; this.loai = loai; this.nhom = nhom; this.mieuVuong = mieuVuong; this.tuHoa = tuHoa
        }
        fun chinh(): Boolean = "chinh-tinh" == loai
    }

    class Cung internal constructor(viTri: Int, canChi: String, tenCung: String, laThan: Boolean, tuan: Boolean, triet: Boolean) {
        @JvmField val viTri: Int
        @JvmField val chi: String
        @JvmField val canChi: String
        @JvmField val tenCung: String
        @JvmField val laThan: Boolean
        @JvmField val tuan: Boolean
        @JvmField val triet: Boolean
        @JvmField val sao: MutableList<Sao> = ArrayList()
        init {
            this.viTri = viTri; this.chi = CHI[viTri]; this.canChi = canChi; this.tenCung = tenCung
            this.laThan = laThan; this.tuan = tuan; this.triet = triet
        }
        fun chinhTinh(): List<Sao> { val o: MutableList<Sao> = ArrayList(); for (s in sao) if (s.chinh()) o.add(s); return o }
        fun co(ten: String): Boolean { for (s in sao) if (s.ten == ten) return true; return false }
    }

    /** Ô tạm, được thay ngay khi an đủ 12 cung trong [lap]. */
    private val CHUA_AN = Cung(0, "", "", false, false, false)

    class LaSo {
        @JvmField var hoTen: String = ""
        @JvmField var gioiTinh: String = ""
        @JvmField var gioSinh: String = ""
        @JvmField var canChiNam: String = ""
        @JvmField var amDuongMenh: String = ""
        @JvmField var tenCuc: String = ""
        @JvmField var banMenh: String = ""
        @JvmField var ngayDuong: Int = 0
        @JvmField var thangDuong: Int = 0
        @JvmField var namDuong: Int = 0
        @JvmField var amNgay: Int = 0
        @JvmField var amThang: Int = 0
        @JvmField var amNam: Int = 0
        @JvmField var cuc: Int = 0
        @JvmField var cungMenh: Int = 0
        @JvmField var cungThan: Int = 0
        @JvmField var gio: Int = 0
        @JvmField var amNhuan: Boolean = false
        @JvmField val cung: Array<Cung> = Array(12) { CHUA_AN }
        fun nam(): Boolean = "Nam" == gioiTinh
        fun viTriSao(ten: String): Int { for (c in cung) if (c.co(ten)) return c.viTri; return -1 }
        fun chinhTinhCua(pos: Int): String {
            val b: StringBuilder = StringBuilder()
            for (s in cung[mod(pos, 12)].sao) if (s.chinh()) { if (b.length > 0) b.append(", "); b.append(s.ten) }
            return b.toString()
        }
        internal fun saoTai(pos: Int): Set<String> { val o: MutableSet<String> = HashSet(); for (s in cung[mod(pos, 12)].sao) o.add(s.ten); return o }
        internal fun chinhTai(pos: Int): List<String> { val o: MutableList<String> = ArrayList(); for (s in cung[mod(pos, 12)].sao) if (s.chinh()) o.add(s.ten); return o }
        internal fun tamPhuongTuChinh(pos: Int): Set<String> { val o: MutableSet<String> = HashSet(); for (d in intArrayOf(0, 4, 6, 8)) o.addAll(saoTai(pos + d)); return o }
    }

    // ------------------------------------------------------------------ lập lá số
    /** Chỉ số chi giờ theo giờ đồng hồ (23h–0h59 là Tý). */
    @JvmStatic fun chiGio(hour: Int): Int = mod((hour + 1) / 2, 12)

    /**
     * Lập lá số. [gio] là chỉ số chi giờ sinh (0 Tý … 11 Hợi); ngày âm lấy theo đúng ngày dương đã nhập
     * (giờ Việt Nam UTC+7) kể cả khi sinh từ 23h.
     */
    @JvmStatic fun lap(hoTen: String, nam: Boolean, dd: Int, mm: Int, yyyy: Int, gio: Int): LaSo {
        if (gio < 0 || gio > 11) throw IllegalArgumentException("giờ sinh phải trong 0–11")
        val lu: IntArray = LunarCalendar.solarToLunar(dd, mm, yyyy)
        val ls: LaSo = LaSo()
        ls.hoTen = (if (hoTen == null) "" else hoTen); ls.gioiTinh = (if (nam) "Nam" else "Nữ")
        ls.ngayDuong = dd; ls.thangDuong = mm; ls.namDuong = yyyy
        ls.amNgay = lu[0]; ls.amThang = lu[1]; ls.amNam = lu[2]; ls.amNhuan = lu.size > 3 && lu[3] == 1
        ls.gio = gio; ls.gioSinh = CHI[gio]
        val thang: Int = ls.amThang; val ngay: Int = ls.amNgay
        val can: Int = mod(ls.amNam - 4, 10); val chi: Int = mod(ls.amNam - 4, 12)
        val amDuongCan: Int = (if (can % 2 != 0) -1 else 1)
        val adnn: Int = (if (nam) 1 else -1) * amDuongCan // +1 Dương Nam, Âm Nữ
        ls.amDuongMenh = (if (amDuongCan < 0) "Âm" else "Dương") + " " + ls.gioiTinh
        ls.canChiNam = CAN[can] + " " + CHI[chi]

        val cungThang: Int = mod(2 + thang - 1, 12)
        val menh: Int = mod(cungThang - gio, 12); val than: Int = mod(cungThang + gio, 12)
        ls.cungMenh = menh; ls.cungThan = than
        val canDan: Int = mod(2 * can + 2, 10)
        val canMenh: Int = mod(canDan + mod(menh - 2, 12), 10)
        val cuc: Int = cucSo(napAm(canMenh, menh)[0])
        ls.cuc = cuc; ls.tenCuc = tenCuc(cuc)
        ls.banMenh = napAm(can, chi)[1]

        val p: MutableMap<String, Int> = LinkedHashMap()
        // Tử Vi
        var cungDan: Int = 2; var c: Int = cuc
        while (c < ngay) { c += cuc; cungDan++ }
        var lech: Int = c - ngay
        if (lech % 2 != 0) lech = -lech
        val tuVi: Int = mod(cungDan + lech, 12)
        val buocTv: IntArray = intArrayOf(0, -1, -3, -4, -5, -8)
        val chomTv: Array<String> = arrayOf("Tử Vi", "Thiên Cơ", "Thái Dương", "Vũ Khúc", "Thiên Đồng", "Liêm Trinh")
        for (i in 0 until 6) p.put(chomTv[i], mod(tuVi + buocTv[i], 12))
        val phu: Int = mod(4 - tuVi, 12)
        val buocTp: IntArray = intArrayOf(0, 1, 2, 3, 4, 5, 6, 10)
        val chomTp: Array<String> = arrayOf("Thiên Phủ", "Thái Âm", "Tham Lang", "Cự Môn", "Thiên Tướng", "Thiên Lương", "Thất Sát", "Phá Quân")
        for (i in 0 until 8) p.put(chomTp[i], mod(phu + buocTp[i], 12))

        val loc: Int = LOC_TON[can]
        p.put("Lộc Tồn", loc); p.put("Kình Dương", mod(loc + 1, 12)); p.put("Đà La", mod(loc - 1, 12))
        val khoi: Int = THIEN_KHOI[can]
        p.put("Thiên Khôi", khoi); p.put("Thiên Việt", mod(8 - khoi, 12))
        val taPhu: Int = mod(4 + thang - 1, 12); val huuBat: Int = mod(2 - taPhu, 12)
        p.put("Tả Phù", taPhu); p.put("Hữu Bật", huuBat)
        val vanKhuc: Int = mod(4 + gio, 12); val vanXuong: Int = mod(2 - vanKhuc, 12)
        p.put("Văn Khúc", vanKhuc); p.put("Văn Xương", vanXuong)
        val kiep: Int = mod(11 + gio, 12)
        p.put("Địa Kiếp", kiep); p.put("Địa Không", mod(10 - kiep, 12))
        p.put("Thiên Mã", thienMa(chi)); p.put("Đào Hoa", daoHoa(chi))

        p.put("Tam Thai", mod(taPhu + ngay - 1, 12))
        p.put("Bát Tọa", mod(huuBat - (ngay - 1), 12))
        p.put("Ân Quang", mod(vanXuong + ngay - 1 - 1, 12))
        p.put("Thiên Quý", mod(vanKhuc - (ngay - 1) + 1, 12))
        p.put("Thiên Quan", intArrayOf(7, 4, 5, 2, 3, 9, 11, 9, 10, 6)[can])
        p.put("Thiên Phúc", intArrayOf(9, 8, 0, 11, 3, 2, 6, 5, 6, 5)[can])
        p.put("Thiên Tài", mod(menh + chi, 12))
        p.put("Thiên Thọ", mod(than + chi, 12))
        p.put("Thiên Khốc", mod(6 - chi, 12))
        p.put("Thiên Hư", mod(6 + chi, 12))
        p.put("Đẩu Quân", dauQuan(chi, thang, gio))

        // ba mươi mốt sao thêm
        val hl: IntArray = khoiHoaLinh(chi)
        val s: Int = (if (adnn < 0) -1 else 1)
        p.put("Hỏa Tinh", mod(hl[0] + s * gio, 12)); p.put("Linh Tinh", mod(hl[1] - s * gio, 12))
        p.put("Long Trì", mod(4 + chi, 12)); p.put("Phượng Các", mod(10 - chi, 12))
        p.put("Thiên Đức", mod(9 + chi, 12)); p.put("Nguyệt Đức", mod(5 + chi, 12))
        p.put("Thiên Hình", mod(9 + thang - 1, 12)); p.put("Thiên Diêu", mod(1 + thang - 1, 12)); p.put("Thiên Y", mod(1 + thang - 1, 12))
        val hongLoan: Int = mod(3 - chi, 12)
        p.put("Hồng Loan", hongLoan); p.put("Thiên Hỷ", mod(hongLoan + 6, 12))
        p.put("Quốc Ấn", mod(loc + 8, 12)); p.put("Đường Phù", mod(loc - 7, 12))
        p.put("Thiên Giải", mod(8 + thang - 1, 12)); p.put("Địa Giải", mod(7 + thang - 1, 12)); p.put("Giải Thần", mod(10 - chi, 12))
        p.put("Thai Phụ", mod(6 + gio, 12)); p.put("Phong Cáo", mod(2 + gio, 12))
        p.put("Thiên Thương", mod(menh + 5, 12)); p.put("Thiên Sứ", mod(menh + 7, 12))
        p.put("Thiên La", 4); p.put("Địa Võng", 10)
        p.put("Cô Thần", mod(2 + 3 * (mod(chi + 1, 12) / 3), 12)); p.put("Quả Tú", mod(10 + 3 * (mod(chi + 1, 12) / 3), 12))
        p.put("Kiếp Sát", intArrayOf(5, 2, 11, 8)[mod(chi, 4)])
        p.put("Phá Toái", intArrayOf(5, 1, 9)[mod(chi, 3)])
        p.put("Hoa Cái", intArrayOf(4, 1, 10, 7)[mod(chi, 4)])
        p.put("Lưu Hà", intArrayOf(9, 10, 7, 4, 5, 6, 8, 3, 11, 2)[can])
        p.put("Thiên Trù", intArrayOf(5, 6, 0, 5, 6, 8, 2, 6, 9, 10)[can])
        p.put("Lưu Niên Văn Tinh", intArrayOf(5, 6, 8, 9, 8, 9, 11, 0, 2, 3)[can])
        p.put("Thiên Không", mod(chi + 1, 12))

        val hoaOf: MutableMap<String, String> = LinkedHashMap()
        for (i in 0 until 4) hoaOf.put(TU_HOA[can][i], HOA[i])

        val triet: IntArray = TRIET[can]
        val tuanStart: Int = mod(chi - can, 12)
        val t1: Int = mod(tuanStart + 10, 12); val t2: Int = mod(tuanStart + 11, 12)
        for (i in 0 until 12) {
            val cc: String = CAN[mod(canDan + mod(i - 2, 12), 10)] + " " + CHI[i]
            ls.cung[i] = Cung(i, cc, TEN_CUNG[mod(menh - i, 12)], i == than, i == t1 || i == t2, i == triet[0] || i == triet[1])
        }
        for (n in CHINH_TINH) add(ls, p.getValue(n), n, "chinh-tinh", hoaOf)
        for (n in PHU_TINH_GOC) add(ls, p.getValue(n), n, "phu-tinh", hoaOf)
        for (n in PHU_TINH_MOI) add(ls, p.getValue(n), n, "phu-tinh", hoaOf)
        for (n in PHU_TINH_THEM) add(ls, p.getValue(n), n, "phu-tinh", hoaOf)
        val ts: Int = trangSinh(cuc)
        for (i in 0 until 12) add(ls, mod(ts + adnn * i, 12), VONG_TRUONG_SINH[i], "truong-sinh", hoaOf)
        for (i in 0 until 12) add(ls, mod(chi + i, 12), VONG_THAI_TUE[i], "thai-tue", hoaOf)
        for (i in 0 until 12) add(ls, mod(loc + adnn * i, 12), VONG_BAC_SY[i], "bac-sy", hoaOf)
        return ls
    }

    private fun add(ls: LaSo, pos: Int, ten: String, loai: String, hoaOf: Map<String, String>) {
        var nhom: String? = null
        if ("phu-tinh" == loai) nhom = (if (SAT_TINH.contains(ten)) "sat-tinh" else (if (CAT_TINH.contains(ten)) "cat-tinh" else "tap-dieu"))
        val d: String? = (if ("chinh-tinh" == loai) dig(ten, pos) else null)
        ls.cung[pos].sao.add(Sao(ten, loai, nhom, (if (d == null) null else DIG_LABEL[d]), hoaOf[ten]))
    }

    @JvmStatic internal fun thienMa(chi: Int): Int {
        when (mod(chi + 1, 4)) {
            1 -> return 2
            2 -> return 11
            3 -> return 8
            else -> return 5
        }
    }
    @JvmStatic internal fun daoHoa(chi: Int): Int {
        when (mod(chi, 4)) {
            0 -> return 9
            2 -> return 3
            else -> return (if (chi == 5 || chi == 9 || chi == 1) 6 else 0)
        }
    }
    @JvmStatic internal fun dauQuan(chi: Int, thang: Int, gio: Int): Int = mod(chi - (thang - 1) + gio, 12)
    @JvmStatic internal fun khoiHoaLinh(chi: Int): IntArray {
        when (mod(chi, 4)) {
            2 -> return intArrayOf(1, 3)
            0 -> return intArrayOf(2, 10)
            1 -> return intArrayOf(3, 10)
            else -> return intArrayOf(9, 10)
        }
    }

    // ------------------------------------------------------------------ đại vận
    class DaiVan internal constructor(thu: Int, viTri: Int, tenCung: String, tu: Int, chinhTinh: String) {
        @JvmField val thu: Int
        @JvmField val viTri: Int
        @JvmField val tuTuoi: Int
        @JvmField val denTuoi: Int
        @JvmField val chi: String
        @JvmField val tenCung: String
        @JvmField val chinhTinh: String
        init {
            this.thu = thu; this.viTri = viTri; this.chi = CHI[viTri]; this.tenCung = tenCung; this.tuTuoi = tu; this.denTuoi = tu + 9; this.chinhTinh = chinhTinh
        }
    }

    @JvmStatic fun daiVan(ls: LaSo): List<DaiVan> {
        val chieu: Int = (if (("Dương Nam" == ls.amDuongMenh) || ("Âm Nữ" == ls.amDuongMenh)) 1 else -1)
        val o: MutableList<DaiVan> = ArrayList()
        for (k in 0 until 12) {
            val pos: Int = mod(ls.cungMenh + chieu * k, 12)
            o.add(DaiVan(k + 1, pos, ls.cung[pos].tenCung, ls.cuc + k * 10, ls.chinhTinhCua(pos)))
        }
        return o
    }

    // ------------------------------------------------------------------ hạn năm
    class LuuTuHoa internal constructor(hoa: String, sao: String, viTri: Int, chiCung: String, tenCung: String) {
        @JvmField val hoa: String
        @JvmField val sao: String
        @JvmField val chiCung: String
        @JvmField val tenCung: String
        @JvmField val viTri: Int
        init {
            this.hoa = hoa; this.sao = sao; this.viTri = viTri; this.chiCung = chiCung; this.tenCung = tenCung
        }
        fun coTrenLaSo(): Boolean = viTri >= 0
    }

    class HanNam {
        @JvmField var nam: Int = 0
        @JvmField var tuoiMu: Int = 0
        @JvmField var luuNienViTri: Int = 0
        @JvmField var tieuVanViTri: Int = 0
        @JvmField var daiVanTuTuoi: Int = 0
        @JvmField var daiVanDenTuoi: Int = 0
        @JvmField var luuDauQuan: Int = 0
        @JvmField var canChiNam: String = ""
        @JvmField var luuNienTenCung: String = ""
        @JvmField var tieuVanTenCung: String = ""
        @JvmField var daiVanTenCung: String = ""
        @JvmField val luuTuHoa: MutableList<LuuTuHoa> = ArrayList()
        /** Cung của 12 tháng âm (chỉ số 0 = tháng Giêng). */
        @JvmField val thang: IntArray = IntArray(12)
    }

    @JvmStatic internal fun khoiTieuVan(chiNam: Int): Int {
        when (mod(chiNam, 4)) {
            0 -> return 10
            2 -> return 4
            1 -> return 7
            else -> return 1
        }
    }

    @JvmStatic fun hanNam(ls: LaSo, namXem: Int): HanNam {
        val h: HanNam = HanNam()
        h.nam = namXem
        h.tuoiMu = max(1, namXem - ls.amNam + 1)
        val can: Int = mod(namXem - 4, 10); val chi: Int = mod(namXem - 4, 12)
        val chiSinh: Int = mod(ls.amNam - 4, 12)
        val tv: Int = mod(khoiTieuVan(chiSinh) + (if (ls.nam()) 1 else -1) * (h.tuoiMu - 1), 12)
        h.daiVanTenCung = ""
        for (d in daiVan(ls)) if (h.tuoiMu >= d.tuTuoi && h.tuoiMu <= d.denTuoi) {
            h.daiVanTuTuoi = d.tuTuoi; h.daiVanDenTuoi = d.denTuoi; h.daiVanTenCung = d.tenCung; break
        }
        for (i in 0 until 4) {
            val sao: String = TU_HOA[can][i]
            val pos: Int = ls.viTriSao(sao)
            h.luuTuHoa.add(LuuTuHoa(HOA[i], sao, pos, (if (pos >= 0) CHI[pos] else ""), (if (pos >= 0) ls.cung[pos].tenCung else "")))
        }
        h.canChiNam = CAN[can] + " " + CHI[chi]
        h.luuNienViTri = chi; h.luuNienTenCung = ls.cung[chi].tenCung
        h.tieuVanViTri = tv; h.tieuVanTenCung = ls.cung[tv].tenCung
        h.luuDauQuan = dauQuan(chi, ls.amThang, ls.gio)
        for (t in 1..12) h.thang[t - 1] = mod(h.luuDauQuan + t - 1, 12)
        return h
    }

    // ------------------------------------------------------------------ sao lưu
    class SaoLuu internal constructor(ma: String, ten: String, theoCan: Boolean, viTri: Int, tenCung: String, a: String, b: String, c: String) {
        @JvmField val ma: String
        @JvmField val ten: String
        @JvmField val chi: String
        @JvmField val tenCung: String
        @JvmField val voiLuuNien: String
        @JvmField val voiTieuVan: String
        @JvmField val voiDaiVan: String
        @JvmField val theoCan: Boolean
        @JvmField val viTri: Int
        init {
            this.ma = ma; this.ten = ten; this.theoCan = theoCan; this.viTri = viTri; this.chi = CHI[viTri]; this.tenCung = tenCung
            voiLuuNien = a; voiTieuVan = b; voiDaiVan = c
        }
    }

    @JvmStatic internal fun quanHe(a: Int, b: Int): String {
        when (mod(a - b, 12)) {
            0 -> return "dong-cung"
            6 -> return "xung-chieu"
            4, 8 -> return "tam-hop"
            else -> return ""
        }
    }

    @JvmStatic fun saoLuu(ls: LaSo, namXem: Int): List<SaoLuu> {
        val can: Int = mod(namXem - 4, 10); val chi: Int = mod(namXem - 4, 12)
        val loc: Int = LOC_TON[can]
        val h: HanNam = hanNam(ls, namXem)
        var dv: Int = -1
        for (d in daiVan(ls)) if (h.tuoiMu >= d.tuTuoi && h.tuoiMu <= d.denTuoi) { dv = d.viTri; break }
        val t: Array<Array<Any>> = arrayOf(
            arrayOf<Any>("luu-thai-tue", "Lưu Thái Tuế", false, chi),
            arrayOf<Any>("luu-loc-ton", "Lưu Lộc Tồn", true, loc),
            arrayOf<Any>("luu-kinh-duong", "Lưu Kình Dương", true, mod(loc + 1, 12)),
            arrayOf<Any>("luu-da-la", "Lưu Đà La", true, mod(loc - 1, 12)),
            arrayOf<Any>("luu-thien-ma", "Lưu Thiên Mã", false, thienMa(chi))
        )
        val o: MutableList<SaoLuu> = ArrayList()
        for (r in t) {
            val p: Int = (r[3] as Int)
            o.add(SaoLuu((r[0] as String), (r[1] as String), (r[2] as Boolean), p, ls.cung[p].tenCung,
                quanHe(p, h.luuNienViTri), quanHe(p, h.tieuVanViTri), (if (dv >= 0) quanHe(p, dv) else "")))
        }
        return o
    }

    // ------------------------------------------------------------------ cách cục
    class CachCuc internal constructor(ten: String, tenHan: String, dieuKien: String, moTa: String) {
        @JvmField val ten: String
        @JvmField val dieuKien: String
        @JvmField val moTa: String
        @JvmField var tenHan: String = ""
        @JvmField var tenCung: String = ""
        @JvmField var chiCung: String = ""
        @JvmField var nhom: String? = null
        @JvmField var chuVan: String? = null
        @JvmField var viTri: Int = -1
        @JvmField var coDiBan: Boolean = false
        init { this.ten = ten; this.tenHan = tenHan; this.dieuKien = dieuKien; this.moTa = moTa }
    }

    private val BO: Array<Array<String>> = arrayOf(
        arrayOf("Sát Phá Lang", "殺破狼", "Bộ ba sao biến động. Ba sao luôn cách nhau đúng bốn cung nên khi một sao toạ Mệnh thì hai sao kia luôn nằm trong tam phương."),
        arrayOf("Cơ Nguyệt Đồng Lương", "機月同梁", "Bộ sao ôn hoà, sách thường gắn với nếp làm việc có quy củ và ổn định."),
        arrayOf("Tử Phủ Vũ Tướng", "紫府武相", "Bộ sao chủ về tổ chức và quản trị theo cách gọi của sách. Lá số xếp cả Liêm Trinh, Thái Dương và Cự Môn vào nhóm này để mỗi sao toạ Mệnh thuộc đúng một bộ; Tân Biên xếp Liêm Trinh vào bộ Sát Phá Liêm Tham và tách Cự Môn, Thái Dương thành bộ Cự Nhật.")
    )
    private val BO_SAO: Array<Array<String>> = arrayOf(
        arrayOf("Thất Sát", "Phá Quân", "Tham Lang"),
        arrayOf("Thiên Cơ", "Thái Âm", "Thiên Đồng", "Thiên Lương"),
        arrayOf("Tử Vi", "Thiên Phủ", "Vũ Khúc", "Thiên Tướng", "Liêm Trinh", "Thái Dương", "Cự Môn")
    )

    private fun coDu(tap: Set<String>, vararg can: String): Boolean { for (c in can) if (!tap.contains(c)) return false; return true }

    @JvmStatic fun cachCuc(ls: LaSo): List<CachCuc> {
        val out: MutableList<CachCuc> = ArrayList()
        val menh: Int = ls.cungMenh
        val tenMenh: String = ls.cung[menh].tenCung; val chiMenh: String = CHI[menh]
        val taiMenh: Set<String> = ls.saoTai(menh); val hoiMenh: Set<String> = ls.tamPhuongTuChinh(menh)
        val them = { cc: CachCuc -> cc.viTri = menh; cc.tenCung = tenMenh; cc.chiCung = chiMenh; out.add(cc) }

        var nguon: Int = menh; var giaiTiep: Boolean = false
        if (ls.chinhTai(menh).isEmpty()) { nguon = menh + 6; giaiTiep = true }
        val taiNguon: MutableSet<String> = HashSet(ls.chinhTai(nguon))
        tim@ for (b in 0 until 3) for (sName in BO_SAO[b]) {
            if (!taiNguon.contains(sName)) continue
            val dk: String = (if (giaiTiep) "Cung Mệnh vô chính diệu, lấy theo " + sName + " ở cung xung chiếu" else "Sao " + sName + " toạ thủ tại cung Mệnh")
            them(CachCuc(BO[b][0], BO[b][1], dk, BO[b][2]))
            break@tim
        }
        if (coDu(taiMenh, "Tử Vi", "Thiên Phủ")) them(CachCuc("Tử Phủ đồng cung", "紫府同宮",
            "Tử Vi và Thiên Phủ cùng toạ thủ tại cung Mệnh (chỉ xảy ra ở Dần hoặc Thân)", "Hai sao đứng đầu hai chùm chính tinh cùng nằm một cung."))

        val pn: Int = ls.viTriSao("Thái Dương"); val pg: Int = ls.viTriSao("Thái Âm")
        val sn: Boolean = pn >= 0 && !("H" == dig("Thái Dương", pn)); val sg: Boolean = pg >= 0 && !("H" == dig("Thái Âm", pg))
        if (sn && sg) {
            val pos: IntArray = intArrayOf(menh, menh + 4); val ten: Array<String> = arrayOf("Mệnh", "Quan Lộc")
            for (k in 0 until 2) {
                val pp: Int = mod(pos[k], 12); var dk: String
                if (pp == 1 && pn == 5 && pg == 9) dk = "Cung " + ten[k] + " an tại Sửu, Thái Dương ở Tỵ và Thái Âm ở Dậu hợp chiếu, cả hai đều sáng"
                else if (pp == 7 && pn == 3 && pg == 11) dk = "Cung " + ten[k] + " an tại Mùi, Thái Dương ở Mão và Thái Âm ở Hợi hợp chiếu, cả hai đều sáng"
                else continue
                val cc: CachCuc = CachCuc("Nhật Nguyệt tịnh minh", "日月並明", dk, "Hai sao mặt trời và mặt trăng cùng ở chỗ sáng và cùng chiếu về một cung.")
                cc.coDiBan = true; cc.viTri = pp; cc.tenCung = ls.cung[pp].tenCung; cc.chiCung = CHI[pp]
                out.add(cc)
                break
            }
        }
        if (ls.chinhTai(menh).isEmpty()) them(CachCuc("Mệnh vô chính diệu", "命無正曜",
            "Cung Mệnh không có chính tinh nào toạ thủ", "Luận theo sao ở cung xung chiếu, lối gọi trong sách là tá tinh an cung."))
        val truoc: Set<String> = ls.saoTai(menh - 1); val sau: Set<String> = ls.saoTai(menh + 1)
        if ((truoc.contains("Văn Xương") && sau.contains("Văn Khúc")) || (truoc.contains("Văn Khúc") && sau.contains("Văn Xương"))) {
            them(CachCuc("Xương Khúc giáp Mệnh", "昌曲夾命", "Văn Xương và Văn Khúc ở hai cung kề hai bên cung Mệnh",
                "Cặp sao văn chương kẹp cung Mệnh, sách gắn với học vấn và thi cử."))
        }
        if (coDu(hoiMenh, "Văn Xương", "Văn Khúc")) {
            val cc: CachCuc = CachCuc("Xương Khúc đồng hội", "昌曲同會", "Văn Xương và Văn Khúc cùng hội về tam phương tứ chính của cung Mệnh",
                "Cặp sao văn chương, sách gắn với học vấn và thi cử.")
            cc.coDiBan = true; them(cc)
        }
        if (coDu(hoiMenh, "Tả Phù", "Hữu Bật")) them(CachCuc("Tả Hữu đồng hội", "左右同會",
            "Tả Phù và Hữu Bật cùng hội về tam phương tứ chính của cung Mệnh", "Cặp sao phụ trợ, sách gắn với việc được người khác giúp đỡ."))
        if (coDu(hoiMenh, "Địa Không", "Địa Kiếp")) them(CachCuc("Không Kiếp đồng hội", "空劫同會",
            "Địa Không và Địa Kiếp cùng hội về tam phương tứ chính của cung Mệnh",
            "Cặp sao hao tán. Sách xem đây là cách cục cần lưu ý chứ không phải điềm dữ tất định."))
        out.addAll(toanThu(ls))
        return out
    }

    // --- Tử Vi Đẩu Số toàn thư: định phú, định quý, định bần tiện
    const val DINH_PHU: String = "dinh-phu"
    const val DINH_QUY: String = "dinh-quy"
    const val DINH_BAN_TIEN: String = "dinh-ban-tien"
    private fun moTaNhom(n: String): String {
        when (n) {
            DINH_PHU -> return "Tử Vi Đẩu Số toàn thư xếp cách này vào bảng định phú cục, nhóm cách sách gắn với của cải."
            DINH_QUY -> return "Tử Vi Đẩu Số toàn thư xếp cách này vào bảng định quý cục, nhóm cách sách gắn với địa vị và danh tiếng."
            else -> return "Tử Vi Đẩu Số toàn thư xếp cách này vào bảng định bần tiện cục, nhóm cách sách gắn với thiếu thốn, vất vả. Đó là quy tắc của một sách cổ, không phải điều tất định."
        }
    }
    private val CAT_TOAN_THU: Array<String> = arrayOf("Tả Phù", "Hữu Bật", "Văn Xương", "Văn Khúc", "Thiên Khôi", "Thiên Việt", "Lộc Tồn")
    private val SAT_DIA: MutableMap<String, String> = LinkedHashMap()
    init {
        SAT_DIA.put("Kình Dương", "HM.HM.HM.HM.")
        SAT_DIA.put("Đà La", ".MH.MH.MH.MH")
        SAT_DIA.put("Hỏa Tinh", "HĐMLHĐMLHĐML")
        SAT_DIA.put("Linh Tinh", "HĐMLHĐMLHĐML")
    }
    private fun satDia(ten: String, pos: Int): Char = SAT_DIA.getValue(ten)[mod(pos, 12)]

    private fun coHoa(ls: LaSo, pos: Int, hoa: String): Boolean { for (s in ls.cung[mod(pos, 12)].sao) if (hoa == s.tuHoa) return true; return false }
    private fun khongVong(ls: LaSo, pos: Int): Boolean { val c: Cung = ls.cung[mod(pos, 12)]; return c.tuan || c.triet }
    private fun coCat(ls: LaSo, pos: Int): Boolean {
        val t: Set<String> = ls.saoTai(pos)
        for (s in CAT_TOAN_THU) if (t.contains(s)) return true
        return coHoa(ls, pos, "Hóa Lộc") || coHoa(ls, pos, "Hóa Quyền") || coHoa(ls, pos, "Hóa Khoa")
    }
    private fun coLoc(ls: LaSo, pos: Int): Boolean = ls.saoTai(pos).contains("Lộc Tồn") || coHoa(ls, pos, "Hóa Lộc")
    private fun giap(ls: LaSo, pos: Int, a: String, b: String): Boolean {
        val t: Set<String> = ls.saoTai(pos - 1); val s: Set<String> = ls.saoTai(pos + 1)
        return (t.contains(a) && s.contains(b)) || (t.contains(b) && s.contains(a))
    }
    private fun sangMV(ten: String, pos: Int): Boolean { val d: String? = dig(ten, pos); return ("M" == d) || ("V" == d) }
    private fun tamPhuongCo(ls: LaSo, pos: Int, ten: String): Boolean = ls.tamPhuongTuChinh(pos).contains(ten)
    private fun tamPhuongCoHoa(ls: LaSo, pos: Int, hoa: String): Boolean { for (d in intArrayOf(0, 4, 6, 8)) if (coHoa(ls, pos + d, hoa)) return true; return false }

    private fun toanThu(ls: LaSo): List<CachCuc> {
        val out: MutableList<CachCuc> = ArrayList()
        val menh: Int = ls.cungMenh; val pM: Int = mod(menh, 12)
        fun them(nhom: String, ten: String, han: String, chuVan: String, pos: Int, diBan: Boolean, dk: String) {
            val c: CachCuc = CachCuc(ten, han, dk, moTaNhom(nhom))
            c.nhom = nhom; if (!chuVan.isEmpty()) c.chuVan = chuVan; if (diBan) c.coDiBan = true
            val p: Int = mod(pos, 12); c.viTri = p; c.tenCung = ls.cung[p].tenCung; c.chiCung = CHI[p]
            out.add(c)
        }
        val tai: Set<String> = ls.saoTai(menh)
        val pThan: Int = mod(ls.cungThan, 12)
        val tmPos: IntArray = (if (pThan != pM) intArrayOf(pM, pThan) else intArrayOf(pM))
        val tmTen: Array<String> = arrayOf("Mệnh", "Thân")
        val pTB: Int = mod(menh - 4, 12); val pQL: Int = mod(menh - 8, 12); val pDT: Int = mod(menh - 9, 12)

        val mtb: IntArray = intArrayOf(pM, pTB); val mtbTen: Array<String> = arrayOf("Mệnh", "Tài Bạch")
        for (k in 0 until 2) {
            val p: Int = mtb[k]
            if (ls.saoTai(p).contains("Vũ Khúc") && giap(ls, p, "Thái Dương", "Thái Âm")) {
                them(DINH_PHU, "Nhật Nguyệt giáp Tài", "日月夾財", "武守命日月来夹是也，财帛宫亦然。", p, false,
                    "Vũ Khúc toạ thủ cung " + mtbTen[k] + ", Thái Dương và Thái Âm ở hai cung kề hai bên")
            }
        }
        if (tai.contains("Thiên Mã")) {
            val tr: Int = menh - 1; val sa: Int = menh + 1
            if ((ls.saoTai(tr).contains("Vũ Khúc") && coLoc(ls, sa)) || (ls.saoTai(sa).contains("Vũ Khúc") && coLoc(ls, tr))) {
                them(DINH_PHU, "Tài Lộc giáp Mã", "財祿夾馬", "马守命武禄来夹是也，逢生旺尤妙。", menh, true,
                    "Thiên Mã toạ thủ cung Mệnh, Vũ Khúc và sao Lộc (Lộc Tồn hay sao mang Hóa Lộc) ở hai cung kề hai bên")
            }
        }
        if (coDu(ls.saoTai(pDT), "Thái Dương", "Thái Âm")) {
            them(DINH_PHU, "Nhật Nguyệt chiếu bích", "日月照璧", "日月临田宅宫是也，喜居墓库。", pDT, false,
                "Thái Dương và Thái Âm cùng ở cung Điền Trạch (chỉ xảy ra ở Sửu hoặc Mùi)")
        }
        if (pM == 6) {
            val ct: List<String> = ls.chinhTai(menh)
            if (ct.size == 1 && (ct[0] == "Thái Dương")) {
                them(DINH_PHU, "Kim xán quang huy", "金燦光輝", "太阳单守，命在午宫是也。", menh, false,
                    "Cung Mệnh an tại Ngọ, Thái Dương là chính tinh duy nhất toạ thủ")
            }
        }

        if (giap(ls, menh, "Thái Dương", "Thái Âm") && !khongVong(ls, menh) && coCat(ls, menh)) {
            them(DINH_QUY, "Nhật Nguyệt giáp Mệnh", "日月夾命", "不坐空亡遇逢本宫有吉星是也。", menh, true,
                "Thái Dương và Thái Âm ở hai cung kề hai bên cung Mệnh; cung Mệnh không có Tuần, Triệt và có cát tinh (lục cát tinh, Lộc Tồn hay sao mang Hóa Lộc, Quyền, Khoa)")
        }
        if (ls.viTriSao("Thái Dương") == 3) {
            val mq: IntArray = intArrayOf(pM, pQL); val mqTen: Array<String> = arrayOf("Mệnh", "Quan Lộc")
            for (k in 0 until 2) if (mq[k] == 3) {
                them(DINH_QUY, "Nhật xuất Phù Tang", "日出扶桑", "日在卯守命是也，守官禄宫亦然。", 3, false,
                    "Thái Dương ở Mão, toạ thủ cung " + mqTen[k])
            }
        }
        if (pM == 11 && tai.contains("Thái Âm")) {
            them(DINH_QUY, "Nguyệt lạc Hợi cung", "月落亥宮", "月在亥守命是也，又名月朗天门。", menh, false, "Thái Âm toạ thủ cung Mệnh an tại Hợi")
        }
        if (pDT == 0 && ls.saoTai(pDT).contains("Thái Âm")) {
            them(DINH_QUY, "Nguyệt sinh thương hải", "月生滄海", "月在子宫守田宅是也。", pDT, false, "Thái Âm ở Tý, toạ thủ cung Điền Trạch")
        }
        if (tai.contains("Tử Vi")) {
            var ta: Boolean = false; var huu: Boolean = false
            for (d in intArrayOf(4, 6, 8)) { val t: Set<String> = ls.saoTai(menh + d); ta = ta or (t.contains("Tả Phù")); huu = huu or (t.contains("Hữu Bật")) }
            if ((ta && huu) || giap(ls, menh, "Tả Phù", "Hữu Bật")) {
                them(DINH_QUY, "Phụ Bật củng chủ", "輔弼拱主", "紫微守命二星来拱是也，夹之亦然。", menh, true,
                    "Tử Vi toạ thủ cung Mệnh; Tả Phù và Hữu Bật cùng chiếu từ tam phương tứ chính, hoặc ở hai cung kề hai bên")
            }
        }
        if (coDu(tai, "Tử Vi", "Tả Phù", "Hữu Bật")) {
            them(DINH_QUY, "Quân thần khánh hội", "君臣慶會", "紫微左右同守命是也，更会相武阴妙上。", menh, false, "Tử Vi, Tả Phù và Hữu Bật cùng toạ thủ cung Mệnh")
        }
        val doi: Set<String> = ls.saoTai(menh + 6)
        if ((tai.contains("Thiên Khôi") && doi.contains("Thiên Việt")) || (tai.contains("Thiên Việt") && doi.contains("Thiên Khôi"))) {
            them(DINH_QUY, "Toạ quý hướng quý", "坐貴向貴", "谓魁钺在命迭相坐拱是也。", menh, true,
                "Một trong hai sao Thiên Khôi, Thiên Việt toạ thủ cung Mệnh, sao kia ở cung xung chiếu")
        }
        if (tai.contains("Thất Sát") && (pM == 0 || pM == 2 || pM == 6 || pM == 8)) {
            them(DINH_QUY, "Thất Sát triều Đẩu", "七殺朝斗", "七杀寅申子午一生爵禄荣昌 为七杀朝斗格。", menh, false,
                "Thất Sát toạ thủ cung Mệnh an tại Dần, Thân, Tý hoặc Ngọ")
        }
        if (pM == 1 && coDu(ls.saoTai(7), "Thái Dương", "Thái Âm")) {
            them(DINH_QUY, "Nhật Nguyệt đồng lâm", "日月同臨", "日月同未命安丑侯伯之材", menh, true,
                "Cung Mệnh an tại Sửu, Thái Dương và Thái Âm cùng ở Mùi chiếu sang")
        }
        for (k in 0 until tmPos.size) if (coDu(ls.saoTai(tmPos[k]), "Thiên Hình", "Liêm Trinh")) {
            them(DINH_QUY, "Hình Tù giáp Ấn", "刑囚夾印", "天刑廉贞同临身命主武勇之人。", tmPos[k], true,
                "Thiên Hình và Liêm Trinh cùng toạ thủ cung " + tmTen[k])
            break
        }
        if (tamPhuongCoHoa(ls, menh, "Hóa Khoa") && tamPhuongCoHoa(ls, menh, "Hóa Quyền") && tamPhuongCoHoa(ls, menh, "Hóa Lộc")) {
            them(DINH_QUY, "Khoa Quyền Lộc củng", "科權祿拱", "又得三方四正科权禄拱", menh, true,
                "Hóa Khoa, Hóa Quyền và Hóa Lộc đều ở cung Mệnh hay tam phương tứ chính của nó")
        }
        if (tai.contains("Tham Lang") && tai.contains("Hỏa Tinh") && sangMV("Tham Lang", pM)) {
            val d: Char = satDia("Hỏa Tinh", pM)
            if (d == 'M' || d == 'V') {
                them(DINH_QUY, "Tham Hỏa tương phùng", "貪火相逢", "谓二星守命同居庙旺是也。", menh, true,
                    "Tham Lang và Hỏa Tinh cùng toạ thủ cung Mệnh, cả hai miếu hay vượng: Tham Lang theo bảng miếu hãm của lá số, Hỏa Tinh theo bảng mười hai cung của Toàn thư (miếu ở Dần, Ngọ, Tuất)")
            }
        }
        if (pM == 3 && tai.contains("Vũ Khúc")) {
            them(DINH_QUY, "Vũ Khúc thủ viên", "武曲守垣", "武守命卯宫是也，余不是。", menh, false, "Vũ Khúc toạ thủ cung Mệnh an tại Mão")
        }
        if (pM == 2 || pM == 8) {
            val phu: Int = ls.viTriSao("Thiên Phủ"); val tuong: Int = ls.viTriSao("Thiên Tướng")
            if ((phu == pTB && tuong == pQL) || (phu == pQL && tuong == pTB)) {
                them(DINH_QUY, "Phủ Tướng triều viên", "府相朝垣", "命寅申，府相在财帛宫，禄官朝者，上格别宫次之。", menh, true,
                    "Cung Mệnh an tại Dần hoặc Thân; Thiên Phủ và Thiên Tướng chia nhau ở cung Tài Bạch và cung Quan Lộc")
            }
        }
        if (coHoa(ls, menh, "Hóa Quyền") && coHoa(ls, menh, "Hóa Lộc")) {
            var sang: Boolean = true
            for (s in ls.cung[pM].sao) if ((("Hóa Quyền" == s.tuHoa) || ("Hóa Lộc" == s.tuHoa)) && !sangMV(s.ten, pM)) sang = false
            if (sang) them(DINH_QUY, "Quyền Lộc sinh phùng", "權祿生逢", "二星守命庙旺是也，陷不是。", menh, false,
                "Hai sao mang Hóa Quyền và Hóa Lộc cùng toạ thủ cung Mệnh, cả hai ở mức miếu hay vượng")
        }
        if (tai.contains("Kình Dương") && (pM == 1 || pM == 4 || pM == 7 || pM == 10) && coCat(ls, menh)) {
            them(DINH_QUY, "Dương Nhận nhập miếu", "羊刃入廟", "辰戌丑未守命遇吉是也。", menh, true,
                "Kình Dương toạ thủ cung Mệnh an tại Thìn, Tuất, Sửu hoặc Mùi, cung Mệnh có cát tinh (lục cát tinh, Lộc Tồn hay sao mang Hóa Lộc, Quyền, Khoa)")
        }
        if (pM == 3 && coDu(tai, "Cự Môn", "Thiên Cơ") && !ls.canChiNam.startsWith("Giáp")) {
            them(DINH_QUY, "Cự Cơ cư Mão", "巨機居卯", "巨机居卯乙辛己丙至公卿 不贵即富，甲人平常何也，因甲禄到寅卯宫有擎羊破格耳。", menh, false,
                "Cự Môn và Thiên Cơ cùng toạ thủ cung Mệnh an tại Mão; người sinh năm can Giáp không tính vì sách ghi Kình Dương ở Mão phá cách")
        }

        if (tai.contains("Liêm Trinh") && khongVong(ls, menh)) {
            them(DINH_BAN_TIEN, "Sinh bất phùng thời", "生不逢時", "命坐空亡逢廉贞是也。", menh, true, "Liêm Trinh toạ thủ cung Mệnh, cung Mệnh có Tuần hoặc Triệt")
        }
        if (coLoc(ls, menh) && khongVong(ls, menh) && tamPhuongCo(ls, menh, "Địa Không") && tamPhuongCo(ls, menh, "Địa Kiếp")) {
            them(DINH_BAN_TIEN, "Lộc phùng lưỡng sát", "祿逢兩殺", "禄坐空亡又逢空劫杀星是也。", menh, true,
                "Sao Lộc (Lộc Tồn hay sao mang Hóa Lộc) ở cung Mệnh có Tuần hoặc Triệt, Địa Không và Địa Kiếp cùng ở tam phương tứ chính")
        }
        if (tai.contains("Thiên Mã") && khongVong(ls, menh)) {
            them(DINH_BAN_TIEN, "Mã lạc không vong", "馬落空亡", "马既落亡虽禄冲会无用主奔波。", menh, true, "Thiên Mã toạ thủ cung Mệnh, cung Mệnh có Tuần hoặc Triệt")
        }
        if (tai.contains("Phá Quân") && ("H" == dig("Phá Quân", pM))) {
            them(DINH_BAN_TIEN, "Nhất sinh cô bần", "一生孤貧", "谓破守命星陷地是也。", menh, true, "Phá Quân toạ thủ cung Mệnh ở vị trí hãm theo bảng miếu hãm của lá số")
        }
        val tuSat: Array<String> = arrayOf("Kình Dương", "Đà La", "Hỏa Tinh", "Linh Tinh")
        for (k in 0 until tmPos.size) {
            val tg: Set<String> = ls.saoTai(tmPos[k])
            val vi: MutableList<String> = ArrayList()
            for (t in tuSat) if (tg.contains(t) && satDia(t, tmPos[k]) == 'H') vi.add(t)
            if (vi.isEmpty()) continue
            val ds: String = (if (vi.size == 1) vi[0] else vi.subList(0, vi.size - 1).joinToString(", ") + " và " + vi[vi.size - 1])
            them(DINH_BAN_TIEN, "Quân tử tại dã", "君子在野", "谓四杀守身命而言临陷地是也。", tmPos[k], true,
                ds + " " + (if (vi.size > 1) "cùng toạ thủ" else "toạ thủ") + " cung " + tmTen[k] + ", ở bậc hãm theo bảng mười hai cung của Toàn thư (tứ sát là Kình Dương, Đà La, Hỏa Tinh, Linh Tinh)")
        }
        if (tai.contains("Lộc Tồn") && coHoa(ls, menh, "Hóa Lộc") && tamPhuongCo(ls, menh, "Địa Không") && tamPhuongCo(ls, menh, "Địa Kiếp")) {
            them(DINH_BAN_TIEN, "Lưỡng trùng Hoa Cái", "兩重華蓋", "谓禄存化禄坐命遇空劫是也。", menh, true,
                "Lộc Tồn và sao mang Hóa Lộc cùng toạ thủ cung Mệnh, Địa Không và Địa Kiếp cùng ở tam phương tứ chính")
        }
        return out
    }
}
