package com.example.data.model

import org.json.JSONArray
import org.json.JSONObject

data class CcmData(
    var totalHeat: Int = 0,
    var totalPcs: Int = 0,
    var weight: Double = 0.0,
    var hc: Int = 0 // CCM2 only
)

data class WrmData(
    var totalHeat: Int = 0,
    var totalPcs: Int = 0,
    var sl_11_5: Int = 0,
    var sl_9_5: Int = 0,
    var sl_6_5: Int = 0
)

data class BrmData(
    var totalHeat: Int = 0,
    var totalPcs: Int = 0,
    var sl_11_5: Int = 0,
    var sl_9_5: Int = 0,
    var sl_6_5: Int = 0,
    var nonMono: Int = 0
)

data class DispatchDetails(
    var vehicles: Int = 0,
    var weight: Double = 0.0
)

data class GradeData(
    var hro_hv: Double = 0.0,
    var e250a_hmn: Double = 0.0,
    var e250a: Double = 0.0,
    var e350c_v: Double = 0.0,
    var ms_nonprime: Double = 0.0
)

data class SapTransferLocation(
    var m12: Int = 0,
    var m11_5: Int = 0,
    var m9_5: Int = 0,
    var m6_5: Int = 0
)

data class SapTransfer(
    var wrby: SapTransferLocation = SapTransferLocation(),
    var bmby: SapTransferLocation = SapTransferLocation()
)

data class HeatItem(
    val heatNo: String,
    val pcs: Int
)

