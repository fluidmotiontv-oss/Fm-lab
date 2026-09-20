package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Diamond
import androidx.compose.material.icons.filled.FolderSpecial
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.JewelSlotEntity
import com.example.ui.theme.*
import com.example.viewmodel.FluidViewModel

@Composable
fun JewelHubScreen(
    viewModel: FluidViewModel,
    modifier: Modifier = Modifier
) {
    val jewelSlots by viewModel.allJewelSlots.collectAsState()
    val harmonyBalance by viewModel.harmonyBalance.collectAsState()
    val shavingsBalance by viewModel.shavingsBalance.collectAsState()
    val scrollState = rememberScrollState()

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(DeepOceanNavy)
            .verticalScroll(scrollState)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Hero Image Banner
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .height(140.dp)
                .testTag("jewel_hero_banner"),
            shape = RoundedCornerShape(16.dp)
        ) {
            Box(modifier = Modifier.fillMaxSize()) {
                Image(
                    painter = painterResource(id = R.drawable.img_hero_banner),
                    contentDescription = "Ocean Sunset Hero Banner",
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = 0.4f))
                        .padding(16.dp),
                    contentAlignment = Alignment.BottomStart
                ) {
                    Column {
                        Text(
                            text = "FLUID MOTION CREATOR LAB",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = OceanCyan,
                            letterSpacing = 1.sp
                        )
                        Text(
                            text = "Jewel Slots & Campground Quests",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = TextPrimaryWhite
                        )
                    }
                }
            }
        }

        // Ledger & Rewards Summary Card
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("harmony_ledger_card"),
            colors = CardDefaults.cardColors(containerColor = CardSurfaceNavy),
            shape = RoundedCornerShape(16.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.SpaceAround,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(imageVector = Icons.Default.AutoAwesome, contentDescription = null, tint = SunsetAmber, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(text = "Harmony Notes", fontSize = 12.sp, color = TextMutedGray)
                    }
                    Text(text = "$harmonyBalance", fontSize = 22.sp, fontWeight = FontWeight.ExtraBold, color = SunsetAmber)
                }

                Divider(
                    modifier = Modifier
                        .height(36.dp)
                        .width(1.dp),
                    color = CardBorderNavy
                )

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(imageVector = Icons.Default.Diamond, contentDescription = null, tint = GlowingEmerald, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(text = "Shavings", fontSize = 12.sp, color = TextMutedGray)
                    }
                    Text(text = "$shavingsBalance", fontSize = 22.sp, fontWeight = FontWeight.ExtraBold, color = GlowingEmerald)
                }
            }
        }

        // Section Title: Jewel Slots Grid
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(imageVector = Icons.Default.FolderSpecial, contentDescription = null, tint = OceanCyan)
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Jewel Slots Containers (6 Slots)",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimaryWhite
                )
            }
        }

        // 6 Jewel Slots Grid
        val slotMap = jewelSlots.associateBy { it.slotIndex }

        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            for (row in 0 until 3) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    for (col in 0 until 2) {
                        val slotIndex = row * 2 + col + 1
                        val itemInSlot = slotMap[slotIndex]

                        JewelSlotCard(
                            slotIndex = slotIndex,
                            item = itemInSlot,
                            onClearClick = { viewModel.clearJewelSlot(slotIndex) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }

        // Reciprocity Model Card
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("reciprocity_model_card"),
            colors = CardDefaults.cardColors(containerColor = CardSurfaceNavy),
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(imageVector = Icons.Default.Share, contentDescription = null, tint = OceanCyan)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Pass The Craft • Reciprocity First",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimaryWhite
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "When you incorporate a collaborator's vector or beat stem, credit is logged automatically and Harmony Notes are shared symmetrically across the Sovereign Network.",
                    fontSize = 12.sp,
                    color = TextMutedGray
                )
            }
        }
    }
}

@Composable
fun JewelSlotCard(
    slotIndex: Int,
    item: JewelSlotEntity?,
    onClearClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .height(110.dp)
            .testTag("jewel_slot_$slotIndex"),
        colors = CardDefaults.cardColors(
            containerColor = if (item != null) CardBorderNavy else CardSurfaceNavy
        ),
        shape = RoundedCornerShape(12.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(10.dp)
        ) {
            if (item != null) {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            color = OceanCyan.copy(alpha = 0.2f),
                            shape = RoundedCornerShape(4.dp)
                        ) {
                            Text(
                                text = "Slot #$slotIndex • ${item.itemType}",
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold,
                                color = OceanCyan,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }

                        IconButton(
                            onClick = onClearClick,
                            modifier = Modifier
                                .size(20.dp)
                                .testTag("clear_slot_$slotIndex")
                        ) {
                            Icon(imageVector = Icons.Default.Clear, contentDescription = "Clear", tint = TextMutedGray)
                        }
                    }

                    Text(
                        text = item.title,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        color = TextPrimaryWhite
                    )

                    Text(
                        text = item.content,
                        fontSize = 10.sp,
                        color = SunsetAmber
                    )
                }
            } else {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Icon(imageVector = Icons.Default.Diamond, contentDescription = null, tint = CardBorderNavy, modifier = Modifier.size(24.dp))
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(text = "Jewel Slot #$slotIndex", fontSize = 11.sp, color = TextMutedGray, fontWeight = FontWeight.Medium)
                    Text(text = "Empty", fontSize = 9.sp, color = CardBorderNavy)
                }
            }
        }
    }
}
