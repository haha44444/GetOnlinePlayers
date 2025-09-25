package top.haha44444.getOnlinePlayers

import com.tekgator.queryminecraftserver.api.Protocol
import com.tekgator.queryminecraftserver.api.QueryStatus
import com.tekgator.queryminecraftserver.api.Status
import org.bukkit.Bukkit
import org.bukkit.event.EventHandler
import org.bukkit.event.Listener
import org.bukkit.plugin.java.JavaPlugin
import java.util.concurrent.atomic.AtomicInteger
import com.destroystokyo.paper.event.server.PaperServerListPingEvent

class GetOnlinePlayers : JavaPlugin(), Listener {

    private val onlinePlayers = AtomicInteger(-1)

    val host = config.getString("target-server.host", "localhost")!!
    val port = config.getInt("target-server.port", 25565)
    val preXSecUpdate = config.getInt("pre-x-sec-update", 5)
    val debugLog = config.getBoolean("debug-log", true)

    override fun onEnable() {
        saveDefaultConfig()
        reloadConfig()

        server.pluginManager.registerEvents(this, this)

        // Update task
        Bukkit.getScheduler().runTaskTimerAsynchronously(
            this,
            Runnable { this.updateOnlinePlayers() },
            0L,
            preXSecUpdate*20L
        )
    }

    private fun updateOnlinePlayers() {
        try {
            val status: Status = QueryStatus.Builder(host)
                .setPort(port)
                .setProtocol(Protocol.TCP)
                .setTimeout(5000)
                .build()
                .status

            onlinePlayers.set(status.players.onlinePlayers)


            if (debugLog) logger.info("Successfully updated player count: ${status.players.onlinePlayers}")
        } catch (e: Exception) {
            logger.warning("Error fetching player count: ${e.javaClass.simpleName} - ${e.message}")
            onlinePlayers.set(-1)
        }
    }

    @EventHandler
    fun onServerListPing(event: PaperServerListPingEvent) {
        val current = onlinePlayers.get()
        if (current >= 0) {
            event.numPlayers = current
        }
    }

}