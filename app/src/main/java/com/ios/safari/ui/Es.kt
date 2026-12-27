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
Ad Blocker Paused=Bloqueador en pausa
Adaptive Dark works when Dark Mode is on=El modo oscuro adaptable funciona con el modo oscuro activado
Add Favorite=Añadir favorito
Add to Favorites=Añadir a Favoritos
Added to Bookmarks=Añadido a marcadores
Added to Favorites=Añadido a Favoritos
Added to Reading List=Añadido a la lista de lectura
After One Month=Después de un mes
After One Week=Después de una semana
All sites=Todos los sitios
Allow notifications to use Notify Me=Permite las notificaciones para usar Avisarme
Allow the microphone to search by voice=Permite el micrófono para buscar por voz
Arranged by Title=Ordenadas por título
Arranged by Website=Ordenadas por sitio
Authentication required for Private Browsing=Identifícate para navegar en privado
Choose File=Elegir archivo
Cleared Recent Searches=Búsquedas recientes borradas
Close All Private Tabs=Cerrar todas las privadas
Closed all Private Tabs=Pestañas privadas cerradas
Closed all tabs=Pestañas cerradas
Could not unlock Private Tabs=No se pudo desbloquear privado
Desktop Website Requested=Sitio de escritorio solicitado
Distracting item hidden=Elemento ocultado
Edit Bookmark=Editar marcador
Flexible Feedback=Comentarios
Hide Reader=Ocultar lector
Hide Topic=Ocultar tema
Hide item?=¿Ocultar elemento?
History & Data Cleared=Historial y datos borrados
Home Screen shortcuts not supported=No se admiten accesos en la pantalla de inicio
Just now=Ahora mismo
Listen to Page is unavailable=No se puede escuchar esta página
Mobile Website Requested=Sitio móvil solicitado
Moved tab to group=Pestaña movida al grupo
New Group=Nuevo grupo
No app can show downloads=Ninguna app puede mostrar las descargas
No external app found=No hay app para abrirlo
No pages to bookmark=No hay páginas para guardar
No readable text found=No hay texto para leer
No two tabs share a topic yet=Aún no hay pestañas con un tema común
Notify Me turned off=Avisarme desactivado
Open All=Abrir todas
Open file=Abrir archivo
Passwords could not be saved=No se pudo guardar la contraseña
Paused for this website=En pausa en este sitio
Picture in Picture isn’t available=Imagen en imagen no disponible
Reader Unavailable on this page=Lector no disponible en esta página
Remove Key=Quitar clave
Remove from List=Quitar de la lista
Request Mobile Website=Ver sitio móvil
Restored hidden items=Elementos restaurados
Save Key=Guardar clave
Save and Turn On=Guardar y activar
Saved for offline reading in Vidrio.=Guardado para leer sin conexión en Vidrio.
Search Vidrio=Buscar en Vidrio
Search or enter website=Busca o escribe un sitio
Share file=Compartir archivo
Share via=Compartir con
Show Unread=Ver no leídos
Something went wrong=Algo salió mal
Start Page reset=Inicio restablecido
Stop Download=Detener descarga
Tab Actions=Acciones de pestaña
Tap items to hide=Toca lo que quieras ocultar
The file is no longer there=El archivo ya no está
Unable to open file=No se pudo abrir el archivo
Unable to share file=No se pudo compartir el archivo
Unlock to continue=Desbloquea para continuar
Updated Bookmark=Marcador actualizado
Voice search needs a connection=La búsqueda por voz necesita conexión
Voice search unavailable=Búsqueda por voz no disponible
Website issue=Problema del sitio
Wikipedia Featured=Destacado de Wikipedia
Write One Yourself=Escribirla tú
Balanced=Equilibrado
Frosted=Esmerilado
Condensed Light=Luz condensada
Aurora Mint=Aurora menta
Coral Reef=Arrecife coral
Dusk Peaks=Cumbres al atardecer
Lavender Dusk=Atardecer lavanda
Ocean Glass=Vidrio océano
Sunset Glow=Brillo del ocaso
Warm Sand=Arena cálida
Ads, pop-ups & trackers blocked in the last 7 days=Anuncios, ventanas y rastreadores bloqueados en 7 días
Connection is Not Secure (HTTP)=Conexión no segura (HTTP)
Connection is Secure (HTTPS)=Conexión segura (HTTPS)
Didn’t catch that. Tap the mic to try again=No se entendió. Toca el micrófono para reintentar
Site, or * for all sites=Sitio, o * para todos
Verify it's you=Verifica que eres tú
What should it do? For example, hide comments on this site=¿Qué debe hacer? Por ejemplo, ocultar los comentarios de este sitio
You'll be told when this page changes=Te avisaré cuando cambie esta página
Add Custom Blocked Domain=Bloquear un dominio
Ads Blocked=Anuncios bloqueados
Advertisement=Publicidad
Allow Website Tinting=Permitir color del sitio
Auto-darken light-only websites=Oscurecer sitios que solo son claros
Background Image=Imagen de fondo
Blocker paused=Bloqueador en pausa
Blocks 200+ ad networks, trackers, pop-unders, crypto-miners, and hides leftover ad banners cleanly.=Bloquea más de 200 redes de anuncios, rastreadores, ventanas ocultas y criptomineros, y esconde los huecos.
Calculator=Calculadora
Closed Tab=Pestaña cerrada
Collapse empty ad slots & sponsored widgets=Quitar huecos de anuncios y patrocinados
Compact Pill on Scroll=Encoger la barra al deslizar
Compact floats Back, Address Pill, and All Tabs as separate Liquid Glass bubbles. Vertical stacks tabs on the left edge.=Compacta separa Atrás, la dirección y las pestañas en burbujas. Vertical apila las pestañas a la izquierda.
Credits=Créditos
Custom blocked domain=Dominio bloqueado
Describe Extension=Describir extensión
Enter a name for this group.=Escribe un nombre para este grupo.
Extensions=Extensiones
Group Name (e.g. Travel)=Nombre del grupo (p. ej. Viajes)
Hide Items=Ocultar elementos
Hide common GDPR / consent pop-ups=Ocultar avisos de cookies
Highlights=Destacados
Installed=Instaladas
Key sentences picked on this phone.=Frases clave elegidas en este teléfono.
Listening to Page=Escuchando la página
Location=Ubicación
Open as Web App=Abrir como app web
Read the code before you turn it on. It runs inside the pages you visit.=Lee el código antes de activarlo. Se ejecuta dentro de las páginas que visitas.
Reading the page...=Leyendo la página...
Reset to Defaults=Restablecer
Resume=Reanudar
Slide left for ultra-clear Liquid Glass refraction, or right for frosted legibility.=Izquierda: vidrio más transparente. Derecha: más esmerilado y legible.
Switch to Tab=Ir a la pestaña
Tabs Layout (iOS 27.3)=Disposición de pestañas
There isn't enough text here to summarize.=No hay suficiente texto para resumir.
Top Hit=Mejor resultado
Trackers Blocked=Rastreadores bloqueados
Unique Domains=Dominios distintos
Websites Protected=Sitios protegidos
Your Home Screen may take a few seconds to update.=La pantalla de inicio puede tardar unos segundos en actualizarse.
Blur Inside Pop-ups=Desenfoque en menús
Menus and alerts. Android 12 and later=Menús y avisos. Android 12 o superior
Real-Time Glass Blur=Desenfoque de vidrio
Blur behind bars and buttons. Android 12 and later=Detrás de barras y botones. Android 12 o superior
Adaptive Dark Mode=Modo oscuro adaptable
Browse websites to see blocked cross-site trackers and analytics domains here.=Navega para ver aquí los rastreadores bloqueados.
Claude writes the extension. This needs your own API key from platform.claude.com, and each request is billed to it. The key stays on this phone.=Claude escribe la extensión. Requiere tu propia clave de API de platform.claude.com y cada petición se cobra a ella. La clave no sale de este teléfono.
Clear All=Borrar todo
Clearing removes history, cookies, and other browsing data from Vidrio.=Se borran historial, cookies y otros datos de navegación de Vidrio.
In the last seven days, Vidrio has kept trackers from profiling you.=En los últimos siete días, Vidrio evitó que los rastreadores te perfilaran.
New Folder=Nueva carpeta
No articles in your Reading List.=No hay artículos en tu lista de lectura.
Opening Reader…=Abriendo lector…
Pages you view won’t appear in history. Trackers are automatically blocked.=Lo que veas no saldrá en el historial. Los rastreadores se bloquean solos.
Private tabs stay apart from the rest. Once you close one, the pages you visited and what you searched for are not kept.=Las pestañas privadas van aparte. Al cerrarlas no se guarda lo que visitaste ni buscaste.
Search or enter website name=Busca o escribe un sitio
Show in Downloads Folder=Ver en Descargas
Your browsing history will appear here.=Aquí saldrá tu historial.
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
    Regex("""Version (.+)""") to "Versión $1",
    Regex("""Ad Blocker paused on (.+)""") to "Bloqueador en pausa en $1",
    Regex("""Ad Blocker resumed on (.+)""") to "Bloqueador activo en $1",
    Regex("""Adaptive Dark Mode disabled on (.+)""") to "Modo oscuro adaptable desactivado en $1",
    Regex("""Adaptive Dark Mode enabled on (.+)""") to "Modo oscuro adaptable activado en $1",
    Regex("""Added (\d+) Bookmarks""") to "$1 marcadores añadidos",
    Regex("""Added (.+) to blocklist""") to "$1 añadido a bloqueados",
    Regex("""Couldn't download (.+)""") to "No se pudo descargar $1",
    Regex("""Downloaded (.+)""") to "Descargado: $1",
    Regex("""Downloading (.+)""") to "Descargando $1",
    Regex("""Find “(.+)”""") to "Buscar “$1”",
    Regex("""In the last seven days, Vidrio has prevented (\d+) trackers from profiling you\.""") to "En los últimos siete días, Vidrio bloqueó $1 rastreadores.",
    Regex("""Show Hidden Items \((\d+)\)""") to "Mostrar ocultos ($1)",
    Regex("""Search (.+) or open website""") to "Busca en $1 o abre un sitio",
    Regex("""On This Page \((\d+) match(es)?\)""") to "En esta página ($1)",
    Regex("""Website issue: (.+)""") to "Problema del sitio: $1",
    Regex(""""(.+)" would like to use your camera and microphone\.""") to "\"$1\" quiere usar la cámara y el micrófono.",
    Regex(""""(.+)" would like to use your camera\.""") to "\"$1\" quiere usar la cámara.",
    Regex(""""(.+)" would like to use your microphone\.""") to "\"$1\" quiere usar el micrófono.",
    Regex(""""(.+)" would like to (.+)\.""") to "\"$1\" pide permiso para: $2."
)

fun es(text: String): String = words[text]
    ?: patterns.firstOrNull { it.first.matches(text) }?.let { it.first.replace(text, it.second) }
    ?: text
