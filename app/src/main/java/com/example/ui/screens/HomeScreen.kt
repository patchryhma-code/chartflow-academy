package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.AppSection
import com.example.ui.components.AccentPill
import com.example.ui.components.DisclaimerFooter
import com.example.ui.components.FinancialCard
import com.example.ui.theme.Emerald400
import com.example.ui.theme.Emerald500
import com.example.ui.theme.MonoMetricStyle
import com.example.ui.theme.MonoValueStyle
import com.example.ui.theme.Sky400
import com.example.ui.theme.Slate300
import com.example.ui.theme.Slate400
import com.example.ui.theme.Slate50
import com.example.ui.theme.Slate700
import com.example.ui.theme.Slate800
import com.example.ui.theme.Slate900
import com.example.ui.theme.Slate950
import com.example.viewmodel.AcademyUiState

@Composable
fun HomeScreen(
    uiState: AcademyUiState,
    onNavigate: (AppSection) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 720.dp)
                .padding(horizontal = 16.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Hero welcome banner with Nairobi skyline artwork
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                color = Slate800,
                border = BorderStroke(1.dp, Slate700)
            ) {
                Box(modifier = Modifier.fillMaxWidth()) {
                    Image(
                        painter = painterResource(id = R.drawable.img_hero_nse),
                        contentDescription = "Nairobi skyline with market trend chart lines",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .matchParentSize()
                            .clip(RoundedCornerShape(22.dp))
                    )
                    Box(
                        modifier = Modifier
                            .matchParentSize()
                            .background(
                                Brush.horizontalGradient(
                                    colors = listOf(
                                        Slate950.copy(alpha = 0.94f),
                                        Slate900.copy(alpha = 0.84f),
                                        Slate900.copy(alpha = 0.48f)
                                    )
                                )
                            )
                    )
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp)
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            AccentPill(
                                text = "100% Free • No Login",
                                accentColor = Emerald400,
                                containerColor = Emerald500.copy(alpha = 0.16f)
                            )
                            AccentPill(
                                text = "NSE Kenya",
                                accentColor = Sky400,
                                containerColor = Sky400.copy(alpha = 0.15f)
                            )
                        }
                        Spacer(modifier = Modifier.height(14.dp))
                        Text(
                            text = "Master Kenyan\nStocks with Clarity",
                            style = MaterialTheme.typography.displaySmall.copy(
                                color = Slate50,
                                fontWeight = FontWeight.Bold
                            )
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = "Learn how the Nairobi Securities Exchange works from scratch — CDS accounts, orders, dividends, fees & break-even math. Saved locally on your phone.",
                            style = MaterialTheme.typography.bodyMedium.copy(color = Slate300)
                        )
                        Spacer(modifier = Modifier.height(18.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Button(
                                onClick = { onNavigate(AppSection.LESSONS) },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = Emerald500,
                                    contentColor = Slate950
                                ),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("home_cta_lessons")
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.PlayCircle,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "Start Lessons",
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                    maxLines = 1
                                )
                            }
                            OutlinedButton(
                                onClick = { onNavigate(AppSection.BASICS) },
                                border = BorderStroke(1.dp, Slate300.copy(alpha = 0.5f)),
                                colors = ButtonDefaults.outlinedButtonColors(
                                    containerColor = Slate900.copy(alpha = 0.65f),
                                    contentColor = Slate50
                                ),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("home_cta_basics")
                            ) {
                                Text(
                                    text = "New? Basics",
                                    style = MaterialTheme.typography.labelLarge,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }
            }

            // Quick Stats Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                StatCard(
                    title = "Completed",
                    value = "${uiState.completedCount}/${uiState.totalLessonsCount}",
                    caption = "Lessons saved",
                    icon = Icons.Filled.CheckCircle,
                    accentColor = Emerald400,
                    modifier = Modifier.weight(1f)
                )
                StatCard(
                    title = "Pricing",
                    value = "FREE",
                    caption = "Forever open",
                    icon = Icons.Filled.Verified,
                    accentColor = Sky400,
                    modifier = Modifier.weight(1f)
                )
                StatCard(
                    title = "Market",
                    value = "NSE",
                    caption = "Kenya • KES",
                    icon = Icons.Filled.Public,
                    accentColor = Emerald400,
                    modifier = Modifier.weight(1f)
                )
            }

            // Overall Progress Bar Card
            FinancialCard(borderColor = Slate700) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Your Learning Progress",
                        style = MaterialTheme.typography.titleMedium.copy(color = Slate50)
                    )
                    Text(
                        text = "${(uiState.completionFraction * 100).toInt()}%",
                        style = MonoValueStyle.copy(
                            color = Emerald400,
                            fontWeight = FontWeight.Bold
                        )
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))
                LinearProgressIndicator(
                    progress = { uiState.completionFraction },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(10.dp)
                        .clip(RoundedCornerShape(50)),
                    color = Emerald500,
                    trackColor = Slate700,
                    strokeCap = StrokeCap.Round
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = if (uiState.completedCount == 0) {
                        "Tap any video lesson and pass its quick pop-up quiz to earn your first green checkmark."
                    } else {
                        "Great momentum — ${uiState.completedCount} of ${uiState.totalLessonsCount} lessons completed locally."
                    },
                    style = MaterialTheme.typography.bodySmall.copy(color = Slate400)
                )
            }

            // Explore Modules CTA Cards
            Text(
                text = "Explore Academy Modules",
                style = MaterialTheme.typography.titleLarge.copy(color = Slate50),
                modifier = Modifier.padding(top = 4.dp)
            )

            ActionFeatureCard(
                title = "Beginner Basics",
                subtitle = "Plain-English cards: Trading, NSE, Stocks vs. Shares & Dividends",
                badge = "${uiState.basics.size} Cards",
                icon = Icons.Filled.School,
                accentColor = Sky400,
                onClick = { onNavigate(AppSection.BASICS) },
                testTag = "home_card_basics"
            )

            ActionFeatureCard(
                title = "Interactive Video Lessons",
                subtitle = "Embedded YouTube player with auto-pausing pop-up quizzes",
                badge = "${uiState.totalLessonsCount} Lessons",
                icon = Icons.Filled.PlayCircle,
                accentColor = Emerald400,
                onClick = { onNavigate(AppSection.LESSONS) },
                testTag = "home_card_lessons"
            )

            ActionFeatureCard(
                title = "Profit, Loss & Fee Calculator",
                subtitle = "Calculate KES net profit, ~4.20% round-trip levies, ROI & break-even",
                badge = "KES Live Math",
                icon = Icons.Filled.Calculate,
                accentColor = Emerald400,
                onClick = { onNavigate(AppSection.CALCULATOR) },
                testTag = "home_card_calculator"
            )

            ActionFeatureCard(
                title = "NSE Glossary / Cheat Sheet",
                subtitle = "Instant search across ${uiState.glossaryTerms.size} beginner stock market terms & examples",
                badge = "${uiState.glossaryTerms.size} Terms",
                icon = Icons.AutoMirrored.Outlined.MenuBook,
                accentColor = Sky400,
                onClick = { onNavigate(AppSection.GLOSSARY) },
                testTag = "home_card_glossary"
            )

            Spacer(modifier = Modifier.height(4.dp))
            DisclaimerFooter()
            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}

