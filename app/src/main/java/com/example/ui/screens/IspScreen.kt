package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.HowToVote
import androidx.compose.material.icons.filled.NetworkCheck
import androidx.compose.material.icons.filled.PieChart
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.ThumbUp
import androidx.compose.material.icons.filled.Wifi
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
import com.example.data.BroadcastVoteEntity
import com.example.ui.theme.*
import com.example.viewmodel.FluidViewModel

@Composable
fun IspScreen(
    viewModel: FluidViewModel,
    modifier: Modifier = Modifier
) {
    val votes by viewModel.allVotes.collectAsState()
    val harmonyBalance by viewModel.harmonyBalance.collectAsState()
    val shavingsBalance by viewModel.shavingsBalance.collectAsState()

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(DeepOceanNavy)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // ISP Network Status Banner
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("isp_network_card"),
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
                                imageVector = Icons.Default.Wifi,
                                contentDescription = null,
                                tint = GlowingEmerald
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "SOVEREIGN ISP NETWORK",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = TextPrimaryWhite,
                                letterSpacing = 1.sp
                            )
                        }
                        Surface(
                            color = GlowingEmerald.copy(alpha = 0.2f),
                            shape = RoundedCornerShape(20.dp)
                        ) {
                            Text(
                                text = "ONLINE • 124 NODES",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = GlowingEmerald,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceAround
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(text = "Bandwidth", fontSize = 11.sp, color = TextMutedGray)
                            Text(text = "980 Mbps", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = OceanCyan)
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(text = "Latency", fontSize = 11.sp, color = TextMutedGray)
                            Text(text = "12 ms", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = GlowingEmerald)
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(text = "Harmony Notes", fontSize = 11.sp, color = TextMutedGray)
                            Text(text = "$harmonyBalance", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = SunsetAmber)
                        }
                    }
                }
            }
        }

        // 90 / 9 / 1 Sovereign Split Rule Card
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("sovereign_split_card"),
                colors = CardDefaults.cardColors(containerColor = CardSurfaceNavy),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.PieChart,
                            contentDescription = null,
                            tint = OceanCyan
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "90 / 9 / 1 Sovereign Split Model",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimaryWhite
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Split Progress visual bar
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(12.dp)
                            .clip(RoundedCornerShape(6.dp))
                    ) {
                        Box(
                            modifier = Modifier
                                .weight(0.90f)
                                .fillMaxHeight()
                                .background(OceanCyan)
                        )
                        Box(
                            modifier = Modifier
                                .weight(0.09f)
                                .fillMaxHeight()
                                .background(SunsetAmber)
                        )
                        Box(
                            modifier = Modifier
                                .weight(0.01f)
                                .fillMaxHeight()
                                .background(GlowingEmerald)
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(modifier = Modifier.size(8.dp).background(OceanCyan, RoundedCornerShape(2.dp)))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(text = "90% Creator Direct", fontSize = 11.sp, color = TextPrimaryWhite)
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(modifier = Modifier.size(8.dp).background(SunsetAmber, RoundedCornerShape(2.dp)))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(text = "9% Travel & Gear Fund", fontSize = 11.sp, color = TextPrimaryWhite)
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(modifier = Modifier.size(8.dp).background(GlowingEmerald, RoundedCornerShape(2.dp)))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(text = "1% Void", fontSize = 11.sp, color = TextPrimaryWhite)
                        }
                    }
                }
            }
        }

        // Section Title: Void Voting Consensus
        item {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(vertical = 4.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.HowToVote,
                    contentDescription = null,
                    tint = SunsetAmber
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Void Consensus & AR Overlays",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimaryWhite
                )
            }
        }

        // Void Voting Feed Items
        items(votes, key = { it.id }) { voteItem ->
            VoteCard(
                vote = voteItem,
                onVoteClick = { viewModel.toggleVote(voteItem) }
            )
        }
    }
}

@Composable
fun VoteCard(
    vote: BroadcastVoteEntity,
    onVoteClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("vote_card_${vote.id}"),
        colors = CardDefaults.cardColors(containerColor = CardSurfaceNavy),
        shape = RoundedCornerShape(12.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Surface(
                    color = CardBorderNavy,
                    shape = RoundedCornerShape(6.dp)
                ) {
                    Text(
                        text = vote.category,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = OceanCyan,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = vote.title,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = TextPrimaryWhite
                )
                Text(
                    text = vote.description,
                    fontSize = 12.sp,
                    color = TextMutedGray
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Button(
                onClick = onVoteClick,
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (vote.userVoted) SunsetAmber else CardBorderNavy,
                    contentColor = if (vote.userVoted) Color.Black else TextPrimaryWhite
                ),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.testTag("vote_button_${vote.id}")
            ) {
                Icon(
                    imageVector = Icons.Default.ThumbUp,
                    contentDescription = null,
                    modifier = Modifier.size(14.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "${vote.voteCount}",
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp
                )
            }
        }
    }
}
