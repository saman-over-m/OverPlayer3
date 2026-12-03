package com.overplayer.app

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.media.AudioDeviceInfo
import android.media.AudioManager
import android.media.AudioDeviceCallback
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.common.Player
import androidx.media3.session.MediaController
import androidx.media3.session.SessionToken
import coil.compose.AsyncImage
import com.google.common.util.concurrent.ListenableFuture
import kotlinx.coroutines.delay

private data class PlayerPalette(val name: String, val background: Color, val panel: Color, val muted: Color, val accent: Color, val secondary: Color, val gradient: List<Color>)
private val playerPalettes = listOf(
    PlayerPalette("Aurora", Color(0xFF090B18), Color(0xFF15172D), Color(0xFFA3A9C4), Color(0xFF9B6BFF), Color(0xFF22D3EE), listOf(Color(0xFF241344), Color(0xFF102A3B))),
    PlayerPalette("Ocean", Color(0xFF07131B), Color(0xFF102630), Color(0xFF9AB7C2), Color(0xFF21C7C9), Color(0xFF3287D8), listOf(Color(0xFF103B4A), Color(0xFF0B202D))),
    PlayerPalette("Sunset", Color(0xFF190D12), Color(0xFF2A171D), Color(0xFFC3A5A5), Color(0xFFFF8066), Color(0xFFFFB45F), listOf(Color(0xFF48202A), Color(0xFF21131A))),
    PlayerPalette("Rose", Color(0xFF180D19), Color(0xFF29172B), Color(0xFFC5A8C8), Color(0xFFEC69B7), Color(0xFF9C69E8), listOf(Color(0xFF431D43), Color(0xFF211329))),
    PlayerPalette("Emerald", Color(0xFF091710), Color(0xFF14271D), Color(0xFFA3BDAA), Color(0xFF36C98B), Color(0xFFA5D65A), listOf(Color(0xFF17432F), Color(0xFF10251D))),
    PlayerPalette("Midnight", Color(0xFF090D1C), Color(0xFF151C32), Color(0xFFA3AEC9), Color(0xFF718BFF), Color(0xFF9C7BFF), listOf(Color(0xFF1C2852), Color(0xFF10152B))),
    PlayerPalette("Amber", Color(0xFF191208), Color(0xFF2B2112), Color(0xFFC5B69A), Color(0xFFE5A33D), Color(0xFFF0CF68), listOf(Color(0xFF493019), Color(0xFF21190E))),
    PlayerPalette("Arctic", Color(0xFF09151D), Color(0xFF142630), Color(0xFFA6BBC7), Color(0xFF62B8F4), Color(0xFF9CE6F2), listOf(Color(0xFF17405A), Color(0xFF10222F))),
    PlayerPalette("Cyberpunk", Color(0xFF100918), Color(0xFF21142B), Color(0xFFC5AFCF), Color(0xFFFF4FD8), Color(0xFF39E7FF), listOf(Color(0xFF42154A), Color(0xFF101E3B))),
    PlayerPalette("Crimson", Color(0xFF180B11), Color(0xFF2A141D), Color(0xFFC9A6AE), Color(0xFFFF657A), Color(0xFFFFAD75), listOf(Color(0xFF4A1725), Color(0xFF24121B))),
    PlayerPalette("Ultraviolet", Color(0xFF100B1D), Color(0xFF201632), Color(0xFFB9ACD1), Color(0xFFBD8CFF), Color(0xFF6E7BFF), listOf(Color(0xFF321D59), Color(0xFF171B3E))),
    PlayerPalette("Graphite", Color(0xFF10151C), Color(0xFF1D2631), Color(0xFFB2BFCE), Color(0xFFB9C7D8), Color(0xFF718BA5), listOf(Color(0xFF303D4C), Color(0xFF171E27))),
    PlayerPalette("Sapphire", Color(0xFF081326), Color(0xFF12233D), Color(0xFFA5B9D4), Color(0xFF5DA9FF), Color(0xFF45E0E8), listOf(Color(0xFF173E70), Color(0xFF101B37))),
    PlayerPalette("Toxic", Color(0xFF0D170D), Color(0xFF1B2A18), Color(0xFFB4C6A6), Color(0xFFB7F34A), Color(0xFF28D6A0), listOf(Color(0xFF29451D), Color(0xFF14251A))),
    PlayerPalette("Plasma", Color(0xFF180D20), Color(0xFF291632), Color(0xFFC7AACF), Color(0xFFFF75A8), Color(0xFFA77BFF), listOf(Color(0xFF4B1D4D), Color(0xFF24133B))),
    PlayerPalette("Copper", Color(0xFF19110D), Color(0xFF2A1D17), Color(0xFFC7B0A0), Color(0xFFF0A36B), Color(0xFFD76D54), listOf(Color(0xFF4B2D1C), Color(0xFF241811)))
)
private var activePalette by mutableStateOf(playerPalettes.first())
private val Ink get() = activePalette.background
private val Panel get() = activePalette.panel
private val Muted get() = activePalette.muted
private val Cyan get() = activePalette.accent
private val Violet get() = activePalette.secondary
private enum class PlayerLook(val title: String) { NEON("Neon"), MINIMAL("Minimal"), VINYL("Vinyl"), WAVE("Wave"), AURORA("Aurora") }

