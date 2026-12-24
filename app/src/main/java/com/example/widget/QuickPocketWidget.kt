package com.example.widget

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.action.ActionParameters
import androidx.glance.action.actionParametersOf
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.action.ActionCallback
import androidx.glance.appwidget.action.actionRunCallback
import androidx.glance.appwidget.action.actionStartActivity
import androidx.glance.appwidget.cornerRadius
import androidx.glance.appwidget.provideContent
import androidx.glance.background
import androidx.glance.layout.Alignment
import androidx.glance.layout.Box
import androidx.glance.layout.Column
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.layout.width
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import androidx.glance.unit.ColorProvider
import com.example.data.model.CurrencyMeta
import com.example.data.model.ExpenseCategory
import com.example.data.repository.QuickPocketRepository
import kotlinx.coroutines.flow.first

private val ParamTitle = ActionParameters.Key<String>("preset_title")
private val ParamAmount = ActionParameters.Key<Double>("preset_amount")
private val ParamCategory = ActionParameters.Key<String>("preset_category")

/**
 * Interactive Jetpack Glance Home-Screen Widget.
 * Provides one-tap preset logging (+$5 Coffee, +$15 Lunch) and instant deep-link
 * shortcuts straight into Scan, Translate, or Convert modes.
 */
class QuickPocketWidget : GlanceAppWidget() {

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val repo = QuickPocketRepository.getInstance(context)
        val homeCurrency = repo.homeCurrencyFlow.first()
        val dailyTotal = repo.getDailyTotalOnce()
        val formattedTotal = QuickPocketRepository.formatMoney(dailyTotal, homeCurrency)
        val symbol = CurrencyMeta.byCode(homeCurrency).symbol

        provideContent {
            QuickPocketWidgetContent(
                dailyTotal = formattedTotal,
                homeCurrency = homeCurrency,
                symbol = symbol,
                context = context
            )
        }
    }
}

@Composable
private fun QuickPocketWidgetContent(
    dailyTotal: String,
    homeCurrency: String,
    symbol: String,
    context: Context
) {
    val bgColor = ColorProvider(Color(0xFF0A1617))
    val cardColor = ColorProvider(Color(0xFF142A2C))
    val mintColor = ColorProvider(Color(0xFF2EE6A6))
    val amberColor = ColorProvider(Color(0xFFFFB454))
    val darkInk = ColorProvider(Color(0xFF061E16))
    val whiteInk = ColorProvider(Color(0xFFF4F8F7))
    val mutedInk = ColorProvider(Color(0xFF9EB5B2))

    Column(
        modifier = GlanceModifier
            .fillMaxSize()
            .background(bgColor)
            .cornerRadius(20.dp)
            .padding(14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Header: Daily Spend + Preset quick logs
        Row(
            modifier = GlanceModifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                modifier = GlanceModifier
                    .defaultWeight()
                    .clickable(actionStartActivity(deepLinkIntent(context, "split")))
            ) {
                Text(
                    text = "TODAY · $homeCurrency",
                    style = TextStyle(color = mutedInk, fontSize = 10.sp, fontWeight = FontWeight.Medium)
                )
                Text(
                    text = dailyTotal,
                    style = TextStyle(color = whiteInk, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                )
            }

            val isInr = homeCurrency.equals("INR", ignoreCase = true)
            val smallAmt = if (isInr) 100.0 else 5.0
            val largeAmt = if (isInr) 350.0 else 15.0

            // Small preset
            Box(
                modifier = GlanceModifier
                    .background(mintColor)
                    .cornerRadius(12.dp)
                    .padding(horizontal = 10.dp, vertical = 8.dp)
                    .clickable(
                        actionRunCallback<LogPresetAction>(
                            actionParametersOf(
                                ParamTitle to if (isInr) "Chai" else "Coffee",
                                ParamAmount to smallAmt,
                                ParamCategory to ExpenseCategory.COFFEE.name
                            )
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "+$symbol${smallAmt.toInt()}",
                    style = TextStyle(color = darkInk, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                )
            }

            Spacer(modifier = GlanceModifier.width(6.dp))

            // Large preset
            Box(
                modifier = GlanceModifier
                    .background(amberColor)
                    .cornerRadius(12.dp)
                    .padding(horizontal = 10.dp, vertical = 8.dp)
                    .clickable(
                        actionRunCallback<LogPresetAction>(
                            actionParametersOf(
                                ParamTitle to "Lunch",
                                ParamAmount to largeAmt,
                                ParamCategory to ExpenseCategory.FOOD.name
                            )
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "+$symbol${largeAmt.toInt()}",
                    style = TextStyle(color = darkInk, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                )
            }
        }

        Spacer(modifier = GlanceModifier.height(10.dp))

        // Bottom quick-launch mode pills
        Row(
            modifier = GlanceModifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            WidgetModePill(
                label = "Flights",
                cardColor = cardColor,
                textColor = mintColor,
                modifier = GlanceModifier
                    .defaultWeight()
                    .clickable(actionStartActivity(deepLinkIntent(context, "flights")))
            )
            Spacer(modifier = GlanceModifier.width(6.dp))
            WidgetModePill(
                label = "Translate",
                cardColor = cardColor,
                textColor = whiteInk,
                modifier = GlanceModifier
                    .defaultWeight()
                    .clickable(actionStartActivity(deepLinkIntent(context, "translate")))
            )
            Spacer(modifier = GlanceModifier.width(6.dp))
            WidgetModePill(
                label = "Convert",
                cardColor = cardColor,
                textColor = amberColor,
                modifier = GlanceModifier
                    .defaultWeight()
                    .clickable(actionStartActivity(deepLinkIntent(context, "convert")))
            )
        }
    }
}

@Composable
private fun WidgetModePill(
    label: String,
    cardColor: ColorProvider,
    textColor: ColorProvider,
    modifier: GlanceModifier
) {
    Box(
        modifier = modifier
            .background(cardColor)
            .cornerRadius(12.dp)
            .padding(vertical = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            style = TextStyle(color = textColor, fontSize = 12.sp, fontWeight = FontWeight.Medium)
        )
    }
}

private fun deepLinkIntent(context: Context, mode: String): Intent =
    Intent(Intent.ACTION_VIEW, Uri.parse("quickpocket://mode/$mode")).apply {
        setPackage(context.packageName)
        flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP
    }

/**
 * Handles one-tap expense logging directly from the Glance home-screen widget.
 */
class LogPresetAction : ActionCallback {
    override suspend fun onAction(
        context: Context,
        glanceId: GlanceId,
        parameters: ActionParameters
    ) {
        val title = parameters[ParamTitle] ?: "Quick Expense"
        val amount = parameters[ParamAmount] ?: 5.0
        val categoryName = parameters[ParamCategory] ?: ExpenseCategory.OTHER.name
        val category = runCatching { ExpenseCategory.valueOf(categoryName) }
            .getOrDefault(ExpenseCategory.OTHER)

        val repo = QuickPocketRepository.getInstance(context)
        val homeCurrency = repo.homeCurrencyFlow.first()
        val rates = repo.rateSnapshotFlow.first().ratesFromUsd
        val members = repo.groupMembersFlow.first()

        repo.addExpense(
            title = title,
            originalAmount = amount,
            originalCurrency = homeCurrency,
            homeCurrency = homeCurrency,
            ratesFromUsd = rates,
            category = category,
            paidBy = members.firstOrNull() ?: "You"
        )
        QuickPocketWidget().update(context, glanceId)
    }
}
