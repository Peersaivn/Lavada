package com.example.lavada
import kotlinx.serialization.SerialName
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items // 👈 Import 'items'
import androidx.compose.material3.MaterialTheme // 👈 Import 'MaterialTheme'
import androidx.compose.material3.Surface // 👈 Import 'Surface'
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp // 👈 Import 'dp' for padding
import com.example.lavada.ui.theme.LavadaTheme
import io.github.jan.supabase.createSupabaseClient // 👈 Import 'createSupabaseClient'
import io.github.jan.supabase.postgrest.Postgrest // 👈 Import 'Postgrest'
import io.github.jan.supabase.postgrest.from // 👈 Import 'from' for convenience
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable // 👈 Import 'Serializable'

// Best practice: Define the client in a singleton object
object SupabaseClient {
    val supabase = createSupabaseClient(
        supabaseUrl = "https://mxxyzcoevcsniinvleos.supabase.co",
        supabaseKey = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJpc3MiOiJzdXBhYmFzZSIsInJlZiI6Im14eHl6Y29ldmNzbmlpbnZsZW9zIiwicm9sZSI6ImFub24iLCJpYXQiOjE3NjgzMDQ5NDQsImV4cCI6MjA4Mzg4MDk0NH0.1kuZLURUD68d2xcbRtEIOkzIyqdX4XYcVGaMvt7ui6s"
    ) {
        install(Postgrest)
    }
}

@Serializable
data class Customer( // Tip: Use PascalCase for class names
    @SerialName("customer_id")
    val customer_id: Int,
    val f_name: String,
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            // Use the correct theme name
            LavadaTheme {
                // Use Surface and MaterialTheme from material3
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    CustomersList()
                }
            }
        }
    }
}

@Composable
fun CustomersList() {
    // Use the corrected class name
    var customers by remember { mutableStateOf<List<Customer>>(listOf()) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) {

        withContext(Dispatchers.IO) {
            try {


                val client = SupabaseClient.supabase
                val response = client.from("customers").select().decodeList<Customer>()

                withContext(Dispatchers.Main) {
                    customers = response
                }
            } catch (e: Exception) {
                Log.e("CustomersList", "Error fetching customers", e)
                withContext(Dispatchers.Main) {
                    errorMessage = "Failed to load data: ${e.message}"
                }
            }
        }
    }

    if (errorMessage != null) {
        // Show an error message if something went wrong
        Text(
            text = errorMessage!!,
            color = MaterialTheme.colorScheme.error,
            modifier = Modifier.padding(16.dp)
        )
    } else {


        LazyColumn {
            // Use lowercase 'items' and import it
            items(
                items = customers,
                key = { customer -> customer.customer_id }
            ) { customer ->
                Text(
                    text = customer.f_name,
                    modifier = Modifier.padding(8.dp)
                )
            }
        }
    }
}
@Preview(showBackground = true)
@Composable
fun GreetingPreview() {
    LavadaTheme {
        CustomersList()
    }
}