class MainActivity : ComponentActivity() {
    private var controllerFuture: ListenableFuture<MediaController>? = null
    private var mediaController by mutableStateOf<MediaController?>(null)
    private var tracks by mutableStateOf<List<AudioTrack>>(emptyList())
    private var selectedTab by mutableIntStateOf(0)
    private var permissionGranted by mutableStateOf(false)
    private var outputName by mutableStateOf("Phone speaker")
    private var bluetoothOutput by mutableStateOf(false)
    private lateinit var audioManager: AudioManager
    private val routeCallback = object : AudioDeviceCallback() {
        override fun onAudioDevicesAdded(addedDevices: Array<out AudioDeviceInfo>) { refreshOutput() }
        override fun onAudioDevicesRemoved(removedDevices: Array<out AudioDeviceInfo>) { refreshOutput() }
    }

    private val permissionLauncher = registerForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        permissionGranted = granted
        if (granted) refreshLibrary()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val permission = if (Build.VERSION.SDK_INT >= 33) Manifest.permission.READ_MEDIA_AUDIO else Manifest.permission.READ_EXTERNAL_STORAGE
        permissionGranted = ContextCompat.checkSelfPermission(this, permission) == PackageManager.PERMISSION_GRANTED
        if (permissionGranted) refreshLibrary() else permissionLauncher.launch(permission)
        audioManager = getSystemService(Context.AUDIO_SERVICE) as AudioManager
        refreshOutput()
        audioManager.registerAudioDeviceCallback(routeCallback, null)
        val token = SessionToken(this, android.content.ComponentName(this, PlaybackService::class.java))
        controllerFuture = MediaController.Builder(this, token).buildAsync()
        controllerFuture?.addListener({ mediaController = controllerFuture?.get() }, ContextCompat.getMainExecutor(this))
        setContent {
            MaterialTheme(colorScheme = darkColorScheme(background = Ink, surface = Panel, primary = Cyan, secondary = Violet, onBackground = Color.White, onSurface = Color.White)) {
                OverPlayerApp(tracks, mediaController, selectedTab, { selectedTab = it }, { refreshLibrary() }, permissionGranted,
                    { permissionLauncher.launch(permission) }, outputName, bluetoothOutput)
            }
        }
    }

    private fun refreshOutput() {
        val manager = getSystemService(Context.AUDIO_SERVICE) as AudioManager
        val devices = manager.getDevices(AudioManager.GET_DEVICES_OUTPUTS)
        val bt = devices.firstOrNull { it.type == AudioDeviceInfo.TYPE_BLUETOOTH_A2DP || it.type == AudioDeviceInfo.TYPE_BLUETOOTH_SCO }
        bluetoothOutput = bt != null
        outputName = bt?.productName?.toString()?.takeIf { it.isNotBlank() } ?: "Phone speaker"
    }

    private fun refreshLibrary() {
        val permission = if (Build.VERSION.SDK_INT >= 33) Manifest.permission.READ_MEDIA_AUDIO else Manifest.permission.READ_EXTERNAL_STORAGE
        if (ContextCompat.checkSelfPermission(this, permission) != PackageManager.PERMISSION_GRANTED) return
        tracks = AudioLibrary.load(this)
    }

    override fun onResume() { super.onResume(); refreshOutput(); if (permissionGranted) refreshLibrary() }
    override fun onDestroy() { if (::audioManager.isInitialized) audioManager.unregisterAudioDeviceCallback(routeCallback); controllerFuture?.let { MediaController.releaseFuture(it) }; super.onDestroy() }
}

