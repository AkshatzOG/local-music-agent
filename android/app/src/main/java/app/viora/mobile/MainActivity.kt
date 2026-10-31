package app.viora.mobile

import android.Manifest
import android.content.ContentUris
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.provider.MediaStore
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import app.viora.mobile.data.VioraStore
import app.viora.mobile.playback.VioraPlaybackService
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

data class LocalTrack(val id: Long, val uri: String, val title: String, val artist: String, val duration: Long)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        VioraStore(this).writableDatabase.close()
        setContent { VioraApp() }
    }
}

@Composable
private fun VioraApp() {
    val context = LocalContext.current
    var page by remember { mutableStateOf("Home") }
    var tracks by remember { mutableStateOf(emptyList<LocalTrack>()) }
    var query by remember { mutableStateOf("") }
    var playing by remember { mutableStateOf<LocalTrack?>(null) }
    var layout by remember { mutableStateOf(context.getSharedPreferences("viora", 0).getString("layout", "Viora") ?: "Viora") }
    var layoutMenu by remember { mutableStateOf(false) }
    val audioPermission = if (Build.VERSION.SDK_INT >= 33) Manifest.permission.READ_MEDIA_AUDIO else Manifest.permission.READ_EXTERNAL_STORAGE
    var hasPermission by remember { mutableStateOf(ContextCompat.checkSelfPermission(context, audioPermission) == PackageManager.PERMISSION_GRANTED) }
    val requestPermission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted -> hasPermission = granted }

    LaunchedEffect(hasPermission) {
        if (hasPermission) tracks = withContext(Dispatchers.IO) { readDeviceTracks(context) }
    }
    val accent = when { layout.startsWith("Spotify") -> Color(0xFF1ED760); layout.startsWith("YouTube") -> Color(0xFFFF334F); layout.startsWith("Apple") -> Color(0xFFFA354C); else -> Color(0xFF9B83FF) }
    MaterialTheme(colorScheme = darkColorScheme(primary = accent, background = Color(0xFF090A0F), surface = Color(0xFF171821))) {
        Scaffold(containerColor = Color(0xFF090A0F), bottomBar = {
            NavigationBar(containerColor = Color(0xFF111219)) {
                listOf("Home", "Search", "Library", "Settings").forEach { tab ->
                    NavigationBarItem(selected = page == tab, onClick = { page = tab }, icon = { Text(when(tab){"Home"->"⌂";"Search"->"⌕";"Library"->"♫";else->"⚙"}) }, label = { Text(tab) })
                }
            }
        }) { padding ->
            Column(Modifier.fillMaxSize().padding(padding).padding(horizontal = 18.dp)) {
                Row(Modifier.fillMaxWidth().padding(top = 18.dp, bottom = 14.dp), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) { Text("viora", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold); Text("Find your next feeling", color = Color(0xFFAAAAB5)) }
                    Box {
                        TextButton(onClick = { layoutMenu = true }) { Text(layout, color = Color(0xFFDAD6FF)) }
                        DropdownMenu(expanded = layoutMenu, onDismissRequest = { layoutMenu = false }) {
                            listOf("Viora", "Spotify-inspired", "YouTube Music-inspired", "Apple Music-inspired").forEach { option ->
                                DropdownMenuItem(text = { Text(option) }, onClick = { layout = option; context.getSharedPreferences("viora", 0).edit().putString("layout", option).apply(); layoutMenu = false })
                            }
                        }
                    }
                }
                when(page) {
                    "Home" -> {
                        val isApple = layout.startsWith("Apple")
                        val isYoutube = layout.startsWith("YouTube")
                        val title = when { isApple -> "Listen Now"; isYoutube -> "Your music"; layout.startsWith("Spotify") -> "Good evening"; else -> "Made for you" }
                        Text(title, style=MaterialTheme.typography.headlineSmall, fontWeight=FontWeight.Bold)
                        Text(when { isApple -> "A personal space for the music you love."; isYoutube -> "Play it again or find a new sound."; layout.startsWith("Spotify") -> "Your library, ready to play."; else -> "Your music stays on this device." }, color=Color(0xFFAAAAB5), modifier=Modifier.padding(top=4.dp,bottom=14.dp))
                        if (isYoutube) Row(horizontalArrangement=Arrangement.spacedBy(8.dp), modifier=Modifier.padding(bottom=10.dp)) { listOf("Chill","Energy","Focus").forEach { AssistChip(onClick={query=it;page="Search"},label={Text(it)}) } }
                        if (!hasPermission) Button(onClick={ requestPermission.launch(audioPermission) }) { Text("Choose music on this device") }
                        if (tracks.isEmpty() && hasPermission) EmptyPanel("No audio found yet", "Add music to this device or choose a folder from the library.")
                        val homeTracks = when { layout.startsWith("Spotify") -> tracks.sortedByDescending { it.title }.take(8); isYoutube -> tracks.takeLast(8).reversed(); else -> tracks.take(8) }
                        Text(when { isApple -> "Recently added"; isYoutube -> "Listen again"; layout.startsWith("Spotify") -> "Recently played"; else -> "On this device" },fontWeight=FontWeight.SemiBold,modifier=Modifier.padding(top=8.dp))
                        TrackList(homeTracks, onPlay={ track -> playing=track; playTrack(context,track) })
                    }
                    "Search" -> {
                        OutlinedTextField(value=query,onValueChange={query=it},modifier=Modifier.fillMaxWidth(),label={Text("Search music on this device")},singleLine=true)
                        TrackList(tracks.filter { it.title.contains(query,true)||it.artist.contains(query,true) }, onPlay={track->playing=track;playTrack(context,track)})
                    }
                    "Library" -> {
                        Text("On this device",style=MaterialTheme.typography.headlineSmall,fontWeight=FontWeight.Bold)
                        Text("Audio files found on your phone",color=Color(0xFFAAAAB5),modifier=Modifier.padding(bottom=12.dp))
                        if (!hasPermission) Button(onClick={requestPermission.launch(audioPermission)}) { Text("Allow music access") }
                        TrackList(tracks,onPlay={track->playing=track;playTrack(context,track)})
                    }
                    else -> {
                        Text("Settings",style=MaterialTheme.typography.headlineSmall,fontWeight=FontWeight.Bold)
                        EmptyPanel("Your data is local", "Viora’s Android profile and library are stored on this phone. The interface switcher is in the header.")
                        Text("Interface: $layout",modifier=Modifier.clickable { layout=when(layout){"Viora"->"Spotify style";"Spotify style"->"YouTube style";"YouTube style"->"Apple style";else->"Viora"} }.padding(12.dp))
                    }
                }
                Spacer(Modifier.weight(1f))
                PlayerBar(playing, onPause={serviceAction(context,VioraPlaybackService.ACTION_PAUSE)}, onResume={serviceAction(context,VioraPlaybackService.ACTION_RESUME)}, onStop={serviceAction(context,VioraPlaybackService.ACTION_STOP);playing=null})
            }
        }
    }
}

