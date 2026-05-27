package com.example.reproducer

import android.app.assist.AssistStructure
import android.os.CancellationSignal
import android.service.autofill.AutofillService
import android.service.autofill.Dataset
import android.service.autofill.FillCallback
import android.service.autofill.FillRequest
import android.service.autofill.FillResponse
import android.service.autofill.SaveCallback
import android.service.autofill.SaveRequest
import android.view.autofill.AutofillId
import android.view.autofill.AutofillValue
import android.widget.RemoteViews

/**
 * Minimal AutofillService that returns a real dataset so the system shows the
 * floating toolbar "Autofill" item as enabled.
 * API 26 requires at least one Dataset in the FillResponse.
 */
class StubAutofillService : AutofillService() {

    override fun onFillRequest(
        request: FillRequest,
        cancellation: CancellationSignal,
        callback: FillCallback,
    ) {
        val structure = request.fillContexts.lastOrNull()?.structure
        if (structure == null) {
            callback.onSuccess(null)
            return
        }

        val autofillIds = mutableListOf<AutofillId>()
        collectAutofillIds(structure.getWindowNodeAt(0).rootViewNode, autofillIds)

        if (autofillIds.isEmpty()) {
            callback.onSuccess(null)
            return
        }

        // Build a dataset with stub values for every autofillable field found
        val presentation = RemoteViews(packageName, android.R.layout.simple_list_item_1).apply {
            setTextViewText(android.R.id.text1, "user@example.com")
        }
        val datasetBuilder = Dataset.Builder(presentation)
        autofillIds.forEach { id ->
            datasetBuilder.setValue(id, AutofillValue.forText("user@example.com"))
        }

        callback.onSuccess(
            FillResponse.Builder()
                .addDataset(datasetBuilder.build())
                .build()
        )
    }

    override fun onSaveRequest(request: SaveRequest, callback: SaveCallback) {
        callback.onSuccess()
    }

    private fun collectAutofillIds(node: AssistStructure.ViewNode, ids: MutableList<AutofillId>) {
        node.autofillId?.let { ids.add(it) }
        for (i in 0 until node.childCount) {
            collectAutofillIds(node.getChildAt(i), ids)
        }
    }
}