@Composable
private fun OverPlayerApp(
    tracks: List<AudioTrack>, controller: MediaController?, selectedTab: Int, onTab: (Int) -> Unit,
    onRefresh: () -> Unit, permissionGranted: Boolean, onRequestPermission: () -> Unit,
    outputName: String, bluetoothOutput: Boolean
) {
    val context = LocalContext.current
    val store = remember { PlayerDataStore(context) }
    var favorites by remember { mutableStateOf(store.favorites()) }
    var history by remember { mutableStateOf(store.history()) }
    var playlists by remember { mutableStateOf(store.playlists()) }
    var query by remember { mutableStateOf("") }
    var showHamburgerMenu by remember { mutableStateOf(false) }
    var showPlayer by remember { mutableStateOf(false) }
    var showCreatePlaylist by remember { mutableStateOf(false) }
    var newPlaylistName by remember { mutableStateOf("") }
    var activePlaylist by remember { mutableStateOf<String?>(null) }
    var look by remember { mutableStateOf(runCatching { PlayerLook.valueOf(store.getString("player_look", "NEON")) }.getOrDefault(PlayerLook.NEON)) }
    val savedTheme = store.getString("player_theme", "Aurora")
    activePalette = playerPalettes.firstOrNull { it.name == savedTheme } ?: playerPalettes.first()
    var carMode by remember { mutableStateOf(store.getBoolean("car_mode", false) || bluetoothOutput) }
    var preset by remember { mutableStateOf(store.getString("eq_preset", "Balanced")) }
    var bass by remember { mutableFloatStateOf(store.getString("bass", "50").toFloatOrNull() ?: 50f) }
    var sleepMinutes by remember { mutableIntStateOf(0) }
    var refreshTick by remember { mutableIntStateOf(0) }
    var position by remember { mutableLongStateOf(0L) }
    var duration by remember { mutableLongStateOf(0L) }
    var isPlaying by remember { mutableStateOf(false) }
    var shuffle by remember { mutableStateOf(false) }
    var repeatMode by remember { mutableIntStateOf(Player.REPEAT_MODE_OFF) }
    val currentId = controller?.currentMediaItem?.mediaId?.toLongOrNull()
    val currentTrack = tracks.firstOrNull { it.id == currentId }
    val title = controller?.mediaMetadata?.title?.toString() ?: "Choose a track"
    val artist = controller?.mediaMetadata?.artist?.toString() ?: "Your music, your space"

    LaunchedEffect(bluetoothOutput) {
        if (bluetoothOutput) {
            carMode = true
            store.putBoolean("car_mode", true)
        } else if (!store.getBoolean("car_mode", false)) {
            carMode = false
        }
    }
    LaunchedEffect(outputName) {
        val devicePreset = store.getString("eq_profile_$outputName", store.getString("eq_preset", "Balanced"))
        preset = devicePreset
        PlaybackService.applySoundPreset(devicePreset, bass.toInt())
    }
    LaunchedEffect(currentId) {
        currentId?.let { store.addHistory(it); history = store.history() }
    }
    LaunchedEffect(controller) {
        while (true) {
            controller?.let {
                position = it.currentPosition.coerceAtLeast(0)
                duration = it.duration.takeIf { d -> d > 0 } ?: 0L
                isPlaying = it.isPlaying
                shuffle = it.shuffleModeEnabled
                repeatMode = it.repeatMode
            }
            delay(500)
        }
    }

    fun playList(items: List<AudioTrack>, start: Int = 0) {
        if (items.isEmpty()) return
        val c = controller ?: return
        val media = items.map { track ->
            MediaItem.Builder().setMediaId(track.id.toString()).setUri(track.uri)
                .setMediaMetadata(MediaMetadata.Builder().setTitle(track.title).setArtist(track.artist)
                    .setAlbumTitle(track.album).setArtworkUri(android.net.Uri.parse("content://media/external/audio/albumart/${track.albumId}" )).build()).build()
        }
        c.setMediaItems(media, start, 0L); c.prepare(); c.play()
        store.addHistory(items[start].id); history = store.history(); showPlayer = true
    }

    if (showPlayer) {
        NowPlayingScreen(
            title = title, artist = artist, track = currentTrack, playing = isPlaying, look = look,
            favorite = currentId != null && favorites.contains(currentId), position = position, duration = duration,
            shuffle = shuffle, repeatMode = repeatMode, sleepMinutes = sleepMinutes,
            onBack = { showPlayer = false }, onPlay = { if (isPlaying) controller?.pause() else controller?.play() },
            onNext = { controller?.seekToNextMediaItem(); controller?.currentMediaItem?.mediaId?.toLongOrNull()?.let { store.addHistory(it); history = store.history() } },
            onPrevious = { controller?.seekToPreviousMediaItem() },
            onSeek = { controller?.seekTo(it) },
            onFavorite = { id -> store.setFavorite(id, !favorites.contains(id)); favorites = store.favorites() },
            onShuffle = { controller?.shuffleModeEnabled = !shuffle },
            onRepeat = { controller?.repeatMode = when (repeatMode) { Player.REPEAT_MODE_OFF -> Player.REPEAT_MODE_ALL; Player.REPEAT_MODE_ALL -> Player.REPEAT_MODE_ONE; else -> Player.REPEAT_MODE_OFF } },
            onLook = { look = it; store.putString("player_look", it.name) },
            onSleep = { minutes -> sleepMinutes = minutes; if (minutes == 0) PlaybackService.cancelSleepTimer() else PlaybackService.startSleepTimer(minutes) }
        )
        return
    }

    Scaffold(containerColor = Ink, bottomBar = {
        Column {
            if (controller?.currentMediaItem != null) MiniPlayer(title, artist, isPlaying, carMode, { showPlayer = true },
                { if (isPlaying) controller.pause() else controller.play() }, { controller.seekToNextMediaItem() })
            NavigationBar(containerColor = Panel, contentColor = Color.White) {
                val labels = listOf("Library", "Favorites", "Playlists", "History", "Sound", "Theme")
                val icons = listOf(Icons.Default.LibraryMusic, Icons.Default.Favorite, Icons.Default.QueueMusic, Icons.Default.History, Icons.Default.Equalizer, Icons.Default.Palette)
                labels.forEachIndexed { index, label -> NavigationBarItem(selected = selectedTab == index, onClick = { onTab(index) }, icon = { Icon(icons[index], null) }, label = { Text(label, fontSize = 10.sp) }) }
            }
        }
    }) { padding ->
        Column(Modifier.fillMaxSize().padding(padding).padding(horizontal = 18.dp)) {
            Spacer(Modifier.height(16.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box {
                    IconButton(onClick = { showHamburgerMenu = true }) { Icon(Icons.Default.Menu, "Menu", tint = Cyan) }
                    DropdownMenu(expanded = showHamburgerMenu, onDismissRequest = { showHamburgerMenu = false }) {
                        DropdownMenuItem(text = { Text("Theme") }, leadingIcon = { Icon(Icons.Default.Palette, null) }, onClick = { showHamburgerMenu = false; onTab(5) })
                    }
                }
                Box(Modifier.size(42.dp).clip(RoundedCornerShape(13.dp)).background(Brush.linearGradient(listOf(Cyan, Color(0xFF315BFF), Violet))), contentAlignment = Alignment.Center) { Icon(Icons.Default.PlayArrow, null, tint = Color.White, modifier = Modifier.size(29.dp)) }
                Spacer(Modifier.width(10.dp)); Column { Text("OverPlayer", fontSize = 21.sp, fontWeight = FontWeight.ExtraBold); Text("PLAY • FEEL • ENJOY", color = Muted, fontSize = 9.sp, letterSpacing = 2.sp) }
                Spacer(Modifier.weight(1f)); IconButton(onClick = onRefresh) { Icon(Icons.Default.Refresh, "Refresh", tint = Cyan) }
            }
            Spacer(Modifier.height(18.dp))
            when (selectedTab) {
                0 -> {
                    Text("YOUR SOUNDTRACK", color = Cyan, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 2.sp)
                    Text("Your music.", fontSize = 29.sp, fontWeight = FontWeight.Bold)
                    Text("${tracks.size} songs on this device", color = Muted, fontSize = 13.sp)
                    Spacer(Modifier.height(12.dp))
                    OutlinedTextField(value = query, onValueChange = { query = it }, modifier = Modifier.fillMaxWidth(), placeholder = { Text("Search songs or artists") }, leadingIcon = { Icon(Icons.Default.Search, null) }, singleLine = true, shape = RoundedCornerShape(16.dp))
                    Row(Modifier.fillMaxWidth().padding(vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text("Recently added", fontWeight = FontWeight.Bold, fontSize = 17.sp); Spacer(Modifier.weight(1f))
                        TextButton(onClick = { showCreatePlaylist = true }) { Icon(Icons.Default.PlaylistAdd, null); Text("New playlist") }
                    }
                    if (!permissionGranted) EmptyState("Allow audio access", "OverPlayer needs permission to scan music stored on your device.", "Grant access", onRequestPermission)
                    else if (tracks.isEmpty()) EmptyState("No music found", "Add MP3, FLAC, WAV or other audio files, then refresh.", "Refresh", onRefresh)
                    else TrackList(tracks.filter { it.title.contains(query, true) || it.artist.contains(query, true) }, favorites, { playList(tracks, it) }, { id -> store.setFavorite(id, !favorites.contains(id)); favorites = store.favorites() }, true)
                }
                1 -> { PageHeading("Your favorites", "Songs you marked with a heart") ; TrackList(tracks.filter { favorites.contains(it.id) }, favorites, { playList(tracks.filter { favorites.contains(it.id) }, it) }, { id -> store.setFavorite(id, false); favorites = store.favorites() }, false) }
                2 -> {
                    PageHeading("Your playlists", "Create and keep your own collections")
                    Button(onClick = { showCreatePlaylist = true }, colors = ButtonDefaults.buttonColors(containerColor = Violet)) { Icon(Icons.Default.Add, null); Text("Create playlist") }
                    LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp), contentPadding = PaddingValues(vertical = 10.dp)) {
                        items(playlists.keys.toList(), key = { it }) { name ->
                            Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(Panel).padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.QueueMusic, null, tint = Cyan); Spacer(Modifier.width(10.dp)); Column(Modifier.weight(1f)) { Text(name, fontWeight = FontWeight.Bold); Text("${playlists[name]?.size ?: 0} tracks", color = Muted, fontSize = 11.sp) }
                                IconButton(onClick = { playList(tracks.filter { playlists[name]?.contains(it.id) == true }) }) { Icon(Icons.Default.PlayArrow, "Play playlist", tint = Cyan) }
                                IconButton(onClick = { store.deletePlaylist(name); playlists = store.playlists() }) { Icon(Icons.Default.DeleteOutline, "Delete playlist", tint = Muted) }
                            }
                        }
                    }
                }
                3 -> { PageHeading("Recently played", "Your latest listening history"); val recent = history.mapNotNull { id -> tracks.firstOrNull { it.id == id } }; TrackList(recent, favorites, { playList(recent, it) }, { id -> store.setFavorite(id, !favorites.contains(id)); favorites = store.favorites() }, false) }
                4 -> SettingsScreen(
                    preset = preset, bass = bass, carMode = carMode, bluetoothOutput = bluetoothOutput, outputName = outputName,
                    onPreset = { preset = it; store.putString("eq_preset", it); store.putString("eq_profile_$outputName", it); PlaybackService.applySoundPreset(it, bass.toInt()) },
                    onBass = { bass = it; store.putString("bass", it.toInt().toString()); PlaybackService.applySoundPreset(preset, it.toInt()) },
                    onCarMode = { carMode = it; store.putBoolean("car_mode", it) },
                    onSleep = { sleepMinutes = it; if (it == 0) PlaybackService.cancelSleepTimer() else PlaybackService.startSleepTimer(it) }
                )
                else -> ThemeScreen(activePalette.name) { palette -> activePalette = palette; store.putString("player_theme", palette.name) }
            }
        }
    }

    if (showCreatePlaylist) {
        AlertDialog(onDismissRequest = { showCreatePlaylist = false }, title = { Text("Create playlist") },
            text = { OutlinedTextField(value = newPlaylistName, onValueChange = { newPlaylistName = it }, label = { Text("Playlist name") }, singleLine = true) },
            confirmButton = { TextButton(onClick = { val name = newPlaylistName.trim(); if (name.isNotEmpty()) { store.savePlaylist(name, tracks.map { it.id }); playlists = store.playlists(); newPlaylistName = ""; showCreatePlaylist = false } }) { Text("Create") } },
            dismissButton = { TextButton(onClick = { showCreatePlaylist = false }) { Text("Cancel") } })
    }
}

