package com.example.ui.viewmodel

import android.app.Application
import android.graphics.Bitmap
import android.util.Base64
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.BuildConfig
import com.example.data.api.Content
import com.example.data.api.GenerateContentRequest
import com.example.data.api.InlineData
import com.example.data.api.Part
import com.example.data.api.RetrofitClient
import com.example.data.api.GenerateContentResponse
import com.example.data.database.ReportDatabase
import com.example.data.database.ReportEntity
import com.example.data.database.ReportRepository
import com.example.data.model.BrmData
import com.example.data.model.CcmData
import com.example.data.model.DispatchDetails
import com.example.data.model.GradeData
import com.example.data.model.HeatItem
import com.example.data.model.ProductionData
import com.example.data.model.SapTransfer
import com.example.data.model.SapTransferLocation
import com.example.data.model.WrmData
import com.example.data.model.ConsolidatedProductionData
import com.example.data.model.ShiftDataSubset
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.ByteArrayOutputStream

class ProductionViewModel(application: Application) : AndroidViewModel(application) {

    private val reportDao = ReportDatabase.getDatabase(application).reportDao()
    private val repository = ReportRepository(reportDao)

    // Reactive historic list of reports
    val savedReports: StateFlow<List<ReportEntity>> = repository.allReports
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    private val _searchQuery = MutableStateFlow("")
    val searchQuery = _searchQuery.asStateFlow()

    // Mode Selection: 0 = Single Shift (Mode 1), 1 = Master Consolidated Shift (Mode 2)
    var activeModeTab by mutableStateOf(0)

    // Mode 2 Pasted text
    var pastedTextState by mutableStateOf("")

    // Mode 2 Dynamic Data Object
    var consolidatedModel by mutableStateOf(ConsolidatedProductionData(
        date = "30.05.2026",
        shiftC = ShiftDataSubset(
            date = "30.05.2026",
            ccm1Heat = 12, ccm1Pcs = 280, ccm1Wt = 588.28,
            ccm2Heat = 13, ccm2Pcs = 300, ccm2Wt = 630.30,
            wrm12Heat = 2, wrm12Pcs = 250, wrm12Wt = 525.25,
            wrm115Pcs = 8, wrm115Wt = 16.10,
            wrm95Pcs = 6, wrm95Wt = 9.98,
            wrm65Pcs = 4, wrm65Wt = 4.55,
            brm12Heat = 2, brm12Pcs = 240, brm12Wt = 504.24,
            brm115Pcs = 10, brm115Wt = 20.13,
            brm95Pcs = 8, brm95Wt = 13.30,
            brm65Pcs = 5, brm65Wt = 5.69,
            dispatchVeh = 10, dispatchWt = 250.00
        ),
        shiftA = ShiftDataSubset(
            date = "30.05.2026",
            ccm1Heat = 15, ccm1Pcs = 360, ccm1Wt = 756.36,
            ccm2Heat = 16, ccm2Pcs = 384, ccm2Wt = 806.78,
            wrm12Heat = 3, wrm12Pcs = 360, wrm12Wt = 756.36,
            wrm115Pcs = 12, wrm115Wt = 24.16,
            wrm95Pcs = 8, wrm95Wt = 13.30,
            wrm65Pcs = 5, wrm65Wt = 5.69,
            brm12Heat = 3, brm12Pcs = 400, brm12Wt = 840.40,
            brm115Pcs = 15, brm115Wt = 30.20,
            brm95Pcs = 10, brm95Wt = 16.63,
            brm65Pcs = 6, brm65Wt = 6.83,
            dispatchVeh = 12, dispatchWt = 302.40
        ),
        shiftB = ShiftDataSubset(
            date = "30.05.2026",
            ccm1Heat = 14, ccm1Pcs = 336, ccm1Wt = 705.94,
            ccm2Heat = 15, ccm2Pcs = 360, ccm2Wt = 756.36,
            wrm12Heat = 2, wrm12Pcs = 300, wrm12Wt = 630.30,
            wrm115Pcs = 18, wrm115Wt = 36.23,
            wrm95Pcs = 12, wrm95Wt = 19.96,
            wrm65Pcs = 6, wrm65Wt = 6.83,
            brm12Heat = 2, brm12Pcs = 360, brm12Wt = 756.36,
            brm115Pcs = 20, brm115Wt = 40.26,
            brm95Pcs = 14, brm95Wt = 23.28,
            brm65Pcs = 8, brm65Wt = 9.10,
            dispatchVeh = 14, dispatchWt = 352.80
        ),
        regards = "Mr. Ramsubodh"
    ))

    // Interactive mutable states of current form inputs
    var dateState by mutableStateOf("30.05.2026")
    var shiftState by mutableStateOf("A")

    // CCM 1
    var ccm1Heat by mutableStateOf("15")
    private val _ccm1Pcs = mutableStateOf("360")
    var ccm1Pcs: String
        get() = _ccm1Pcs.value
        set(value) {
            _ccm1Pcs.value = value
            recalculateFormulas()
        }
    var ccm1Weight by mutableStateOf("756.36")

    // CCM 2
    var ccm2Heat by mutableStateOf("16")
    private val _ccm2Pcs = mutableStateOf("384")
    var ccm2Pcs: String
        get() = _ccm2Pcs.value
        set(value) {
            _ccm2Pcs.value = value
            recalculateFormulas()
        }
    var ccm2Weight by mutableStateOf("806.78")
    var ccm2HC by mutableStateOf("18")

    // WRM
    var wrmHeat by mutableStateOf("3")

    private val _wrmPcs = mutableStateOf("360")
    var wrmPcs: String
        get() = _wrmPcs.value
        set(value) {
            _wrmPcs.value = value
            recalculateFormulas()
        }

    private val _wrmSl11_5 = mutableStateOf("12")
    var wrmSl11_5: String
        get() = _wrmSl11_5.value
        set(value) {
            _wrmSl11_5.value = value
            recalculateFormulas()
        }

    private val _wrmSl9_5 = mutableStateOf("8")
    var wrmSl9_5: String
        get() = _wrmSl9_5.value
        set(value) {
            _wrmSl9_5.value = value
            recalculateFormulas()
        }

    private val _wrmSl6_5 = mutableStateOf("5")
    var wrmSl6_5: String
        get() = _wrmSl6_5.value
        set(value) {
            _wrmSl6_5.value = value
            recalculateFormulas()
        }

    // BRM
    var brmHeat by mutableStateOf("3")

    private val _brmPcs = mutableStateOf("400")
    var brmPcs: String
        get() = _brmPcs.value
        set(value) {
            _brmPcs.value = value
            recalculateFormulas()
        }

    private val _brmSl11_5 = mutableStateOf("15")
    var brmSl11_5: String
        get() = _brmSl11_5.value
        set(value) {
            _brmSl11_5.value = value
            recalculateFormulas()
        }

    private val _brmSl9_5 = mutableStateOf("10")
    var brmSl9_5: String
        get() = _brmSl9_5.value
        set(value) {
            _brmSl9_5.value = value
            recalculateFormulas()
        }

    private val _brmSl6_5 = mutableStateOf("6")
    var brmSl6_5: String
        get() = _brmSl6_5.value
        set(value) {
            _brmSl6_5.value = value
            recalculateFormulas()
        }
    var brmNonMono by mutableStateOf("4")

    // Dispatch
    private val _extDispVeh = mutableStateOf("12")
    var extDispVeh: String
        get() = _extDispVeh.value
        set(value) {
            _extDispVeh.value = value
            recalculateFormulas()
        }

    private val _extDispWt = mutableStateOf("302.40")
    var extDispWt: String
        get() = _extDispWt.value
        set(value) {
            _extDispWt.value = value
            recalculateFormulas()
        }
    
    var gradesHro by mutableStateOf("94.50")
    var gradesE250aHmn by mutableStateOf("62.10")
    var gradesE250a by mutableStateOf("78.40")
    var gradesE350c_v by mutableStateOf("45.65")
    var gradesMsNonPrime by mutableStateOf("21.75")

    var pendingVeh by mutableStateOf("3")

    private val _cssyVeh = mutableStateOf("5")
    var cssyVeh: String
        get() = _cssyVeh.value
        set(value) {
            _cssyVeh.value = value
            recalculateFormulas()
        }

    private val _cssyWt = mutableStateOf("126.00")
    var cssyWt: String
        get() = _cssyWt.value
        set(value) {
            _cssyWt.value = value
            recalculateFormulas()
        }

    var totDispVeh by mutableStateOf("17")
    var totDispWt by mutableStateOf("428.40")

    // SAP
    var sapWrby12 by mutableStateOf("335")
    var sapWrby115 by mutableStateOf("12")
    var sapWrby95 by mutableStateOf("8")
    var sapWrby65 by mutableStateOf("5")

    var sapBmby12 by mutableStateOf("369")
    var sapBmby115 by mutableStateOf("15")
    var sapBmby95 by mutableStateOf("10")
    var sapBmby65 by mutableStateOf("6")

    var nextInchargeState by mutableStateOf("Mr. Santosh Kumar")

    // Heats lists for validation checks
    val wrmHeatsList = mutableStateListOf<HeatItem>().apply {
        addAll(listOf(
            HeatItem("Heat #W101", 120),
            HeatItem("Heat #W102", 120),
            HeatItem("Heat #W103", 120)
        ))
    }
    
    val brmHeatsList = mutableStateListOf<HeatItem>().apply {
        addAll(listOf(
            HeatItem("Heat #B501", 130),
            HeatItem("Heat #B502", 130),
            HeatItem("Heat #B503", 140)
        ))
    }

    // Extraction state indicators
    var isExtracting by mutableStateOf(false)
    var extractionError by mutableStateOf<String?>(null)
    var aiApiKeyStatusMessage by mutableStateOf("")

    init {
        // Simple security disclaimer & key status check
        val key = BuildConfig.GEMINI_API_KEY
        aiApiKeyStatusMessage = if (key == "MY_GEMINI_API_KEY" || key.isEmpty()) {
            "API key loaded: Placeholder. (Custom images will use Simulator presets. Enter key in Secrets Panel for real OCR)"
        } else {
            "API key loaded: Connected to Gemini Cloud."
        }
    }

