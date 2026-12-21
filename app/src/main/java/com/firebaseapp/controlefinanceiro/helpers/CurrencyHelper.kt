package com.firebaseapp.controlefinanceiro.helpers

import android.content.Context
import com.firebaseapp.controlefinanceiro.data.datastore.PreferencesDataStore.Companion.CURRENT_CURRENCY
import com.firebaseapp.controlefinanceiro.data.datastore.dataStore
import com.firebaseapp.controlefinanceiro.data.entities.Word
import com.firebaseapp.controlefinanceiro.data.entities.WordType
import com.firebaseapp.controlefinanceiro.ui.screens.home.roundDecimals
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.math.BigDecimal
import java.text.DecimalFormatSymbols
import java.text.NumberFormat
import java.util.Currency
import java.util.Locale


object CurrencyHelper {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    private val _currentCurrency = MutableStateFlow("DEF")
    val currentCurrency = _currentCurrency.asStateFlow()

    fun initialize(context: Context) {
        scope.launch {
            context.dataStore.data.collect { preferences ->
                _currentCurrency.value =
                    preferences[CURRENT_CURRENCY] ?: "DEF"
            }
        }
    }

    val locale: Locale
        get() = languagesForCountries[currentCurrency.value]
            ?: Locale.getDefault()

    val currency: Currency
        get() = Currency.getInstance(locale)

    val hasDigits: Boolean
        get() = currency.defaultFractionDigits > 0

    fun formatedPrice(value: BigDecimal): String {
        return NumberFormat.getCurrencyInstance().format(value)
    }

    fun formatedPriceIndicator(word: Word): String {
        return if (word.type == WordType.Income) {
            "+ ${currencyFormat(word.value.toString())}"
        } else {
            "- ${currencyFormat(word.value.toString())}"
        }
    }

    fun currencyFormat(value: String): String {
        val symbols = DecimalFormatSymbols.getInstance()
        val separator = symbols.decimalSeparator

        val normalized = value.replace(",", ".")
            .replace(separator, '.')

        val number = normalized.toBigDecimalOrNull() ?: BigDecimal.ZERO
        return NumberFormat.getCurrencyInstance(locale).format(number.roundDecimals(hasDigits))
    }


    fun toBigDecimal(value: String): BigDecimal {

        val separator = DecimalFormatSymbols.getInstance().decimalSeparator.toString()

        val formattedString = value.replace(separator, ".")

        if (formattedString.isEmpty()) {
            return BigDecimal.ZERO
        }

        return BigDecimal(formattedString)

    }

    val languagesForCountries: HashMap<String, Locale> = hashMapOf(
        "AR" to Locale.forLanguageTag("es-AR"),
        "AU" to Locale.forLanguageTag("en-AU"),
        "BM" to Locale.forLanguageTag("en-BM"),
        "BO" to Locale.forLanguageTag("es-BO"),
        "BR" to Locale.forLanguageTag("pt-BR"),
        "CA" to Locale.forLanguageTag("en-CA"),
        "CL" to Locale.forLanguageTag("es-CL"),
        "CN" to Locale.forLanguageTag("zh-CN"),
        "CO" to Locale.forLanguageTag("es-CO"),
        "CR" to Locale.forLanguageTag("es-CR"),
        "CU" to Locale.forLanguageTag("es-CU"),
        "EC" to Locale.forLanguageTag("es-EC"),
        "ES" to Locale.forLanguageTag("es-ES"),
        "US" to Locale.forLanguageTag("en-US"),
        "PH" to Locale.forLanguageTag("en-PH"),
        "FR" to Locale.forLanguageTag("fr-FR"),
        "GT" to Locale.forLanguageTag("es-GT"),
        "HN" to Locale.forLanguageTag("es-HN"),
        "IE" to Locale.forLanguageTag("en-IE"),
        "JM" to Locale.forLanguageTag("en-JM"),
        "JP" to Locale.forLanguageTag("ja-JP"),
        "MX" to Locale.forLanguageTag("es-MX"),
        "NI" to Locale.forLanguageTag("es-NI"),
        "NG" to Locale.forLanguageTag("en-NG"),
        "NZ" to Locale.forLanguageTag("en-NZ"),
        "PA" to Locale.forLanguageTag("es-PA"),
        "PG" to Locale.forLanguageTag("en-PG"),
        "PY" to Locale.forLanguageTag("es-PY"),
        "PE" to Locale.forLanguageTag("es-PE"),
        "PT" to Locale.forLanguageTag("pt-PT"),
        "GB" to Locale.forLanguageTag("en-GB"),
        "DO" to Locale.forLanguageTag("es-DO"),
        "SG" to Locale.forLanguageTag("en-SG"),
        "UY" to Locale.forLanguageTag("es-UY"),
        "VE" to Locale.forLanguageTag("es-VE"),
        "ZA" to Locale.forLanguageTag("en-ZA")
    )
}