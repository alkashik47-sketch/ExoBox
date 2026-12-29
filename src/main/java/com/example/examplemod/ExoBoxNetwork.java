package com.example.examplemod;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;

import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.simple.SimpleChannel;
import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.fml.ModList;
import java.util.Optional;

import java.util.function.Supplier;

public class ExoBoxNetwork {

    private static final String PROTOCOL_VERSION = "2";

    public static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(
            new ResourceLocation(ExampleMod.MODID, "main"),
            () -> PROTOCOL_VERSION,
            PROTOCOL_VERSION::equals,
            PROTOCOL_VERSION::equals
    );

    private static int packetId = 0;

    public static void register() {
        CHANNEL.registerMessage(
                packetId++,
                FlightInputPacket.class,
                FlightInputPacket::encode,
                FlightInputPacket::decode,
                FlightInputPacket::handle
        );
        CHANNEL.registerMessage(
                packetId++,
                ToggleCuriosVehiclePacket.class,
                ToggleCuriosVehiclePacket::encode,
                ToggleCuriosVehiclePacket::decode,
                ToggleCuriosVehiclePacket::handle,
                Optional.of(NetworkDirection.PLAY_TO_SERVER)
        );
    }

    public static void sendCuriosToggleToServer() {
        CHANNEL.sendToServer(new ToggleCuriosVehiclePacket());
    }

    public record ToggleCuriosVehiclePacket() {
        public static void encode(ToggleCuriosVehiclePacket packet, FriendlyByteBuf buffer) {
            // No payload; the server decides whether the player may summon the chair.
        }

        public static ToggleCuriosVehiclePacket decode(FriendlyByteBuf buffer) {
            return new ToggleCuriosVehiclePacket();
        }

        public static void handle(ToggleCuriosVehiclePacket packet,
                                  Supplier<NetworkEvent.Context> contextSupplier) {
            NetworkEvent.Context context = contextSupplier.get();
            context.enqueueWork(() -> {
                ServerPlayer player = context.getSender();
                if (player != null && player.isAlive() && !player.isSpectator()
                        && ModList.get().isLoaded("curios")) {
                    // This is the only reference to CuriosCompat in the network class.
                    // It is never invoked when Curios is absent.
                    CuriosCompat.toggleEquippedVehicle(player);
                }
            });
            context.setPacketHandled(true);
        }
    }

    public static void sendToServer(FlightInputPacket packet) {
        CHANNEL.sendToServer(packet);
    }

    public record FlightInputPacket(
            boolean forward,
            boolean backward,
            boolean left,
            boolean right,
            boolean ascend,
            boolean descend,
            boolean toggleSpeed
    ) {

        public static void encode(
                FlightInputPacket packet,
                FriendlyByteBuf buffer
        ) {
            buffer.writeBoolean(packet.forward);
            buffer.writeBoolean(packet.backward);
            buffer.writeBoolean(packet.left);
            buffer.writeBoolean(packet.right);
            buffer.writeBoolean(packet.ascend);
            buffer.writeBoolean(packet.descend);
            buffer.writeBoolean(packet.toggleSpeed);
        }

        public static FlightInputPacket decode(FriendlyByteBuf buffer) {
            return new FlightInputPacket(
                    buffer.readBoolean(),
                    buffer.readBoolean(),
                    buffer.readBoolean(),
                    buffer.readBoolean(),
                    buffer.readBoolean(),
                    buffer.readBoolean(),
                    buffer.readBoolean()
            );
        }

        public static void handle(
                FlightInputPacket packet,
                Supplier<NetworkEvent.Context> contextSupplier
        ) {
            NetworkEvent.Context context = contextSupplier.get();

            context.enqueueWork(() -> {
                ServerPlayer player = context.getSender();

                if (player == null) {
                    return;
                }

                if (player.getVehicle() instanceof ExoBoxEntity exoBox
                        && exoBox.getFirstPassenger() == player) {

                    exoBox.setFlightInput(
                            packet.forward,
                            packet.backward,
                            packet.left,
                            packet.right,
                            packet.ascend,
                            packet.descend
                    );

                    if (packet.toggleSpeed) {
                        exoBox.toggleFlightSpeed();
                    }
                }
            });

            context.setPacketHandled(true);
        }
    }
}