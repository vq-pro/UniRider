package quebec.virtualite.unirider.views

import android.widget.ListView
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.ExtendWith
import org.mockito.Mock
import org.mockito.Mockito.verify
import org.mockito.Spy
import org.mockito.junit.jupiter.MockitoExtension
import quebec.virtualite.commons.android.bluetooth.BluetoothDevice
import quebec.virtualite.commons.android.utils.CollectionUtils.setList
import quebec.virtualite.unirider.R
import quebec.virtualite.unirider.bluetooth.WheelInfo
import quebec.virtualite.unirider.test.domain.TestConstants.DEVICE3
import quebec.virtualite.unirider.test.domain.TestConstants.DEVICE_ADDR
import quebec.virtualite.unirider.test.domain.TestConstants.DEVICE_ADDR2
import quebec.virtualite.unirider.test.domain.TestConstants.DEVICE_ADDR3
import quebec.virtualite.unirider.test.domain.TestConstants.DEVICE_NAME
import quebec.virtualite.unirider.test.domain.TestConstants.DEVICE_NAME2
import quebec.virtualite.unirider.test.domain.TestConstants.KM_NEW_RAW
import quebec.virtualite.unirider.test.domain.TestConstants.MILEAGE_NEW
import quebec.virtualite.unirider.test.domain.TestConstants.MILEAGE_NEW_RAW
import quebec.virtualite.unirider.test.domain.TestConstants.S18_1_CONNECTED
import quebec.virtualite.unirider.test.domain.TestConstants.SHERMAN_MAX_3_SOLD
import quebec.virtualite.unirider.test.domain.TestConstants.TEMPERATURE_NEW_RAW
import quebec.virtualite.unirider.test.domain.TestConstants.VOLTAGE_NEW
import quebec.virtualite.unirider.test.domain.TestConstants.VOLTAGE_NEW_RAW

@ExtendWith(MockitoExtension::class)
class WheelScanFragmentTest : FragmentTestBase(WheelScanFragment::class.java)
{
    private val DEVICE = BluetoothDevice(DEVICE_NAME, DEVICE_ADDR)
    private val DEVICE2 = BluetoothDevice(DEVICE_NAME2, DEVICE_ADDR2)

    @Spy
    lateinit var fragment: WheelScanFragment

    @Mock
    lateinit var mockedLvDevices: ListView

    @BeforeEach
    fun before()
    {
        injectMocks()
        injectCommons(fragment)

        BaseFragment.wheel = S18_1_CONNECTED

        mockField(R.id.devices, mockedLvDevices)

        mockExternal()
        mockFragments()
    }

    @Test
    fun onCreateView()
    {
        // When
        fragment.onCreateView(mockedInflater, mockedContainer, SAVED_INSTANCE_STATE)

        // Then
        verifyInflate(R.layout.wheel_scan_fragment)
    }

    @Test
    fun onViewCreated()
    {
        // When
        fragment.onViewCreated(mockedView, SAVED_INSTANCE_STATE)

        // Then
        assertThat(fragment.devices).isEmpty()

        verifyFieldAssignment(R.id.devices, fragment.lvDevices, mockedLvDevices)

        verifyMultiFieldListAdapter<BluetoothDevice>(mockedLvDevices, android.R.layout.simple_list_item_1)
        verifyOnItemClick(mockedLvDevices)

        val connectionPayload = DEVICE
        verifyRunWithWaitDialogAndBack()
        verifyConnectorScanWith(connectionPayload)
        verifyDoneWaiting(connectionPayload)

        verify(mockedWidgets).addListViewEntry(mockedLvDevices, fragment.devices, DEVICE)
    }

    @Test
    fun onViewCreated_whenDiscovering2ndDevice_addItToTheDeviceList()
    {
        // When
        fragment.onViewCreated(mockedView, SAVED_INSTANCE_STATE)

        // Then
        val connectionPayload = DEVICE2

        verifyRunWithWaitDialogAndBack()
        verifyConnectorScanWith(connectionPayload)
        verifyDoneWaiting(connectionPayload)

        verify(mockedWidgets).addListViewEntry(mockedLvDevices, fragment.devices, DEVICE2)
    }

    @Test
    fun onDestroyView()
    {
        // When
        fragment.onDestroyView()

        // Then
        verify(mockedConnector).stopScanning()
    }

    @Test
    fun onSelectDevice()
    {
        // Given
        setList(fragment.devices, listOf(DEVICE, DEVICE2, DEVICE3))
        val selectedDevice = 2

        BaseFragment.wheel = SHERMAN_MAX_3_SOLD

        // When
        fragment.onSelectDevice().invoke(mockedView, selectedDevice)

        // Then
        val connectionPayload = WheelInfo(KM_NEW_RAW, MILEAGE_NEW_RAW, TEMPERATURE_NEW_RAW, VOLTAGE_NEW_RAW)

        verifyRunWithWaitDialogAndBack()
        verifyConnectorGetDeviceInfo(DEVICE_ADDR3, connectionPayload)
        verifyDoneWaiting(connectionPayload)

        assertThat(BaseFragment.wheel)
            .isEqualTo(SHERMAN_MAX_3_SOLD.copy(mileage = MILEAGE_NEW, voltageInitial = VOLTAGE_NEW))

        verify(mockedDb).saveWheel(BaseFragment.wheel!!)
        verify(mockedFragments).navigateBack()
    }

    fun injectMocks()
    {
        fragment.lvDevices = mockedLvDevices
    }
}
