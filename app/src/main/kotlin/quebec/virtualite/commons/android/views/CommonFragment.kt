package quebec.virtualite.commons.android.views

import android.os.Bundle
import android.view.View
import androidx.fragment.app.Fragment
import quebec.virtualite.commons.android.external.CommonExternalServices

abstract class CommonFragment<E : CommonExternalServices>(idStringWaitMessage: Int) : Fragment() {

    companion object {
        const val ID_PARAMETER_NAME = "id"
    }

    internal var external: E = getExternalServices()
    internal var fragments = CommonFragmentServices(this, idStringWaitMessage)
    internal var widgets = CommonWidgetServices()

    abstract fun getExternalServices(): E

    fun getIdParameter() = arguments?.getLong(ID_PARAMETER_NAME)

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        external.init()
    }
}