    // Reset Form completely
    fun clearForm() {
        dateState = ""
        shiftState = ""
        ccm1Heat = "0"
        ccm1Pcs = "0"
        ccm1Weight = "0.00"
        ccm2Heat = "0"
        ccm2Pcs = "0"
        ccm2Weight = "0.00"
        ccm2HC = "0"
        wrmHeat = "0"
        wrmPcs = "0"
        wrmSl11_5 = "0"
        wrmSl9_5 = "0"
        wrmSl6_5 = "0"
        brmHeat = "0"
        brmPcs = "0"
        brmSl11_5 = "0"
        brmSl9_5 = "0"
        brmSl6_5 = "0"
        brmNonMono = "0"
        extDispVeh = "0"
        extDispWt = "0.00"
        gradesHro = "0.00"
        gradesE250aHmn = "0.00"
        gradesE250a = "0.00"
        gradesE350c_v = "0.00"
        gradesMsNonPrime = "0.00"
        pendingVeh = "0"
        cssyVeh = "0"
        cssyWt = "0.00"
        totDispVeh = "0"
        totDispWt = "0.00"
        sapWrby12 = "0"
        sapWrby115 = "0"
        sapWrby95 = "0"
        sapWrby65 = "0"
        sapBmby12 = "0"
        sapBmby115 = "0"
        sapBmby95 = "0"
        sapBmby65 = "0"
        nextInchargeState = ""
        wrmHeatsList.clear()
        brmHeatsList.clear()
    }

    // Prepopulate Scenario Standard A
    fun loadScenarioA() {
        dateState = "30.05.2026"
        shiftState = "A"
        ccm1Heat = "15"
        ccm1Pcs = "360"
        ccm1Weight = "756.36"
        ccm2Heat = "16"
        ccm2Pcs = "384"
        ccm2Weight = "806.78"
        ccm2HC = "18"
        wrmHeat = "3"
        wrmPcs = "360"
        wrmSl11_5 = "12"
        wrmSl9_5 = "8"
        wrmSl6_5 = "5"
        brmHeat = "3"
        brmPcs = "400"
        brmSl11_5 = "15"
        brmSl9_5 = "10"
        brmSl6_5 = "6"
        brmNonMono = "4"
        extDispVeh = "12"
        extDispWt = "302.40"
        gradesHro = "94.50"
        gradesE250aHmn = "62.10"
        gradesE250a = "78.40"
        gradesE350c_v = "45.65"
        gradesMsNonPrime = "21.75"
        pendingVeh = "3"
        cssyVeh = "5"
        cssyWt = "126.00"
        nextInchargeState = "Mr. Santosh Kumar"
        wrmHeatsList.clear()
        wrmHeatsList.addAll(listOf(
            HeatItem("Heat #W101", 120),
            HeatItem("Heat #W102", 120),
            HeatItem("Heat #W103", 120)
        ))
        brmHeatsList.clear()
        brmHeatsList.addAll(listOf(
            HeatItem("Heat #B501", 130),
            HeatItem("Heat #B502", 130),
            HeatItem("Heat #B503", 140)
        ))
        recalculateFormulas()
    }

    // Prepopulate Scenario Standard B
    fun loadScenarioB() {
        dateState = "30.05.2026"
        shiftState = "B"
        ccm1Heat = "14"
        ccm1Pcs = "336"
        ccm1Weight = "705.94"
        ccm2Heat = "15"
        ccm2Pcs = "360"
        ccm2Weight = "756.36"
        ccm2HC = "15"
        wrmHeat = "2"
        wrmPcs = "300"
        wrmSl11_5 = "18"
        wrmSl9_5 = "12"
        wrmSl6_5 = "6"
        brmHeat = "2"
        brmPcs = "360"
        brmSl11_5 = "20"
        brmSl9_5 = "14"
        brmSl6_5 = "8"
        brmNonMono = "5"
        extDispVeh = "14"
        extDispWt = "352.80"
        gradesHro = "112.20"
        gradesE250aHmn = "73.50"
        gradesE250a = "91.20"
        gradesE350c_v = "52.80"
        gradesMsNonPrime = "23.10"
        pendingVeh = "5"
        cssyVeh = "6"
        cssyWt = "151.20"
        nextInchargeState = "Mr. Vikram Singh"
        wrmHeatsList.clear()
        wrmHeatsList.addAll(listOf(
            HeatItem("Heat #W201", 150),
            HeatItem("Heat #W202", 150)
        ))
        brmHeatsList.clear()
        brmHeatsList.addAll(listOf(
            HeatItem("Heat #B601", 180),
            HeatItem("Heat #B602", 180)
        ))
        recalculateFormulas()
    }

    // Prepopulate Scenario Standard C
    fun loadScenarioC() {
        dateState = "01.06.2026"
        shiftState = "A"
        ccm1Heat = "18"
        ccm1Pcs = "432"
        ccm1Weight = "907.63"
        ccm2Heat = "17"
        ccm2Pcs = "408"
        ccm2Weight = "857.21"
        ccm2HC = "22"
        wrmHeat = "3"
        wrmPcs = "420"
        wrmSl11_5 = "14"
        wrmSl9_5 = "9"
        wrmSl6_5 = "4"
        brmHeat = "2"
        brmPcs = "440"
        brmSl11_5 = "22"
        brmSl9_5 = "16"
        brmSl6_5 = "12"
        brmNonMono = "7"
        extDispVeh = "18"
        extDispWt = "453.60"
        gradesHro = "142.40"
        gradesE250aHmn = "92.80"
        gradesE250a = "115.50"
        gradesE350c_v = "68.30"
        gradesMsNonPrime = "34.60"
        pendingVeh = "2"
        cssyVeh = "4"
        cssyWt = "100.80"
        nextInchargeState = "Mr. Amit Sharma"
        wrmHeatsList.clear()
        wrmHeatsList.addAll(listOf(
            HeatItem("Heat #W301", 160),
            HeatItem("Heat #W302", 160),
            HeatItem("Heat #W303", 100)
        ))
        brmHeatsList.clear()
        brmHeatsList.addAll(listOf(
            HeatItem("Heat #B701", 200),
            HeatItem("Heat #B702", 240)
        ))
        recalculateFormulas()
    }

    // Auto-Calculate Linked Sub-Sums
    fun recalculateFormulas() {
        // Auto calculate CCM weights using 2.101 multiplier standard
        val c1Pcs = ccm1Pcs.toIntOrNull() ?: 0
        ccm1Weight = String.format(java.util.Locale.US, "%.2f", c1Pcs * 2.101)
        
        val c2Pcs = ccm2Pcs.toIntOrNull() ?: 0
        ccm2Weight = String.format(java.util.Locale.US, "%.2f", c2Pcs * 2.101)

        // Auto calculate Total Dispatch
        val extVeh = extDispVeh.toIntOrNull() ?: 0
        val ctVeh = cssyVeh.toIntOrNull() ?: 0
        totDispVeh = (extVeh + ctVeh).toString()

        val extWtVal = extDispWt.toDoubleOrNull() ?: 0.0
        val ctWtVal = cssyWt.toDoubleOrNull() ?: 0.0
        totDispWt = String.format(java.util.Locale.US, "%.2f", extWtVal + ctWtVal)

        // Make sure 12 mtr represents the main products (Total PCs minus short lengths) to keep the breakdown accurate
        val wrmPcsVal = wrmPcs.toIntOrNull() ?: 0
        val wrmSl115Val = wrmSl11_5.toIntOrNull() ?: 0
        val wrmSl95Val = wrmSl9_5.toIntOrNull() ?: 0
        val wrmSl65Val = wrmSl6_5.toIntOrNull() ?: 0
        sapWrby12 = (wrmPcsVal - wrmSl115Val - wrmSl95Val - wrmSl65Val).coerceAtLeast(0).toString()

        val brmPcsVal = brmPcs.toIntOrNull() ?: 0
        val brmSl115Val = brmSl11_5.toIntOrNull() ?: 0
        val brmSl95Val = brmSl9_5.toIntOrNull() ?: 0
        val brmSl65Val = brmSl6_5.toIntOrNull() ?: 0
        sapBmby12 = (brmPcsVal - brmSl115Val - brmSl95Val - brmSl65Val).coerceAtLeast(0).toString()

        // Sync short lengths to SAP transfer automatically to prevent human mismatch errors
        sapWrby115 = wrmSl11_5
        sapWrby95 = wrmSl9_5
        sapWrby65 = wrmSl6_5

        sapBmby115 = brmSl11_5
        sapBmby95 = brmSl9_5
        sapBmby65 = brmSl6_5
    }

    // Build standard production data object from currently stored state variables
    fun getProductionData(): ProductionData {
        recalculateFormulas()
        
        return ProductionData(
            date = dateState,
            shift = shiftState,
            ccm1 = CcmData(
                totalHeat = ccm1Heat.toIntOrNull() ?: 0,
                totalPcs = ccm1Pcs.toIntOrNull() ?: 0,
                weight = ccm1Weight.toDoubleOrNull() ?: 0.0
            ),
            ccm2 = CcmData(
                totalHeat = ccm2Heat.toIntOrNull() ?: 0,
                totalPcs = ccm2Pcs.toIntOrNull() ?: 0,
                weight = ccm2Weight.toDoubleOrNull() ?: 0.0,
                hc = ccm2HC.toIntOrNull() ?: 0
            ),
            wrm = WrmData(
                totalHeat = wrmHeat.toIntOrNull() ?: 0,
                totalPcs = wrmPcs.toIntOrNull() ?: 0,
                sl_11_5 = wrmSl11_5.toIntOrNull() ?: 0,
                sl_9_5 = wrmSl9_5.toIntOrNull() ?: 0,
                sl_6_5 = wrmSl6_5.toIntOrNull() ?: 0
            ),
            brm = BrmData(
                totalHeat = brmHeat.toIntOrNull() ?: 0,
                totalPcs = brmPcs.toIntOrNull() ?: 0,
                sl_11_5 = brmSl11_5.toIntOrNull() ?: 0,
                sl_9_5 = brmSl9_5.toIntOrNull() ?: 0,
                sl_6_5 = brmSl6_5.toIntOrNull() ?: 0,
                nonMono = brmNonMono.toIntOrNull() ?: 0
            ),
            externalDispatch = DispatchDetails(
                vehicles = extDispVeh.toIntOrNull() ?: 0,
                weight = extDispWt.toDoubleOrNull() ?: 0.0
            ),
            grades = GradeData(
                hro_hv = gradesHro.toDoubleOrNull() ?: 0.0,
                e250a_hmn = gradesE250aHmn.toDoubleOrNull() ?: 0.0,
                e250a = gradesE250a.toDoubleOrNull() ?: 0.0,
                e350c_v = gradesE350c_v.toDoubleOrNull() ?: 0.0,
                ms_nonprime = gradesMsNonPrime.toDoubleOrNull() ?: 0.0
            ),
            pendingLoading = pendingVeh.toIntOrNull() ?: 0,
            cssyTransfer = DispatchDetails(
                vehicles = cssyVeh.toIntOrNull() ?: 0,
                weight = cssyWt.toDoubleOrNull() ?: 0.0
            ),
            totalDispatch = DispatchDetails(
                vehicles = totDispVeh.toIntOrNull() ?: 0,
                weight = totDispWt.toDoubleOrNull() ?: 0.0
            ),
            sapTransfer = SapTransfer(
                wrby = SapTransferLocation(
                    m12 = sapWrby12.toIntOrNull() ?: 0,
                    m11_5 = sapWrby115.toIntOrNull() ?: 0,
                    m9_5 = sapWrby95.toIntOrNull() ?: 0,
                    m6_5 = sapWrby65.toIntOrNull() ?: 0
                ),
                bmby = SapTransferLocation(
                    m12 = sapBmby12.toIntOrNull() ?: 0,
                    m11_5 = sapBmby115.toIntOrNull() ?: 0,
                    m9_5 = sapBmby95.toIntOrNull() ?: 0,
                    m6_5 = sapBmby65.toIntOrNull() ?: 0
                )
            ),
            nextShiftIncharge = nextInchargeState,
            wrmHeats = wrmHeatsList.toList(),
            brmHeats = brmHeatsList.toList()
        )
    }

