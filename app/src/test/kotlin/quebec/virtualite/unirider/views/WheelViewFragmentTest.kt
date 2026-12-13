package quebec.virtualite.unirider.views

import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import androidx.core.view.isVisible
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.ExtendWith
import org.mockito.BDDMockito.doNothing
import org.mockito.BDDMockito.given
import org.mockito.Mock
import org.mockito.Mockito.doReturn
import org.mockito.Mockito.lenient
import org.mockito.Mockito.never
import org.mockito.Mockito.verify
import org.mockito.Spy
import org.mockito.junit.jupiter.MockitoExtension
import org.mockito.kotlin.any
import org.mockito.kotlin.argumentCaptor
import org.mockito.kotlin.atLeastOnce
import org.mockito.kotlin.verifyNoInteractions
import quebec.virtualite.unirider.R
import quebec.virtualite.unirider.bluetooth.WheelInfo
import quebec.virtualite.unirider.services.CalculatorService
import quebec.virtualite.unirider.services.CalculatorService.EstimatedValues
import quebec.virtualite.unirider.test.domain.TestConstants.CHARGE
import quebec.virtualite.unirider.test.domain.TestConstants.DEVICE_ADDR
import quebec.virtualite.unirider.test.domain.TestConstants.DEVICE_NAME
import quebec.virtualite.unirider.test.domain.TestConstants.ITEM_SOLD
import quebec.virtualite.unirider.test.domain.TestConstants.KM
import quebec.virtualite.unirider.test.domain.TestConstants.KM_NEW
import quebec.virtualite.unirider.test.domain.TestConstants.KM_NEW_RAW
import quebec.virtualite.unirider.test.domain.TestConstants.KM_NONE
import quebec.virtualite.unirider.test.domain.TestConstants.MILEAGE
import quebec.virtualite.unirider.test.domain.TestConstants.MILEAGE_NEW
import quebec.virtualite.unirider.test.domain.TestConstants.MILEAGE_NEW_RAW
import quebec.virtualite.unirider.test.domain.TestConstants.NAME
import quebec.virtualite.unirider.test.domain.TestConstants.PERCENTAGE
import quebec.virtualite.unirider.test.domain.TestConstants.PREMILEAGE
import quebec.virtualite.unirider.test.domain.TestConstants.REMAINING_RANGE
import quebec.virtualite.unirider.test.domain.TestConstants.S18_1_CONNECTED
import quebec.virtualite.unirider.test.domain.TestConstants.S18_1_DISCONNECTED
import quebec.virtualite.unirider.test.domain.TestConstants.SHERMAN_MAX_3_SOLD
import quebec.virtualite.unirider.test.domain.TestConstants.TEMPERATURE_NEW_RAW
import quebec.virtualite.unirider.test.domain.TestConstants.TOTAL_RANGE
import quebec.virtualite.unirider.test.domain.TestConstants.VOLTAGE
import quebec.virtualite.unirider.test.domain.TestConstants.VOLTAGE_INITIAL
import quebec.virtualite.unirider.test.domain.TestConstants.VOLTAGE_NEW
import quebec.virtualite.unirider.test.domain.TestConstants.VOLTAGE_NEW5
import quebec.virtualite.unirider.test.domain.TestConstants.VOLTAGE_NEW_RAW
import quebec.virtualite.unirider.views.BaseFragment.Companion.wheel

@ExtendWith(MockitoExtension::class)
class WheelViewFragmentTest : FragmentTestBase(WheelViewFragment::class.java)
{
    val INVALID_KM = null
    val INVALID_VOLTAGE_ACTUAL = null

    val INITIAL_WHEEL = S18_1_DISCONNECTED

    @Spy
    lateinit var fragment: WheelViewFragment

    @Mock
    lateinit var mockedButtonCharge: Button

    @Mock
    lateinit var mockedButtonConnect: Button

    @Mock
    lateinit var mockedButtonEdit: Button

