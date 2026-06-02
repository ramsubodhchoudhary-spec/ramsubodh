package com.example.data.model

import org.json.JSONObject

data class ShiftDataSubset(
    var date: String = "",
    var ccm1Heat: Int = 0,
    var ccm1Pcs: Int = 0,
    var ccm1Wt: Double = 0.0,
    
    var ccm2Heat: Int = 0,
    var ccm2Pcs: Int = 0,
    var ccm2Wt: Double = 0.0,
    
    var wrm12Heat: Int = 0,
    var wrm12Pcs: Int = 0,
    var wrm12Wt: Double = 0.0,
    
    var wrm115Pcs: Int = 0,
    var wrm115Wt: Double = 0.0,
    var wrm95Pcs: Int = 0,
    var wrm95Wt: Double = 0.0,
    var wrm65Pcs: Int = 0,
    var wrm65Wt: Double = 0.0,
    
    var brm12Heat: Int = 0,
    var brm12Pcs: Int = 0,
    var brm12Wt: Double = 0.0,
    
    var brm115Pcs: Int = 0,
    var brm115Wt: Double = 0.0,
    var brm95Pcs: Int = 0,
    var brm95Wt: Double = 0.0,
    var brm65Pcs: Int = 0,
    var brm65Wt: Double = 0.0,
    
    var dispatchVeh: Int = 0,
    var dispatchWt: Double = 0.0,

    var sapWrby12Pcs: Int = 0,
    var sapWrby115Pcs: Int = 0,
    var sapWrby95Pcs: Int = 0,
    var sapWrby65Pcs: Int = 0,
    
    var sapBmby12Pcs: Int = 0,
    var sapBmby115Pcs: Int = 0,
    var sapBmby95Pcs: Int = 0,
    var sapBmby65Pcs: Int = 0
) {
    fun toJsonObject(): JSONObject {
        val root = JSONObject()
        root.put("date", date)
        root.put("ccm1Heat", ccm1Heat)
        root.put("ccm1Pcs", ccm1Pcs)
        root.put("ccm1Wt", ccm1Wt)
        root.put("ccm2Heat", ccm2Heat)
        root.put("ccm2Pcs", ccm2Pcs)
        root.put("ccm2Wt", ccm2Wt)
        root.put("wrm12Heat", wrm12Heat)
        root.put("wrm12Pcs", wrm12Pcs)
        root.put("wrm12Wt", wrm12Wt)
        root.put("wrm115Pcs", wrm115Pcs)
        root.put("wrm115Wt", wrm115Wt)
        root.put("wrm95Pcs", wrm95Pcs)
        root.put("wrm95Wt", wrm95Wt)
        root.put("wrm65Pcs", wrm65Pcs)
        root.put("wrm65Wt", wrm65Wt)
        root.put("brm12Heat", brm12Heat)
        root.put("brm12Pcs", brm12Pcs)
        root.put("brm12Wt", brm12Wt)
        root.put("brm115Pcs", brm115Pcs)
        root.put("brm115Wt", brm115Wt)
        root.put("brm95Pcs", brm95Pcs)
        root.put("brm95Wt", brm95Wt)
        root.put("brm65Pcs", brm65Pcs)
        root.put("brm65Wt", brm65Wt)
        root.put("dispatchVeh", dispatchVeh)
        root.put("dispatchWt", dispatchWt)
        root.put("sapWrby12Pcs", sapWrby12Pcs)
        root.put("sapWrby115Pcs", sapWrby115Pcs)
        root.put("sapWrby95Pcs", sapWrby95Pcs)
        root.put("sapWrby65Pcs", sapWrby65Pcs)
        root.put("sapBmby12Pcs", sapBmby12Pcs)
        root.put("sapBmby115Pcs", sapBmby115Pcs)
        root.put("sapBmby95Pcs", sapBmby95Pcs)
        root.put("sapBmby65Pcs", sapBmby65Pcs)
        return root
    }

    companion object {
        fun fromJsonObject(root: JSONObject): ShiftDataSubset {
            return ShiftDataSubset(
                date = root.optString("date", ""),
                ccm1Heat = root.optInt("ccm1Heat", 0),
                ccm1Pcs = root.optInt("ccm1Pcs", 0),
                ccm1Wt = root.optDouble("ccm1Wt", 0.0),
                ccm2Heat = root.optInt("ccm2Heat", 0),
                ccm2Pcs = root.optInt("ccm2Pcs", 0),
                ccm2Wt = root.optDouble("ccm2Wt", 0.0),
                wrm12Heat = root.optInt("wrm12Heat", 0),
                wrm12Pcs = root.optInt("wrm12Pcs", 0),
                wrm12Wt = root.optDouble("wrm12Wt", 0.0),
                wrm115Pcs = root.optInt("wrm115Pcs", 0),
                wrm115Wt = root.optDouble("wrm115Wt", 0.0),
                wrm95Pcs = root.optInt("wrm95Pcs", 0),
                wrm95Wt = root.optDouble("wrm95Wt", 0.0),
                wrm65Pcs = root.optInt("wrm65Pcs", 0),
                wrm65Wt = root.optDouble("wrm65Wt", 0.0),
                brm12Heat = root.optInt("brm12Heat", 0),
                brm12Pcs = root.optInt("brm12Pcs", 0),
                brm12Wt = root.optDouble("brm12Wt", 0.0),
                brm115Pcs = root.optInt("brm115Pcs", 0),
                brm115Wt = root.optDouble("brm115Wt", 0.0),
                brm95Pcs = root.optInt("brm95Pcs", 0),
                brm95Wt = root.optDouble("brm95Wt", 0.0),
                brm65Pcs = root.optInt("brm65Pcs", 0),
                brm65Wt = root.optDouble("brm65Wt", 0.0),
                dispatchVeh = root.optInt("dispatchVeh", 0),
                dispatchWt = root.optDouble("dispatchWt", 0.0),
                sapWrby12Pcs = root.optInt("sapWrby12Pcs", 0),
                sapWrby115Pcs = root.optInt("sapWrby115Pcs", 0),
                sapWrby95Pcs = root.optInt("sapWrby95Pcs", 0),
                sapWrby65Pcs = root.optInt("sapWrby65Pcs", 0),
                sapBmby12Pcs = root.optInt("sapBmby12Pcs", 0),
                sapBmby115Pcs = root.optInt("sapBmby115Pcs", 0),
                sapBmby95Pcs = root.optInt("sapBmby95Pcs", 0),
                sapBmby65Pcs = root.optInt("sapBmby65Pcs", 0)
            )
        }
    }
}