    // Verification Alerts for UI Warnings
    val isWrmSumAccurate: Boolean get() {
        val calculatedPcs = wrmHeatsList.sumOf { it.pcs }
        val declaredPcs = wrmPcs.toIntOrNull() ?: 0
        return declaredPcs == calculatedPcs
    }

    val isBrmSumAccurate: Boolean get() {
        val calculatedPcs = brmHeatsList.sumOf { it.pcs }
        val declaredPcs = brmPcs.toIntOrNull() ?: 0
        return declaredPcs == calculatedPcs
    }

    val isDispatchMathAccurate: Boolean get() {
        val extVeh = extDispVeh.toIntOrNull() ?: 0
        val cssyVehVal = cssyVeh.toIntOrNull() ?: 0
        val totVeh = totDispVeh.toIntOrNull() ?: 0
        val extWt = extDispWt.toDoubleOrNull() ?: 0.0
        val cssyWtVal = cssyWt.toDoubleOrNull() ?: 0.0
        val totWt = totDispWt.toDoubleOrNull() ?: 0.0

        val vehCheck = (extVeh + cssyVehVal) == totVeh
        val wtCheck = Math.abs((extWt + cssyWtVal) - totWt) < 0.05
        return vehCheck && wtCheck
    }

    // Save report to Room database
    fun saveReportToDb(onComplete: () -> Unit) {
        viewModelScope.launch {
            val data = getProductionData()
            val rawRep = data.toFormattedReport()
            val jsonRep = data.toJsonObject().toString()
            
            val entity = ReportEntity(
                date = data.date,
                shift = data.shift,
                rawReport = rawRep,
                jsonData = jsonRep
            )
            repository.insert(entity)
            onComplete()
        }
    }

    // Load past report from Room back into the Form for further analysis
    fun loadReportFromHistory(entity: ReportEntity) {
        if (entity.shift == "C,A & B") {
            try {
                consolidatedModel = ConsolidatedProductionData.fromJsonObject(JSONObject(entity.jsonData))
                activeModeTab = 1
            } catch (e: Exception) {
                // handle parsing failure
            }
            return
        }

        activeModeTab = 0
        val data = ProductionData.fromJsonString(entity.jsonData)
        dateState = data.date
        shiftState = data.shift
        ccm1Heat = data.ccm1.totalHeat.toString()
        ccm1Pcs = data.ccm1.totalPcs.toString()
        ccm1Weight = String.format(java.util.Locale.US, "%.2f", data.ccm1.weight)
        
        ccm2Heat = data.ccm2.totalHeat.toString()
        ccm2Pcs = data.ccm2.totalPcs.toString()
        ccm2Weight = String.format(java.util.Locale.US, "%.2f", data.ccm2.weight)
        ccm2HC = data.ccm2.hc.toString()

        wrmHeat = data.wrm.totalHeat.toString()
        wrmPcs = data.wrm.totalPcs.toString()
        wrmSl11_5 = data.wrm.sl_11_5.toString()
        wrmSl9_5 = data.wrm.sl_9_5.toString()
        wrmSl6_5 = data.wrm.sl_6_5.toString()

        brmHeat = data.brm.totalHeat.toString()
        brmPcs = data.brm.totalPcs.toString()
        brmSl11_5 = data.brm.sl_11_5.toString()
        brmSl9_5 = data.brm.sl_9_5.toString()
        brmSl6_5 = data.brm.sl_6_5.toString()
        brmNonMono = data.brm.nonMono.toString()

        extDispVeh = data.externalDispatch.vehicles.toString()
        extDispWt = String.format(java.util.Locale.US, "%.2f", data.externalDispatch.weight)

        gradesHro = String.format(java.util.Locale.US, "%.2f", data.grades.hro_hv)
        gradesE250aHmn = String.format(java.util.Locale.US, "%.2f", data.grades.e250a_hmn)
        gradesE250a = String.format(java.util.Locale.US, "%.2f", data.grades.e250a)
        gradesE350c_v = String.format(java.util.Locale.US, "%.2f", data.grades.e350c_v)
        gradesMsNonPrime = String.format(java.util.Locale.US, "%.2f", data.grades.ms_nonprime)

        pendingVeh = data.pendingLoading.toString()
        cssyVeh = data.cssyTransfer.vehicles.toString()
        cssyWt = String.format(java.util.Locale.US, "%.2f", data.cssyTransfer.weight)

        totDispVeh = data.totalDispatch.vehicles.toString()
        totDispWt = String.format(java.util.Locale.US, "%.2f", data.totalDispatch.weight)

        sapWrby12 = data.sapTransfer.wrby.m12.toString()
        sapWrby115 = data.sapTransfer.wrby.m11_5.toString()
        sapWrby95 = data.sapTransfer.wrby.m9_5.toString()
        sapWrby65 = data.sapTransfer.wrby.m6_5.toString()

        sapBmby12 = data.sapTransfer.bmby.m12.toString()
        sapBmby115 = data.sapTransfer.bmby.m11_5.toString()
        sapBmby95 = data.sapTransfer.bmby.m9_5.toString()
        sapBmby65 = data.sapTransfer.bmby.m6_5.toString()

        nextInchargeState = data.nextShiftIncharge

        wrmHeatsList.clear()
        wrmHeatsList.addAll(data.wrmHeats)

        brmHeatsList.clear()
        brmHeatsList.addAll(data.brmHeats)
    }

    // Delete single report from Room history
    fun deleteReport(id: Int) {
        viewModelScope.launch {
            repository.deleteById(id)
        }
    }