    @Mock
    lateinit var mockedCalculatorService: CalculatorService

    @Mock
    lateinit var mockedEditKm: EditText

    @Mock
    lateinit var mockedEditVoltageActual: EditText

    @Mock
    lateinit var mockedLabelBattery: TextView

    @Mock
    lateinit var mockedLabelBtName: TextView

    @Mock
    lateinit var mockedLabelCharge: TextView

    @Mock
    lateinit var mockedLabelRemainingRange: TextView

    @Mock
    lateinit var mockedLabelTotalRange: TextView

    @Mock
    lateinit var mockedTextBattery: TextView

    @Mock
    lateinit var mockedTextBtAddr: TextView

    @Mock
    lateinit var mockedTextBtName: TextView

    @Mock
    lateinit var mockedTextCharge: TextView

    @Mock
    lateinit var mockedTextMileage: TextView

    @Mock
    lateinit var mockedTextName: TextView

    @Mock
    lateinit var mockedTextRemainingRange: TextView

    @Mock
    lateinit var mockedTextTotalRange: TextView

    @Mock
    lateinit var mockedTextVoltageInitial: TextView

    @BeforeEach
    fun before()
    {
        injectMocks()
        injectCommons(fragment)

        wheel = INITIAL_WHEEL

        mockExternal()
        mockFields()
        mockFragments()
        mockStrings()
    }

    @Test
    fun clearDisplay()
    {
        // Given
        doNothing().`when`(fragment).clearPercentage()
        doNothing().`when`(fragment).clearEstimates()

        // When
        fragment.clearDisplay()

        // Then
        verify(fragment).clearPercentage()
        verify(fragment).clearEstimates()
    }

    @Test
    fun clearEstimates()
    {
        // When
        fragment.clearEstimates()

        // Then
        verify(mockedTextCharge).isVisible = false
        verify(mockedLabelCharge).isVisible = false
        verify(mockedTextRemainingRange).isVisible = false
        verify(mockedLabelRemainingRange).isVisible = false
        verify(mockedTextTotalRange).isVisible = false
        verify(mockedLabelTotalRange).isVisible = false
        verify(mockedWidgets).disable(mockedButtonCharge)
    }

    @Test
    fun clearPercentage()
    {
        // When
        fragment.clearPercentage()

        // Then
        verify(mockedTextBattery).isVisible = false
        verify(mockedLabelBattery).isVisible = false
    }

    @Test
    fun onCreateView()
    {
        // When
        fragment.onCreateView(mockedInflater, mockedContainer, SAVED_INSTANCE_STATE)

        // Then
        verifyInflate(R.layout.wheel_view_fragment)
    }

