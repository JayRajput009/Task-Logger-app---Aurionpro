package com.example.taskloggerapp

import android.annotation.SuppressLint
import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.taskloggerapp.data.TodoData
import com.example.taskloggerapp.database.TodoDatabase
import com.example.taskloggerapp.ui.theme.TaskLoggerAppTheme
import kotlinx.coroutines.launch
import java.util.Calendar
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.TextField
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.navigation.NavController
import com.example.taskloggerapp.tododao.TodoDao
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        WindowCompat.setDecorFitsSystemWindows(window, false) // Needed for safe area padding
        setContent {
            TaskLoggerAppTheme {
                Navigation()
            }
        }
    }
}

@Composable
fun Navigation() {
    val context = LocalContext.current
    val navController = rememberNavController()
    val dataStoreManager = remember { DataStoreManager(context) }
    val loginStateFlow =
        dataStoreManager.loginData.collectAsState(initial = null)
    val loginData = loginStateFlow.value
    if (loginData == null) {

        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator(
                color = Color.Blue
            )
        }
    } else {

        val startDestination = if (loginData.isLoggedIn) "home" else "login"

        NavHost(navController = navController, startDestination = startDestination) {
            composable("login") {
                LoginScreen(navController, dataStoreManager)
            }
            composable("home") {
                TodoHomeScreen(navController, dataStoreManager)
            }
            composable("create_todo") {
                CreateTodoScreen(navController)
            }
        }
    }
}


@Composable
fun LoginScreen(navController: NavController, dataStoreManager: DataStoreManager) {
    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    val correctEmail = "admin@gmail.com"
    val correctPassword = "admin"
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }
    val keyboardController = LocalSoftwareKeyboardController.current
    val scrollState = rememberScrollState()

    Scaffold(
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) }
    ) { paddingValues ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(color = Color.White)

        ) {

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues) // Safe area padding first
                    .padding(16.dp)         // Inner padding
            ) {
                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center

                ) {
                    // app bar text

                    Icon(
                        imageVector = Icons.Default.CheckCircle,
                        contentDescription = "Delete",
                        tint = Color.Blue.copy(alpha = 0.6f),
                        modifier = Modifier.size(35.dp) // adjust size if needed
                    )

                    Text(
                        "DailyDone", style = TextStyle(
                            color = Color.Black, fontSize = 18.sp, fontWeight = FontWeight.W600
                        )
                    )

                }


                Spacer(modifier = Modifier.height(30.dp))

                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "Welcome Back\nTime to Tackle Tasks",
                        color = Color.Black,
                        fontSize = 25.sp,
                        fontWeight = FontWeight.W600,
                        textAlign = TextAlign.Center,

                        )
                }

                Spacer(modifier = Modifier.height(50.dp))






                Text(
                    "Your Name", style = TextStyle(
                        color = Color.Black, fontWeight = FontWeight.W500, fontSize = 15.sp
                    )
                )
                Spacer(modifier = Modifier.height(10.dp))
                CustomInputField(
                    value = name, onValueChange = { name = it }, hint = "Enter your name"
                )
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    "Your Email", style = TextStyle(
                        color = Color.Black, fontWeight = FontWeight.W500, fontSize = 15.sp
                    )
                )
                Spacer(modifier = Modifier.height(10.dp))
                CustomInputField(
                    value = email, onValueChange = { email = it }, hint = "Enter your Email"
                )
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    "Your Password", style = TextStyle(
                        color = Color.Black, fontWeight = FontWeight.W500, fontSize = 15.sp
                    )
                )
                Spacer(modifier = Modifier.height(10.dp))
                CustomInputField(
                    value = password,
                    onValueChange = { password = it },
                    hint = "Enter your Password"
                )
                Spacer(modifier = Modifier.height(300.dp))




                Box(modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        color = Color.Blue.copy(alpha = 0.7f),
                        shape = RoundedCornerShape(5.dp) // Border radius
                    )
                    .clickable {
                        scope.launch {
                            keyboardController?.hide()
                            if (email == correctEmail && password == correctPassword) {
                                scope.launch {
                                    dataStoreManager.saveLoginData(name, email, password)

                                    snackbarHostState.showSnackbar("Login Successful!")


                                    navController.navigate("home") {
                                        popUpTo("login") { inclusive = true }
                                    }
                                }
                            } else {
                                scope.launch {
                                    snackbarHostState.showSnackbar("Invalid email or password")
                                }
                            }
                        }
                    }
                    .height(50.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        "Login", style = TextStyle(
                            color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.W600
                        )
                    )
                }
            }
        }
    }
}