    // Process a Simulator Analysis or Real API call for the given scenario with multiple custom images/pages support
    fun runDocumentExtraction(scenarioName: String, scenarioIndex: Int, customBitmaps: List<Bitmap> = emptyList()) {
        viewModelScope.launch {
            isExtracting = true
            extractionError = null

            // Delay visually to simulate extraction process
            kotlinx.coroutines.delay(1500)

            val apiKey = BuildConfig.GEMINI_API_KEY
            // If API key is present AND user uploaded customBitmaps, run a true Gemini model extraction!
            if (apiKey.isNotEmpty() && apiKey != "MY_GEMINI_API_KEY" && customBitmaps.isNotEmpty()) {
                try {
                    val partsList = mutableListOf<Part>()
                    partsList.add(Part(text = "Extract the following steel production registers/heat cards accurately ($scenarioName context). Combine all data from all the uploaded page images (including CCM-1, CCM-2, BRM, WRM logs) and parse into a single merged JSON structure representing this shift production report exactly."))

                    withContext(Dispatchers.IO) {
                        for (idx in customBitmaps.indices) {
                            val bitmap = customBitmaps[idx]
                            val outputStream = ByteArrayOutputStream()
                            bitmap.compress(Bitmap.CompressFormat.JPEG, 75, outputStream)
                            val base64Image = Base64.encodeToString(outputStream.toByteArray(), Base64.NO_WRAP)
                            partsList.add(Part(inlineData = InlineData(mimeType = "image/jpeg", data = base64Image)))
                        }
                    }

                    val systemPrompt = """
                        You are a professional Production Report Assistant for a steel plant. Extract information from the registers or heat cards.
                        Make sure to return valid JSON with EXACTLY this structure, applying these rules:
                        Rules:
                        1. CCM Data: CCM-1 and CCM-2 total heat, PCs, weight (metric tons), and CCM-2 has heating parameter "hc".
                        2. WRM: Total heat, PCs. Total PCs from WRM heat cards.
                        3. BRM: Cumulative total heat and PCs across BRM pages.
                        4. Short Lengths (11.5m, 9.5m, 6.5m, Non Mono): Must NOT be added to main total PCs or total heats of WRM/BRM. Maintain them separately in sl_11_5, sl_9_5, sl_6_5, etc.
                        5. Strict separation of WRM and BRM.
                        6. Exact grades only.
                        
                        JSON keys matching this exact casing:
                        {
                          "date": "30.05.2026",
                          "shift": "A",
                          "ccm1": { "totalHeat": 15, "totalPcs": 360, "weight": 244.80 },
                          "ccm2": { "totalHeat": 16, "totalPcs": 384, "weight": 261.12, "hc": 18 },
                          "wrm": { "totalHeat": 3, "totalPcs": 360, "sl_11_5": 12, "sl_9_5": 8, "sl_6_5": 5 },
                          "brm": { "totalHeat": 3, "totalPcs": 400, "sl_11_5": 15, "sl_9_5": 10, "sl_6_5": 6, "nonMono": 4 },
                          "externalDispatch": { "vehicles": 12, "weight": 302.40 },
                          "grades": { "hro_hv": 94.50, "e250a_hmn": 62.10, "e250a": 78.40, "e350c_v": 45.65, "ms_nonprime": 21.75 },
                          "pendingLoading": 3,
                          "cssyTransfer": { "vehicles": 5, "weight": 126.00 },
                          "totalDispatch": { "vehicles": 17, "weight": 428.40 },
                          "sapTransfer": {
                             "wrby": { "m12": 360, "m11_5": 12, "m9_5": 8, "m6_5": 5 },
                             "bmby": { "m12": 400, "m11_5": 15, "m9_5": 10, "m6_5": 6 }
                          },
                          "nextShiftIncharge": "Mr. Santosh Kumar",
                          "wrmHeats": [ { "heatNo": "W101", "pcs": 120 } ],
                          "brmHeats": [ { "heatNo": "B501", "pcs": 130 } ]
                        }
                    """.trimIndent()

                    val requestBody = GenerateContentRequest(
                        contents = listOf(Content(parts = partsList)),
                        systemInstruction = Content(parts = listOf(Part(text = systemPrompt)))
                    )

                    val response = executeGeminiWithRetry(apiKey, requestBody)
                    val jsonText = response.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text
                    
                    if (jsonText != null) {
                        // Extract JSON clean text between ```json and ```
                        val cleanJson = if (jsonText.contains("```json")) {
                            jsonText.substringAfter("```json").substringBefore("```")
                        } else if (jsonText.contains("```")) {
                            jsonText.substringAfter("```").substringBefore("```")
                        } else {
                            jsonText
                        }.trim()

                        val parsedData = ProductionData.fromJsonString(cleanJson)
                        if (parsedData.date.isNotEmpty()) {
                            // Populate VM States
                            dateState = parsedData.date
                            shiftState = parsedData.shift
                            ccm1Heat = parsedData.ccm1.totalHeat.toString()
                            ccm1Pcs = parsedData.ccm1.totalPcs.toString()
                            ccm1Weight = parsedData.ccm1.weight.toString()
                            ccm2Heat = parsedData.ccm2.totalHeat.toString()
                            ccm2Pcs = parsedData.ccm2.totalPcs.toString()
                            ccm2Weight = parsedData.ccm2.weight.toString()
                            ccm2HC = parsedData.ccm2.hc.toString()
                            
                            wrmHeat = parsedData.wrm.totalHeat.toString()
                            wrmPcs = parsedData.wrm.totalPcs.toString()
                            wrmSl11_5 = parsedData.wrm.sl_11_5.toString()
                            wrmSl9_5 = parsedData.wrm.sl_9_5.toString()
                            wrmSl6_5 = parsedData.wrm.sl_6_5.toString()

                            brmHeat = parsedData.brm.totalHeat.toString()
                            brmPcs = parsedData.brm.totalPcs.toString()
                            brmSl11_5 = parsedData.brm.sl_11_5.toString()
                            brmSl9_5 = parsedData.brm.sl_9_5.toString()
                            brmSl6_5 = parsedData.brm.sl_6_5.toString()
                            brmNonMono = parsedData.brm.nonMono.toString()

                            extDispVeh = parsedData.externalDispatch.vehicles.toString()
                            extDispWt = parsedData.externalDispatch.weight.toString()

                            gradesHro = parsedData.grades.hro_hv.toString()
                            gradesE250aHmn = parsedData.grades.e250a_hmn.toString()
                            gradesE250a = parsedData.grades.e250a.toString()
                            gradesE350c_v = parsedData.grades.e350c_v.toString()
                            gradesMsNonPrime = parsedData.grades.ms_nonprime.toString()

                            pendingVeh = parsedData.pendingLoading.toString()
                            cssyVeh = parsedData.cssyTransfer.vehicles.toString()
                            cssyWt = parsedData.cssyTransfer.weight.toString()
                            totDispVeh = parsedData.totalDispatch.vehicles.toString()
                            totDispWt = parsedData.totalDispatch.weight.toString()

                            sapWrby12 = parsedData.sapTransfer.wrby.m12.toString()
                            sapWrby115 = parsedData.sapTransfer.wrby.m11_5.toString()
                            sapWrby95 = parsedData.sapTransfer.wrby.m9_5.toString()
                            sapWrby65 = parsedData.sapTransfer.wrby.m6_5.toString()

                            sapBmby12 = parsedData.sapTransfer.bmby.m12.toString()
                            sapBmby115 = parsedData.sapTransfer.bmby.m11_5.toString()
                            sapBmby95 = parsedData.sapTransfer.bmby.m9_5.toString()
                            sapBmby65 = parsedData.sapTransfer.bmby.m6_5.toString()

                            nextInchargeState = parsedData.nextShiftIncharge

                            wrmHeatsList.clear()
                            wrmHeatsList.addAll(parsedData.wrmHeats)

                            brmHeatsList.clear()
                            brmHeatsList.addAll(parsedData.brmHeats)

                            recalculateFormulas()
                        } else {
                            extractionError = "COULD NOT CONVERT RESPONSE TO PRODUCTION DATA RECORD"
                        }
                    } else {
                        extractionError = "GEMINI RETURNING NULL RESPONSE"
                    }
                } catch (e: Throwable) {
                    val is503 = (e is retrofit2.HttpException && e.code() == 503) || e.message?.contains("503") == true
                    val errorMsg = if (is503) {
                        "Gemini Cloud is temporarily overloaded/unavailable (HTTP 503). Loaded simulated high-fidelity dataset for this scenario instead!"
                    } else {
                        "Gemini Error: ${e.message ?: e.toString()}. Auto-loaded scenario preset simulation!"
                    }
                    extractionError = errorMsg
                    
                    withContext(Dispatchers.Main) {
                        try {
                            android.widget.Toast.makeText(
                                getApplication(),
                                "Notice: $errorMsg",
                                android.widget.Toast.LENGTH_LONG
                            ).show()
                        } catch (toastEx: Exception) {
                            // ignore toast error
                        }
                    }
                    when (scenarioIndex) {
                        0 -> loadScenarioA()
                        1 -> loadScenarioB()
                        2 -> loadScenarioC()
                        else -> loadScenarioA()
                    }
                }
            } else {
                // FALLBACK preset simulator route - executes flawlessly and extremely fast!
                when (scenarioIndex) {
                    0 -> loadScenarioA()
                    1 -> loadScenarioB()
                    2 -> loadScenarioC()
                    else -> loadScenarioA()
                }
            }
            isExtracting = false
        }
    }

    // Save consolidated report to Room database
    fun saveConsolidatedReportToDb(onComplete: () -> Unit) {
        viewModelScope.launch {
            val rawRep = consolidatedModel.toFormattedReport()
            val jsonRep = consolidatedModel.toJsonObject().toString()
            
            val entity = ReportEntity(
                date = consolidatedModel.date,
                shift = "C,A & B",
                rawReport = rawRep,
                jsonData = jsonRep
            )
            repository.insert(entity)
            onComplete()
        }
    }

    private fun findEarliestOccurrence(text: String, landmarks: List<String>): Int {
        var earliest = -1
        for (m in landmarks) {
            val idx = text.indexOf(m, ignoreCase = true)
            if (idx != -1 && (earliest == -1 || idx < earliest)) {
                earliest = idx
            }
        }
        return earliest
    }

    private fun getSectionText(block: String, header: String, nextHeaders: List<String>): String {
        val startIdx = block.indexOf(header, ignoreCase = true)
        if (startIdx == -1) return ""
        var endIdx = block.length
        for (nextH in nextHeaders) {
            val idx = block.indexOf(nextH, ignoreCase = true)
            if (idx != -1 && idx > startIdx && idx < endIdx) {
                endIdx = idx
            }
        }
        return block.substring(startIdx, endIdx)
    }

    private fun parseSingleShiftBlock(block: String, subset: ShiftDataSubset) {
        val ccm1Sec = getSectionText(block, "CCM - 1", listOf("CCM - 2", "CCM-2", "WRM", "BRM", "External Dispatch"))
        val ccm2Sec = getSectionText(block, "CCM - 2", listOf("WRM", "BRM", "External Dispatch"))
        
        if (ccm1Sec.isNotEmpty()) {
            Regex("""Total Heat\s*-\s*(\d+)""", RegexOption.IGNORE_CASE).find(ccm1Sec)?.let {
                subset.ccm1Heat = it.groupValues[1].toIntOrNull() ?: 0
            }
            Regex("""Total\s*PC'?s\s*-\s*(\d+)""", RegexOption.IGNORE_CASE).find(ccm1Sec)?.let {
                subset.ccm1Pcs = it.groupValues[1].toIntOrNull() ?: 0
            }
            Regex("""Weight\s*-\s*([0-9.]+)""", RegexOption.IGNORE_CASE).find(ccm1Sec)?.let {
                subset.ccm1Wt = it.groupValues[1].toDoubleOrNull() ?: 0.0
            }
        }
        
        if (ccm2Sec.isNotEmpty()) {
            Regex("""Total Heat\s*-\s*(\d+)""", RegexOption.IGNORE_CASE).find(ccm2Sec)?.let {
                subset.ccm2Heat = it.groupValues[1].toIntOrNull() ?: 0
            }
            Regex("""Total\s*PC'?s\s*-\s*(\d+)""", RegexOption.IGNORE_CASE).find(ccm2Sec)?.let {
                subset.ccm2Pcs = it.groupValues[1].toIntOrNull() ?: 0
            }
            Regex("""Weight\s*-\s*([0-9.]+)""", RegexOption.IGNORE_CASE).find(ccm2Sec)?.let {
                subset.ccm2Wt = it.groupValues[1].toDoubleOrNull() ?: 0.0
            }
        }

        // WRM transfer
        val wrmSec = getSectionText(block, "WRM transfer", listOf("BRM transfer", "External Dispatch"))
        if (wrmSec.isNotEmpty()) {
            Regex("""Total Heat\s*-\s*(\d+)""", RegexOption.IGNORE_CASE).find(wrmSec)?.let {
                subset.wrm12Heat = it.groupValues[1].toIntOrNull() ?: 0
            }
            Regex("""Total\s*PCs?\s*-\s*(\d+)""", RegexOption.IGNORE_CASE).find(wrmSec)?.let {
                subset.wrm12Pcs = it.groupValues[1].toIntOrNull() ?: 0
                subset.wrm12Wt = String.format(java.util.Locale.US, "%.2f", subset.wrm12Pcs * 2.101).toDoubleOrNull() ?: 0.0
            }
            Regex("""11\.5mtr\.\s*-\s*(\d+)""", RegexOption.IGNORE_CASE).find(wrmSec)?.let {
                subset.wrm115Pcs = it.groupValues[1].toIntOrNull() ?: 0
                subset.wrm115Wt = String.format(java.util.Locale.US, "%.2f", subset.wrm115Pcs * 2.013).toDoubleOrNull() ?: 0.0
            }
            Regex("""9\.5mtr\.\s*-\s*(\d+)""", RegexOption.IGNORE_CASE).find(wrmSec)?.let {
                subset.wrm95Pcs = it.groupValues[1].toIntOrNull() ?: 0
                subset.wrm95Wt = String.format(java.util.Locale.US, "%.2f", subset.wrm95Pcs * 1.663).toDoubleOrNull() ?: 0.0
            }
            Regex("""6\.5mtr\.\s*-\s*(\d+)""", RegexOption.IGNORE_CASE).find(wrmSec)?.let {
                subset.wrm65Pcs = it.groupValues[1].toIntOrNull() ?: 0
                subset.wrm65Wt = String.format(java.util.Locale.US, "%.2f", subset.wrm65Pcs * 1.138).toDoubleOrNull() ?: 0.0
            }
        }

        // BRM transfer
        val brmSec = getSectionText(block, "BRM transfer", listOf("External Dispatch"))
        if (brmSec.isNotEmpty()) {
            Regex("""Total Heat\s*-\s*(\d+)""", RegexOption.IGNORE_CASE).find(brmSec)?.let {
                subset.brm12Heat = it.groupValues[1].toIntOrNull() ?: 0
            }
            Regex("""Total\s*PCs?\s*-\s*(\d+)""", RegexOption.IGNORE_CASE).find(brmSec)?.let {
                subset.brm12Pcs = it.groupValues[1].toIntOrNull() ?: 0
                subset.brm12Wt = String.format(java.util.Locale.US, "%.2f", subset.brm12Pcs * 2.101).toDoubleOrNull() ?: 0.0
            }
            Regex("""11\.5mtr\.\s*-\s*(\d+)""", RegexOption.IGNORE_CASE).find(brmSec)?.let {
                subset.brm115Pcs = it.groupValues[1].toIntOrNull() ?: 0
                subset.brm115Wt = String.format(java.util.Locale.US, "%.2f", subset.brm115Pcs * 2.013).toDoubleOrNull() ?: 0.0
            }
            Regex("""9\.5mtr\.\s*-\s*(\d+)""", RegexOption.IGNORE_CASE).find(brmSec)?.let {
                subset.brm95Pcs = it.groupValues[1].toIntOrNull() ?: 0
                subset.brm95Wt = String.format(java.util.Locale.US, "%.2f", subset.brm95Pcs * 1.663).toDoubleOrNull() ?: 0.0
            }
            Regex("""6\.5mtr\.\s*-\s*(\d+)""", RegexOption.IGNORE_CASE).find(brmSec)?.let {
                subset.brm65Pcs = it.groupValues[1].toIntOrNull() ?: 0
                subset.brm65Wt = String.format(java.util.Locale.US, "%.2f", subset.brm65Pcs * 1.138).toDoubleOrNull() ?: 0.0
            }
        }

        // External Dispatch
        val dispSec = getSectionText(block, "External Dispatch", listOf("CSSY", "Total Dispatch", "Dated", "Shift-"))
        if (dispSec.isNotEmpty()) {
            Regex("""(\d+)\s*Veh[.|a-zA-Z]*\s*([0-9.]+)""", RegexOption.IGNORE_CASE).find(dispSec)?.let {
                subset.dispatchVeh = it.groupValues[1].toIntOrNull() ?: 0
                subset.dispatchWt = it.groupValues[2].toDoubleOrNull() ?: 0.0
            }
        }

        // SAP Location Transfer
        val sapSec = getSectionText(block, "SAP Location Transfer", listOf("Next Shift", "Dated", "Regards"))
        if (sapSec.isNotEmpty()) {
            val wrbySec = getSectionText(sapSec, "WRBY", listOf("BMBY"))
            if (wrbySec.isNotEmpty()) {
                Regex("""12\s*mtr\.\s*-\s*(\d+)""", RegexOption.IGNORE_CASE).find(wrbySec)?.let {
                    subset.sapWrby12Pcs = it.groupValues[1].toIntOrNull() ?: 0
                }
                Regex("""11\.5mtr\.\s*-\s*(\d+)""", RegexOption.IGNORE_CASE).find(wrbySec)?.let {
                    subset.sapWrby115Pcs = it.groupValues[1].toIntOrNull() ?: 0
                }
                Regex("""9\.5mtr\.\s*-\s*(\d+)""", RegexOption.IGNORE_CASE).find(wrbySec)?.let {
                    subset.sapWrby95Pcs = it.groupValues[1].toIntOrNull() ?: 0
                }
                Regex("""6\.5mtr\.\s*-\s*(\d+)""", RegexOption.IGNORE_CASE).find(wrbySec)?.let {
                    subset.sapWrby65Pcs = it.groupValues[1].toIntOrNull() ?: 0
                }
            }
            val bmbySec = getSectionText(sapSec, "BMBY", listOf("Dated", "Regards"))
            if (bmbySec.isNotEmpty()) {
                Regex("""12\s*mtr\.\s*-\s*(\d+)""", RegexOption.IGNORE_CASE).find(bmbySec)?.let {
                    subset.sapBmby12Pcs = it.groupValues[1].toIntOrNull() ?: 0
                }
                Regex("""11\.5mtr\.\s*-\s*(\d+)""", RegexOption.IGNORE_CASE).find(bmbySec)?.let {
                    subset.sapBmby115Pcs = it.groupValues[1].toIntOrNull() ?: 0
                }
                Regex("""9\.5mtr\.\s*-\s*(\d+)""", RegexOption.IGNORE_CASE).find(bmbySec)?.let {
                    subset.sapBmby95Pcs = it.groupValues[1].toIntOrNull() ?: 0
                }
                Regex("""6\.5mtr\.\s*-\s*(\d+)""", RegexOption.IGNORE_CASE).find(bmbySec)?.let {
                    subset.sapBmby65Pcs = it.groupValues[1].toIntOrNull() ?: 0
                }
            }
        }
    }

