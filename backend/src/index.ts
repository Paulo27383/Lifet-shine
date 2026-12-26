export interface Env {
  DB: D1Database;
  JWT_SECRET: string;
  APP_ENV?: string;
  ACCESS_TOKEN_TTL_SECONDS?: string;
  REFRESH_TOKEN_TTL_DAYS?: string;
}
type User = { id:string; email:string; username:string; display_name:string; bio:string };
type Auth = { user:User; sessionId:string };
const encoder = new TextEncoder();
const ITERATIONS = 310000;
const now = () => new Date().toISOString();
const id = () => crypto.randomUUID();
const json = (data:unknown,status=200) => new Response(JSON.stringify(data),{status,headers:{"content-type":"application/json; charset=utf-8","cache-control":"no-store"}});
const error = (code:string,message:string,status=400) => json({error:{code,message}},status);
const b64url = (bytes:Uint8Array) => btoa(String.fromCharCode(...bytes)).replace(/=/g,"").replace(/\+/g,"-").replace(/\//g,"_");
const fromB64url = (s:string) => Uint8Array.from(atob(s.replace(/-/g,"+").replace(/_/g,"/")+"=".repeat((4-s.length%4)%4)),c=>c.charCodeAt(0));
async function sha256(value:string){return b64url(new Uint8Array(await crypto.subtle.digest("SHA-256",encoder.encode(value))));}
async function passwordHash(password:string,salt:string,iterations=ITERATIONS){
 const key=await crypto.subtle.importKey("raw",encoder.encode(password),"PBKDF2",false,["deriveBits"]);
 const bits=await crypto.subtle.deriveBits({name:"PBKDF2",hash:"SHA-256",salt:fromB64url(salt),iterations},key,256);
 return b64url(new Uint8Array(bits));
}
async function sign(payload:Record<string,unknown>,secret:string){
 const key=await crypto.subtle.importKey("raw",encoder.encode(secret),{name:"HMAC",hash:"SHA-256"},false,["sign"]);
 const head=b64url(encoder.encode(JSON.stringify({alg:"HS256",typ:"JWT"})));
 const body=b64url(encoder.encode(JSON.stringify(payload)));
 const input=head+"."+body;
 const sig=new Uint8Array(await crypto.subtle.sign("HMAC",key,encoder.encode(input)));
 return input+"."+b64url(sig);
}
async function verify(token:string,secret:string){
 const parts=token.split("."); if(parts.length!==3) return null;
 const key=await crypto.subtle.importKey("raw",encoder.encode(secret),{name:"HMAC",hash:"SHA-256"},false,["verify"]);
 const valid=await crypto.subtle.verify("HMAC",key,fromB64url(parts[2]),encoder.encode(parts[0]+"."+parts[1]));
 if(!valid) return null;
 try { const p=JSON.parse(new TextDecoder().decode(fromB64url(parts[1]))); return p.exp>Date.now()/1000?p:null; } catch { return null; }
}
async function bodyOf(req:Request){try{return await req.json() as Record<string,unknown>;}catch{return null;}}
function cleanUser(row:any):User{return {id:row.id,email:row.email,username:row.username,display_name:row.display_name,bio:row.bio||""};}
function validEmail(v:string){return /^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(v)&&v.length<=254;}
async function rateLimit(env:Env,req:Request,scope:string,limit:number,windowSeconds:number,subject?:string){
 const ip=req.headers.get("CF-Connecting-IP")||"unknown";
 const bucket=scope+":"+(subject||await sha256(ip));
 const cutoff=Math.floor(Date.now()/1000)-windowSeconds;
 await env.DB.prepare("DELETE FROM rate_limits WHERE occurred_at < ?").bind(cutoff-60).run();
 const count=await env.DB.prepare("SELECT COUNT(*) AS n FROM rate_limits WHERE bucket=? AND occurred_at>?").bind(bucket,cutoff).first<{n:number}>();
 if((count?.n||0)>=limit) return false;
 await env.DB.prepare("INSERT INTO rate_limits(bucket,occurred_at) VALUES(?,?)").bind(bucket,Math.floor(Date.now()/1000)).run();
 return true;
}
async function issueSession(env:Env,user:User){
 const sessionId=id(), refresh=crypto.randomUUID()+"."+crypto.randomUUID();
 const days=Number(env.REFRESH_TOKEN_TTL_DAYS||30);
 const expires=new Date(Date.now()+days*86400000).toISOString();
 await env.DB.prepare("INSERT INTO sessions(id,user_id,refresh_hash,expires_at,created_at) VALUES(?,?,?,?,?)")
  .bind(sessionId,user.id,await sha256(refresh),expires,now()).run();
 const ttl=Number(env.ACCESS_TOKEN_TTL_SECONDS||900);
 const access=await sign({sub:user.id,sid:sessionId,exp:Math.floor(Date.now()/1000)+ttl},env.JWT_SECRET);
 return {access_token:access,refresh_token:refresh,token_type:"Bearer",expires_in:ttl,user};
}
async function authenticate(req:Request,env:Env):Promise<Auth|null>{
 const raw=req.headers.get("Authorization")||"";
 if(!raw.startsWith("Bearer ")) return null;
 const claims=await verify(raw.slice(7),env.JWT_SECRET);
 if(!claims?.sub||!claims?.sid) return null;
 const row=await env.DB.prepare("SELECT u.id,u.email,u.username,u.display_name,u.bio,s.id AS session_id FROM sessions s JOIN users u ON u.id=s.user_id WHERE s.id=? AND s.user_id=? AND s.revoked_at IS NULL AND s.expires_at>? AND u.is_active=1")
  .bind(claims.sid,claims.sub,now()).first<any>();
 return row?{user:cleanUser(row),sessionId:row.session_id}:null;
}
async function requireAuth(req:Request,env:Env){const auth=await authenticate(req,env);return auth;}
async function route(req:Request,env:Env):Promise<Response>{
 const url=new URL(req.url), path=url.pathname.replace(/\/$/,""), method=req.method;
 if(path==="/health"&&method==="GET") return json({ok:true,service:"LIFET SHINE API",time:now()});
 if(path==="/v1/auth/register"&&method==="POST"){
  if(!await rateLimit(env,req,"register",5,3600)) return error("RATE_LIMITED","Demasiadas tentativas. Tenta mais tarde.",429);
  const b=await bodyOf(req); if(!b) return error("INVALID_JSON","Corpo JSON inválido.");
  const email=String(b.email||"").trim().toLowerCase(), username=String(b.username||"").trim().toLowerCase(), name=String(b.display_name||"").trim(), password=String(b.password||"");
  if(!validEmail(email)||!/^[a-z0-9_.]{3,24}$/.test(username)||name.length<2||name.length>60||password.length<10||password.length>128)
   return error("VALIDATION_ERROR","Confirma email, nome, utilizador (3–24 caracteres) e palavra-passe (10–128 caracteres).");
  const salt=b64url(crypto.getRandomValues(new Uint8Array(16))), hash=await passwordHash(password,salt);
  const userId=id(), stamp=now();
  try{
   await env.DB.prepare("INSERT INTO users(id,email,username,display_name,password_hash,password_salt,password_iterations,created_at,updated_at) VALUES(?,?,?,?,?,?,?,?,?)")
    .bind(userId,email,username,name,hash,salt,ITERATIONS,stamp,stamp).run();
  }catch{return error("ACCOUNT_CONFLICT","Email ou nome de utilizador já está em uso.",409);}
  const user:User={id:userId,email,username,display_name:name,bio:""};
  return json(await issueSession(env,user),201);
 }
 if(path==="/v1/auth/login"&&method==="POST"){
  if(!await rateLimit(env,req,"login",10,900)) return error("RATE_LIMITED","Demasiadas tentativas. Tenta mais tarde.",429);
  const b=await bodyOf(req);if(!b)return error("INVALID_JSON","Corpo JSON inválido.");
  const identity=String(b.identity||b.email||"").trim().toLowerCase(), password=String(b.password||"");
  const row=await env.DB.prepare("SELECT * FROM users WHERE (email=? OR username=?) AND is_active=1").bind(identity,identity).first<any>();
  if(!row) return error("INVALID_CREDENTIALS","Credenciais inválidas.",401);
  const candidate=await passwordHash(password,row.password_salt,row.password_iterations);
  if(candidate!==row.password_hash) return error("INVALID_CREDENTIALS","Credenciais inválidas.",401);
  return json(await issueSession(env,cleanUser(row)));
 }
 if(path==="/v1/auth/refresh"&&method==="POST"){
  const b=await bodyOf(req);const refresh=String(b?.refresh_token||"");if(!refresh)return error("INVALID_TOKEN","Token de renovação inválido.",401);
  const row=await env.DB.prepare("SELECT s.id,s.user_id,u.email,u.username,u.display_name,u.bio FROM sessions s JOIN users u ON u.id=s.user_id WHERE s.refresh_hash=? AND s.revoked_at IS NULL AND s.expires_at>?")
   .bind(await sha256(refresh),now()).first<any>();
  if(!row)return error("INVALID_TOKEN","Sessão expirada ou revogada.",401);
  await env.DB.prepare("UPDATE sessions SET revoked_at=? WHERE id=?").bind(now(),row.id).run();
  return json(await issueSession(env,cleanUser(row)));
 }
 const auth=await requireAuth(req,env);
 if(path==="/v1/me"&&method==="GET") return auth?json({user:auth.user}):error("UNAUTHENTICATED","Inicia sessão para continuar.",401);
 if(path==="/v1/auth/logout"&&method==="POST"){
  if(!auth)return error("UNAUTHENTICATED","Sessão não válida.",401);
  await env.DB.prepare("UPDATE sessions SET revoked_at=? WHERE id=?").bind(now(),auth.sessionId).run();return json({ok:true});
 }
 if(!auth)return error("UNAUTHENTICATED","Inicia sessão para continuar.",401);
 if(path==="/v1/me/profile"&&(method==="PATCH"||method==="POST")){
  const b=await bodyOf(req);if(!b)return error("INVALID_JSON","Corpo JSON inválido.");
  const name=String(b.display_name??auth.user.display_name).trim(),bio=String(b.bio??auth.user.bio);
  if(name.length<2||name.length>60||bio.length>300)return error("VALIDATION_ERROR","Nome ou biografia fora dos limites.");
  try{await env.DB.prepare("UPDATE users SET display_name=?,bio=?,updated_at=? WHERE id=?").bind(name,bio,now(),auth.user.id).run();}
  catch{return error("UPDATE_FAILED","Não foi possível atualizar o perfil.",400);}
  const updated={...auth.user,display_name:name,bio};return json({user:updated});
 }
 if(path==="/v1/feed"&&method==="GET"){
  const cursor=url.searchParams.get("cursor");const limit=Math.min(Math.max(Number(url.searchParams.get("limit")||20),1),50);
  const rows=cursor
   ?await env.DB.prepare("SELECT p.id,p.body,p.visibility,p.created_at,u.id AS author_id,u.username,u.display_name FROM posts p JOIN users u ON u.id=p.author_id WHERE p.deleted_at IS NULL AND p.visibility='public' AND p.created_at<? AND NOT EXISTS(SELECT 1 FROM blocks b WHERE (b.blocker_id=? AND b.blocked_id=u.id) OR (b.blocker_id=u.id AND b.blocked_id=?)) ORDER BY p.created_at DESC LIMIT ?").bind(cursor,auth.user.id,auth.user.id,limit).all<any>()
   :await env.DB.prepare("SELECT p.id,p.body,p.visibility,p.created_at,u.id AS author_id,u.username,u.display_name FROM posts p JOIN users u ON u.id=p.author_id WHERE p.deleted_at IS NULL AND p.visibility='public' AND NOT EXISTS(SELECT 1 FROM blocks b WHERE (b.blocker_id=? AND b.blocked_id=u.id) OR (b.blocker_id=u.id AND b.blocked_id=?)) ORDER BY p.created_at DESC LIMIT ?").bind(auth.user.id,auth.user.id,limit).all<any>();
  const items=rows.results||[];return json({items,next_cursor:items.length===limit?items[items.length-1].created_at:null});
 }
 if(path==="/v1/posts"&&method==="POST"){
  if(!await rateLimit(env,req,"post",20,3600,auth.user.id))return error("RATE_LIMITED","Limite de publicações atingido.",429);
  const b=await bodyOf(req);const body=String(b?.body||"").trim(),visibility=String(b?.visibility||"public");
  if(!body||body.length>2000||!["public","friends","private"].includes(visibility))return error("VALIDATION_ERROR","Texto obrigatório (máximo 2.000 caracteres) e visibilidade válida.");
  if(visibility==="friends")return error("FEATURE_UNAVAILABLE","Publicações para amigos serão ativadas com o módulo de amizades.",409);
  const postId=id(),stamp=now();
  await env.DB.prepare("INSERT INTO posts(id,author_id,body,visibility,created_at,updated_at) VALUES(?,?,?,?,?,?)").bind(postId,auth.user.id,body,visibility,stamp,stamp).run();
  return json({post:{id:postId,body,visibility,created_at:stamp,author:auth.user}},201);
 }
 const postReact=path.match(/^\/v1\/posts\/([^/]+)\/reaction$/);
 if(postReact&&method==="PUT"){
  const post=await env.DB.prepare("SELECT id FROM posts WHERE id=? AND deleted_at IS NULL AND visibility='public'").bind(postReact[1]).first();
  if(!post)return error("NOT_FOUND","Publicação não encontrada.",404);
  await env.DB.prepare("INSERT INTO reactions(post_id,user_id,reaction_type,created_at) VALUES(?,?,?,?) ON CONFLICT(post_id,user_id) DO UPDATE SET reaction_type=excluded.reaction_type,created_at=excluded.created_at").bind(postReact[1],auth.user.id,"like",now()).run();
  return json({ok:true,reacted:true});
 }
 if(postReact&&method==="DELETE"){
  await env.DB.prepare("DELETE FROM reactions WHERE post_id=? AND user_id=?").bind(postReact[1],auth.user.id).run();return json({ok:true,reacted:false});
 }
 if(path==="/v1/users/search"&&method==="GET"){
  const q=(url.searchParams.get("q")||"").trim().replace(/^@/,"");
  if(q.length<2)return json({items:[]});
  const rows=await env.DB.prepare("SELECT id,username,display_name,bio FROM users WHERE is_active=1 AND id<>? AND (username LIKE ? OR display_name LIKE ?) AND NOT EXISTS(SELECT 1 FROM blocks b WHERE (b.blocker_id=? AND b.blocked_id=users.id) OR (b.blocker_id=users.id AND b.blocked_id=?)) LIMIT 20")
   .bind(auth.user.id,"%"+q+"%","%"+q+"%",auth.user.id,auth.user.id).all<any>();
  return json({items:rows.results||[]});
 }
 if(path==="/v1/friend-requests"&&method==="POST"){
  if(!await rateLimit(env,req,"friend-request",30,86400,auth.user.id))return error("RATE_LIMITED","Limite de pedidos de amizade atingido.",429);
  const b=await bodyOf(req),target=String(b?.user_id||"");
  if(!target||target===auth.user.id)return error("VALIDATION_ERROR","Utilizador de destino inválido.");
  const blocked=await env.DB.prepare("SELECT 1 FROM blocks WHERE (blocker_id=? AND blocked_id=?) OR (blocker_id=? AND blocked_id=?)").bind(auth.user.id,target,target,auth.user.id).first();
  if(blocked)return error("FORBIDDEN","Não é possível enviar este pedido.",403);
  const exists=await env.DB.prepare("SELECT 1 FROM users WHERE id=? AND is_active=1").bind(target).first();if(!exists)return error("NOT_FOUND","Utilizador não encontrado.",404);
  const requestId=id();
  try{await env.DB.prepare("INSERT INTO friend_requests(id,sender_id,receiver_id,status,created_at) VALUES(?,?,?,'pending',?)").bind(requestId,auth.user.id,target,now()).run();}
  catch{return error("REQUEST_EXISTS","Já existe um pedido entre estas contas.",409);}
  await env.DB.prepare("INSERT INTO notifications(id,recipient_id,actor_id,type,target_id,created_at) VALUES(?,?,?,'friend_request',?,?)").bind(id(),target,auth.user.id,requestId,now()).run();
  return json({request_id:requestId,status:"pending"},201);
 }
 if(path==="/v1/friend-requests"&&method==="GET"){
  const rows=await env.DB.prepare("SELECT r.id,r.status,r.created_at,u.id AS user_id,u.username,u.display_name FROM friend_requests r JOIN users u ON u.id=CASE WHEN r.sender_id=? THEN r.receiver_id ELSE r.sender_id END WHERE r.sender_id=? OR r.receiver_id=? ORDER BY r.created_at DESC LIMIT 50").bind(auth.user.id,auth.user.id,auth.user.id).all<any>();
  return json({items:rows.results||[]});
 }
 const accept=path.match(/^\/v1\/friend-requests\/([^/]+)\/accept$/);
 if(accept&&method==="POST"){
  const reqRow=await env.DB.prepare("SELECT sender_id,receiver_id FROM friend_requests WHERE id=? AND receiver_id=? AND status='pending'").bind(accept[1],auth.user.id).first<any>();
  if(!reqRow)return error("NOT_FOUND","Pedido não encontrado.",404);
  const [low,high]=[reqRow.sender_id,reqRow.receiver_id].sort();
  await env.DB.batch([
   env.DB.prepare("UPDATE friend_requests SET status='accepted',responded_at=? WHERE id=?").bind(now(),accept[1]),
   env.DB.prepare("INSERT OR IGNORE INTO friendships(user_low_id,user_high_id,created_at) VALUES(?,?,?)").bind(low,high,now()),
   env.DB.prepare("INSERT INTO notifications(id,recipient_id,actor_id,type,target_id,created_at) VALUES(?,?,?,'friend_accepted',?,?)").bind(id(),reqRow.sender_id,auth.user.id,accept[1],now())
  ]);return json({ok:true,status:"accepted"});
 }
 if(path==="/v1/conversations"&&method==="GET"){
  const rows=await env.DB.prepare("SELECT c.id,c.created_at,(SELECT body FROM messages m WHERE m.conversation_id=c.id ORDER BY m.created_at DESC LIMIT 1) AS last_message,(SELECT u.display_name FROM conversation_members cm JOIN users u ON u.id=cm.user_id WHERE cm.conversation_id=c.id AND cm.user_id<>? LIMIT 1) AS peer_name,(SELECT u.id FROM conversation_members cm JOIN users u ON u.id=cm.user_id WHERE cm.conversation_id=c.id AND cm.user_id<>? LIMIT 1) AS peer_id FROM conversations c JOIN conversation_members mine ON mine.conversation_id=c.id AND mine.user_id=? ORDER BY COALESCE((SELECT MAX(m.created_at) FROM messages m WHERE m.conversation_id=c.id),c.created_at) DESC LIMIT 50").bind(auth.user.id,auth.user.id,auth.user.id).all<any>();
  return json({items:rows.results||[]});
 }
 if(path==="/v1/conversations"&&method==="POST"){
  const b=await bodyOf(req),target=String(b?.user_id||"");
  if(!target||target===auth.user.id)return error("VALIDATION_ERROR","Destinatário inválido.");
  const blocked=await env.DB.prepare("SELECT 1 FROM blocks WHERE (blocker_id=? AND blocked_id=?) OR (blocker_id=? AND blocked_id=?)").bind(auth.user.id,target,target,auth.user.id).first();
  if(blocked)return error("FORBIDDEN","Não é possível iniciar esta conversa.",403);
  const targetUser=await env.DB.prepare("SELECT id FROM users WHERE id=? AND is_active=1").bind(target).first();if(!targetUser)return error("NOT_FOUND","Utilizador não encontrado.",404);
  const existing=await env.DB.prepare("SELECT c.id FROM conversations c JOIN conversation_members a ON a.conversation_id=c.id AND a.user_id=? JOIN conversation_members b ON b.conversation_id=c.id AND b.user_id=? LIMIT 1").bind(auth.user.id,target).first<any>();
  if(existing)return json({conversation_id:existing.id});
  const cid=id(),stamp=now();
  await env.DB.batch([
   env.DB.prepare("INSERT INTO conversations(id,created_at) VALUES(?,?)").bind(cid,stamp),
   env.DB.prepare("INSERT INTO conversation_members(conversation_id,user_id,joined_at) VALUES(?,?,?)").bind(cid,auth.user.id,stamp),
   env.DB.prepare("INSERT INTO conversation_members(conversation_id,user_id,joined_at) VALUES(?,?,?)").bind(cid,target,stamp)
  ]);return json({conversation_id:cid},201);
 }
 const decline=path.match(/^\/v1\/friend-requests\/([^/]+)\/decline$/);
 if(decline&&method==="POST"){
  const result=await env.DB.prepare("UPDATE friend_requests SET status='declined',responded_at=? WHERE id=? AND receiver_id=? AND status='pending'").bind(now(),decline[1],auth.user.id).run();
  if(!result.meta.changes)return error("NOT_FOUND","Pedido não encontrado.",404);
  return json({ok:true,status:"declined"});
 }
 if(path==="/v1/friends"&&method==="GET"){
  const rows=await env.DB.prepare("SELECT u.id,u.username,u.display_name,u.bio FROM friendships f JOIN users u ON u.id=CASE WHEN f.user_low_id=? THEN f.user_high_id ELSE f.user_low_id END WHERE f.user_low_id=? OR f.user_high_id=? ORDER BY u.username LIMIT 100").bind(auth.user.id,auth.user.id,auth.user.id).all<any>();
  return json({items:rows.results||[]});
 }
 const blockRoute=path.match(/^\/v1\/users\/([^/]+)\/block$/);
 if(blockRoute&&method==="POST"){
  if(blockRoute[1]===auth.user.id)return error("VALIDATION_ERROR","Não podes bloquear a tua própria conta.");
  await env.DB.prepare("INSERT OR IGNORE INTO blocks(blocker_id,blocked_id,created_at) VALUES(?,?,?)").bind(auth.user.id,blockRoute[1],now()).run();
  const [low,high]=[auth.user.id,blockRoute[1]].sort();
  await env.DB.prepare("DELETE FROM friendships WHERE user_low_id=? AND user_high_id=?").bind(low,high).run();
  await env.DB.prepare("UPDATE friend_requests SET status='cancelled',responded_at=? WHERE status='pending' AND ((sender_id=? AND receiver_id=?) OR (sender_id=? AND receiver_id=?))").bind(now(),auth.user.id,blockRoute[1],blockRoute[1],auth.user.id).run();
  return json({ok:true,blocked:true});
 }
 if(blockRoute&&method==="DELETE"){
  await env.DB.prepare("DELETE FROM blocks WHERE blocker_id=? AND blocked_id=?").bind(auth.user.id,blockRoute[1]).run();
  return json({ok:true,blocked:false});
 }
 const postComments=path.match(/^\/v1\/posts\/([^/]+)\/comments$/);
 if(postComments&&method==="GET"){
  const post=await env.DB.prepare("SELECT id FROM posts WHERE id=? AND deleted_at IS NULL AND visibility='public'").bind(postComments[1]).first();
  if(!post)return error("NOT_FOUND","Publicação não encontrada.",404);
  const rows=await env.DB.prepare("SELECT c.id,c.body,c.created_at,u.id AS author_id,u.username,u.display_name FROM comments c JOIN users u ON u.id=c.author_id WHERE c.post_id=? AND c.deleted_at IS NULL ORDER BY c.created_at ASC LIMIT 100").bind(postComments[1]).all<any>();
  return json({items:rows.results||[]});
 }
 if(postComments&&method==="POST"){
  if(!await rateLimit(env,req,"comment",60,3600,auth.user.id))return error("RATE_LIMITED","Limite de comentários atingido.",429);
  const post=await env.DB.prepare("SELECT author_id FROM posts WHERE id=? AND deleted_at IS NULL AND visibility='public'").bind(postComments[1]).first<any>();
  if(!post)return error("NOT_FOUND","Publicação não encontrada.",404);
  const b=await bodyOf(req),body=String(b?.body||"").trim();
  if(!body||body.length>1000)return error("VALIDATION_ERROR","Comentário vazio ou demasiado longo.");
  const commentId=id(),stamp=now();
  await env.DB.prepare("INSERT INTO comments(id,post_id,author_id,body,created_at) VALUES(?,?,?,?,?)").bind(commentId,postComments[1],auth.user.id,body,stamp).run();
  if(post.author_id!==auth.user.id)await env.DB.prepare("INSERT INTO notifications(id,recipient_id,actor_id,type,target_id,created_at) VALUES(?,?,?,'comment',?,?)").bind(id(),post.author_id,auth.user.id,commentId,stamp).run();
  return json({comment:{id:commentId,body,created_at:stamp,author:auth.user}},201);
 }
 const commentRoute=path.match(/^\/v1\/comments\/([^/]+)$/);
 if(commentRoute&&method==="DELETE"){
  const result=await env.DB.prepare("UPDATE comments SET deleted_at=? WHERE id=? AND author_id=? AND deleted_at IS NULL").bind(now(),commentRoute[1],auth.user.id).run();
  if(!result.meta.changes)return error("NOT_FOUND","Comentário não encontrado.",404);
  return json({ok:true});
 }
 const messages=path.match(/^\/v1\/conversations\/([^/]+)\/messages$/);
 if(messages&&method==="GET"){
  const member=await env.DB.prepare("SELECT 1 FROM conversation_members WHERE conversation_id=? AND user_id=?").bind(messages[1],auth.user.id).first();if(!member)return error("FORBIDDEN","Acesso à conversa negado.",403);
  const peer=await env.DB.prepare("SELECT user_id FROM conversation_members WHERE conversation_id=? AND user_id<>? LIMIT 1").bind(messages[1],auth.user.id).first<any>();
  if(peer){const blocked=await env.DB.prepare("SELECT 1 FROM blocks WHERE (blocker_id=? AND blocked_id=?) OR (blocker_id=? AND blocked_id=?)").bind(auth.user.id,peer.user_id,peer.user_id,auth.user.id).first();if(blocked)return error("FORBIDDEN","Esta conversa está indisponível.",403);}
  const rows=await env.DB.prepare("SELECT m.id,m.body,m.created_at,m.read_at,m.sender_id,u.username,u.display_name FROM messages m JOIN users u ON u.id=m.sender_id WHERE m.conversation_id=? ORDER BY m.created_at DESC LIMIT 50").bind(messages[1]).all<any>();
  return json({items:rows.results||[]});
 }
 if(messages&&method==="POST"){
  if(!await rateLimit(env,req,"message",120,3600,auth.user.id))return error("RATE_LIMITED","Limite de mensagens atingido.",429);
  const member=await env.DB.prepare("SELECT 1 FROM conversation_members WHERE conversation_id=? AND user_id=?").bind(messages[1],auth.user.id).first();if(!member)return error("FORBIDDEN","Acesso à conversa negado.",403);
  const peer=await env.DB.prepare("SELECT user_id FROM conversation_members WHERE conversation_id=? AND user_id<>? LIMIT 1").bind(messages[1],auth.user.id).first<any>();
  if(peer){const blocked=await env.DB.prepare("SELECT 1 FROM blocks WHERE (blocker_id=? AND blocked_id=?) OR (blocker_id=? AND blocked_id=?)").bind(auth.user.id,peer.user_id,peer.user_id,auth.user.id).first();if(blocked)return error("FORBIDDEN","Esta conversa está indisponível.",403);}
  const b=await bodyOf(req),body=String(b?.body||"").trim();if(!body||body.length>4000)return error("VALIDATION_ERROR","Mensagem vazia ou demasiado longa.");
  const mid=id(),stamp=now();
  await env.DB.prepare("INSERT INTO messages(id,conversation_id,sender_id,body,created_at) VALUES(?,?,?,?,?)").bind(mid,messages[1],auth.user.id,body,stamp).run();
  const recipients=await env.DB.prepare("SELECT user_id FROM conversation_members WHERE conversation_id=? AND user_id<>?").bind(messages[1],auth.user.id).all<any>();
  for(const rec of recipients.results||[])await env.DB.prepare("INSERT INTO notifications(id,recipient_id,actor_id,type,target_id,created_at) VALUES(?,?,?,'new_message',?,?)").bind(id(),rec.user_id,auth.user.id,mid,stamp).run();
  return json({message:{id:mid,body,created_at:stamp,sender_id:auth.user.id}},201);
 }
 const readNotification=path.match(/^\/v1\/notifications\/([^/]+)\/read$/);
 if(readNotification&&(method==="PATCH"||method==="POST")){
  const result=await env.DB.prepare("UPDATE notifications SET read_at=? WHERE id=? AND recipient_id=?").bind(now(),readNotification[1],auth.user.id).run();
  if(!result.meta.changes)return error("NOT_FOUND","Notificação não encontrada.",404);
  return json({ok:true});
 }
 if(path==="/v1/notifications"&&method==="GET"){
  const rows=await env.DB.prepare("SELECT id,type,target_id,created_at,read_at FROM notifications WHERE recipient_id=? ORDER BY created_at DESC LIMIT 50").bind(auth.user.id).all<any>();
  return json({items:rows.results||[]});
 }
 if(path==="/v1/reports"&&method==="POST"){
  const b=await bodyOf(req),type=String(b?.target_type||""),target=String(b?.target_id||""),reason=String(b?.reason||""),details=String(b?.details||"");
  if(!["user","post","comment","message"].includes(type)||!target||reason.length<3||reason.length>80||details.length>1000)return error("VALIDATION_ERROR","Dados da denúncia inválidos.");
  await env.DB.prepare("INSERT INTO reports(id,reporter_id,target_type,target_id,reason,details,created_at) VALUES(?,?,?,?,?,?,?)").bind(id(),auth.user.id,type,target,reason,details,now()).run();
  return json({ok:true,status:"received"},201);
 }
 return error("NOT_FOUND","Rota não encontrada.",404);
}
export default {
 async fetch(req:Request,env:Env):Promise<Response>{
  const origin=req.headers.get("Origin")||"*";
  if(req.method==="OPTIONS")return new Response(null,{status:204,headers:{"access-control-allow-origin":origin,"access-control-allow-methods":"GET,POST,PATCH,PUT,DELETE,OPTIONS","access-control-allow-headers":"Authorization,Content-Type","access-control-max-age":"86400","vary":"Origin"}});
  if(!env.JWT_SECRET||env.JWT_SECRET.length<32)return error("SERVER_MISCONFIGURED","O servidor não está configurado.",503);
  try{
   const response=await route(req,env);
   const headers=new Headers(response.headers);headers.set("access-control-allow-origin",origin);headers.set("vary","Origin");
   return new Response(response.body,{status:response.status,headers});
  }catch(e){
   // Do not return internal exception details to clients.
   return error("INTERNAL_ERROR","Ocorreu um erro interno. Tenta novamente mais tarde.",500);
  }
 }
};