@Composable private fun PageHeading(title: String, subtitle: String) { Text(title, fontSize = 27.sp, fontWeight = FontWeight.Bold); Text(subtitle, color = Muted, fontSize = 13.sp); Spacer(Modifier.height(12.dp)) }

@Composable private fun TrackList(tracks: List<AudioTrack>, favorites: Set<Long>, onPlay: (Int) -> Unit, onFavorite: (Long) -> Unit, showFavorite: Boolean) {
    LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp), contentPadding = PaddingValues(bottom = 12.dp)) {
        items(tracks, key = { it.id }) { track ->
            Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(15.dp)).background(Panel).clickable { onPlay(tracks.indexOf(track)) }.padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
                AsyncImage(model = "content://media/external/audio/albumart/${track.albumId}", contentDescription = "Album art", modifier = Modifier.size(48.dp).clip(RoundedCornerShape(11.dp)))
                Spacer(Modifier.width(11.dp)); Column(Modifier.weight(1f)) { Text(track.title, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis); Text(track.artist, color = Muted, fontSize = 12.sp, maxLines = 1) }
                if (showFavorite) IconButton(onClick = { onFavorite(track.id) }) { Icon(if (favorites.contains(track.id)) Icons.Default.Favorite else Icons.Default.FavoriteBorder, "Favorite", tint = if (favorites.contains(track.id)) Color(0xFFFF5C8A) else Muted) }
                Icon(Icons.Default.PlayCircle, null, tint = Cyan, modifier = Modifier.size(27.dp))
            }
        }
    }
}