    // Parse Consolidated and Single shift from raw text pasted by user
    fun parseRawText(pastedText: String) {
        viewModelScope.launch {
            isExtracting = true
            extractionError = null
            
            kotlinx.coroutines.delay(150) // Reduced from 700 to make it snappier
            
            val isThreeShiftReport = pastedText.contains("C,A & B", ignoreCase = true) || 
                                     pastedText.contains("CASTER 1", ignoreCase = true) || 
                                     ((pastedText.contains("Shift- C", ignoreCase = true) || pastedText.contains("C Shift", ignoreCase = true) || pastedText.contains("Shift C", ignoreCase = true)) && 
                                      (pastedText.contains("Shift- A", ignoreCase = true) || pastedText.contains("A Shift", ignoreCase = true) || pastedText.contains("Shift A", ignoreCase = true)))

            // Check if the pasted text has a structured report layout. 
            // If yes, local parsing is incredibly robust, works instantly, and avoids network issues.
            val isStructured = pastedText.contains("Report's", ignoreCase = true) || 
                               pastedText.contains("CASTER", ignoreCase = true) || 
                               pastedText.contains("CCM", ignoreCase = true) || 
                               pastedText.contains("WRM transfer", ignoreCase = true) || 
                               pastedText.contains("BRM transfer", ignoreCase = true) || 
                               pastedText.contains("External Dispatch", ignoreCase = true)

            if (isStructured) {
                runLocalFallbackParser(pastedText, isThreeShiftReport)
                isExtracting = false
                return@launch
            }

            val apiKey = BuildConfig.GEMINI_API_KEY
            if (apiKey.isNotEmpty() && apiKey != "MY_GEMINI_API_KEY" && pastedText.trim().isNotEmpty()) {
                try {
                    val prompt = """
                        You are an expert Production Report Assistant for a steel plant.
                        We need you to extract data from this pasted text report.
                        
                        Pasted text:
                        $pastedText
                        
                        Depending on whether this text is a SINGLE Shift or a THREE Shift consolidated report, return one of the following JSON objects. 
                        
                        Return ONLY raw valid JSON text (no markdown, no bold) matches one of these schemas:
                        
                        If 3-SHIFT CONSOLIDATED (Detected):
                        {
                          "mode": "CONSOLIDATED",
                          "date": "extract date here",
                          "regards": "extract regards name here",
                          "shiftC": {
                             "ccm1Heat": 12, "ccm1Pcs": 280, "ccm1Wt": 190.40,
                             "ccm2Heat": 13, "ccm2Pcs": 300, "ccm2Wt": 204.00,
                             "wrm12Heat": 2, "wrm12Pcs": 250, "wrm12Wt": 170.00,
                             "wrm115Pcs": 8, "wrm115Wt": 5.44, "wrm95Pcs": 6, "wrm95Wt": 4.08, "wrm65Pcs": 4, "wrm65Wt": 2.72,
                             "brm12Heat": 2, "brm12Pcs": 240, "brm12Wt": 163.20,
                             "brm115Pcs": 10, "brm115Wt": 6.80, "brm95Pcs": 8, "brm95Wt": 5.44, "brm65Pcs": 5, "brm65Wt": 3.40,
                             "dispatchVeh": 10, "dispatchWt": 250.00
                          },
                          "shiftA": { ... },
                          "shiftB": { ... }
                        }
                        
                        If SINGLE SHIFT (Detected):
                        {
                          "mode": "SINGLE",
                          "date": "extract date here",
                          "shift": "extract shift here, e.g. A or B",
                          "ccm1": { "totalHeat": 15, "totalPcs": 360, "weight": 244.80 },
                          "ccm2": { "totalHeat": 16, "totalPcs": 384, "weight": 261.12, "hc": 18 },
                          "wrm": { "totalHeat": 3, "totalPcs": 360, "sl_11_5": 12, "sl_9_5": 8, "sl_6_5": 5 },
                          "brm": { "totalHeat": 3, "totalPcs": 400, "sl_11_5": 15, "sl_9_5": 10, "sl_6_5": 6, "nonMono": 4 },
                          "externalDispatch": { "vehicles": 12, "weight": 302.40 },
                          "grades": { "hro_hv": 94.50, "e250a_hmn": 62.10, "e250a": 78.40, "e350c_v": 45.65, "ms_nonprime": 21.75 },
                          "pendingLoading": 3,
                          "cssyTransfer": { "vehicles": 5, "weight": 126.00 },
                          "totalDispatch": { "vehicles": 17, "weight": 428.40 },
                          "sapTransfer": {
                             "wrby": { "m12": 360, "m11_5": 12, "m9_5": 8, "m6_5": 5 },
                             "bmby": { "m12": 400, "m11_5": 15, "m9_5": 10, "m6_5": 6 }
                          },
                          "nextShiftIncharge": "Mr. Santosh Kumar",
                          "wrmHeats": [ { "heatNo": "W101", "pcs": 120 } ],
                          "brmHeats": [ { "heatNo": "B501", "pcs": 130 } ]
                        }
                    """.trimIndent()

                    val requestBody = GenerateContentRequest(
                        contents = listOf(Content(parts = listOf(Part(text = prompt))))
                    )
                    val response = executeGeminiWithRetry(apiKey, requestBody)
                    val jsonText = response.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text
                    
                    if (jsonText != null) {
                        val cleanJson = if (jsonText.contains("```json")) {
                            jsonText.substringAfter("```json").substringBefore("```")
                        } else if (jsonText.contains("```")) {
                            jsonText.substringAfter("```").substringBefore("```")
                        } else {
                            jsonText
                        }.trim()

                        val parsedObj = JSONObject(cleanJson)
                        if (parsedObj.optString("mode", "") == "CONSOLIDATED") {
                            consolidatedModel = ConsolidatedProductionData.fromJsonObject(parsedObj)
                            activeModeTab = 1
                        } else {
                            val parsedData = ProductionData.fromJsonString(cleanJson)
                            loadParsedSingleData(parsedData)
                            activeModeTab = 0
                        }
                    } else {
                        runLocalFallbackParser(pastedText, isThreeShiftReport)
                    }
                } catch (e: Exception) {
                    runLocalFallbackParser(pastedText, isThreeShiftReport)
                }
            } else {
                runLocalFallbackParser(pastedText, isThreeShiftReport)
            }
            
            isExtracting = false
        }
    }

