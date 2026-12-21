package quebec.virtualite.commons.android.views

//noinspection SuspiciousImport
import android.R
import android.content.Context.INPUT_METHOD_SERVICE
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import android.view.ViewGroup
import android.view.inputmethod.InputMethodManager
import android.widget.AdapterView
import android.widget.AdapterView.OnItemSelectedListener
import android.widget.ArrayAdapter
import android.widget.EditText
import android.widget.ListView
import android.widget.Spinner
import android.widget.TextView
import com.google.android.material.switchmaterial.SwitchMaterial
import quebec.virtualite.commons.android.utils.CollectionUtils.setList
import quebec.virtualite.commons.android.utils.EspressoUtils.isRunningEspressoTest
import quebec.virtualite.commons.android.views.impl.CustomListAdapter

class CommonWidgetServices {

    private val POST_DELAY = 10L

    fun <T> addListViewEntry(listView: ListView, items: ArrayList<T>, entry: T) {
        val updatedList = ArrayList<T>()
        setList(updatedList, items)
        updatedList.add(entry)

        setListViewEntries(listView, items, updatedList.sortedBy { it.toString() })
    }

    fun addTextChangedListener(widget: EditText, callback: (text: String) -> Unit) {
        widget.addTextChangedListener(object : TextWatcher {
            override fun afterTextChanged(field: Editable?) {}

            override fun beforeTextChanged(text: CharSequence?, start: Int, count: Int, after: Int) {}

            override fun onTextChanged(text: CharSequence?, start: Int, before: Int, count: Int) {
                callback.invoke(text.toString())
            }
        })
    }

    fun clearSelection(spinner: Spinner) {
        notifyOnChanged(spinner)
    }

    fun disable(vararg widgets: View) {
        setEnabled(false, *widgets)
    }

    fun enable(vararg widgets: View) {
        setEnabled(true, *widgets)
    }

    fun getText(edit: EditText): String {
        return edit.text.toString().trim()
    }

    fun <T> multifieldListAdapter(listView: ListView, view: View, id: Int, items: List<T>, display: (View, T) -> Unit) {
        listView.adapter = CustomListAdapter(view.context, id, items, display)
    }

    fun onItemSelectedListener(callback: (index: Int) -> Unit): OnItemSelectedListener {
        return object : OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                callback(position)
            }

            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }
    }

    fun setEnabled(isEnabled: Boolean, vararg widgets: View) {
        for (widget in widgets) {
            widget.postDelayed({
                widget.isEnabled = isEnabled
                widget.alpha = 1f
            }, POST_DELAY)
        }
    }

    fun setFocus(editText: EditText)
    {
        if (isRunningEspressoTest()) return

        editText.postDelayed({
            editText.requestFocus()

            val imm = editText.context?.getSystemService(INPUT_METHOD_SERVICE) as InputMethodManager?
            imm?.showSoftInput(editText, 0)
        }, 200)
    }

    fun <T> setListViewEntries(listView: ListView, listViewItems: ArrayList<T>, newItems: List<T>) {
        setList(listViewItems, newItems)
        notifyOnChanged(listView)
    }

    fun setOnCheckedChangeListener(widget: SwitchMaterial, callback: (View, Boolean) -> Unit)
    {
        widget.setOnCheckedChangeListener { buttonView, isChecked ->
            callback.invoke(buttonView, isChecked)
        }
    }

    fun setOnClickListener(widget: View, callback: (View) -> Unit) {
        widget.setOnClickListener { view -> callback(view) }
    }

    fun setOnItemClickListener(listView: ListView, callback: (View, Int) -> Unit) {
        listView.setOnItemClickListener { _: AdapterView<*>, view: View, position: Int, _: Long ->
            //            val item = listView.getItemAtPosition(position) as String
            callback(view, position)
        }
    }

    fun setOnItemLongClickListener(listView: ListView, callback: (View, Int) -> Boolean)
    {
        listView.setOnItemLongClickListener { _: AdapterView<*>, view: View, position: Int, _: Long ->
            //                        val item = listView.getItemAtPosition(position) as String
            callback(view, position)
        }
    }

    fun setOnItemSelectedListener(spinner: Spinner, callback: (View, Int, String) -> Unit) {
        spinner.onItemSelectedListener = object : OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                val text = spinner.getItemAtPosition(position) as String
                if (view != null) {
                    callback(view, position, text)
                }
            }

            override fun onNothingSelected(p0: AdapterView<*>?) {
            }
        }
    }

    fun setOnLongClickListener(widget: View, callback: (View) -> Unit) {
        widget.setOnLongClickListener { view ->
            callback(view)
            true
        }
    }

    fun setSelection(spinner: Spinner, index: Int) {
        notifyOnChanged(spinner)
        spinner.setSelection(index, true)
    }

    fun stringListAdapter(listView: ListView, view: View, contents: List<String>) {
        listView.adapter = ArrayAdapter(view.context, R.layout.simple_list_item_1, contents)
    }

    fun stringListAdapter(spinner: Spinner, view: View, contents: List<String>) {
        val spinnerAdapter = object : ArrayAdapter<String>(view.context, R.layout.simple_spinner_item, contents)
        {
            override fun getView(position: Int, convertView: View?, parent: ViewGroup): View {
                val textView = super.getView(position, convertView, parent) as TextView
                textView.ellipsize = null
                return textView
            }
        }
        spinnerAdapter.setDropDownViewResource(R.layout.simple_spinner_dropdown_item)

        spinner.adapter = spinnerAdapter
    }

    private fun notifyOnChanged(listView: ListView) {
        @Suppress("UNCHECKED_CAST") val listViewAdapter: ArrayAdapter<String> = listView.adapter as ArrayAdapter<String>
        listViewAdapter.notifyDataSetChanged()
    }

    private fun notifyOnChanged(spinner: Spinner) {
        @Suppress("UNCHECKED_CAST") val spinnerAdapter: ArrayAdapter<String> = spinner.adapter as ArrayAdapter<String>
        spinnerAdapter.notifyDataSetChanged()
    }
}
