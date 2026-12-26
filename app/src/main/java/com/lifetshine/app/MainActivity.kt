package com.lifetshine.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.PasswordVisualTransformation
import kotlinx.coroutines.launch
import org.json.JSONObject
import org.json.JSONArray
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Ink=Color(0xFF080808)
private val Panel=Color(0xFF1B1B1B)
private val Accent=Color(0xFFFF8A00)
private val Muted=Color(0xFFBDBDBD)
private val Line=Color(0xFF303030)

private data class NavItem(val label:String,val icon:ImageVector)
private val navItems=listOf(
 NavItem("Início",Icons.Default.Home), NavItem("Amigos",Icons.Default.People),
 NavItem("Vídeos",Icons.Default.OndemandVideo), NavItem("Marketplace",Icons.Default.Storefront),
 NavItem("Grupos",Icons.Default.Groups), NavItem("Memórias",Icons.Default.History),
 NavItem("Eventos",Icons.Default.Event), NavItem("Páginas",Icons.Default.Flag),
 NavItem("Feeds",Icons.Default.DynamicFeed), NavItem("Pesquisar",Icons.Default.Search), NavItem("Mensagens",Icons.Default.ChatBubbleOutline), NavItem("Notificações",Icons.Default.NotificationsNone), NavItem("Perfil",Icons.Default.AccountCircle), NavItem("Conta",Icons.Default.Lock), NavItem("Menu",Icons.Default.Menu)
)

class MainActivity:ComponentActivity(){
 override fun onCreate(savedInstanceState:Bundle?){super.onCreate(savedInstanceState)
  setContent { MaterialTheme(colorScheme=darkColorScheme(primary=Accent,secondary=Accent,background=Ink,surface=Panel,onBackground=Color.White,onSurface=Color.White)){LifeTShineApp()} }
 }
}

@Composable private fun LifeTShineApp(){
 var selected by remember { mutableIntStateOf(0) }
 val context = LocalContext.current
 val api = remember { LifetApi(context.applicationContext) }
 Surface(Modifier.fillMaxSize(),color=Ink){
  BoxWithConstraints(Modifier.fillMaxSize()){
  val railWidth = if (maxWidth < 400.dp) 64.dp else 88.dp
  Row(Modifier.fillMaxSize()){
   NavigationRail(selected,railWidth){selected=it}
   Column(Modifier.weight(1f).fillMaxHeight()){
    TopHeader(
     onSearch={selected=navItems.indexOfFirst{it.label=="Pesquisar"}},
     onMessages={selected=navItems.indexOfFirst{it.label=="Mensagens"}},
     onNotifications={selected=navItems.indexOfFirst{it.label=="Notificações"}}
    )
    when (navItems[selected].label) {
     "Início" -> HomeFeed(api)
     "Amigos" -> FriendsScreen(api){selected=navItems.indexOfFirst{it.label=="Mensagens"}}
     "Pesquisar" -> SearchScreen()
     "Mensagens" -> MessagesScreen(api)
     "Notificações" -> NotificationsScreen(api)
     "Perfil" -> ProfileScreen(api)
     "Conta" -> AccountScreen(api)
     else -> SectionScreen(navItems[selected])
    }
   }
  }
 }
}

}
@Composable private fun NavigationRail(selected:Int,railWidth: androidx.compose.ui.unit.Dp,onSelect:(Int)->Unit){
 Column(Modifier.width(railWidth).fillMaxHeight().background(Panel).verticalScroll(rememberScrollState()).padding(vertical=10.dp,horizontal=5.dp),horizontalAlignment=Alignment.CenterHorizontally){
  Box(Modifier.size(42.dp).background(Accent,RoundedCornerShape(13.dp)),contentAlignment=Alignment.Center){Text("L",fontSize=25.sp,fontWeight=FontWeight.Black,color=Color.White)}
  Text("LIFET",fontSize=9.sp,fontWeight=FontWeight.Bold,color=Color.White,modifier=Modifier.padding(top=4.dp,bottom=14.dp))
  navItems.forEachIndexed{index,item->
   val active=selected==index
   Column(Modifier.fillMaxWidth().padding(vertical=3.dp).background(if(active)Color(0xFF3A260F) else Color.Transparent,RoundedCornerShape(12.dp)).clickable{onSelect(index)}.padding(vertical=9.dp),horizontalAlignment=Alignment.CenterHorizontally){
    Icon(item.icon,item.label,tint=if(active)Accent else Muted,modifier=Modifier.size(21.dp))
    Text(item.label,color=if(active)Accent else Muted,fontSize=8.sp,maxLines=1,overflow=TextOverflow.Ellipsis,modifier=Modifier.padding(top=3.dp))
   }
  }
 }
}

