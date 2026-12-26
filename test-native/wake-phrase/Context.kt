package android.content
import java.io.File
class Context { val assets = Assets() }
class Assets { fun open(name: String) = File("app/src/main/assets",name).inputStream() }
