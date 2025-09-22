package com.example.studentscdulingapp.presentation.Screen

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.airbnb.lottie.compose.LottieAnimation
import com.airbnb.lottie.compose.LottieCompositionSpec
import com.airbnb.lottie.compose.LottieConstants
import com.airbnb.lottie.compose.animateLottieCompositionAsState
import com.airbnb.lottie.compose.rememberLottieComposition
import com.example.studentscdulingapp.Domain.Model.UserData
import com.example.studentscdulingapp.R
import com.example.studentscdulingapp.presentation.Navigation.Routes
import com.example.studentscdulingapp.presentation.ViewModel.ProjectViewModel

@Composable
fun SignUpScreen(viewModel: ProjectViewModel = hiltViewModel(), navController: NavController) {
    val context = LocalContext.current
    val signupstate = viewModel.SignUpState.collectAsState()
    val state by rememberLottieComposition(
        LottieCompositionSpec.RawRes(R.raw.tree2)
    )
    val progress by animateLottieCompositionAsState(
        state, iterations = LottieConstants.IterateForever
    )
    val name = remember { mutableStateOf("") }
    val phone = remember { mutableStateOf("") }
    val password = remember { mutableStateOf("") }
    val email = remember { mutableStateOf("") }
    val confirmpassword = remember { mutableStateOf("") }
    var isPasswordVisible = remember { mutableStateOf(false) }

    LaunchedEffect (signupstate.value.userData){
        if(signupstate.value.userData!=null){
            navController.navigate(Routes.LoginScreen)
        }
    }

    if (signupstate.value.isLoading) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
    } else  {

        Box(modifier = Modifier.fillMaxSize()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        _root_ide_package_.androidx.compose.ui.graphics.Color(
                            0xFF056208
                        )
                    )
            ) {

                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = Alignment.Center
                )
                {

                    LottieAnimation(
                        composition = state,
                        progress = { progress },
                        modifier = Modifier
                            .size(170.dp)
                            .padding(top = 50.dp)

                    )
                }
                Spacer(modifier = Modifier.padding(20.dp))
                Card(modifier = Modifier.fillMaxSize(), RoundedCornerShape(40.dp)) {
                    Text(
                        "Sign Up",
                        style = TextStyle(
                            fontSize = 50.sp,
                            fontWeight = FontWeight.Bold, color = Color.Black
                        ), modifier = Modifier
                            .align(Alignment.CenterHorizontally)
                            .padding(top = 20.dp)
                    )
                    Spacer(modifier = Modifier.height(20.dp))

                    OutlinedTextField(
                        value = name.value,
                        onValueChange = { name.value = it },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 20.dp, end = 20.dp),
                        label = { Text("Name") }, placeholder = { Text("Enter your name") },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Default.AccountCircle,
                                contentDescription = null
                            )
                        },
                        singleLine = true,
                    )
                    Spacer(modifier = Modifier.height(5.dp))

                    OutlinedTextField(
                        value = phone.value,
                        onValueChange = { phone.value = it },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 20.dp, end = 20.dp),
                        label = { Text("Phone Number") },
                        placeholder = { Text("Enter your phone number") },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Default.Phone,
                                contentDescription = null
                            )
                        },
                        singleLine = true,
                    )
                    Spacer(modifier = Modifier.height(5.dp))

                    OutlinedTextField(
                        value = email.value,
                        onValueChange = { email.value = it },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 20.dp, end = 20.dp),
                        label = { Text("Email") }, placeholder = { Text("Enter your email") },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Default.Email,
                                contentDescription = null
                            )
                        },
                        singleLine = true,
                    )

                    Spacer(modifier = Modifier.height(5.dp))
                    OutlinedTextField(
                        value = password.value,
                        onValueChange = { password.value = it },
                        label = { Text("Password", color = Color.Black) },
                        placeholder = { Text("Enter your password", color = Color.Black) },
                        leadingIcon = {
                            IconButton(onClick = {
                                isPasswordVisible.value = !isPasswordVisible.value
                            }) {
                                Icon(
                                    imageVector = if (isPasswordVisible.value) Icons.Default.Lock else Icons.Default.Lock,
                                    contentDescription = if (isPasswordVisible.value) "Hide password" else "Show password",
                                    tint = Color.Black
                                )
                            }
                        },
                        visualTransformation = if (isPasswordVisible.value) VisualTransformation.None else PasswordVisualTransformation(),
                        singleLine = true,

                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 20.dp, end = 20.dp)

                    )
                    Spacer(modifier = Modifier.height(5.dp))
                    OutlinedTextField(
                        value = confirmpassword.value,
                        onValueChange = { confirmpassword.value = it },
                        label = { Text(" Confirm Password", color = Color.Black) },
                        placeholder = { Text("Enter your confirm password", color = Color.Black) },
                        leadingIcon = {
                            IconButton(onClick = {
                                isPasswordVisible.value = !isPasswordVisible.value
                            }) {
                                Icon(
                                    imageVector = if (isPasswordVisible.value) Icons.Default.Lock else Icons.Default.Lock,
                                    contentDescription = if (isPasswordVisible.value) "Hide password" else "Show password",
                                    tint = Color.Black
                                )
                            }
                        },
                        visualTransformation = if (isPasswordVisible.value) VisualTransformation.None else PasswordVisualTransformation(),
                        singleLine = true,

                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 20.dp, end = 20.dp)

                    )
                    Spacer(modifier = Modifier.height(30.dp))

                    Button(
                        onClick = {
                            if (
                                name.value.isNotBlank() && email.value.isNotBlank()
                                && password.value.isNotBlank() && confirmpassword.value.isNotBlank() && phone.value.isNotBlank()
                            ) {
                                if (password.value == confirmpassword.value) {
                                    val userData = UserData(


                                        name = name.value,
                                        email = email.value,
                                        password = password.value,
                                        phone = phone.value
                                    )

                                    viewModel.SignUp(
                                        userData
                                    )


                                } else {
                                    Toast.makeText(
                                        context,
                                        "Password and Confirm Password do not match",
                                        Toast.LENGTH_SHORT
                                    ).show()
                                }
                            } else {
                                Toast.makeText(
                                    context,
                                    "Please Fill All Fields",
                                    Toast.LENGTH_SHORT
                                )
                                    .show()
                            }


                        },

                        Modifier
                            .fillMaxWidth()
                            .padding(start = 40.dp, end = 40.dp, bottom = 8.dp),
                        colors = ButtonDefaults.buttonColors(
                            Color(
                                0xFF056208
                            )
                        )

                    ) {
                        Text(text = "Sign Up")
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.align(Alignment.CenterHorizontally)
                    ) {
                        Text("Create account?")
                        TextButton(onClick = {
                            navController.navigate(Routes.LoginScreen)
                        }) {
                            Text("Login", color = Color.Blue)
                        }
                    }

                    LaunchedEffect(signupstate.value.error) {
                        signupstate.value.error?.let {
                            Toast.makeText(context, it, Toast.LENGTH_SHORT).show()
                        }
                    }
                }
            }
        }
    }
}