package com.sistemagestion.combustibles

import android.content.Context
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            ControlCombustibleApp()
        }
    }
}

@Composable
fun ControlCombustibleApp() {
    val context = LocalContext.current

    var tipoSeleccionado by remember { mutableStateOf("Regular") }
    var precio by remember { mutableStateOf("") }
    var historial by remember { mutableStateOf(leerHistorial(context)) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF8F3FF))
            .verticalScroll(rememberScrollState())
            .padding(22.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        Spacer(modifier = Modifier.height(35.dp))

        Text(
            text = "Control de Combustibles",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF4A148C)
        )

        Text(
            text = "Registro de precios por galón",
            color = Color.DarkGray
        )

        Spacer(modifier = Modifier.height(28.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(26.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White)
        ) {
            Column(
                modifier = Modifier.padding(20.dp)
            ) {
                Text(
                    text = "Nuevo registro",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF4A148C)
                )

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = "Combustible seleccionado:",
                    color = Color.Gray
                )

                Text(
                    text = tipoSeleccionado,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF4A148C)
                )

                Spacer(modifier = Modifier.height(14.dp))

                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    BotonTipo("Regular", tipoSeleccionado) {
                        tipoSeleccionado = "Regular"
                    }

                    BotonTipo("Super", tipoSeleccionado) {
                        tipoSeleccionado = "Super"
                    }

                    BotonTipo("Diesel", tipoSeleccionado) {
                        tipoSeleccionado = "Diesel"
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                OutlinedTextField(
                    value = precio,
                    onValueChange = { precio = it },
                    label = { Text("Precio") },
                    placeholder = { Text("Ejemplo: 31.90") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                Spacer(modifier = Modifier.height(20.dp))

                Button(
                    onClick = {
                        if (precio.isBlank()) {
                            Toast.makeText(context, "Ingrese un precio", Toast.LENGTH_SHORT).show()
                        } else {
                            guardarPrecio(context, tipoSeleccionado, precio)
                            historial = leerHistorial(context)
                            precio = ""
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF4A148C))
                ) {
                    Text("Agregar al archivo")
                }

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedButton(
                    onClick = { precio = "" },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Limpiar campo")
                }
            }
        }

        Spacer(modifier = Modifier.height(26.dp))

        Text(
            text = "Registros guardados",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF4A148C),
            modifier = Modifier.align(Alignment.Start)
        )

        Spacer(modifier = Modifier.height(10.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFFEDE2FF))
        ) {
            Text(
                text = historial,
                modifier = Modifier.padding(16.dp),
                color = Color(0xFF2D143D)
            )
        }
    }
}

@Composable
fun BotonTipo(
    texto: String,
    seleccionado: String,
    onClick: () -> Unit
) {
    val activo = texto == seleccionado

    Button(
        onClick = onClick,
        shape = RoundedCornerShape(40.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = if (activo) Color(0xFF4A148C) else Color(0xFFE1BEE7),
            contentColor = if (activo) Color.White else Color(0xFF4A148C)
        )
    ) {
        Text(texto)
    }
}

fun guardarPrecio(context: Context, tipo: String, precio: String) {
    val fecha = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(Date())
    val registro = "$tipo | Q$precio | $fecha\n"

    try {
        context.openFileOutput("combustibles.txt", Context.MODE_APPEND).use {
            it.write(registro.toByteArray())
        }

        Toast.makeText(context, "Guardado correctamente", Toast.LENGTH_SHORT).show()

    } catch (e: Exception) {
        Toast.makeText(context, "Error al guardar", Toast.LENGTH_SHORT).show()
    }
}

fun leerHistorial(context: Context): String {
    return try {
        context.openFileInput("combustibles.txt").bufferedReader().use {
            it.readText()
        }.ifBlank {
            "No hay registros todavía."
        }
    } catch (e: Exception) {
        "No hay registros todavía."
    }
}