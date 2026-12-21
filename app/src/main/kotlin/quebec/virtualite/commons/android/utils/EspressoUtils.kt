package quebec.virtualite.commons.android.utils

object EspressoUtils {
    fun isRunningEspressoTest(): Boolean {
        return try {
            Class.forName("androidx.test.espresso.Espresso")
            true
        } catch (e: ClassNotFoundException) {
            false
        }
    }
}