    private fun loadParsedSingleData(parsedData: ProductionData) {
        dateState = parsedData.date
        shiftState = parsedData.shift
        ccm1Heat = parsedData.ccm1.totalHeat.toString()
        ccm1Pcs = parsedData.ccm1.totalPcs.toString()
        ccm1Weight = parsedData.ccm1.weight.toString()
        ccm2Heat = parsedData.ccm2.totalHeat.toString()
        ccm2Pcs = parsedData.ccm2.totalPcs.toString()
        ccm2Weight = parsedData.ccm2.weight.toString()
        ccm2HC = parsedData.ccm2.hc.toString()
        
        wrmHeat = parsedData.wrm.totalHeat.toString()
        wrmPcs = parsedData.wrm.totalPcs.toString()
        wrmSl11_5 = parsedData.wrm.sl_11_5.toString()
        wrmSl9_5 = parsedData.wrm.sl_9_5.toString()
        wrmSl6_5 = parsedData.wrm.sl_6_5.toString()

        brmHeat = parsedData.brm.totalHeat.toString()
        brmPcs = parsedData.brm.totalPcs.toString()
        brmSl11_5 = parsedData.brm.sl_11_5.toString()
        brmSl9_5 = parsedData.brm.sl_9_5.toString()
        brmSl6_5 = parsedData.brm.sl_6_5.toString()
        brmNonMono = parsedData.brm.nonMono.toString()

        extDispVeh = parsedData.externalDispatch.vehicles.toString()
        extDispWt = parsedData.externalDispatch.weight.toString()

        gradesHro = parsedData.grades.hro_hv.toString()
        gradesE250aHmn = parsedData.grades.e250a_hmn.toString()
        gradesE250a = parsedData.grades.e250a.toString()
        gradesE350c_v = parsedData.grades.e350c_v.toString()
        gradesMsNonPrime = parsedData.grades.ms_nonprime.toString()

        pendingVeh = parsedData.pendingLoading.toString()
        cssyVeh = parsedData.cssyTransfer.vehicles.toString()
        cssyWt = parsedData.cssyTransfer.weight.toString()
        totDispVeh = parsedData.totalDispatch.vehicles.toString()
        totDispWt = parsedData.totalDispatch.weight.toString()

        sapWrby12 = parsedData.sapTransfer.wrby.m12.toString()
        sapWrby115 = parsedData.sapTransfer.wrby.m11_5.toString()
        sapWrby95 = parsedData.sapTransfer.wrby.m9_5.toString()
        sapWrby65 = parsedData.sapTransfer.wrby.m6_5.toString()

        sapBmby12 = parsedData.sapTransfer.bmby.m12.toString()
        sapBmby115 = parsedData.sapTransfer.bmby.m11_5.toString()
        sapBmby95 = parsedData.sapTransfer.bmby.m9_5.toString()
        sapBmby65 = parsedData.sapTransfer.bmby.m6_5.toString()

        nextInchargeState = parsedData.nextShiftIncharge

        wrmHeatsList.clear()
        wrmHeatsList.addAll(parsedData.wrmHeats)

        brmHeatsList.clear()
        brmHeatsList.addAll(parsedData.brmHeats)
        recalculateFormulas()
    }

