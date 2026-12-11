package su.plo.voice.server.audio.line

import com.google.common.collect.Lists
import com.google.common.collect.Maps
import su.plo.voice.api.addon.AddonContainer
import su.plo.voice.api.server.PlasmoBaseVoiceServer
import su.plo.voice.api.server.audio.line.BaseServerSourceLine
import su.plo.voice.api.server.audio.line.BaseServerSourceLineManager
import su.plo.voice.api.server.connection.PacketManager
import su.plo.voice.api.server.player.VoicePlayer
import su.plo.voice.proto.data.audio.line.SourceLine
import su.plo.voice.proto.data.audio.line.VoiceSourceLine
import su.plo.voice.proto.packets.tcp.clientbound.ClientPacketTcpHandler
import su.plo.voice.proto.packets.tcp.clientbound.SourceLineRegisterPacket
import su.plo.voice.proto.packets.tcp.clientbound.SourceLineUnregisterPacket
import java.util.Optional
import java.util.UUID

abstract class VoiceBaseServerSourceLineManager<T : BaseServerSourceLine>(
    private val voiceServer: PlasmoBaseVoiceServer,
    private val tcpConnections: PacketManager<ClientPacketTcpHandler, out VoicePlayer>
) : BaseServerSourceLineManager<T> {

    protected val lineById: MutableMap<UUID, T> = Maps.newConcurrentMap()

    override val lines: Collection<T>
        get() = lineById.values

    override fun getLineById(id: UUID): Optional<T> =
        Optional.ofNullable(lineById[id])

    override fun getLineByName(name: String): Optional<T> =
        Optional.ofNullable(lineById[VoiceSourceLine.generateId(name)])

    override fun unregister(id: UUID): Boolean {
        lineById.remove(id)?.let { line ->
            line.clear()
            line.playerSetManager?.let { voiceServer.eventBus.unregister(voiceServer, it) }
            tcpConnections.broadcast(SourceLineUnregisterPacket(id))
            return true
        }

        return false
    }

    override fun unregister(name: String): Boolean =
        unregister(VoiceSourceLine.generateId(name))

    override fun clear() {
        Lists.newArrayList(lineById.values).forEach(this::unregister)
        lineById.clear()
    }

    override fun createBuilder(
        addonObject: Any,
        name: String,
        translation: String,
        icon: String,
        weight: Int
    ): BaseServerSourceLine.Builder<T> {
        val addon = voiceServer.addonManager.getAddon(addonObject)
            .orElseThrow { IllegalArgumentException("addonObject is not an addon") }

        if (lineById.containsKey(VoiceSourceLine.generateId(name))) {
            throw IllegalArgumentException("Source line with name $name already exists")
        }

        if (name.isEmpty()) {
            throw IllegalArgumentException("Activation name can't be empty")
        }

        if (!name.matches(SourceLine.NAME_PATTERN.toRegex())) {
            throw IllegalArgumentException("Non [a-z0-9-_] character in source line name: $name")
        }

        return Builder(addon, name, translation, icon, weight)
    }

    protected abstract fun createSourceLine(
        addon: AddonContainer,
        name: String,
        translation: String,
        icon: String,
        weight: Int,
        withPlayers: Boolean,
        defaultVolume: Double
    ): T

    inner class Builder(
        private val addon: AddonContainer,
        private val name: String,
        private val translation: String,
        private val icon: String,
        private val weight: Int,
    ) : BaseServerSourceLine.Builder<T> {

        private var withPlayers = false
        private var defaultVolume = 1.0

        override fun withPlayers(withPlayers: Boolean) = apply {
            this.withPlayers = withPlayers
        }

        override fun setDefaultVolume(defaultVolume: Double) = apply {
            this.defaultVolume = defaultVolume
        }

        override fun build(): T {
            if (lineById.containsKey(VoiceSourceLine.generateId(name))) {
                throw IllegalArgumentException("Source line with name $name already exists")
            }

            return createSourceLine(
                addon,
                name,
                translation,
                icon,
                weight,
                withPlayers,
                defaultVolume
            ).also { line ->
                line.playerSetManager?.let { voiceServer.eventBus.register(voiceServer, it) }
                lineById[line.id] = line

                voiceServer.playerManager.players
                    .filter { it.hasVoiceChat() }
                    .forEach { player ->
                        player.sendPacket(SourceLineRegisterPacket(line.getSourceLineForPlayer(player)))
                    }
            }
        }
    }
}
