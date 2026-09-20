package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.*
import com.example.viewmodel.FluidViewModel

@Composable
fun BeatStudioScreen(
    viewModel: FluidViewModel,
    modifier: Modifier = Modifier
) {
    val beatState by viewModel.beatState.collectAsState()
    var beatTitleInput by remember { mutableStateOf("Sunset Wave Loop") }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(DeepOceanNavy)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Beat Studio Header Banner
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("beat_studio_header_card"),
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
                                imageVector = Icons.Default.MusicNote,
                                contentDescription = null,
                                tint = OceanCyan
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "SOVEREIGN BEAT STUDIO",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = TextPrimaryWhite,
                                letterSpacing = 1.sp
                            )
                        }
                        Surface(
                            color = OceanCyan.copy(alpha = 0.2f),
                            shape = RoundedCornerShape(20.dp)
                        ) {
                            Text(
                                text = "DAWN 2.0 AUDIO",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = OceanCyan,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // BPM & Genre Bracket Selectors
                    Text(
                        text = "Vibe & BPM Brackets",
                        fontSize = 11.sp,
                        color = TextMutedGray,
                        fontWeight = FontWeight.Medium
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf(
                            "Dub / Reggae" to "75-85 BPM",
                            "Trip-Hop / Chill" to "85-100 BPM",
                            "Funky House" to "120-125 BPM"
                        ).forEach { (genre, bpmRange) ->
                            val isSelected = beatState.genreStyle == genre
                            FilterChip(
                                selected = isSelected,
                                onClick = { viewModel.setGenreStyle(genre) },
                                label = {
                                    Column {
                                        Text(text = genre, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                        Text(text = bpmRange, fontSize = 9.sp, color = if (isSelected) Color.Black else TextMutedGray)
                                    }
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = OceanCyan,
                                    selectedLabelColor = Color.Black,
                                    containerColor = CardBorderNavy,
                                    labelColor = TextPrimaryWhite
                                ),
                                modifier = Modifier.testTag("bpm_chip_$genre")
                            )
                        }
                    }
                }
            }
        }

        // Playback Control & BPM Slider Bar
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("beat_controls_card"),
                colors = CardDefaults.cardColors(containerColor = CardSurfaceNavy),
                shape = RoundedCornerShape(16.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    IconButton(
                        onClick = { viewModel.toggleSequencerPlay() },
                        modifier = Modifier
                            .size(52.dp)
                            .background(if (beatState.isPlaying) SunsetAmber else OceanCyan, CircleShape)
                            .testTag("toggle_play_button")
                    ) {
                        Icon(
                            imageVector = if (beatState.isPlaying) Icons.Default.Stop else Icons.Default.PlayArrow,
                            contentDescription = "Play/Stop",
                            tint = Color.Black,
                            modifier = Modifier.size(28.dp)
                        )
                    }

                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            text = "Tempo: ${beatState.bpm} BPM",
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            color = TextPrimaryWhite
                        )
                        Slider(
                            value = beatState.bpm.toFloat(),
                            onValueChange = { viewModel.setBpm(it.toInt()) },
                            valueRange = 60f..140f,
                            colors = SliderDefaults.colors(
                                thumbColor = OceanCyan,
                                activeTrackColor = OceanCyan,
                                inactiveTrackColor = CardBorderNavy
                            ),
                            modifier = Modifier
                                .padding(horizontal = 12.dp)
                                .testTag("bpm_slider")
                        )
                    }
                }
            }
        }

        // 16-Step Sequencer Matrix Card
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("beat_matrix_card"),
                colors = CardDefaults.cardColors(containerColor = CardSurfaceNavy),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(imageVector = Icons.Default.GraphicEq, contentDescription = null, tint = SunsetAmber)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "16-Step Matrix Sequencer",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = TextPrimaryWhite
                            )
                        }

                        // Playhead step indicator
                        Text(
                            text = "Step: ${beatState.currentStep + 1}/16",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = SunsetAmber
                        )
                    }

                    val trackNames = listOf("Kick", "Snare", "Hi-Hat", "Synth Wave")
                    val trackColors = listOf(NeonCoral, OceanCyan, SunsetAmber, GlowingEmerald)

                    trackNames.forEachIndexed { trackIdx, trackName ->
                        Column {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = trackName,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = trackColors[trackIdx]
                                )
                                TextButton(
                                    onClick = { viewModel.triggerTrackSound(trackIdx) },
                                    contentPadding = PaddingValues(0.dp)
                                ) {
                                    Text("Preview", fontSize = 10.sp, color = TextMutedGray)
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                for (stepIdx in 0 until 16) {
                                    val isStepActive = beatState.tracks[trackIdx][stepIdx]
                                    val isCurrentStep = beatState.currentStep == stepIdx && beatState.isPlaying

                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .aspectRatio(1f)
                                            .clip(RoundedCornerShape(4.dp))
                                            .background(
                                                when {
                                                    isCurrentStep -> Color.White
                                                    isStepActive -> trackColors[trackIdx]
                                                    else -> CardBorderNavy
                                                }
                                            )
                                            .border(
                                                width = if (isCurrentStep) 2.dp else 0.dp,
                                                color = if (isCurrentStep) SunsetAmber else Color.Transparent,
                                                shape = RoundedCornerShape(4.dp)
                                            )
                                            .clickable {
                                                viewModel.toggleBeatStep(trackIdx, stepIdx)
                                            }
                                            .testTag("step_${trackIdx}_$stepIdx")
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    // Drop Beat into Jewel Slot Action
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedTextField(
                            value = beatTitleInput,
                            onValueChange = { beatTitleInput = it },
                            placeholder = { Text("Beat Name...", color = TextMutedGray) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("beat_title_input"),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = OceanCyan,
                                unfocusedBorderColor = CardBorderNavy,
                                focusedTextColor = TextPrimaryWhite,
                                unfocusedTextColor = TextPrimaryWhite
                            )
                        )

                        Button(
                            onClick = {
                                viewModel.saveCurrentBeat(beatTitleInput)
                                viewModel.dropItemToJewelSlot(
                                    slotIndex = (1..6).random(),
                                    title = beatTitleInput,
                                    itemType = "Beat Stem",
                                    content = "${beatState.genreStyle} @ ${beatState.bpm} BPM"
                                )
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = OceanCyan, contentColor = Color.Black),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.testTag("save_beat_button")
                        ) {
                            Icon(imageVector = Icons.Default.Save, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(text = "Drop Beat (+75 Notes)", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}
