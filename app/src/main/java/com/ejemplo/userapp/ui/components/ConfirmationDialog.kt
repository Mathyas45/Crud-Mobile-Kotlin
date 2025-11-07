package com.ejemplo.userapp.ui.components

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable

/**
 * Componente reutilizable para mostrar un diálogo de confirmación.
 *
 * @param title Título del diálogo.
 * @param message Mensaje del diálogo.
 * @param onConfirm Acción a realizar al confirmar.
 * @param onDismiss Acción a realizar al cancelar o cerrar el diálogo.
 */
@Composable
fun ConfirmationDialog(
    title: String,
    message: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(text = title) },
        text = { Text(text = message) },
        confirmButton = {
            Button(onClick = onConfirm) {
                Text("Confirmar")
            }
        },
        dismissButton = {
            Button(onClick = onDismiss) {
                Text("Cancelar")
            }
        }
    )
}
