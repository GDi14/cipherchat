package com.example.ui

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.CallEnd
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.Videocam
import androidx.compose.material3.SmallFloatingActionButton
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.animateScrollBy
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.scrollBy
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.isImeVisible
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Undo
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DoneAll
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.CallEnd
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.ListItem
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.ui.theme.ExpressiveMotion
import com.example.ui.theme.ExpressiveBottomSurfaceShape
import com.example.ui.theme.ExpressiveTopSurfaceShape
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.composed
import androidx.compose.ui.platform.LocalContext
import androidx.paging.compose.collectAsLazyPagingItems
import androidx.paging.compose.itemKey
import androidx.paging.compose.itemContentType
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.unit.IntOffset
import kotlin.math.roundToInt
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.core.content.ContextCompat
import coil.compose.AsyncImage
import com.example.data.local.MessageEntity
import com.example.repository.FriendRepository
import com.example.crypto.MessagePayloadCodec
import com.example.ui.components.ExpressiveAvatar
import com.example.ui.components.ExpressiveReceiptIcon
import com.example.ui.components.ExpressiveContainedLoadingIndicator
import com.example.ui.components.ExpressiveWaveform
import com.example.ui.components.VoiceRecorderBar
import com.example.ui.components.voiceglow.VoiceBeamColorVariant
import com.example.ui.viewer.FullscreenMediaViewerDialog
import com.example.ui.theme.PillShape
import com.example.ui.theme.ExpressiveIncomingBubbleShape
import com.example.ui.theme.ExpressiveOutgoingBubbleShape
import com.example.ui.theme.LocalExpressiveMotionEnabled
import com.vanniktech.blurhash.BlurHash
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.launch
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.withTimeoutOrNull
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.abs

private fun getM3ExpressiveBubbleShape(
    isOutgoing: Boolean,
    isGroupFirst: Boolean,
    isGroupLast: Boolean
): RoundedCornerShape {
    val mainRadius = 19.dp
    val groupedRadius = 4.dp

    if (isGroupFirst && isGroupLast) {
        return RoundedCornerShape(mainRadius)
    }
    return if (isOutgoing) {
        when {
            isGroupFirst -> RoundedCornerShape(topStart = mainRadius, topEnd = mainRadius, bottomEnd = groupedRadius, bottomStart = mainRadius)
            isGroupLast -> RoundedCornerShape(topStart = mainRadius, topEnd = groupedRadius, bottomEnd = mainRadius, bottomStart = mainRadius)
            else -> RoundedCornerShape(topStart = mainRadius, topEnd = groupedRadius, bottomEnd = groupedRadius, bottomStart = mainRadius)
        }
    } else {
        when {
            isGroupFirst -> RoundedCornerShape(topStart = mainRadius, topEnd = mainRadius, bottomEnd = mainRadius, bottomStart = groupedRadius)
            isGroupLast -> RoundedCornerShape(topStart = groupedRadius, topEnd = mainRadius, bottomEnd = mainRadius, bottomStart = mainRadius)
            else -> RoundedCornerShape(topStart = groupedRadius, topEnd = mainRadius, bottomEnd = mainRadius, bottomStart = groupedRadius)
        }
    }
}