    @Test
    fun onViewCreated()
    {
        // Given
        mockInitialDisplay()

        // When
        fragment.onViewCreated(mockedView, mockedBundle)

        // Then
        verifyFieldAssignment(R.id.button_charge, fragment.buttonCharge, mockedButtonCharge)
        verifyFieldAssignment(R.id.button_connect, fragment.buttonConnect, mockedButtonConnect)
        verifyFieldAssignment(R.id.button_edit, fragment.buttonEdit, mockedButtonEdit)
        verifyFieldAssignment(R.id.edit_km, fragment.editKm, mockedEditKm)
        verifyFieldAssignment(R.id.edit_voltage_actual, fragment.editVoltageActual, mockedEditVoltageActual)
        verifyFieldAssignment(R.id.label_battery, fragment.labelBattery, mockedLabelBattery)
        verifyFieldAssignment(R.id.label_bt_name, fragment.labelBtName, mockedLabelBtName)
        verifyFieldAssignment(R.id.label_charge, fragment.labelCharge, mockedLabelCharge)
        verifyFieldAssignment(R.id.label_remaining_range, fragment.labelRemainingRange, mockedLabelRemainingRange)
        verifyFieldAssignment(R.id.label_total_range, fragment.labelTotalRange, mockedLabelTotalRange)
        verifyFieldAssignment(R.id.view_battery, fragment.textBattery, mockedTextBattery)
        verifyFieldAssignment(R.id.view_bt_addr, fragment.textBtAddr, mockedTextBtAddr)
        verifyFieldAssignment(R.id.view_bt_name, fragment.textBtName, mockedTextBtName)
        verifyFieldAssignment(R.id.view_charge, fragment.textCharge, mockedTextCharge)
        verifyFieldAssignment(R.id.view_mileage, fragment.textMileage, mockedTextMileage)
        verifyFieldAssignment(R.id.view_name, fragment.textName, mockedTextName)
        verifyFieldAssignment(R.id.view_remaining_range, fragment.textRemainingRange, mockedTextRemainingRange)
        verifyFieldAssignment(R.id.view_total_range, fragment.textTotalRange, mockedTextTotalRange)
        verifyFieldAssignment(R.id.view_voltage_initial, fragment.textVoltageInitial, mockedTextVoltageInitial)

        verifyOnClick(mockedButtonCharge)
        verifyOnClick(mockedButtonConnect)
        verifyOnClick(mockedButtonEdit)
        verifyOnUpdateText(mockedEditKm)
        verifyOnUpdateText(mockedEditVoltageActual)
        verifyOnLongClick(mockedTextBtName)

        verify(fragment).initialDisplayWheel()
        verify(mockedTextMileage).text = "${PREMILEAGE + MILEAGE}"
        verify(mockedTextVoltageInitial).text = "$VOLTAGE_INITIAL"

        assertThat(fragment.buttonCharge).isEqualTo(mockedButtonCharge)
        assertThat(fragment.textBtName).isEqualTo(mockedTextBtName)
        assertThat(fragment.textCharge).isEqualTo(mockedTextCharge)
        assertThat(fragment.textMileage).isEqualTo(mockedTextMileage)
        assertThat(fragment.textName).isEqualTo(mockedTextName)
        assertThat(fragment.textRemainingRange).isEqualTo(mockedTextRemainingRange)
        assertThat(fragment.textTotalRange).isEqualTo(mockedTextTotalRange)
    }

    @Test
    fun onViewCreated_whenWheelIsSold()
    {
        // Given
        wheel = SHERMAN_MAX_3_SOLD

        // When
        fragment.onViewCreated(mockedView, mockedBundle)

        // Then
        verify(fragment).initialDisplaySoldWheel()
    }

    @Test
    fun onCharge_withConnectedWheel()
    {
        // Given
        wheel = S18_1_CONNECTED

        doNothing().`when`(fragment).startCharging()

        // When
        fragment.onCharge().invoke(mockedView)

        // Then
        argumentCaptor<() -> Unit>().apply {
            verify(fragment).reconnect(capture())
            firstValue.invoke()
        }

        verify(fragment).startCharging()
    }

    @Test
    fun onCharge_withDisconnectedWheel()
    {
        // Given
        wheel = S18_1_DISCONNECTED

        doNothing().`when`(fragment).startCharging()

        // When
        fragment.onCharge().invoke(mockedView)

        // Then
        verify(fragment).startCharging()
        verify(fragment, never()).reconnect(any())
    }

    @Test
    fun onConnect_withConnectedWheel()
    {
        // Given
        wheel = S18_1_CONNECTED

        // When
        fragment.onConnect().invoke(mockedView)

        // Then
        verify(fragment).reconnect()
    }

    @Test
    fun onConnect_withDisconnectedWheel()
    {
        // Given
        wheel = S18_1_DISCONNECTED

        // When
        fragment.onConnect().invoke(mockedView)

        // Then
        verify(fragment).scan()
    }

    @Test
    fun onDisconnect()
    {
        // When
        fragment.onDisconnect().invoke(mockedView)

        // Then
        verify(mockedFragments).navigateTo(R.id.action_WheelViewFragment_to_WheelConfirmationDisconnectFragment)
    }

