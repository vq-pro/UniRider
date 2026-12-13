package quebec.virtualite.unirider.views

import android.widget.Button
import android.widget.TextView
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.ExtendWith
import org.mockito.Mock
import org.mockito.Mockito.verify
import org.mockito.Spy
import org.mockito.junit.jupiter.MockitoExtension
import quebec.virtualite.unirider.R
import quebec.virtualite.unirider.test.domain.TestConstants.SHERMAN_MAX_3_SOLD

@ExtendWith(MockitoExtension::class)
class WheelConfirmationDeleteFragmentTest : FragmentTestBase(WheelConfirmationDeleteFragment::class.java)
{
    @Spy
    lateinit var fragment: WheelConfirmationDeleteFragment

    @Mock
    lateinit var mockedButtonDeleteConfirmation: Button

    @Mock
    lateinit var mockedButtonDeleteCancel: Button

    @Mock
    lateinit var mockedTextName: TextView

    @BeforeEach
    fun before()
    {
        injectMocks()
        injectCommons(fragment)

        BaseFragment.wheel = SHERMAN_MAX_3_SOLD

        mockField(R.id.button_delete_confirmation, mockedButtonDeleteConfirmation)
        mockField(R.id.button_delete_cancel, mockedButtonDeleteCancel)
        mockField(R.id.view_name, mockedTextName)

        mockExternal()
        mockFragments()
    }

    @Test
    fun onCreateView()
    {
        // When
        fragment.onCreateView(mockedInflater, mockedContainer, SAVED_INSTANCE_STATE)

        // Then
        verifyInflate(R.layout.wheel_confirmation_delete_fragment)
    }

    @Test
    fun onViewCreated()
    {
        // When
        fragment.onViewCreated(mockedView, mockedBundle)

        // Then
        verifyFieldAssignment(R.id.button_delete_cancel, fragment.buttonDeleteCancel, mockedButtonDeleteCancel)
        verifyFieldAssignment(
            R.id.button_delete_confirmation, fragment.buttonDeleteConfirmation, mockedButtonDeleteConfirmation
        )
        verifyFieldAssignment(R.id.view_name, fragment.textName, mockedTextName)

        verify(fragment.textName).text = BaseFragment.wheel!!.name

        verifyOnClick(mockedButtonDeleteConfirmation)
        verifyOnClick(mockedButtonDeleteCancel)
    }

    @Test
    fun onCancel()
    {
        // When
        fragment.onCancel().invoke(mockedView)

        // Then
        verify(mockedFragments).navigateBack()
    }

    @Test
    fun onDelete()
    {
        // Given
        val expectedIdToDelete = BaseFragment.wheel!!.id

        // When
        fragment.onDelete().invoke(mockedView)

        // Then
        verify(mockedDb).deleteWheel(expectedIdToDelete)
        verify(mockedFragments).navigateBack(3)

        assertThat(BaseFragment.wheel).isEqualTo(null)
    }

    fun injectMocks()
    {
        fragment.buttonDeleteCancel = mockedButtonDeleteCancel
        fragment.buttonDeleteConfirmation = mockedButtonDeleteConfirmation
        fragment.textName = mockedTextName
    }
}
