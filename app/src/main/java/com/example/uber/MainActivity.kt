package com.example.uber

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.*
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.uber.ui.theme.UberTheme
import kotlinx.coroutines.delay

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            UberTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    App()
                }
            }
        }
    }
}

/* ---------------- NAVIGATION ---------------- */

@Composable
fun App() {
    var screen by remember { mutableStateOf("login") }
    var user by remember { mutableStateOf("") }
    var pickup by remember { mutableStateOf("") }
    var drop by remember { mutableStateOf("") }
    var selectedRide by remember { mutableStateOf("") }
    var price by remember { mutableStateOf("") }

    AnimatedContent(targetState = screen, transitionSpec = {
        fadeIn() togetherWith fadeOut()
    }, label = "") { targetScreen ->
        when (targetScreen) {
            "login" -> LoginScreen(
                onLogin = {
                    user = it
                    screen = "home"
                },
                onRegister = { screen = "register" }
            )
            "register" -> RegisterScreen(
                onRegister = {
                    user = it
                    screen = "home"
                },
                onBack = { screen = "login" }
            )
            "home" -> HomeScreen(
                username = user,
                onNext = { p, d ->
                    pickup = p
                    drop = d
                    screen = "ride"
                },
                onLogout = { screen = "login" }
            )
            "ride" -> RideSelectionScreen(
                onSelect = { r, p ->
                    selectedRide = r
                    price = p
                    screen = "details"
                },
                onBack = { screen = "home" }
            )
            "details" -> RideDetailScreen(
                ride = selectedRide,
                price = price,
                pickup = pickup,
                drop = drop,
                onNext = { screen = "payment" },
                onBack = { screen = "ride" }
            )
            "payment" -> PaymentScreen(
                price = price,
                onPay = { screen = "searching" },
                onBack = { screen = "details" }
            )
            "searching" -> SearchingDriverScreen(
                onFound = { screen = "done" }
            )
            "done" -> ConfirmationScreen(
                onDone = { screen = "home" }
            )
        }
    }
}

/* ---------------- COMPONENTS ---------------- */

