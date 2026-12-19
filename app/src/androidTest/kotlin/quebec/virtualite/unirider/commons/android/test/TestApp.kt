package quebec.virtualite.unirider.commons.android.test

import android.Manifest.permission.BLUETOOTH_SCAN
import android.content.pm.PackageInfo
import android.content.pm.PackageManager
import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentActivity
import androidx.test.core.app.ActivityScenario
import androidx.test.platform.app.InstrumentationRegistry

class TestApp<A : FragmentActivity>(private val type: Class<A>)
{
    private var scenario: ActivityScenario<A>? = null

    fun activeFragment(): Class<Fragment>
    {
        var currentFragment: Fragment? = null

        scenario?.onActivity { activity ->
            val fm = activity.supportFragmentManager
            val activeFragment = fm.primaryNavigationFragment
                ?: fm.fragments.lastOrNull { it.isVisible && it.isResumed }
            currentFragment = activeFragment?.let {
                it.activeChildFragment()
                    ?: it
            }
        }

        return currentFragment!!.javaClass
    }

    fun close()
    {
        scenario?.close()
        scenario = null
    }

    fun start()
    {
        scenario = ActivityScenario.launch(type)

        grantPermissions()
    }

    private fun Fragment.activeChildFragment(): Fragment?
    {
        val fm = childFragmentManager
        val activeFragment = fm.primaryNavigationFragment
            ?: fm.fragments.lastOrNull { it.isVisible }
        return activeFragment?.let {
            it.activeChildFragment()
                ?: it
        }
    }

    private fun getDeclaredPermissions(): List<String>
    {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val packageInfo: PackageInfo = context.packageManager.getPackageInfo(
            context.packageName,
            PackageManager.GET_PERMISSIONS
        )

        return packageInfo.requestedPermissions?.toList()
            ?: emptyList()
    }

    private fun grantPermissions()
    {
        val instrumentation = InstrumentationRegistry.getInstrumentation()
        val uiAutomation = instrumentation.uiAutomation
        val packageName = instrumentation.targetContext.packageName
        val permissions = getDeclaredPermissions()

        if (permissions.contains(BLUETOOTH_SCAN))
        {
            uiAutomation.executeShellCommand("cmd location set-location-enabled true")
            uiAutomation.executeShellCommand("settings put secure location_providers_allowed +gps,+network")
            uiAutomation.executeShellCommand("svc bluetooth enable")
        }

        permissions.forEach { permission ->
            instrumentation.uiAutomation.executeShellCommand(
                "pm grant $packageName $permission"
            )
        }
    }
}