@Composable private fun TopHeader(onSearch:()->Unit,onMessages:()->Unit,onNotifications:()->Unit){
 Row(Modifier.fillMaxWidth().background(Ink).padding(start=12.dp,end=12.dp,top=13.dp,bottom=12.dp),verticalAlignment=Alignment.CenterVertically){
  Column {Text("LIFET SHINE",fontSize=17.sp,fontWeight=FontWeight.ExtraBold,color=Color.White);Text("A tua rede. A tua comunidade.",fontSize=9.sp,color=Muted)}
  Spacer(Modifier.weight(1f))
  HeaderAction(Icons.Default.Search,"Pesquisar",onSearch);Spacer(Modifier.width(8.dp))
  HeaderAction(Icons.Default.ChatBubbleOutline,"Mensagens",onMessages);Spacer(Modifier.width(8.dp))
  HeaderAction(Icons.Default.NotificationsNone,"Notificações",onNotifications)
 }
 Box(Modifier.fillMaxWidth().height(1.dp).background(Line))
}
@Composable private fun HeaderAction(icon:ImageVector,label:String,onClick:()->Unit){
 Box(Modifier.size(34.dp).background(Panel,CircleShape).clickable{onClick()},contentAlignment=Alignment.Center){Icon(icon,label,tint=Color.White,modifier=Modifier.size(18.dp))}
}

