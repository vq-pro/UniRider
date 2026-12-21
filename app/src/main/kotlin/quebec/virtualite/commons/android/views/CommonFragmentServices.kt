package quebec.virtualite.commons.android.views

import android.app.ProgressDialog
import androidx.core.os.bundleOf
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import quebec.virtualite.commons.android.views.CommonFragment.Companion.ID_PARAMETER_NAME

class CommonFragmentServices(val fragment: CommonFragment<*>, private val idStringPleaseWait: Int) {

    private val BACK_ON_CANCEL = true
    private val STAY_IN_FRAGMENT = false

    private var waitDialog: ProgressDialog? = null

    fun doneWaiting(payload: Any, function: () -> Unit) {
        if (waitDialogWasDismissed())
            return

        hideWaitDialog()
        payload.let { function.invoke() }
    }

    fun navigateBack(nb: Int = 1) {
        runUI {
            if (nb < 1)
                throw RuntimeException("Cannot go back $nb times")

            var i = nb
            while (i-- > 0)
                fragment.findNavController().popBackStack()
        }
    }

    fun navigateTo(idAction: Int) {
        runUI { fragment.findNavController().navigate(idAction) }
    }

    fun navigateTo(idAction: Int, idEntity: Long) {
        runUI {
            val bundle = bundleOf(ID_PARAMETER_NAME to idEntity)
            fragment.findNavController().navigate(idAction, bundle)
        }
    }

    fun runBackground(function: () -> Unit) {
        fragment.lifecycleScope.launch(Dispatchers.IO) {
            function()
        }
    }

    fun runWithWait(function: () -> Unit) {
        waitDialog(STAY_IN_FRAGMENT, function)
    }

    fun runWithWaitAndBack(function: () -> Unit) {
        waitDialog(BACK_ON_CANCEL, function)
    }

    fun runUI(function: () -> Unit) {
        fragment.activity?.runOnUiThread(function)
    }

    fun string(id: Int): String {
        return fragment.activity?.applicationContext?.getString(id)!!
    }

    private fun hideWaitDialog() {
        runUI {
            synchronized(this) {
                waitDialog?.hide()
                waitDialog = null
            }
        }
    }

    private fun waitDialog(backOnCancel: Boolean, function: () -> Unit) {
        synchronized(this) {
            waitDialog = ProgressDialog(fragment.activity)
            waitDialog!!.setMessage(string(idStringPleaseWait))
            waitDialog!!.setOnCancelListener {
                synchronized(this) {
                    waitDialog = null
                }
                if (backOnCancel)
                    navigateBack()
            }

            waitDialog?.show()
        }

        runBackground {
            function()
        }
    }

    private fun waitDialogWasDismissed(): Boolean {
        synchronized(this) {
            return (waitDialog != null) && !waitDialog!!.isShowing
        }
    }
}