// home screen
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TodoHomeScreen(navController: NavHostController, dataStoreManager: DataStoreManager) {
//    var searchbar by remember { mutableStateOf("") }
    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    val db = TodoDatabase.getDatabase(context)
    val userDao = db.todoDao()
    val todoList = remember {
        mutableStateListOf<TodoData>()
    }

    var findByTitle by remember { mutableStateOf("") }
    var foundTodos by remember { mutableStateOf<List<TodoData>?>(null) }
    val loginData by dataStoreManager.loginData.collectAsState(
        initial = LoginData("", "", "", false)
    )

    LaunchedEffect(Unit) {
        userDao.getAllTodos().collect { todo ->
            todoList.clear()
            todoList.addAll(todo)
        }
    }


    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .systemBarsPadding() // Safe area padding
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.White)
                .padding(innerPadding)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
            ) {
                Spacer(modifier = Modifier.height(15.dp))


                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,

                    ) {
                    // app bar text

                    Icon(
                        imageVector = Icons.Default.CheckCircle,
                        contentDescription = "Delete",
                        tint = Color.Blue.copy(alpha = 0.6f),
                        modifier = Modifier.size(35.dp) // adjust size if needed
                    )

                    Text(
                        "DailyDone", style = TextStyle(
                            color = Color.Black, fontSize = 18.sp, fontWeight = FontWeight.W600
                        )
                    )

                }

                Spacer(modifier = Modifier.height(50.dp))

                if (todoList.isEmpty()) {

                } else {
                    // app bar text
                    Text(
                        "Hello, ${loginData.name}", style = TextStyle(
                            color = Color.Black, fontSize = 20.sp, fontWeight = FontWeight.W600
                        )
                    )
                    Spacer(modifier = Modifier.height(5.dp))

                    Text(
                        "Let's get started keeping your task organized", style = TextStyle(
                            color = Color.Black.copy(alpha = 0.4f),
                            fontSize = 14.sp,
                            fontWeight = FontWeight.W500
                        )
                    )
                    Spacer(modifier = Modifier.height(10.dp))


                    // Search bar
                    CustomInputField(
                        value = findByTitle,
                        onValueChange = { input ->
                            findByTitle = input

                            scope.launch {
                                foundTodos = if (findByTitle.isBlank()) {
                                    null
                                } else {
                                    userDao.searchByTitle(findByTitle)
                                }
                            }

                        },
                        hint = "Search by title",
                    )


                    Spacer(modifier = Modifier.height(20.dp))


                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {

                        Text(
                            "All Todo's", style = TextStyle(
                                color = Color.Black, fontWeight = FontWeight.W500, fontSize = 16.sp

                            )
                        )



                        Box(modifier = Modifier
                            .background(
                                Color.Blue.copy(alpha = 0.1f), RoundedCornerShape(5.dp)
                            )
                            .clickable {
                                navController.navigate("create_todo")
                            }
                            .padding(horizontal = 10.dp, vertical = 8.dp),
                            contentAlignment = Alignment.Center) {
                            Text(
                                "+Add Todo", style = TextStyle(
                                    color = Color.Blue.copy(alpha = 0.6f),
                                    fontWeight = FontWeight.W500,
                                    fontSize = 13.sp
                                )
                            )
                        }


                    }
                }



                Spacer(modifier = Modifier.height(10.dp))

                // task card


                // Check if data is still loading
                var isLoading by remember { mutableStateOf(true) }

                LaunchedEffect(Unit) {
                    userDao.getAllTodos().collect { todos ->
                        todoList.clear()
                        todoList.addAll(todos)
                        isLoading = false // data loaded
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                if (isLoading) {

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(340.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(color = Color.Blue)
                    }
                } else if (todoList.isEmpty()) {
                    // No todos
                    Column(
                        modifier = Modifier.padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(340.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.img),
                                contentDescription = "No Todo Image",
                                modifier = Modifier.fillMaxSize(),
                                contentScale = ContentScale.Crop
                            )
                        }
                        Text(
                            text = "There Are No Todo's Yet, ${loginData.name}",
                            style = TextStyle(
                                fontSize = 22.sp, fontWeight = FontWeight.Bold, color = Color.Black
                            ),
                            modifier = Modifier.padding(bottom = 8.dp),
                            textAlign = TextAlign.Center
                        )

                        Text(
                            text = "You have no tasks yet. Add a new task to get started today!",
                            style = TextStyle(
                                fontSize = 16.sp, color = Color.Gray, lineHeight = 22.sp
                            ),
                            modifier = Modifier.padding(bottom = 16.dp),
                            textAlign = TextAlign.Center,
                            maxLines = 2
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Box(modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                color = Color.Blue.copy(alpha = 0.7f),
                                shape = RoundedCornerShape(5.dp)
                            )
                            .clickable {
                                navController.navigate("create_todo")
                            }
                            .height(50.dp), contentAlignment = Alignment.Center) {
                            Text(
                                "+ Add Todo", style = TextStyle(
                                    color = Color.White,
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.W600
                                )
                            )
                        }
                    }
                } else {

                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {

                        if (foundTodos != null) {
                            items(foundTodos!!) { todo ->
                                TodoCardUi(todo, scope, userDao)
                            }
                        } else {
                            items(todoList) { todo -> TodoCardUi(todo, scope, userDao) }
                        }
                    }

                }


            }
        }
    }
}