@Composable
fun UberButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    containerColor: Color = MaterialTheme.colorScheme.primary,
    contentColor: Color = MaterialTheme.colorScheme.onPrimary,
    enabled: Boolean = true
) {
    Button(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier
            .fillMaxWidth()
            .height(56.dp),
        shape = RoundedCornerShape(8.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = containerColor,
            contentColor = contentColor
        )
    ) {
        Text(text, fontSize = 18.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
fun UberTextField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier,
    leadingIcon: ImageVector? = null,
    visualTransformation: androidx.compose.ui.text.input.VisualTransformation = androidx.compose.ui.text.input.VisualTransformation.None
) {
    TextField(
        value = value,
        onValueChange = onValueChange,
        placeholder = { Text(placeholder) },
        leadingIcon = leadingIcon?.let { { Icon(it, contentDescription = null) } },
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        visualTransformation = visualTransformation,
        colors = TextFieldDefaults.colors(
            focusedContainerColor = Color(0xFFEEEEEE),
            unfocusedContainerColor = Color(0xFFEEEEEE),
            disabledContainerColor = Color(0xFFEEEEEE),
            focusedIndicatorColor = Color.Transparent,
            unfocusedIndicatorColor = Color.Transparent,
        ),
        shape = RoundedCornerShape(8.dp)
    )
}

/* ---------------- LOGIN ---------------- */

@Composable
fun LoginScreen(onLogin: (String) -> Unit, onRegister: () -> Unit) {
    var user by remember { mutableStateOf("") }
    var pass by remember { mutableStateOf("") }

    Column(
        Modifier
            .fillMaxSize()
            .padding(24.dp)
    ) {
        Text(
            "Uber",
            style = MaterialTheme.typography.displaySmall,
            fontWeight = FontWeight.ExtraBold,
            modifier = Modifier.padding(top = 40.dp)
        )
        
        Spacer(Modifier.height(40.dp))
        
        Text("Enter your credentials", fontSize = 20.sp, fontWeight = FontWeight.SemiBold)
        Spacer(Modifier.height(20.dp))

        UberTextField(user, { user = it }, "Username", leadingIcon = Icons.Default.Person)
        UberTextField(
            pass, { pass = it }, "Password", 
            leadingIcon = Icons.Default.Lock,
            visualTransformation = PasswordVisualTransformation()
        )

        Spacer(Modifier.weight(1.0f))

        UberButton("Next", onClick = { onLogin(user) })
        
        Spacer(Modifier.height(16.dp))
        
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center
        ) {
            Text("Don't have an account? ")
            Text(
                "Register",
                color = Color.Blue,
                modifier = Modifier.clickable { onRegister() },
                fontWeight = FontWeight.Bold
            )
        }
        Spacer(Modifier.height(20.dp))
    }
}

/* ---------------- REGISTER ---------------- */

@Composable
fun RegisterScreen(onRegister: (String) -> Unit, onBack: () -> Unit) {
    var user by remember { mutableStateOf("") }
    var mobile by remember { mutableStateOf("") }
    var pass by remember { mutableStateOf("") }

    Column(
        Modifier
            .fillMaxSize()
            .padding(24.dp)
    ) {
        IconButton(onClick = onBack, modifier = Modifier.padding(top = 20.dp)) {
            Icon(Icons.Default.ArrowBack, contentDescription = "Back")
        }
        
        Text(
            "Create account",
            style = MaterialTheme.typography.headlineLarge,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(top = 20.dp)
        )

        Spacer(Modifier.height(30.dp))

        UberTextField(user, { user = it }, "Full Name", leadingIcon = Icons.Default.Person)
        UberTextField(mobile, { mobile = it }, "Mobile Number", leadingIcon = Icons.Default.Phone)
        UberTextField(
            pass, { pass = it }, "Password", 
            leadingIcon = Icons.Default.Lock,
            visualTransformation = PasswordVisualTransformation()
        )

        Spacer(Modifier.weight(1.0f))

        UberButton("Register", onClick = { onRegister(user) })
        Spacer(Modifier.height(20.dp))
    }
}

/* ---------------- HOME ---------------- */

@Composable
fun HomeScreen(
    username: String,
    onNext: (String, String) -> Unit,
    onLogout: () -> Unit
) {
    var pickup by remember { mutableStateOf("") }
    var drop by remember { mutableStateOf("") }

    Box(Modifier.fillMaxSize()) {
        // Placeholder for Map
        Box(Modifier.fillMaxSize().background(Color(0xFFE0E0E0))) {
            Icon(
                Icons.Default.LocationOn, 
                contentDescription = null, 
                modifier = Modifier.align(Alignment.Center).size(100.dp),
                tint = Color.Gray
            )
        }

        Column(
            Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .background(Color.White, RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp))
                .padding(24.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column {
                    Text("Hi ${username.ifEmpty { "there" }}", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                    Text("Where are you going?", color = Color.Gray, fontSize = 14.sp)
                }
                Spacer(Modifier.weight(1f))
                IconButton(onClick = onLogout, modifier = Modifier.background(Color(0xFFF3F3F3), CircleShape)) {
                    Icon(Icons.Default.Person, contentDescription = "Profile")
                }
            }

            Spacer(Modifier.height(20.dp))

            // Recent Places
            LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                items(listOf("Home", "Work", "Mall", "Gym")) { place ->
                    Row(
                        modifier = Modifier
                            .background(Color(0xFFF3F3F3), RoundedCornerShape(20.dp))
                            .padding(horizontal = 16.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.History, null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(place, fontWeight = FontWeight.Medium)
                    }
                }
            }

            Spacer(Modifier.height(20.dp))

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFFF3F3F3), RoundedCornerShape(12.dp))
                    .padding(12.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Circle, contentDescription = null, modifier = Modifier.size(12.dp), tint = Color.Gray)
                    Spacer(Modifier.width(12.dp))
                    BasicTextField(
                        value = pickup,
                        onValueChange = { pickup = it },
                        modifier = Modifier.fillMaxWidth(),
                        decorationBox = { innerTextField ->
                            if (pickup.isEmpty()) Text("Pickup location", color = Color.Gray)
                            innerTextField()
                        }
                    )
                }
                HorizontalDivider(Modifier.padding(vertical = 12.dp, horizontal = 24.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Place, contentDescription = null, modifier = Modifier.size(16.dp), tint = Color.Black)
                    Spacer(Modifier.width(12.dp))
                    BasicTextField(
                        value = drop,
                        onValueChange = { drop = it },
                        modifier = Modifier.fillMaxWidth(),
                        decorationBox = { innerTextField ->
                            if (drop.isEmpty()) Text("Where to?", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                            innerTextField()
                        }
                    )
                }
            }

            Spacer(Modifier.height(24.dp))

            UberButton("Request Ride", onClick = { onNext(pickup, drop) }, enabled = drop.isNotEmpty())
        }
    }
}