private suspend fun LazyListState.animateScrollToItemEased(
    targetIndex: Int = 0,
    animationSpec: FiniteAnimationSpec<Float> = tween(
        durationMillis = 400,
        easing = ExpressiveMotion.EmphasizedEasing
    )
) {
    if (layoutInfo.visibleItemsInfo.isEmpty()) return
    val firstVisible = firstVisibleItemIndex
    if (firstVisible == targetIndex && firstVisibleItemScrollOffset == 0) return

    val visibleItems = layoutInfo.visibleItemsInfo
    val targetItem = visibleItems.firstOrNull { it.index == targetIndex }

    if (targetItem != null) {
        val delta = targetItem.offset.toFloat()
        if (abs(delta) > 0.5f) {
            animateScrollBy(delta, animationSpec)
        }
    } else {
        if (abs(firstVisible - targetIndex) <= 6) {
            val avgSize = visibleItems.sumOf { it.size }.toFloat() / visibleItems.size
            val estimatedDistance = (firstVisible - targetIndex) * avgSize + firstVisibleItemScrollOffset
            if (abs(estimatedDistance) > 0.5f) {
                animateScrollBy(estimatedDistance, animationSpec)
            }
        } else {
            val intermediateIndex = if (firstVisible > targetIndex) targetIndex + 3 else targetIndex - 3
            scrollToItem(intermediateIndex)
            val updatedVisible = layoutInfo.visibleItemsInfo
            val updatedTargetItem = updatedVisible.firstOrNull { it.index == targetIndex }
            val remainingDistance = updatedTargetItem?.offset?.toFloat()
                ?: (firstVisibleItemScrollOffset.toFloat() + 200f)
            if (abs(remainingDistance) > 0.5f) {
                animateScrollBy(remainingDistance, animationSpec)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class, ExperimentalFoundationApi::class)
@Composable
fun ChatScreen(
    viewModel: ChatViewModel,
    friendRepository: FriendRepository,
    onBack: () -> Unit,
    onOpenProfile: (String) -> Unit = {},
    onStartCall: (String) -> Unit = {}
) {
    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(viewModel, lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_START -> viewModel.markRead()
                Lifecycle.Event.ON_STOP -> viewModel.onConversationHidden()
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            viewModel.onConversationHidden()
        }
    }

    val context = LocalContext.current
    val density = androidx.compose.ui.platform.LocalDensity.current
    val uiState by viewModel.uiState.collectAsState()
    val directUserId = uiState.conversation?.takeIf { it.type == "direct" }?.otherUserId
    var headerAvatarPath by remember(directUserId) { mutableStateOf<String?>(null) }
    LaunchedEffect(directUserId) {
        val targetId = directUserId ?: return@LaunchedEffect
        val profile = friendRepository.getProfileWithCachePolicy(targetId, forceRefresh = false)
        headerAvatarPath = profile?.avatarPath
    }
    val messages = viewModel.messages.collectAsLazyPagingItems()
    val totalMessageCount = messages.itemCount
    
    val loadedMessages = messages.itemSnapshotList.items
    val groupSenderIds = remember(loadedMessages, uiState.conversation?.type) {
        if (uiState.conversation?.type == "group") loadedMessages.map { it.senderId }.distinct() else emptyList()
    }
    var groupSenderAvatarPaths by remember(viewModel.conversationId) { mutableStateOf<Map<String, String?>>(emptyMap()) }
    LaunchedEffect(groupSenderIds) {
        val missingIds = groupSenderIds.filterNot { it in groupSenderAvatarPaths }
        if (missingIds.isNotEmpty()) {
            val localMap = missingIds.associateWith { id ->
                friendRepository.getProfileWithCachePolicy(id, forceRefresh = false)?.avatarPath
            }
            groupSenderAvatarPaths = groupSenderAvatarPaths + localMap
        }
    }
    val typingUsersMap by viewModel.typingUsers.collectAsState()
    val voiceOfUserEnabled by viewModel.voiceOfUserEnabled.collectAsState()
    val emphasisAnimationMessageIds by viewModel.emphasisAnimationMessageIds.collectAsState()
    val isSomeoneTyping = typingUsersMap[viewModel.conversationId]?.isNotEmpty() == true
    val initialScrollIndex = remember(viewModel.conversationId, uiState.initialUnreadCount) {
        if (uiState.initialUnreadCount > 0) uiState.initialUnreadCount else 0
    }
    val listState = rememberLazyListState(
        initialFirstVisibleItemIndex = initialScrollIndex
    )
    val snackbarHostState = remember { SnackbarHostState() }
    val screenScope = rememberCoroutineScope()

    var showSafetySheet by remember { mutableStateOf(false) }
    var currentPeerFingerprint by remember { mutableStateOf<String?>(null) }
    val safetyPeerId = uiState.conversation?.takeIf { it.type == "direct" }?.otherUserId
    LaunchedEffect(showSafetySheet, safetyPeerId) {
        currentPeerFingerprint = if (showSafetySheet && safetyPeerId != null) {
            runCatching { viewModel.peerFingerprint(safetyPeerId) }.getOrNull()
        } else null
    }
    var composerHeightPx by remember { mutableStateOf(with(density) { 88.dp.roundToPx() }) }
    var initialMessagePositioned by remember(viewModel.conversationId) { mutableStateOf(false) }
    val hapticFeedback = LocalHapticFeedback.current

    val animatedMessageIds = remember(viewModel.conversationId) { mutableSetOf<String>() }
    var initialLoadCompleted by remember(viewModel.conversationId) { mutableStateOf(false) }
    var latestInitialTimestamp by remember(viewModel.conversationId) { mutableStateOf(0L) }

    LaunchedEffect(totalMessageCount) {
        if (!initialLoadCompleted && totalMessageCount > 0) {
            for (i in 0 until messages.itemCount) {
                messages[i]?.id?.let { animatedMessageIds.add(it) }
            }
            latestInitialTimestamp = messages.itemSnapshotList.items.maxOfOrNull { it.originalEntity.timestamp } ?: 0L
            initialLoadCompleted = true
        }
    }

    val isImeVisible = WindowInsets.isImeVisible
    val imeBottomPx = WindowInsets.ime.getBottom(density)

    LaunchedEffect(imeBottomPx) {
        if (imeBottomPx > 0 && listState.firstVisibleItemIndex <= 2) {
            listState.animateScrollToItem(0)
        }
    }

    LaunchedEffect(uiState.errorMessage) {
        uiState.errorMessage?.let {
            snackbarHostState.showSnackbar(it)
        }
    }

    val newestMessage = if (messages.itemCount > 0) messages[0]?.originalEntity else null
    val newestMessageId = newestMessage?.id
    val isMine = newestMessage?.senderId == viewModel.myUserId

    LaunchedEffect(newestMessageId) {
        if (!initialMessagePositioned) {
            if (totalMessageCount > 0) {
                if (uiState.initialUnreadCount <= 0) {
                    listState.scrollToItem(0)
                }
                initialMessagePositioned = true
            }
            return@LaunchedEffect
        }

        if (newestMessageId != null && (isMine || listState.firstVisibleItemIndex <= 2)) {
            listState.animateScrollToItem(0)
        }
    }

    // Media Pickers
    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            val mimeType = context.contentResolver.getType(uri) ?: "image/jpeg"
            viewModel.sendMediaUri(uri, mimeType)
        }
    }

    val recordAudioPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            viewModel.startVoiceRecording()
        }
    }

    Scaffold(
        containerColor = Color.Black,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color.Black.copy(alpha = 0.85f),
                                Color.Black.copy(alpha = 0.50f),
                                Color.Transparent
                            )
                        )
                    )
                    .statusBarsPadding()
            ) {
            TopAppBar(
                navigationIcon = {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("chat_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back"
                        )
                    }
                },
                title = {
                    val title = uiState.conversation?.title ?: "Encrypted Chat"
                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        val directUserId = uiState.conversation?.takeIf { it.type == "direct" }?.otherUserId
                        Box(contentAlignment = Alignment.BottomEnd) {
                            ExpressiveAvatar(name = title, avatarUrl = headerAvatarPath, size = 42.dp,
                                modifier = Modifier.clickable(enabled = directUserId != null) {
                                    directUserId?.let(onOpenProfile)
                                })
                            Box(
                                modifier = Modifier
                                    .size(12.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.surfaceContainer)
                                    .padding(2.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.primary)
                            )
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = title,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.clickable(enabled = directUserId != null) {
                                    directUserId?.let(onOpenProfile)
                                }
                            )
                            Text(
                                text = "Active now",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                },
                actions = {
                    val otherUserId = uiState.conversation?.takeIf { it.type == "direct" }?.otherUserId
                    if (otherUserId != null) {
                        FilledTonalIconButton(
                            onClick = { onStartCall(otherUserId) },
                            modifier = Modifier.testTag("chat_audio_call_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Call,
                                contentDescription = "Audio Call"
                            )
                        }
                        FilledTonalIconButton(
                            onClick = { onStartCall(otherUserId) },
                            modifier = Modifier.testTag("chat_video_call_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Videocam,
                                contentDescription = "Video Call"
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color.Transparent,
                    scrolledContainerColor = Color.Transparent
                )
            )
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .consumeWindowInsets(innerPadding)
        ) {
            val unreadCount = uiState.initialUnreadCount
            val hasUnreadDivider = unreadCount > 0

            LazyColumn(
                state = listState,
                reverseLayout = true,
                contentPadding = PaddingValues(
                    start = 12.dp,
                    end = 12.dp,
                    top = 80.dp,
                    bottom = 88.dp
                ),
                verticalArrangement = Arrangement.spacedBy(2.dp),
                modifier = Modifier
                    .widthIn(max = 960.dp)
                    .fillMaxSize()
                    .imePadding()
                    .navigationBarsPadding()
                    .align(Alignment.Center)
            ) {
                items(
                    count = messages.itemCount,
                    key = messages.itemKey { it.id },
                    contentType = messages.itemContentType { it.contentType.name }
                ) { index ->
                    val messageUi = messages[index]
                    val message = messageUi?.originalEntity
                    
                    if (hasUnreadDivider && index == unreadCount) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 16.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Surface(
                                color = MaterialTheme.colorScheme.surfaceVariant,
                                shape = PillShape
                            ) {
                                Text(
                                    text = "$unreadCount Unread Messages",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }

                    if (message != null) {
                    val olderInTimeMsg = if (index < messages.itemCount - 1) messages[index + 1]?.originalEntity else null
                    val newerInTimeMsg = if (index > 0) messages[index - 1]?.originalEntity else null

                    val isGroupFirst = olderInTimeMsg == null ||
                        olderInTimeMsg.senderId != message.senderId ||
                        abs(message.timestamp - olderInTimeMsg.timestamp) > 60000L

                    val isGroupLast = newerInTimeMsg == null ||
                        newerInTimeMsg.senderId != message.senderId ||
                        abs(message.timestamp - newerInTimeMsg.timestamp) > 60000L

                    val showTimeHeader = olderInTimeMsg == null || abs(message.timestamp - olderInTimeMsg.timestamp) > 900000L
                    val isLatestOutgoing = message.senderId == viewModel.myUserId && (0 until index).none { messages[it]?.originalEntity?.senderId == viewModel.myUserId }

                    val isNewMessage = initialLoadCompleted && message.id !in animatedMessageIds &&
                        (message.senderId == viewModel.myUserId || message.timestamp >= latestInitialTimestamp)
                    if (isNewMessage) {
                        animatedMessageIds.add(message.id)
                        if (message.timestamp > latestInitialTimestamp) {
                            latestInitialTimestamp = message.timestamp
                        }
                    }

                    val topGapPadding = if (isGroupFirst) 10.dp else 0.dp

                    M3MessageItem(
                        modifier = Modifier
                            .padding(top = topGapPadding)
                            .animateItem(
                                placementSpec = spring(
                                    dampingRatio = Spring.DampingRatioMediumBouncy,
                                    stiffness = Spring.StiffnessMedium
                                )
                            ),
                        message = message,
                        shouldBounce = isNewMessage,
                        animateEmphasis = message.id in emphasisAnimationMessageIds,
                        voiceOfUserEnabled = voiceOfUserEnabled,
                        onEmphasisAnimationComplete = viewModel::completeEmphasisAnimation,
                        isOutgoing = message.senderId == viewModel.myUserId,
                        isGroupFirst = isGroupFirst,
                        isGroupLast = isGroupLast,
                        showSeenStatus = isLatestOutgoing,
                        showSenderBadge = uiState.conversation?.type == "group",
                        senderLabel = message.senderName ?: if (message.senderId == viewModel.myUserId) {
                            viewModel.myDisplayName
                        } else {
                            "Friend"
                        },
                        senderAvatarPath = groupSenderAvatarPaths[message.senderId],
                        onReply = { viewModel.setReplyingTo(message) },
                        onDelete = { viewModel.hideMessage(message) },
                        onPlayAudio = { viewModel.playAudio(message) },
                        isPlayingAudio = uiState.playingAudioMessageId == message.id,
                        audioProgress = if (uiState.playingAudioMessageId == message.id) uiState.audioProgress else 0f,
                        onViewMedia = { viewModel.openMediaViewer(message) }
                    )

                    if (showTimeHeader) {
                        val headerTimeText = remember(message.timestamp) {
                            SimpleDateFormat("EEE, MMM d, HH:mm", Locale.getDefault()).format(Date(message.timestamp))
                        }
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 12.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = headerTimeText,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.50f)
                            )
                        }
                    }
                    }
                }
                item(key = "typing_indicator") {
                    AnimatedVisibility(
                        visible = isSomeoneTyping,
                        enter = fadeIn(animationSpec = tween(ExpressiveMotion.DurationShort4, easing = ExpressiveMotion.EmphasizedEasing)) +
                            expandVertically(
                                expandFrom = Alignment.Top,
                                animationSpec = tween(ExpressiveMotion.DurationShort4, easing = ExpressiveMotion.EmphasizedDecelerateEasing)
                            ),
                        exit = fadeOut(animationSpec = tween(ExpressiveMotion.DurationShort3, easing = ExpressiveMotion.EmphasizedAccelerateEasing)) +
                            shrinkVertically(
                                shrinkTowards = Alignment.Top,
                                animationSpec = tween(ExpressiveMotion.DurationShort3, easing = ExpressiveMotion.EmphasizedAccelerateEasing)
                            )
                    ) {
                        TypingIndicatorBubble(modifier = Modifier.fillMaxWidth())
                    }
                }
                uiState.sendingMediaUri?.let { uri ->
                    item(key = "sending_media_preview") {
                        Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.CenterEnd) {
                            val isPhoto = uiState.sendingMediaType?.startsWith("image") == true
                            Box(Modifier.size(width = 220.dp, height = 150.dp).clip(MaterialTheme.shapes.large)
                                .background(MaterialTheme.colorScheme.surfaceContainerHigh)) {
                                if (isPhoto) AsyncImage(model = uri, contentDescription = "Sending photo", contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize())
                                else Text("Sending video…", Modifier.align(Alignment.Center), color = MaterialTheme.colorScheme.onSurfaceVariant)
                                if (isPhoto) ExpressiveContainedLoadingIndicator(
                                    Modifier.align(Alignment.BottomEnd).padding(10.dp).clip(CircleShape)
                                        .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.92f)).padding(8.dp), size = 20.dp)
                            }
                        }
                    }
                }
            }

            // Bottom Scrim Overlay + Floating Pill Container
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .background(
                        Brush.verticalGradient(
                            colorStops = arrayOf(
                                0.0f to Color.Transparent,
                                0.35f to Color(0xE6000000),
                                0.65f to Color(0xFF000000)
                            )
                        )
                    )
                    .imePadding()
                    .navigationBarsPadding()
                    .onSizeChanged { composerHeightPx = it.height }
            ) {
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .widthIn(max = 840.dp)
                        .fillMaxWidth()
                        .padding(start = 12.dp, end = 12.dp, bottom = 12.dp)
                ) {
                    // Quoted Message Banner (Detached Floating Bar)
                    AnimatedVisibility(
                        visible = uiState.replyingTo != null,
                        enter = slideInVertically(initialOffsetY = { it }) + fadeIn(),
                        exit = slideOutVertically(targetOffsetY = { it }) + fadeOut()
                    ) {
                        uiState.replyingTo?.let { replyMsg ->
                            Column {
                                Surface(
                                    shape = RoundedCornerShape(16.dp),
                                    color = Color(0xFF1C1C1E),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = "Replying to ${replyMsg.senderName ?: "Friend"}",
                                                style = TextStyle(fontSize = 11.sp, color = Color(0xFF8E8E8E), fontWeight = FontWeight.SemiBold)
                                            )
                                            Text(
                                                text = if (replyMsg.plaintextBody.isNotBlank()) replyMsg.plaintextBody else "[Media]",
                                                style = TextStyle(fontSize = 13.sp, color = Color.White),
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                        IconButton(
                                            onClick = { viewModel.setReplyingTo(null) },
                                            modifier = Modifier.size(20.dp)
                                        ) {
                                            Icon(
                                                Icons.Rounded.Close,
                                                contentDescription = "Dismiss",
                                                tint = Color(0xFF8E8E8E),
                                                modifier = Modifier.size(14.dp)
                                            )
                                        }
                                    }
                                }
                                Spacer(modifier = Modifier.height(6.dp))
                            }
                        }
                    }

                    // Floating Pill Container
                    Surface(
                        shape = RoundedCornerShape(22.dp),
                        color = Color(0xFF262626).copy(alpha = 0.85f),
                        tonalElevation = 0.dp,
                        shadowElevation = 0.dp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(44.dp)
                            .clip(RoundedCornerShape(22.dp))
                    ) {
                        AnimatedContent(
                            targetState = uiState.isRecordingVoice,
                            transitionSpec = {
                                if (targetState) {
                                    (slideInHorizontally(animationSpec = tween(220, easing = FastOutSlowInEasing)) { it / 4 } +
                                        fadeIn(animationSpec = tween(200))) togetherWith
                                    (slideOutHorizontally(animationSpec = tween(150, easing = FastOutSlowInEasing)) { -it / 4 } +
                                        fadeOut(animationSpec = tween(150)))
                                } else {
                                    (slideInHorizontally(animationSpec = tween(220, easing = FastOutSlowInEasing)) { -it / 4 } +
                                        fadeIn(animationSpec = tween(200))) togetherWith
                                    (slideOutHorizontally(animationSpec = tween(150, easing = FastOutSlowInEasing)) { it / 4 } +
                                        fadeOut(animationSpec = tween(150)))
                                }.using(SizeTransform(clip = false))
                            },
                            label = "input_mode_transition"
                        ) { isRecording ->
                            if (isRecording) {
                                VoiceRecorderBar(
                                    voiceLevel = uiState.voiceLevel,
                                    voiceFrequencyBands = uiState.voiceFrequencyBands,
                                    durationSeconds = uiState.voiceDurationSeconds,
                                    onSendVoiceMemo = { viewModel.stopAndSendVoiceRecording() },
                                    onCancelRecording = { viewModel.cancelVoiceRecording() },
                                    colorVariant = VoiceBeamColorVariant.Candy,
                                    modifier = Modifier.fillMaxWidth()
                                )
                            } else {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(all = 4.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(36.dp)
                                            .clip(RoundedCornerShape(18.dp))
                                            .background(Color(0xFF2C2C2E))
                                            .clickable {
                                                photoPickerLauncher.launch(
                                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageAndVideo)
                                                )
                                            }
                                            .testTag("attach_media_button"),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            Icons.Rounded.Add,
                                            contentDescription = "Attach media",
                                            tint = Color.White,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }

                                    BasicTextField(
                                        value = uiState.inputText,
                                        onValueChange = { viewModel.onInputTextChanged(it) },
                                        textStyle = MaterialTheme.typography.bodyLarge.copy(color = MaterialTheme.colorScheme.onSurface),
                                        cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                                        maxLines = 4,
                                        modifier = Modifier
                                            .weight(1f)
                                            .testTag("message_input"),
                                        decorationBox = { innerTextField ->
                                            Box(
                                                contentAlignment = Alignment.CenterStart,
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(horizontal = 8.dp)
                                            ) {
                                                if (uiState.inputText.isEmpty()) {
                                                    Text(
                                                        text = "Message",
                                                        style = MaterialTheme.typography.bodyLarge,
                                                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.60f)
                                                    )
                                                }
                                                innerTextField()
                                            }
                                        }
                                    )

                                    Box(
                                        modifier = Modifier
                                            .size(40.dp)
                                            .clip(CircleShape),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Crossfade(
                                            targetState = uiState.inputText.isNotBlank(),
                                            animationSpec = tween(150),
                                            label = "send_mic_crossfade"
                                        ) { hasText ->
                                            if (hasText) {
                                                Box(
                                                    modifier = Modifier
                                                        .fillMaxSize()
                                                        .background(MaterialTheme.colorScheme.primary, CircleShape)
                                                        .clickable {
                                                            if (uiState.inputText.isNotBlank()) {
                                                                viewModel.sendTextMessage { }
                                                                hapticFeedback.performHapticFeedback(HapticFeedbackType.LongPress)
                                                            }
                                                        }
                                                        .testTag("send_message_button"),
                                                    contentAlignment = Alignment.Center
                                                ) {
                                                    if (uiState.isSending) {
                                                        ExpressiveContainedLoadingIndicator(
                                                            Modifier.size(20.dp),
                                                            color = MaterialTheme.colorScheme.onPrimary,
                                                            size = 14.dp
                                                        )
                                                    } else {
                                                        Icon(
                                                            Icons.AutoMirrored.Rounded.Send,
                                                            contentDescription = "Send",
                                                            tint = MaterialTheme.colorScheme.onPrimary,
                                                            modifier = Modifier.size(18.dp)
                                                        )
                                                    }
                                                }
                                            } else {
                                                Box(
                                                    modifier = Modifier
                                                        .fillMaxSize()
                                                        .clickable {
                                                            val hasPerm = ContextCompat.checkSelfPermission(
                                                                context,
                                                                Manifest.permission.RECORD_AUDIO
                                                            ) == PackageManager.PERMISSION_GRANTED
                                                            if (hasPerm) {
                                                                viewModel.startVoiceRecording()
                                                            } else {
                                                                recordAudioPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                                                            }
                                                        }
                                                        .testTag("voice_record_button"),
                                                    contentAlignment = Alignment.Center
                                                ) {
                                                    Icon(
                                                        Icons.Rounded.Mic,
                                                        contentDescription = "Record voice message",
                                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                                        modifier = Modifier.size(20.dp)
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
            }
    }

    // Safety Numbers Verification ModalBottomSheet (Official M3)
    if (showSafetySheet) {
        val directPeerId = uiState.conversation?.takeIf { it.type == "direct" }?.otherUserId
        M3SafetyNumbersSheet(
            conversationTitle = uiState.conversation?.title ?: "Chat",
            fingerprint = currentPeerFingerprint,
            onResetSession = directPeerId?.let { peerId ->
                {
                    viewModel.resetSessionWithPeer(peerId) { success, message ->
                        screenScope.launch {
                            snackbarHostState.showSnackbar(
                                if (success) message else "Could not reset secure session: $message"
                            )
                        }
                    }
                }
            },
            onDismiss = { showSafetySheet = false }
        )
    }

    uiState.selectedViewerMedia?.let { mediaMsg ->
        mediaMsg.localDecryptedPath?.let { path ->
            FullscreenMediaViewerDialog(
                filePath = path,
                isVideo = mediaMsg.mediaType?.startsWith("video") == true,
                onDismiss = { viewModel.closeMediaViewer() },
                onReply = { viewModel.setReplyingTo(mediaMsg) }
            )
        }
    }
}

// ==============================================================================
// M3 message item with tonal surfaces, progress indicators, and buttons.
// ==============================================================================

@Composable
@OptIn(ExperimentalFoundationApi::class)
fun M3MessageItem(
    modifier: Modifier = Modifier,
    message: MessageEntity,
    shouldBounce: Boolean = false,
    animateEmphasis: Boolean = false,
    voiceOfUserEnabled: Boolean = true,
    onEmphasisAnimationComplete: (String) -> Unit = {},
    isOutgoing: Boolean,
    isGroupFirst: Boolean = true,
    isGroupLast: Boolean = true,
    showSeenStatus: Boolean = false,
    showSenderBadge: Boolean = false,
    senderLabel: String? = null,
    senderAvatarPath: String? = null,
    onReply: () -> Unit,
    onDelete: () -> Unit,
    onPlayAudio: () -> Unit,
    isPlayingAudio: Boolean,
    audioProgress: Float,
    onViewMedia: () -> Unit
) {
    val motionEnabled = LocalExpressiveMotionEnabled.current
    val bubbleScale = remember(message.id) { Animatable(if (shouldBounce && motionEnabled) 0.78f else 1f) }
    LaunchedEffect(message.id) {
        if (bubbleScale.value < 1f) {
            bubbleScale.animateTo(
                targetValue = 1f,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessMediumLow
                )
            )
        }
    }

    val bubbleTransform = Modifier.graphicsLayer {
        scaleX = bubbleScale.value
        scaleY = bubbleScale.value
        transformOrigin = if (isOutgoing) TransformOrigin(1f, 1f) else TransformOrigin(0f, 1f)
    }

    var showDeleteConfirmation by remember(message.id) { mutableStateOf(false) }
    val haptic = LocalHapticFeedback.current
    val offsetX = remember { Animatable(0f) }
    val scope = rememberCoroutineScope()
    val maxDrag = 150f

    val messageInteraction = Modifier
        .pointerInput(message.id) {
            detectHorizontalDragGestures(
                onDragEnd = {
                    scope.launch {
                        if (offsetX.value > 100f) {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onReply()
                        }
                        offsetX.animateTo(0f)
                    }
                },
                onDragCancel = {
                    scope.launch { offsetX.animateTo(0f) }
                },
                onHorizontalDrag = { change, dragAmount ->
                    if (dragAmount > 0 || offsetX.value > 0) {
                        change.consume()
                        scope.launch {
                            val newOffset = (offsetX.value + dragAmount).coerceIn(0f, maxDrag)
                            offsetX.snapTo(newOffset)
                        }
                    }
                }
            )
        }
        .graphicsLayer {
            translationX = offsetX.value
        }
        .combinedClickable(
            onClick = onReply,
            onLongClick = { showDeleteConfirmation = true }
        )
    val timeFormatted = remember(message.timestamp) {
        SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date(message.timestamp))
    }

    val dragProgress = (offsetX.value / 100f).coerceIn(0f, 1f)
    val isReplyTriggered = offsetX.value > 100f
    val density = LocalDensity.current
    val minIconOffsetPx = with(density) { -44.dp.toPx() }
    val maxIconOffsetPx = with(density) { 16.dp.toPx() }

    val isSystemEvent = message.mediaType == "call" || message.plaintextBody.startsWith("[Call]")

    if (isSystemEvent) {
        val callText = message.plaintextBody.removePrefix("[Call]").trim()
        val isMissed = callText.contains("Missed", ignoreCase = true) || callText.contains("declined", ignoreCase = true)
        Box(
            modifier = modifier
                .fillMaxWidth()
                .padding(vertical = 4.dp),
            contentAlignment = Alignment.Center
        ) {
            AssistChip(
                onClick = { },
                label = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = callText,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Medium
                        )
                        Text(
                            text = "· $timeFormatted",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.70f)
                        )
                    }
                },
                leadingIcon = {
                    Icon(
                        imageVector = if (isMissed) Icons.Rounded.CallEnd else Icons.Rounded.Videocam,
                        contentDescription = null,
                        tint = if (isMissed) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(16.dp)
                    )
                },
                colors = AssistChipDefaults.assistChipColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainer,
                    labelColor = if (isMissed) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface
                ),
                border = AssistChipDefaults.assistChipBorder(
                    enabled = true,
                    borderColor = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)
                ),
                modifier = Modifier.then(messageInteraction)
            )
        }
    } else {
        val bubbleShape = getM3ExpressiveBubbleShape(isOutgoing, isGroupFirst, isGroupLast)

        Box(
            modifier = modifier.fillMaxWidth()
        ) {
            if (offsetX.value > 0f) {
                val scale = 0.4f + (dragProgress * 0.6f)
                val iconX = (offsetX.value + minIconOffsetPx).coerceAtMost(maxIconOffsetPx)

                Box(
                    modifier = Modifier
                        .align(Alignment.CenterStart)
                        .graphicsLayer {
                            translationX = iconX
                            scaleX = scale
                            scaleY = scale
                            alpha = dragProgress.coerceIn(0f, 1f)
                        }
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(
                            if (isReplyTriggered) MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.surfaceContainerHigh
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.Undo,
                        contentDescription = "Reply",
                        tint = if (isReplyTriggered) MaterialTheme.colorScheme.onPrimary
                               else MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = if (isOutgoing) Alignment.End else Alignment.Start
            ) {
                if (showSenderBadge && !senderLabel.isNullOrBlank()) {
                    Row(
                        modifier = Modifier.padding(bottom = 4.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        ExpressiveAvatar(senderLabel, senderAvatarPath, size = 24.dp)
                        Text(
                            text = senderLabel,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
                // Detached Quoted Reply Block (Header + Quote Row)
                if (!message.replySnippet.isNullOrBlank()) {
                    Column(
                        modifier = Modifier.padding(bottom = 4.dp),
                        horizontalAlignment = if (isOutgoing) Alignment.End else Alignment.Start
                    ) {
                        Text(
                            text = if (isOutgoing) "You replied" else "Replying to ${senderLabel ?: "Friend"}",
                            style = TextStyle(fontSize = 11.sp, color = Color(0xFF8E8E8E)),
                            modifier = Modifier.padding(bottom = 4.dp)
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.padding(bottom = 4.dp)
                        ) {
                            if (isOutgoing) {
                                Surface(
                                    color = Color(0xFF1C1C1E),
                                    shape = RoundedCornerShape(18.dp)
                                ) {
                                    Text(
                                        text = message.replySnippet,
                                        style = TextStyle(fontSize = 13.sp, color = Color(0xFF8E8E8E)),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                                    )
                                }
                                Box(
                                    modifier = Modifier
                                        .width(2.dp)
                                        .height(24.dp)
                                        .background(Color(0xFF3A3A3C), shape = RoundedCornerShape(2.dp))
                                )
                            } else {
                                Box(
                                    modifier = Modifier
                                        .width(2.dp)
                                        .height(24.dp)
                                        .background(Color(0xFF3A3A3C), shape = RoundedCornerShape(2.dp))
                                )
                                Surface(
                                    color = Color(0xFF1C1C1E),
                                    shape = RoundedCornerShape(18.dp)
                                ) {
                                    Text(
                                        text = message.replySnippet,
                                        style = TextStyle(fontSize = 13.sp, color = Color(0xFF8E8E8E)),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                                    )
                                }
                            }
                        }
                    }
                }
                if (isOutgoing) {
                    Column(horizontalAlignment = Alignment.End) {
                        Surface(
                            color = MaterialTheme.colorScheme.primaryContainer,
                            contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                            shape = bubbleShape,
                            modifier = Modifier
                                .widthIn(max = 310.dp)
                                .defaultMinSize(minHeight = 38.dp)
                                .then(bubbleTransform)
                                .then(messageInteraction)
                        ) {
                            M3MessageContent(
                                message = message,
                                animateEmphasis = animateEmphasis,
                                voiceOfUserEnabled = voiceOfUserEnabled,
                                onEmphasisAnimationComplete = onEmphasisAnimationComplete,
                                isOutgoing = true,
                                timeFormatted = timeFormatted,
                                onPlayAudio = onPlayAudio,
                                isPlayingAudio = isPlayingAudio,
                                audioProgress = audioProgress,
                                onViewMedia = onViewMedia,
                                showSenderName = !showSenderBadge
                            )
                        }
                        if (showSeenStatus) {
                            val statusText = when (message.status) {
                                "sending" -> "Sending..."
                                "read" -> "Seen"
                                "delivered" -> "Delivered"
                                "sent" -> "Sent"
                                else -> "Sent"
                            }
                            val isSending = message.status == "sending"
                            Box(
                                modifier = Modifier
                                    .height(18.dp)
                                    .padding(top = 2.dp, end = 4.dp),
                                contentAlignment = Alignment.CenterEnd
                            ) {
                                Text(
                                    text = statusText,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (isSending) MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.30f)
                                            else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.50f)
                                )
                            }
                        }
                    }
                } else {
                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                            contentColor = MaterialTheme.colorScheme.onSurface
                        ),
                        shape = bubbleShape,
                        modifier = Modifier
                            .widthIn(max = 310.dp)
                            .defaultMinSize(minHeight = 38.dp)
                            .then(bubbleTransform)
                            .then(messageInteraction)
                    ) {
                        M3MessageContent(
                            message = message,
                            animateEmphasis = animateEmphasis,
                            voiceOfUserEnabled = voiceOfUserEnabled,
                            onEmphasisAnimationComplete = onEmphasisAnimationComplete,
                            isOutgoing = false,
                            timeFormatted = timeFormatted,
                            onPlayAudio = onPlayAudio,
                            isPlayingAudio = isPlayingAudio,
                            audioProgress = audioProgress,
                            onViewMedia = onViewMedia,
                            showSenderName = !showSenderBadge
                        )
                    }
                }
            }
        }
    }
    if (showDeleteConfirmation) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirmation = false },
            title = { Text("Delete message from this device?") },
            text = { Text("This hides the message for you. Other participants can still see it.") },
            confirmButton = {
                TextButton(onClick = {
                    showDeleteConfirmation = false
                    onDelete()
                }) { Text("Delete") }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirmation = false }) { Text("Cancel") }
            }
        )
    }
}