@Composable private fun MiniPlayer(title: String, artist: String, playing: Boolean, carMode: Boolean, onOpen: () -> Unit, onPlay: () -> Unit, onNext: () -> Unit) {
    Row(Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = if (carMode) 10.dp else 7.dp).clip(RoundedCornerShape(16.dp)).background(Brush.horizontalGradient(activePalette.gradient)).clickable(onClick = onOpen).padding(horizontal = 12.dp, vertical = if (carMode) 13.dp else 8.dp), verticalAlignment = Alignment.CenterVertically) {
        Icon(if (carMode) Icons.Default.DirectionsCar else Icons.Default.GraphicEq, null, tint = Cyan, modifier = Modifier.size(25.dp)); Spacer(Modifier.width(9.dp))
        Column(Modifier.weight(1f)) { Text(title, fontWeight = FontWeight.SemiBold, maxLines = 1, fontSize = 12.sp); Text(artist, color = Muted, fontSize = 10.sp, maxLines = 1) }
        IconButton(onClick = onPlay, modifier = Modifier.size(if (carMode) 54.dp else 42.dp)) { Icon(if (playing) Icons.Default.PauseCircleFilled else Icons.Default.PlayCircleFilled, null, tint = Cyan, modifier = Modifier.size(if (carMode) 44.dp else 30.dp)) }
        IconButton(onClick = onNext) { Icon(Icons.Default.SkipNext, null) }
    }
}

