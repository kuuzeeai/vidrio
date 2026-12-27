package com.ios.safari.ui

import androidx.compose.material3.LocalTextStyle
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.TextUnit

/** Material's Text, showing the app's own English texts in Spanish. */
@Composable
fun Text(
    text: String,
    modifier: Modifier = Modifier,
    color: Color = Color.Unspecified,
    fontSize: TextUnit = TextUnit.Unspecified,
    fontStyle: FontStyle? = null,
    fontWeight: FontWeight? = null,
    fontFamily: FontFamily? = null,
    letterSpacing: TextUnit = TextUnit.Unspecified,
    textDecoration: TextDecoration? = null,
    textAlign: TextAlign? = null,
    lineHeight: TextUnit = TextUnit.Unspecified,
    overflow: TextOverflow = TextOverflow.Clip,
    softWrap: Boolean = true,
    maxLines: Int = Int.MAX_VALUE,
    minLines: Int = 1,
    style: TextStyle = LocalTextStyle.current
) = androidx.compose.material3.Text(
    text = es(text), modifier = modifier, color = color, fontSize = fontSize, fontStyle = fontStyle,
    fontWeight = fontWeight, fontFamily = fontFamily, letterSpacing = letterSpacing,
    textDecoration = textDecoration, textAlign = textAlign, lineHeight = lineHeight, overflow = overflow,
    softWrap = softWrap, maxLines = maxLines, minLines = minLines, style = style
)