    @Test
    fun onEdit()
    {
        // When
        fragment.onEdit().invoke(mockedView)

        // Then
        verify(mockedFragments).navigateTo(R.id.action_WheelViewFragment_to_WheelEditFragment)
    }

    @Test
    fun onUpdateKm()
    {
        // Given
        doReturn(KM).`when`(fragment).parseKm("$KM")
        doReturn(VOLTAGE).`when`(fragment).readVoltageActual()

        doNothing().`when`(fragment).refreshDisplay(VOLTAGE, KM)

        // When
        fragment.onUpdateKm().invoke("$KM")

        // Then
        verify(fragment).parseKm("$KM")
        verify(fragment).readVoltageActual()

        verify(fragment).refreshDisplay(VOLTAGE, KM)
    }

    @Test
    fun onUpdateVoltageActual()
    {
        // Given
        doReturn(VOLTAGE_NEW).`when`(fragment).parseVoltage("$VOLTAGE_NEW_RAW ")
        doReturn(KM).`when`(fragment).readKm()
        doNothing().`when`(fragment).refreshDisplay(VOLTAGE_NEW, KM)

        // When
        fragment.onUpdateVoltageActual().invoke("$VOLTAGE_NEW_RAW ")

        // Then
        verify(fragment).parseVoltage("$VOLTAGE_NEW_RAW ")
        verify(fragment).readKm()

        verify(fragment).refreshDisplay(VOLTAGE_NEW, KM)
    }

    @Test
    fun initialDisplayBluetoothSettings()
    {
        // Given
        wheel = S18_1_CONNECTED

        // When
        fragment.initialDisplayBluetoothSettings()

        // Then
        verify(mockedTextBtName).text = DEVICE_NAME
        verify(mockedTextBtAddr).text = DEVICE_ADDR
        verify(mockedLabelBtName, atLeastOnce()).isVisible = true
    }

    @Test
    fun initialDisplaySoldWheel()
    {
        // When
        fragment.initialDisplaySoldWheel()

        // Then
        verify(mockedFragments).string(R.string.label_wheel_sold)

        verify(mockedTextName).text = "${wheel?.name} ($ITEM_SOLD)"
        verify(mockedButtonCharge).isVisible = false
        verify(mockedButtonConnect).isVisible = false

        verify(fragment, never()).refreshDisplay(any<Float>(), any<Float>())
    }

    @Test
    fun initialDisplayWheel_whenConnected()
    {
        // Given
        mockRefreshDisplay(VOLTAGE, KM)

        wheel = S18_1_CONNECTED

        // When
        fragment.initialDisplayWheel()

        // Then
        verify(mockedTextName).text = NAME
        verify(fragment).initialDisplayBluetoothSettings()

        verify(fragment).refreshDisplay(VOLTAGE, KM)
    }

    @Test
    fun initialDisplayWheel_whenDisconnected()
    {
        // Given
        mockRefreshDisplay(VOLTAGE, KM)

        wheel = S18_1_DISCONNECTED

        // When
        fragment.initialDisplayWheel()

        // Then
        verify(mockedTextName).text = NAME
        verify(fragment, never()).initialDisplayBluetoothSettings()

        verify(fragment).refreshDisplay(VOLTAGE, KM)
    }

    @Test
    fun parseKm()
    {
        // When
        val result = fragment.parseKm("$KM ")

        // Then
        assertThat(result).isEqualTo(KM)
    }

    @Test
    fun parseKm_whenEmpty()
    {
        // When
        val result = fragment.parseKm(" ")

        // Then
        assertThat(result).isEqualTo(null)
    }

    @Test
    fun parseKm_whenInvalid()
    {
        // When
        val result = fragment.parseKm("ab ")

        // Then
        assertThat(result).isEqualTo(null)
    }

    @Test
    fun parseKm_whenZero()
    {
        // When
        val result = fragment.parseKm("0.0 ")

        // Then
        assertThat(result).isEqualTo(null)
    }