@Composable private fun HomeFeed(api:LifetApi){
 var posts by remember { mutableStateOf(listOf<JSONObject>()) }
 var notice by remember { mutableStateOf("") }
 val scope= rememberCoroutineScope()
 LaunchedEffect(api.isConfigured,api.isLoggedIn){
  if(api.isConfigured&&api.isLoggedIn)try{
   val items=api.feed()
   posts=(0 until items.length()).mapNotNull{items.optJSONObject(it)}
  }catch(e:Exception){notice=e.message ?: "Falha ao carregar feed."}
 }
 Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal=12.dp,vertical=12.dp)){
  Text("Olá! Bem-vindo à LIFET SHINE.",fontSize=18.sp,fontWeight=FontWeight.Bold,color=Color.White)
  Text("Partilha momentos e acompanha a tua comunidade.",color=Muted,fontSize=11.sp,modifier=Modifier.padding(top=4.dp,bottom=14.dp))
  StoriesStrip();Spacer(Modifier.height(13.dp))
  CreatePostCard(onPublish={content->scope.launch{
   try{val post=api.createPost(content).optJSONObject("post") ?: JSONObject();posts=listOf(post)+posts;notice="Publicação enviada."}
   catch(e:Exception){notice=e.message ?: "Não foi possível publicar."}
  }})
  if(notice.isNotBlank())Text(notice,color=Accent,fontSize=10.sp,modifier=Modifier.padding(vertical=8.dp))
  if(!api.isConfigured||!api.isLoggedIn){
   Surface(color=Panel,shape=RoundedCornerShape(12.dp),modifier=Modifier.fillMaxWidth()){
    Text(if(!api.isConfigured)"Servidor por configurar. A API ainda não foi publicada." else "Inicia sessão para ver e publicar conteúdo real.",color=Muted,fontSize=11.sp,lineHeight=16.sp,modifier=Modifier.padding(14.dp))
   }
  }else if(posts.isEmpty())Text("Ainda não há publicações. Sê o primeiro a partilhar!",color=Muted,fontSize=12.sp,modifier=Modifier.padding(vertical=12.dp))
  posts.forEach{post->
   val author=post.optJSONObject("author")
   Surface(color=Panel,shape=RoundedCornerShape(15.dp),modifier=Modifier.fillMaxWidth().padding(bottom=10.dp)){
    Column(Modifier.padding(12.dp)){
     Text(author?.optString("display_name") ?: post.optString("display_name","Membro"),color=Color.White,fontSize=12.sp,fontWeight=FontWeight.Bold)
     Text("Publicação da comunidade · "+post.optString("created_at",""),color=Muted,fontSize=9.sp)
     Text(post.optString("body"),color=Color.White,fontSize=13.sp,lineHeight=19.sp,modifier=Modifier.padding(top=10.dp))
    }
   }
  }
  Spacer(Modifier.height(20.dp))
 }
}
@Composable private fun StoriesStrip(){
 Column{
  Text("Histórias",color=Color.White,fontSize=15.sp,fontWeight=FontWeight.Bold)
  Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(top=9.dp),horizontalArrangement=Arrangement.spacedBy(9.dp)){
   StoryBubble("A tua",true);StoryBubble("Exemplo 1");StoryBubble("Exemplo 2");StoryBubble("Exemplo 3");StoryBubble("Exemplo 4")
  }
 }
}
@Composable private fun StoryBubble(label:String,own:Boolean=false){
 Column(horizontalAlignment=Alignment.CenterHorizontally,modifier=Modifier.width(57.dp)){
  Box(Modifier.size(52.dp).background(if(own)Accent else Panel,CircleShape).clickable{},contentAlignment=Alignment.Center){
   if(own)Icon(Icons.Default.Add,"Criar história",tint=Color.White,modifier=Modifier.size(27.dp)) else Text(label.takeLast(1),color=Accent,fontWeight=FontWeight.Bold,fontSize=18.sp)
  }
  Text(label,color=Muted,fontSize=9.sp,maxLines=1,modifier=Modifier.padding(top=4.dp))
 }
}
@Composable private fun CreatePostCard(onPublish:(String)->Unit){
 var content by remember { mutableStateOf("") }
 Surface(color=Panel,shape=RoundedCornerShape(15.dp),modifier=Modifier.fillMaxWidth()){
  Column(Modifier.padding(12.dp)){
   Row(verticalAlignment=Alignment.CenterVertically){
    Box(Modifier.size(35.dp).background(Accent,CircleShape),contentAlignment=Alignment.Center){Icon(Icons.Default.PersonOutline,null,tint=Color.White)}
    Text("  Partilha uma atualização",color=Color.White,fontSize=12.sp,fontWeight=FontWeight.SemiBold)
   }
   OutlinedTextField(value=content,onValueChange={if(it.length<=2000)content=it},modifier=Modifier.fillMaxWidth().padding(top=8.dp),placeholder={Text("Em que estás a pensar?",color=Muted)},minLines=2,maxLines=5)
   Row(Modifier.fillMaxWidth().padding(top=8.dp),horizontalArrangement=Arrangement.SpaceBetween,verticalAlignment=Alignment.CenterVertically){
    Text("Até 2.000 caracteres",color=Muted,fontSize=9.sp)
    Button(onClick={onPublish(content.trim());content=""},enabled=content.isNotBlank(),colors=ButtonDefaults.buttonColors(containerColor=Accent)){Text("Publicar",color=Color.Black)}
   }
   Text("A publicação será enviada ao servidor e ficará visível conforme as regras da comunidade. Inicia sessão para publicar.",color=Muted,fontSize=9.sp,lineHeight=13.sp)
  }
 }
}
@Composable private fun LocalPostCard(content:String){
 var liked by remember { mutableStateOf(false) }
 Surface(color=Panel,shape=RoundedCornerShape(15.dp),modifier=Modifier.fillMaxWidth()){
  Column(Modifier.padding(12.dp)){
   Row(verticalAlignment=Alignment.CenterVertically){
    Box(Modifier.size(34.dp).background(Accent,CircleShape),contentAlignment=Alignment.Center){Icon(Icons.Default.Person,null,tint=Color.White)}
    Column(Modifier.padding(start=8.dp)){
     Text("A tua publicação",color=Color.White,fontSize=12.sp,fontWeight=FontWeight.Bold)
     Text("Rascunho local · Não sincronizado",color=Muted,fontSize=9.sp)
    }
   }
   Text(content,color=Color.White,fontSize=13.sp,lineHeight=19.sp,modifier=Modifier.padding(vertical=12.dp))
   Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.SpaceBetween){
    Text(if(liked)"Gostaste" else "Gostar",color=if(liked)Accent else Muted,fontSize=11.sp,modifier=Modifier.clickable{liked=!liked})
    Text("Comentar",color=Muted,fontSize=11.sp)
    Text("Partilhar",color=Muted,fontSize=11.sp)
   }
  }
 }
}
@Composable private fun DemoPostCard(second:Boolean=false){
 var liked by remember{mutableStateOf(false)}
 Surface(color=Panel,shape=RoundedCornerShape(15.dp),modifier=Modifier.fillMaxWidth()){
  Column(Modifier.padding(12.dp)){
   Row(verticalAlignment=Alignment.CenterVertically){
    Box(Modifier.size(34.dp).background(Color(0xFF383838),CircleShape),contentAlignment=Alignment.Center){Text(if(second)"C" else "L",color=Accent,fontWeight=FontWeight.Bold)}
    Column(Modifier.padding(start=8.dp)){
     Text(if(second)"Comunidade LIFET" else "LIFET SHINE",color=Color.White,fontSize=12.sp,fontWeight=FontWeight.Bold)
     Text("Conteúdo demonstrativo · Exemplo",color=Muted,fontSize=9.sp)
    }
   }
   Text(if(second)"Descobre, participa e cria ligações com pessoas que partilham os teus interesses." else "Este é o início do teu feed. As publicações reais dos membros aparecerão aqui quando a comunidade estiver ligada.",color=Color.White,fontSize=12.sp,lineHeight=18.sp,modifier=Modifier.padding(top=12.dp,bottom=12.dp))
   Box(Modifier.fillMaxWidth().height(105.dp).background(Color(0xFF262626),RoundedCornerShape(10.dp)),contentAlignment=Alignment.Center){Text("ESPAÇO PARA CONTEÚDO",color=Muted,fontSize=10.sp,letterSpacing=1.sp)}
   Row(Modifier.fillMaxWidth().padding(top=11.dp),horizontalArrangement=Arrangement.SpaceBetween){
    Row(verticalAlignment=Alignment.CenterVertically,modifier=Modifier.clickable{liked=!liked}){
     Icon(Icons.Default.ThumbUp,"Gostar",tint=if(liked)Accent else Muted,modifier=Modifier.size(16.dp));Text(if(liked)"  Gostaste" else "  Gostar",color=if(liked)Accent else Muted,fontSize=10.sp)
    }
    Row(verticalAlignment=Alignment.CenterVertically,modifier=Modifier.clickable{}){
     Icon(Icons.Default.ChatBubbleOutline,"Comentar",tint=Muted,modifier=Modifier.size(15.dp));Text("  Comentar",color=Muted,fontSize=10.sp)
    }
    Row(verticalAlignment=Alignment.CenterVertically,modifier=Modifier.clickable{}){
     Icon(Icons.Default.Share,"Partilhar",tint=Muted,modifier=Modifier.size(15.dp));Text("  Partilhar",color=Muted,fontSize=10.sp)
    }
   }
  }
 }
}

