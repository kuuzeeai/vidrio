package com.ios.safari.ui.sheets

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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.ios.safari.ui.components.ReorderColumn
import com.ios.safari.ui.components.iosBounceClick
import com.ios.safari.ui.icons.SafariGlyph
import com.ios.safari.ui.icons.SafariIcon
import com.ios.safari.ui.theme.SafariTheme
import com.ios.safari.ui.theme.SafariTypography

/** Everything that can sit in the page menu, under the headings Safari files it under. */
enum class MenuAction(val id: String, val label: String, val icon: SafariIcon, val section: String) {
    FIND("find", "Buscar en la página", SafariIcon.FindDoc, "Page"),
    ZOOM("zoom", "Zoom de página", SafariIcon.ZoomIn, "Page"),
    LISTEN("listen", "Escuchar página", SafariIcon.Waveform, "Page"),
    NOTIFY("notify", "Avisarme", SafariIcon.Bell, "Page"),
    HIDE("hide", "Ocultar distracciones", SafariIcon.EyeSlash, "Page"),
    MOVE("move", "Mover a grupo", SafariIcon.ExternalLink, "Tab Actions"),
    PIN("pin", "Fijar pestaña", SafariIcon.Pin, "Tab Actions"),
    FAVORITE("favorite", "Añadir a favoritos", SafariIcon.Star, "Tab Actions"),
    READING("reading", "Añadir a lista de lectura", SafariIcon.Glasses, "Tab Actions"),
    REPORT("report", "Informe de privacidad", SafariIcon.ShieldHalf, "Privacy & Security"),
    CONNECTION("connection", "Seguridad de la conexión", SafariIcon.Lock, "Privacy & Security"),
    REDUCE("reduce", "Reducir protecciones", SafariIcon.ShieldBan, "Privacy & Security"),
    DESKTOP("desktop", "Ver sitio de escritorio", SafariIcon.Desktop, "Website"),
    DARK("dark", "Modo oscuro adaptable", SafariIcon.HalfCircle, "Website"),
    TOOLBAR("toolbar", "Ocultar barra", SafariIcon.Shrink, "Website"),
    READER("reader", "Mostrar lector", SafariIcon.Reader, "More"),
    TRANSLATE("translate", "Traducir", SafariIcon.Translate, "More"),
    HIGHLIGHTS("highlights", "Destacados", SafariIcon.Sparkles, "More"),
    DOWNLOADS("downloads", "Descargas", SafariIcon.Download, "More"),
    HOME("home", "Añadir a pantalla de inicio", SafariIcon.HomeAdd, "More"),
    PASSWORDS("passwords", "Contraseñas", SafariIcon.Key, "More"),
    PRINT("print", "Imprimir", SafariIcon.Copy, "More"),
    SETTINGS("settings", "Ajustes", SafariIcon.Gear, "More");

    companion object {
        fun byId(id: String) = entries.firstOrNull { it.id == id }
    }
}

@Composable
fun CustomizeMenuSheetContent(favourites: List<String>, onChange: (List<String>) -> Unit, onDone: () -> Unit) {
    val colors = SafariTheme.colors
    val chosen = favourites.mapNotNull { MenuAction.byId(it) }
    Column(Modifier.fillMaxSize()) {
        Box(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp)) {
            Text("Personalizar menú", style = SafariTypography.headline, color = colors.label, modifier = Modifier.align(Alignment.Center))
            Box(
                Modifier.align(Alignment.CenterEnd).size(40.dp).clip(CircleShape).background(colors.accent).iosBounceClick(onClick = onDone),
                contentAlignment = Alignment.Center
            ) { SafariGlyph(SafariIcon.Check, Color.White, size = 20.dp, strokeWidth = 2.4f) }
        }
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp)) {
            MenuCard("Favoritos") {
                if (chosen.isEmpty()) {
                    Text("Añade acciones para tenerlas arriba en el menú.", color = colors.secondaryLabel, style = SafariTypography.footnote, modifier = Modifier.padding(16.dp))
                }
                ReorderColumn(chosen, 48.dp, onReorder = { list -> onChange(list.map { it.id }) }) { action, handle ->
                    MenuEditRow(action, added = true, onToggle = { onChange(favourites - action.id) }) {
                        Box(handle.size(40.dp), contentAlignment = Alignment.Center) {
                            SafariGlyph(SafariIcon.FilterLines, colors.tertiaryLabel, size = 18.dp)
                        }
                    }
                }
            }
            MenuAction.entries.filter { it !in chosen }.groupBy { it.section }.forEach { (section, actions) ->
                MenuCard(mapOf("Page" to "Página", "Tab Actions" to "Pestaña", "Privacy & Security" to "Privacidad y seguridad", "Website" to "Sitio web", "More" to "Más")[section] ?: section) {
                    actions.forEachIndexed { index, action ->
                        if (index > 0) HorizontalDivider(Modifier.padding(start = 86.dp), color = colors.separator)
                        MenuEditRow(action, added = false, onToggle = { onChange(favourites + action.id) })
                    }
                }
            }
            Spacer(Modifier.height(24.dp))
        }
    }
}

@Composable
private fun MenuCard(title: String, content: @Composable () -> Unit) {
    val colors = SafariTheme.colors
    Text(
        title,
        style = SafariTypography.footnote.copy(fontWeight = FontWeight.SemiBold),
        color = colors.secondaryLabel,
        modifier = Modifier.padding(start = 16.dp, top = 16.dp, bottom = 6.dp)
    )
    Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(22.dp)).background(colors.cardBackground)) { content() }
}

@Composable
private fun MenuEditRow(action: MenuAction, added: Boolean, onToggle: () -> Unit, trailing: @Composable () -> Unit = {}) {
    val colors = SafariTheme.colors
    Row(
        Modifier.fillMaxWidth().height(48.dp).padding(horizontal = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Box(
            Modifier.size(22.dp).clip(CircleShape)
                .background(if (added) colors.destructive else Color(0xFF30D158))
                .iosBounceClick(onClick = onToggle),
            contentAlignment = Alignment.Center
        ) {
            Box(Modifier.width(11.dp).height(2.dp).background(Color.White))
            if (!added) Box(Modifier.width(2.dp).height(11.dp).background(Color.White))
        }
        SafariGlyph(action.icon, colors.label, size = 18.dp)
        Text(action.label, color = colors.label, style = SafariTypography.body, maxLines = 1, modifier = Modifier.weight(1f))
        trailing()
    }
}