    @Test
    fun parseVoltage()
    {
        // When
        val result = fragment.parseVoltage("$VOLTAGE ")

        // Then
        assertThat(result).isEqualTo(VOLTAGE)
    }

    @Test
    fun parseVoltage_whenInvalid()
    {
        // When
        val result = fragment.parseVoltage("ab ")

        // Then
        assertThat(result).isEqualTo(null)
    }

    @Test
    fun parseVoltage_whenLowerThanMinimum()
    {
        // When
        val result = fragment.parseVoltage("${INITIAL_WHEEL.voltageMin - 0.1f} ")

        // Then
        assertThat(result).isEqualTo(null)
    }

    @Test
    fun parseVoltage_withTooManyDecimals()
    {
        // When
        val result = fragment.parseVoltage("${VOLTAGE + 0.0001f} ")

        // Then
        assertThat(result).isEqualTo(VOLTAGE)
    }

    @Test
    fun readKm()
    {
        // Given
        doReturn("$KM").`when`(mockedWidgets).getText(mockedEditKm)
        doReturn(KM).`when`(fragment).parseKm("$KM")

        // When
        val result = fragment.readKm()

        // Then
        verify(mockedWidgets).getText(mockedEditKm)
        verify(fragment).parseKm("$KM")

        assertThat(result).isEqualTo(KM)
    }

    @Test
    fun readVoltageActual()
    {
        // Given
        doReturn("$VOLTAGE").`when`(mockedWidgets).getText(mockedEditVoltageActual)
        doReturn(VOLTAGE).`when`(fragment).parseVoltage("$VOLTAGE")

        // When
        val result = fragment.readVoltageActual()

        // Then
        verify(mockedWidgets).getText(mockedEditVoltageActual)
        verify(fragment).parseVoltage("$VOLTAGE")

        assertThat(result).isEqualTo(VOLTAGE)
    }

    @Test
    fun reconnect_afterChargingKmIsZero()
    {
        // Given
        wheel = S18_1_CONNECTED

        val connectionPayload = WheelInfo(KM_NONE, MILEAGE_NEW_RAW, TEMPERATURE_NEW_RAW, VOLTAGE_NEW_RAW)
        var executed = false

        // When
        fragment.reconnect { executed = true }

        // Then
        verifyRunWithWaitDialog()
        verifyConnectorGetDeviceInfo(DEVICE_ADDR, connectionPayload)
        verifyDoneWaiting(connectionPayload)

        verify(mockedDb).saveWheel(S18_1_CONNECTED.copy(mileage = MILEAGE_NEW, voltageInitial = VOLTAGE_NEW))
        verify(mockedEditKm).setText("0.0")
        verify(mockedEditVoltageActual).setText("$VOLTAGE_NEW")
        verify(mockedTextMileage).text = "${PREMILEAGE + MILEAGE_NEW}"
        verify(mockedTextVoltageInitial).setText("$VOLTAGE_NEW")

        assertThat(executed).isEqualTo(true)
    }

    @Test
    fun reconnect_whenKmIsMoreThanZero()
    {
        // Given
        wheel = S18_1_CONNECTED

        val connectionPayload = WheelInfo(KM_NEW_RAW, MILEAGE_NEW_RAW, TEMPERATURE_NEW_RAW, VOLTAGE_NEW_RAW)
        var executed = false

        // When
        fragment.reconnect { executed = true }

        // Then
        verifyRunWithWaitDialog()
        verifyConnectorGetDeviceInfo(DEVICE_ADDR, connectionPayload)
        verifyDoneWaiting(connectionPayload)

        verify(mockedDb).saveWheel(S18_1_CONNECTED.copy(mileage = MILEAGE_NEW))
        verify(mockedEditKm).setText("$KM_NEW")
        verify(mockedEditVoltageActual).setText("$VOLTAGE_NEW")
        verify(mockedTextMileage).text = "${PREMILEAGE + MILEAGE_NEW}"
        verifyNoInteractions(mockedTextVoltageInitial)

        assertThat(executed).isEqualTo(true)
    }