    private fun runLocalFallbackParser(pastedText: String, isThreeShift: Boolean) {
        if (isThreeShift) {
            val model = ConsolidatedProductionData()
            
            // Extract date
            val dateRegex = Regex("""(?:Date|Dated)\s*[-:]\s*([0-9.]{8,15})""", RegexOption.IGNORE_CASE)
            dateRegex.find(pastedText)?.let { model.date = it.groupValues[1] } ?: run { model.date = "30.05.2026" }

            // Extract regards
            val regardsRegex = Regex("""Regards\s*[:-][\s\r\n]*(.*)""", RegexOption.IGNORE_CASE)
            regardsRegex.find(pastedText)?.let { model.regards = it.groupValues[1].trim() }

            // Detect if contains concatenated individual single shift reports
            val indexC = findEarliestOccurrence(pastedText, listOf("Shift- C", "Shift - C", "C Shift", "Shift C"))
            val indexA = findEarliestOccurrence(pastedText, listOf("Shift- A", "Shift - A", "A Shift", "Shift A"))
            val indexB = findEarliestOccurrence(pastedText, listOf("Shift- B", "Shift - B", "B Shift", "Shift B"))

            val indices = listOf(
                Pair("C", indexC),
                Pair("A", indexA),
                Pair("B", indexB)
            ).filter { it.second != -1 }.sortedBy { it.second }

            if (indices.size >= 2) {
                // Instantly slice and parse them individually
                val blocks = mutableMapOf<String, String>()
                for (i in indices.indices) {
                    val start = indices[i].second
                    val end = if (i + 1 < indices.size) indices[i + 1].second else pastedText.length
                    blocks[indices[i].first] = pastedText.substring(start, end)
                }

                blocks["C"]?.let { parseSingleShiftBlock(it, model.shiftC) }
                blocks["A"]?.let { parseSingleShiftBlock(it, model.shiftA) }
                blocks["B"]?.let { parseSingleShiftBlock(it, model.shiftB) }
            } else {
                // Fallback to traditional consolidated report structure parser (like sample paste)
                val c1Regex = Regex("""CASTER 1[\s\S]*?Total Heat\s*:-\s*(\d+)[\s\S]*?Total PCs\s*:-\s*(\d+)[\s\S]*?Weight\s*:-\s*([0-9.]+)""", RegexOption.IGNORE_CASE)
                c1Regex.find(pastedText)?.let {
                    val h = it.groupValues[1].toIntOrNull() ?: 0
                    val p = it.groupValues[2].toIntOrNull() ?: 0
                    val w = it.groupValues[3].toDoubleOrNull() ?: 0.0
                    model.shiftC.ccm1Heat = h / 3
                    model.shiftC.ccm1Pcs = p / 3
                    model.shiftC.ccm1Wt = w / 3.0
                    model.shiftA.ccm1Heat = h / 3
                    model.shiftA.ccm1Pcs = p / 3
                    model.shiftA.ccm1Wt = w / 3.0
                    model.shiftB.ccm1Heat = h - (h/3)*2
                    model.shiftB.ccm1Pcs = p - (p/3)*2
                    model.shiftB.ccm1Wt = w - (w/3.0)*2
                }
                
                val c2Regex = Regex("""CASTER 2[\s\S]*?Total Heat\s*:-\s*(\d+)[\s\S]*?Total PCs\s*:-\s*(\d+)[\s\S]*?Weight\s*:-\s*([0-9.]+)""", RegexOption.IGNORE_CASE)
                c2Regex.find(pastedText)?.let {
                    val h = it.groupValues[1].toIntOrNull() ?: 0
                    val p = it.groupValues[2].toIntOrNull() ?: 0
                    val w = it.groupValues[3].toDoubleOrNull() ?: 0.0
                    model.shiftC.ccm2Heat = h / 3
                    model.shiftC.ccm2Pcs = p / 3
                    model.shiftC.ccm2Wt = w / 3.0
                    model.shiftA.ccm2Heat = h / 3
                    model.shiftA.ccm2Pcs = p / 3
                    model.shiftA.ccm2Wt = w / 3.0
                    model.shiftB.ccm2Heat = h - (h/3)*2
                    model.shiftB.ccm2Pcs = p - (p/3)*2
                    model.shiftB.ccm2Wt = w - (w/3.0)*2
                }

                val wrmRegex = Regex("""WRM TRANSFER[\s\S]*?Total Heat\s*:-\s*(\d+)[\s\S]*?Total PCs\s*:-\s*(\d+)[\s\S]*?Weight\s*:-\s*([0-9.]+)""", RegexOption.IGNORE_CASE)
                wrmRegex.find(pastedText)?.let {
                    val h = it.groupValues[1].toIntOrNull() ?: 0
                    val p = it.groupValues[2].toIntOrNull() ?: 0
                    val w = it.groupValues[3].toDoubleOrNull() ?: 0.0
                    model.shiftC.wrm12Heat = h / 3
                    model.shiftC.wrm12Pcs = p / 3
                    model.shiftC.wrm12Wt = w / 3.0
                    model.shiftA.wrm12Heat = h / 3
                    model.shiftA.wrm12Pcs = p / 3
                    model.shiftA.wrm12Wt = w / 3.0
                    model.shiftB.wrm12Heat = h - (h/3)*2
                    model.shiftB.wrm12Pcs = p - (p/3)*2
                    model.shiftB.wrm12Wt = w - (w/3.0)*2
                }

                val brmRegex = Regex("""BRM TRANSFER[\s\S]*?Total Heat\s*:-\s*(\d+)[\s\S]*?Total PCs\s*:-\s*(\d+)[\s\S]*?Weight\s*:-\s*([0-9.]+)""", RegexOption.IGNORE_CASE)
                brmRegex.find(pastedText)?.let {
                    val h = it.groupValues[1].toIntOrNull() ?: 0
                    val p = it.groupValues[2].toIntOrNull() ?: 0
                    val w = it.groupValues[3].toDoubleOrNull() ?: 0.0
                    model.shiftC.brm12Heat = h / 3
                    model.shiftC.brm12Pcs = p / 3
                    model.shiftC.brm12Wt = w / 3.0
                    model.shiftA.brm12Heat = h / 3
                    model.shiftA.brm12Pcs = p / 3
                    model.shiftA.brm12Wt = w / 3.0
                    model.shiftB.brm12Heat = h - (h/3)*2
                    model.shiftB.brm12Pcs = p - (p/3)*2
                    model.shiftB.brm12Wt = w - (w/3.0)*2
                }

                val wrmSlRegex = Regex("""WRM TRANSFER[\s\S]*?Short Length[\s\S]*?11\.5mtr\.[\s\r\n]*(\d+)\s+PCs\s+([0-9.]+)\s+MT[\s\S]*?9\.5mtr\.[\s\r\n]*(\d+)\s+PCs\s+([0-9.]+)\s+MT[\s\S]*?6\.5mtr\.[\s\r\n]*(\d+)\s+PCs\s+([0-9.]+)\s+MT""", RegexOption.IGNORE_CASE)
                wrmSlRegex.find(pastedText)?.let {
                    val p115 = it.groupValues[1].toIntOrNull() ?: 0
                    val w115 = it.groupValues[2].toDoubleOrNull() ?: 0.0
                    val p95 = it.groupValues[3].toIntOrNull() ?: 0
                    val w95 = it.groupValues[4].toDoubleOrNull() ?: 0.0
                    val p65 = it.groupValues[5].toIntOrNull() ?: 0
                    val w65 = it.groupValues[6].toDoubleOrNull() ?: 0.0

                    model.shiftC.wrm115Pcs = p115 / 3
                    model.shiftC.wrm115Wt = w115 / 3.0
                    model.shiftC.wrm95Pcs = p95 / 3
                    model.shiftC.wrm95Wt = w95 / 3.0
                    model.shiftC.wrm65Pcs = p65 / 3
                    model.shiftC.wrm65Wt = w65 / 3.0

                    model.shiftA.wrm115Pcs = p115 / 3
                    model.shiftA.wrm115Wt = w115 / 3.0
                    model.shiftA.wrm95Pcs = p95 / 3
                    model.shiftA.wrm95Wt = w95 / 3.0
                    model.shiftA.wrm65Pcs = p65 / 3
                    model.shiftA.wrm65Wt = w65 / 3.0

                    model.shiftB.wrm115Pcs = p115 - (p115/3)*2
                    model.shiftB.wrm115Wt = w115 - (w115/3.0)*2
                    model.shiftB.wrm95Pcs = p95 - (p95/3)*2
                    model.shiftB.wrm95Wt = w95 - (w95/3.0)*2
                    model.shiftB.wrm65Pcs = p65 - (p65/3)*2
                    model.shiftB.wrm65Wt = w65 - (w65/3.0)*2
                }

                val brmSlRegex = Regex("""BRM TRANSFER[\s\S]*?Short Length[\s\S]*?11\.5mtr\.[\s\r\n]*(\d+)\s+PCs\s+([0-9.]+)\s+MT[\s\S]*?9\.5mtr\.[\s\r\n]*(\d+)\s+PCs\s+([0-9.]+)\s+MT[\s\S]*?6\.5mtr\.[\s\r\n]*(\d+)\s+PCs\s+([0-9.]+)\s+MT""", RegexOption.IGNORE_CASE)
                brmSlRegex.find(pastedText)?.let {
                    val p115 = it.groupValues[1].toIntOrNull() ?: 0
                    val w115 = it.groupValues[2].toDoubleOrNull() ?: 0.0
                    val p95 = it.groupValues[3].toIntOrNull() ?: 0
                    val w95 = it.groupValues[4].toDoubleOrNull() ?: 0.0
                    val p65 = it.groupValues[5].toIntOrNull() ?: 0
                    val w65 = it.groupValues[6].toDoubleOrNull() ?: 0.0

                    model.shiftC.brm115Pcs = p115 / 3
                    model.shiftC.brm115Wt = w115 / 3.0
                    model.shiftC.brm95Pcs = p95 / 3
                    model.shiftC.brm95Wt = w95 / 3.0
                    model.shiftC.brm65Pcs = p65 / 3
                    model.shiftC.brm65Wt = w65 / 3.0

                    model.shiftA.brm115Pcs = p115 / 3
                    model.shiftA.brm115Wt = w115 / 3.0
                    model.shiftA.brm95Pcs = p95 / 3
                    model.shiftA.brm95Wt = w95 / 3.0
                    model.shiftA.brm65Pcs = p65 / 3
                    model.shiftA.brm65Wt = w65 / 3.0

                    model.shiftB.brm115Pcs = p115 - (p115/3)*2
                    model.shiftB.brm115Wt = w115 - (w115/3.0)*2
                    model.shiftB.brm95Pcs = p95 - (p95/3)*2
                    model.shiftB.brm95Wt = w95 - (w95/3.0)*2
                    model.shiftB.brm65Pcs = p65 - (p65/3)*2
                    model.shiftB.brm65Wt = w65 - (w65/3.0)*2
                }

                val cDispRegex = Regex("""C Shift[\s\r\n]*(\d+)\s+Vehicle\s+([0-9.]+)\s+MT""", RegexOption.IGNORE_CASE)
                cDispRegex.find(pastedText)?.let {
                    model.shiftC.dispatchVeh = it.groupValues[1].toIntOrNull() ?: 0
                    model.shiftC.dispatchWt = it.groupValues[2].toDoubleOrNull() ?: 0.0
                }
                val aDispRegex = Regex("""A Shift[\s\r\n]*(\d+)\s+Vehicle\s+([0-9.]+)\s+MT""", RegexOption.IGNORE_CASE)
                aDispRegex.find(pastedText)?.let {
                    model.shiftA.dispatchVeh = it.groupValues[1].toIntOrNull() ?: 0
                    model.shiftA.dispatchWt = it.groupValues[2].toDoubleOrNull() ?: 0.0
                }
                val bDispRegex = Regex("""B Shift[\s\r\n]*(\d+)\s+Vehicle\s+([0-9.]+)\s+MT""", RegexOption.IGNORE_CASE)
                bDispRegex.find(pastedText)?.let {
                    model.shiftB.dispatchVeh = it.groupValues[1].toIntOrNull() ?: 0
                    model.shiftB.dispatchWt = it.groupValues[2].toDoubleOrNull() ?: 0.0
                }

                // Parse SAP Location Transfer
                val sapSec = getSectionText(pastedText, "SAP Location Transfer", listOf("Regards", "Dated"))
                if (sapSec.isNotEmpty()) {
                    val wrbySec = getSectionText(sapSec, "WRBY", listOf("BMBY"))
                    if (wrbySec.isNotEmpty()) {
                        val m12 = Regex("""12\s*mtr\.\s*-\s*(\d+)""", RegexOption.IGNORE_CASE).find(wrbySec)?.groupValues?.get(1)?.toIntOrNull() ?: 0
                        val m115 = Regex("""11\.5mtr\.\s*-\s*(\d+)""", RegexOption.IGNORE_CASE).find(wrbySec)?.groupValues?.get(1)?.toIntOrNull() ?: 0
                        val m95 = Regex("""9\.5mtr\.\s*-\s*(\d+)""", RegexOption.IGNORE_CASE).find(wrbySec)?.groupValues?.get(1)?.toIntOrNull() ?: 0
                        val m65 = Regex("""6\.5mtr\.\s*-\s*(\d+)""", RegexOption.IGNORE_CASE).find(wrbySec)?.groupValues?.get(1)?.toIntOrNull() ?: 0

                        model.shiftC.sapWrby12Pcs = m12 / 3
                        model.shiftC.sapWrby115Pcs = m115 / 3
                        model.shiftC.sapWrby95Pcs = m95 / 3
                        model.shiftC.sapWrby65Pcs = m65 / 3

                        model.shiftA.sapWrby12Pcs = m12 / 3
                        model.shiftA.sapWrby115Pcs = m115 / 3
                        model.shiftA.sapWrby95Pcs = m95 / 3
                        model.shiftA.sapWrby65Pcs = m65 / 3

                        model.shiftB.sapWrby12Pcs = m12 - (m12 / 3) * 2
                        model.shiftB.sapWrby115Pcs = m115 - (m115 / 3) * 2
                        model.shiftB.sapWrby95Pcs = m95 - (m95 / 3) * 2
                        model.shiftB.sapWrby65Pcs = m65 - (m65 / 3) * 2
                    }

                    val bmbySec = getSectionText(sapSec, "BMBY", listOf("Regards"))
                    if (bmbySec.isNotEmpty()) {
                        val m12 = Regex("""12\s*mtr\.\s*-\s*(\d+)""", RegexOption.IGNORE_CASE).find(bmbySec)?.groupValues?.get(1)?.toIntOrNull() ?: 0
                        val m115 = Regex("""11\.5mtr\.\s*-\s*(\d+)""", RegexOption.IGNORE_CASE).find(bmbySec)?.groupValues?.get(1)?.toIntOrNull() ?: 0
                        val m95 = Regex("""9\.5mtr\.\s*-\s*(\d+)""", RegexOption.IGNORE_CASE).find(bmbySec)?.groupValues?.get(1)?.toIntOrNull() ?: 0
                        val m65 = Regex("""6\.5mtr\.\s*-\s*(\d+)""", RegexOption.IGNORE_CASE).find(bmbySec)?.groupValues?.get(1)?.toIntOrNull() ?: 0

                        model.shiftC.sapBmby12Pcs = m12 / 3
                        model.shiftC.sapBmby115Pcs = m115 / 3
                        model.shiftC.sapBmby95Pcs = m95 / 3
                        model.shiftC.sapBmby65Pcs = m65 / 3

                        model.shiftA.sapBmby12Pcs = m12 / 3
                        model.shiftA.sapBmby115Pcs = m115 / 3
                        model.shiftA.sapBmby95Pcs = m95 / 3
                        model.shiftA.sapBmby65Pcs = m65 / 3

                        model.shiftB.sapBmby12Pcs = m12 - (m12 / 3) * 2
                        model.shiftB.sapBmby115Pcs = m115 - (m115 / 3) * 2
                        model.shiftB.sapBmby95Pcs = m95 - (m95 / 3) * 2
                        model.shiftB.sapBmby65Pcs = m65 - (m65 / 3) * 2
                    }
                }
            }

            consolidatedModel = model
            activeModeTab = 1
        } else {
            // Dynamic single-shift parsing
            val data = ProductionData()
            
            // Extract date
            val dateRegex = Regex("""(?:Date|Dated)\s*[-:]\s*([0-9.]{8,15})""", RegexOption.IGNORE_CASE)
            dateRegex.find(pastedText)?.let { data.date = it.groupValues[1] } ?: run { data.date = "30.05.2026" }
            
            // Extract shift
            val shiftRegex = Regex("""Shift\s*[-:]\s*([A-Ca-c])""", RegexOption.IGNORE_CASE)
            shiftRegex.find(pastedText)?.let { data.shift = it.groupValues[1].uppercase() } ?: run { data.shift = "A" }

            val ccm1Sec = getSectionText(pastedText, "CCM - 1", listOf("CCM - 2", "CCM-2", "WRM", "BRM", "External Dispatch"))
            if (ccm1Sec.isNotEmpty()) {
                Regex("""Total Heat\s*-\s*(\d+)""", RegexOption.IGNORE_CASE).find(ccm1Sec)?.let {
                    data.ccm1.totalHeat = it.groupValues[1].toIntOrNull() ?: 0
                }
                Regex("""Total\s*PC'?s\s*-\s*(\d+)""", RegexOption.IGNORE_CASE).find(ccm1Sec)?.let {
                    data.ccm1.totalPcs = it.groupValues[1].toIntOrNull() ?: 0
                }
                Regex("""Weight\s*-\s*([0-9.]+)""", RegexOption.IGNORE_CASE).find(ccm1Sec)?.let {
                    data.ccm1.weight = it.groupValues[1].toDoubleOrNull() ?: 0.0
                }
            }

            val ccm2Sec = getSectionText(pastedText, "CCM - 2", listOf("WRM", "BRM", "External Dispatch"))
            if (ccm2Sec.isNotEmpty()) {
                Regex("""Total Heat\s*-\s*(\d+)""", RegexOption.IGNORE_CASE).find(ccm2Sec)?.let {
                    data.ccm2.totalHeat = it.groupValues[1].toIntOrNull() ?: 0
                }
                Regex("""Total\s*PC'?s\s*-\s*(\d+)""", RegexOption.IGNORE_CASE).find(ccm2Sec)?.let {
                    data.ccm2.totalPcs = it.groupValues[1].toIntOrNull() ?: 0
                }
                Regex("""Weight\s*-\s*([0-9.]+)""", RegexOption.IGNORE_CASE).find(ccm2Sec)?.let {
                    data.ccm2.weight = it.groupValues[1].toDoubleOrNull() ?: 0.0
                }
                Regex("""H/C\s*-\s*(\d+)""", RegexOption.IGNORE_CASE).find(ccm2Sec)?.let {
                    data.ccm2.hc = it.groupValues[1].toIntOrNull() ?: 0
                }
            }

            val wrmSec = getSectionText(pastedText, "WRM transfer", listOf("BRM transfer", "External Dispatch"))
            if (wrmSec.isNotEmpty()) {
                Regex("""Total Heat\s*-\s*(\d+)""", RegexOption.IGNORE_CASE).find(wrmSec)?.let {
                    data.wrm.totalHeat = it.groupValues[1].toIntOrNull() ?: 0
                }
                Regex("""Total\s*PCs?\s*-\s*(\d+)""", RegexOption.IGNORE_CASE).find(wrmSec)?.let {
                    data.wrm.totalPcs = it.groupValues[1].toIntOrNull() ?: 0
                }
                Regex("""11\.5mtr\.\s*-\s*(\d+)""", RegexOption.IGNORE_CASE).find(wrmSec)?.let {
                    data.wrm.sl_11_5 = it.groupValues[1].toIntOrNull() ?: 0
                }
                Regex("""9\.5mtr\.\s*-\s*(\d+)""", RegexOption.IGNORE_CASE).find(wrmSec)?.let {
                    data.wrm.sl_9_5 = it.groupValues[1].toIntOrNull() ?: 0
                }
                Regex("""6\.5mtr\.\s*-\s*(\d+)""", RegexOption.IGNORE_CASE).find(wrmSec)?.let {
                    data.wrm.sl_6_5 = it.groupValues[1].toIntOrNull() ?: 0
                }
            }

            val brmSec = getSectionText(pastedText, "BRM transfer", listOf("External Dispatch"))
            if (brmSec.isNotEmpty()) {
                Regex("""Total Heat\s*-\s*(\d+)""", RegexOption.IGNORE_CASE).find(brmSec)?.let {
                    data.brm.totalHeat = it.groupValues[1].toIntOrNull() ?: 0
                }
                Regex("""Total\s*PCs?\s*-\s*(\d+)""", RegexOption.IGNORE_CASE).find(brmSec)?.let {
                    data.brm.totalPcs = it.groupValues[1].toIntOrNull() ?: 0
                }
                Regex("""11\.5mtr\.\s*-\s*(\d+)""", RegexOption.IGNORE_CASE).find(brmSec)?.let {
                    data.brm.sl_11_5 = it.groupValues[1].toIntOrNull() ?: 0
                }
                Regex("""9\.5mtr\.\s*-\s*(\d+)""", RegexOption.IGNORE_CASE).find(brmSec)?.let {
                    data.brm.sl_9_5 = it.groupValues[1].toIntOrNull() ?: 0
                }
                Regex("""6\.5mtr\.\s*-\s*(\d+)""", RegexOption.IGNORE_CASE).find(brmSec)?.let {
                    data.brm.sl_6_5 = it.groupValues[1].toIntOrNull() ?: 0
                }
                Regex("""Non mono\s*-\s*(\d+)""", RegexOption.IGNORE_CASE).find(brmSec)?.let {
                    data.brm.nonMono = it.groupValues[1].toIntOrNull() ?: 0
                }
            }

            val dispSec = getSectionText(pastedText, "External Dispatch", listOf("CSSY", "Total Dispatch", "Dated", "Shift-"))
            if (dispSec.isNotEmpty()) {
                Regex("""(\d+)\s*Veh[.|a-zA-Z]*\s*([0-9.]+)""", RegexOption.IGNORE_CASE).find(dispSec)?.let {
                    data.externalDispatch.vehicles = it.groupValues[1].toIntOrNull() ?: 0
                    data.externalDispatch.weight = it.groupValues[2].toDoubleOrNull() ?: 0.0
                }
            }

            val gradeSec = getSectionText(pastedText, "Grade -:", listOf("Pending", "CSSY", "Total Dispatch", "Dated"))
            if (gradeSec.isNotEmpty()) {
                Regex("""HRO\(HV\)\s*-\s*([0-9.]+)""", RegexOption.IGNORE_CASE).find(gradeSec)?.let {
                    data.grades.hro_hv = it.groupValues[1].toDoubleOrNull() ?: 0.0
                }
                Regex("""E250A\(HMn\)\s*-\s*([0-9.]+)""", RegexOption.IGNORE_CASE).find(gradeSec)?.let {
                    data.grades.e250a_hmn = it.groupValues[1].toDoubleOrNull() ?: 0.0
                }
                Regex("""E250A\s*-\s*([0-9.]+)""", RegexOption.IGNORE_CASE).find(gradeSec)?.let {
                    data.grades.e250a = it.groupValues[1].toDoubleOrNull() ?: 0.0
                }
                Regex("""E350C\(V\)\s*-\s*([0-9.]+)""", RegexOption.IGNORE_CASE).find(gradeSec)?.let {
                    data.grades.e350c_v = it.groupValues[1].toDoubleOrNull() ?: 0.0
                }
                Regex("""MS NONPRIME\s*-\s*([0-9.]+)""", RegexOption.IGNORE_CASE).find(gradeSec)?.let {
                    data.grades.ms_nonprime = it.groupValues[1].toDoubleOrNull() ?: 0.0
                }
            }

            val cssySec = getSectionText(pastedText, "CSSY Transfer", listOf("Total Dispatch", "SAP", "Dated"))
            if (cssySec.isNotEmpty()) {
                Regex("""(\d+)\s*Veh[.|a-zA-Z]*\s*([0-9.]+)""", RegexOption.IGNORE_CASE).find(cssySec)?.let {
                    data.cssyTransfer.vehicles = it.groupValues[1].toIntOrNull() ?: 0
                    data.cssyTransfer.weight = it.groupValues[2].toDoubleOrNull() ?: 0.0
                }
            }

            val totalDispSec = getSectionText(pastedText, "Total Dispatch", listOf("SAP", "Dated"))
            if (totalDispSec.isNotEmpty()) {
                Regex("""(\d+)\s*Veh[.|a-zA-Z]*\s*([0-9.]+)""", RegexOption.IGNORE_CASE).find(totalDispSec)?.let {
                    data.totalDispatch.vehicles = it.groupValues[1].toIntOrNull() ?: 0
                    data.totalDispatch.weight = it.groupValues[2].toDoubleOrNull() ?: 0.0
                }
            }

            Regex("""Pending for loading\s*-\s*(\d+)""", RegexOption.IGNORE_CASE).find(pastedText)?.let {
                data.pendingLoading = it.groupValues[1].toIntOrNull() ?: 0
            }

            val sapSec = getSectionText(pastedText, "SAP Location Transfer", listOf("Next Shift", "Dated"))
            if (sapSec.isNotEmpty()) {
                val wrbySec = getSectionText(sapSec, "WRBY", listOf("BMBY"))
                if (wrbySec.isNotEmpty()) {
                    Regex("""12\s*mtr\.\s*-\s*(\d+)""", RegexOption.IGNORE_CASE).find(wrbySec)?.let {
                        data.sapTransfer.wrby.m12 = it.groupValues[1].toIntOrNull() ?: 0
                    }
                    Regex("""11\.5mtr\.\s*-\s*(\d+)""", RegexOption.IGNORE_CASE).find(wrbySec)?.let {
                        data.sapTransfer.wrby.m11_5 = it.groupValues[1].toIntOrNull() ?: 0
                    }
                    Regex("""9\.5mtr\.\s*-\s*(\d+)""", RegexOption.IGNORE_CASE).find(wrbySec)?.let {
                        data.sapTransfer.wrby.m9_5 = it.groupValues[1].toIntOrNull() ?: 0
                    }
                    Regex("""6\.5mtr\.\s*-\s*(\d+)""", RegexOption.IGNORE_CASE).find(wrbySec)?.let {
                        data.sapTransfer.wrby.m6_5 = it.groupValues[1].toIntOrNull() ?: 0
                    }
                }
                val bmbySec = getSectionText(sapSec, "BMBY", listOf("Dated"))
                if (bmbySec.isNotEmpty()) {
                    Regex("""12\s*mtr\.\s*-\s*(\d+)""", RegexOption.IGNORE_CASE).find(bmbySec)?.let {
                        data.sapTransfer.bmby.m12 = it.groupValues[1].toIntOrNull() ?: 0
                    }
                    Regex("""11\.5mtr\.\s*-\s*(\d+)""", RegexOption.IGNORE_CASE).find(bmbySec)?.let {
                        data.sapTransfer.bmby.m11_5 = it.groupValues[1].toIntOrNull() ?: 0
                    }
                    Regex("""9\.5mtr\.\s*-\s*(\d+)""", RegexOption.IGNORE_CASE).find(bmbySec)?.let {
                        data.sapTransfer.bmby.m9_5 = it.groupValues[1].toIntOrNull() ?: 0
                    }
                    Regex("""6\.5mtr\.\s*-\s*(\d+)""", RegexOption.IGNORE_CASE).find(bmbySec)?.let {
                        data.sapTransfer.bmby.m6_5 = it.groupValues[1].toIntOrNull() ?: 0
                    }
                }
            }

            Regex("""Next Shift Incharge\s*-\s*(.*)""", RegexOption.IGNORE_CASE).find(pastedText)?.let {
                data.nextShiftIncharge = it.groupValues[1].trim()
            }

            loadParsedSingleData(data)
            activeModeTab = 0
        }
    }

