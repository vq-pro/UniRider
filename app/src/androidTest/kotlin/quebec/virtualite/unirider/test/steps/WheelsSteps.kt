package quebec.virtualite.unirider.test.steps

import io.cucumber.datatable.DataTable
import io.cucumber.java.Before
import io.cucumber.java.en.Given

class WheelsSteps : BaseSteps()
{
    @Before
    override fun beforeScenario()
    {
        super.beforeScenario()
    }

    @Given("this simulated device:")
    fun givenSimulatedWheel(device: DataTable)
    {
        domain.simulateDevice(device)
    }

    @Given("^the (.*?) has a previous mileage of (.*?)$")
    fun givenWheelHasPreviousMileage(name: String, premileage: String)
    {
        domain.updateWheelPreviousMileage(name, premileage)
    }

    @Given("^(?:these|this) wheel[s]*:$")
    fun givenWheels(wheels: DataTable)
    {
        domain.loadWheels(wheels)
    }

    @Given("^(?:these|this) wheel[s]* (?:are|is) connected:$")
    fun givenWheelsAreConnected(wheels: DataTable)
    {
        domain.loadConnectedWheels(wheels)
    }
}