// each card of todo
@Composable
fun TodoCardUi(todo: TodoData, scope: CoroutineScope, userDao: TodoDao) {
    val snackbarHostState = remember { SnackbarHostState() }
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                Color.Gray.copy(alpha = 0.1f), shape = RoundedCornerShape(5.dp)
            )
            .border(
                width = 1.dp,
                color = Color.Gray.copy(alpha = 0.1f),
                shape = RoundedCornerShape(5.dp)
            )
            .padding(0.dp) // optional
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(IntrinsicSize.Min)
        ) {
            // Green color bar
            Box(
                modifier = Modifier
                    .width(7.dp)
                    .fillMaxHeight()
                    .background(
                        color = Color(todo.color.toULong()), shape = RoundedCornerShape(
                            topStart = 5.dp, bottomStart = 5.dp
                        )
                    )
            )

            // Right content
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp, vertical = 10.dp)
            ) {
                Text(
                    todo.title,
                    fontWeight = FontWeight.Bold,
                    color = Color.Black,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(modifier = Modifier.height(3.dp))

                Text(
                    todo.description, color = Color.Gray, maxLines = 3
                )

                Spacer(modifier = Modifier.height(10.dp))

                HorizontalDivider(
                    color = Color.Gray.copy(alpha = 0.2f)
                )

                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {

                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.img_1), // replace with your drawable name
                            contentDescription = "Time Icon",
                            modifier = Modifier.size(25.dp),
                            colorFilter = ColorFilter.tint(Color.Gray)
                        )
                        Spacer(modifier = Modifier.width(2.dp))

                        Text(
                            todo.time, style = TextStyle(
                                color = Color.Black.copy(alpha = 0.7f),
                                fontWeight = FontWeight.W500,
                                fontSize = 14.sp

                            )
                        )
                        Spacer(modifier = Modifier.width(5.dp))
                        Box(
                            modifier = Modifier
                                .clip(CircleShape)
                                .size(5.dp)
                                .background(color = Color.Gray)
                        ) {

                        }
                        Spacer(modifier = Modifier.width(5.dp))

                        Text(
                            todo.date, style = TextStyle(
                                color = Color.Black.copy(alpha = 0.7f),
                                fontWeight = FontWeight.W500,
                                fontSize = 14.sp

                            )
                        )

                    }
                    Box(modifier = Modifier
                        .background(
                            Color.Red.copy(alpha = 0.1f), RoundedCornerShape(5.dp)
                        )
                        .clickable {
                            scope.launch {
                                userDao.delete(todo)
                                snackbarHostState.showSnackbar("Todo \\\"${todo.title}\\\" is deleted")
                            }
                        }
                        .padding(horizontal = 14.dp, vertical = 5.dp),
                        contentAlignment = Alignment.Center) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.Delete,
                                contentDescription = "Delete",
                                tint = Color.Red,
                                modifier = Modifier.size(18.dp) // adjust size if needed
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                "Delete", style = TextStyle(
                                    color = Color.Red,
                                    fontWeight = FontWeight.W500,
                                    fontSize = 13.sp
                                )
                            )
                        }
                    }
                }
            }
        }
    }
}