@Composable private fun NowPlayingScreen(
    title: String, artist: String, track: AudioTrack?, playing: Boolean, look: PlayerLook, favorite: Boolean,
    position: Long, duration: Long, shuffle: Boolean, repeatMode: Int, sleepMinutes: Int,
    onBack: () -> Unit, onPlay: () -> Unit, onNext: () -> Unit, onPrevious: () -> Unit, onSeek: (Long) -> Unit,
    onFavorite: (Long) -> Unit, onShuffle: () -> Unit, onRepeat: () -> Unit, onLook: (PlayerLook) -> Unit, onSleep: (Int) -> Unit
) {
    var sleepDialog by remember { mutableStateOf(false) }
    val accent = Cyan
    val bg = activePalette.gradient + Ink
    Column(Modifier.fillMaxSize().background(Brush.verticalGradient(bg)).padding(horizontal = 20.dp, vertical = 10.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) { IconButton(onClick = onBack) { Icon(Icons.Default.KeyboardArrowDown, "Back", tint = Color.White, modifier = Modifier.size(32.dp)) }; Spacer(Modifier.weight(1f)); Text("NOW PLAYING", color = accent, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 2.sp); Spacer(Modifier.weight(1f)); IconButton(onClick = { sleepDialog = true }) { Icon(Icons.Default.Timer, "Sleep timer", tint = Color.White) } }
        Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
            when (look) {
                PlayerLook.NEON -> Box(Modifier.fillMaxWidth(.82f).aspectRatio(1f).clip(RoundedCornerShape(30.dp)).background(Brush.linearGradient(listOf(Color(0xFF32206B), Color(0xFF123D59)))), contentAlignment = Alignment.Center) { AlbumOrIcon(track, accent) }
                PlayerLook.MINIMAL -> Box(Modifier.fillMaxWidth(.78f).aspectRatio(1f).clip(RoundedCornerShape(8.dp)).background(Color(0xFF242832)), contentAlignment = Alignment.Center) { AlbumOrIcon(track, accent) }
                PlayerLook.VINYL -> VinylArtwork(accent, track)
                PlayerLook.WAVE -> WaveArtwork(accent)
                PlayerLook.AURORA -> Box(Modifier.fillMaxWidth(.84f).aspectRatio(1f).clip(RoundedCornerShape(36.dp)).background(Brush.linearGradient(listOf(Color(0xFF075B59), Color(0xFF26336C), Color(0xFF6A286B)))), contentAlignment = Alignment.Center) { AlbumOrIcon(track, accent) }
            }
        }
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) { Column(Modifier.weight(1f)) { Text(title, fontSize = 22.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis); Text(artist, color = Muted, fontSize = 13.sp, maxLines = 1) }; if (track != null) IconButton(onClick = { onFavorite(track.id) }) { Icon(if (favorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder, "Favorite", tint = if (favorite) Color(0xFFFF5C8A) else accent) } }
        Slider(value = if (duration > 0) position.toFloat().coerceIn(0f, duration.toFloat()) else 0f, onValueChange = { onSeek(it.toLong()) }, valueRange = 0f..(duration.coerceAtLeast(1).toFloat()), colors = SliderDefaults.colors(thumbColor = accent, activeTrackColor = accent))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) { Text(formatTime(position), color = Muted, fontSize = 10.sp); Text(formatTime(duration), color = Muted, fontSize = 10.sp) }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly, verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onShuffle) { Icon(Icons.Default.Shuffle, "Shuffle", tint = if (shuffle) accent else Muted) }
            IconButton(onClick = onPrevious) { Icon(Icons.Default.SkipPrevious, "Previous", tint = Color.White, modifier = Modifier.size(34.dp)) }
            IconButton(onClick = onPlay, modifier = Modifier.size(66.dp).clip(CircleShape).background(accent)) { Icon(if (playing) Icons.Default.Pause else Icons.Default.PlayArrow, "Play pause", tint = Ink, modifier = Modifier.size(40.dp)) }
            IconButton(onClick = onNext) { Icon(Icons.Default.SkipNext, "Next", tint = Color.White, modifier = Modifier.size(34.dp)) }
            IconButton(onClick = onRepeat) { Icon(if (repeatMode == Player.REPEAT_MODE_ONE) Icons.Default.RepeatOne else Icons.Default.Repeat, "Repeat", tint = if (repeatMode != Player.REPEAT_MODE_OFF) accent else Muted) }
        }
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) { Text("PLAYER THEMES", color = Muted, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.5.sp); Spacer(Modifier.weight(1f)); Text(if (sleepMinutes > 0) "Sleep: ${sleepMinutes}m" else "Sleep timer", color = Muted, fontSize = 10.sp) }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) { PlayerLook.values().forEach { item -> Column(Modifier.weight(1f).clip(RoundedCornerShape(10.dp)).background(if (item == look) accent.copy(alpha = .18f) else Color.White.copy(alpha = .06f)).clickable { onLook(item) }.padding(vertical = 8.dp), horizontalAlignment = Alignment.CenterHorizontally) { Box(Modifier.size(12.dp).clip(CircleShape).background(when (item) { PlayerLook.NEON -> Cyan; PlayerLook.MINIMAL -> Color.LightGray; PlayerLook.VINYL -> Color(0xFFFFC078); PlayerLook.WAVE -> Color(0xFF55B8FF); PlayerLook.AURORA -> Color(0xFF73F2C3) })); Text(item.title, fontSize = 9.sp, color = if (item == look) accent else Color.White) } } }
    }
    if (sleepDialog) AlertDialog(onDismissRequest = { sleepDialog = false }, title = { Text("Sleep timer") }, text = { Column { Text("Pause playback after:"); listOf(0, 15, 30, 45, 60, 90).forEach { m -> TextButton(onClick = { onSleep(m); sleepDialog = false }) { Text(if (m == 0) "Off / Cancel timer" else "$m minutes") } } } }, confirmButton = { TextButton(onClick = { sleepDialog = false }) { Text("Close") } })
}