@Composable private fun FriendsScreen(api:LifetApi,onOpenMessages:()->Unit){
 var query by remember { mutableStateOf("") }
 var people by remember { mutableStateOf(listOf<JSONObject>()) }
 var message by remember { mutableStateOf("") }
 val scope= rememberCoroutineScope()
 Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp)){
  Text("Amigos",color=Color.White,fontSize=22.sp,fontWeight=FontWeight.Bold)
  Text("Encontra pessoas reais da comunidade.",color=Muted,fontSize=12.sp,modifier=Modifier.padding(top=5.dp,bottom=14.dp))
  OutlinedTextField(value=query,onValueChange={query=it},modifier=Modifier.fillMaxWidth(),singleLine=true,placeholder={Text("Nome ou utilizador")},leadingIcon={Icon(Icons.Default.Search,null)})
  Button(onClick={scope.launch{try{val found=api.searchUsers(query);people=(0 until found.length()).mapNotNull{found.optJSONObject(it)};message=""}catch(e:Exception){message=e.message ?: "Pesquisa falhou."}}},enabled=api.isConfigured&&api.isLoggedIn&&query.trim().length>=2,modifier=Modifier.fillMaxWidth().padding(top=8.dp),colors=ButtonDefaults.buttonColors(containerColor=Accent)){Text("Pesquisar",color=Color.Black)}
  if(!api.isLoggedIn||!api.isConfigured)Text("Liga o servidor e inicia sessão para procurar membros.",color=Muted,fontSize=11.sp,modifier=Modifier.padding(top=12.dp))
  if(message.isNotBlank())Text(message,color=Accent,fontSize=11.sp,modifier=Modifier.padding(top=8.dp))
  people.forEach{person->
   Surface(color=Panel,shape=RoundedCornerShape(12.dp),modifier=Modifier.fillMaxWidth().padding(top=9.dp)){
    Row(Modifier.padding(12.dp),verticalAlignment=Alignment.CenterVertically){
     Column(Modifier.weight(1f)){
      Text(person.optString("display_name"),color=Color.White,fontWeight=FontWeight.SemiBold,fontSize=13.sp)
      Text("@"+person.optString("username"),color=Muted,fontSize=10.sp)
     }
     Column(horizontalAlignment=Alignment.End){
      Button(onClick={scope.launch{try{api.sendFriendRequest(person.optString("id"));message="Pedido enviado."}catch(e:Exception){message=e.message ?: "Não foi possível enviar."}}},colors=ButtonDefaults.buttonColors(containerColor=Accent)){Text("Adicionar",color=Color.Black,fontSize=10.sp)}
      Text("Mensagem",color=Accent,fontSize=10.sp,modifier=Modifier.clickable{scope.launch{try{val cid=api.startConversation(person.optString("id"));api.setActiveConversationId(cid);onOpenMessages()}catch(e:Exception){message=e.message ?: "Não foi possível iniciar conversa."}}}.padding(top=6.dp))
     }
    }
   }
  }
 }
}
@Composable private fun MessagesScreen(api:LifetApi){
 var conversations by remember{mutableStateOf(listOf<JSONObject>())}
 var messages by remember{mutableStateOf(listOf<JSONObject>())}
 var activeId by remember{mutableStateOf(api.activeConversationId())}
 var draft by remember{mutableStateOf("")}
 var notice by remember{mutableStateOf("")}
 val scope= rememberCoroutineScope()
 LaunchedEffect(api.isConfigured,api.isLoggedIn){
  if(api.isConfigured&&api.isLoggedIn)try{
   val items=api.conversations()
   conversations=(0 until items.length()).mapNotNull{items.optJSONObject(it)}
   if(activeId.isBlank()&&conversations.isNotEmpty()){activeId=conversations.first().optString("id");api.setActiveConversationId(activeId)}
   if(activeId.isNotBlank()){val data=api.messages(activeId);messages=(0 until data.length()).mapNotNull{data.optJSONObject(it)}}
  }catch(e:Exception){notice=e.message ?: "Não foi possível carregar mensagens."}
 }
 Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(14.dp)){
  Text("Mensagens",color=Color.White,fontSize=22.sp,fontWeight=FontWeight.Bold)
  if(!api.isLoggedIn||!api.isConfigured)Text("Inicia sessão e liga o servidor para conversar.",color=Muted,fontSize=11.sp,modifier=Modifier.padding(top=10.dp))
  conversations.forEach{conversation->
   Row(Modifier.fillMaxWidth().padding(top=6.dp).background(if(activeId==conversation.optString("id"))Color(0xFF3A260F) else Panel,RoundedCornerShape(10.dp)).clickable{
    activeId=conversation.optString("id");api.setActiveConversationId(activeId)
    scope.launch{try{val data=api.messages(activeId);messages=(0 until data.length()).mapNotNull{data.optJSONObject(it)}}catch(e:Exception){notice=e.message ?: "Falha ao abrir conversa."}}
   }.padding(10.dp),verticalAlignment=Alignment.CenterVertically){
    Column{
     Text(conversation.optString("peer_name","Conversa"),color=Color.White,fontSize=12.sp,fontWeight=FontWeight.SemiBold)
     Text(conversation.optString("last_message","Sem mensagens"),color=Muted,fontSize=10.sp,maxLines=1)
    }
   }
  }
  if(activeId.isNotBlank()){
   Text("Conversa",color=Accent,fontSize=13.sp,fontWeight=FontWeight.Bold,modifier=Modifier.padding(top=14.dp))
   messages.forEach{msg->
    Surface(color=Panel,shape=RoundedCornerShape(10.dp),modifier=Modifier.fillMaxWidth().padding(top=6.dp)){
     Column(Modifier.padding(10.dp)){
      Text(msg.optString("display_name",msg.optString("sender_id")),color=Accent,fontSize=10.sp)
      Text(msg.optString("body"),color=Color.White,fontSize=12.sp)
     }
    }
   }
   OutlinedTextField(value=draft,onValueChange={draft=it.take(4000)},modifier=Modifier.fillMaxWidth().padding(top=10.dp),placeholder={Text("Escreve uma mensagem")},minLines=2)
   Button(onClick={scope.launch{try{api.sendMessage(activeId,draft.trim());draft="";val data=api.messages(activeId);messages=(0 until data.length()).mapNotNull{data.optJSONObject(it)};notice=""}catch(e:Exception){notice=e.message ?: "Falha ao enviar mensagem."}}},enabled=draft.isNotBlank(),modifier=Modifier.fillMaxWidth().padding(top=6.dp),colors=ButtonDefaults.buttonColors(containerColor=Accent)){Text("Enviar mensagem",color=Color.Black)}
  }else if(api.isLoggedIn)Text("Ainda não tens conversas. Encontra alguém em Amigos e escolhe Mensagem.",color=Muted,fontSize=11.sp,modifier=Modifier.padding(top=12.dp))
  if(notice.isNotBlank())Text(notice,color=Accent,fontSize=11.sp,modifier=Modifier.padding(top=8.dp))
 }
}

