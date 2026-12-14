package com.example.myapplication_u2

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import org.json.JSONArray

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge()

        setContent {
            MaterialTheme {
                TechStoreScreen()
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TechStoreScreen() {

    val context = LocalContext.current

    // Colores desde colors.xml
    val azul = colorResource(R.color.azul_principal)
    val verde = colorResource(R.color.verde_agregar)
    val rojo = colorResource(R.color.rojo_limpiar)
    val fondo = colorResource(R.color.fondo_app)
    val blanco = colorResource(R.color.blanco)
    val borde = colorResource(R.color.borde)
    val gris = colorResource(R.color.gris_claro)
    val texto = colorResource(R.color.texto_principal)

    // Categorías desde strings.xml
    val categorias = listOf(
        stringResource(R.string.todos),
        stringResource(R.string.laptops),
        stringResource(R.string.audio),
        stringResource(R.string.moviles),
        stringResource(R.string.accesorios)
    )

    // Estados persistentes del formulario
    var nombre by rememberSaveable {
        mutableStateOf("")
    }

    var sku by rememberSaveable {
        mutableStateOf("")
    }

    var precio by rememberSaveable {
        mutableStateOf("")
    }

    var cantidad by rememberSaveable {
        mutableStateOf("")
    }

    var categoriaProducto by rememberSaveable {
        mutableStateOf(1)
    }

    var filtro by rememberSaveable {
        mutableStateOf(0)
    }

    // Estado temporal del menú
    var menuExpandido by remember {
        mutableStateOf(false)
    }

    // Lista persistente al rotar la pantalla
    var productos by rememberSaveable {
        mutableStateOf(arrayListOf<String>())
    }

    fun mostrarToast(@androidx.annotation.StringRes recurso: Int) {
        Toast.makeText(
            context,
            recurso,
            Toast.LENGTH_SHORT
        ).show()
    }

    fun limpiarFormulario() {
        nombre = ""
        sku = ""
        precio = ""
        cantidad = ""
        categoriaProducto = 1
    }

    val productosFiltrados = productos.filter {
        filtro == 0 ||
                JSONArray(it).getInt(4) == filtro
    }

    Scaffold(

        containerColor = fondo,

        topBar = {

            TopAppBar(

                title = {
                    Text(
                        text = stringResource(R.string.titulo),
                        fontWeight = FontWeight.Bold
                    )
                },

                navigationIcon = {

                    Box {

                        IconButton(
                            onClick = {
                                menuExpandido = true
                            }
                        ) {
                            Icon(
                                Icons.Default.Menu,
                                contentDescription =
                                    stringResource(R.string.menu)
                            )
                        }

                        DropdownMenu(
                            expanded = menuExpandido,
                            onDismissRequest = {
                                menuExpandido = false
                            }
                        ) {

                            categorias.forEachIndexed { index, categoria ->

                                DropdownMenuItem(
                                    text = {
                                        Text(categoria)
                                    },
                                    onClick = {
                                        filtro = index
                                        menuExpandido = false
                                    }
                                )
                            }
                        }
                    }
                },

                actions = {

                    IconButton(
                        onClick = {
                            mostrarToast(R.string.informacion)
                        }
                    ) {

                        Icon(
                            Icons.Default.Info,
                            contentDescription =
                                stringResource(R.string.informacion)
                        )
                    }
                },

                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = azul,
                    titleContentColor = blanco,
                    navigationIconContentColor = blanco,
                    actionIconContentColor = blanco
                )
            )
        },

        bottomBar = {

            Surface(
                color = fondo
            ) {

                Button(
                    onClick = {
                        limpiarFormulario()
                        mostrarToast(R.string.formulario_limpio)
                    },

                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(12.dp)
                        .height(48.dp),

                    colors = ButtonDefaults.buttonColors(
                        containerColor = rojo,
                        contentColor = blanco
                    ),

                    shape = RoundedCornerShape(10.dp)

                ) {
                    Text(
                        stringResource(R.string.limpiar)
                    )
                }
            }
        }

    ) { innerPadding ->

        LazyColumn(

            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 12.dp),

            verticalArrangement =
                Arrangement.spacedBy(12.dp),

            contentPadding =
                PaddingValues(vertical = 12.dp)

        ) {

            // Título de categorías
            item {

                Text(
                    text = stringResource(R.string.categorias),
                    color = texto,
                    fontWeight = FontWeight.Bold
                )
            }

            // Carrusel horizontal
            item {

                LazyRow(
                    horizontalArrangement =
                        Arrangement.spacedBy(8.dp)
                ) {

                    items(categorias.size) { index ->

                        FilterChip(

                            selected = filtro == index,

                            onClick = {
                                filtro = index
                            },

                            label = {
                                Text(categorias[index])
                            },

                            colors = FilterChipDefaults
                                .filterChipColors(
                                    containerColor = gris,
                                    labelColor = texto,
                                    selectedContainerColor = azul,
                                    selectedLabelColor = blanco
                                )
                        )
                    }
                }
            }

            // Formulario de registro
            item {

                Column(

                    modifier = Modifier
                        .fillMaxWidth()
                        .border(
                            1.dp,
                            borde,
                            RoundedCornerShape(12.dp)
                        )
                        .background(
                            blanco,
                            RoundedCornerShape(12.dp)
                        )
                        .padding(12.dp),

                    horizontalAlignment =
                        Alignment.CenterHorizontally,

                    verticalArrangement =
                        Arrangement.spacedBy(8.dp)

                ) {

                    Text(
                        text = stringResource(
                            R.string.nuevo_producto
                        ),
                        fontWeight = FontWeight.Bold,
                        color = texto,
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(

                        value = nombre,

                        onValueChange = {
                            nombre = it
                        },

                        label = {
                            Text(
                                stringResource(R.string.nombre)
                            )
                        },

                        modifier = Modifier.fillMaxWidth(),

                        singleLine = true
                    )

                    OutlinedTextField(

                        value = sku,

                        onValueChange = {
                            sku = it
                        },

                        label = {
                            Text(
                                stringResource(R.string.sku)
                            )
                        },

                        modifier = Modifier.fillMaxWidth(),

                        singleLine = true
                    )

                    Row(

                        modifier = Modifier.fillMaxWidth(),

                        horizontalArrangement =
                            Arrangement.spacedBy(8.dp),

                        verticalAlignment =
                            Alignment.CenterVertically

                    ) {

                        OutlinedTextField(

                            value = precio,

                            onValueChange = {
                                precio = it
                            },

                            label = {
                                Text(
                                    stringResource(R.string.precio)
                                )
                            },

                            modifier = Modifier.weight(1f),

                            keyboardOptions = KeyboardOptions(
                                keyboardType = KeyboardType.Decimal
                            ),

                            singleLine = true
                        )

                        OutlinedTextField(

                            value = cantidad,

                            onValueChange = {
                                cantidad = it
                            },

                            label = {
                                Text(
                                    stringResource(R.string.cantidad)
                                )
                            },

                            modifier = Modifier.weight(1f),

                            keyboardOptions = KeyboardOptions(
                                keyboardType = KeyboardType.Number
                            ),

                            singleLine = true
                        )
                    }

                    Text(
                        text = stringResource(R.string.categoria),
                        color = texto,
                        modifier = Modifier.fillMaxWidth()
                    )

                    LazyRow(

                        horizontalArrangement =
                            Arrangement.spacedBy(6.dp)

                    ) {

                        items(categorias.size - 1) { posicion ->

                            val index = posicion + 1

                            FilterChip(

                                selected =
                                    categoriaProducto == index,

                                onClick = {
                                    categoriaProducto = index
                                },

                                label = {
                                    Text(categorias[index])
                                }
                            )
                        }
                    }

                    // Botón verde para agregar
                    Button(

                        onClick = {

                            val precioNumerico = precio
                                .replace(",", ".")
                                .toDoubleOrNull()

                            val cantidadNumerica =
                                cantidad.toIntOrNull()

                            if (
                                nombre.isBlank() ||
                                sku.isBlank() ||
                                precio.isBlank() ||
                                cantidad.isBlank()
                            ) {

                                mostrarToast(
                                    R.string.campos_vacios
                                )

                            } else if (
                                precioNumerico == null ||
                                !precioNumerico.isFinite() ||
                                precioNumerico <= 0 ||
                                cantidadNumerica == null ||
                                cantidadNumerica <= 0
                            ) {

                                mostrarToast(
                                    R.string.datos_invalidos
                                )

                            } else {

                                val producto = JSONArray()

                                producto.put(nombre.trim())
                                producto.put(sku.trim())
                                producto.put(precioNumerico.toString())
                                producto.put(cantidadNumerica.toString())
                                producto.put(categoriaProducto)

                                productos = ArrayList(productos).apply {
                                    add(producto.toString())
                                }

                                filtro = 0

                                limpiarFormulario()

                                mostrarToast(
                                    R.string.producto_agregado
                                )
                            }
                        },

                        modifier = Modifier
                            .fillMaxWidth()
                            .height(45.dp),

                        colors = ButtonDefaults.buttonColors(
                            containerColor = verde,
                            contentColor = blanco
                        ),

                        shape = RoundedCornerShape(8.dp)

                    ) {

                        Text(
                            stringResource(R.string.agregar)
                        )
                    }
                }
            }

            // Encabezado del inventario
            item {

                Text(
                    text = stringResource(R.string.inventario),
                    fontWeight = FontWeight.Bold,
                    color = texto
                )
            }

            if (productosFiltrados.isEmpty()) {

                item {

                    Text(
                        text = stringResource(R.string.sin_productos),
                        color = texto,
                        modifier = Modifier.padding(8.dp)
                    )
                }
            }

            // Listado dinámico de productos
            items(productosFiltrados) { registro ->

                val producto = JSONArray(registro)

                val imagen = when (producto.getInt(4)) {

                    1 -> R.drawable.baseline_laptop_24

                    2 -> R.drawable.baseline_headset_24

                    3 -> R.drawable.baseline_smartphone_24

                    else -> R.drawable.round_mouse_24
                }

                Card(

                    modifier = Modifier.fillMaxWidth(),

                    shape = RoundedCornerShape(12.dp),

                    colors = CardDefaults.cardColors(
                        containerColor = blanco
                    ),

                    elevation = CardDefaults.cardElevation(
                        defaultElevation = 2.dp
                    )

                ) {

                    Row(

                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),

                        verticalAlignment =
                            Alignment.CenterVertically,

                        horizontalArrangement =
                            Arrangement.spacedBy(12.dp)

                    ) {

                        // Imagen desde drawable
                        Image(

                            painter = painterResource(imagen),

                            contentDescription =
                                stringResource(
                                    R.string.imagen_producto
                                ),

                            modifier = Modifier
                                .width(65.dp)
                                .height(65.dp)
                                .background(
                                    gris,
                                    RoundedCornerShape(8.dp)
                                )
                                .padding(10.dp)
                        )

                        Column(

                            modifier = Modifier.weight(1f),

                            verticalArrangement =
                                Arrangement.spacedBy(4.dp)

                        ) {

                            Text(
                                text = producto.getString(0),
                                fontWeight = FontWeight.Bold,
                                color = texto
                            )

                            Text(
                                text = stringResource(
                                    R.string.detalle_producto,
                                    producto.getString(1),
                                    producto.getString(2),
                                    producto.getString(3)
                                ),
                                color = texto,
                                style = MaterialTheme
                                    .typography.bodySmall
                            )

                            Text(
                                text = categorias[
                                    producto.getInt(4)
                                ],
                                color = azul
                            )
                        }

                        IconButton(

                            onClick = {

                                productos =
                                    ArrayList(productos).apply {
                                        remove(registro)
                                    }

                                mostrarToast(
                                    R.string.producto_eliminado
                                )
                            }

                        ) {

                            Icon(
                                Icons.Default.Delete,
                                contentDescription =
                                    stringResource(
                                        R.string.eliminar
                                    ),
                                tint = rojo
                            )
                        }
                    }
                }
            }
        }
    }
}

// Vista previa desde Android Studio
@Preview(showBackground = true, showSystemUi = true)
@Composable
fun TechStorePreview() {

    MaterialTheme {
        TechStoreScreen()
    }
}