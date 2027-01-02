package vn.lichviet.core.fortune

import kotlin.jvm.JvmField
import kotlin.jvm.JvmStatic

/** Màu theo ngũ hành bản mệnh (quy luật tương sinh – tương khắc; nguồn: Sources.NGU_HANH). */
object MenhInfo {
    @JvmField internal val MAU_HANH: Array<String> = arrayOf("trắng, xám, ghi, bạc", "đen, xanh nước biển", "xanh lá", "đỏ, hồng, cam, tím", "vàng, nâu đất")

    @JvmStatic internal fun idx(h: String): Int = HopTuoi.hanh(h)

    /** Màu bản mệnh và màu của hành sinh ra mệnh. */
    @JvmStatic fun mauHop(h: String): String {
        val i: Int = idx(h)
        return "Bản mệnh: " + MAU_HANH[i] + ". Tương sinh (" + HopTuoi.HANH[(i - 1).mod(5)] + " sinh " + h + "): " +
              MAU_HANH[(i - 1).mod(5)]
    }

    /** Màu của hành khắc mệnh. */
    @JvmStatic fun mauKy(h: String): String {
        val i: Int = idx(h)
        val khac: String = HopTuoi.HANH[(i - 2).mod(5)]
        return MAU_HANH[(i - 2).mod(5)] + " (" + khac + " khắc " + h + ")"
    }
}
