package pe.edu.unap.ayniquest.ui.components

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import pe.edu.unap.ayniquest.data.PlaceCatalog

/** El filtro se comparte entre Inicio y la lista del mapa. Cada pantalla recuerda su selección. */
@Composable
fun CatalogFilters(query: String, category: String?, onQuery: (String) -> Unit, onCategory: (String?) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        OutlinedTextField(
            value = query, onValueChange = onQuery, singleLine = true,
            modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(18.dp),
            placeholder = { Text("Buscar en Puno") },
            leadingIcon = { Icon(Icons.Rounded.Search, "Buscar lugar") },
            trailingIcon = if (query.isBlank()) null else ({
                IconButton(onClick = { onQuery("") }) { Icon(Icons.Rounded.Close, "Borrar texto") }
            })
        )
        Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(7.dp)) {
            val labels = listOf("Centro", "Miradores", "Museos y mercados", "Bahía y Uros")
            FilterChip(category == null, { onCategory(null) }, { Text("Todos") })
            PlaceCatalog.categories.forEachIndexed { index, group ->
                FilterChip(category == group, { onCategory(if (category == group) null else group) },
                    { Text(labels[index]) })
            }
        }
    }
}
