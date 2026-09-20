package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Pin
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.CipherEntity
import com.example.ui.theme.*
import com.example.util.EnigmaEngine
import com.example.viewmodel.FluidViewModel

@Composable
fun EnigmaScreen(
    viewModel: FluidViewModel,
    modifier: Modifier = Modifier
) {
    val enigmaInput by viewModel.enigmaInput.collectAsState()
    val enigmaOutput by viewModel.enigmaOutput.collectAsState()
    val enigmaSettings by viewModel.enigmaSettings.collectAsState()
    val ciphers by viewModel.allCiphers.collectAsState()
    val questResult by viewModel.questResult.collectAsState()

    var questCodeText by remember { mutableStateOf("") }
    var cipherTitleText by remember { mutableStateOf("") }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(DeepOceanNavy)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Enigma Workbench Header
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("enigma_header_card"),
                colors = CardDefaults.cardColors(containerColor = CardSurfaceNavy),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Lock,
                                contentDescription = null,
                                tint = SunsetAmber
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "ENIGMA CIPHER ENGINE",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = TextPrimaryWhite,
                                letterSpacing = 1.sp
                            )
                        }
                        Surface(
                            color = SunsetAmber.copy(alpha = 0.2f),
                            shape = RoundedCornerShape(20.dp)
                        ) {
                            Text(
                                text = enigmaSettings.cipherMode,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = SunsetAmber,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Cipher Mode Selector
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf("Rotor Cipher", "Ocean Wave", "Stego Vector").forEach { mode ->
                            FilterChip(
                                selected = enigmaSettings.cipherMode == mode,
                                onClick = { viewModel.setCipherMode(mode) },
                                label = { Text(text = mode, fontSize = 11.sp, fontWeight = FontWeight.Bold) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = OceanCyan,
                                    selectedLabelColor = Color.Black,
                                    containerColor = CardBorderNavy,
                                    labelColor = TextPrimaryWhite
                                ),
                                modifier = Modifier.testTag("cipher_mode_$mode")
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Rotor Sliders
                    Text(
                        text = "Rotor Position Controls (Ocean • Sun • Drift)",
                        fontSize = 11.sp,
                        color = TextMutedGray,
                        fontWeight = FontWeight.Medium
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RotorSelector("R1", enigmaSettings.rotor1Pos) { newR1 ->
                            viewModel.updateRotor(newR1, enigmaSettings.rotor2Pos, enigmaSettings.rotor3Pos)
                        }
                        RotorSelector("R2", enigmaSettings.rotor2Pos) { newR2 ->
                            viewModel.updateRotor(enigmaSettings.rotor1Pos, newR2, enigmaSettings.rotor3Pos)
                        }
                        RotorSelector("R3", enigmaSettings.rotor3Pos) { newR3 ->
                            viewModel.updateRotor(enigmaSettings.rotor1Pos, enigmaSettings.rotor2Pos, newR3)
                        }
                    }
                }
            }
        }

        // Encryption Input / Output Card
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("enigma_input_card"),
                colors = CardDefaults.cardColors(containerColor = CardSurfaceNavy),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "Enter Plaintext Message",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = OceanCyan
                    )

                    OutlinedTextField(
                        value = enigmaInput,
                        onValueChange = { viewModel.updateEnigmaInput(it) },
                        placeholder = { Text("e.g. Meet at Sunset Pier for wave session", color = TextMutedGray) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("enigma_input_field"),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = OceanCyan,
                            unfocusedBorderColor = CardBorderNavy,
                            focusedTextColor = TextPrimaryWhite,
                            unfocusedTextColor = TextPrimaryWhite
                        )
                    )

                    Text(
                        text = "Encrypted Output Key",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = SunsetAmber
                    )

                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, CardBorderNavy, RoundedCornerShape(8.dp)),
                        color = DeepOceanNavy,
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            text = if (enigmaOutput.isBlank()) "Encrypted result will appear here..." else enigmaOutput,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (enigmaOutput.isBlank()) TextMutedGray else SunsetAmber,
                            modifier = Modifier.padding(12.dp)
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedTextField(
                            value = cipherTitleText,
                            onValueChange = { cipherTitleText = it },
                            placeholder = { Text("Cipher Label...", color = TextMutedGray, fontSize = 12.sp) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("cipher_label_input"),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = OceanCyan,
                                unfocusedBorderColor = CardBorderNavy,
                                focusedTextColor = TextPrimaryWhite,
                                unfocusedTextColor = TextPrimaryWhite
                            )
                        )

                        Button(
                            onClick = {
                                viewModel.saveCurrentCipher(cipherTitleText)
                                cipherTitleText = ""
                            },
                            enabled = enigmaInput.isNotBlank(),
                            colors = ButtonDefaults.buttonColors(containerColor = OceanCyan, contentColor = Color.Black),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.testTag("save_cipher_button")
                        ) {
                            Icon(imageVector = Icons.Default.Save, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(text = "Save", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        // Beach & Campground Quest Solver Card
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("beach_quest_card"),
                colors = CardDefaults.cardColors(containerColor = CardSurfaceNavy),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(imageVector = Icons.Default.Key, contentDescription = null, tint = GlowingEmerald)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Campground Quest Decipher Tool",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimaryWhite
                        )
                    }

                    Text(
                        text = "Enter codes found on beach bricks (Try: CAMP_01, SURF_02, VOID_03):",
                        fontSize = 12.sp,
                        color = TextMutedGray
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = questCodeText,
                            onValueChange = { questCodeText = it },
                            placeholder = { Text("Code...", color = TextMutedGray) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("quest_code_input"),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = GlowingEmerald,
                                unfocusedBorderColor = CardBorderNavy,
                                focusedTextColor = TextPrimaryWhite,
                                unfocusedTextColor = TextPrimaryWhite
                            )
                        )

                        Button(
                            onClick = { viewModel.solveBeachQuest(questCodeText) },
                            colors = ButtonDefaults.buttonColors(containerColor = GlowingEmerald, contentColor = Color.White),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.testTag("solve_quest_button")
                        ) {
                            Text(text = "Decipher", fontWeight = FontWeight.Bold)
                        }
                    }

                    questResult?.let { resultMessage ->
                        Surface(
                            color = GlowingEmerald.copy(alpha = 0.15f),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = resultMessage,
                                fontSize = 12.sp,
                                color = GlowingEmerald,
                                fontWeight = FontWeight.Medium,
                                modifier = Modifier.padding(10.dp)
                            )
                        }
                    }
                }
            }
        }

        // Saved Ciphers Section
        item {
            Text(
                text = "Saved Sovereign Ciphers",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = TextPrimaryWhite,
                modifier = Modifier.padding(vertical = 4.dp)
            )
        }

        if (ciphers.isEmpty()) {
            item {
                Surface(
                    color = CardBorderNavy.copy(alpha = 0.4f),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "No saved ciphers yet. Encrypt a message above and tap 'Save'.",
                        fontSize = 12.sp,
                        color = TextMutedGray,
                        modifier = Modifier.padding(16.dp)
                    )
                }
            }
        } else {
            items(ciphers, key = { it.id }) { cipherItem ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("cipher_item_${cipherItem.id}"),
                    colors = CardDefaults.cardColors(containerColor = CardSurfaceNavy),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(text = cipherItem.title, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = TextPrimaryWhite)
                            Text(text = "Type: ${cipherItem.cipherType}", fontSize = 11.sp, color = OceanCyan)
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(text = "Key: ${cipherItem.cipherText}", fontSize = 12.sp, color = SunsetAmber, fontWeight = FontWeight.Medium)
                        }
                        IconButton(
                            onClick = { viewModel.deleteCipher(cipherItem) },
                            modifier = Modifier.testTag("delete_cipher_${cipherItem.id}")
                        ) {
                            Icon(imageVector = Icons.Default.Delete, contentDescription = "Delete", tint = TextMutedGray)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun RotorSelector(label: String, value: Int, onValueChange: (Int) -> Unit) {
    Surface(
        color = CardBorderNavy,
        shape = RoundedCornerShape(8.dp),
        modifier = Modifier.width(80.dp)
    ) {
        Column(
            modifier = Modifier.padding(6.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(text = label, fontSize = 10.sp, color = TextMutedGray, fontWeight = FontWeight.Bold)
            Text(text = "$value", fontSize = 16.sp, color = OceanCyan, fontWeight = FontWeight.ExtraBold)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                TextButton(
                    onClick = { onValueChange(if (value > 1) value - 1 else 26) },
                    contentPadding = PaddingValues(0.dp),
                    modifier = Modifier.size(24.dp)
                ) {
                    Text("-", color = TextPrimaryWhite, fontWeight = FontWeight.Bold)
                }
                TextButton(
                    onClick = { onValueChange(if (value < 26) value + 1 else 1) },
                    contentPadding = PaddingValues(0.dp),
                    modifier = Modifier.size(24.dp)
                ) {
                    Text("+", color = TextPrimaryWhite, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