    @Test
    fun refreshDisplay()
    {
        // Given
        doReturn(PERCENTAGE).`when`(mockedCalculatorService).percentage(wheel!!, VOLTAGE)
        doNothing().`when`(fragment).refreshEstimates(VOLTAGE, KM)

        // When
        fragment.refreshDisplay(VOLTAGE, KM)

        // Then
        verify(fragment).refreshEstimates(VOLTAGE, KM)
        verify(fragment).updatePercentageFor(VOLTAGE)
    }

    @Test
    fun refreshDisplay_whenInvalidKm()
    {
        // Given
        doNothing().`when`(fragment).clearEstimates()
        doNothing().`when`(fragment).updatePercentageFor(VOLTAGE)

        // When
        fragment.refreshDisplay(VOLTAGE, INVALID_KM)

        // Then
        verify(fragment).clearEstimates()
        verify(fragment).updatePercentageFor(VOLTAGE)
    }

    @Test
    fun refreshDisplay_whenInvalidVoltageActual()
    {
        // When
        fragment.refreshDisplay(INVALID_VOLTAGE_ACTUAL, KM)

        // Then
        verify(fragment).clearPercentage()
        verify(fragment).clearEstimates()
    }

    @Test
    fun refreshEstimates()
    {
        // Given
        val estimates = EstimatedValues(CHARGE, REMAINING_RANGE, TOTAL_RANGE)
        doReturn(estimates).`when`(mockedCalculatorService).estimatedValues(wheel!!, VOLTAGE, KM)

        // When
        fragment.refreshEstimates(VOLTAGE, KM)

        // Then
        verify(mockedCalculatorService).estimatedValues(wheel!!, VOLTAGE, KM)

        verify(mockedTextCharge).isVisible = true
        verify(mockedTextCharge).text = "$CHARGE"
        verify(mockedLabelCharge).isVisible = true
        verify(mockedTextRemainingRange).isVisible = true
        verify(mockedTextRemainingRange).text = "${REMAINING_RANGE.toInt()}"
        verify(mockedLabelRemainingRange).isVisible = true
        verify(mockedTextTotalRange).isVisible = true
        verify(mockedTextTotalRange).text = "${TOTAL_RANGE.toInt()}"
        verify(mockedLabelTotalRange).isVisible = true
        verify(mockedWidgets).enable(mockedButtonCharge)

        assertThat(fragment.estimates).isEqualTo(estimates)
    }

    @Test
    fun refreshEstimates_whenEstimatesAreNull()
    {
        // Given
        doReturn(null).`when`(mockedCalculatorService).estimatedValues(wheel!!, VOLTAGE, KM)

        // When
        fragment.refreshEstimates(VOLTAGE, KM)

        // Then
        verify(mockedCalculatorService).estimatedValues(wheel!!, VOLTAGE, KM)

        verify(mockedTextCharge).isVisible = false
        verify(mockedLabelCharge).isVisible = false
        verify(mockedTextRemainingRange).isVisible = false
        verify(mockedLabelRemainingRange).isVisible = false
        verify(mockedTextTotalRange).isVisible = false
        verify(mockedLabelTotalRange).isVisible = false
        verify(mockedWidgets).disable(mockedButtonCharge)

        assertThat(fragment.estimates).isEqualTo(null)
    }

    @Test
    fun scan()
    {
        // When
        fragment.scan()

        // Then
        verify(mockedFragments).navigateTo(R.id.action_WheelViewFragment_to_WheelScanFragment)
    }

