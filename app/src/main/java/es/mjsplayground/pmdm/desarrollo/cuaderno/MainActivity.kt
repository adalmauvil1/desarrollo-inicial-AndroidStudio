package es.mjsplayground.pmdm.desarrollo.cuaderno

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import es.mjsplayground.pmdm.desarrollo.cuaderno.model.Nota
import es.mjsplayground.pmdm.desarrollo.cuaderno.model.esNotaValida
import es.mjsplayground.pmdm.desarrollo.cuaderno.ui.CuadernoTheme
import es.mjsplayground.pmdm.desarrollo.cuaderno.navigation.Detalle
import es.mjsplayground.pmdm.desarrollo.cuaderno.navigation.Lista
import es.mjsplayground.pmdm.desarrollo.cuaderno.navigation.Nueva

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent { CuadernoTheme { Cuaderno() } }
    }
}

@Composable
private fun Cuaderno() {
    var notas by remember { mutableStateOf(emptyList<Nota>()) }
    var siguienteId by remember { mutableStateOf(1L) }
    val navController = rememberNavController()

    NavHost(navController = navController, startDestination = Lista) {
        composable<Lista> {
            PantallaLista(
                notas = notas,
                onCrearNueva = { navController.navigate(Nueva) },
                onSeleccionarNota = { id -> navController.navigate(Detalle(id)) }
            )
        }
        composable<Nueva> {
            PantallaEditor(
                onGuardar = { titulo, contenido ->
                    notas = notas + Nota(siguienteId++, titulo, contenido)
                    navController.popBackStack()
                },
                onVolver = { navController.popBackStack() }
            )
        }
    }
}

@Composable
fun PantallaLista(
    notas: List<Nota>,
    onCrearNueva: () -> Unit,
    onSeleccionarNota: (Long) -> Unit
) {
    Scaffold(modifier = Modifier.fillMaxSize().imePadding()) { margen ->
        LazyColumn(
            modifier = Modifier.padding(margen).fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(stringResource(R.string.app_name), style = MaterialTheme.typography.headlineMedium)
                    Text(stringResource(R.string.introduccion_inicial))
                    Button(onClick = onCrearNueva, modifier = Modifier.fillMaxWidth()) {
                        Text(stringResource(R.string.nueva))
                    }
                }
            }

            if (notas.isEmpty()) {
                item { Text(stringResource(R.string.vacia)) }
            } else {
                items(notas, key = { it.id }) { nota ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        onClick = { onSeleccionarNota(nota.id) }
                    ) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(text = nota.titulo, style = MaterialTheme.typography.titleMedium)
                            Text(text = nota.contenido, style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun PantallaEditor(
    onGuardar: (String, String) -> Unit,
    onVolver: () -> Unit
) {
    var titulo by remember { mutableStateOf("") }
    var contenido by remember { mutableStateOf("") }

    Scaffold(modifier = Modifier.fillMaxSize().imePadding()) { margen ->
        Column(
            modifier = Modifier.padding(margen).padding(16.dp).fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(stringResource(R.string.nueva), style = MaterialTheme.typography.headlineMedium)
            OutlinedTextField(
                value = titulo,
                onValueChange = { titulo = it },
                label = { Text(stringResource(R.string.titulo)) },
                modifier = Modifier.fillMaxWidth()
            )
            CampoContenido(
                contenido = contenido,
                onContenidoChanged = { contenido = it },
                modifier = Modifier.fillMaxWidth()
            )
            val esValido = esNotaValida(titulo, contenido)
            Button(
                enabled = esValido,
                onClick = { onGuardar(titulo.trim(), contenido.trim()) },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(stringResource(R.string.guardar))
            }
            Button(
                onClick = onVolver,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(stringResource(R.string.volver))
            }
        }
    }
}

@Composable
fun CampoContenido(
    contenido: String,
    onContenidoChanged: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    OutlinedTextField(
        value = contenido,
        onValueChange = onContenidoChanged,
        label = { Text(stringResource(R.string.contenido)) },
        modifier = modifier
    )
}
