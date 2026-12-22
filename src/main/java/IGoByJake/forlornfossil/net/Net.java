package IGoByJake.forlornfossil.net;

import IGoByJake.forlornfossil.ForlornFossil;
import IGoByJake.forlornfossil.client.ClientTop;
import IGoByJake.forlornfossil.top.GearTopEntity;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.simple.SimpleChannel;

import java.util.Optional;
import java.util.function.Supplier;

public final class Net {
    private static final String VERSION = "1";
    private static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(ForlornFossil.id("main"), () -> VERSION, VERSION::equals, VERSION::equals);

    private Net() {
    }

    public static void register() {
        CHANNEL.registerMessage(0, Ride.class, Ride::write, Ride::new, Ride::handle, Optional.of(NetworkDirection.PLAY_TO_SERVER));
        CHANNEL.registerMessage(1, Knock.class, Knock::write, Knock::new, Knock::handle, Optional.of(NetworkDirection.PLAY_TO_CLIENT));
    }

    public static void ride(GearTopEntity top) {
        CHANNEL.sendToServer(new Ride(top.position(), top.velocity(), top.onRail()));
    }

    public static void knock(ServerPlayer to, GearTopEntity top, Vec3 velocity, boolean reset) {
        CHANNEL.send(PacketDistributor.PLAYER.with(() -> to), new Knock(top.getId(), top.position(), velocity, reset));
    }

    private static Vec3 vec(FriendlyByteBuf b) {
        return new Vec3(b.readDouble(), b.readDouble(), b.readDouble());
    }

    private static void vec(FriendlyByteBuf b, Vec3 v) {
        b.writeDouble(v.x).writeDouble(v.y).writeDouble(v.z);
    }

    /** Rider to server, every tick: where the Gear Top is. The rider's own game moves it, so steering has no delay. */
    public record Ride(Vec3 position, Vec3 velocity, boolean rail) {
        Ride(FriendlyByteBuf b) {
            this(vec(b), vec(b), b.readBoolean());
        }

        void write(FriendlyByteBuf b) {
            vec(b, position);
            vec(b, velocity);
            b.writeBoolean(rail);
        }

        void handle(Supplier<NetworkEvent.Context> context) {
            context.get().enqueueWork(() -> {
                ServerPlayer player = context.get().getSender();
                if (player != null && player.getVehicle() instanceof GearTopEntity top && top.getFirstPassenger() == player) top.fromRider(player, this);
            });
            context.get().setPacketHandled(true);
        }
    }

    /** Server to rider: something threw the Gear Top. With reset, it is also put where the server says. */
    public record Knock(int id, Vec3 position, Vec3 velocity, boolean reset) {
        Knock(FriendlyByteBuf b) {
            this(b.readVarInt(), vec(b), vec(b), b.readBoolean());
        }

        void write(FriendlyByteBuf b) {
            b.writeVarInt(id);
            vec(b, position);
            vec(b, velocity);
            b.writeBoolean(reset);
        }

        void handle(Supplier<NetworkEvent.Context> context) {
            context.get().enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> ClientTop.knocked(this)));
            context.get().setPacketHandled(true);
        }
    }
}