@Composable
fun TypingIndicatorBubble(modifier: Modifier = Modifier) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Surface(
            shape = PillShape,
            color = MaterialTheme.colorScheme.surfaceContainerHigh,
            contentColor = MaterialTheme.colorScheme.onSurface
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                ExpressiveContainedLoadingIndicator(size = 16.dp)
                Spacer(Modifier.width(8.dp))
                Text("Typing…", style = MaterialTheme.typography.labelLarge)
            }
        }
    }
}

@Composable
fun M3MessageContent(
    message: MessageEntity,
    animateEmphasis: Boolean,
    voiceOfUserEnabled: Boolean,
    onEmphasisAnimationComplete: (String) -> Unit,
    isOutgoing: Boolean,
    timeFormatted: String,
    onPlayAudio: () -> Unit,
    isPlayingAudio: Boolean,
    audioProgress: Float,
    onViewMedia: () -> Unit,
    showSenderName: Boolean
) {
    val motionEnabled = LocalExpressiveMotionEnabled.current
    val ranges = remember(message.textEmphasisJson, message.plaintextBody, voiceOfUserEnabled) {
        if (!voiceOfUserEnabled) emptyList() else MessagePayloadCodec.decodeEmphasisRanges(message.textEmphasisJson)
            .filter { it.start >= 0 && it.end <= message.plaintextBody.length && it.start < it.end }
    }
    val emphasisProgress = remember(message.id, animateEmphasis) { Animatable(if (animateEmphasis) 0f else 1f) }
    LaunchedEffect(message.id, animateEmphasis, voiceOfUserEnabled, motionEnabled, ranges) {
        if (!voiceOfUserEnabled || ranges.isEmpty()) {
            emphasisProgress.snapTo(1f)
            if (animateEmphasis) onEmphasisAnimationComplete(message.id)
        } else if (animateEmphasis && motionEnabled) {
            emphasisProgress.snapTo(0f)
            delay(500)
            emphasisProgress.animateTo(1f, tween(ExpressiveMotion.DurationMedium2, easing = ExpressiveMotion.EmphasizedDecelerateEasing))
            onEmphasisAnimationComplete(message.id)
        } else {
            emphasisProgress.snapTo(1f)
            if (animateEmphasis) onEmphasisAnimationComplete(message.id)
        }
    }
    val emphasizedText = remember(message.plaintextBody, ranges, emphasisProgress.value) {
        buildAnnotatedString {
            append(message.plaintextBody)
            val weight = FontWeight(400 + (200f * emphasisProgress.value).toInt())
            val style = SpanStyle(
                fontWeight = weight,
                fontStyle = if (emphasisProgress.value >= 0.98f) FontStyle.Italic else FontStyle.Normal
            )
            ranges.forEach { range -> addStyle(style, range.start, range.end) }
        }
    }
    val isMediaOrAudioOrName = (showSenderName && !isOutgoing && !message.senderName.isNullOrBlank()) || message.mediaType?.startsWith("image") == true || message.mediaType?.startsWith("audio") == true

    Column(modifier = if (isMediaOrAudioOrName) Modifier.padding(horizontal = 18.dp, vertical = 12.dp) else Modifier) {
        // Group sender name
        if (showSenderName && !isOutgoing && !message.senderName.isNullOrBlank()) {
            Text(
                text = message.senderName,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(bottom = 4.dp)
            )
        }

        if (message.mediaType?.startsWith("image") == true) {
            val localPath = message.localDecryptedPath
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(180.dp)
                    .clip(MaterialTheme.shapes.medium)
                    .background(MaterialTheme.colorScheme.surfaceContainerHighest)
                    .clickable(onClick = onViewMedia)
            ) {
                if (localPath != null && File(localPath).exists()) {
                    AsyncImage(
                        model = File(localPath),
                        contentDescription = "Media",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.matchParentSize()
                    )
                } else if (!message.blurHash.isNullOrBlank()) {
                    val blurHashBitmap = remember(message.blurHash) {
                        try {
                            BlurHash.decode(message.blurHash, 30, 20)?.asImageBitmap()
                        } catch (e: Exception) { null }
                    }
                    if (blurHashBitmap != null) {
                        Image(
                            bitmap = blurHashBitmap,
                            contentDescription = "Media loading",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.matchParentSize()
                        )
                    } else {
                        ExpressiveContainedLoadingIndicator(Modifier.align(Alignment.Center), size = 24.dp)
                    }
                } else {
                    ExpressiveContainedLoadingIndicator(Modifier.align(Alignment.Center), size = 24.dp)
                }
            }
            Spacer(modifier = Modifier.height(6.dp))
        }

        // Audio Player using M3 FilledTonalIconButton & LinearProgressIndicator
        if (message.mediaType?.startsWith("audio") == true) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)
            ) {
                FilledTonalIconButton(onClick = onPlayAudio) {
                    Icon(
                        imageVector = if (isPlayingAudio) Icons.Default.Pause else Icons.Default.PlayArrow,
                        contentDescription = "Play Audio"
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                Column(modifier = Modifier.weight(1f)) {
                    LinearProgressIndicator(
                        progress = { audioProgress },
                        modifier = Modifier.fillMaxWidth()
                    )
                    val duration = message.mediaDuration
                    Text(
                        text = String.format(Locale.getDefault(), "%02d:%02d", duration / 60, duration % 60),
                        style = MaterialTheme.typography.labelSmall,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }
            }
        }

        // Text Body (Only for normal text messages)
        if (message.plaintextBody.isNotBlank()) {
            Box(
                modifier = Modifier
                    .defaultMinSize(minHeight = 38.dp)
                    .padding(horizontal = 16.dp, vertical = 7.dp),
                contentAlignment = Alignment.CenterStart
            ) {
                Text(
                    text = emphasizedText,
                    style = TextStyle(
                        fontSize = 15.sp,
                        lineHeight = 19.sp,
                        fontWeight = FontWeight.Normal,
                        textAlign = TextAlign.Start,
                        color = LocalContentColor.current
                    )
                )
            }
        }
    }
}

