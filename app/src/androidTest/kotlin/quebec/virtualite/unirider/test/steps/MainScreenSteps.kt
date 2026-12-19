package quebec.virtualite.unirider.test.steps

import io.cucumber.datatable.DataTable
import io.cucumber.java.Before
import io.cucumber.java.en.Then
import io.cucumber.java.en.When
import quebec.virtualite.unirider.commons.android.utils.StepUtils.back
import quebec.virtualite.unirider.test.fragments.EditFragmentObject
import quebec.virtualite.unirider.test.fragments.MainFragmentObject
import quebec.virtualite.unirider.test.fragments.ViewFragmentObject

class MainScreenSteps : BaseSteps()
{
    private val editFragment = EditFragmentObject()
    private val mainFragment = MainFragmentObject(domain)
    private val viewFragment = ViewFragmentObject(domain)

    @Before
    override fun beforeScenario()
    {
        super.beforeScenario()
    }

    @When("I add a new wheel")
    fun addNewWheel()
    {
        selectedWheel = mainFragment.addWheel()
        editFragment.validateView()
    }

    @When("I collapse the sold wheels")
    fun collapseSoldWheels()
    {
        mainFragment.toggleSoldWheels()
    }

    @When("I go back to the main view")
    fun goBackToMainView()
    {
        back()
        mainFragment.validateView()
    }

    /**
     * Code: [quebec.virtualite.unirider.views.MainFragment.onSelectWheel]
     */
    @When("I open up the sold wheels")
    fun openSoldWheels()
    {
        mainFragment.toggleSoldWheels()
    }

    @When("^I select the (.*)$")
    fun select(wheelName: String)
    {
        selectedWheel = mainFragment.selectWheel(wheelName)
        viewFragment.validateView()
    }

    @Then("I am back at the main screen")
    fun validateBackOnMainScreen()
    {
        mainFragment.validateView()
    }

    @Then("the wheel's Bluetooth name is undefined")
    fun validateBluetoothNameUndefined()
    {
        mainFragment.validateBluetoothDeviceUndefined(selectedWheel)
    }

    @Then("^it shows the updated name and a mileage of (.*?) on the main view$")
    fun validateShowsTheUpdatedNameAndMileageOnTheMainView(expectedMileage: String)
    {
        mainFragment.validateUpdatedNameAndMileage(selectedWheel.id, updatedWheel.name, expectedMileage.toInt())
    }

    @Then("I see the total mileage")
    fun validateTotalMileage()
    {
        mainFragment.validateTotalMileage()
    }

    @Then("the wheel is gone")
    fun validateWheelIsGone()
    {
        mainFragment.validateWheelIsGone(selectedWheel)
    }

    @Then("I see my wheels and their mileage:")
    fun validateWheelsAndTheirMileage(expectedWheels: DataTable)
    {
        mainFragment.validateWheels(expectedWheels)
    }
}