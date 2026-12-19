package quebec.virtualite.unirider.test

import io.cucumber.junit.CucumberOptions

//FIXME-1 Investigate
@CucumberOptions(
    features = ["features"],
    glue = ["quebec.virtualite.unirider.test.steps"]
)
class CucumberTestRunner