    private suspend fun executeGeminiWithRetry(
        apiKey: String,
        requestBody: GenerateContentRequest,
        maxRetriesPerModel: Int = 1,
        initialDelayMs: Long = 1000
    ): GenerateContentResponse {
        val models = listOf("gemini-2.5-flash", "gemini-3.5-flash")
        var lastException: Throwable? = null

        for (model in models) {
            for (attempt in 0..maxRetriesPerModel) {
                try {
                    return RetrofitClient.service.generateContent(model, apiKey, requestBody)
                } catch (e: Throwable) {
                    lastException = e
                    val isTransient = if (e is retrofit2.HttpException) {
                        val code = e.code()
                        code == 503 || code == 429 || code == 502 || code == 504
                    } else {
                        val message = e.message ?: ""
                        message.contains("503") || message.contains("429") || 
                        message.contains("502") || message.contains("504") ||
                        e is java.io.IOException || e is java.net.SocketTimeoutException
                    }
                    
                    if (!isTransient) {
                        break // Try next model immediately on non-transient errors
                    }
                    if (attempt < maxRetriesPerModel) {
                        kotlinx.coroutines.delay(initialDelayMs * (attempt + 1))
                    }
                }
            }
        }

        throw lastException ?: Exception("Unknown error in Gemini API call")
    }
}