// create new todo
@Composable
fun CreateTodoScreen(navController: NavHostController) {

    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    val db = TodoDatabase.getDatabase(context)
    val userDao = db.todoDao()
    val todoList = remember {
        mutableStateListOf<TodoData>()
    }

    LaunchedEffect(Unit) {
        userDao.getAllTodos().collect { todo ->
            todoList.clear()
            todoList.addAll(todo)
        }
    }


    var title by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }

    val availableColors = listOf(
        Color(0xFF00E676), // Green Accent
        Color(0xFFFFC107), // Amber
        Color(0xFF03A9F4), // Light Blue
        Color(0xFFE91E63), // Pink
        Color(0xFF9C27B0), // Purple
        Color(0xFFFF5722), // Deep Orange
        Color(0xFF4CAF50)  // Medium Green
    )

    var selectedColor by remember { mutableStateOf(availableColors.first()) }

    var selectedDate by remember { mutableStateOf("") }
    var selectedTime by remember { mutableStateOf("") }

    val snackbarHostState = remember { SnackbarHostState() }



    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .systemBarsPadding()
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .background(Color.White)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
            ) {
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(imageVector = Icons.Default.ArrowBack,
                        contentDescription = "Back",
                        tint = Color.Black,
                        modifier = Modifier
                            .size(25.dp)
                            .clickable { navController.popBackStack() })
                    Box(
                        modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center
                    ) {
                        Text(
                            "Create a New Todo", style = TextStyle(
                                color = Color.Black, fontSize = 18.sp, fontWeight = FontWeight.W500
                            )
                        )
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                Column(
                    modifier = Modifier.fillMaxWidth()
                ) {
                    // Task Title
                    Text(
                        "Task Title", style = TextStyle(
                            color = Color.Black, fontWeight = FontWeight.W500, fontSize = 15.sp
                        )
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    CustomInputField(
                        value = title, onValueChange = { title = it }, hint = "Enter your title"
                    )

                    Spacer(modifier = Modifier.height(15.dp))

                    // Task Description
                    Text(
                        "Task Description", style = TextStyle(
                            color = Color.Black, fontWeight = FontWeight.W500, fontSize = 15.sp
                        )
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    CustomInputField(
                        value = description,
                        onValueChange = { description = it },
                        hint = "Enter your description"
                    )

                    Spacer(modifier = Modifier.height(20.dp))

                    // Pick Task Color
                    Text(
                        "Pick Task Color", style = TextStyle(
                            color = Color.Black, fontWeight = FontWeight.W500, fontSize = 15.sp
                        )
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        availableColors.forEach { color ->
                            Box(modifier = Modifier
                                .size(40.dp)
                                .background(color, shape = RoundedCornerShape(8.dp))
                                .border(
                                    width = 1.3.dp,
                                    color = if (color == selectedColor) Color.Black else Color.Gray.copy(
                                        alpha = 0.3f
                                    ),
                                    shape = RoundedCornerShape(8.dp)
                                )
                                .clickable { selectedColor = color })
                        }
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    // Date Picker Field
                    Text(
                        "Select Date", style = TextStyle(
                            color = Color.Black, fontWeight = FontWeight.W500, fontSize = 15.sp
                        )
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedTextField(
                        value = selectedDate,
                        onValueChange = {},
                        placeholder = { Text("Pick a date", color = Color.Gray) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                showDatePicker(context) { date ->
                                    selectedDate = date
                                }
                            },
                        singleLine = true,
                        enabled = false, // disables manual input
                        colors = OutlinedTextFieldDefaults.colors(
                            disabledBorderColor = Color.LightGray,
                            disabledTextColor = Color.Black,
                            disabledPlaceholderColor = Color.Gray
                        )
                    )

                    Spacer(modifier = Modifier.height(15.dp))

                    // Time Picker Field
                    Text(
                        "Select Time", style = TextStyle(
                            color = Color.Black, fontWeight = FontWeight.W500, fontSize = 15.sp
                        )
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedTextField(
                        value = selectedTime,
                        onValueChange = {},
                        placeholder = { Text("Pick a time", color = Color.Gray) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                showTimePicker(context) { time ->
                                    selectedTime = time
                                }
                            },
                        singleLine = true,
                        enabled = false,
                        colors = OutlinedTextFieldDefaults.colors(
                            disabledBorderColor = Color.LightGray,
                            disabledTextColor = Color.Black,
                            disabledPlaceholderColor = Color.Gray
                        )
                    )

                    Spacer(modifier = Modifier.height(20.dp))

                    Box(modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            color = Color.Blue.copy(alpha = 0.7f),
                            shape = RoundedCornerShape(5.dp) // Border radius
                        )
                        .clickable {
                            scope.launch {
                                userDao.insert(
                                    TodoData(
                                        title = title,
                                        description = description,
                                        color = selectedColor.value.toLong(), // <-- FIXED
                                        time = selectedTime,
                                        date = selectedDate
                                    )
                                )

                                snackbarHostState.showSnackbar("Task has been added")
                            }

                            navController.popBackStack()
                        }
                        .height(50.dp), // Better than size for full width + height
                        contentAlignment = Alignment.Center // Center text
                    ) {
                        Text(
                            "Create Todo", style = TextStyle(
                                color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.W600
                            )
                        )
                    }


                }
            }
        }
    }
}


// date picker
private fun showDatePicker(context: Context, onDateSelected: (String) -> Unit) {
    val calendar = Calendar.getInstance()
    DatePickerDialog(
        context,
        { _, year, month, dayOfMonth ->
            onDateSelected("$dayOfMonth/${month + 1}/$year")
        },
        calendar.get(Calendar.YEAR),
        calendar.get(Calendar.MONTH),
        calendar.get(Calendar.DAY_OF_MONTH)
    ).show()
}


// time picker
private fun showTimePicker(context: Context, onTimeSelected: (String) -> Unit) {
    val calendar = Calendar.getInstance()
    TimePickerDialog(
        context, { _, hour, minute ->
            onTimeSelected(String.format("%02d:%02d", hour, minute))
        }, calendar.get(Calendar.HOUR_OF_DAY), calendar.get(Calendar.MINUTE), true
    ).show()
}


// custominputfeild
@Composable
fun CustomInputField(
    value: String, onValueChange: (String) -> Unit, hint: String, modifier: Modifier = Modifier
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier.fillMaxWidth(),
        placeholder = { Text(hint, color = Color.Gray) }, // Hint color
        label = null, // No floating label
        singleLine = true,
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = Color.Gray.copy(alpha = 0.3f),
            unfocusedBorderColor = Color.LightGray,
            focusedLabelColor = Color.Transparent,
            unfocusedLabelColor = Color.Transparent,
            cursorColor = Color.Black, // Cursor color
            focusedTextColor = Color.Black, // Text color when focused
            unfocusedTextColor = Color.Black // Text color when unfocused
        )
    )
}