@Composable private fun TrackList(items: List<LocalTrack>, onPlay: (LocalTrack)->Unit) {
    LazyColumn(verticalArrangement=Arrangement.spacedBy(8.dp),contentPadding=PaddingValues(vertical=8.dp)) {
        items(items,key={it.id}) { t -> Row(Modifier.fillMaxWidth().background(Color(0xFF171821),RoundedCornerShape(14.dp)).clickable{onPlay(t)}.padding(13.dp),verticalAlignment=Alignment.CenterVertically) { Column(Modifier.weight(1f)){Text(t.title,maxLines=1,fontWeight=FontWeight.SemiBold);Text(t.artist.ifBlank{"Unknown artist"},color=Color(0xFFAAAAB5),maxLines=1)};Text("▶",color=Color(0xFFB7A6FF),modifier=Modifier.padding(horizontal=8.dp)) } }
    }
}

@Composable private fun PlayerBar(track: LocalTrack?,onPause:()->Unit,onResume:()->Unit,onStop:()->Unit) {
    if(track==null){EmptyPanel("Nothing playing", "Choose an audio file to start listening.");return}
    Row(Modifier.fillMaxWidth().padding(vertical=10.dp).background(Color(0xFF191A23),RoundedCornerShape(16.dp)).padding(12.dp),verticalAlignment=Alignment.CenterVertically) {
        Column(Modifier.weight(1f)){Text(track.title,maxLines=1,fontWeight=FontWeight.SemiBold);Text(track.artist,color=Color(0xFFAAAAB5),maxLines=1)}
        Text("Ⅱ",Modifier.clickable{onPause()}.padding(10.dp),color=Color.White)
        Text("×",Modifier.clickable{onStop()}.padding(10.dp),color=Color(0xFFFF9DAA))
    }
}

@Composable private fun EmptyPanel(title:String,body:String){Column(Modifier.fillMaxWidth().padding(vertical=10.dp).background(Color(0xFF171821),RoundedCornerShape(16.dp)).padding(18.dp)){Text(title,fontWeight=FontWeight.Bold);Text(body,color=Color(0xFFAAAAB5),modifier=Modifier.padding(top=5.dp))}}

private fun readDeviceTracks(context: android.content.Context): List<LocalTrack> {
    val collection = if (Build.VERSION.SDK_INT >= 29) MediaStore.Audio.Media.getContentUri(MediaStore.VOLUME_EXTERNAL) else MediaStore.Audio.Media.EXTERNAL_CONTENT_URI
    val projection = arrayOf(MediaStore.Audio.Media._ID,MediaStore.Audio.Media.TITLE,MediaStore.Audio.Media.ARTIST,MediaStore.Audio.Media.DURATION)
    val selection = "${MediaStore.Audio.Media.IS_MUSIC} != 0"
    val result = mutableListOf<LocalTrack>()
    context.contentResolver.query(collection,projection,selection,null,"${MediaStore.Audio.Media.TITLE} COLLATE NOCASE ASC")?.use { cursor ->
        val id=cursor.getColumnIndexOrThrow(MediaStore.Audio.Media._ID);val title=cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.TITLE);val artist=cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.ARTIST);val duration=cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.DURATION)
        while(cursor.moveToNext()){val trackId=cursor.getLong(id);result+=LocalTrack(trackId,ContentUris.withAppendedId(collection,trackId).toString(),cursor.getString(title)?:"Unknown track",cursor.getString(artist)?:"",cursor.getLong(duration))}
    }
    return result
}

private fun playTrack(context: android.content.Context,t:LocalTrack){val i=Intent(context,VioraPlaybackService::class.java).setAction(VioraPlaybackService.ACTION_PLAY).putExtra(VioraPlaybackService.EXTRA_URI,t.uri).putExtra(VioraPlaybackService.EXTRA_TITLE,t.title).putExtra(VioraPlaybackService.EXTRA_ARTIST,t.artist);ContextCompat.startForegroundService(context,i)}
private fun serviceAction(context:android.content.Context,action:String){context.startService(Intent(context,VioraPlaybackService::class.java).setAction(action))}
