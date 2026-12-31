package vn.lichviet.core.fortune

import kotlin.jvm.JvmField
import vn.lichviet.core.Almanac
import vn.lichviet.core.DayInfo

/** Vận hạn trong một năm âm lịch: liệt kê sao, hạn, tam tai, kim lâu, hoang ốc và quan hệ tuổi – năm. Không chấm điểm. */
class VanHan(p: Person, lunarYear: Int) {
    @JvmField val year: Int
    @JvmField val tuoiMu: Int
    @JvmField val sao: Int
    @JvmField val han: Int
    @JvmField val hoangOc: Int
    @JvmField val yearCanChi: String
    @JvmField val napAmNam: String
    @JvmField val kimLau: String?
    @JvmField val tamTai: Boolean
    @JvmField val tot: MutableList<String> = ArrayList()
    @JvmField val xau: MutableList<String> = ArrayList()
    @JvmField val khac: MutableList<String> = ArrayList()

    init {
        year = lunarYear
        tuoiMu = p.tuoiMu(lunarYear)
        val can: Int = (lunarYear + 6).mod(10); val chi: Int = (lunarYear + 8).mod(12)
        yearCanChi = DayInfo.CAN[can] + " " + DayInfo.CHI[chi]
        napAmNam = Almanac.napAm(can, chi)
        sao = SaoHan.sao(tuoiMu, p.male)
        val sn: String = "Sao " + SaoHan.SAO[sao]
        if (SaoHan.SAO_TOT[sao] == 2) tot.add(sn + " (sao tốt)")
        else if (SaoHan.SAO_TOT[sao] == 1) khac.add(sn + " (sao trung)")
        else xau.add(sn + " (sao xấu)")
        han = SaoHan.han(tuoiMu, p.male)
        xau.add("Hạn " + SaoHan.HAN[han])
        tamTai = SaoHan.isTamTai(p.chi, chi)
        if (tamTai) xau.add("Phạm Tam tai (năm " + DayInfo.CHI[chi] + ")")
        kimLau = SaoHan.kimLau(tuoiMu)
        if (kimLau != null) xau.add("Phạm " + kimLau)
        hoangOc = SaoHan.hoangOc(tuoiMu)
        if (SaoHan.hoangOcXau(hoangOc)) xau.add("Hoang ốc: " + SaoHan.HOANG_OC[hoangOc])
        else tot.add("Hoang ốc: " + SaoHan.HOANG_OC[hoangOc])
        if (p.chi == chi) khac.add("Năm tuổi (trùng chi " + DayInfo.CHI[chi] + ")")
        else if (HopTuoi.lucXung(p.chi, chi)) xau.add("Tuổi " + DayInfo.CHI[p.chi] + " lục xung năm " + DayInfo.CHI[chi])
        else if (HopTuoi.tamHop(p.chi, chi)) tot.add("Tuổi " + DayInfo.CHI[p.chi] + " tam hợp năm " + DayInfo.CHI[chi])
        else if (HopTuoi.lucHop(p.chi, chi)) tot.add("Tuổi " + DayInfo.CHI[p.chi] + " lục hợp năm " + DayInfo.CHI[chi])
        val mh: Int = HopTuoi.quanHeHanh(p.menh(), Almanac.hanhNapAm(can, chi))
        if (mh == 2) tot.add("Mệnh " + p.menh() + " tương sinh với hành năm (" + napAmNam + ")")
        else if (mh == -2) xau.add("Mệnh " + p.menh() + " tương khắc với hành năm (" + napAmNam + ")")
    }
}