@Composable private fun AlbumOrIcon(track: AudioTrack?, accent: Color) { if (track != null) AsyncImage(model = "content://media/external/audio/albumart/${track.albumId}", contentDescription = "Album art", modifier = Modifier.fillMaxSize().padding(12.dp).clip(RoundedCornerShape(22.dp))) else Icon(Icons.Default.GraphicEq, null, tint = accent, modifier = Modifier.size(90.dp)) }

@Composable private fun VinylArtwork(accent: Color, track: AudioTrack?) {
    val transition = rememberInfiniteTransition(label = "vinyl"); val rotation by transition.animateFloat(0f, 360f, infiniteRepeatable(tween(9000, easing = LinearEasing), RepeatMode.Restart), label = "rotation")
    Box(Modifier.fillMaxWidth(.82f).aspectRatio(1f), contentAlignment = Alignment.Center) { Box(Modifier.fillMaxWidth(.94f).aspectRatio(1f).rotate(rotation).clip(CircleShape).background(Brush.radialGradient(listOf(Color(0xFF424242), Color(0xFF090909), Color(0xFF292929), Color(0xFF050505)))), contentAlignment = Alignment.Center) { Box(Modifier.fillMaxWidth(.40f).aspectRatio(1f).clip(CircleShape).background(accent), contentAlignment = Alignment.Center) { if (track != null) AsyncImage(model = "content://media/external/audio/albumart/${track.albumId}", contentDescription = "Album", modifier = Modifier.fillMaxSize().padding(3.dp).clip(CircleShape)) else Box(Modifier.size(8.dp).clip(CircleShape).background(Color.Black)) } } }
}

@Composable
private fun WaveArtwork(accent: Color) {
    val heights = listOf(40, 75, 110, 58, 140, 88, 122, 52, 100, 68, 132, 44, 90)
    Row(Modifier.fillMaxWidth(.88f).height(210.dp), horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
        heights.forEach { h ->
            Box(Modifier.padding(horizontal = 3.dp).width(8.dp).height(h.dp).clip(CircleShape)
                .background(Brush.verticalGradient(listOf(Violet, accent, Color(0xFF245C91)))))
        }
    }
}