@Composable
private fun StatCard(
    title: String,
    value: String,
    caption: String,
    icon: ImageVector,
    accentColor: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        color = Slate800,
        border = BorderStroke(1.dp, Slate700)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = accentColor,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = value,
                style = MonoMetricStyle.copy(color = Slate50),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.labelMedium.copy(
                    color = accentColor,
                    fontWeight = FontWeight.SemiBold
                ),
                maxLines = 1
            )
            Text(
                text = caption,
                style = MaterialTheme.typography.labelSmall.copy(color = Slate400),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun ActionFeatureCard(
    title: String,
    subtitle: String,
    badge: String,
    icon: ImageVector,
    accentColor: Color,
    onClick: () -> Unit,
    testTag: String
) {
    FinancialCard(
        onClick = onClick,
        borderColor = Slate700,
        modifier = Modifier
            .fillMaxWidth()
            .testTag(testTag)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(accentColor.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = accentColor,
                    modifier = Modifier.size(26.dp)
                )
            }
            Spacer(modifier = Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleMedium.copy(color = Slate50),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    AccentPill(
                        text = badge,
                        accentColor = accentColor,
                        containerColor = accentColor.copy(alpha = 0.12f)
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall.copy(color = Slate400),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                contentDescription = "Open $title",
                tint = Slate400,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}