private val words = """
Start Page=Inicio
Switch Tab Groups=Cambiar grupo
Private=Privado
Move to Tab Group=Mover a grupo
New Tab Group=Nuevo grupo
Ask Assistant=Preguntar al asistente
Voice Search=Búsqueda por voz
Name=Nombre
Save=Guardar
Cancel=Cancelar
Close All Tabs=Cerrar todas las pestañas
Close This Tab=Cerrar esta pestaña
New Private Tab=Nueva pestaña privada
New Tab=Nueva pestaña
Organise Tabs=Organizar pestañas
Automatically=Automáticamente
Never=Nunca
Automatically Create Topics=Crear temas automáticamente
Vidrio groups related tabs into topics.=Vidrio agrupa las pestañas relacionadas en temas.
Manage Tab Groups=Administrar grupos
Select Tabs=Seleccionar pestañas
Arrange Tabs By=Ordenar pestañas por
Arrange Tabs By Title=Ordenar por título
Arrange Tabs By Website=Ordenar por sitio
Copy Link=Copiar enlace
Add Bookmark for Tab=Añadir marcador
Search Tabs=Buscar pestañas
Private Browsing=Navegación privada
Recently Viewed=Visto recientemente
Move Tab=Mover pestaña
Pin Tab=Fijar pestaña
Unpin Tab=Desfijar pestaña
Duplicate Tab=Duplicar pestaña
Close Tab=Cerrar pestaña
Close Other Tabs=Cerrar las demás
Private Browsing is Locked=Navegación privada bloqueada
Unlock with biometrics or device credentials to view your private tabs.=Desbloquea con tu huella o PIN para ver las pestañas privadas.
Unlock=Desbloquear
Switch to Tabs=Ir a las pestañas
Vidrio won’t remember the pages you visited, your search history, or your AutoFill information after you close a tab. Known trackers are automatically blocked from loading.=Al cerrar una pestaña, Vidrio no recordará las páginas, búsquedas ni datos de autorrelleno. Los rastreadores conocidos se bloquean.
Add=Añadir
Privacy Report=Informe de privacidad
Frequently Visited=Más visitados
Suggestions=Sugerencias
Reading List=Lista de lectura
Show All=Ver todo
Show Less=Ver menos
Recently Closed Tabs=Pestañas cerradas
Recently Closed=Cerradas recientemente
Recently Saved=Guardado recientemente
Edit=Editar
Favorites=Favoritos
Favourites=Favoritos
Bookmark=Marcador
Bookmarks=Marcadores
History=Historial
Folders=Carpetas
Topics=Temas
Resume Browsing=Seguir navegando
No browsing history yet.=Aún no hay historial.
No saved pages yet.=Aún no hay páginas guardadas.
Pages you browse show up here.=Aquí aparecen las páginas que visites.
Add Bookmark=Añadir marcador
Clear History…=Borrar historial…
Delete Read Items=Borrar leídos
Mark All as Read=Marcar todo como leído
Open=Abrir
Open in New Tab=Abrir en pestaña nueva
Open in Background=Abrir en segundo plano
Open in Private=Abrir en privado
Open in Tab Group=Abrir en grupo
Download Linked File=Descargar archivo
Share=Compartir
Add to Reading List=Añadir a lista de lectura
Save Image=Guardar imagen
Paste and Go=Pegar e ir
Recent Searches=Búsquedas recientes
Find on page=Buscar en la página
Find on Page=Buscar en la página
Find=Buscar
Hide=Ocultar
Done=Listo
OK=Aceptar
Close=Cerrar
Delete=Borrar
Clear=Borrar
Copy=Copiar
About=Acerca de
General=General
Search=Buscar
Search Engine=Buscador
Search Engine Suggestions=Sugerencias del buscador
Passwords=Contraseñas
Downloads=Descargas
Appearance=Apariencia
App Icon=Icono de la app
Top=Arriba
Bottom=Abajo
Compact=Compacto
Vertical=Vertical
Tinted=Tintado
Glass Style=Estilo del vidrio
Liquid Glass & Appearance=Vidrio y apariencia
Real-Time Glass Blur=Desenfoque en tiempo real
Blur Inside Pop-ups=Desenfoque en ventanas
Blur behind bars and buttons. Android 12 and later=Desenfoca detrás de barras y botones. Android 12 o superior
Menus and alerts. Android 12 and later=Menús y avisos. Android 12 o superior
Ad & Tracker Blocker=Bloqueador de anuncios y rastreadores
Block Ads & Pop-ups=Bloquear anuncios y ventanas
Block All Cookies=Bloquear todas las cookies
Block Cookie Banners=Bloquear avisos de cookies
Block Pop-ups=Bloquear ventanas emergentes
Cosmetic Ad Hiding=Ocultar huecos de anuncios
Privacy & Security=Privacidad y seguridad
Privacy & Ad Blocker Report=Informe de privacidad y bloqueo
Privacy & Ad Blocker=Privacidad y bloqueo
Privacy=Privacidad
Prevent Cross-Site Tracking=Evitar rastreo entre sitios
Upgrade HTTP to HTTPS=Usar HTTPS siempre
Require Biometric Lock for Private=Bloquear privado
Made by GadgetCue=Hecho por GadgetCue
Back=Atrás
Password=Contraseña
Website=Sitio web
User Name=Usuario
Use Strong Password=Usar contraseña segura
Copy Password=Copiar contraseña
Delete Password=Eliminar contraseña
No results.=Sin resultados.
Passwords you save while signing in show up here. They are encrypted and stay on this phone.=Las contraseñas que guardes al iniciar sesión salen aquí. Van cifradas y no salen de este teléfono.
Based on Safari for Android (MIT). An unofficial project, not made by or affiliated with Apple. Safari is a trademark of Apple Inc.=Basado en Safari for Android (MIT). Proyecto no oficial, sin relación con Apple. Safari es marca de Apple Inc.
Fingerprint / Face Unlock=Huella o rostro
Clear History and Website Data=Borrar historial y datos
Close Tabs=Cerrar pestañas
New Tab Opens With=Las pestañas nuevas abren
Homepage URL=Página principal
Customize Start Page=Personalizar inicio
Default Page Zoom=Zoom predeterminado
Page Zoom=Zoom de página
Request Desktop Website=Ver sitio de escritorio
Adaptive Dark Mode=Modo oscuro adaptable
Settings for Websites & Advanced=Sitios web y avanzado
Websites=Sitios web
All Websites=Todos los sitios
Encrypted on this phone=Cifrado en este teléfono
Vidrio Settings=Ajustes de Vidrio
Add to Home Screen=Añadir a pantalla de inicio
All Time & Website Data=Todo, con datos de sitios
The Last Hour=La última hora
Today=Hoy
Today and Yesterday=Hoy y ayer
Clear History=Borrar historial
Connection Security=Seguridad de la conexión
Certificate Details=Certificado
Issued To=Emitido para
Issuer=Emisor
Valid From=Válido desde
Expires=Vence
Delete Bookmark=Borrar marcador
Folder name=Nombre de carpeta
Font=Letra
Text Size=Tamaño del texto
Title=Título
Listen=Escuchar
Print / Save as PDF=Imprimir o guardar PDF
Print / Export PDF=Imprimir o exportar PDF
Reader Options=Opciones del lector
Share QR Code=Compartir código QR
Show in Start Page Favorites=Mostrar en favoritos
Tab Groups=Grupos de pestañas
New Empty Tab Group=Nuevo grupo vacío
Translate Website=Traducir sitio
Trackers Blocked on Page=Rastreadores bloqueados
Most Contacted Trackers=Rastreadores más frecuentes
No Downloads=Sin descargas
Files you download in Vidrio will appear here.=Aquí aparecen tus descargas.
Remove List Items=Quitar de la lista
Manually=Manualmente
After One Day=Después de un día
When Vidrio Closes=Al cerrar Vidrio
Upon Completion=Al terminar
""".trim().lines().associate { it.substringBefore('=') to it.substringAfter('=') }

private val patterns = listOf(
    Regex("""(\d+) Tabs?""") to "$1 pestañas",
    Regex("""Close All (\d+) Tabs""") to "Cerrar las $1 pestañas",
    Regex("""Close (\d+) Tabs?""") to "Cerrar $1 pestañas",
    Regex("""Copy (\d+) Links""") to "Copiar $1 enlaces",
    Regex("""Add Bookmarks for (\d+) Tabs""") to "Añadir $1 marcadores",
    Regex("""Version (.+)""") to "Versión $1"
)

fun es(text: String): String = words[text]
    ?: patterns.firstOrNull { it.first.matches(text) }?.let { it.first.replace(text, it.second) }
    ?: text