@Composable private fun SettingsScreen(preset: String, bass: Float, carMode: Boolean, bluetoothOutput: Boolean, outputName: String, onPreset: (String) -> Unit, onBass: (Float) -> Unit, onCarMode: (Boolean) -> Unit, onSleep: (Int) -> Unit) {
    var timer by remember { mutableIntStateOf(0) }
    Column(Modifier.fillMaxWidth()) {
        PageHeading("Sound & settings", "Audio tuning, Bluetooth and driving mode")
        Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(Panel).padding(14.dp), verticalAlignment = Alignment.CenterVertically) { Icon(Icons.Default.BluetoothAudio, null, tint = Cyan); Spacer(Modifier.width(10.dp)); Column(Modifier.weight(1f)) { Text(if (bluetoothOutput) outputName else "Phone speaker", fontWeight = FontWeight.Bold); Text(if (bluetoothOutput) "Bluetooth audio route detected" else "No Bluetooth audio route", color = Muted, fontSize = 11.sp) }; Icon(if (bluetoothOutput) Icons.Default.CheckCircle else Icons.Default.Info, null, tint = if (bluetoothOutput) Cyan else Muted) }
        Spacer(Modifier.height(12.dp))
        Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(Panel).clickable { onCarMode(!carMode) }.padding(14.dp), verticalAlignment = Alignment.CenterVertically) { Icon(Icons.Default.DirectionsCar, null, tint = Cyan); Spacer(Modifier.width(10.dp)); Column(Modifier.weight(1f)) { Text("Car mode", fontWeight = FontWeight.Bold); Text("Larger controls and driving profile", color = Muted, fontSize = 11.sp) }; Switch(checked = carMode, onCheckedChange = onCarMode) }
        Spacer(Modifier.height(18.dp)); Text("EQUALIZER PRESET", color = Cyan, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.5.sp)
        listOf("Balanced", "Bass Boost", "Vocal", "Classical", "Electronic").forEach { name -> Row(Modifier.fillMaxWidth().padding(vertical = 3.dp).clip(RoundedCornerShape(12.dp)).background(Panel).clickable { onPreset(name) }.padding(13.dp), verticalAlignment = Alignment.CenterVertically) { Text(name, Modifier.weight(1f)); if (preset == name) Icon(Icons.Default.CheckCircle, null, tint = Cyan) } }
        Spacer(Modifier.height(14.dp)); Text("Bass boost", fontWeight = FontWeight.SemiBold); Slider(value = bass, onValueChange = onBass, valueRange = 0f..100f, colors = SliderDefaults.colors(thumbColor = Cyan, activeTrackColor = Cyan)); Text("${bass.toInt()}%", color = Muted, fontSize = 11.sp)
        Spacer(Modifier.height(16.dp)); Text("SLEEP TIMER", color = Cyan, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.5.sp)
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) { listOf(0, 15, 30, 45, 60).forEach { m -> FilterChip(selected = timer == m, onClick = { timer = m; onSleep(m) }, label = { Text(if (m == 0) "Off" else "${m}m") }) } }
        Spacer(Modifier.height(18.dp)); Text("Bluetooth profiles", fontWeight = FontWeight.Bold); Text("Current output: $outputName. Audio preset selection is saved locally; automatic per-device profile switching and vehicle detection depend on Android routing information and may vary by phone manufacturer.", color = Muted, fontSize = 11.sp)
        Spacer(Modifier.height(12.dp)); Text("Supported local formats depend on Android's media codecs. The app scans device audio and plays it with Media3.", color = Muted, fontSize = 11.sp)
    }
}


@Composable private fun ThemeScreen(selected: String, onSelect: (PlayerPalette) -> Unit) {
    PageHeading("Choose your vibe", "Personalize your OverPlayer")
    LazyColumn(verticalArrangement = Arrangement.spacedBy(9.dp), contentPadding = PaddingValues(bottom = 18.dp)) {
        items(playerPalettes, key = { it.name }) { palette ->
            Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(palette.panel).clickable { onSelect(palette) }.padding(13.dp), verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(48.dp).clip(RoundedCornerShape(13.dp)).background(Brush.linearGradient(listOf(palette.accent, palette.secondary))))
                Spacer(Modifier.width(13.dp))
                Column(Modifier.weight(1f)) { Text(palette.name, color = Color.White, fontWeight = FontWeight.Bold); Text("Dark gradient theme", color = palette.muted, fontSize = 11.sp) }
                if (selected == palette.name) Icon(Icons.Default.CheckCircle, "Selected", tint = palette.accent)
            }
        }
    }
}

@Composable private fun EmptyState(title: String, description: String, action: String, onAction: () -> Unit) { Column(Modifier.fillMaxWidth().padding(top = 28.dp).clip(RoundedCornerShape(22.dp)).background(Panel).padding(22.dp), horizontalAlignment = Alignment.CenterHorizontally) { Icon(Icons.Default.LibraryMusic, null, tint = Violet, modifier = Modifier.size(40.dp)); Spacer(Modifier.height(10.dp)); Text(title, fontSize = 18.sp, fontWeight = FontWeight.Bold); Text(description, color = Muted, fontSize = 12.sp); Spacer(Modifier.height(12.dp)); Button(onClick = onAction) { Text(action) } } }
private fun formatTime(ms: Long): String { val seconds = (ms / 1000).coerceAtLeast(0); return "%d:%02d".format(seconds / 60, seconds % 60) }
