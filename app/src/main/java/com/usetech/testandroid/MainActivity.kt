package com.usetech.testandroid

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.usetech.testandroid.ui.theme.TestandroidTheme

data class Item(
    val id:Int,
    val name: String,
    val quantity: Int
)

data class  AppState(
    val counter: Int = 0,
    val items: List<Item> = emptyList(),
    val nexId: Int = 1
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            TestandroidTheme {
                Scaffold(
                    modifier = Modifier.padding(16.dp),
                ) { padding ->
                    Column (modifier = Modifier.padding(padding)) {
                        StateHoistingDemoApp()
                    }
                }
            }
        }
    }
}

@Composable
fun StateHoistingDemoApp() {
    var appState by remember { mutableStateOf(AppState()) }
    val onIncrement = { appState = appState.copy(counter = appState.counter + 1) }
    val onDecrement = {
        if(appState.counter > 0) {
            appState = appState.copy(counter = appState.counter - 1)
        }
    }

    val onAddItem = { name: String, qty: Int ->
        val newItem = Item(id=appState.nexId, name=name, quantity=qty)
        appState = appState.copy(
            items = appState.items + newItem,
            nexId = appState.nexId + 1
        )
    }

    val onRemoveItem = { item: Item ->
        appState = appState.copy(items = appState.items.filter { it.id != item.id })
    }

    MaterialTheme {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background
        ) {
            DemoScreen(
                state        = appState,
                onIncrement  = onIncrement,
                onDecrement  = onDecrement,
                onAddItem    = onAddItem,
                onRemoveItem = onRemoveItem
            )
        }
    }
}


@Composable
fun DemoScreen(
    state: AppState,
    onIncrement: () -> Unit,
    onDecrement: () -> Unit,
    onAddItem: (String, Int) -> Unit,
    onRemoveItem: (Item) -> Unit
){
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        contentPadding = PaddingValues(vertical = 24.dp)
    ) {
        item {
            SectionHeader(
                title    = "State Hoisting Demo",
                subtitle = "remember · mutableStateOf · recomposition · immutabilité"
            )
        }

        item {
            CounterSection(
                count       = state.counter,
                onIncrement = onIncrement,
                onDecrement = onDecrement
            )
        }

        item {
            ItemFormSection(onAddItem = onAddItem)
        }

        item {
            Text(
                text       = "📦 Items (${state.items.size})",
                style      = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
        }

        if (state.items.isEmpty()) {
            item {
                EmptyListPlaceholder()
            }
        }

        items(state.items.reversed(), key = {it.id}) { item ->
            ItemRow(item = item, onRemove = { onRemoveItem(item) })
        }

    }
}


@Composable
fun ItemRow(
    item    : Item,
    onRemove: () -> Unit
) {
    Card(
        modifier  = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(2.dp),
        shape     = RoundedCornerShape(12.dp)
    ) {
        Row(
            modifier            = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment   = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Box(
                modifier         = Modifier
                    .size(36.dp)
                    .background(MaterialTheme.colorScheme.primaryContainer, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text  = "#${item.id}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }

            Spacer(Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(item.name, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.SemiBold)
                Text("Qté : ${item.quantity}", style = MaterialTheme.typography.bodySmall, color = Color.Gray)
            }

            IconButton(onClick = onRemove) {
                Icon(
                    imageVector        = Icons.Default.Delete,
                    contentDescription = "Supprimer",
                    tint               = MaterialTheme.colorScheme.error
                )
            }
        }
    }
}

@Composable
fun EmptyListPlaceholder() {
    Box(
        modifier         = Modifier
            .fillMaxWidth()
            .height(80.dp)
            .background(MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(12.dp)),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text  = "Aucun item — utilisez le formulaire ci-dessus",
            style = MaterialTheme.typography.bodyMedium,
            color = Color.Gray
        )
    }
}

@Composable
fun ItemFormSection(
    onAddItem: (String, Int) -> Unit
) {
    var itemName by remember { mutableStateOf("") }
    var itemQuantity by remember { mutableStateOf("1") }
    var nameError by remember { mutableStateOf(false) }
    var quantityError by remember { mutableStateOf(false) }

    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(4.dp),
        shape = RoundedCornerShape(16.dp)
    ){
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text("➕ Ajouter un item", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            OutlinedTextField(
                value = itemName,
                onValueChange = {
                    itemName = it
                    nameError = false
                },
                label = { Text("Nom de l'item") },
                isError = nameError,
                supportingText = if(nameError) ({ Text("Veuillez entrer un nom", color = MaterialTheme.colorScheme.error)}) else null,
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
            )
            OutlinedTextField(
                value = itemQuantity,
                onValueChange = {
                    itemQuantity = it.filter { c -> c.isDigit() }
                    quantityError = false
                },
                label = { Text("Quantité") },
                isError = quantityError,
                supportingText = if(quantityError) ({ Text("Entrez un nombre ≥ 1", color = MaterialTheme.colorScheme.error)}) else null,
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            Button(
                onClick = {
                    val name = itemName.trim()
                    val qty = itemQuantity.toIntOrNull() ?: 0

                    nameError = name.isEmpty()
                    quantityError = qty < 1

                    if(!nameError && !quantityError) {
                        onAddItem(name, qty)
                        itemName = ""
                        itemQuantity = "1"
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(8.dp),
            ) {
                Icon(Icons.Default.Add, contentDescription = "Ajouter")
                Spacer(Modifier.width(8.dp))
                Text("Ajouter")
            }
        }
    }

}

@Composable
fun CounterSection(
    count: Int,
    onIncrement: () -> Unit,
    onDecrement: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(4.dp),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text("Compteur", style= MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.ExtraBold)
            Text("$count", style= MaterialTheme.typography.headlineLarge, color = MaterialTheme.colorScheme.primary)
            Row(
                horizontalArrangement = Arrangement.spacedBy(24.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                FilledTonalButton(
                    onClick = onDecrement,
                    enabled = count > 0,
                    modifier = Modifier.size(56.dp),
                    contentPadding = PaddingValues(0.dp),
                    shape = CircleShape,
                ) {
                    Text("-", fontSize = 28.sp)
                }
                Button(
                    onClick = onIncrement,
                    modifier = Modifier.size(56.dp),
                    contentPadding = PaddingValues(0.dp),
                    shape = CircleShape,
                ) {
                    Icon(Icons.Default.Add, contentDescription = "Ajouter")
                }
            }
        }
    }
}

@Composable
fun SectionHeader(title: String, subtitle: String) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(title,    style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.ExtraBold)
        Text(subtitle, style = MaterialTheme.typography.bodySmall, color = Color.Gray)
        Spacer(Modifier.height(8.dp))
        HorizontalDivider()
    }
}