/* ---------------- RIDE SELECTION ---------------- */

data class RideOption(val name: String, val price: String, val icon: ImageVector, val time: String, val desc: String)

@Composable
fun RideSelectionScreen(onSelect: (String, String) -> Unit, onBack: () -> Unit) {
    val rides = listOf(
        RideOption("UberGo", "₹150", Icons.Default.DirectionsCar, "4 mins", "Affordable, compact rides"),
        RideOption("Premier", "₹220", Icons.Default.DirectionsCar, "3 mins", "Top-rated drivers, newer cars"),
        RideOption("Uber Auto", "₹80", Icons.Default.ElectricRickshaw, "2 mins", "Auto-rickshaws at your doorstep"),
        RideOption("Uber Moto", "₹45", Icons.Default.TwoWheeler, "1 min", "Quick and affordable bike rides")
    )

    var selectedIndex by remember { mutableStateOf(0) }

    Column(Modifier.fillMaxSize().background(Color.White)) {
        Box(Modifier.fillMaxWidth().padding(16.dp)) {
            IconButton(onClick = onBack, modifier = Modifier.align(Alignment.CenterStart)) {
                Icon(Icons.Default.ArrowBack, contentDescription = "Back")
            }
            Text("Choose a ride", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, modifier = Modifier.align(Alignment.Center))
        }

        LazyColumn(Modifier.weight(1f)) {
            items(rides.size) { index ->
                val ride = rides[index]
                val isSelected = selectedIndex == index
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { selectedIndex = index }
                        .padding(horizontal = 20.dp, vertical = 16.dp)
                        .background(if (isSelected) Color(0xFFF3F3F3) else Color.Transparent, RoundedCornerShape(12.dp))
                        .padding(if (isSelected) 8.dp else 0.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(ride.icon, contentDescription = null, modifier = Modifier.size(48.dp))
                    Spacer(Modifier.width(16.dp))
                    Column(Modifier.weight(1f)) {
                        Text(ride.name, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                        Text(ride.desc, fontSize = 12.sp, color = Color.Gray)
                        Text(ride.time, fontSize = 12.sp, color = Color.Black, fontWeight = FontWeight.Medium)
                    }
                    Text(ride.price, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                }
                if (!isSelected) HorizontalDivider(modifier = Modifier.padding(horizontal = 24.dp), thickness = 0.5.dp)
            }
        }

        Column(Modifier.padding(24.dp)) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Money, null)
                Spacer(Modifier.width(12.dp))
                Text("Cash", fontWeight = FontWeight.Medium)
                Spacer(Modifier.weight(1f))
                Text("Promo code", color = Color.Blue, fontWeight = FontWeight.Bold)
            }
            Spacer(Modifier.height(16.dp))
            UberButton("Confirm ${rides[selectedIndex].name}", onClick = { onSelect(rides[selectedIndex].name, rides[selectedIndex].price) })
        }
    }
}

/* ---------------- DETAILS ---------------- */

@Composable
fun RideDetailScreen(
    ride: String,
    price: String,
    pickup: String,
    drop: String,
    onNext: () -> Unit,
    onBack: () -> Unit
) {
    Column(Modifier.fillMaxSize().padding(24.dp)) {
        IconButton(onClick = onBack) {
            Icon(Icons.Default.ArrowBack, contentDescription = "Back")
        }
        
        Text("Trip Details", style = MaterialTheme.typography.headlineLarge, fontWeight = FontWeight.Bold)

        Spacer(Modifier.height(30.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Color(0xFFF8F8F8)),
            shape = RoundedCornerShape(12.dp)
        ) {
            Column(Modifier.padding(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Circle, contentDescription = null, modifier = Modifier.size(12.dp), tint = Color.Gray)
                    Spacer(Modifier.width(12.dp))
                    Text(pickup.ifEmpty { "Current Location" }, fontSize = 16.sp)
                }
                Spacer(Modifier.height(16.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Place, contentDescription = null, modifier = Modifier.size(16.dp), tint = Color.Black)
                    Spacer(Modifier.width(12.dp))
                    Text(drop, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                }
            }
        }

        Spacer(Modifier.height(32.dp))

        DetailRow("Selected Ride", ride)
        DetailRow("Base Fare", price)
        DetailRow("Estimated Time", "8 mins")
        DetailRow("Driver Info", "Top Rated")

        Spacer(Modifier.weight(1f))

        UberButton("Proceed to Payment", onClick = onNext)
    }
}

