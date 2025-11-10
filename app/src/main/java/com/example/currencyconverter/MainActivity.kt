package com.example.currencyconverter // Thay đổi thành package của bạn

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.EditText
import android.widget.Spinner
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    // Khai báo các thành phần UI
    private lateinit var etAmountFrom: EditText
    private lateinit var spinnerFrom: Spinner
    private lateinit var etAmountTo: EditText
    private lateinit var spinnerTo: Spinner

    // Tỷ giá cố định so với 1 USD
    private val exchangeRates = mapOf(
        "USD" to 1.0,
        "VND" to 25450.0,
        "EUR" to 0.92,
        "JPY" to 157.0,
        "GBP" to 0.79,
        "AUD" to 1.5,
        "CAD" to 1.37,
        "CHF" to 0.9,
        "CNY" to 7.25,
        "KRW" to 1380.0
    )

    private val currencies = exchangeRates.keys.toList()

    // Cờ để tránh vòng lặp vô hạn khi cập nhật EditText
    private var isUpdatingFrom = false
    private var isUpdatingTo = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        // Ánh xạ View
        etAmountFrom = findViewById(R.id.etAmountFrom)
        spinnerFrom = findViewById(R.id.spinnerFrom)
        etAmountTo = findViewById(R.id.etAmountTo)
        spinnerTo = findViewById(R.id.spinnerTo)

        setupSpinners()
        setupListeners()
    }

    private fun setupSpinners() {
        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, currencies)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)

        spinnerFrom.adapter = adapter
        spinnerTo.adapter = adapter

        // Set giá trị mặc định
        spinnerFrom.setSelection(currencies.indexOf("USD"))
        spinnerTo.setSelection(currencies.indexOf("VND"))
    }

    private fun setupListeners() {
        // Lắng nghe sự kiện thay đổi lựa chọn trên Spinner
        val selectionListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                // Khi thay đổi loại tiền tệ, tính toán lại
                convert(etAmountFrom, etAmountTo, spinnerFrom, spinnerTo)
            }
            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }

        spinnerFrom.onItemSelectedListener = selectionListener
        spinnerTo.onItemSelectedListener = selectionListener

        // Lắng nghe sự kiện nhập liệu trên EditText
        etAmountFrom.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                if (!isUpdatingTo) { // Nếu không phải là đang được cập nhật bởi etAmountTo
                    isUpdatingFrom = true // Đặt cờ báo hiệu etAmountFrom đang cập nhật
                    convert(etAmountFrom, etAmountTo, spinnerFrom, spinnerTo)
                    isUpdatingFrom = false
                }
            }
            override fun afterTextChanged(s: Editable?) {}
        })

        etAmountTo.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                if (!isUpdatingFrom) { // Nếu không phải là đang được cập nhật bởi etAmountFrom
                    isUpdatingTo = true // Đặt cờ báo hiệu etAmountTo đang cập nhật
                    convert(etAmountTo, etAmountFrom, spinnerTo, spinnerFrom)
                    isUpdatingTo = false
                }
            }
            override fun afterTextChanged(s: Editable?) {}
        })
    }

    private fun convert(sourceEt: EditText, targetEt: EditText, sourceSpinner: Spinner, targetSpinner: Spinner) {
        val amountString = sourceEt.text.toString()
        if (amountString.isEmpty()) {
            targetEt.setText("")
            return
        }

        val amount = amountString.toDoubleOrNull()
        if (amount == null) {
            targetEt.setText("Invalid number")
            return
        }

        val fromCurrency = sourceSpinner.selectedItem.toString()
        val toCurrency = targetSpinner.selectedItem.toString()

        val fromRate = exchangeRates[fromCurrency]!!
        val toRate = exchangeRates[toCurrency]!!

        // Công thức chuyển đổi qua đồng tiền trung gian (USD)
        val result = amount * (toRate / fromRate)

        // Định dạng kết quả cho dễ nhìn
        targetEt.setText(String.format("%.2f", result))
    }
}