    @Test
    fun startCharging()
    {
        // Given
        BaseFragment.chargeContext.km = -1f
        BaseFragment.chargeContext.voltage = -1f

        given(mockedWidgets.getText(mockedEditKm)).willReturn(KM_NEW.toString())
        given(mockedWidgets.getText(mockedEditVoltageActual)).willReturn(VOLTAGE_NEW5.toString())

        // When
        fragment.startCharging()

        // Then
        verify(mockedFragments).navigateTo(R.id.action_WheelViewFragment_to_WheelChargeFragment)

        assertThat(BaseFragment.chargeContext.km).isEqualTo(KM_NEW)
        assertThat(BaseFragment.chargeContext.voltage).isEqualTo(VOLTAGE_NEW5)
    }

    @Test
    fun updatePercentageFor()
    {
        // Given
        doReturn(PERCENTAGE).`when`(mockedCalculatorService).percentage(wheel!!, VOLTAGE)

        // When
        fragment.updatePercentageFor(VOLTAGE)

        // Then
        verify(mockedCalculatorService).percentage(wheel!!, VOLTAGE)

        verify(mockedTextBattery).text = "$PERCENTAGE"
        verify(mockedTextBattery).isVisible = true
        verify(mockedLabelBattery).isVisible = true
    }

    fun injectMocks()
    {
        fragment.buttonCharge = mockedButtonCharge
        fragment.buttonConnect = mockedButtonConnect
        fragment.editKm = mockedEditKm
        fragment.editVoltageActual = mockedEditVoltageActual
        fragment.labelBattery = mockedLabelBattery
        fragment.labelBtName = mockedLabelBtName
        fragment.labelCharge = mockedLabelCharge
        fragment.labelRemainingRange = mockedLabelRemainingRange
        fragment.labelTotalRange = mockedLabelTotalRange
        fragment.textBattery = mockedTextBattery
        fragment.textBtAddr = mockedTextBtAddr
        fragment.textBtName = mockedTextBtName
        fragment.textCharge = mockedTextCharge
        fragment.textMileage = mockedTextMileage
        fragment.textName = mockedTextName
        fragment.textRemainingRange = mockedTextRemainingRange
        fragment.textTotalRange = mockedTextTotalRange
        fragment.textVoltageInitial = mockedTextVoltageInitial

        fragment.calculatorService = mockedCalculatorService
    }

    fun mockFields()
    {
        mockField(R.id.button_charge, mockedButtonCharge)
        mockField(R.id.button_connect, mockedButtonConnect)
        mockField(R.id.button_edit, mockedButtonEdit)
        mockField(R.id.edit_km, mockedEditKm)
        mockField(R.id.edit_voltage_actual, mockedEditVoltageActual)
        mockField(R.id.label_battery, mockedLabelBattery)
        mockField(R.id.label_bt_name, mockedLabelBtName)
        mockField(R.id.label_charge, mockedLabelCharge)
        mockField(R.id.label_remaining_range, mockedLabelRemainingRange)
        mockField(R.id.label_total_range, mockedLabelTotalRange)
        mockField(R.id.view_battery, mockedTextBattery)
        mockField(R.id.view_bt_addr, mockedTextBtAddr)
        mockField(R.id.view_bt_name, mockedTextBtName)
        mockField(R.id.view_charge, mockedTextCharge)
        mockField(R.id.view_mileage, mockedTextMileage)
        mockField(R.id.view_name, mockedTextName)
        mockField(R.id.view_remaining_range, mockedTextRemainingRange)
        mockField(R.id.view_total_range, mockedTextTotalRange)
        mockField(R.id.view_voltage_initial, mockedTextVoltageInitial)
    }

    fun mockInitialDisplay()
    {
        lenient().doNothing().`when`(fragment).initialDisplayBluetoothSettings()
        lenient().doNothing().`when`(fragment).initialDisplaySoldWheel()
        lenient().doNothing().`when`(fragment).initialDisplayWheel()
    }

    fun mockRefreshDisplay(voltage: Float, km: Float)
    {
        doReturn(KM).`when`(fragment).readKm()
        doReturn(VOLTAGE).`when`(fragment).readVoltageActual()

        doNothing().`when`(fragment).refreshDisplay(voltage, km)
    }
}