@Composable private fun NotificationsScreen(api:LifetApi){
 var items by remember{mutableStateOf(listOf<JSONObject>())}
 var notice by remember{mutableStateOf("")}
 val scope= rememberCoroutineScope()
 LaunchedEffect(api.isConfigured,api.isLoggedIn){
  if(api.isConfigured&&api.isLoggedIn)try{val data=api.notifications();items=(0 until data.length()).mapNotNull{data.optJSONObject(it)}}catch(e:Exception){notice=e.message ?: "Falha ao carregar notificações."}
 }
 Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp)){
  Text("Notificações",color=Color.White,fontSize=22.sp,fontWeight=FontWeight.Bold)
  if(!api.isConfigured||!api.isLoggedIn)Text("Inicia sessão para receber notificações da comunidade.",color=Muted,fontSize=11.sp,modifier=Modifier.padding(top=10.dp))
  items.forEach{item->
   Surface(color=Panel,shape=RoundedCornerShape(12.dp),modifier=Modifier.fillMaxWidth().padding(top=8.dp).clickable{
    scope.launch{try{api.markNotificationRead(item.optString("id"));items=items.map{current->if(current.optString("id")==item.optString("id"))JSONObject(current.toString()).put("read_at","read") else current}}catch(e:Exception){notice=e.message ?: "Não foi possível actualizar."}}
   }){
    Column(Modifier.padding(12.dp)){
     Text(item.optString("type").replace('_',' ').replaceFirstChar{it.uppercase()},color=Color.White,fontSize=12.sp,fontWeight=FontWeight.SemiBold)
     Text(if(item.optString("read_at").isBlank())"Nova · Toca para marcar como lida" else "Lida",color=if(item.optString("read_at").isBlank())Accent else Muted,fontSize=10.sp,modifier=Modifier.padding(top=4.dp))
    }
   }
  }
  if(items.isEmpty()&&api.isLoggedIn)Text("Ainda não tens notificações.",color=Muted,fontSize=11.sp,modifier=Modifier.padding(top=12.dp))
  if(notice.isNotBlank())Text(notice,color=Accent,fontSize=11.sp,modifier=Modifier.padding(top=8.dp))
 }
}

