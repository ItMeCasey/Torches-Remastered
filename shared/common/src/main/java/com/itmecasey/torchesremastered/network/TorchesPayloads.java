package com.itmecasey.torchesremastered.network;

import com.itmecasey.torchesremastered.block.UtilityTorchBlockEntity;
import com.itmecasey.torchesremastered.core.FilterMode;
import com.itmecasey.torchesremastered.core.RedstoneMode;
import com.itmecasey.torchesremastered.core.TorchSettings;
import com.itmecasey.torchesremastered.core.TorchType;
import com.itmecasey.torchesremastered.core.TorchesConfig;
import com.itmecasey.torchesremastered.platform.VersionBridge;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;

import java.util.ArrayList;
import java.util.List;

/**
 * S2C and C2S payloads for Shift+Right-Click torch configuration.
 */
public final class TorchesPayloads {

    private TorchesPayloads() {}

    /** Same bytes as FriendlyByteBuf.writeEnum, which is deprecated from 26.3 on. */
    private static void writeEnum(FriendlyByteBuf buf, Enum<?> value) {
        buf.writeVarInt(value.ordinal());
    }

    private static <T extends Enum<T>> T readEnum(FriendlyByteBuf buf, Class<T> type) {
        return type.getEnumConstants()[buf.readVarInt()];
    }

    public static void writeSettings(FriendlyByteBuf buf, TorchSettings s) {
        buf.writeBoolean(s.isEnabled());
        buf.writeVarInt(s.getCubeSize());
        buf.writeVarInt(s.getTickMultiplier());
        writeEnum(buf, s.getRedstoneMode());
        buf.writeBoolean(s.isShowBoundsPreview());
        writeEnum(buf, s.getFilterMode());
        List<String> filter = s.getEntityFilter();
        buf.writeVarInt(filter.size());
        for (String entry : filter) {
            buf.writeUtf(entry, 128);
        }
    }

    public static TorchSettings readSettings(FriendlyByteBuf buf, TorchType type) {
        TorchSettings s = new TorchSettings(type);
        s.setEnabled(buf.readBoolean());
        s.setCubeSize(type, buf.readVarInt());
        s.setTickMultiplier(buf.readVarInt(), TorchesConfig.get().clampedMaxTickMultiplier());
        s.setRedstoneMode(readEnum(buf, RedstoneMode.class));
        s.setShowBoundsPreview(buf.readBoolean());
        s.setFilterMode(readEnum(buf, FilterMode.class));
        int count = Math.min(256, buf.readVarInt());
        List<String> list = new ArrayList<>(count);
        for (int i = 0; i < count; i++) {
            list.add(buf.readUtf(128));
        }
        s.setEntityFilter(list);
        return s;
    }

    public record OpenConfigPayload(
        BlockPos pos,
        TorchType torchType,
        TorchSettings settings,
        boolean hasSignal
    ) implements CustomPacketPayload {

        public static final Type<OpenConfigPayload> TYPE =
            VersionBridge.Holder.get().createPayloadType("open_config");

        public static final StreamCodec<FriendlyByteBuf, OpenConfigPayload> CODEC = StreamCodec.of(
            (buf, p) -> {
                buf.writeBlockPos(p.pos());
                writeEnum(buf, p.torchType());
                writeSettings(buf, p.settings());
                buf.writeBoolean(p.hasSignal());
            },
            buf -> {
                BlockPos pos = buf.readBlockPos();
                TorchType type = readEnum(buf, TorchType.class);
                TorchSettings settings = readSettings(buf, type);
                boolean hasSignal = buf.readBoolean();
                return new OpenConfigPayload(pos, type, settings, hasSignal);
            }
        );

        @Override
        public Type<? extends CustomPacketPayload> type() {
            return TYPE;
        }
    }

    public record UpdateConfigPayload(
        BlockPos pos,
        TorchType torchType,
        TorchSettings settings
    ) implements CustomPacketPayload {

        public static final Type<UpdateConfigPayload> TYPE =
            VersionBridge.Holder.get().createPayloadType("update_config");

        public static final StreamCodec<FriendlyByteBuf, UpdateConfigPayload> CODEC = StreamCodec.of(
            (buf, p) -> {
                buf.writeBlockPos(p.pos());
                writeEnum(buf, p.torchType());
                writeSettings(buf, p.settings());
            },
            buf -> {
                BlockPos pos = buf.readBlockPos();
                TorchType type = readEnum(buf, TorchType.class);
                TorchSettings settings = readSettings(buf, type);
                return new UpdateConfigPayload(pos, type, settings);
            }
        );

        @Override
        public Type<? extends CustomPacketPayload> type() {
            return TYPE;
        }
    }

    public static void handleOpenConfigClient(OpenConfigPayload payload) {
        VersionBridge.Holder.get().openTorchConfigScreen(
            payload.pos(),
            payload.torchType(),
            payload.settings(),
            payload.hasSignal()
        );
    }

    public static void handleUpdateConfigServer(ServerPlayer player, UpdateConfigPayload payload) {
        if (player == null) {
            return;
        }
        if (player.blockPosition().distSqr(payload.pos()) > 100.0) {
            return;
        }
        if (player.level().getBlockEntity(payload.pos()) instanceof UtilityTorchBlockEntity be) {
            be.applySettings(payload.settings());
        }
    }
}
