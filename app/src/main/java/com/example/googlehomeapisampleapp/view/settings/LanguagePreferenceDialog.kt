/* Copyright 2026 Google LLC

Licensed under the Apache License, Version 2.0 (the "License");
you may not use this file except in compliance with the License.
You may obtain a copy of the License at

    https://www.apache.org/licenses/LICENSE-2.0

Unless required by applicable law or agreed to in writing, software
distributed under the License is distributed on an "AS IS" BASIS,
WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
See the License for the specific language governing permissions and
limitations under the License.
*/

package com.example.googlehomeapisampleapp.view.settings

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectable
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.googlehomeapisampleapp.R
import com.example.googlehomeapisampleapp.viewmodel.HomeAppViewModel
import java.util.Locale

/**
 * Locales officially supported by the Home APIs. `HomeClient.setLocale()` accepts any valid BCP-47
 * language tag, but features may not support languages outside this list.
 */
private val SUPPORTED_LOCALES =
  listOf(
    // Supported since Home APIs 1.11.1.
    "en-US", "en-GB", "ja-JP", "es-US",
    // Supported since Home APIs 1.12.
    "fr-FR", "fr-CA",
  )

/**
 * Dialog for choosing the app's SDK language with `HomeClient.setLocale()`, opened from the account
 * menu. The selected language is saved to the cloud for this user and app.
 *
 * @param homeAppVM The [HomeAppViewModel] holding the current SDK locale.
 * @param onDismiss Called when the dialog is closed.
 */
@Composable
fun LanguagePreferenceDialog(homeAppVM: HomeAppViewModel, onDismiss: () -> Unit) {
  val selectedLocale by homeAppVM.appLocale.collectAsStateWithLifecycle()

  // The SDK may replace the locale with the cloud value after sign-in, so re-read it on open.
  LaunchedEffect(Unit) { homeAppVM.refreshAppLocale() }

  AlertDialog(
    onDismissRequest = onDismiss,
    title = { Text(stringResource(R.string.language_preference_title)) },
    text = {
      Column {
        SUPPORTED_LOCALES.forEach { locale ->
          val isSelected = locale.equals(selectedLocale, ignoreCase = true)
          Row(
            modifier =
              Modifier.fillMaxWidth()
                .selectable(
                  selected = isSelected,
                  role = Role.RadioButton,
                  onClick = { homeAppVM.setAppLocale(locale) },
                )
                .padding(vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            RadioButton(selected = isSelected, onClick = null)
            Text(
              text =
                stringResource(
                  R.string.language_preference_option,
                  Locale.forLanguageTag(locale).displayName,
                  locale,
                ),
              modifier = Modifier.padding(start = 8.dp),
            )
          }
        }
        if (selectedLocale == null) {
          Text(
            text = stringResource(R.string.language_preference_unset),
            style = MaterialTheme.typography.bodySmall,
            modifier = Modifier.padding(top = 8.dp),
          )
        }
      }
    },
    confirmButton = {
      TextButton(onClick = onDismiss) { Text(stringResource(R.string.language_preference_done)) }
    },
  )
}