data class ConsolidatedProductionData(
    var date: String = "",
    var shiftC: ShiftDataSubset = ShiftDataSubset(),
    var shiftA: ShiftDataSubset = ShiftDataSubset(),
    var shiftB: ShiftDataSubset = ShiftDataSubset(),
    var regards: String = "Mr. Ramsubodh"
) {
    fun toFormattedReport(): String {
        // Caster 1 total calculations
        val c1Heat = shiftC.ccm1Heat + shiftA.ccm1Heat + shiftB.ccm1Heat
        val c1Pcs = shiftC.ccm1Pcs + shiftA.ccm1Pcs + shiftB.ccm1Pcs
        val c1Wt = c1Pcs * 2.101

        // Caster 2 total calculations
        val c2Heat = shiftC.ccm2Heat + shiftA.ccm2Heat + shiftB.ccm2Heat
        val c2Pcs = shiftC.ccm2Pcs + shiftA.ccm2Pcs + shiftB.ccm2Pcs
        val c2Wt = c2Pcs * 2.101

        // WRM 12 mtr calculations
        val w12Heat = shiftC.wrm12Heat + shiftA.wrm12Heat + shiftB.wrm12Heat
        val w12Pcs = shiftC.wrm12Pcs + shiftA.wrm12Pcs + shiftB.wrm12Pcs
        val w12Wt = w12Pcs * 2.101

        // WRM SL calculations
        val w115Pcs = shiftC.wrm115Pcs + shiftA.wrm115Pcs + shiftB.wrm115Pcs
        val w115Wt = w115Pcs * 2.013
        val w95Pcs = shiftC.wrm95Pcs + shiftA.wrm95Pcs + shiftB.wrm95Pcs
        val w95Wt = w95Pcs * 1.663
        val w65Pcs = shiftC.wrm65Pcs + shiftA.wrm65Pcs + shiftB.wrm65Pcs
        val w65Wt = w65Pcs * 1.138
        val wSlTotal = w115Wt + w95Wt + w65Wt

        // BRM 12 mtr calculations
        val b12Heat = shiftC.brm12Heat + shiftA.brm12Heat + shiftB.brm12Heat
        val b12Pcs = shiftC.brm12Pcs + shiftA.brm12Pcs + shiftB.brm12Pcs
        val b12Wt = b12Pcs * 2.101

        // BRM SL calculations
        val b115Pcs = shiftC.brm115Pcs + shiftA.brm115Pcs + shiftB.brm115Pcs
        val b115Wt = b115Pcs * 2.013
        val b95Pcs = shiftC.brm95Pcs + shiftA.brm95Pcs + shiftB.brm95Pcs
        val b95Wt = b95Pcs * 1.663
        val b65Pcs = shiftC.brm65Pcs + shiftA.brm65Pcs + shiftB.brm65Pcs
        val b65Wt = b65Pcs * 1.138
        val bSlTotal = b115Wt + b95Wt + b65Wt

        val globalSlTotal = wSlTotal + bSlTotal

        // External Dispatch totals
        val totVeh = shiftC.dispatchVeh + shiftA.dispatchVeh + shiftB.dispatchVeh
        val totWt = shiftC.dispatchWt + shiftA.dispatchWt + shiftB.dispatchWt

        val shiftCDispVehFormatted = String.format(java.util.Locale.US, "%02d", shiftC.dispatchVeh)
        val shiftADispVehFormatted = String.format(java.util.Locale.US, "%02d", shiftA.dispatchVeh)
        val shiftBDispVehFormatted = String.format(java.util.Locale.US, "%02d", shiftB.dispatchVeh)
        val totVehFormatted = String.format(java.util.Locale.US, "%02d", totVeh)

        val w115PcsFormatted = String.format(java.util.Locale.US, "%02d", w115Pcs)
        val w95PcsFormatted = String.format(java.util.Locale.US, "%02d", w95Pcs)
        val w65PcsFormatted = String.format(java.util.Locale.US, "%02d", w65Pcs)

        val b115PcsFormatted = String.format(java.util.Locale.US, "%02d", b115Pcs)
        val b95PcsFormatted = String.format(java.util.Locale.US, "%02d", b95Pcs)
        val b65PcsFormatted = String.format(java.util.Locale.US, "%02d", b65Pcs)

        return """
Pro. & Dis. Report's
Shift- "C,A & B"
Date - $date

CASTER 1
"Production-"
Total Heat  :-     $c1Heat
Total PCs   :-    $c1Pcs
Weight       :-   ${formatDouble(c1Wt)} MT

CASTER 2
"Production-"
Total Heat  :-      $c2Heat
Total PCs   :-    $c2Pcs
Weight       :-   ${formatDouble(c2Wt)} MT

WRM TRANSFER
150X150X12mtr.
Total Heat :-         $w12Heat
Total PCs  :-       $w12Pcs
Weight      :-      ${formatDouble(w12Wt)} MT

Short Length :-
150X150X11.5mtr.
$w115PcsFormatted PCs ${formatDouble(w115Wt)} MT

150X150X9.5mtr.
$w95PcsFormatted PCs ${formatDouble(w95Wt)} MT

150X 150X 6.5mtr.
$w65PcsFormatted PCs ${formatDouble(w65Wt)} MT

Total SL transfer- ${formatDouble(wSlTotal)} MT

BRM TRANSFER
150X150X12mtr.
Total Heat :-          $b12Heat
Total PCs  :-        $b12Pcs
Weight      :-       ${formatDouble(b12Wt)} MT
 
Short Length :-
150X150X11.5mtr.
$b115PcsFormatted PCs ${formatDouble(b115Wt)} MT

150X150X9.5mtr.
$b95PcsFormatted PCs ${formatDouble(b95Wt)} MT

150X 150X 6.5mtr.
$b65PcsFormatted PCs ${formatDouble(b65Wt)} MT

Total SL transfer- ${formatDouble(bSlTotal)} MT

Total short length transfer to both mill ${formatDouble(globalSlTotal)}MT

External Dispatch-:
C Shift
$shiftCDispVehFormatted Vehicle ${formatDouble(shiftC.dispatchWt)} MT

A Shift
$shiftADispVehFormatted Vehicle ${formatDouble(shiftA.dispatchWt)} MT

B Shift
$shiftBDispVehFormatted Vehicle ${formatDouble(shiftB.dispatchWt)} MT

Total external dispatch-:
$totVehFormatted Vehicle ${formatDouble(totWt)} MT

Regards:-
$regards
""".trimIndent()
    }

    private fun formatDouble(d: Double): String {
        if (d == d.toLong().toDouble()) {
            return String.format(java.util.Locale.US, "%d", d.toLong())
        }
        val s = String.format(java.util.Locale.US, "%.3f", d)
        return if (s.endsWith("0")) {
            String.format(java.util.Locale.US, "%.2f", d)
        } else {
            s
        }
    }

    fun toJsonObject(): JSONObject {
        val root = JSONObject()
        root.put("date", date)
        root.put("shiftC", shiftC.toJsonObject())
        root.put("shiftA", shiftA.toJsonObject())
        root.put("shiftB", shiftB.toJsonObject())
        root.put("regards", regards.toString())
        return root
    }

    companion object {
        fun fromJsonObject(root: JSONObject): ConsolidatedProductionData {
            return ConsolidatedProductionData(
                date = root.optString("date", ""),
                shiftC = root.optJSONObject("shiftC")?.let { ShiftDataSubset.fromJsonObject(it) } ?: ShiftDataSubset(),
                shiftA = root.optJSONObject("shiftA")?.let { ShiftDataSubset.fromJsonObject(it) } ?: ShiftDataSubset(),
                shiftB = root.optJSONObject("shiftB")?.let { ShiftDataSubset.fromJsonObject(it) } ?: ShiftDataSubset(),
                regards = root.optString("regards", "Mr. Ramsubodh")
            )
        }
    }
}
