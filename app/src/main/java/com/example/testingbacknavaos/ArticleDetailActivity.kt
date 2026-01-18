package com.example.testingbacknavaos

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.DecayAnimationSpec
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import com.example.testingbacknavaos.ui.theme.TestingbacknavaosTheme
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min

data class Article(
    val title: String,
    val subtitle: String,
    val author: String,
    val date: String,
    val content: String
)

class ArticleDetailActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // Enable edge-to-edge
        WindowCompat.setDecorFitsSystemWindows(window, false)
        
        setContent {
            TestingbacknavaosTheme {
                ArticleDetailScreen(
                    article = Article(
                        title = "The Future of Mobile Development",
                        subtitle = "Exploring new paradigms in cross-platform solutions",
                        author = "Jane Smith",
                        date = "October 26, 2024",
                        content = """
                            Lorem ipsum dolor sit amet, consectetur adipiscing elit. Sed do eiusmod tempor incididunt ut labore et dolore magna aliqua. Ut enim ad minim veniam, quis nostrud exercitation ullamco laboris nisi ut aliquip ex ea commodo consequat.
                            
                            Duis aute irure dolor in reprehenderit in voluptate velit esse cillum dolore eu fugiat nulla pariatur. Excepteur sint occaecat cupidatat non proident, sunt in culpa qui officia deserunt mollit anim id est laborum.
                            
                            Sed ut perspiciatis unde omnis iste natus error sit voluptatem accusantium doloremque laudantium, totam rem aperiam, eaque ipsa quae ab illo inventore veritatis et quasi architecto beatae vitae dicta sunt explicabo.
                            
                            Nemo enim ipsam voluptatem quia voluptas sit aspernatur aut odit aut fugit, sed quia consequuntur magni dolores eos qui ratione voluptatem sequi nesciunt.
                            
                            Neque porro quisquam est, qui dolorem ipsum quia dolor sit amet, consectetur, adipisci velit, sed quia non numquam eius modi tempora incidunt ut labore et dolore magnam aliquam quaerat voluptatem.
                            
                            Ut enim ad minima veniam, quis nostrum exercitationem ullam corporis suscipit laboriosam, nisi ut aliquid ex ea commodi consequatur? Quis autem vel eum iure reprehenderit qui in ea voluptate velit esse quam nihil molestiae consequatur.
                            
                            At vero eos et accusamus et iusto odio dignissimos ducimus qui blanditiis praesentium voluptatum deleniti atque corrupti quos dolores et quas molestias excepturi sint occaecati cupiditate non provident.
                            
                            Similique sunt in culpa qui officia deserunt mollitia animi, id est laborum et dolorum fuga. Et harum quidem rerum facilis est et expedita distinctio.
                        """.trimIndent()
                    ),
                    onBackPressed = { finish() }
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ArticleDetailScreen(
    article: Article,
    onBackPressed: () -> Unit
) {
    val scrollState = rememberScrollState()
    val density = LocalDensity.current
    val scope = rememberCoroutineScope()
    
    // Button animation states
    val backButtonOffset = remember { Animatable(0f) }
    var lastScrollOffset by remember { mutableStateOf(0f) }
    
    // Get real status bar height
    val statusBarHeight = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    
    // Constants
    val backButtonSize = 44.dp
    val snapThreshold = 0.4f
    val dampingFactor = 0.3f // Further reduced for more responsive movement
    
    // Calculate max hide offset using real status bar height
    val maxHideOffset = with(density) {
        -(backButtonSize.toPx() + statusBarHeight.toPx() + 20.dp.toPx()) // Real status bar + small margin
    }
    
    // Handle scroll changes smoothly
    LaunchedEffect(scrollState.value) {
        val currentScrollY = scrollState.value.toFloat()
        val scrollDelta = currentScrollY - lastScrollOffset
        
        if (currentScrollY <= 0) {
            // At top, show button
            if (backButtonOffset.value < 0f) {
                backButtonOffset.snapTo(0f)
            }
        } else {
            // Calculate new offset - button moves exactly as much as content scrolls
            val newOffset = if (scrollDelta > 0) {
                // Scrolling down - hide button (1:1 sync with scroll)
                max(maxHideOffset, backButtonOffset.value - scrollDelta)
            } else {
                // Scrolling up - show button (1:1 sync with scroll)
                min(0f, backButtonOffset.value - scrollDelta)
            }
            
            // Apply the offset directly without animation for perfect sync
            backButtonOffset.snapTo(newOffset)
        }
        
        lastScrollOffset = currentScrollY
    }
    
    // Handle scroll end for snap behavior  
    LaunchedEffect(scrollState.isScrollInProgress) {
        if (!scrollState.isScrollInProgress) {
            // No delay - animate immediately when scroll stops
            
            // Only snap if not at the top
            if (scrollState.value > 0) {
                // Calculate how much of the button is visible above the status bar
                val buttonTopPosition = with(density) { statusBarHeight.toPx() + 10.dp.toPx() } + backButtonOffset.value
                val statusBarBottom = with(density) { statusBarHeight.toPx() }
                
                val visiblePortionAboveStatusBar = if (buttonTopPosition < statusBarBottom) {
                    // Button is partially or fully hidden behind status bar
                    val hiddenPortion = statusBarBottom - buttonTopPosition
                    val visiblePortion = with(density) { backButtonSize.toPx() } - hiddenPortion
                    maxOf(0f, visiblePortion)
                } else {
                    // Button is fully visible below status bar
                    with(density) { backButtonSize.toPx() }
                }
                
                val visibilityRatio = (visiblePortionAboveStatusBar / with(density) { backButtonSize.toPx() }).coerceIn(0f, 1f)
                
                val targetOffset = if (visibilityRatio > snapThreshold) {
                    0f // More than 40% visible above status bar, snap to fully visible
                } else {
                    maxHideOffset // Less than 40% visible above status bar, snap to hidden
                }
                
                // Only animate if there's a meaningful difference
                if (abs(backButtonOffset.value - targetOffset) > 10f) {
                    backButtonOffset.animateTo(
                        targetOffset,
                        spring(
                            stiffness = Spring.StiffnessMedium,
                            dampingRatio = Spring.DampingRatioNoBouncy
                        )
                    )
                }
            }
        }
    }
    
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Main content
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scrollState)
                .padding(horizontal = 20.dp)
                .padding(top = statusBarHeight + backButtonSize + 10.dp, bottom = 100.dp)
        ) {
            // Article Title
            Text(
                text = article.title,
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground,
                lineHeight = 32.sp,
                modifier = Modifier.padding(bottom = 16.dp)
            )
            
            // Article Subtitle
            Text(
                text = article.subtitle,
                fontSize = 18.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                lineHeight = 22.sp,
                modifier = Modifier.padding(bottom = 16.dp)
            )
            
            // Author and Date
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 24.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "By ${article.author}",
                    fontSize = 14.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                
                Text(
                    text = article.date,
                    fontSize = 14.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            
            // Divider
            HorizontalDivider(
                modifier = Modifier.padding(bottom = 24.dp),
                color = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)
            )
            
            // Article Content
            Text(
                text = article.content,
                fontSize = 16.sp,
                color = MaterialTheme.colorScheme.onBackground,
                lineHeight = 22.sp
            )
        }
        
        // Status bar background
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(statusBarHeight)
                .background(MaterialTheme.colorScheme.background)
                .align(Alignment.TopCenter)
        )
        
        // Floating back button
        FloatingActionButton(
            onClick = onBackPressed,
            modifier = Modifier
                .size(backButtonSize)
                .offset(x = 20.dp, y = (statusBarHeight + 10.dp + with(density) { backButtonOffset.value.toDp() }))
                .border(
                    width = 1.dp,
                    color = Color.LightGray,
                    shape = CircleShape
                ),
            containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.9f),
            contentColor = MaterialTheme.colorScheme.onSurface,
            elevation = FloatingActionButtonDefaults.elevation(
                defaultElevation = 0.dp,
                pressedElevation = 0.dp,
                focusedElevation = 0.dp,
                hoveredElevation = 0.dp
            ),
            shape = CircleShape
        ) {
            Icon(
                imageVector = Icons.Default.ArrowBack,
                contentDescription = "Go back",
                modifier = Modifier.size(24.dp)
            )
        }
    }
}