@Composable private fun SearchScreen(){
 var query by remember { mutableStateOf("") }
 Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp)){
  Text("Pesquisar",color=Color.White,fontSize=22.sp,fontWeight=FontWeight.Bold)
  Text("Procura pessoas e publicações públicas.",color=Muted,fontSize=12.sp,modifier=Modifier.padding(top=5.dp,bottom=14.dp))
  OutlinedTextField(value=query,onValueChange={query=it},modifier=Modifier.fillMaxWidth(),singleLine=true,placeholder={Text("O que procuras?")},leadingIcon={Icon(Icons.Default.Search,null)})
  Surface(color=Panel,shape=RoundedCornerShape(14.dp),modifier=Modifier.fillMaxWidth().padding(top=14.dp)){
   Column(Modifier.padding(16.dp)){
    Text(if(query.isBlank())"Começa uma pesquisa" else "Pesquisa ainda indisponível",color=Color.White,fontSize=14.sp,fontWeight=FontWeight.SemiBold)
    Text("Os resultados reais dependem do índice de pesquisa do servidor. Não vamos inventar perfis nem publicações.",color=Muted,fontSize=11.sp,lineHeight=16.sp,modifier=Modifier.padding(top=7.dp))
   }
  }
 }
}

@Composable private fun ProfileScreen(api:LifetApi){
 var displayName by remember{mutableStateOf(api.savedUserName)}
 var bio by remember{mutableStateOf("")}
 var notice by remember{mutableStateOf("")}
 val scope= rememberCoroutineScope()
 LaunchedEffect(api.isLoggedIn){if(api.isLoggedIn)try{val user=api.me().optJSONObject("user");displayName=user?.optString("display_name")?:displayName;bio=user?.optString("bio")?:""}catch(e:Exception){notice=e.message?: ""}}
 Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp)){
  Text("O teu perfil",color=Color.White,fontSize=22.sp,fontWeight=FontWeight.Bold)
  Text("Os teus dados guardados na comunidade.",color=Muted,fontSize=12.sp,modifier=Modifier.padding(top=6.dp,bottom=16.dp))
  Surface(color=Panel,shape=RoundedCornerShape(16.dp),modifier=Modifier.fillMaxWidth()){
   Column(Modifier.padding(16.dp)){
    OutlinedTextField(value=displayName,onValueChange={displayName=it},label={Text("Nome de apresentação")},singleLine=true,modifier=Modifier.fillMaxWidth())
    Spacer(Modifier.height(9.dp))
    OutlinedTextField(value=bio,onValueChange={bio=it},label={Text("Biografia")},modifier=Modifier.fillMaxWidth(),minLines=3)
    Spacer(Modifier.height(12.dp))
    Button(onClick={scope.launch{try{api.updateProfile(displayName,bio);notice="Perfil actualizado no servidor."}catch(e:Exception){notice=e.message?: "Falha ao guardar."}}},enabled=api.isConfigured&&api.isLoggedIn&&displayName.trim().length>=2,modifier=Modifier.fillMaxWidth(),colors=ButtonDefaults.buttonColors(containerColor=Accent)){Text("Guardar perfil",color=Color.Black)}
    if(notice.isNotBlank())Text(notice,color=Accent,fontSize=11.sp,modifier=Modifier.padding(top=8.dp))
   }
  }
  if(!api.isLoggedIn)Text("Inicia sessão para editar o perfil.",color=Muted,fontSize=11.sp,modifier=Modifier.padding(top=12.dp))
 }
}

