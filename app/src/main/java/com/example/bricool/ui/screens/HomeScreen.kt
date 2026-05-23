package com.example.bricool.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.bricool.data.model.ServiceProvider
import com.example.bricool.ui.MainViewModel
import com.example.bricool.ui.navigation.Screen

data class ServiceCategory(
    val name: String,
    val icon: ImageVector,
    val color: Color
)

fun getServiceCategory(name: String): ServiceCategory {
    return when (name.lowercase()) {
        "plumber" -> ServiceCategory("Plumber", Icons.Default.Build, Color(0xFF4F46E5))
        "electrician" -> ServiceCategory("Electrician", Icons.Default.ElectricalServices, Color(0xFFD97706))
        "cleaning" -> ServiceCategory("Cleaning", Icons.Default.CleaningServices, Color(0xFF059669))
        "painter" -> ServiceCategory("Painter", Icons.Default.FormatPaint, Color(0xFFDB2777))
        "carpenter" -> ServiceCategory("Carpenter", Icons.Default.Handyman, Color(0xFFEA580C))
        else -> ServiceCategory(name, Icons.Default.Business, Color(0xFF6B7280))
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(navController: NavController, viewModel: MainViewModel) {
    val allProviders by viewModel.filteredProviders.collectAsState(initial = emptyList())
    val searchQuery by viewModel.searchQuery.collectAsState(initial = "")
    val selectedFilter by viewModel.selectedFilterType.collectAsState(initial = null)
    val selectedCity by viewModel.selectedCity.collectAsState(initial = null)
    val isLoading by viewModel.isLoading.collectAsState(initial = false)

    val cities = remember { derivedStateOf { viewModel.getAvailableCities() } }
    var cityDropdownExpanded by remember { mutableStateOf(false) }

    val categories = listOf(
        ServiceCategory("All", Icons.Default.AllInclusive, Color(0xFF4F46E5)),
        ServiceCategory("Plumber", Icons.Default.Build, Color(0xFF4F46E5)),
        ServiceCategory("Electrician", Icons.Default.ElectricalServices, Color(0xFFD97706)),
        ServiceCategory("Cleaning", Icons.Default.CleaningServices, Color(0xFF059669)),
        ServiceCategory("Painter", Icons.Default.FormatPaint, Color(0xFFDB2777)),
        ServiceCategory("Carpenter", Icons.Default.Handyman, Color(0xFFEA580C))
    )

    LaunchedEffect(Unit) {
        viewModel.fetchProviders()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(
                                    Brush.linearGradient(
                                        colors = listOf(Color(0xFF4F46E5), Color(0xFF7C3AED))
                                    )
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                "B",
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 18.sp
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                "Bricool",
                                fontWeight = FontWeight.Bold,
                                fontSize = 18.sp
                            )
                            Text(
                                if (selectedCity != null) "Services in $selectedCity"
                                else "National Services",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color(0xFF6B7280)
                            )
                        }
                    }
                },
                actions = {
                    IconButton(onClick = { navController.navigate(Screen.Chatbot.route) }) {
                        BadgedBox(badge = { Badge { Text("AI") } }) {
                            Icon(
                                Icons.Default.SmartToy,
                                contentDescription = "AI Assistant",
                                tint = Color(0xFF4F46E5)
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color.White,
                    scrolledContainerColor = Color.White
                )
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { navController.navigate(Screen.Chatbot.route) },
                containerColor = Color(0xFF4F46E5),
                contentColor = Color.White,
                icon = {
                    Icon(Icons.Default.SmartToy, contentDescription = null, modifier = Modifier.size(20.dp))
                },
                text = { Text("Ask AI", fontWeight = FontWeight.SemiBold) },
                shape = RoundedCornerShape(16.dp),
                elevation = FloatingActionButtonDefaults.elevation(
                    defaultElevation = 6.dp,
                    pressedElevation = 10.dp
                )
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(Color(0xFFF9FAFB))
        ) {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(bottom = 80.dp)
            ) {
                item {
                    Column(
                        modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp)
                    ) {
                            Text(
                                if (selectedCity != null) "Find Services in $selectedCity"
                                else "Find Local Services",
                                style = MaterialTheme.typography.headlineLarge,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF111827)
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = if (selectedCity != null) "Discover professionals in $selectedCity"
                                else "Discover nearby professionals instantly",
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color(0xFF6B7280)
                            )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Discover nearby professionals instantly",
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color(0xFF6B7280)
                        )
                    }
                }

                item {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { viewModel.setSearchQuery(it) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp)
                            .padding(bottom = 16.dp),
                        placeholder = { Text("Search by name, service, or address...") },
                        leadingIcon = {
                            Icon(Icons.Default.Search, contentDescription = null, tint = Color(0xFF4F46E5))
                        },
                        trailingIcon = {
                            if (searchQuery.isNotEmpty()) {
                                IconButton(onClick = { viewModel.setSearchQuery("") }) {
                                    Icon(Icons.Default.Clear, contentDescription = "Clear", tint = Color(0xFF9CA3AF))
                                }
                            }
                        },
                        shape = RoundedCornerShape(16.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Color(0xFF4F46E5),
                            unfocusedBorderColor = Color(0xFFE5E7EB),
                            focusedContainerColor = Color.White,
                            unfocusedContainerColor = Color.White
                        ),
                        singleLine = true
                    )
                }

                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp)
                            .padding(bottom = 12.dp)
                    ) {
                        ExposedDropdownMenuBox(
                            expanded = cityDropdownExpanded,
                            onExpandedChange = { cityDropdownExpanded = it }
                        ) {
                            OutlinedTextField(
                                value = selectedCity ?: "All Cities",
                                onValueChange = {},
                                readOnly = true,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .menuAnchor(),
                                label = { Text("City") },
                                leadingIcon = {
                                    Icon(Icons.Default.LocationOn, contentDescription = null, tint = Color(0xFF4F46E5))
                                },
                                trailingIcon = {
                                    ExposedDropdownMenuDefaults.TrailingIcon(expanded = cityDropdownExpanded)
                                },
                                shape = RoundedCornerShape(16.dp),
                                singleLine = true,
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = Color(0xFF4F46E5),
                                    unfocusedBorderColor = Color(0xFFE5E7EB),
                                    focusedContainerColor = Color.White,
                                    unfocusedContainerColor = Color.White
                                )
                            )
                            ExposedDropdownMenu(
                                expanded = cityDropdownExpanded,
                                onDismissRequest = { cityDropdownExpanded = false }
                            ) {
                                DropdownMenuItem(
                                    text = { Text("All Cities", fontWeight = if (selectedCity == null) FontWeight.Bold else FontWeight.Normal) },
                                    onClick = {
                                        viewModel.setCity(null)
                                        cityDropdownExpanded = false
                                    }
                                )
                                cities.value.forEach { city ->
                                    DropdownMenuItem(
                                        text = { Text(city, fontWeight = if (selectedCity == city) FontWeight.Bold else FontWeight.Normal) },
                                        onClick = {
                                            viewModel.setCity(city)
                                            cityDropdownExpanded = false
                                        }
                                    )
                                }
                            }
                        }
                    }
                }

                item {
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 20.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(categories) { category ->
                            val isSelected = if (category.name == "All") {
                                selectedFilter == null
                            } else {
                                selectedFilter == category.name
                            }
                            FilterChip(
                                selected = isSelected,
                                onClick = {
                                    viewModel.setFilterType(if (category.name == "All") null else category.name)
                                },
                                label = {
                                    Text(
                                        category.name,
                                        fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal
                                    )
                                },
                                leadingIcon = {
                                    Icon(
                                        category.icon,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp),
                                        tint = if (isSelected) Color.White else category.color
                                    )
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = category.color,
                                    selectedLabelColor = Color.White,
                                    containerColor = Color.White
                                ),
                                shape = RoundedCornerShape(12.dp),
                                border = FilterChipDefaults.filterChipBorder(
                                    enabled = true,
                                    selected = isSelected,
                                    borderColor = category.color.copy(alpha = 0.3f),
                                    selectedBorderColor = Color.Transparent
                                )
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                }

                if (isLoading) {
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(200.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator(
                                color = Color(0xFF4F46E5),
                                modifier = Modifier.size(40.dp),
                                strokeWidth = 3.dp
                            )
                        }
                    }
                } else if (allProviders.isEmpty()) {
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(300.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Icon(
                                    Icons.Default.SearchOff,
                                    contentDescription = null,
                                    modifier = Modifier.size(64.dp),
                                    tint = Color(0xFFD1D5DB)
                                )
                                Spacer(modifier = Modifier.height(12.dp))
                                Text(
                                    text = if (searchQuery.isNotBlank()) "No providers match \"$searchQuery\""
                                    else "No providers available",
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = Color(0xFF9CA3AF)
                                )
                            }
                        }
                    }
                } else {
                    item {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 20.dp)
                                .padding(bottom = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "${allProviders.size} provider${if (allProviders.size != 1) "s" else ""} found",
                                style = MaterialTheme.typography.titleSmall,
                                color = Color(0xFF6B7280),
                                fontWeight = FontWeight.Medium
                            )
                            TextButton(onClick = {
                                viewModel.fetchProviders()
                                navController.navigate(Screen.Map.route)
                            }) {
                                Icon(
                                    Icons.Default.LocationOn,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp),
                                    tint = Color(0xFF4F46E5)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    "View Map",
                                    color = Color(0xFF4F46E5),
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }

                    items(allProviders, key = { it.id }) { provider ->
                        ProviderCard(
                            provider = provider,
                            onClick = {
                                viewModel.selectProvider(provider)
                                navController.navigate(Screen.ProviderDetail.route)
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun ProviderCard(provider: ServiceProvider, onClick: () -> Unit) {
    val category = getServiceCategory(provider.serviceType)

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
            .padding(bottom = 10.dp)
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(20.dp),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 2.dp,
            pressedElevation = 4.dp
        ),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(60.dp)
                    .clip(CircleShape)
                    .background(category.color.copy(alpha = 0.12f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = category.icon,
                    contentDescription = null,
                    tint = category.color,
                    modifier = Modifier.size(30.dp)
                )
            }

            Spacer(modifier = Modifier.width(16.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = provider.name,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    color = Color(0xFF111827)
                )
                Spacer(modifier = Modifier.height(6.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = category.color.copy(alpha = 0.12f)
                    ) {
                        Text(
                            text = provider.serviceType,
                            style = MaterialTheme.typography.labelSmall,
                            color = category.color,
                            fontWeight = FontWeight.Medium,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = provider.starDisplay,
                        color = Color(0xFFF59E0B),
                        style = MaterialTheme.typography.labelMedium,
                        letterSpacing = (-1).sp
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = provider.formattedRating,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF6B7280)
                    )
                }
                if (provider.address.isNotBlank()) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            Icons.Default.LocationOn,
                            contentDescription = null,
                            modifier = Modifier.size(14.dp),
                            tint = Color(0xFF9CA3AF)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = provider.address,
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFF6B7280),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            Icon(
                Icons.Default.ChevronRight,
                contentDescription = null,
                tint = Color(0xFFD1D5DB),
                modifier = Modifier.size(24.dp)
            )
        }
    }
}
