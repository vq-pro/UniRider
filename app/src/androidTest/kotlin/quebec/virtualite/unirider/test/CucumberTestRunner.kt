package quebec.virtualite.unirider.test

import quebec.virtualite.unirider.BuildConfig

@Suppress("DEPRECATION")
@io.cucumber.junit.CucumberOptions(
    features = ["features"],
    glue = ["quebec.virtualite.unirider.test.steps"],
    tags = BuildConfig.SCENARIOS
)
class CucumberTestRunner