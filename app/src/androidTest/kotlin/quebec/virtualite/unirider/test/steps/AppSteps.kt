package quebec.virtualite.unirider.test.steps

import io.cucumber.java.After
import io.cucumber.java.Before
import io.cucumber.java.en.Given
import io.cucumber.java.en.When
import quebec.virtualite.commons.android.utils.DateUtils.Companion.simulateNow
import quebec.virtualite.unirider.commons.android.test.TestApp
import quebec.virtualite.unirider.views.MainActivity

class AppSteps : BaseSteps()
{
    companion object
    {
        @JvmStatic
        internal val app = TestApp(MainActivity::class.java)
    }

    @Before
    override fun beforeScenario()
    {
        super.beforeScenario()
    }

    @After
    fun afterScenario()
    {
        app.close()
    }

    @When("I start the app")
    fun startApp()
    {
        app.start()
    }

    @Given("^the current time is (.*?)$")
    fun givenCurrentTimeIs(currentTime: String)
    {
        simulateNow(currentTime)
    }
}