// ==============================================================================
// Official M3 ModalBottomSheet for Safety Numbers
// ==============================================================================

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun M3SafetyNumbersSheet(
    conversationTitle: String,
    fingerprint: String?,
    onResetSession: (() -> Unit)?,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var showResetConfirmation by remember { mutableStateOf(false) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = MaterialTheme.colorScheme.primaryContainer,
                contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                modifier = Modifier.size(56.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Default.VerifiedUser,
                        contentDescription = null,
                        modifier = Modifier.size(30.dp)
                    )
                }
            }

            Text(
                text = "Safety Numbers Verification",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )

            Text(
                text = "Compare this pairwise device-key fingerprint with $conversationTitle over a trusted channel. If either device was reinstalled, the fingerprint may have changed.",
                style = MaterialTheme.typography.bodyMedium,
                textAlign = TextAlign.Center,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            // Fingerprint details sit on a tonal surface without a drop shadow.
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.large,
                color = MaterialTheme.colorScheme.surfaceContainer,
                contentColor = MaterialTheme.colorScheme.onSurface,
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = fingerprint ?: "Fingerprint available after a secure session is established",
                        style = MaterialTheme.typography.titleMedium,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )
                }
            }

            Button(
                onClick = onDismiss,
                modifier = Modifier.fillMaxWidth().height(48.dp)
            ) {
                Text("Close")
            }

            if (onResetSession != null) {
                OutlinedButton(
                    onClick = { showResetConfirmation = true },
                    modifier = Modifier.fillMaxWidth().height(48.dp)
                ) {
                    Text("Reset secure session")
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }

    if (showResetConfirmation) {
        AlertDialog(
            onDismissRequest = { showResetConfirmation = false },
            title = { Text("Trust the contact's current key?") },
            text = {
                Text("Only continue after comparing the fingerprint with the contact over a trusted channel. Messages encrypted before their key changed may remain unreadable.")
            },
            confirmButton = {
                TextButton(onClick = {
                    showResetConfirmation = false
                    onResetSession?.invoke()
                }) { Text("Trust key and reset") }
            },
            dismissButton = {
                TextButton(onClick = { showResetConfirmation = false }) { Text("Cancel") }
            }
        )
    }
}