@Composable private fun AccountScreen(api:LifetApi){
 var createMode by remember { mutableStateOf(false) }
 var email by remember { mutableStateOf("") }
 var username by remember { mutableStateOf("") }
 var password by remember { mutableStateOf("") }
 var name by remember { mutableStateOf("") }
 var loggedIn by remember { mutableStateOf(api.isLoggedIn) }
 var busy by remember { mutableStateOf(false) }
 var notice by remember { mutableStateOf("") }
 val scope= rememberCoroutineScope()
 Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp)){
  Text("A tua conta",color=Color.White,fontSize=22.sp,fontWeight=FontWeight.Bold)
  Text("Cria uma conta ou entra para usar a comunidade.",color=Muted,fontSize=12.sp,modifier=Modifier.padding(top=6.dp,bottom=16.dp))
  if(loggedIn){
   Surface(color=Panel,shape=RoundedCornerShape(16.dp),modifier=Modifier.fillMaxWidth()){
    Column(Modifier.padding(16.dp)){
     Text("Sessão iniciada",color=Accent,fontWeight=FontWeight.Bold,fontSize=16.sp)
     Text(api.savedUserName,color=Color.White,fontSize=13.sp,modifier=Modifier.padding(top=6.dp))
     Button(onClick={scope.launch { try{api.logout();loggedIn=false;notice="Sessão terminada."}catch(e:Exception){notice=e.message ?: "Erro ao sair"} }},modifier=Modifier.fillMaxWidth().padding(top=12.dp),colors=ButtonDefaults.buttonColors(containerColor=Accent)){Text("Terminar sessão",color=Color.Black)}
    }
   }
  }else{
   Row(Modifier.fillMaxWidth().background(Panel,RoundedCornerShape(12.dp)).padding(4.dp)){
    listOf(false,true).forEach { mode ->
     Box(Modifier.weight(1f).background(if(createMode==mode)Accent else Color.Transparent,RoundedCornerShape(9.dp)).clickable{createMode=mode}.padding(vertical=11.dp),contentAlignment=Alignment.Center){
      Text(if(mode)"Criar conta" else "Entrar",color=if(createMode==mode)Color.Black else Color.White,fontWeight=FontWeight.SemiBold,fontSize=12.sp)
     }
    }
   }
   Spacer(Modifier.height(14.dp))
   Surface(color=Panel,shape=RoundedCornerShape(16.dp),modifier=Modifier.fillMaxWidth()){
    Column(Modifier.padding(16.dp)){
     if(createMode){
      OutlinedTextField(value=name,onValueChange={name=it},label={Text("Nome completo")},singleLine=true,modifier=Modifier.fillMaxWidth())
      Spacer(Modifier.height(9.dp))
      OutlinedTextField(value=username,onValueChange={username=it.lowercase().filter{c->c in 'a'..'z'||c in '0'..'9'||c=='_'||c=='.'}},label={Text("Nome de utilizador")},singleLine=true,modifier=Modifier.fillMaxWidth())
      Spacer(Modifier.height(9.dp))
     }
     OutlinedTextField(value=email,onValueChange={email=it},label={Text(if(createMode)"Email" else "Email ou utilizador")},singleLine=true,modifier=Modifier.fillMaxWidth())
     Spacer(Modifier.height(9.dp))
     OutlinedTextField(value=password,onValueChange={password=it},label={Text("Palavra-passe")},singleLine=true,visualTransformation=PasswordVisualTransformation(),modifier=Modifier.fillMaxWidth())
     Spacer(Modifier.height(14.dp))
     Button(onClick={scope.launch {
      busy=true;notice=""
      try{if(createMode)api.register(name,username,email,password) else api.login(email,password);loggedIn=true;notice="Conta ligada com sucesso."}
      catch(e:Exception){notice=e.message ?: "Não foi possível concluir a operação."}
      finally{busy=false}
     }},enabled=!busy&&api.isConfigured&&email.isNotBlank()&&password.length>=10&&(!createMode||(name.length>=2&&username.length>=3)),modifier=Modifier.fillMaxWidth(),colors=ButtonDefaults.buttonColors(containerColor=Accent)){Text(if(busy)"A processar..." else if(createMode)"Criar conta" else "Entrar",color=Color.Black)}
     if(!api.isConfigured)Text("O servidor ainda não foi configurado. Define LIFET_API_BASE_URL antes de compilar.",color=Accent,fontSize=10.sp,lineHeight=15.sp,modifier=Modifier.padding(top=10.dp))
    }
   }
  }
  if(notice.isNotBlank())Text(notice,color=Accent,fontSize=11.sp,modifier=Modifier.padding(top=12.dp))
  Text("A palavra-passe é enviada apenas por HTTPS para o servidor configurado. Não partilhes os teus dados de acesso.",color=Muted,fontSize=10.sp,lineHeight=15.sp,modifier=Modifier.padding(top=14.dp))
 }
}

@Composable private fun SectionScreen(item:NavItem){
 Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp)){
  Text(item.label,color=Color.White,fontSize=22.sp,fontWeight=FontWeight.Bold)
  Text("Esta área faz parte da estrutura da LIFET SHINE.",color=Muted,fontSize=12.sp,modifier=Modifier.padding(top=7.dp))
  Surface(color=Panel,shape=RoundedCornerShape(14.dp),modifier=Modifier.fillMaxWidth().padding(top=18.dp)){
   Column(Modifier.padding(16.dp)){
    Text("Estamos a preparar esta funcionalidade.",color=Color.White,fontSize=14.sp,fontWeight=FontWeight.SemiBold)
    Text("O próximo passo é ligar esta secção a dados e ações reais. Não serão apresentados resultados falsos.",color=Muted,fontSize=12.sp,lineHeight=18.sp,modifier=Modifier.padding(top=8.dp))
   }
  }
 }
}