@Composable
fun DetailRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, color = Color.Gray)
        Text(value, fontWeight = FontWeight.Bold, fontSize = 16.sp)
    }
}

/* ---------------- PAYMENT ---------------- */

@Composable
fun PaymentScreen(price: String, onPay: () -> Unit, onBack: () -> Unit) {
    var selectedMethod by remember { mutableStateOf("Personal • Cash") }

    Column(Modifier.fillMaxSize().padding(24.dp)) {
        IconButton(onClick = onBack) {
            Icon(Icons.Default.Close, contentDescription = "Close")
        }
        
        Text("Payment Options", style = MaterialTheme.typography.headlineLarge, fontWeight = FontWeight.Bold)
        Text("Total to pay: $price", color = Color.Gray)

        Spacer(Modifier.height(30.dp))

        PaymentOptionItem("Personal • Cash", Icons.Default.Money, selectedMethod == "Personal • Cash") { selectedMethod = "Personal • Cash" }
        PaymentOptionItem("Google Pay", Icons.Default.AccountBalanceWallet, selectedMethod == "GPay") { selectedMethod = "GPay" }
        PaymentOptionItem("Credit Card (**** 1234)", Icons.Default.CreditCard, selectedMethod == "Card") { selectedMethod = "Card" }

        Spacer(Modifier.weight(1f))

        UberButton("Book Ride", onClick = onPay)
    }
}

@Composable
fun PaymentOptionItem(name: String, icon: ImageVector, isSelected: Boolean, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(vertical = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = null, modifier = Modifier.size(24.dp))
        Spacer(Modifier.width(16.dp))
        Text(name, fontSize = 18.sp, modifier = Modifier.weight(1f))
        if (isSelected) {
            Icon(Icons.Default.Check, contentDescription = null, tint = Color.Green)
        }
    }
    HorizontalDivider(thickness = 0.5.dp)
}

/* ---------------- SEARCHING ---------------- */

@Composable
fun SearchingDriverScreen(onFound: () -> Unit) {
    LaunchedEffect(Unit) {
        delay(3000)
        onFound()
    }

    Column(
        Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        CircularProgressIndicator(color = Color.Black, strokeWidth = 6.dp)
        Spacer(Modifier.height(24.dp))
        Text("Searching for nearby drivers...", fontWeight = FontWeight.Bold, fontSize = 18.sp)
        Text("Connecting you to the best ride", color = Color.Gray)
    }
}

/* ---------------- CONFIRMATION ---------------- */

@Composable
fun ConfirmationScreen(onDone: () -> Unit) {
    Column(
        Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(contentAlignment = Alignment.Center) {
            Box(Modifier.size(120.dp).background(Color(0xFFE8F5E9), CircleShape))
            Icon(
                Icons.Default.CheckCircle, 
                contentDescription = null, 
                modifier = Modifier.size(80.dp), 
                tint = Color(0xFF2E7D32)
            )
        }
        
        Spacer(Modifier.height(24.dp))
        
        Text(
            "Ride Confirmed!", 
            style = MaterialTheme.typography.headlineMedium, 
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center
        )
        
        Spacer(Modifier.height(12.dp))
        
        Text(
            "Driver: Rahul (4.9 ★)\nVehicle: White Swift (DL 1CA 1234)",
            color = Color.Gray,
            textAlign = TextAlign.Center,
            lineHeight = 22.sp
        )

        Spacer(Modifier.height(40.dp))

        UberButton("Track My Ride", onClick = onDone)
    }
}
