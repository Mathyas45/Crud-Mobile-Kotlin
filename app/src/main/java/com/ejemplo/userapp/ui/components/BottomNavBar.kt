package com.ejemplo.userapp.ui.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Book
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.School
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.vector.ImageVector

/**
 * COMPONENTE REUTILIZABLE: Barra de navegación inferior
 * 
 * Esta barra se puede usar en cualquier pantalla para navegar entre
 * las secciones principales de la app: Perfil, Profesores y Materias.
 * 
 * USO:
 * Dentro de un Scaffold, usa este componente en el parámetro bottomBar:
 * 
 * Scaffold(
 *     bottomBar = {
 *         BottomNavBar(
 *             currentDestination = BottomDestination.Profile,
 *             onNavigateToProfile = { /* navegar a Profile */ },
 *             onNavigateToTeachers = { /* navegar a Teachers */ },
 *             onNavigateToSubjects = { /* navegar a Subjects */ }
 *         )
 *     }
 * ) { paddingValues ->
 *     // Tu contenido aquí, usando Modifier.padding(paddingValues)
 * }
 */

/**
 * Sealed class que define los destinos disponibles en la barra inferior.
 * Cada destino tiene un label (texto) y un icon (ícono de Material Icons).
 */
sealed class BottomDestination(
    val label: String,
    val icon: ImageVector
) {
    /**
     * Destino: Pantalla de Perfil del usuario
     */
    data object Profile : BottomDestination(
        label = "Perfil",
        icon = Icons.Filled.Person
    )
    
    /**
     * Destino: Lista de Profesores
     */
    data object Teachers : BottomDestination(
        label = "Profesores",
        icon = Icons.Filled.School
    )
    
    /**
     * Destino: Lista de Materias
     */
    data object Subjects : BottomDestination(
        label = "Materias",
        icon = Icons.Filled.Book
    )
}

/**
 * Composable de la barra de navegación inferior.
 * 
 * @param currentDestination El destino actual donde está el usuario (se resalta en la barra)
 * @param onNavigateToProfile Callback que se ejecuta al tocar el ítem de Perfil
 * @param onNavigateToTeachers Callback que se ejecuta al tocar el ítem de Profesores
 * @param onNavigateToSubjects Callback que se ejecuta al tocar el ítem de Materias
 */
@Composable
fun BottomNavBar(
    currentDestination: BottomDestination,
    onNavigateToProfile: () -> Unit,
    onNavigateToTeachers: () -> Unit,
    onNavigateToSubjects: () -> Unit
) {
    NavigationBar {
        // Ítem de Perfil
        NavigationBarItem(
            selected = currentDestination is BottomDestination.Profile,
            onClick = {
                // Solo navega si NO estás ya en Perfil
                if (currentDestination !is BottomDestination.Profile) {
                    onNavigateToProfile()
                }
            },
            icon = {
                Icon(
                    imageVector = BottomDestination.Profile.icon,
                    contentDescription = BottomDestination.Profile.label
                )
            },
            label = { Text(BottomDestination.Profile.label) }
        )
        
        // Ítem de Profesores
        NavigationBarItem(
            selected = currentDestination is BottomDestination.Teachers,
            onClick = {
                // Solo navega si NO estás ya en Profesores
                if (currentDestination !is BottomDestination.Teachers) {
                    onNavigateToTeachers()
                }
            },
            icon = {
                Icon(
                    imageVector = BottomDestination.Teachers.icon,
                    contentDescription = BottomDestination.Teachers.label
                )
            },
            label = { Text(BottomDestination.Teachers.label) }
        )
        
        // Ítem de Materias
        NavigationBarItem(
            selected = currentDestination is BottomDestination.Subjects,
            onClick = {
                // Solo navega si NO estás ya en Materias
                if (currentDestination !is BottomDestination.Subjects) {
                    onNavigateToSubjects()
                }
            },
            icon = {
                Icon(
                    imageVector = BottomDestination.Subjects.icon,
                    contentDescription = BottomDestination.Subjects.label
                )
            },
            label = { Text(BottomDestination.Subjects.label) }
        )
    }
}