data class ProductionData(
    var date: String = "",
    var shift: String = "",
    var ccm1: CcmData = CcmData(),
    var ccm2: CcmData = CcmData(),
    var wrm: WrmData = WrmData(),
    var brm: BrmData = BrmData(),
    var externalDispatch: DispatchDetails = DispatchDetails(),
    var grades: GradeData = GradeData(),
    var pendingLoading: Int = 0,
    var cssyTransfer: DispatchDetails = DispatchDetails(),
    var totalDispatch: DispatchDetails = DispatchDetails(),
    var sapTransfer: SapTransfer = SapTransfer(),
    var nextShiftIncharge: String = "",
    var wrmHeats: List<HeatItem> = emptyList(),
    var brmHeats: List<HeatItem> = emptyList()
) {
    fun toFormattedReport(): String {
        return """
Dated- $date
Shift- $shift

Production-

CCM - 1
Total Heat    -        $totalHeatFormat1
Total PC's    -      $totalPcsFormat1
Weight         -      $weightFormat1 MT

CCM - 2
Total Heat    -        $totalHeatFormat2
Total PC's    -      $totalPcsFormat2
Weight         -      $weightFormat2 MT
H/C            -        $hcFormat2

WRM transfer-
Total Heat -             $wrmTotalHeatFormat
Total PCs  -           $wrmTotalPcsFormat

SL transfer -
11.5mtr.-       $wrmSl115Format PCs
9.5mtr. -       $wrmSl95Format PCs
6.5mtr. -       $wrmSl65Format PCs

BRM transfer-
Total Heat -            $brmTotalHeatFormat
Total PCs  -           $brmTotalPcsFormat

SL transfer
11.5mtr. -      $brmSl115Format PCs
9.5mtr. -       $brmSl95Format PCs
6.5mtr. -       $brmSl65Format PCs
Non mono   -    $brmNonMonoFormat PCs

External Dispatch -:  ${externalDispatch.vehicles} Veh. ${formatDouble(externalDispatch.weight)} MT

Grade -:
HRO(HV) -         ${formatDouble(grades.hro_hv)} MT
E250A(HMn)-   ${formatDouble(grades.e250a_hmn)} MT
E250A -             ${formatDouble(grades.e250a)} MT
E350C(V) -       ${formatDouble(grades.e350c_v)} MT
MS NONPRIME- ${formatDouble(grades.ms_nonprime)} MT

Pending for loading -${pendingLoading} Veh.

CSSY Transfer -:
${cssyTransfer.vehicles} Veh. ${formatDouble(cssyTransfer.weight)} MT

Total Dispatch -:
${totalDispatch.vehicles} Veh. ${formatDouble(totalDispatch.weight)} MT

SAP Location Transfer

WRBY
12 mtr.    - $sapWrby12Format PCs
11.5mtr. - $sapWrby115Format PCs
9.5mtr.  - $sapWrby95Format PCs
6.5mtr.  - $sapWrby65Format PCs

BMBY
12 mtr.    - $sapBmby12Format PCs
11.5mtr. - $sapBmby115Format PCs
9.5mtr.  - $sapBmby95Format PCs
6.5mtr.  - $sapBmby65Format PCs

Next Shift Incharge -
$nextShiftIncharge
""".trimIndent()
    }

    // Helper formatting properties matching spacing for report alignment
    private val totalHeatFormat1 get() = ccm1.totalHeat.toString().padStart(2)
    private val totalPcsFormat1 get() = ccm1.totalPcs.toString().padStart(2)
    private val weightFormat1 get() = formatDouble(ccm1.weight)

    private val totalHeatFormat2 get() = ccm2.totalHeat.toString().padStart(2)
    private val totalPcsFormat2 get() = ccm2.totalPcs.toString().padStart(2)
    private val weightFormat2 get() = formatDouble(ccm2.weight)
    private val hcFormat2 get() = ccm2.hc.toString().padStart(2)

    private val wrmTotalHeatFormat get() = wrm.totalHeat.toString().padStart(2)
    private val wrmTotalPcsFormat get() = wrm.totalPcs.toString().padStart(2)
    private val wrmSl115Format get() = wrm.sl_11_5.toString().padStart(2)
    private val wrmSl95Format get() = wrm.sl_9_5.toString().padStart(2)
    private val wrmSl65Format get() = wrm.sl_6_5.toString().padStart(2)

    private val brmTotalHeatFormat get() = brm.totalHeat.toString().padStart(2)
    private val brmTotalPcsFormat get() = brm.totalPcs.toString().padStart(2)
    private val brmSl115Format get() = brm.sl_11_5.toString().padStart(2)
    private val brmSl95Format get() = brm.sl_9_5.toString().padStart(2)
    private val brmSl65Format get() = brm.sl_6_5.toString().padStart(2)
    private val brmNonMonoFormat get() = brm.nonMono.toString().padStart(2)

    private val sapWrby12Format get() = sapTransfer.wrby.m12.toString()
    private val sapWrby115Format get() = sapTransfer.wrby.m11_5.toString()
    private val sapWrby95Format get() = sapTransfer.wrby.m9_5.toString()
    private val sapWrby65Format get() = sapTransfer.wrby.m6_5.toString()

    private val sapBmby12Format get() = sapTransfer.bmby.m12.toString()
    private val sapBmby115Format get() = sapTransfer.bmby.m11_5.toString()
    private val sapBmby95Format get() = sapTransfer.bmby.m9_5.toString()
    private val sapBmby65Format get() = sapTransfer.bmby.m6_5.toString()

    private fun formatDouble(d: Double): String {
        return if (d == d.toLong().toDouble()) {
            String.format("%.2f", d)
        } else {
            String.format(java.util.Locale.US, "%.2f", d)
        }
    }

    fun toJsonObject(): JSONObject {
        val root = JSONObject()
        root.put("date", date)
        root.put("shift", shift)
        
        val c1 = JSONObject()
        c1.put("totalHeat", ccm1.totalHeat)
        c1.put("totalPcs", ccm1.totalPcs)
        c1.put("weight", ccm1.weight)
        root.put("ccm1", c1)

        val c2 = JSONObject()
        c2.put("totalHeat", ccm2.totalHeat)
        c2.put("totalPcs", ccm2.totalPcs)
        c2.put("weight", ccm2.weight)
        c2.put("hc", ccm2.hc)
        root.put("ccm2", c2)

        val w = JSONObject()
        w.put("totalHeat", wrm.totalHeat)
        w.put("totalPcs", wrm.totalPcs)
        w.put("sl_11_5", wrm.sl_11_5)
        w.put("sl_9_5", wrm.sl_9_5)
        w.put("sl_6_5", wrm.sl_6_5)
        root.put("wrm", w)

        val b = JSONObject()
        b.put("totalHeat", brm.totalHeat)
        b.put("totalPcs", brm.totalPcs)
        b.put("sl_11_5", brm.sl_11_5)
        b.put("sl_9_5", brm.sl_9_5)
        b.put("sl_6_5", brm.sl_6_5)
        b.put("nonMono", brm.nonMono)
        root.put("brm", b)

        val ed = JSONObject()
        ed.put("vehicles", externalDispatch.vehicles)
        ed.put("weight", externalDispatch.weight)
        root.put("externalDispatch", ed)

        val g = JSONObject()
        g.put("hro_hv", grades.hro_hv)
        g.put("e250a_hmn", grades.e250a_hmn)
        g.put("e250a", grades.e250a)
        g.put("e350c_v", grades.e350c_v)
        g.put("ms_nonprime", grades.ms_nonprime)
        root.put("grades", g)

        root.put("pendingLoading", pendingLoading)

        val ct = JSONObject()
        ct.put("vehicles", cssyTransfer.vehicles)
        ct.put("weight", cssyTransfer.weight)
        root.put("cssyTransfer", ct)

        val td = JSONObject()
        td.put("vehicles", totalDispatch.vehicles)
        td.put("weight", totalDispatch.weight)
        root.put("totalDispatch", td)

        val st = JSONObject()
        val wrbyObj = JSONObject()
        wrbyObj.put("m12", sapTransfer.wrby.m12)
        wrbyObj.put("m11_5", sapTransfer.wrby.m11_5)
        wrbyObj.put("m9_5", sapTransfer.wrby.m9_5)
        wrbyObj.put("m6_5", sapTransfer.wrby.m6_5)
        st.put("wrby", wrbyObj)

        val bmbyObj = JSONObject()
        bmbyObj.put("m12", sapTransfer.bmby.m12)
        bmbyObj.put("m11_5", sapTransfer.bmby.m11_5)
        bmbyObj.put("m9_5", sapTransfer.bmby.m9_5)
        bmbyObj.put("m6_5", sapTransfer.bmby.m6_5)
        st.put("bmby", bmbyObj)
        root.put("sapTransfer", st)

        root.put("nextShiftIncharge", nextShiftIncharge)

        val whArray = JSONArray()
        wrmHeats.forEach {
            val item = JSONObject()
            item.put("heatNo", it.heatNo)
            item.put("pcs", it.pcs)
            whArray.put(item)
        }
        root.put("wrmHeats", whArray)

        val bhArray = JSONArray()
        brmHeats.forEach {
            val item = JSONObject()
            item.put("heatNo", it.heatNo)
            item.put("pcs", it.pcs)
            bhArray.put(item)
        }
        root.put("brmHeats", bhArray)

        return root
    }

    companion object {
        fun fromJsonString(jsonStr: String): ProductionData {
            try {
                val root = JSONObject(jsonStr)
                val date = root.optString("date", "")
                val shift = root.optString("shift", "")
                
                val ccm1 = root.optJSONObject("ccm1")?.let {
                    CcmData(it.optInt("totalHeat"), it.optInt("totalPcs"), it.optDouble("weight"))
                } ?: CcmData()

                val ccm2 = root.optJSONObject("ccm2")?.let {
                    CcmData(it.optInt("totalHeat"), it.optInt("totalPcs"), it.optDouble("weight"), it.optInt("hc"))
                } ?: CcmData()

                val wrm = root.optJSONObject("wrm")?.let {
                    WrmData(it.optInt("totalHeat"), it.optInt("totalPcs"), it.optInt("sl_11_5"), it.optInt("sl_9_5"), it.optInt("sl_6_5"))
                } ?: WrmData()

                val brm = root.optJSONObject("brm")?.let {
                    BrmData(it.optInt("totalHeat"), it.optInt("totalPcs"), it.optInt("sl_11_5"), it.optInt("sl_9_5"), it.optInt("sl_6_5"), it.optInt("nonMono"))
                } ?: BrmData()

                val externalDispatch = root.optJSONObject("externalDispatch")?.let {
                    DispatchDetails(it.optInt("vehicles"), it.optDouble("weight"))
                } ?: DispatchDetails()

                val grades = root.optJSONObject("grades")?.let {
                    GradeData(
                        it.optDouble("hro_hv"),
                        it.optDouble("e250a_hmn"),
                        it.optDouble("e250a"),
                        it.optDouble("e350c_v"),
                        it.optDouble("ms_nonprime")
                    )
                } ?: GradeData()

                val pendingLoading = root.optInt("pendingLoading", 0)

                val cssyTransfer = root.optJSONObject("cssyTransfer")?.let {
                    DispatchDetails(it.optInt("vehicles"), it.optDouble("weight"))
                } ?: DispatchDetails()

                val totalDispatch = root.optJSONObject("totalDispatch")?.let {
                    DispatchDetails(it.optInt("vehicles"), it.optDouble("weight"))
                } ?: DispatchDetails()

                val sapTransfer = root.optJSONObject("sapTransfer")?.let { st ->
                    val wrby = st.optJSONObject("wrby")?.let {
                        SapTransferLocation(it.optInt("m12"), it.optInt("m11_5"), it.optInt("m9_5"), it.optInt("m6_5"))
                    } ?: SapTransferLocation()
                    val bmby = st.optJSONObject("bmby")?.let {
                        SapTransferLocation(it.optInt("m12"), it.optInt("m11_5"), it.optInt("m9_5"), it.optInt("m6_5"))
                    } ?: SapTransferLocation()
                    SapTransfer(wrby, bmby)
                } ?: SapTransfer()

                val nextShiftIncharge = root.optString("nextShiftIncharge", "")

                val wrmHeats = mutableListOf<HeatItem>()
                root.optJSONArray("wrmHeats")?.let { arr ->
                    for (i in 0 until arr.length()) {
                        val item = arr.getJSONObject(i)
                        wrmHeats.add(HeatItem(item.optString("heatNo"), item.optInt("pcs")))
                    }
                }

                val brmHeats = mutableListOf<HeatItem>()
                root.optJSONArray("brmHeats")?.let { arr ->
                    for (i in 0 until arr.length()) {
                        val item = arr.getJSONObject(i)
                        brmHeats.add(HeatItem(item.optString("heatNo"), item.optInt("pcs")))
                    }
                }

                return ProductionData(
                    date = date,
                    shift = shift,
                    ccm1 = ccm1,
                    ccm2 = ccm2,
                    wrm = wrm,
                    brm = brm,
                    externalDispatch = externalDispatch,
                    grades = grades,
                    pendingLoading = pendingLoading,
                    cssyTransfer = cssyTransfer,
                    totalDispatch = totalDispatch,
                    sapTransfer = sapTransfer,
                    nextShiftIncharge = nextShiftIncharge,
                    wrmHeats = wrmHeats,
                    brmHeats = brmHeats
                )
            } catch (e: Exception) {
                return ProductionData()
            }
        }
    }
}
